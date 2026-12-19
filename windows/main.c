/*
 * Universal Send for Windows
 * Free and open source. Developer: Salman Al Arafat.
 * LocalSend protocol v2 compatible (credit: the LocalSend project).
 * Single-file Win32 application. Portable, no installation required.
 */
#define WINVER 0x0A00
#define _WIN32_WINNT 0x0A00
#define WIN32_LEAN_AND_MEAN
#include <winsock2.h>
#include <ws2tcpip.h>
#include <windows.h>
#include <commctrl.h>
#include <commdlg.h>
#include <shellapi.h>
#include <winhttp.h>
#include <iphlpapi.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <stdarg.h>
#include <ctype.h>
#include <time.h>

#define APP_NAME L"Universal Send"
#define APP_VERSION "1.0"
#define LS_PORT 53317
#define LS_MULTICAST "224.0.0.167"

#define WM_APP_LOG      (WM_APP + 1)
#define WM_APP_DEVICES  (WM_APP + 2)
#define WM_APP_SENDDONE (WM_APP + 3)

#define IDC_LIST     1001
#define IDC_LOG      1002
#define IDC_TEXT     1003
#define IDC_REFRESH  1004
#define IDC_SENDFILE 1005
#define IDC_SENDTEXT 1006
#define IDC_DOWNLOADS 1007
#define IDC_ABOUT    1008
#define IDC_SELECTALL 1009
#define IDC_STATUS   1010

/* ---------------- globals ---------------- */
static HWND g_hwnd = NULL, g_list = NULL, g_log = NULL, g_text = NULL, g_status = NULL;
static HWND g_btnRefresh=NULL,g_btnSendFile=NULL,g_btnSendText=NULL,g_btnDownloads=NULL,g_btnAbout=NULL,g_btnSelectAll=NULL;
static HINSTANCE g_inst = NULL;
static HFONT g_font = NULL, g_fontBold = NULL, g_fontTitle = NULL, g_fontSmall = NULL, g_fontLog = NULL;
static RECT g_leftPanel = {0,0,0,0}, g_rightPanel = {0,0,0,0};
static char g_alias[160] = "Windows PC";
static char g_fingerprint[80] = "";
static char g_localIp[64] = "127.0.0.1";
static wchar_t g_downloadDirW[MAX_PATH * 2] = L"";
static char g_downloadDirU8[MAX_PATH * 3] = "";
static volatile LONG g_sending = 0;
static volatile LONG g_counter = 0;

typedef struct {
    char alias[160];
    char ip[64];
    char model[96];
    char type[48];
    char fingerprint[128];
    char protocol[16];
    int port;
    DWORD lastSeen;
    DWORD lastRegister;
} Device;
#define MAX_DEVICES 64
static Device g_devices[MAX_DEVICES];
static int g_deviceCount = 0;
static CRITICAL_SECTION g_devLock;
static CRITICAL_SECTION g_sessLock;

/* ---------------- small utilities ---------------- */
typedef struct { char *buf; size_t len, cap; } StrBuf;
static void sb_init(StrBuf *s){ s->cap=1024; s->len=0; s->buf=(char*)malloc(s->cap); if(s->buf) s->buf[0]=0; }
static void sb_ensure(StrBuf *s, size_t extra){
    if(!s->buf) sb_init(s);
    if(s->len + extra + 1 > s->cap){
        while(s->len + extra + 1 > s->cap) s->cap *= 2;
        s->buf = (char*)realloc(s->buf, s->cap);
    }
}
static void sb_addn(StrBuf *s, const char *p, size_t n){
    if(!p || !n) return; sb_ensure(s,n); memcpy(s->buf+s->len,p,n); s->len+=n; s->buf[s->len]=0;
}
static void sb_add(StrBuf *s, const char *p){ if(p) sb_addn(s,p,strlen(p)); }
static void sb_addf(StrBuf *s, const char *fmt, ...){
    char tmp[2048]; va_list ap; va_start(ap,fmt);
    vsnprintf(tmp,sizeof(tmp),fmt,ap); va_end(ap); sb_add(s,tmp);
}
static char *xstrdup(const char *s){ if(!s) s=""; size_t n=strlen(s)+1; char *p=(char*)malloc(n); memcpy(p,s,n); return p; }
static void copy_str(char *dst, size_t cap, const char *src){
    if(!cap) return; if(!src) src=""; strncpy(dst,src,cap-1); dst[cap-1]=0;
}

static wchar_t *u8_to_w(const char *s){
    if(!s) s="";
    int n = MultiByteToWideChar(CP_UTF8,0,s,-1,NULL,0);
    if(n<=0){ wchar_t *w=(wchar_t*)malloc(2); w[0]=0; return w; }
    wchar_t *w=(wchar_t*)malloc((size_t)n*sizeof(wchar_t));
    MultiByteToWideChar(CP_UTF8,0,s,-1,w,n);
    return w;
}
static char *w_to_u8(const wchar_t *w){
    if(!w) w=L"";
    int n = WideCharToMultiByte(CP_UTF8,0,w,-1,NULL,0,NULL,NULL);
    if(n<=0) return xstrdup("");
    char *s=(char*)malloc((size_t)n);
    WideCharToMultiByte(CP_UTF8,0,w,-1,s,n,NULL,NULL);
    return s;
}
static void human_size(long long bytes, char *out, size_t cap){
    const char *u[]={"B","KB","MB","GB","TB"}; double v=(double)bytes; int i=0;
    while(v>=1024.0 && i<4){ v/=1024.0; i++; }
    if(i==0) snprintf(out,cap,"%lld B",bytes);
    else snprintf(out,cap,"%.1f %s",v,u[i]);
}
static void random_hex(char *out, size_t hexChars){
    static const char *h="0123456789abcdef";
    unsigned int seed = (unsigned int)GetTickCount() ^ (unsigned int)GetCurrentProcessId()*2654435761u
                      ^ (unsigned int)InterlockedIncrement(&g_counter)*40503u ^ (unsigned int)time(NULL);
    for(size_t i=0;i<hexChars;i++){
        seed ^= seed<<13; seed ^= seed>>17; seed ^= seed<<5;
        out[i]=h[(seed>>((i%4)*8))&0xF];
        if((i&7)==7) seed += (unsigned int)GetTickCount();
    }
    out[hexChars]=0;
}

/* Log line (UTF-8). Safe from any thread. */
static void logf_(const char *fmt, ...){
    char body[4096]; va_list ap; va_start(ap,fmt);
    vsnprintf(body,sizeof(body),fmt,ap); va_end(ap);
    SYSTEMTIME st; GetLocalTime(&st);
    char *line=(char*)malloc(strlen(body)+32);
    sprintf(line,"[%02d:%02d:%02d] %s\r\n",st.wHour,st.wMinute,st.wSecond,body);
    if(g_hwnd && IsWindow(g_hwnd)){
        if(!PostMessageW(g_hwnd,WM_APP_LOG,(WPARAM)line,0)) free(line);
    } else free(line);
}

/* ---------------- JSON helpers ---------------- */
static void sb_json_escape(StrBuf *s, const char *p){
    for(; p && *p; p++){
        unsigned char c=(unsigned char)*p;
        switch(c){
            case '"': sb_add(s,"\\\""); break;
            case '\\': sb_add(s,"\\\\"); break;
            case '\n': sb_add(s,"\\n"); break;
            case '\r': sb_add(s,"\\r"); break;
            case '\t': sb_add(s,"\\t"); break;
            case '\b': sb_add(s,"\\b"); break;
            case '\f': sb_add(s,"\\f"); break;
            default:
                if(c<0x20) sb_addf(s,"\\u%04x",c);
                else sb_addn(s,(const char*)p,1);
        }
    }
}
static void utf8_encode(StrBuf *s, unsigned int cp){
    char b[4]; int n=0;
    if(cp<0x80){ b[n++]=(char)cp; }
    else if(cp<0x800){ b[n++]=(char)(0xC0|(cp>>6)); b[n++]=(char)(0x80|(cp&0x3F)); }
    else if(cp<0x10000){ b[n++]=(char)(0xE0|(cp>>12)); b[n++]=(char)(0x80|((cp>>6)&0x3F)); b[n++]=(char)(0x80|(cp&0x3F)); }
    else { b[n++]=(char)(0xF0|(cp>>18)); b[n++]=(char)(0x80|((cp>>12)&0x3F)); b[n++]=(char)(0x80|((cp>>6)&0x3F)); b[n++]=(char)(0x80|(cp&0x3F)); }
    sb_addn(s,b,(size_t)n);
}
/* Parse a JSON string starting at p (points at '"'). Returns malloc'd UTF-8 or NULL.
   If endOut given, stores pointer just past the closing quote. */
static char *json_parse_string(const char *p, const char **endOut){
    if(!p || *p!='"') return NULL;
    p++;
    StrBuf s; sb_init(&s);
    while(*p && *p!='"'){
        if(*p=='\\' && p[1]){
            p++;
            switch(*p){
                case 'n': sb_addn(&s,"\n",1); break;
                case 'r': sb_addn(&s,"\r",1); break;
                case 't': sb_addn(&s,"\t",1); break;
                case 'b': sb_addn(&s,"\b",1); break;
                case 'f': sb_addn(&s,"\f",1); break;
                case '/': sb_addn(&s,"/",1); break;
                case 'u': {
                    unsigned int cp=0; int ok=1;
                    for(int i=1;i<=4;i++){ char c=p[i]; cp<<=4;
                        if(c>='0'&&c<='9') cp|= (unsigned)(c-'0');
                        else if(c>='a'&&c<='f') cp|= (unsigned)(c-'a'+10);
                        else if(c>='A'&&c<='F') cp|= (unsigned)(c-'A'+10);
                        else { ok=0; break; } }
                    if(ok){
                        p+=4;
                        if(cp>=0xD800 && cp<=0xDBFF && p[1]=='\\' && p[2]=='u'){
                            unsigned int lo=0; int ok2=1;
                            for(int i=3;i<=6;i++){ char c=p[i]; lo<<=4;
                                if(c>='0'&&c<='9') lo|=(unsigned)(c-'0');
                                else if(c>='a'&&c<='f') lo|=(unsigned)(c-'a'+10);
                                else if(c>='A'&&c<='F') lo|=(unsigned)(c-'A'+10);
                                else { ok2=0; break; } }
                            if(ok2 && lo>=0xDC00 && lo<=0xDFFF){
                                cp = 0x10000 + ((cp-0xD800)<<10) + (lo-0xDC00); p+=6;
                            }
                        }
                        utf8_encode(&s,cp);
                    }
                    break;
                }
                default: sb_addn(&s,p,1); break;
            }
            p++;
        } else { sb_addn(&s,p,1); p++; }
    }
    if(*p=='"') p++;
    if(endOut) *endOut=p;
    return s.buf;
}
/* Find "key" between start..end (end may be NULL), return pointer to its value. */
static const char *json_find_value(const char *start, const char *end, const char *key){
    char pat[96]; snprintf(pat,sizeof(pat),"\"%s\"",key);
    size_t plen=strlen(pat);
    const char *p=start;
    while(p && (!end || p<end)){
        p=strstr(p,pat);
        if(!p || (end && p>=end)) return NULL;
        const char *q=p+plen;
        while(*q==' '||*q=='\t'||*q=='\r'||*q=='\n') q++;
        if(*q==':'){
            q++;
            while(*q==' '||*q=='\t'||*q=='\r'||*q=='\n') q++;
            return q;
        }
        p+=plen;
    }
    return NULL;
}
static int json_get_string(const char *start, const char *end, const char *key, char *out, size_t cap){
    const char *v=json_find_value(start,end,key);
    if(!v || *v!='"') return 0;
    char *s=json_parse_string(v,NULL);
    if(!s) return 0;
    copy_str(out,cap,s); free(s); return 1;
}
static long long json_get_ll(const char *start, const char *end, const char *key, long long dflt){
    const char *v=json_find_value(start,end,key);
    if(!v) return dflt;
    return strtoll(v,NULL,10);
}
static int json_get_bool(const char *start, const char *end, const char *key, int dflt){
    const char *v=json_find_value(start,end,key);
    if(!v) return dflt;
    if(strncmp(v,"true",4)==0) return 1;
    if(strncmp(v,"false",5)==0) return 0;
    return dflt;
}

static char *info_json(int announce){
    StrBuf s; sb_init(&s);
    sb_add(&s,"{\"alias\":\""); sb_json_escape(&s,g_alias);
    sb_add(&s,"\",\"version\":\"2.1\",\"deviceModel\":\"Windows\",\"deviceType\":\"desktop\",\"fingerprint\":\"");
    sb_json_escape(&s,g_fingerprint);
    sb_addf(&s,"\",\"port\":%d,\"protocol\":\"http\",\"download\":true,\"announce\":%s}",
            LS_PORT, announce?"true":"false");
    return s.buf;
}

/* ---------------- devices ---------------- */
/* Returns 1 if newly added, 2 if updated, 0 if ignored (self/full). */
static int device_add(const Device *in, int *shouldRegister){
    if(shouldRegister) *shouldRegister=0;
    if(in->fingerprint[0] && strcmp(in->fingerprint,g_fingerprint)==0) return 0;
    if(!in->ip[0]) return 0;
    EnterCriticalSection(&g_devLock);
    int idx=-1;
    for(int i=0;i<g_deviceCount;i++){
        if(in->fingerprint[0] && g_devices[i].fingerprint[0] &&
           strcmp(in->fingerprint,g_devices[i].fingerprint)==0){ idx=i; break; }
        if(strcmp(in->ip,g_devices[i].ip)==0 && in->port==g_devices[i].port &&
           (!in->fingerprint[0] || !g_devices[i].fingerprint[0])){ idx=i; break; }
    }
    DWORD now=GetTickCount();
    int isNew=0;
    if(idx<0){
        if(g_deviceCount>=MAX_DEVICES){ LeaveCriticalSection(&g_devLock); return 0; }
        idx=g_deviceCount++; isNew=1;
        memset(&g_devices[idx],0,sizeof(Device));
    }
    Device *d=&g_devices[idx];
    DWORD prevSeen=d->lastSeen, prevReg=d->lastRegister;
    Device old=*d;
    *d=*in;
    /* Preserve previously learned fields when this message omits them
       (e.g. prepare-upload info has no port/protocol; do not downgrade
       an https peer to http). */
    if(!d->ip[0]) copy_str(d->ip,sizeof(d->ip),old.ip);
    if(!d->alias[0]) copy_str(d->alias,sizeof(d->alias),old.alias[0]?old.alias:d->ip);
    if(!d->model[0]) copy_str(d->model,sizeof(d->model),old.model);
    if(!d->type[0]) copy_str(d->type,sizeof(d->type),old.type);
    if(!d->fingerprint[0]) copy_str(d->fingerprint,sizeof(d->fingerprint),old.fingerprint);
    if(!d->protocol[0]) copy_str(d->protocol,sizeof(d->protocol),old.protocol[0]?old.protocol:"http");
    if(d->port<=0) d->port=old.port>0?old.port:LS_PORT;
    d->lastSeen=now; d->lastRegister=prevReg;
    if(shouldRegister && (isNew || prevSeen==0 || now-prevReg>15000)){
        *shouldRegister=1; d->lastRegister=now;
    }
    int changed = isNew || strcmp(old.alias,d->alias)!=0 || strcmp(old.ip,d->ip)!=0 ||
                  old.port!=d->port || strcmp(old.protocol,d->protocol)!=0 ||
                  strcmp(old.type,d->type)!=0 || strcmp(old.model,d->model)!=0;
    char logAlias[160], logType[48], logIp[64]; int logPort=d->port;
    copy_str(logAlias,sizeof(logAlias),d->alias);
    copy_str(logType,sizeof(logType),d->type);
    copy_str(logIp,sizeof(logIp),d->ip);
    LeaveCriticalSection(&g_devLock);
    if(changed && g_hwnd) PostMessageW(g_hwnd,WM_APP_DEVICES,0,0);
    if(isNew) logf_("Found device: %s (%s, %s:%d)",logAlias,logType[0]?logType:"device",logIp,logPort);
    return isNew?1:2;
}
static int device_snapshot(Device *out, int max){
    EnterCriticalSection(&g_devLock);
    int n=g_deviceCount<max?g_deviceCount:max;
    memcpy(out,g_devices,(size_t)n*sizeof(Device));
    LeaveCriticalSection(&g_devLock);
    return n;
}
static void parse_device_json(const char *json, const char *remoteIp, Device *d){
    memset(d,0,sizeof(*d));
    json_get_string(json,NULL,"alias",d->alias,sizeof(d->alias));
    json_get_string(json,NULL,"deviceModel",d->model,sizeof(d->model));
    json_get_string(json,NULL,"deviceType",d->type,sizeof(d->type));
    json_get_string(json,NULL,"fingerprint",d->fingerprint,sizeof(d->fingerprint));
    json_get_string(json,NULL,"protocol",d->protocol,sizeof(d->protocol));
    d->port=(int)json_get_ll(json,NULL,"port",0); /* 0 = not specified */
    copy_str(d->ip,sizeof(d->ip),remoteIp?remoteIp:"");
}

/* ---------------- network adapters ---------------- */
typedef struct { char ip[64]; char bcast[64]; ULONG addr; } Adapter;
static int enum_adapters(Adapter *out, int max){
    ULONG size=16384; IP_ADAPTER_ADDRESSES *buf=NULL; int count=0;
    for(int tries=0;tries<3;tries++){
        buf=(IP_ADAPTER_ADDRESSES*)malloc(size);
        DWORD r=GetAdaptersAddresses(AF_INET,GAA_FLAG_SKIP_ANYCAST|GAA_FLAG_SKIP_MULTICAST|GAA_FLAG_SKIP_DNS_SERVER,
                                     NULL,buf,&size);
        if(r==ERROR_SUCCESS) break;
        free(buf); buf=NULL;
        if(r!=ERROR_BUFFER_OVERFLOW) return 0;
    }
    if(!buf) return 0;
    for(IP_ADAPTER_ADDRESSES *a=buf;a && count<max;a=a->Next){
        if(a->OperStatus!=IfOperStatusUp) continue;
        if(a->IfType==IF_TYPE_SOFTWARE_LOOPBACK) continue;
        for(IP_ADAPTER_UNICAST_ADDRESS *u=a->FirstUnicastAddress;u;u=u->Next){
            if(u->Address.lpSockaddr->sa_family!=AF_INET) continue;
            struct sockaddr_in *sin=(struct sockaddr_in*)u->Address.lpSockaddr;
            ULONG addr=ntohl(sin->sin_addr.s_addr);
            if((addr>>24)==127 || (addr>>24)==169) continue;
            Adapter *ad=&out[count];
            inet_ntop(AF_INET,&sin->sin_addr,ad->ip,sizeof(ad->ip));
            ad->addr=sin->sin_addr.s_addr;
            ULONG mask=0;
            if(u->OnLinkPrefixLength<=32 && u->OnLinkPrefixLength>0)
                mask=0xFFFFFFFFu << (32-u->OnLinkPrefixLength);
            struct in_addr bc; bc.s_addr=htonl(addr | ~mask);
            inet_ntop(AF_INET,&bc,ad->bcast,sizeof(ad->bcast));
            count++;
            if(count>=max) break;
        }
    }
    free(buf);
    return count;
}
static void pick_local_ip(void){
    Adapter ads[32]; int n=enum_adapters(ads,32);
    int best=-1,bestScore=-1;
    for(int i=0;i<n;i++){
        unsigned int a,b; if(sscanf(ads[i].ip,"%u.%u",&a,&b)!=2) continue;
        int score=1;
        if(a==192&&b==168) score=4;
        else if(a==10) score=3;
        else if(a==172&&b>=16&&b<=31) score=2;
        if(score>bestScore){ bestScore=score; best=i; }
    }
    if(best>=0) copy_str(g_localIp,sizeof(g_localIp),ads[best].ip);
}

/* ---------------- HTTP client (send side) ---------------- */
static int send_all(SOCKET s, const void *buf, size_t len){
    const char *p=(const char*)buf;
    while(len){
        int chunk = len>65536?65536:(int)len;
        int r=send(s,p,chunk,0);
        if(r==SOCKET_ERROR) return 0;
        p+=r; len-=(size_t)r;
    }
    return 1;
}
static char *dechunk(const char *body, size_t len){
    StrBuf s; sb_init(&s);
    size_t pos=0;
    while(pos<len){
        char line[32]; size_t li=0;
        while(pos<len && body[pos]!='\n' && li<sizeof(line)-1) line[li++]=body[pos++];
        if(pos<len) pos++; /* skip \n */
        line[li]=0;
        long sz=strtol(line,NULL,16);
        if(sz<=0) break;
        if(pos+(size_t)sz>len) sz=(long)(len-pos);
        sb_addn(&s,body+pos,(size_t)sz);
        pos+=(size_t)sz;
        if(pos+1<len && body[pos]=='\r') pos++;
        if(pos<len && body[pos]=='\n') pos++;
    }
    return s.buf;
}

typedef struct {
    const char *progressLabel; /* alias/file for quartile logging, or NULL */
    long long total;
} Progress;

/* POST to a peer. Body is either memory (body/bodyLen) or a file (filePath).
   On success returns 1 and *outBody (malloc'd, may be "") + *outStatus. */
static int http_post_peer(const Device *dev, const char *path, const char *contentType,
                          const void *body, size_t bodyLen, const wchar_t *filePath,
                          long long fileSize, const Progress *prog,
                          int *outStatus, char **outBody){
    *outStatus=0; *outBody=xstrdup("");
    long long total = filePath ? fileSize : (long long)bodyLen;
    int useHttps = (strcmp(dev->protocol,"https")==0);

    if(useHttps){
        /* WinHTTP with certificate errors ignored (LocalSend uses self-signed certs). */
        HINTERNET hSession=WinHttpOpen(L"UniversalSend/1.0",WINHTTP_ACCESS_TYPE_NO_PROXY,
                                       WINHTTP_NO_PROXY_NAME,WINHTTP_NO_PROXY_BYPASS,0);
        if(!hSession) return 0;
        WinHttpSetTimeouts(hSession,5000,5000,30000,30000);
        wchar_t *hostW=u8_to_w(dev->ip);
        wchar_t *pathW=u8_to_w(path);
        HINTERNET hConnect=WinHttpConnect(hSession,hostW,(INTERNET_PORT)dev->port,0);
        HINTERNET hReq=NULL;
        int ok=0;
        if(hConnect){
            hReq=WinHttpOpenRequest(hConnect,L"POST",pathW,NULL,WINHTTP_NO_REFERER,
                                    WINHTTP_DEFAULT_ACCEPT_TYPES,WINHTTP_FLAG_SECURE);
        }
        if(hReq){
            DWORD flags=SECURITY_FLAG_IGNORE_UNKNOWN_CA|SECURITY_FLAG_IGNORE_CERT_WRONG_USAGE|
                        SECURITY_FLAG_IGNORE_CERT_CN_INVALID|SECURITY_FLAG_IGNORE_CERT_DATE_INVALID;
            WinHttpSetOption(hReq,WINHTTP_OPTION_SECURITY_FLAGS,&flags,sizeof(flags));
            wchar_t hdr[256];
            wchar_t *ctW=u8_to_w(contentType);
            _snwprintf(hdr,sizeof(hdr)/sizeof(hdr[0]),L"Content-Type: %s\r\n",ctW);
            free(ctW);
            if(WinHttpSendRequest(hReq,hdr,(DWORD)-1,WINHTTP_NO_REQUEST_DATA,0,(DWORD)total,0)){
                ok=1;
                if(filePath){
                    HANDLE f=CreateFileW(filePath,GENERIC_READ,FILE_SHARE_READ,NULL,OPEN_EXISTING,
                                         FILE_ATTRIBUTE_NORMAL,NULL);
                    if(f==INVALID_HANDLE_VALUE) ok=0;
                    else{
                        char *buf=(char*)malloc(65536); DWORD rd; long long sent=0; int nextMark=25;
                        while(ok && ReadFile(f,buf,65536,&rd,NULL) && rd>0){
                            DWORD wr=0;
                            if(!WinHttpWriteData(hReq,buf,rd,&wr)) ok=0;
                            sent+=rd;
                            if(prog && prog->total>10*1024*1024 && nextMark<=75 &&
                               sent*100/prog->total>=nextMark){
                                logf_("Sending %s: %d%%",prog->progressLabel,nextMark);
                                nextMark+=25;
                            }
                        }
                        free(buf); CloseHandle(f);
                    }
                } else if(bodyLen){
                    DWORD wr=0;
                    if(!WinHttpWriteData(hReq,body,(DWORD)bodyLen,&wr)) ok=0;
                }
                if(ok && WinHttpReceiveResponse(hReq,NULL)){
                    DWORD status=0, slen=sizeof(status);
                    WinHttpQueryHeaders(hReq,WINHTTP_QUERY_STATUS_CODE|WINHTTP_QUERY_FLAG_NUMBER,
                                        WINHTTP_HEADER_NAME_BY_INDEX,&status,&slen,WINHTTP_NO_HEADER_INDEX);
                    *outStatus=(int)status;
                    StrBuf s; sb_init(&s); char tmp[8192]; DWORD rd=0;
                    while(WinHttpReadData(hReq,tmp,sizeof(tmp),&rd) && rd>0){
                        if(s.len<1024*1024) sb_addn(&s,tmp,rd);
                        rd=0;
                    }
                    free(*outBody); *outBody=s.buf;
                } else ok=0;
            }
        }
        if(hReq) WinHttpCloseHandle(hReq);
        if(hConnect) WinHttpCloseHandle(hConnect);
        WinHttpCloseHandle(hSession);
        free(hostW); free(pathW);
        return ok;
    }

    /* Plain HTTP over Winsock */
    SOCKET s=socket(AF_INET,SOCK_STREAM,IPPROTO_TCP);
    if(s==INVALID_SOCKET) return 0;
    DWORD timeout=30000;
    setsockopt(s,SOL_SOCKET,SO_RCVTIMEO,(const char*)&timeout,sizeof(timeout));
    setsockopt(s,SOL_SOCKET,SO_SNDTIMEO,(const char*)&timeout,sizeof(timeout));
    struct sockaddr_in addr; memset(&addr,0,sizeof(addr));
    addr.sin_family=AF_INET;
    addr.sin_port=htons((unsigned short)dev->port);
    inet_pton(AF_INET,dev->ip,&addr.sin_addr);
    /* connect with 5s timeout */
    u_long nb=1; ioctlsocket(s,FIONBIO,&nb);
    int cr=connect(s,(struct sockaddr*)&addr,sizeof(addr));
    if(cr==SOCKET_ERROR){
        if(WSAGetLastError()!=WSAEWOULDBLOCK){ closesocket(s); return 0; }
        fd_set wf; FD_ZERO(&wf); FD_SET(s,&wf);
        struct timeval tv={5,0};
        if(select(0,NULL,&wf,NULL,&tv)<=0){ closesocket(s); return 0; }
        int err=0; int elen=sizeof(err);
        getsockopt(s,SOL_SOCKET,SO_ERROR,(char*)&err,&elen);
        if(err){ closesocket(s); return 0; }
    }
    nb=0; ioctlsocket(s,FIONBIO,&nb);

    char hdr[1024];
    int hlen=snprintf(hdr,sizeof(hdr),
        "POST %s HTTP/1.1\r\nHost: %s:%d\r\nUser-Agent: UniversalSend/1.0\r\n"
        "Content-Type: %s\r\nContent-Length: %lld\r\nConnection: close\r\n\r\n",
        path,dev->ip,dev->port,contentType,total);
    int ok=send_all(s,hdr,(size_t)hlen);
    if(ok && filePath){
        HANDLE f=CreateFileW(filePath,GENERIC_READ,FILE_SHARE_READ,NULL,OPEN_EXISTING,
                             FILE_ATTRIBUTE_NORMAL,NULL);
        if(f==INVALID_HANDLE_VALUE) ok=0;
        else{
            char *buf=(char*)malloc(65536); DWORD rd; long long sent=0; int nextMark=25;
            while(ok && ReadFile(f,buf,65536,&rd,NULL) && rd>0){
                if(!send_all(s,buf,rd)) ok=0;
                sent+=rd;
                if(prog && prog->total>10*1024*1024 && nextMark<=75 &&
                   sent*100/prog->total>=nextMark){
                    logf_("Sending %s: %d%%",prog->progressLabel,nextMark);
                    nextMark+=25;
                }
            }
            free(buf); CloseHandle(f);
        }
    } else if(ok && bodyLen){
        ok=send_all(s,body,bodyLen);
    }
    if(!ok){ closesocket(s); return 0; }

    StrBuf resp; sb_init(&resp);
    char tmp[8192]; int r;
    while((r=recv(s,tmp,sizeof(tmp),0))>0){
        if(resp.len<2*1024*1024) sb_addn(&resp,tmp,(size_t)r);
    }
    closesocket(s);
    if(resp.len==0){ free(resp.buf); return 0; }
    int status=0;
    if(sscanf(resp.buf,"HTTP/%*s %d",&status)==1) *outStatus=status;
    char *sep=strstr(resp.buf,"\r\n\r\n");
    if(sep){
        char *b=sep+4; size_t blen=resp.len-(size_t)(b-resp.buf);
        /* chunked? check headers (case-insensitive enough for common clients) */
        int chunked=0;
        for(char *p=resp.buf;p<sep;p++){
            if(_strnicmp(p,"transfer-encoding:",18)==0){
                char *e=strstr(p,"\r\n"); if(!e) e=sep;
                for(char *q=p;q+7<=e;q++) if(_strnicmp(q,"chunked",7)==0) chunked=1;
            }
        }
        free(*outBody);
        if(chunked) *outBody=dechunk(b,blen);
        else { *outBody=(char*)malloc(blen+1); memcpy(*outBody,b,blen); (*outBody)[blen]=0; }
    }
    free(resp.buf);
    return 1;
}

/* ---------------- discovery ---------------- */
static void send_announce(int announce){
    char *json=info_json(announce);
    SOCKET s=socket(AF_INET,SOCK_DGRAM,IPPROTO_UDP);
    if(s==INVALID_SOCKET){ free(json); return; }
    int one=1;
    setsockopt(s,SOL_SOCKET,SO_BROADCAST,(const char*)&one,sizeof(one));
    int ttl=2; setsockopt(s,IPPROTO_IP,IP_MULTICAST_TTL,(const char*)&ttl,sizeof(ttl));
    int loop=0; setsockopt(s,IPPROTO_IP,IP_MULTICAST_LOOP,(const char*)&loop,sizeof(loop));
    struct sockaddr_in dst; memset(&dst,0,sizeof(dst));
    dst.sin_family=AF_INET; dst.sin_port=htons(LS_PORT);
    /* multicast */
    inet_pton(AF_INET,LS_MULTICAST,&dst.sin_addr);
    sendto(s,json,(int)strlen(json),0,(struct sockaddr*)&dst,sizeof(dst));
    /* global + subnet broadcasts as fallback */
    inet_pton(AF_INET,"255.255.255.255",&dst.sin_addr);
    sendto(s,json,(int)strlen(json),0,(struct sockaddr*)&dst,sizeof(dst));
    Adapter ads[32]; int n=enum_adapters(ads,32);
    for(int i=0;i<n;i++){
        inet_pton(AF_INET,ads[i].bcast,&dst.sin_addr);
        sendto(s,json,(int)strlen(json),0,(struct sockaddr*)&dst,sizeof(dst));
    }
    closesocket(s);
    free(json);
}
typedef struct { Device dev; } RegisterJob;
static DWORD WINAPI register_thread(LPVOID param){
    RegisterJob *job=(RegisterJob*)param;
    char *json=info_json(0);
    int status=0; char *resp=NULL;
    if(http_post_peer(&job->dev,"/api/localsend/v2/register","application/json",
                      json,strlen(json),NULL,0,NULL,&status,&resp) && status==200 && resp[0]){
        Device d; parse_device_json(resp,job->dev.ip,&d);
        if(!d.port) d.port=job->dev.port;
        if(!d.protocol[0]) copy_str(d.protocol,sizeof(d.protocol),job->dev.protocol);
        device_add(&d,NULL);
    }
    free(resp); free(json); free(job);
    return 0;
}
static DWORD WINAPI discovery_thread(LPVOID unused){
    (void)unused;
    SOCKET s=socket(AF_INET,SOCK_DGRAM,IPPROTO_UDP);
    if(s==INVALID_SOCKET){ logf_("Discovery: could not create UDP socket."); return 0; }
    int one=1;
    setsockopt(s,SOL_SOCKET,SO_REUSEADDR,(const char*)&one,sizeof(one));
    struct sockaddr_in addr; memset(&addr,0,sizeof(addr));
    addr.sin_family=AF_INET; addr.sin_port=htons(LS_PORT); addr.sin_addr.s_addr=INADDR_ANY;
    if(bind(s,(struct sockaddr*)&addr,sizeof(addr))==SOCKET_ERROR){
        logf_("Discovery: UDP port %d busy (error %d). Devices may still appear via register.",
              LS_PORT,WSAGetLastError());
        closesocket(s); return 0;
    }
    /* join multicast on every interface + default */
    Adapter ads[32]; int n=enum_adapters(ads,32);
    for(int i=0;i<n;i++){
        struct ip_mreq mreq; memset(&mreq,0,sizeof(mreq));
        inet_pton(AF_INET,LS_MULTICAST,&mreq.imr_multiaddr);
        mreq.imr_interface.s_addr=ads[i].addr;
        setsockopt(s,IPPROTO_IP,IP_ADD_MEMBERSHIP,(const char*)&mreq,sizeof(mreq));
    }
    struct ip_mreq mreq; memset(&mreq,0,sizeof(mreq));
    inet_pton(AF_INET,LS_MULTICAST,&mreq.imr_multiaddr);
    mreq.imr_interface.s_addr=INADDR_ANY;
    setsockopt(s,IPPROTO_IP,IP_ADD_MEMBERSHIP,(const char*)&mreq,sizeof(mreq));

    char *buf=(char*)malloc(65536);
    for(;;){
        struct sockaddr_in from; int flen=sizeof(from);
        int r=recvfrom(s,buf,65535,0,(struct sockaddr*)&from,&flen);
        if(r<=0){ Sleep(200); continue; }
        buf[r]=0;
        if(!strstr(buf,"\"alias\"")) continue;
        char ip[64]; inet_ntop(AF_INET,&from.sin_addr,ip,sizeof(ip));
        Device d; parse_device_json(buf,ip,&d);
        int announce=json_get_bool(buf,NULL,"announce",0);
        int shouldReg=0;
        int added=device_add(&d, announce?&shouldReg:NULL);
        if(added && announce && shouldReg){
            RegisterJob *job=(RegisterJob*)malloc(sizeof(RegisterJob));
            job->dev=d;
            HANDLE h=CreateThread(NULL,0,register_thread,job,0,NULL);
            if(h) CloseHandle(h); else free(job);
        }
    }
    return 0;
}
static DWORD WINAPI announce_thread(LPVOID unused){
    (void)unused;
    for(int i=0;i<3;i++){ send_announce(1); Sleep(700); }
    for(;;){ Sleep(30000); send_announce(0); }
    return 0;
}
static DWORD WINAPI announce_burst_thread(LPVOID unused){
    (void)unused;
    for(int i=0;i<3;i++){ send_announce(1); Sleep(600); }
    return 0;
}

/* ---------------- receiving: sessions ---------------- */
#define MAX_SESSION_FILES 128
typedef struct {
    char id[96]; char name[512]; char token[64]; char type[128];
    long long size; int done;
} SessionFile;
typedef struct {
    char id[64]; int nfiles; SessionFile *files; DWORD created; int used;
} Session;
#define MAX_SESSIONS 16
static Session g_sessions[MAX_SESSIONS];

static Session *session_create(int nfiles){
    EnterCriticalSection(&g_sessLock);
    Session *slot=NULL; DWORD oldest=0xFFFFFFFF;
    for(int i=0;i<MAX_SESSIONS;i++){
        if(!g_sessions[i].used){ slot=&g_sessions[i]; break; }
        if(g_sessions[i].created<oldest){ oldest=g_sessions[i].created; slot=&g_sessions[i]; }
    }
    if(slot->files) free(slot->files);
    memset(slot,0,sizeof(*slot));
    random_hex(slot->id,32);
    slot->nfiles=nfiles;
    slot->files=(SessionFile*)calloc((size_t)(nfiles>0?nfiles:1),sizeof(SessionFile));
    slot->created=GetTickCount(); slot->used=1;
    LeaveCriticalSection(&g_sessLock);
    return slot;
}
/* Copy out the matching session file (so we don't hold the lock while writing). */
static int session_find_file(const char *sid, const char *fid, const char *token, SessionFile *out){
    int found=0;
    EnterCriticalSection(&g_sessLock);
    for(int i=0;i<MAX_SESSIONS && !found;i++){
        if(!g_sessions[i].used || strcmp(g_sessions[i].id,sid)!=0) continue;
        for(int j=0;j<g_sessions[i].nfiles;j++){
            SessionFile *f=&g_sessions[i].files[j];
            if(strcmp(f->id,fid)==0 && strcmp(f->token,token)==0){
                *out=*f; f->done=1; found=1; break;
            }
        }
    }
    LeaveCriticalSection(&g_sessLock);
    return found;
}

/* Sanitize a received file name (UTF-8) to a safe base name. */
static void sanitize_name(const char *in, char *out, size_t cap){
    const char *base=in?in:"";
    const char *slash=strrchr(base,'/');
    const char *bslash=strrchr(base,'\\');
    if(slash && slash+1>base) base=slash+1;
    if(bslash && bslash+1>base) base=bslash+1;
    size_t o=0;
    for(size_t i=0;base[i] && o+1<cap;i++){
        unsigned char c=(unsigned char)base[i];
        if(c<0x20 || strchr("<>:\"/\\|?*",c)) out[o++]='_';
        else out[o++]=(char)c;
    }
    out[o]=0;
    while(o>0 && (out[o-1]=='.' || out[o-1]==' ')) out[--o]=0;
    if(o==0 || strcmp(out,".")==0 || strcmp(out,"..")==0) copy_str(out,cap,"file");
}
/* Build a unique destination path in the download folder. Returns malloc'd wide path,
   and the final UTF-8 file name in finalName. */
static wchar_t *unique_dest_path(const char *nameU8, char *finalName, size_t finalCap){
    char safe[512]; sanitize_name(nameU8,safe,sizeof(safe));
    char stem[512]; char ext[128]="";
    copy_str(stem,sizeof(stem),safe);
    char *dot=strrchr(stem,'.');
    if(dot && dot!=stem){ copy_str(ext,sizeof(ext),dot); *dot=0; }
    for(int i=0;i<1000;i++){
        char candidate[640];
        if(i==0) snprintf(candidate,sizeof(candidate),"%s%s",stem,ext);
        else snprintf(candidate,sizeof(candidate),"%s (%d)%s",stem,i,ext);
        wchar_t *nameW=u8_to_w(candidate);
        size_t need=wcslen(g_downloadDirW)+wcslen(nameW)+2;
        wchar_t *path=(wchar_t*)malloc(need*sizeof(wchar_t));
        _snwprintf(path,need,L"%s\\%s",g_downloadDirW,nameW);
        free(nameW);
        if(GetFileAttributesW(path)==INVALID_FILE_ATTRIBUTES){
            copy_str(finalName,finalCap,candidate);
            return path;
        }
        free(path);
    }
    copy_str(finalName,finalCap,safe);
    wchar_t *nameW=u8_to_w(safe);
    size_t need=wcslen(g_downloadDirW)+wcslen(nameW)+2;
    wchar_t *path=(wchar_t*)malloc(need*sizeof(wchar_t));
    _snwprintf(path,need,L"%s\\%s",g_downloadDirW,nameW);
    free(nameW);
    return path;
}

/* ---------------- HTTP server ---------------- */
typedef struct {
    SOCKET s;
    char buf[16384];
    int pos, len;
    long long remaining;   /* content-length bytes not yet consumed, -1 if none */
    char *push; int pushPos, pushLen; /* pushed-back bytes (multipart) */
    int chunked;
    char remoteIp[64];
} Conn;

static int conn_fill(Conn *c){
    if(c->pos<c->len) return 1;
    int r=recv(c->s,c->buf,sizeof(c->buf),0);
    if(r<=0) return 0;
    c->pos=0; c->len=r; return 1;
}
static int conn_read_raw(Conn *c, void *dst, int max){
    if(c->push && c->pushPos<c->pushLen){
        int avail=c->pushLen-c->pushPos; int n=avail<max?avail:max;
        memcpy(dst,c->push+c->pushPos,(size_t)n); c->pushPos+=n;
        if(c->pushPos>=c->pushLen){ free(c->push); c->push=NULL; c->pushPos=c->pushLen=0; }
        return n;
    }
    if(c->pos<c->len){
        int avail=c->len-c->pos; int n=avail<max?avail:max;
        memcpy(dst,c->buf+c->pos,(size_t)n); c->pos+=n; return n;
    }
    if(max>=(int)sizeof(c->buf)){
        int r=recv(c->s,(char*)dst,max,0);
        return r<0?0:r;
    }
    if(!conn_fill(c)) return 0;
    return conn_read_raw(c,dst,max);
}
static int conn_read_body(Conn *c, void *dst, int max){
    if(c->remaining<=0) return 0;
    if((long long)max>c->remaining) max=(int)c->remaining;
    int n=conn_read_raw(c,dst,max);
    if(n>0) c->remaining-=n;
    return n;
}
/* Read one line (raw, for headers/chunk sizes). Strips CRLF. Returns length or -1. */
static int conn_read_line(Conn *c, char *dst, int cap){
    int n=0;
    while(n<cap-1){
        char ch;
        int r=conn_read_raw(c,&ch,1);
        if(r<=0){ if(n==0) return -1; break; }
        if(ch=='\n') break;
        if(ch!='\r') dst[n++]=ch;
    }
    dst[n]=0;
    return n;
}
static int conn_read_line_body(Conn *c, char *dst, int cap){
    int n=0;
    while(n<cap-1){
        char ch;
        int r=conn_read_body(c,&ch,1);
        if(r<=0){ if(n==0) return -1; break; }
        if(ch=='\n') break;
        if(ch!='\r') dst[n++]=ch;
    }
    dst[n]=0;
    return n;
}
/* Read whole body into memory (content-length or chunked), capped. */
static char *conn_read_all_body(Conn *c, size_t cap, size_t *outLen){
    StrBuf s; sb_init(&s);
    if(c->chunked){
        char line[64];
        for(;;){
            if(conn_read_line(c,line,sizeof(line))<0) break;
            long sz=strtol(line,NULL,16);
            if(sz<=0){
                /* consume trailers until blank line */
                while(conn_read_line(c,line,sizeof(line))>0) {}
                break;
            }
            long left=sz;
            while(left>0){
                char tmp[8192];
                int want=left>(long)sizeof(tmp)?(int)sizeof(tmp):(int)left;
                int n=conn_read_raw(c,tmp,want);
                if(n<=0) break;
                if(s.len<cap) sb_addn(&s,tmp,(size_t)n);
                left-=n;
            }
            conn_read_line(c,line,sizeof(line)); /* trailing CRLF */
            if(s.len>cap) break;
        }
    } else {
        char tmp[16384]; int n;
        while((n=conn_read_body(c,tmp,sizeof(tmp)))>0){
            if(s.len<cap) sb_addn(&s,tmp,(size_t)n);
            if(s.len>cap) break;
        }
    }
    if(outLen) *outLen=s.len;
    return s.buf;
}
static void http_respond(Conn *c, int status, const char *contentType, const char *body, size_t bodyLen){
    const char *reason = status==200?"OK":status==400?"Bad Request":status==403?"Forbidden":
                         status==404?"Not Found":status==411?"Length Required":
                         status==500?"Internal Server Error":"OK";
    char hdr[512];
    int hlen=snprintf(hdr,sizeof(hdr),
        "HTTP/1.1 %d %s\r\nContent-Type: %s\r\nContent-Length: %zu\r\n"
        "Access-Control-Allow-Origin: *\r\nConnection: close\r\n\r\n",
        status,reason,contentType,bodyLen);
    send_all(c->s,hdr,(size_t)hlen);
    if(bodyLen) send_all(c->s,body,bodyLen);
}
static void http_respond_json(Conn *c, int status, const char *json){
    http_respond(c,status,"application/json",json,strlen(json));
}
static int url_decode_into(const char *in, char *out, size_t cap){
    size_t o=0;
    for(size_t i=0;in[i] && o+1<cap;i++){
        if(in[i]=='%' && isxdigit((unsigned char)in[i+1]) && isxdigit((unsigned char)in[i+2])){
            char hex[3]={in[i+1],in[i+2],0};
            out[o++]=(char)strtol(hex,NULL,16); i+=2;
        } else if(in[i]=='+') out[o++]=' ';
        else out[o++]=in[i];
    }
    out[o]=0;
    return (int)o;
}
static int query_param(const char *query, const char *key, char *out, size_t cap){
    if(!query) return 0;
    size_t klen=strlen(key);
    const char *p=query;
    while(p && *p){
        if(strncmp(p,key,klen)==0 && p[klen]=='='){
            const char *v=p+klen+1;
            const char *e=strchr(v,'&');
            char tmp[1024];
            size_t n=e?(size_t)(e-v):strlen(v);
            if(n>=sizeof(tmp)) n=sizeof(tmp)-1;
            memcpy(tmp,v,n); tmp[n]=0;
            url_decode_into(tmp,out,cap);
            return 1;
        }
        p=strchr(p,'&');
        if(p) p++;
    }
    return 0;
}
static void html_escape_add(StrBuf *s, const char *p){
    for(;p && *p;p++){
        switch(*p){
            case '&': sb_add(s,"&amp;"); break;
            case '<': sb_add(s,"&lt;"); break;
            case '>': sb_add(s,"&gt;"); break;
            case '"': sb_add(s,"&quot;"); break;
            default: sb_addn(s,p,1);
        }
    }
}

static char *web_page_html(void){
    StrBuf s; sb_init(&s);
    sb_add(&s,
"<!DOCTYPE html><html lang=\"en\"><head><meta charset=\"utf-8\">"
"<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">"
"<title>Universal Send</title><style>"
"*{box-sizing:border-box}body{margin:0;font-family:system-ui,Segoe UI,Roboto,sans-serif;"
"background:linear-gradient(135deg,#0b7285,#1971c2);min-height:100vh;display:flex;"
"align-items:center;justify-content:center;padding:20px}"
".card{background:#fff;border-radius:20px;padding:28px;max-width:520px;width:100%;"
"box-shadow:0 18px 50px rgba(0,0,0,.25)}h1{margin:0 0 4px;font-size:26px;color:#0b3b4d}"
".sub{color:#5b7183;margin:0 0 20px}.drop{border:2px dashed #9fc6d8;border-radius:14px;"
"padding:28px 16px;text-align:center;color:#33617a;background:#f2f9fc;cursor:pointer}"
".drop.over{background:#dff2fa;border-color:#0b7285}button{background:#0f766e;color:#fff;"
"border:0;border-radius:12px;padding:12px 20px;font-size:16px;cursor:pointer;width:100%;margin-top:14px}"
"button:disabled{opacity:.55}textarea{width:100%;border:1px solid #cbdbe4;border-radius:12px;"
"padding:12px;font:inherit;min-height:80px;margin-top:18px}#status{margin-top:14px;color:#0b7285;"
"white-space:pre-wrap;word-break:break-word}.foot{margin-top:18px;font-size:12px;color:#8aa3b2;text-align:center}"
"</style></head><body><div class=\"card\"><h1>Universal Send</h1><p class=\"sub\">Send files or text to <b>");
    html_escape_add(&s,g_alias);
    sb_add(&s,
"</b></p><div class=\"drop\" id=\"drop\">Tap to choose files<br>or drop them here"
"<input type=\"file\" id=\"files\" multiple hidden></div>"
"<button id=\"sendBtn\">Send files</button>"
"<textarea id=\"text\" placeholder=\"Type a message...\"></textarea>"
"<button id=\"textBtn\" style=\"background:#1971c2\">Send text</button>"
"<div id=\"status\"></div><div class=\"foot\">Universal Send &middot; Developer: Salman Al Arafat"
"<br>Free and open source &middot; LocalSend protocol compatible</div></div>"
"<script>"
"const drop=document.getElementById('drop'),input=document.getElementById('files'),"
"status=document.getElementById('status');let chosen=[];"
"drop.onclick=()=>input.click();"
"input.onchange=()=>{chosen=[...input.files];show()};"
"['dragover','dragenter'].forEach(e=>drop.addEventListener(e,ev=>{ev.preventDefault();drop.classList.add('over')}));"
"['dragleave','drop'].forEach(e=>drop.addEventListener(e,ev=>{ev.preventDefault();drop.classList.remove('over')}));"
"drop.addEventListener('drop',ev=>{chosen=[...ev.dataTransfer.files];show()});"
"function show(){status.textContent=chosen.length?chosen.map(f=>f.name).join('\\n'):''}"
"async function post(fd,btn){btn.disabled=true;status.textContent='Sending...';"
"try{const r=await fetch('/web-upload',{method:'POST',body:fd});"
"status.textContent=r.ok?'Sent successfully.':'Failed ('+r.status+').';}"
"catch(e){status.textContent='Failed: '+e}btn.disabled=false}"
"document.getElementById('sendBtn').onclick=()=>{if(!chosen.length){status.textContent='Choose a file first.';return}"
"const fd=new FormData();chosen.forEach(f=>fd.append('files',f));"
"post(fd,document.getElementById('sendBtn'))};"
"document.getElementById('textBtn').onclick=()=>{const t=document.getElementById('text').value.trim();"
"if(!t){status.textContent='Type a message first.';return}"
"const fd=new FormData();fd.append('text',t);post(fd,document.getElementById('textBtn'))};"
"</script></body></html>");
    return s.buf;
}

/* Stream body bytes to `file` (or capture to memory) until pattern "\r\n--boundary".
   Returns 1 if pattern found. Consumes the pattern, not what follows. */
static int stream_until_boundary(Conn *c, const char *pattern, HANDLE file,
                                 StrBuf *capture, long long *written){
    size_t plen=strlen(pattern);
    size_t cap=131072, len=0;
    char *buf=(char*)malloc(cap);
    *written=0;
    for(;;){
        /* search */
        if(len>=plen){
            for(size_t i=0;i+plen<=len;i++){
                if(memcmp(buf+i,pattern,plen)==0){
                    if(i>0){
                        if(file!=INVALID_HANDLE_VALUE){ DWORD wr; WriteFile(file,buf,(DWORD)i,&wr,NULL); }
                        if(capture && capture->len<65536) sb_addn(capture,buf,i);
                        *written+=(long long)i;
                    }
                    /* push back the bytes after the pattern into the conn buffer */
                    size_t rest=len-(i+plen);
                    if(rest>0){
                        /* These bytes were already counted against content-length
                           when read; push them back and re-credit remaining. */
                        c->push=(char*)malloc(rest);
                        memcpy(c->push,buf+i+plen,rest);
                        c->pushPos=0; c->pushLen=(int)rest;
                        c->remaining+=(long long)rest;
                    }
                    free(buf);
                    return 1;
                }
            }
        }
        /* flush all but a possible partial pattern at the tail */
        if(len>plen+65536){
            size_t flush=len-plen;
            if(file!=INVALID_HANDLE_VALUE){ DWORD wr; WriteFile(file,buf,(DWORD)flush,&wr,NULL); }
            if(capture && capture->len<65536) sb_addn(capture,buf,flush);
            *written+=(long long)flush;
            memmove(buf,buf+flush,len-flush);
            len-=flush;
        }
        if(len+65536>cap){ cap*=2; buf=(char*)realloc(buf,cap); }
        int n=conn_read_body(c,buf+len,65536);
        if(n<=0){
            if(len>0){
                if(file!=INVALID_HANDLE_VALUE){ DWORD wr; WriteFile(file,buf,(DWORD)len,&wr,NULL); }
                if(capture && capture->len<65536) sb_addn(capture,buf,len);
                *written+=(long long)len;
            }
            free(buf);
            return 0;
        }
        len+=(size_t)n;
    }
}

static void handle_web_upload(Conn *c, const char *contentType){
    const char *b=strstr(contentType,"boundary=");
    if(!b){ http_respond_json(c,400,"{\"error\":\"missing boundary\"}"); return; }
    b+=9;
    char boundary[128]; size_t bi=0;
    if(*b=='"') b++;
    while(b[bi] && b[bi]!='"' && b[bi]!=';' && b[bi]!='\r' && b[bi]!='\n' && bi<sizeof(boundary)-1){
        boundary[bi]=b[bi]; bi++;
    }
    boundary[bi]=0;
    char firstDelim[160], pattern[164];
    snprintf(firstDelim,sizeof(firstDelim),"--%s",boundary);
    snprintf(pattern,sizeof(pattern),"\r\n--%s",boundary);

    /* skip preamble until first delimiter line */
    char line[2048];
    int started=0;
    while(conn_read_line_body(c,line,sizeof(line))>=0){
        if(strncmp(line,firstDelim,strlen(firstDelim))==0){ started=1; break; }
    }
    if(!started){ http_respond_json(c,400,"{\"error\":\"bad multipart\"}"); return; }
    if(strncmp(line+strlen(firstDelim),"--",2)==0){
        http_respond_json(c,200,"{\"ok\":true}"); return;
    }
    int saved=0, texts=0;
    for(;;){
        /* part headers */
        char disposition[2048]=""; 
        int gotBlank=0;
        while(conn_read_line_body(c,line,sizeof(line))>=0){
            if(line[0]==0){ gotBlank=1; break; }
            if(_strnicmp(line,"Content-Disposition:",20)==0)
                copy_str(disposition,sizeof(disposition),line);
        }
        if(!gotBlank) break;
        char filename[512]=""; char fieldname[128]="";
        const char *fn=strstr(disposition,"filename=\"");
        if(fn){
            fn+=10; size_t i=0;
            while(fn[i] && fn[i]!='"' && i<sizeof(filename)-1){ filename[i]=fn[i]; i++; }
            filename[i]=0;
        }
        const char *nm=strstr(disposition,"name=\"");
        if(nm){
            nm+=6; size_t i=0;
            while(nm[i] && nm[i]!='"' && i<sizeof(fieldname)-1){ fieldname[i]=nm[i]; i++; }
            fieldname[i]=0;
        }
        HANDLE file=INVALID_HANDLE_VALUE;
        wchar_t *dest=NULL; char finalName[640]="";
        StrBuf capture; int capturing=0;
        if(filename[0]){
            dest=unique_dest_path(filename,finalName,sizeof(finalName));
            file=CreateFileW(dest,GENERIC_WRITE,0,NULL,CREATE_NEW,FILE_ATTRIBUTE_NORMAL,NULL);
            if(file==INVALID_HANDLE_VALUE)
                logf_("Web upload: could not create file %s",finalName);
        } else if(strcmp(fieldname,"text")==0 || strcmp(fieldname,"message")==0){
            sb_init(&capture); capturing=1;
        }
        long long written=0;
        int found=stream_until_boundary(c,pattern,file,capturing?&capture:NULL,&written);
        if(file!=INVALID_HANDLE_VALUE){
            CloseHandle(file);
            char hs[32]; human_size(written,hs,sizeof(hs));
            logf_("Received via web: %s (%s) from %s",finalName,hs,c->remoteIp);
            saved++;
        }
        if(dest) free(dest);
        if(capturing){
            if(capture.len>0){
                logf_("Text via web from %s: %s",c->remoteIp,capture.buf);
                char fn2[640]; wchar_t *p2=unique_dest_path("message.txt",fn2,sizeof(fn2));
                HANDLE tf=CreateFileW(p2,GENERIC_WRITE,0,NULL,CREATE_NEW,FILE_ATTRIBUTE_NORMAL,NULL);
                if(tf!=INVALID_HANDLE_VALUE){
                    DWORD wr; WriteFile(tf,capture.buf,(DWORD)capture.len,&wr,NULL); CloseHandle(tf);
                }
                free(p2);
                texts++;
            }
            free(capture.buf);
        }
        if(!found) break;
        /* rest of delimiter line: "--" ends, otherwise next part */
        if(conn_read_line_body(c,line,sizeof(line))<0) break;
        if(strncmp(line,"--",2)==0) break;
    }
    logf_("Web upload finished: %d file(s), %d text message(s) from %s",saved,texts,c->remoteIp);
    http_respond_json(c,200,"{\"ok\":true}");
}

static void handle_prepare_upload(Conn *c){
    size_t bodyLen=0;
    char *body=conn_read_all_body(c,4*1024*1024,&bodyLen);
    /* sender info */
    char senderAlias[160]=""; char senderIp[64];
    copy_str(senderIp,sizeof(senderIp),c->remoteIp);
    const char *infoPos=strstr(body,"\"info\"");
    if(infoPos) json_get_string(infoPos,NULL,"alias",senderAlias,sizeof(senderAlias));
    if(!senderAlias[0]) copy_str(senderAlias,sizeof(senderAlias),senderIp);
    /* also learn this device */
    if(infoPos){
        Device d; parse_device_json(infoPos,senderIp,&d);
        if(d.alias[0]) device_add(&d,NULL);
    }
    /* parse files: sequence of "id" ... "fileName" ... "size" ... "preview" */
    SessionFile *files=(SessionFile*)calloc(MAX_SESSION_FILES,sizeof(SessionFile));
    char (*previews)[1024]=(char(*)[1024])calloc(MAX_SESSION_FILES,1024);
    int n=0;
    const char *p=body;
    while(n<MAX_SESSION_FILES){
        const char *idVal=json_find_value(p,NULL,"id");
        if(!idVal) break;
        const char *afterId=NULL;
        char *idStr=(*idVal=='"')?json_parse_string(idVal,&afterId):NULL;
        if(!idStr) break;
        const char *fnVal=json_find_value(afterId,NULL,"fileName");
        if(!fnVal){ free(idStr); break; }
        /* next file's id bounds this entry */
        const char *nextId=json_find_value(afterId,NULL,"id");
        const char *entryEnd=nextId?nextId:NULL;
        SessionFile *f=&files[n];
        copy_str(f->id,sizeof(f->id),idStr); free(idStr);
        json_get_string(afterId,entryEnd,"fileName",f->name,sizeof(f->name));
        json_get_string(afterId,entryEnd,"fileType",f->type,sizeof(f->type));
        f->size=json_get_ll(afterId,entryEnd,"size",0);
        random_hex(f->token,32);
        const char *pv=json_find_value(afterId,entryEnd,"preview");
        if(pv && *pv=='"'){
            char *txt=json_parse_string(pv,NULL);
            if(txt){ copy_str(previews[n],1024,txt); free(txt); }
        }
        n++;
        if(!nextId) break;
        /* advance p to just before next "id" key: find it from afterId */
        const char *keyPos=strstr(afterId,"\"id\"");
        /* skip occurrences that are not keys with string values by moving to nextId-? */
        p=keyPos?keyPos:afterId;
        /* ensure progress: move p to the position of the next id value's key.
           json_find_value(p) must return nextId; scan forward until it does. */
        while(p && json_find_value(p,NULL,"id")!=nextId){
            const char *nxt=strstr(p+1,"\"id\"");
            if(!nxt){ p=NULL; break; }
            p=nxt;
        }
        if(!p) break;
    }
    if(n==0){
        /* Fallback: some clients omit "id" inside each file object;
           the files-map key is the file id. */
        const char *p2=body;
        while(n<MAX_SESSION_FILES){
            const char *fnKey=strstr(p2,"\"fileName\"");
            if(!fnKey) break;
            const char *nextFn=strstr(fnKey+10,"\"fileName\"");
            const char *entryEnd=nextFn?nextFn:NULL;
            SessionFile *f=&files[n];
            snprintf(f->id,sizeof(f->id),"file%d",n+1);
            for(const char *q=fnKey;q>body+2;q--){
                if(q[0]==':' && q[1]=='{' && q[-1]=='"'){
                    const char *start=q-2;
                    while(start>body && *start!='"') start--;
                    if(*start=='"'){
                        char *ks=json_parse_string(start,NULL);
                        if(ks && ks[0] && strcmp(ks,"files")!=0) copy_str(f->id,sizeof(f->id),ks);
                        free(ks);
                    }
                    break;
                }
            }
            json_get_string(fnKey,entryEnd,"fileName",f->name,sizeof(f->name));
            json_get_string(fnKey,entryEnd,"fileType",f->type,sizeof(f->type));
            f->size=json_get_ll(fnKey,entryEnd,"size",0);
            random_hex(f->token,32);
            const char *pv=json_find_value(fnKey,entryEnd,"preview");
            if(pv && *pv=='"'){
                char *txt=json_parse_string(pv,NULL);
                if(txt){ copy_str(previews[n],1024,txt); free(txt); }
            }
            n++;
            p2=fnKey+10;
        }
    }
    if(n==0){
        free(files); free(previews); free(body);
        http_respond_json(c,400,"{\"error\":\"no files\"}");
        return;
    }
    Session *sess=session_create(n);
    EnterCriticalSection(&g_sessLock);
    memcpy(sess->files,files,(size_t)n*sizeof(SessionFile));
    char sessId[64]; copy_str(sessId,sizeof(sessId),sess->id);
    LeaveCriticalSection(&g_sessLock);

    long long total=0; for(int i=0;i<n;i++) total+=files[i].size;
    char hs[32]; human_size(total,hs,sizeof(hs));
    logf_("Incoming from %s: %d file(s), %s total. Accepting automatically.",senderAlias,n,hs);
    for(int i=0;i<n;i++){
        char fh[32]; human_size(files[i].size,fh,sizeof(fh));
        logf_("  - %s (%s)",files[i].name[0]?files[i].name:"(unnamed)",fh);
        if(previews[i][0])
            logf_("Text from %s: %s",senderAlias,previews[i]);
    }
    StrBuf resp; sb_init(&resp);
    sb_add(&resp,"{\"sessionId\":\""); sb_json_escape(&resp,sessId);
    sb_add(&resp,"\",\"files\":{");
    for(int i=0;i<n;i++){
        if(i) sb_add(&resp,",");
        sb_add(&resp,"\""); sb_json_escape(&resp,files[i].id);
        sb_add(&resp,"\":\""); sb_json_escape(&resp,files[i].token); sb_add(&resp,"\"");
    }
    sb_add(&resp,"}}");
    http_respond_json(c,200,resp.buf);
    free(resp.buf); free(files); free(previews); free(body);
}

static void handle_upload(Conn *c, const char *query){
    char sid[128]="", fid[128]="", token[128]="";
    query_param(query,"sessionId",sid,sizeof(sid));
    query_param(query,"fileId",fid,sizeof(fid));
    query_param(query,"token",token,sizeof(token));
    SessionFile f; memset(&f,0,sizeof(f));
    if(!session_find_file(sid,fid,token,&f)){
        logf_("Upload rejected from %s: unknown session/file/token.",c->remoteIp);
        http_respond_json(c,403,"{\"error\":\"invalid session or token\"}");
        return;
    }
    char finalName[640];
    wchar_t *dest=unique_dest_path(f.name[0]?f.name:"file",finalName,sizeof(finalName));
    HANDLE file=CreateFileW(dest,GENERIC_WRITE,0,NULL,CREATE_NEW,FILE_ATTRIBUTE_NORMAL,NULL);
    if(file==INVALID_HANDLE_VALUE){
        logf_("Could not create %s in download folder (error %lu).",finalName,GetLastError());
        free(dest);
        http_respond_json(c,500,"{\"error\":\"cannot create file\"}");
        return;
    }
    long long written=0; int ioError=0;
    if(c->chunked){
        char line[64];
        for(;;){
            if(conn_read_line(c,line,sizeof(line))<0) break;
            long sz=strtol(line,NULL,16);
            if(sz<=0){
                while(conn_read_line(c,line,sizeof(line))>0) {}
                break;
            }
            long left=sz;
            while(left>0){
                char tmp[65536];
                int want=left>(long)sizeof(tmp)?(int)sizeof(tmp):(int)left;
                int rn=conn_read_raw(c,tmp,want);
                if(rn<=0){ ioError=1; break; }
                DWORD wr; if(!WriteFile(file,tmp,(DWORD)rn,&wr,NULL)) ioError=1;
                written+=rn; left-=rn;
            }
            if(ioError) break;
            conn_read_line(c,line,sizeof(line));
        }
    } else if(c->remaining>=0){
        char *tmp=(char*)malloc(65536); int rn;
        while((rn=conn_read_body(c,tmp,65536))>0){
            DWORD wr; if(!WriteFile(file,tmp,(DWORD)rn,&wr,NULL)){ ioError=1; break; }
            written+=rn;
        }
        free(tmp);
    } else {
        CloseHandle(file); DeleteFileW(dest); free(dest);
        http_respond_json(c,411,"{\"error\":\"content-length required\"}");
        return;
    }
    CloseHandle(file);
    char hs[32]; human_size(written,hs,sizeof(hs));
    if(ioError){
        logf_("Receive error for %s after %s.",finalName,hs);
        http_respond_json(c,500,"{\"error\":\"write failed\"}");
    } else {
        logf_("Received: %s (%s) -> %s",finalName,hs,g_downloadDirU8);
        http_respond_json(c,200,"{}");
    }
    free(dest);
}

typedef struct { SOCKET s; char ip[64]; } ClientJob;
static DWORD WINAPI client_thread(LPVOID param){
    ClientJob *job=(ClientJob*)param;
    Conn c; memset(&c,0,sizeof(c));
    c.s=job->s; c.remaining=-1;
    copy_str(c.remoteIp,sizeof(c.remoteIp),job->ip);
    free(job);
    DWORD timeout=120000;
    setsockopt(c.s,SOL_SOCKET,SO_RCVTIMEO,(const char*)&timeout,sizeof(timeout));
    setsockopt(c.s,SOL_SOCKET,SO_SNDTIMEO,(const char*)&timeout,sizeof(timeout));

    char line[4096];
    if(conn_read_line(&c,line,sizeof(line))<0){ closesocket(c.s); return 0; }
    char method[16]="", path[2048]="";
    sscanf(line,"%15s %2047s",method,path);
    char contentType[512]=""; long long contentLength=-1; int chunked=0; int expectContinue=0;
    while(conn_read_line(&c,line,sizeof(line))>0){
        if(_strnicmp(line,"Content-Length:",15)==0) contentLength=strtoll(line+15,NULL,10);
        else if(_strnicmp(line,"Content-Type:",13)==0){
            const char *v=line+13; while(*v==' ') v++;
            copy_str(contentType,sizeof(contentType),v);
        } else if(_strnicmp(line,"Transfer-Encoding:",18)==0){
            if(strstr(line,"chunked")||strstr(line,"Chunked")) chunked=1;
        } else if(_strnicmp(line,"Expect:",7)==0){
            if(strstr(line,"100-continue")||strstr(line,"100-Continue")) expectContinue=1;
        }
    }
    c.remaining=contentLength; c.chunked=chunked;
    if(expectContinue){
        const char *cont="HTTP/1.1 100 Continue\r\n\r\n";
        send_all(c.s,cont,strlen(cont));
    }
    char *query=strchr(path,'?');
    if(query){ *query=0; query++; }

    int isApi = strncmp(path,"/api/localsend/",15)==0;
    if(strcmp(method,"GET")==0 && (strcmp(path,"/")==0 || strcmp(path,"/index.html")==0)){
        char *html=web_page_html();
        http_respond(&c,200,"text/html; charset=utf-8",html,strlen(html));
        free(html);
    } else if(strcmp(method,"POST")==0 && strcmp(path,"/web-upload")==0){
        handle_web_upload(&c,contentType);
    } else if(isApi && strcmp(method,"GET")==0 && strstr(path,"/info")){
        char *json=info_json(0);
        http_respond_json(&c,200,json); free(json);
    } else if(isApi && strcmp(method,"POST")==0 && strstr(path,"/register")){
        size_t bl=0; char *body=conn_read_all_body(&c,65536,&bl);
        Device d; parse_device_json(body,c.remoteIp,&d);
        if(d.alias[0] || d.fingerprint[0]) device_add(&d,NULL);
        free(body);
        char *json=info_json(0);
        http_respond_json(&c,200,json); free(json);
    } else if(isApi && strcmp(method,"POST")==0 && strstr(path,"/prepare-upload")){
        handle_prepare_upload(&c);
    } else if(isApi && strcmp(method,"POST")==0 && strstr(path,"/upload")){
        handle_upload(&c,query);
    } else if(isApi && strcmp(method,"POST")==0 && strstr(path,"/cancel")){
        size_t bl=0; char *body=conn_read_all_body(&c,65536,&bl); free(body);
        logf_("Transfer cancelled by %s.",c.remoteIp);
        http_respond_json(&c,200,"{}");
    } else if(isApi && strstr(path,"/prepare-download")){
        http_respond_json(&c,404,"{\"error\":\"no files shared for download\"}");
    } else {
        http_respond_json(&c,404,"{\"error\":\"not found\"}");
    }
    shutdown(c.s,SD_BOTH);
    closesocket(c.s);
    return 0;
}

static DWORD WINAPI server_thread(LPVOID unused){
    (void)unused;
    SOCKET s=socket(AF_INET,SOCK_STREAM,IPPROTO_TCP);
    if(s==INVALID_SOCKET){ logf_("Server: could not create socket."); return 0; }
    int one=1;
    setsockopt(s,SOL_SOCKET,SO_EXCLUSIVEADDRUSE,(const char*)&one,sizeof(one));
    struct sockaddr_in addr; memset(&addr,0,sizeof(addr));
    addr.sin_family=AF_INET; addr.sin_port=htons(LS_PORT); addr.sin_addr.s_addr=INADDR_ANY;
    if(bind(s,(struct sockaddr*)&addr,sizeof(addr))==SOCKET_ERROR){
        logf_("Server: TCP port %d is busy (error %d). Another app (maybe LocalSend) may be using it. "
              "Receiving will not work until it is closed.",LS_PORT,WSAGetLastError());
        closesocket(s); return 0;
    }
    if(listen(s,32)==SOCKET_ERROR){
        logf_("Server: listen failed (error %d).",WSAGetLastError());
        closesocket(s); return 0;
    }
    logf_("Listening on port %d. Web sharing: http://%s:%d/",LS_PORT,g_localIp,LS_PORT);
    for(;;){
        struct sockaddr_in from; int flen=sizeof(from);
        SOCKET cs=accept(s,(struct sockaddr*)&from,&flen);
        if(cs==INVALID_SOCKET){ Sleep(100); continue; }
        ClientJob *job=(ClientJob*)malloc(sizeof(ClientJob));
        job->s=cs;
        inet_ntop(AF_INET,&from.sin_addr,job->ip,sizeof(job->ip));
        HANDLE h=CreateThread(NULL,0,client_thread,job,0,NULL);
        if(h) CloseHandle(h);
        else { closesocket(cs); free(job); }
    }
    return 0;
}

/* ---------------- sending ---------------- */
static const char *mime_for_name(const char *name){
    const char *dot=strrchr(name,'.');
    if(!dot) return "application/octet-stream";
    dot++;
    struct { const char *ext,*mime; } map[]={
        {"txt","text/plain"},{"jpg","image/jpeg"},{"jpeg","image/jpeg"},{"png","image/png"},
        {"gif","image/gif"},{"webp","image/webp"},{"mp4","video/mp4"},{"mkv","video/x-matroska"},
        {"mp3","audio/mpeg"},{"wav","audio/wav"},{"pdf","application/pdf"},{"zip","application/zip"},
        {"apk","application/vnd.android.package-archive"},{"exe","application/octet-stream"},
        {"doc","application/msword"},{"docx","application/vnd.openxmlformats-officedocument.wordprocessingml.document"},
        {NULL,NULL}
    };
    for(int i=0;map[i].ext;i++) if(_stricmp(dot,map[i].ext)==0) return map[i].mime;
    return "application/octet-stream";
}

typedef struct {
    wchar_t *pathW;      /* NULL for text message */
    char name[512];
    char id[64];
    char type[128];
    long long size;
    char *textBody;      /* for text message */
} SendFile;

typedef struct {
    Device devs[MAX_DEVICES]; int ndev;
    SendFile *files; int nfiles;
    char *text;          /* if set, single text message instead of files */
} SendJob;

static int send_to_device(const Device *dev, SendFile *files, int nfiles, const char *text){
    /* build prepare-upload JSON */
    StrBuf s; sb_init(&s);
    char *info=info_json(0);
    sb_add(&s,"{\"info\":"); sb_add(&s,info); free(info);
    sb_add(&s,",\"files\":{");
    for(int i=0;i<nfiles;i++){
        if(i) sb_add(&s,",");
        sb_add(&s,"\""); sb_json_escape(&s,files[i].id); sb_add(&s,"\":{\"id\":\"");
        sb_json_escape(&s,files[i].id);
        sb_add(&s,"\",\"fileName\":\""); sb_json_escape(&s,files[i].name);
        sb_addf(&s,"\",\"size\":%lld,\"fileType\":\"",files[i].size);
        sb_json_escape(&s,files[i].type);
        sb_add(&s,"\",\"sha256\":null,\"preview\":");
        if(text){ sb_add(&s,"\""); sb_json_escape(&s,text); sb_add(&s,"\""); }
        else sb_add(&s,"null");
        sb_add(&s,"}");
    }
    sb_add(&s,"}}");
    int status=0; char *resp=NULL;
    int ok=http_post_peer(dev,"/api/localsend/v2/prepare-upload","application/json",
                          s.buf,s.len,NULL,0,NULL,&status,&resp);
    free(s.buf);
    if(!ok){
        logf_("Could not reach %s (%s:%d). Check same Wi-Fi and firewall.",dev->alias,dev->ip,dev->port);
        free(resp); return 0;
    }
    if(status==403){ logf_("%s declined the transfer.",dev->alias); free(resp); return 0; }
    if(status==409){ logf_("%s is busy with another transfer.",dev->alias); free(resp); return 0; }
    if(status!=200){
        logf_("%s replied with status %d to prepare-upload.",dev->alias,status);
        free(resp); return 0;
    }
    char sessionId[128]="";
    json_get_string(resp,NULL,"sessionId",sessionId,sizeof(sessionId));
    int sent=0, skipped=0;
    for(int i=0;i<nfiles;i++){
        /* token = value of "<fileId>" in response files map */
        char token[256]="";
        const char *v=json_find_value(resp,NULL,files[i].id);
        if(v && *v=='"'){
            char *t=json_parse_string(v,NULL);
            if(t){ copy_str(token,sizeof(token),t); free(t); }
        }
        if(!token[0] || !sessionId[0]){
            skipped++;
            continue;
        }
        char path[1024];
        snprintf(path,sizeof(path),"/api/localsend/v2/upload?sessionId=%s&fileId=%s&token=%s",
                 sessionId,files[i].id,token);
        char label[768];
        snprintf(label,sizeof(label),"%s to %s",files[i].name,dev->alias);
        Progress prog={label,files[i].size};
        int ustatus=0; char *uresp=NULL;
        int uok;
        if(files[i].textBody){
            uok=http_post_peer(dev,path,"text/plain",files[i].textBody,strlen(files[i].textBody),
                               NULL,0,NULL,&ustatus,&uresp);
        } else {
            uok=http_post_peer(dev,path,"application/octet-stream",NULL,0,
                               files[i].pathW,files[i].size,&prog,&ustatus,&uresp);
        }
        free(uresp);
        char hs[32]; human_size(files[i].size,hs,sizeof(hs));
        if(uok && ustatus==200){
            logf_("Sent %s (%s) to %s.",files[i].name,hs,dev->alias);
            sent++;
        } else {
            logf_("Failed sending %s to %s (status %d).",files[i].name,dev->alias,ustatus);
        }
    }
    free(resp);
    if(sent==0 && skipped>0 && text){
        logf_("Text delivered to %s (preview accepted).",dev->alias);
        return 1;
    }
    if(sent==0 && skipped>0)
        logf_("%s accepted the offer but returned no upload tokens.",dev->alias);
    return sent>0;
}

static DWORD WINAPI send_thread(LPVOID param){
    SendJob *job=(SendJob*)param;
    int success=0;
    for(int d=0;d<job->ndev;d++){
        if(job->text){
            SendFile f; memset(&f,0,sizeof(f));
            copy_str(f.name,sizeof(f.name),"message.txt");
            copy_str(f.type,sizeof(f.type),"text/plain");
            random_hex(f.id,32);
            f.size=(long long)strlen(job->text);
            f.textBody=job->text;
            logf_("Sending text to %s...",job->devs[d].alias);
            if(send_to_device(&job->devs[d],&f,1,job->text)) success++;
        } else {
            logf_("Sending %d file(s) to %s...",job->nfiles,job->devs[d].alias);
            if(send_to_device(&job->devs[d],job->files,job->nfiles,NULL)) success++;
        }
    }
    logf_("Done: delivered to %d of %d device(s).",success,job->ndev);
    for(int i=0;i<job->nfiles;i++) free(job->files[i].pathW);
    free(job->files); free(job->text); free(job);
    InterlockedExchange(&g_sending,0);
    if(g_hwnd) PostMessageW(g_hwnd,WM_APP_SENDDONE,0,0);
    return 0;
}

/* ---------------- UI helpers ---------------- */
static int dpi_scale(HWND hwnd){
    UINT dpi=96;
    typedef UINT (WINAPI *GetDpiForWindow_t)(HWND);
    HMODULE u=GetModuleHandleW(L"user32.dll");
    GetDpiForWindow_t fn=(GetDpiForWindow_t)(void*)GetProcAddress(u,"GetDpiForWindow");
    if(fn && hwnd) dpi=fn(hwnd);
    if(dpi==0) dpi=96;
    return (int)dpi;
}
static int S_(HWND hwnd,int v){ return MulDiv(v,dpi_scale(hwnd),96); }

static void make_fonts(HWND hwnd){
    if(g_font) DeleteObject(g_font);
    if(g_fontBold) DeleteObject(g_fontBold);
    if(g_fontTitle) DeleteObject(g_fontTitle);
    if(g_fontSmall) DeleteObject(g_fontSmall);
    if(g_fontLog) DeleteObject(g_fontLog);
    int dpi=dpi_scale(hwnd);
    g_font=CreateFontW(-MulDiv(10,dpi,72),0,0,0,FW_NORMAL,0,0,0,DEFAULT_CHARSET,
                       OUT_DEFAULT_PRECIS,CLIP_DEFAULT_PRECIS,CLEARTYPE_QUALITY,
                       DEFAULT_PITCH,L"Segoe UI");
    g_fontBold=CreateFontW(-MulDiv(11,dpi,72),0,0,0,FW_SEMIBOLD,0,0,0,DEFAULT_CHARSET,
                       OUT_DEFAULT_PRECIS,CLIP_DEFAULT_PRECIS,CLEARTYPE_QUALITY,
                       DEFAULT_PITCH,L"Segoe UI");
    g_fontTitle=CreateFontW(-MulDiv(22,dpi,72),0,0,0,FW_SEMIBOLD,0,0,0,DEFAULT_CHARSET,
                       OUT_DEFAULT_PRECIS,CLIP_DEFAULT_PRECIS,CLEARTYPE_QUALITY,
                       DEFAULT_PITCH,L"Segoe UI");
    g_fontSmall=CreateFontW(-MulDiv(9,dpi,72),0,0,0,FW_NORMAL,0,0,0,DEFAULT_CHARSET,
                       OUT_DEFAULT_PRECIS,CLIP_DEFAULT_PRECIS,CLEARTYPE_QUALITY,
                       DEFAULT_PITCH,L"Segoe UI");
    g_fontLog=CreateFontW(-MulDiv(9,dpi,72),0,0,0,FW_NORMAL,0,0,0,DEFAULT_CHARSET,
                       OUT_DEFAULT_PRECIS,CLIP_DEFAULT_PRECIS,CLEARTYPE_QUALITY,
                       FIXED_PITCH,L"Consolas");
}

static HWND make_button(HWND parent, int id, const wchar_t *text, int primary){
    HWND b=CreateWindowW(L"BUTTON",text,WS_CHILD|WS_VISIBLE|BS_OWNERDRAW|WS_TABSTOP,
                         0,0,10,10,parent,(HMENU)(INT_PTR)id,g_inst,NULL);
    SetWindowLongPtrW(b,GWLP_USERDATA,primary?1:0);
    SendMessageW(b,WM_SETFONT,(WPARAM)g_font,TRUE);
    return b;
}
static HWND make_label(HWND parent, const wchar_t *text, HFONT font, int id){
    HWND l=CreateWindowW(L"STATIC",text,WS_CHILD|WS_VISIBLE|SS_LEFT,
                         0,0,10,10,parent,(HMENU)(INT_PTR)id,g_inst,NULL);
    SendMessageW(l,WM_SETFONT,(WPARAM)font,TRUE);
    return l;
}
static void draw_button(LPDRAWITEMSTRUCT dis){
    HWND b=dis->hwndItem;
    int primary=(int)GetWindowLongPtrW(b,GWLP_USERDATA);
    int pressed=(dis->itemState&ODS_SELECTED)!=0;
    int disabled=(dis->itemState&ODS_DISABLED)!=0;
    RECT r=dis->rcItem;
    HDC dc=dis->hDC;
    /* background behind rounded corners */
    HBRUSH bg=CreateSolidBrush(RGB(255,255,255));
    FillRect(dc,&r,bg); DeleteObject(bg);
    COLORREF fill = primary ? (pressed?RGB(11,94,89):RGB(15,118,110))
                            : (pressed?RGB(226,238,244):RGB(255,255,255));
    if(disabled) fill=RGB(226,232,238);
    COLORREF border = primary?RGB(11,94,89):RGB(180,205,218);
    HBRUSH fb=CreateSolidBrush(fill);
    HPEN pen=CreatePen(PS_SOLID,1,border);
    HGDIOBJ oldB=SelectObject(dc,fb), oldP=SelectObject(dc,pen);
    int rad=12;
    RoundRect(dc,r.left,r.top,r.right-1,r.bottom-1,rad,rad);
    SelectObject(dc,oldB); SelectObject(dc,oldP);
    DeleteObject(fb); DeleteObject(pen);
    wchar_t text[128]; GetWindowTextW(b,text,128);
    SetBkMode(dc,TRANSPARENT);
    SetTextColor(dc, disabled?RGB(140,155,165):(primary?RGB(255,255,255):RGB(11,59,77)));
    SelectObject(dc,g_font);
    DrawTextW(dc,text,-1,&r,DT_CENTER|DT_VCENTER|DT_SINGLELINE);
    if(dis->itemState&ODS_FOCUS){
        RECT fr=r; InflateRect(&fr,-4,-4);
        DrawFocusRect(dc,&fr);
    }
}

/* refresh device list, preserving check state by fingerprint/ip */
static void refresh_device_list(void){
    if(!g_list) return;
    /* remember checked keys */
    char checkedKeys[MAX_DEVICES][192]; int nChecked=0;
    int count=ListView_GetItemCount(g_list);
    for(int i=0;i<count && nChecked<MAX_DEVICES;i++){
        if(ListView_GetCheckState(g_list,i)){
            wchar_t wkey[192];
            LVITEMW it; memset(&it,0,sizeof(it));
            it.iItem=i; it.mask=LVIF_PARAM;
            ListView_GetItem(g_list,&it);
            (void)wkey;
            /* param stores index into a snapshot copy kept in item text? use subitem address */
            wchar_t addr[128]; ListView_GetItemText(g_list,i,1,addr,128);
            char *a=w_to_u8(addr);
            copy_str(checkedKeys[nChecked],192,a); free(a);
            nChecked++;
        }
    }
    Device devs[MAX_DEVICES];
    int n=device_snapshot(devs,MAX_DEVICES);
    ListView_DeleteAllItems(g_list);
    for(int i=0;i<n;i++){
        wchar_t *aliasW=u8_to_w(devs[i].alias);
        LVITEMW it; memset(&it,0,sizeof(it));
        it.mask=LVIF_TEXT; it.iItem=i; it.pszText=aliasW;
        ListView_InsertItem(g_list,&it);
        free(aliasW);
        char addr[160];
        snprintf(addr,sizeof(addr),"%s:%d",devs[i].ip,devs[i].port);
        wchar_t *addrW=u8_to_w(addr);
        ListView_SetItemText(g_list,i,1,addrW); free(addrW);
        char typeBuf[160];
        snprintf(typeBuf,sizeof(typeBuf),"%s%s%s",
                 devs[i].type[0]?devs[i].type:"device",
                 devs[i].model[0]?" · ":"",devs[i].model);
        wchar_t *typeW=u8_to_w(typeBuf);
        ListView_SetItemText(g_list,i,2,typeW); free(typeW);
        int check=0;
        for(int k=0;k<nChecked;k++) if(strcmp(checkedKeys[k],addr)==0) check=1;
        if(check) ListView_SetCheckState(g_list,i,TRUE);
    }
    /* auto-check the only device */
    if(n==1 && nChecked==0) ListView_SetCheckState(g_list,0,TRUE);
    wchar_t status[512];
    _snwprintf(status,512,L"%d device(s) nearby  •  This PC: %hs  •  Web: http://%hs:%d/",
               n,g_alias,g_localIp,LS_PORT);
    if(g_status) SetWindowTextW(g_status,status);
}

/* collect checked devices; returns count */
static int selected_devices(Device *out, int max){
    Device devs[MAX_DEVICES];
    int n=device_snapshot(devs,MAX_DEVICES);
    int count=ListView_GetItemCount(g_list);
    int out_n=0;
    for(int i=0;i<count && i<n && out_n<max;i++){
        if(ListView_GetCheckState(g_list,i)){
            /* match by address text to be safe against reordering */
            wchar_t addrW[128]; ListView_GetItemText(g_list,i,1,addrW,128);
            char *addr=w_to_u8(addrW);
            for(int j=0;j<n;j++){
                char a2[160]; snprintf(a2,sizeof(a2),"%s:%d",devs[j].ip,devs[j].port);
                if(strcmp(addr,a2)==0){ out[out_n++]=devs[j]; break; }
            }
            free(addr);
        }
    }
    return out_n;
}
static void set_sending_ui(int sending){
    EnableWindow(g_btnSendFile,!sending);
    EnableWindow(g_btnSendText,!sending);
}
static void start_send(SendJob *job){
    if(job->ndev==0){
        logf_("Select at least one device first (tick its checkbox).");
        for(int i=0;i<job->nfiles;i++) free(job->files[i].pathW);
        free(job->files); free(job->text); free(job);
        return;
    }
    if(InterlockedCompareExchange(&g_sending,1,0)!=0){
        logf_("A transfer is already in progress, please wait.");
        for(int i=0;i<job->nfiles;i++) free(job->files[i].pathW);
        free(job->files); free(job->text); free(job);
        return;
    }
    set_sending_ui(1);
    HANDLE h=CreateThread(NULL,0,send_thread,job,0,NULL);
    if(h) CloseHandle(h);
    else { InterlockedExchange(&g_sending,0); set_sending_ui(0); }
}
static void send_files_paths(wchar_t **paths, int npaths){
    SendJob *job=(SendJob*)calloc(1,sizeof(SendJob));
    job->ndev=selected_devices(job->devs,MAX_DEVICES);
    job->files=(SendFile*)calloc((size_t)(npaths>0?npaths:1),sizeof(SendFile));
    job->nfiles=0;
    for(int i=0;i<npaths;i++){
        HANDLE f=CreateFileW(paths[i],GENERIC_READ,FILE_SHARE_READ,NULL,OPEN_EXISTING,
                             FILE_ATTRIBUTE_NORMAL,NULL);
        if(f==INVALID_HANDLE_VALUE){
            char *p=w_to_u8(paths[i]);
            logf_("Cannot open file: %s",p); free(p);
            continue;
        }
        LARGE_INTEGER sz; GetFileSizeEx(f,&sz); CloseHandle(f);
        SendFile *sf=&job->files[job->nfiles++];
        sf->pathW=paths[i]; paths[i]=NULL;
        const wchar_t *base=wcsrchr(sf->pathW,L'\\');
        base=base?base+1:sf->pathW;
        char *name=w_to_u8(base);
        copy_str(sf->name,sizeof(sf->name),name); free(name);
        copy_str(sf->type,sizeof(sf->type),mime_for_name(sf->name));
        random_hex(sf->id,32);
        sf->size=sz.QuadPart;
    }
    for(int i=0;i<npaths;i++) free(paths[i]);
    if(job->nfiles==0){
        logf_("No readable files selected.");
        free(job->files); free(job);
        return;
    }
    start_send(job);
}
static void on_send_file(HWND hwnd){
    static wchar_t buf[65536];
    buf[0]=0;
    OPENFILENAMEW ofn; memset(&ofn,0,sizeof(ofn));
    ofn.lStructSize=sizeof(ofn);
    ofn.hwndOwner=hwnd;
    ofn.lpstrFilter=L"All files\0*.*\0";
    ofn.lpstrFile=buf;
    ofn.nMaxFile=65536;
    ofn.Flags=OFN_EXPLORER|OFN_ALLOWMULTISELECT|OFN_FILEMUSTEXIST|OFN_HIDEREADONLY;
    ofn.lpstrTitle=L"Select file(s) to send";
    if(!GetOpenFileNameW(&ofn)) return;
    /* parse: single = full path; multiple = dir\0name1\0name2\0\0 */
    wchar_t **paths=NULL; int n=0, cap=0;
    wchar_t *first=buf;
    wchar_t *second=first+wcslen(first)+1;
    if(*second==0){
        paths=(wchar_t**)malloc(sizeof(wchar_t*));
        size_t len=wcslen(first)+1;
        paths[0]=(wchar_t*)malloc(len*sizeof(wchar_t));
        memcpy(paths[0],first,len*sizeof(wchar_t));
        n=1;
    } else {
        for(wchar_t *p=second;*p;p+=wcslen(p)+1){
            if(n>=cap){ cap=cap?cap*2:8; paths=(wchar_t**)realloc(paths,(size_t)cap*sizeof(wchar_t*)); }
            size_t need=wcslen(first)+wcslen(p)+2;
            paths[n]=(wchar_t*)malloc(need*sizeof(wchar_t));
            _snwprintf(paths[n],need,L"%s\\%s",first,p);
            n++;
        }
    }
    send_files_paths(paths,n);
    free(paths);
}
static void on_send_text(void){
    int len=GetWindowTextLengthW(g_text);
    if(len<=0){ logf_("Type a message first, then press Send Text."); SetFocus(g_text); return; }
    wchar_t *w=(wchar_t*)malloc(((size_t)len+1)*sizeof(wchar_t));
    GetWindowTextW(g_text,w,len+1);
    char *text=w_to_u8(w); free(w);
    SendJob *job=(SendJob*)calloc(1,sizeof(SendJob));
    job->ndev=selected_devices(job->devs,MAX_DEVICES);
    job->text=text;
    start_send(job);
}

/* ---------------- layout & painting ---------------- */
static HWND g_lblDevices=NULL,g_lblHint=NULL,g_lblText=NULL,g_lblLog=NULL;
static void layout(HWND hwnd){
    RECT rc; GetClientRect(hwnd,&rc);
    int W=rc.right, H=rc.bottom;
    int m=S_(hwnd,16), header=S_(hwnd,92);
    int leftW=S_(hwnd,440);
    if(leftW>W/2) leftW=W/2;
    int top=header+m;
    int bottom=H-S_(hwnd,34);
    g_leftPanel.left=m; g_leftPanel.top=top;
    g_leftPanel.right=m+leftW; g_leftPanel.bottom=bottom;
    g_rightPanel.left=m+leftW+m; g_rightPanel.top=top;
    g_rightPanel.right=W-m; g_rightPanel.bottom=bottom;
    int pad=S_(hwnd,16);
    int lx=g_leftPanel.left+pad, lw=leftW-pad*2;
    int y=g_leftPanel.top+pad;
    MoveWindow(g_lblDevices,lx,y,lw,S_(hwnd,24),TRUE); y+=S_(hwnd,26);
    MoveWindow(g_lblHint,lx,y,lw,S_(hwnd,20),TRUE); y+=S_(hwnd,26);
    int listH=S_(hwnd,190);
    int avail=(g_leftPanel.bottom-pad)-y;
    /* reserve: buttons 44 + text label 24 + text box 70 + send text 44 + gaps */
    int reserve=S_(hwnd,44+10+24+70+10+44);
    if(listH>avail-reserve) listH=avail-reserve;
    if(listH<S_(hwnd,80)) listH=S_(hwnd,80);
    MoveWindow(g_list,lx,y,lw,listH,TRUE); y+=listH+S_(hwnd,10);
    int bw=(lw-S_(hwnd,20))/3;
    MoveWindow(g_btnRefresh,lx,y,bw,S_(hwnd,40),TRUE);
    MoveWindow(g_btnSelectAll,lx+bw+S_(hwnd,10),y,bw,S_(hwnd,40),TRUE);
    MoveWindow(g_btnSendFile,lx+(bw+S_(hwnd,10))*2,y,lw-(bw+S_(hwnd,10))*2,S_(hwnd,40),TRUE);
    y+=S_(hwnd,50);
    MoveWindow(g_lblText,lx,y,lw,S_(hwnd,22),TRUE); y+=S_(hwnd,24);
    MoveWindow(g_text,lx,y,lw,S_(hwnd,64),TRUE); y+=S_(hwnd,74);
    MoveWindow(g_btnSendText,lx,y,lw,S_(hwnd,40),TRUE);

    int rx=g_rightPanel.left+pad, rw=(g_rightPanel.right-g_rightPanel.left)-pad*2;
    int ry=g_rightPanel.top+pad;
    MoveWindow(g_lblLog,rx,ry,rw,S_(hwnd,24),TRUE); ry+=S_(hwnd,30);
    int logH=(g_rightPanel.bottom-pad-S_(hwnd,50))-ry;
    if(logH<S_(hwnd,60)) logH=S_(hwnd,60);
    MoveWindow(g_log,rx,ry,rw,logH,TRUE); ry+=logH+S_(hwnd,10);
    int bw2=(rw-S_(hwnd,10))/2;
    MoveWindow(g_btnDownloads,rx,ry,bw2,S_(hwnd,40),TRUE);
    MoveWindow(g_btnAbout,rx+bw2+S_(hwnd,10),ry,rw-bw2-S_(hwnd,10),S_(hwnd,40),TRUE);

    MoveWindow(g_status,m,H-S_(hwnd,28),W-m*2,S_(hwnd,20),TRUE);
    /* list columns */
    if(g_list){
        int cw=lw-S_(hwnd,8);
        ListView_SetColumnWidth(g_list,0,cw*42/100);
        ListView_SetColumnWidth(g_list,1,cw*33/100);
        ListView_SetColumnWidth(g_list,2,cw*25/100);
    }
    InvalidateRect(hwnd,NULL,TRUE);
}
static void paint_main(HWND hwnd, HDC dc){
    RECT rc; GetClientRect(hwnd,&rc);
    HBRUSH bg=CreateSolidBrush(RGB(241,245,248));
    FillRect(dc,&rc,bg); DeleteObject(bg);
    /* header gradient */
    int header=S_(hwnd,92);
    for(int x=0;x<rc.right;x++){
        double t=rc.right?(double)x/rc.right:0;
        int r=(int)(11+(25-11)*t), g=(int)(114+(113-114)*t), b=(int)(133+(194-133)*t);
        HPEN pen=CreatePen(PS_SOLID,1,RGB(r,g,b));
        HGDIOBJ old=SelectObject(dc,pen);
        MoveToEx(dc,x,0,NULL); LineTo(dc,x,header);
        SelectObject(dc,old); DeleteObject(pen);
    }
    SetBkMode(dc,TRANSPARENT);
    SetTextColor(dc,RGB(255,255,255));
    SelectObject(dc,g_fontTitle);
    RECT tr={S_(hwnd,24),S_(hwnd,14),rc.right-S_(hwnd,24),S_(hwnd,52)};
    DrawTextW(dc,L"Universal Send",-1,&tr,DT_LEFT|DT_SINGLELINE);
    SelectObject(dc,g_font);
    SetTextColor(dc,RGB(214,238,246));
    RECT sr={S_(hwnd,26),S_(hwnd,56),rc.right-S_(hwnd,24),S_(hwnd,84)};
    DrawTextW(dc,L"Send files & text to nearby devices  •  LocalSend compatible  •  Free & open source",
              -1,&sr,DT_LEFT|DT_SINGLELINE);
    /* panels */
    RECT panels[2]={g_leftPanel,g_rightPanel};
    for(int i=0;i<2;i++){
        HBRUSH white=CreateSolidBrush(RGB(255,255,255));
        HPEN pen=CreatePen(PS_SOLID,1,RGB(219,230,237));
        HGDIOBJ ob=SelectObject(dc,white), op=SelectObject(dc,pen);
        RoundRect(dc,panels[i].left,panels[i].top,panels[i].right,panels[i].bottom,
                  S_(hwnd,18),S_(hwnd,18));
        SelectObject(dc,ob); SelectObject(dc,op);
        DeleteObject(white); DeleteObject(pen);
    }
}

/* ---------------- About ---------------- */
static LRESULT CALLBACK about_proc(HWND hwnd, UINT msg, WPARAM wp, LPARAM lp){
    switch(msg){
        case WM_COMMAND:
            if(LOWORD(wp)==1)
                ShellExecuteW(hwnd,L"open",L"https://www.facebook.com/salman.al.arafat",NULL,NULL,SW_SHOWNORMAL);
            else if(LOWORD(wp)==2)
                ShellExecuteW(hwnd,L"open",L"https://www.instagram.com/salman.al.arafat",NULL,NULL,SW_SHOWNORMAL);
            else if(LOWORD(wp)==3 || LOWORD(wp)==IDCANCEL)
                DestroyWindow(hwnd);
            return 0;
        case WM_DRAWITEM:
            draw_button((LPDRAWITEMSTRUCT)lp);
            return TRUE;
        case WM_CTLCOLORSTATIC: {
            HDC dc=(HDC)wp;
            SetBkMode(dc,TRANSPARENT);
            SetTextColor(dc,RGB(23,51,68));
            return (LRESULT)GetStockObject(WHITE_BRUSH);
        }
        case WM_ERASEBKGND: {
            RECT rc; GetClientRect(hwnd,&rc);
            FillRect((HDC)wp,&rc,(HBRUSH)GetStockObject(WHITE_BRUSH));
            return 1;
        }
        case WM_CLOSE: DestroyWindow(hwnd); return 0;
        case WM_DESTROY: return 0; /* modal loop in show_about breaks on IsWindow */
    }
    return DefWindowProcW(hwnd,msg,wp,lp);
}
static void show_about(HWND parent){
    static int registered=0;
    if(!registered){
        WNDCLASSW wc; memset(&wc,0,sizeof(wc));
        wc.lpfnWndProc=about_proc;
        wc.hInstance=g_inst;
        wc.lpszClassName=L"UniversalSendAbout";
        wc.hCursor=LoadCursor(NULL,IDC_ARROW);
        wc.hbrBackground=(HBRUSH)GetStockObject(WHITE_BRUSH);
        RegisterClassW(&wc);
        registered=1;
    }
    int w=S_(parent,480), h=S_(parent,430);
    RECT pr; GetWindowRect(parent,&pr);
    int x=pr.left+((pr.right-pr.left)-w)/2, y=pr.top+((pr.bottom-pr.top)-h)/2;
    HWND dlg=CreateWindowExW(WS_EX_DLGMODALFRAME,L"UniversalSendAbout",L"About Universal Send",
        WS_POPUP|WS_CAPTION|WS_SYSMENU,x,y,w,h,parent,NULL,g_inst,NULL);
    if(!dlg) return;
    int pad=S_(parent,24), cw=w-pad*2, yy=S_(parent,20);
    HWND t=make_label(dlg,L"Universal Send",g_fontTitle,0);
    MoveWindow(t,pad,yy,cw,S_(parent,40),TRUE); yy+=S_(parent,44);
    wchar_t body[1024];
    _snwprintf(body,1024,
        L"Version %hs\r\n\r\n"
        L"Developer: Salman Al Arafat\r\n"
        L"Free and Open Source\r\n\r\n"
        L"Send files and text between your phone and PC over your "
        L"local Wi-Fi network. No internet or account needed.\r\n\r\n"
        L"Compatible with the LocalSend protocol v2. "
        L"Credit to the LocalSend project (localsend.org). "
        L"This app is an independent implementation and is not "
        L"affiliated with LocalSend.",APP_VERSION);
    HWND b=CreateWindowW(L"STATIC",body,WS_CHILD|WS_VISIBLE|SS_LEFT,
                         pad,yy,cw,S_(parent,190),dlg,NULL,g_inst,NULL);
    SendMessageW(b,WM_SETFONT,(WPARAM)g_font,TRUE);
    yy+=S_(parent,198);
    int bw=(cw-S_(parent,12))/2;
    HWND fb=make_button(dlg,1,L"Facebook",1);
    MoveWindow(fb,pad,yy,bw,S_(parent,42),TRUE);
    HWND ig=make_button(dlg,2,L"Instagram",0);
    MoveWindow(ig,pad+bw+S_(parent,12),yy,cw-bw-S_(parent,12),S_(parent,42),TRUE);
    yy+=S_(parent,54);
    HWND close=make_button(dlg,3,L"Close",0);
    MoveWindow(close,pad,yy,cw,S_(parent,42),TRUE);
    EnableWindow(parent,FALSE);
    ShowWindow(dlg,SW_SHOW);
    UpdateWindow(dlg);
    MSG msg;
    while(GetMessageW(&msg,NULL,0,0)>0){
        if(msg.message==WM_KEYDOWN && msg.wParam==VK_ESCAPE && msg.hwnd==dlg){
            DestroyWindow(dlg); continue;
        }
        if(!IsDialogMessageW(dlg,&msg)){
            TranslateMessage(&msg);
            DispatchMessageW(&msg);
        }
        if(!IsWindow(dlg)) break;
    }
    EnableWindow(parent,TRUE);
    SetForegroundWindow(parent);
}

/* ---------------- main window ---------------- */
static LRESULT CALLBACK wnd_proc(HWND hwnd, UINT msg, WPARAM wp, LPARAM lp){
    switch(msg){
        case WM_CREATE: {
            g_hwnd=hwnd;
            make_fonts(hwnd);
            g_lblDevices=make_label(hwnd,L"Nearby devices",g_fontBold,0);
            g_lblHint=make_label(hwnd,L"Tick one or more devices, then send. Same Wi-Fi required.",g_fontSmall,0);
            g_list=CreateWindowExW(WS_EX_CLIENTEDGE,WC_LISTVIEWW,L"",
                WS_CHILD|WS_VISIBLE|LVS_REPORT|LVS_SHOWSELALWAYS|LVS_SINGLESEL,
                0,0,10,10,hwnd,(HMENU)IDC_LIST,g_inst,NULL);
            ListView_SetExtendedListViewStyle(g_list,
                LVS_EX_CHECKBOXES|LVS_EX_FULLROWSELECT|LVS_EX_DOUBLEBUFFER);
            const wchar_t *cols[3]={L"Device",L"Address",L"Type"};
            for(int i=0;i<3;i++){
                LVCOLUMNW col; memset(&col,0,sizeof(col));
                col.mask=LVCF_TEXT|LVCF_WIDTH;
                col.pszText=(LPWSTR)cols[i];
                col.cx=120;
                ListView_InsertColumn(g_list,i,&col);
            }
            SendMessageW(g_list,WM_SETFONT,(WPARAM)g_font,TRUE);
            g_btnRefresh=make_button(hwnd,IDC_REFRESH,L"Refresh",0);
            g_btnSelectAll=make_button(hwnd,IDC_SELECTALL,L"Select All",0);
            g_btnSendFile=make_button(hwnd,IDC_SENDFILE,L"Send File",1);
            g_lblText=make_label(hwnd,L"Send a text message",g_fontBold,0);
            g_text=CreateWindowExW(WS_EX_CLIENTEDGE,L"EDIT",L"",
                WS_CHILD|WS_VISIBLE|WS_TABSTOP|ES_MULTILINE|ES_AUTOVSCROLL|WS_VSCROLL,
                0,0,10,10,hwnd,(HMENU)IDC_TEXT,g_inst,NULL);
            SendMessageW(g_text,WM_SETFONT,(WPARAM)g_font,TRUE);
            SendMessageW(g_text,EM_SETCUEBANNER,TRUE,(LPARAM)L"Type your message here...");
            g_btnSendText=make_button(hwnd,IDC_SENDTEXT,L"Send Text",1);
            g_lblLog=make_label(hwnd,L"Activity",g_fontBold,0);
            g_log=CreateWindowExW(WS_EX_CLIENTEDGE,L"EDIT",L"",
                WS_CHILD|WS_VISIBLE|ES_MULTILINE|ES_READONLY|ES_AUTOVSCROLL|WS_VSCROLL,
                0,0,10,10,hwnd,(HMENU)IDC_LOG,g_inst,NULL);
            SendMessageW(g_log,WM_SETFONT,(WPARAM)g_fontLog,TRUE);
            g_btnDownloads=make_button(hwnd,IDC_DOWNLOADS,L"Open Downloads",0);
            g_btnAbout=make_button(hwnd,IDC_ABOUT,L"About",0);
            g_status=make_label(hwnd,L"",g_fontSmall,IDC_STATUS);
            DragAcceptFiles(hwnd,TRUE);
            layout(hwnd);
            refresh_device_list();
            return 0;
        }
        case WM_SIZE:
            layout(hwnd);
            return 0;
        case WM_GETMINMAXINFO: {
            MINMAXINFO *mmi=(MINMAXINFO*)lp;
            mmi->ptMinTrackSize.x=S_(hwnd,880);
            mmi->ptMinTrackSize.y=S_(hwnd,620);
            return 0;
        }
        case WM_DPICHANGED: {
            RECT *r=(RECT*)lp;
            SetWindowPos(hwnd,NULL,r->left,r->top,r->right-r->left,r->bottom-r->top,
                         SWP_NOZORDER|SWP_NOACTIVATE);
            make_fonts(hwnd);
            HWND ctrls[]={g_lblDevices,g_lblHint,g_list,g_btnRefresh,g_btnSelectAll,
                          g_btnSendFile,g_lblText,g_text,g_btnSendText,g_lblLog,g_log,
                          g_btnDownloads,g_btnAbout,g_status};
            for(size_t i=0;i<sizeof(ctrls)/sizeof(ctrls[0]);i++)
                if(ctrls[i]) SendMessageW(ctrls[i],WM_SETFONT,
                    (WPARAM)(ctrls[i]==g_log?g_fontLog:
                             (ctrls[i]==g_lblDevices||ctrls[i]==g_lblText||ctrls[i]==g_lblLog)?g_fontBold:
                             (ctrls[i]==g_lblHint||ctrls[i]==g_status)?g_fontSmall:g_font),TRUE);
            layout(hwnd);
            return 0;
        }
        case WM_PAINT: {
            PAINTSTRUCT ps;
            HDC dc=BeginPaint(hwnd,&ps);
            paint_main(hwnd,dc);
            EndPaint(hwnd,&ps);
            return 0;
        }
        case WM_ERASEBKGND:
            return 1;
        case WM_CTLCOLORSTATIC: {
            HDC dc=(HDC)wp;
            SetBkMode(dc,TRANSPARENT);
            if((HWND)lp==g_status) SetTextColor(dc,RGB(90,115,130));
            else if((HWND)lp==g_lblHint) SetTextColor(dc,RGB(90,115,130));
            else SetTextColor(dc,RGB(11,59,77));
            return (LRESULT)GetStockObject(NULL_BRUSH);
        }
        case WM_DRAWITEM:
            draw_button((LPDRAWITEMSTRUCT)lp);
            return TRUE;
        case WM_APP_LOG: {
            char *line=(char*)wp;
            if(line && g_log){
                wchar_t *w=u8_to_w(line);
                int len=GetWindowTextLengthW(g_log);
                if(len>200000){
                    SendMessageW(g_log,EM_SETSEL,0,100000);
                    SendMessageW(g_log,EM_REPLACESEL,FALSE,(LPARAM)L"");
                    len=GetWindowTextLengthW(g_log);
                }
                SendMessageW(g_log,EM_SETSEL,len,len);
                SendMessageW(g_log,EM_REPLACESEL,FALSE,(LPARAM)w);
                SendMessageW(g_log,EM_SCROLLCARET,0,0);
                free(w);
            }
            free(line);
            return 0;
        }
        case WM_APP_DEVICES:
            refresh_device_list();
            return 0;
        case WM_APP_SENDDONE:
            set_sending_ui(0);
            return 0;
        case WM_DROPFILES: {
            HDROP drop=(HDROP)wp;
            UINT count=DragQueryFileW(drop,0xFFFFFFFF,NULL,0);
            wchar_t **paths=(wchar_t**)calloc(count?count:1,sizeof(wchar_t*));
            int n=0;
            for(UINT i=0;i<count;i++){
                UINT len=DragQueryFileW(drop,i,NULL,0);
                wchar_t *p=(wchar_t*)malloc(((size_t)len+1)*sizeof(wchar_t));
                DragQueryFileW(drop,i,p,len+1);
                DWORD attr=GetFileAttributesW(p);
                if(attr!=INVALID_FILE_ATTRIBUTES && !(attr&FILE_ATTRIBUTE_DIRECTORY))
                    paths[n++]=p;
                else free(p);
            }
            DragFinish(drop);
            if(n>0) send_files_paths(paths,n);
            else logf_("Drop files (not folders) to send them to the selected device(s).");
            free(paths);
            return 0;
        }
        case WM_COMMAND:
            switch(LOWORD(wp)){
                case IDC_REFRESH: {
                    logf_("Searching for nearby devices...");
                    HANDLE h=CreateThread(NULL,0,announce_burst_thread,NULL,0,NULL);
                    if(h) CloseHandle(h);
                    break;
                }
                case IDC_SELECTALL: {
                    int count=ListView_GetItemCount(g_list);
                    int allChecked=count>0;
                    for(int i=0;i<count;i++) if(!ListView_GetCheckState(g_list,i)) allChecked=0;
                    for(int i=0;i<count;i++) ListView_SetCheckState(g_list,i,!allChecked);
                    SetWindowTextW(g_btnSelectAll,allChecked?L"Select All":L"Clear All");
                    break;
                }
                case IDC_SENDFILE: on_send_file(hwnd); break;
                case IDC_SENDTEXT: on_send_text(); break;
                case IDC_DOWNLOADS:
                    ShellExecuteW(hwnd,L"open",g_downloadDirW,NULL,NULL,SW_SHOWNORMAL);
                    break;
                case IDC_ABOUT: show_about(hwnd); break;
            }
            return 0;
        case WM_DESTROY:
            PostQuitMessage(0);
            return 0;
    }
    return DefWindowProcW(hwnd,msg,wp,lp);
}

/* ---------------- init ---------------- */
static void init_identity(void){
    wchar_t nameW[MAX_COMPUTERNAME_LENGTH+1];
    DWORD n=MAX_COMPUTERNAME_LENGTH+1;
    if(GetComputerNameW(nameW,&n) && nameW[0]){
        char *u=w_to_u8(nameW);
        copy_str(g_alias,sizeof(g_alias),u); free(u);
    }
    /* stable fingerprint from computer name + volume serial + user name */
    DWORD serial=0;
    GetVolumeInformationW(L"C:\\",NULL,0,&serial,NULL,NULL,NULL,0);
    wchar_t userW[256]; DWORD un=256;
    if(!GetUserNameW(userW,&un)) userW[0]=0;
    char seed[512];
    char *userU=w_to_u8(userW);
    snprintf(seed,sizeof(seed),"%s|%lu|%s|UniversalSend",g_alias,(unsigned long)serial,userU);
    free(userU);
    unsigned int h1=2166136261u,h2=42424242u,h3=987654321u,h4=13579u;
    for(const char *p=seed;*p;p++){
        h1=(h1^(unsigned char)*p)*16777619u;
        h2=(h2*31u)+(unsigned char)*p;
        h3=(h3^(unsigned char)*p)*2654435761u; h3=(h3<<5)|(h3>>27);
        h4=(h4*131u)^(unsigned char)*p;
    }
    snprintf(g_fingerprint,sizeof(g_fingerprint),"%08x%08x%08x%08x",h1,h2,h3,h4);
    pick_local_ip();
    /* Downloads\UniversalSend */
    const wchar_t *profile=_wgetenv(L"USERPROFILE");
    if(profile && profile[0])
        _snwprintf(g_downloadDirW,MAX_PATH*2,L"%s\\Downloads\\UniversalSend",profile);
    else
        _snwprintf(g_downloadDirW,MAX_PATH*2,L"C:\\Users\\Public\\Downloads\\UniversalSend");
    /* create parent then folder */
    wchar_t parent[MAX_PATH*2];
    wcsncpy(parent,g_downloadDirW,MAX_PATH*2-1); parent[MAX_PATH*2-1]=0;
    wchar_t *slash=wcsrchr(parent,L'\\');
    if(slash){ *slash=0; CreateDirectoryW(parent,NULL); }
    CreateDirectoryW(g_downloadDirW,NULL);
    char *du=w_to_u8(g_downloadDirW);
    copy_str(g_downloadDirU8,sizeof(g_downloadDirU8),du); free(du);
}

int WINAPI WinMain(HINSTANCE inst, HINSTANCE prev, LPSTR cmd, int show){
    (void)prev; (void)cmd;
    g_inst=inst;
    HANDLE mutex=CreateMutexW(NULL,TRUE,L"UniversalSend_SingleInstance_Mutex");
    if(mutex && GetLastError()==ERROR_ALREADY_EXISTS){
        HWND existing=FindWindowW(L"UniversalSendMain",APP_NAME);
        if(existing){
            if(IsIconic(existing)) ShowWindow(existing,SW_RESTORE);
            SetForegroundWindow(existing);
        }
        return 0;
    }
    InitializeCriticalSection(&g_devLock);
    InitializeCriticalSection(&g_sessLock);
    WSADATA wsa;
    WSAStartup(MAKEWORD(2,2),&wsa);
    INITCOMMONCONTROLSEX icc={sizeof(icc),ICC_LISTVIEW_CLASSES};
    InitCommonControlsEx(&icc);
    init_identity();

    WNDCLASSW wc; memset(&wc,0,sizeof(wc));
    wc.lpfnWndProc=wnd_proc;
    wc.hInstance=inst;
    wc.lpszClassName=L"UniversalSendMain";
    wc.hCursor=LoadCursor(NULL,IDC_ARROW);
    wc.hIcon=LoadIconW(inst,MAKEINTRESOURCEW(1));
    if(!wc.hIcon) wc.hIcon=LoadIcon(NULL,IDI_APPLICATION);
    wc.hbrBackground=NULL;
    RegisterClassW(&wc);

    int dpi=96;
    HDC screen=GetDC(NULL);
    if(screen){ dpi=GetDeviceCaps(screen,LOGPIXELSX); ReleaseDC(NULL,screen); }
    int w=MulDiv(980,dpi,96), h=MulDiv(680,dpi,96);
    int x=(GetSystemMetrics(SM_CXSCREEN)-w)/2, y=(GetSystemMetrics(SM_CYSCREEN)-h)/2;
    HWND hwnd=CreateWindowExW(0,L"UniversalSendMain",APP_NAME,
        WS_OVERLAPPEDWINDOW,x,y,w,h,NULL,NULL,inst,NULL);
    if(!hwnd) return 1;
    ShowWindow(hwnd,show);
    UpdateWindow(hwnd);

    HANDLE th;
    th=CreateThread(NULL,0,server_thread,NULL,0,NULL); if(th) CloseHandle(th);
    th=CreateThread(NULL,0,discovery_thread,NULL,0,NULL); if(th) CloseHandle(th);
    th=CreateThread(NULL,0,announce_thread,NULL,0,NULL); if(th) CloseHandle(th);

    logf_("Welcome to Universal Send. This PC is \"%s\" (%s).",g_alias,g_localIp);
    logf_("Received files are saved to %s",g_downloadDirU8);
    logf_("Tip: drag & drop files onto this window to send them to ticked device(s).");
    logf_("Firewall: if Windows asks, allow Universal Send on Private networks. "
          "If no devices appear, check that both devices are on the same Wi-Fi, "
          "allow port %d (TCP+UDP) in Windows Firewall, and turn off VPN / AP isolation.",LS_PORT);
    logf_("Searching for nearby devices...");

    MSG msg;
    while(GetMessageW(&msg,NULL,0,0)>0){
        if(!IsDialogMessageW(hwnd,&msg)){
            TranslateMessage(&msg);
            DispatchMessageW(&msg);
        }
    }
    WSACleanup();
    return (int)msg.wParam;
}

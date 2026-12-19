package com.salmanalarafat.universalsend;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.SweepGradient;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.net.wifi.WifiManager;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.DocumentsContract;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Base64;
import android.util.Log;
import android.util.Size;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.ViewOutlineProvider;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.view.animation.PathInterpolator;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.DatagramPacket;
import java.net.HttpURLConnection;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.MulticastSocket;
import java.net.NetworkInterface;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URL;
import java.net.URLDecoder;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.math.BigInteger;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.Signature;
import java.security.KeyStore;
import java.security.MessageDigest;
import java.security.Principal;
import java.security.PrivateKey;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;
import java.security.cert.CertificateException;
import java.security.SecureRandom;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.cert.X509Certificate;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import javax.net.ssl.KeyManager;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.X509ExtendedKeyManager;
import javax.net.ssl.SSLEngine;
import javax.net.ssl.SSLEngineResult;
import javax.net.ssl.SSLSocket;
import javax.security.auth.x500.X500Principal;
import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

/**
 * Universal Send — fast, private file sharing on your local network.
 * Compatible with the LocalSend protocol v2 (open source, Apache License 2.0).
 * LocalSend was created by Tien Do Nam (@Tienisto).
 * Universal Send is an independent app by Salman Al Arafat and is not
 * affiliated with or endorsed by the LocalSend project.
 */
public class MainActivity extends Activity {
    private static final String TAG = "UniversalSend";
    private static final String MULTICAST = "224.0.0.167";
    private static final Charset UTF8 = Charset.forName("UTF-8");
    private static final int REQ_FILE = 42, REQ_MEDIA = 43, REQ_FOLDER = 44, REQ_SAVE_FOLDER = 45, REQ_WEB_SHARE = 46;
    private static final String VERSION = "10.0";
    private static final String CERT_ALIAS = "universal_send_client_cert";

    // Material icon codepoints (Material Icons by Google, Apache License 2.0)
    private static final String IC_WIFI = "\ue63e", IC_SEND = "\ue163", IC_SETTINGS = "\ue8b8",
            IC_HISTORY = "\ue889", IC_INFO = "\ue88e", IC_FILE = "\ue24d", IC_MEDIA = "\ue413",
            IC_PASTE = "\ue14f", IC_TEXT = "\ue262", IC_FOLDER = "\ue2c7", IC_APPS = "\ue5c3",
            IC_REFRESH = "\ue5d5", IC_HEART = "\ue87d", IC_HEART_O = "\ue87e", IC_LAPTOP = "\ue31e",
            IC_PHONE = "\ue32c", IC_BACK = "\ue5c4", IC_COPY = "\ue14d", IC_QR = "\uef6b",
            IC_MONITOR = "\uef5b", IC_VERIFIED = "\ue8e8", IC_SEARCH = "\ue8b6", IC_DOTS = "\ue5d4",
            IC_GLOBE = "\ue80b", IC_CHECK = "\ue5ca", IC_CLOSE = "\ue5cd", IC_ADD = "\ue145",
            IC_DELETE = "\ue872", IC_EDIT = "\ue3c9", IC_LINK = "\ue157", IC_LOCK = "\ue897",
            IC_OPEN = "\ue89e", IC_DROP = "\ue5c5", IC_SWAP = "\ue8d4", IC_GROUP = "\ue7ef",
            IC_COMPUTER = "\ue30a", IC_TABLET = "\ue32f", IC_TV = "\ue333", IC_ANDROID = "\ue859",
            IC_NEAR = "\ue569", IC_SHIELD = "\ue9e0", IC_RESTART = "\uf053", IC_STOP = "\ue047",
            IC_PLAY = "\ue037", IC_DOWNLOAD = "\uf090", IC_UPLOAD = "\uf09b", IC_BUG = "\ue868",
            IC_DOC = "\ue873", IC_STAR = "\ue838", IC_DEVICES = "\ue1b1", IC_KEY = "\ue73c";

    private final Handler ui = new Handler(Looper.getMainLooper());
    private final ExecutorService pool = Executors.newCachedThreadPool();
    private final ThreadLocal<Boolean> connKeepAlive = new ThreadLocal<Boolean>();
    private final Map<String, Device> devices = new ConcurrentHashMap<String, Device>();
    private final Map<String, Session> sessions = new ConcurrentHashMap<String, Session>();
    private final List<Uri> pendingUris = new ArrayList<Uri>();
    private final List<File> pendingFiles = new ArrayList<File>();
    private String pendingText = null;
    private volatile boolean webShareActive = false;
    private volatile List<Uri> webSharedUris = new ArrayList<Uri>();
    private volatile List<File> webSharedFiles = new ArrayList<File>();
    private volatile String webSharedText = null;
    private final java.util.Set<String> webDlDone =
            Collections.synchronizedSet(new java.util.HashSet<String>());
    private LinearLayout webSendRow;
    private LinearLayout webSendBtn;
    private View webSendIcon;
    private TextView webSendLabel;
    private Runnable webSendAnim;
    private int webSendPhase = 0;
    private float webPlaneAngle = -90f; // idle/original position: top of orbit
    // Active web links: MULTIPLE links can be active at the same time
    // (main LocalSend link + alternatives). The set persists across
    // panel reopenings and app restarts (ports saved in prefs); tapping
    // a link toggles only that link. lastActiveWebLink is the most
    // recently activated one, used by Show QR Code / Copy Link.
    private final java.util.Set<String> activeWebLinks =
            Collections.synchronizedSet(new java.util.LinkedHashSet<String>());
    private String lastActiveWebLink = null;
    private boolean activeLinksLoaded = false;
    private final List<View> linkCardViews = new ArrayList<View>();
    private final List<String> linkCardUrls = new ArrayList<String>();
    private final List<View> linkActiveBadges = new ArrayList<View>();
    private final StringBuilder activityLog = new StringBuilder();

    private SharedPreferences prefs;
    private String alias, fingerprint;
    private int port = 53317;
    private volatile boolean running = false, serverUp = false;
    private ServerSocket serverSocket;
    // Alternative web links: same local IP as the main LocalSend link,
    // different ports. The server really listens on each of these ports
    // and serves the exact same web page / handler as the main port, so
    // every alternative link genuinely works in a browser. Total links
    // shown = 5 (main + 4 alternatives).
    private final List<ServerSocket> altServerSockets =
            Collections.synchronizedList(new ArrayList<ServerSocket>());
    private volatile List<Integer> altPorts = new ArrayList<Integer>();
    private MulticastSocket multicastSocket;
    private WifiManager.MulticastLock multicastLock;
    private long lastMulticastReply = 0;

    // theme
    private boolean dark = true;
    private int bg, surface, card, cardHi, ink, muted, accent, accentSoft, accentText, onAccent, divider;
    private Typeface fontReg, fontSemi, fontBold, fontIcons;

    // navigation (persistent host + bottom nav; main-tab pages are cached and
    // reused so tab switches / file selection never rebuild the whole screen)
    private FrameLayout rootFrame, hostFrame, navBar;
    private View navScrim;
    private LinearLayout navRow;
    private View navPill;
    private int pillColor;
    private android.animation.ValueAnimator pillAnimator;
    private float lensEnergy = 0f; // 0 rest, 1 mid-switch/drag (chromatic lens)
    private Bitmap navBackdrop = null; // blurred snapshot behind floating capsule
    private long navBackdropAt = 0;
    private int navBackdropScrollY = 0; // scroll pos at capture, for smooth offset
    private String navBackdropPage = null; private int navBackdropBg = 0; private Runnable navBackdropIdle;
    private boolean navScrollHooked = false;
    private boolean lensPressed = false;
    private int lastNavWidth = 0;
    private final TextView[] navIcons = new TextView[3];
    private final TextView[] navLabels = new TextView[3];
    private final String[] tabNames = {"receive", "send", "settings"};
    private LinearLayout contentBox;
    private ScrollView currentScroll;
    private final Map<String, ScrollView> cachedScroll = new HashMap<String, ScrollView>();
    private final Map<String, LinearLayout> cachedContent = new HashMap<String, LinearLayout>();
    private final Map<String, Integer> cachedThemeVer = new HashMap<String, Integer>();
    private final Map<String, Integer> scrollPos = new HashMap<String, Integer>();
    private int themeVersion = 1;
    private LinearLayout previewHost;
    private String previewSignature = null;
    private final java.util.Set<String> seenPreviewKeys = new HashSet<String>();
    // sending overlay state
    private FrameLayout sendOverlay;
    private TextView sendTitle, sendSub, sendInfo, sendPct;
    private View sendAnimView, sendBarFill, sendBarTrack;
    private volatile boolean sendCancelled = false;
    private volatile HttpURLConnection activeUpload = null;
    private volatile HttpURLConnection activePrep = null;
    private volatile Device activeSendTarget = null;
    private volatile String activeSendSessionId = null;
    private volatile int sendState = 0; // 0 active, 1 success, 2 cancelled
    private volatile boolean sendCancelFromFront=false;
    private volatile long sendCancelStartMs=0;
    private View sendCancelBtn, recvCancelBtn;
    private volatile long sendTotalBytes = 0, sendDoneBytes = 0, sendStartMs = 0;
    private volatile int sendPendingPin = 0;
    private long lastSendUiMs = 0;
    private FrameLayout recvOverlay;
    private TextView recvTitle, recvSub, recvPct;
    private View recvAnimView, recvBarFill, recvBarTrack;
    private volatile long recvTotalBytes=0, recvDoneBytes=0, recvStartMs=0;
    private volatile int recvRemaining=0;
    private long lastRecvUiMs=0;
    private volatile boolean recvCancelled=false;
    private volatile int recvState=0; // 0 active, 1 success, 2 cancelled
    private volatile boolean recvCancelFromFront=false;
    private volatile long recvCancelStartMs=0;
    private volatile String activeRecvSessionId=null;
    private volatile Device lastRecvSender=null;
    private volatile boolean recvTransferActive=false;
    private volatile boolean recvCountInSaveStream=true; // web upload counts bytes while streaming to temp file
    private final Set<Socket> activeRecvSockets =
            Collections.synchronizedSet(new HashSet<Socket>());
    private boolean resumedOnce=false;
    private TextView receiveName, receiveStatus;
    private boolean ipRevealed = false;
    private String deviceSignature = null;
    private boolean devicesUpdatePending = false;
    private final Map<String, Bitmap> thumbCache = new java.util.LinkedHashMap<String, Bitmap>();
    private String page = "receive";
    private Device pageDevice = null;
    static class NavEntry { String name; Device device; NavEntry(String n, Device d) { name = n; device = d; } }
    private final List<NavEntry> navStack = new ArrayList<NavEntry>();
    private LinearLayout deviceListBox;
    private TextView selectionLabel, groupBtnLabel;
    private LinearLayout groupBtn;
    private boolean appsMulti = false, appsExcludeSystem = true, appsExcludeNonLaunch = true;
    private List<AppItem> allApps = new ArrayList<AppItem>();
    private final Set<String> selectedApps = new HashSet<String>();

    static class Device {
        String alias, ip, model, type, fingerprint, protocol, version;
        int port = 53317;
        boolean checked = false;
        long lastSeen = System.currentTimeMillis();
        long lastRegister = 0;
        String key() { return fingerprint != null && fingerprint.length() > 0 ? fingerprint : ip + ":" + port; }
    }
    static class FileMeta { String id, fileName, fileType, token, preview; long size; }
    static class Session { String id; Map<String, FileMeta> files = new ConcurrentHashMap<String, FileMeta>(); }
    static class OutFile { String id, name, type, preview; long size; Uri uri; File file; byte[] bytes; }
    static class AppItem {
        String name, pkg, version; long size; Drawable icon; File apk; boolean system, launchable;
    }

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("universal_send", MODE_PRIVATE);
        fingerprint = prefs.getString("fingerprint", null);
        // LocalSend HTTPS peers require mutual TLS: our identity is a
        // persistent self-signed client certificate and the fingerprint we
        // announce MUST be the SHA-256 of that certificate, otherwise the
        // receiver aborts the handshake / rejects prepare-upload (403).
        ensureClientCertificate();
        if (fingerprint == null) {
            fingerprint = UUID.randomUUID().toString().replace("-", "");
            prefs.edit().putString("fingerprint", fingerprint).commit();
        }
        // Random bird alias on every launch, unless the user set a custom name.
        if (prefs.getBoolean("customName", false) && prefs.getString("alias", null) != null) {
            alias = prefs.getString("alias", null);
        } else {
            alias = randomAlias();
            prefs.edit().putString("alias", alias).putBoolean("customName", false).commit();
        }
        // Settings persist permanently: no update migration may overwrite a
        // value the user chose (Quick Save, theme, ...). Defaults only come
        // from the getString/getBoolean fallbacks, or Reset to default.
        port = prefs.getInt("port", 53317);
        loadFonts();
        applyTheme();
        rootFrame = new FrameLayout(this);
        rootFrame.setClipChildren(false); rootFrame.setClipToPadding(false);
        rootFrame.setBackgroundColor(bg);
        hostFrame = new FrameLayout(this);
        hostFrame.setBackgroundColor(bg);
        rootFrame.addView(hostFrame, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        // Soft scrim under the floating capsule: page text scrolling
        // underneath is gently dimmed toward the background colour so
        // it does not fight the glass nav (Liquid Glass only).
        navScrim = new View(this);
        navScrim.setClickable(false); navScrim.setFocusable(false);
        rootFrame.addView(navScrim, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(124), Gravity.BOTTOM));
        navBar = buildBottomNav();
        rootFrame.addView(navBar);
        applyNavStyle();
        setContentView(rootFrame);
        updateLauncherIcon();
        // Launched from another app's share sheet: load the shared items
        // straight into Send instead of landing on Receive.
        if (!handleShareIntent(getIntent())) showPage("receive");
        startServices();
        ui.postDelayed(new Runnable() {
            @Override public void run() { if ("receive".equals(page)) updateReceiveHeader(); }
        }, 1600);
        log("Universal Send is ready. Keep the app open while transferring.");
        ui.postDelayed(new Runnable() {
            @Override public void run() {
                long now = System.currentTimeMillis();
                boolean stale = false;
                for (Device d : devices.values()) if (now - d.lastSeen > 60000) stale = true;
                if (stale) onDevicesChanged();
                ui.postDelayed(this, 10000);
            }
        }, 10000);
    }

    @Override protected void onResume() {
        super.onResume();
        if (!resumedOnce) { resumedOnce=true; return; }
        if (rootFrame!=null && animationsOn()) {
            rootFrame.setAlpha(0.35f); rootFrame.setScaleX(0.985f); rootFrame.setScaleY(0.985f);
            rootFrame.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(380)
                .setInterpolator(new android.view.animation.DecelerateInterpolator()).start();
        }
    }
    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        // Already running (singleTop): a new share replaces the intent,
        // so route its items into Send without restarting services.
        handleShareIntent(intent);
    }

    /** Android share sheet entry point (ACTION_SEND / SEND_MULTIPLE).
     *  Loads shared file URIs (and plain text when no file is attached)
     *  into the normal Send selection. Returns true if the intent was a
     *  share intent, even if it carried nothing usable. */
    private boolean handleShareIntent(Intent intent) {
        if (intent == null) return false;
        String action = intent.getAction();
        boolean single = Intent.ACTION_SEND.equals(action);
        boolean multiple = Intent.ACTION_SEND_MULTIPLE.equals(action);
        if (!single && !multiple) return false;
        java.util.LinkedHashSet<Uri> shared = new java.util.LinkedHashSet<Uri>();
        try {
            if (single) {
                Object stream = intent.getParcelableExtra(Intent.EXTRA_STREAM);
                if (stream instanceof Uri) shared.add((Uri) stream);
            } else {
                java.util.ArrayList<android.os.Parcelable> streams =
                        intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM);
                if (streams != null) {
                    for (android.os.Parcelable item : streams) {
                        if (item instanceof Uri) shared.add((Uri) item);
                    }
                }
            }
        } catch (Exception ignored) {}
        // Many apps (Gallery included) also/instead put the items in
        // ClipData; collect those too, de-duplicated by the set.
        try {
            ClipData clip = intent.getClipData();
            if (clip != null) {
                for (int i = 0; i < clip.getItemCount(); i++) {
                    Uri uri = clip.getItemAt(i).getUri();
                    if (uri != null) shared.add(uri);
                }
            }
        } catch (Exception ignored) {}
        if (intent.getData() != null && shared.isEmpty()
                && ("content".equals(intent.getData().getScheme())
                    || "file".equals(intent.getData().getScheme()))) {
            shared.add(intent.getData());
        }
        int added = 0;
        for (Uri uri : shared) {
            if (!pendingUris.contains(uri)) { pendingUris.add(uri); added++; }
            // Share grants are normally temporary; persist when offered.
            try {
                getContentResolver().takePersistableUriPermission(
                        uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (Exception ignored) {}
        }
        String sharedText = intent.getStringExtra(Intent.EXTRA_TEXT);
        if (added == 0 && sharedText != null && sharedText.trim().length() > 0) {
            pendingText = sharedText;
        }
        showPage("send");
        if (added > 0) {
            toast(added + " file(s) shared. Tap a device to send.");
        } else if (pendingText != null && sharedText != null) {
            toast("Message shared. Tap a device to send.");
        } else {
            toast("Nothing could be loaded from that share.");
        }
        return true;
    }

    private String randomAlias() {
        String[] a = {"Bright", "Swift", "Calm", "Happy", "Clever", "Golden", "Silent", "Brave",
                "Gentle", "Cosmic", "Amber", "Azure", "Coral", "Dawn", "Emerald", "Frosty",
                "Graceful", "Jolly", "Keen", "Lively", "Merry", "Noble", "Opal", "Proud",
                "Quick", "Royal", "Scarlet", "Silver", "Solar", "Velvet", "Wild", "Wise",
                "Blazing", "Daring", "Dreamy", "Eager", "Fearless", "Glowing", "Humble", "Joyful"};
        String[] b = {"Falcon", "Eagle", "Heron", "Owl", "Sparrow", "Robin", "Finch", "Kite",
                "Hawk", "Crane", "Stork", "Ibis", "Egret", "Kingfisher", "Bee-eater", "Bulbul",
                "Myna", "Parakeet", "Cockatoo", "Macaw", "Toucan", "Hummingbird", "Swift", "Swallow",
                "Martin", "Lark", "Wren", "Thrush", "Magpie", "Raven", "Crow", "Starling",
                "Oriole", "Drongo", "Koel", "Cuckoo", "Pigeon", "Dove", "Quail", "Peacock",
                "Pheasant", "Osprey", "Kestrel", "Harrier", "Buzzard", "Albatross", "Petrel", "Puffin",
                "Penguin", "Flamingo", "Pelican", "Cormorant", "Gull", "Tern", "Sandpiper", "Avocet",
                "Nightingale", "Skylark", "Bluebird", "Cardinal", "Jay", "Woodpecker", "Hornbill", "Sunbird"};
        SecureRandom r = new SecureRandom();
        return a[r.nextInt(a.length)] + " " + b[r.nextInt(b.length)];
    }

    private void loadFonts() {
        String choice = prefs.getString("fontWeight", "Regular");
        if ("Extra Light".equals(choice)) { // removed in 2.4 -> Regular
            choice = "Regular";
            prefs.edit().putString("fontWeight", "Regular").commit();
        }
        try { fontIcons = getResources().getFont(R.font.material_icons); }
        catch (Exception e) { fontIcons = Typeface.DEFAULT; }
        if ("Serif".equals(choice) || "Mono".equals(choice) || "Condensed".equals(choice)) {
            String fam = "Serif".equals(choice) ? "serif" : "Mono".equals(choice) ? "monospace" : "sans-serif-condensed";
            try {
                fontReg = Typeface.create(fam, Typeface.NORMAL);
                fontSemi = Typeface.create(fam, Typeface.BOLD);
                fontBold = Typeface.create(fam, Typeface.BOLD);
            } catch (Exception e) { fontReg = Typeface.DEFAULT; fontSemi = Typeface.DEFAULT_BOLD; fontBold = Typeface.DEFAULT_BOLD; }
            return;
        }
        if ("System".equals(choice)) {
            fontReg = Typeface.DEFAULT;
            try { fontSemi = Typeface.create("sans-serif-medium", Typeface.NORMAL); }
            catch (Exception e) { fontSemi = Typeface.DEFAULT_BOLD; }
            fontBold = Typeface.DEFAULT_BOLD;
            return;
        }
        try {
            fontReg = getResources().getFont(R.font.inter_regular);
            fontSemi = getResources().getFont(R.font.inter_semibold);
            fontBold = getResources().getFont(R.font.inter_bold);
        } catch (Exception e) {
            fontReg = Typeface.DEFAULT; fontSemi = Typeface.DEFAULT_BOLD;
            fontBold = Typeface.DEFAULT_BOLD;
        }
    }

    private boolean animationsOn() { return prefs.getBoolean("animations", true); }
    /** UI style: "Material" (default, v3.7 look) or "Liquid Glass". */
    private boolean liquidGlass() {
        return prefs != null && "Liquid Glass".equals(prefs.getString("uiStyle", "Material"));
    }
    private int withAlpha(int c, int a) { return Color.argb(a, Color.red(c), Color.green(c), Color.blue(c)); }
    /** Slight 3D outline: bright top edge + soft dark bottom edge + a
     *  contrasting hairline, so the edge stays visible in light AND dark
     *  mode over text/content. Fill stays clear/transparent. */
    private void draw3DOutline(Canvas cv, RectF rect, float r) {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setStyle(Paint.Style.STROKE);
        // contrasting hairline (visible on white and on black)
        paint.setStrokeWidth(Math.max(1f, dp(1)));
        paint.setColor(dark ? Color.argb(150,255,255,255) : Color.argb(105,30,34,44));
        cv.drawRoundRect(rect, r, r, paint);
        // top highlight arc
        paint.setStrokeWidth(Math.max(1f, dp(1.4f)));
        paint.setColor(Color.argb(dark?210:235,255,255,255));
        cv.drawArc(rect, 180, 180, false, paint);
        // bottom shade arc
        paint.setColor(Color.argb(dark?130:95,0,0,0));
        cv.drawArc(rect, 0, 180, false, paint);
    }
    /** Simple outline: one clean rim only, no 3D arcs/marks.
     *  Used for the capsule and the inner pill. */
    private void drawSimpleOutline(Canvas cv, RectF rect, float r) {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(1f, dp(1.35f)));
        paint.setColor(dark ? Color.argb(150,255,255,255) : Color.argb(105,30,34,44));
        cv.drawRoundRect(rect, r, r, paint);
    }
    /** Translucent glass capsule: vertical sheen gradient + bright rim.
     *  Alpha stays high enough that ink/muted (contrast-checked against
     *  bg/card in applyTheme) remain readable over any theme. */
    private GradientDrawable glassDrawable(int base, float radiusDp, int alpha) {
        int top = withAlpha(blend(base, Color.WHITE, dark ? 0.22f : 0.35f), alpha);
        int mid = withAlpha(base, alpha);
        int bot = withAlpha(blend(base, Color.BLACK, dark ? 0.18f : 0.06f), alpha);
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{top, mid, bot});
        g.setCornerRadius(dp(radiusDp));
        g.setStroke(Math.max(1, dp(1)), dark ? Color.argb(90, 255, 255, 255)
                : Color.argb(70, 255, 255, 255));
        return g;
    }
    /** Floating capsule: crystal glass tinted by the MAIN THEME itself.
     *  The fill is derived from bg (with a whisper of accent), so the
     *  glass reflects the theme colour behind it instead of looking like
     *  a separate grey/white slab — in dark mode especially, where a
     *  neutral white tint read as a foreign colour. Alpha stays below
     *  opaque so scrolling content still shows through faintly. */
    private GradientDrawable capsuleDrawable() {
        // Pure transparent glass: neutral clear only, never theme-coloured.
        // Only the selected icon/label carries the theme colour.
        // Fully transparent fill: background shows through exactly,
        // no grey/white tint. Only the faint glass rim remains.
        // Outer capsule: LIGHT MATTE glass (inner pill is a clear cutout,
        // custom-drawn in buildBottomNav). Neutral, never theme-coloured.
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                dark ? new int[]{Color.argb(58,58,62,72), Color.argb(48,38,41,50), Color.argb(54,26,28,36)}
                     : new int[]{Color.argb(86,255,255,255), Color.argb(68,244,246,250), Color.argb(78,228,232,240)});
        g.setCornerRadius(dp(999));
        g.setStroke(Math.max(1, dp(1.35f)), dark ? Color.argb(150,255,255,255) : Color.argb(105,30,34,44));
        return g;
    }
    /** Frosted backdrop: snapshot the page behind the floating capsule
     *  at 1/10 scale and box-blur it, so content behind the outer capsule
     *  is visible but blurry (real backdrop blur; Android has no
     *  backdrop-filter, RenderEffect only blurs a view's own content).
     *  The inner pill hole is NOT covered by this bitmap (even-odd clip
     *  in nav onDraw), so the pill stays totally transparent/crystal. */
    private int currentScrollY() {
        if (hostFrame != null && hostFrame.getChildCount() > 0) {
            View ch = hostFrame.getChildAt(0);
            if (ch instanceof ScrollView) return ch.getScrollY();
        }
        return 0;
    }
    private Bitmap captureNavBackdrop(View nav) {
        long now = System.currentTimeMillis();
        int w = nav.getWidth(), h = nav.getHeight();
        if (w <= 0 || h <= 0 || hostFrame == null) return navBackdrop;
        int pad = dp(600); // large pad both ways: translate frost while scrolling
        int bw = Math.max(8, w / 8), bh = Math.max(8, (h + pad * 2) / 8);
        int dyNow = currentScrollY() - navBackdropScrollY;
        if (navBackdrop != null && navBackdrop.getWidth() == bw && navBackdrop.getHeight() == bh
                && page != null && page.equals(navBackdropPage) && navBackdropBg == bg
                && Math.abs(dyNow) < pad - dp(48))
            return navBackdrop; // fluid: onDraw just translates bitmap
        try {
            // Reuse the same bitmap: allocating + recycling every capture
            // caused GC stutter while scrolling.
            Bitmap bmp = (navBackdrop != null && navBackdrop.getWidth() == bw
                    && navBackdrop.getHeight() == bh) ? navBackdrop
                    : Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(bmp);
            c.drawColor(bg);
            int[] nl = new int[2], hl = new int[2];
            nav.getLocationOnScreen(nl); hostFrame.getLocationOnScreen(hl);
            float sc = bw / (float) w;
            c.scale(sc, sc);
            c.translate(-(nl[0] - hl[0]), -(nl[1] - hl[1] - pad));
            c.clipRect(nl[0] - hl[0], nl[1] - hl[1] - pad,
                    nl[0] - hl[0] + w, nl[1] - hl[1] + h + pad);
            // Draw the ScrollView's CONTENT child directly, not hostFrame:
            // hostFrame/ScrollView clip to the viewport, so the pad below
            // the nav (off-screen) captured as blank bg. Scrolling so new
            // content enters the capsule from that side then showed empty
            // frost until the idle recapture. The content child extends
            // past the viewport both ways, so both pads hold real text.
            View hostChild = hostFrame.getChildCount() > 0 ? hostFrame.getChildAt(0) : null;
            if (hostChild instanceof ScrollView
                    && ((ScrollView) hostChild).getChildCount() > 0) {
                ScrollView sv = (ScrollView) hostChild;
                View content = sv.getChildAt(0);
                int save = c.save();
                c.translate(sv.getLeft() + content.getLeft(),
                        sv.getTop() + content.getTop() - sv.getScrollY());
                content.draw(c);
                c.restoreToCount(save);
            } else {
                hostFrame.draw(c);
            }
            // ONE light pass at 1/6 scale: background text stays slightly
            // visible through the frost instead of vanishing, and the
            // capture is cheap enough to keep up with scrolling.
            boxBlurInPlace(bmp, 1);
            navBackdrop = bmp; navBackdropAt = now;
            navBackdropScrollY = currentScrollY(); navBackdropPage = page; navBackdropBg = bg;
        } catch (Exception e) { /* keep previous backdrop */ }
        return navBackdrop;
    }
    private int[] blurPx, blurTmp;
    private void boxBlurInPlace(Bitmap src, int radius) {
        int w = src.getWidth(), h = src.getHeight();
        if (blurPx == null || blurPx.length < w * h) { blurPx = new int[w*h]; blurTmp = new int[w*h]; }
        src.getPixels(blurPx, 0, w, 0, 0, w, h);
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
            int a=0,r=0,g=0,b=0,n=0;
            for (int k=-radius;k<=radius;k++){int xx=Math.max(0,Math.min(w-1,x+k));int col=blurPx[y*w+xx];a+=Color.alpha(col);r+=Color.red(col);g+=Color.green(col);b+=Color.blue(col);n++;}
            blurTmp[y*w+x]=Color.argb(a/n,r/n,g/n,b/n);
        }
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
            int a=0,r=0,g=0,b=0,n=0;
            for (int k=-radius;k<=radius;k++){int yy=Math.max(0,Math.min(h-1,y+k));int col=blurTmp[yy*w+x];a+=Color.alpha(col);r+=Color.red(col);g+=Color.green(col);b+=Color.blue(col);n++;}
            blurPx[y*w+x]=Color.argb(a/n,r/n,g/n,b/n);
        }
        src.setPixels(blurPx, 0, w, 0, 0, w, h);
    }
    /** Magnification + colour transition driven by lens centre proximity.
     *  Fixed-size icon/label boxes keep every baseline identical; only
     *  scale (about each box centre) and colour change. */
    private void updateLens() {
        if (navPill != null) navPill.invalidate();
        if (navBar != null) navBar.invalidate(); // matte capsule cutout follows pill
        if (!liquidGlass() || navBar == null || navBar.getWidth() <= 0) return;
        float itemW = (navBar.getWidth() - dp(16)) / 3f;
        float pillW = Math.max(dp(64), itemW - dp(10));
        float centre = navPill.getTranslationX() + pillW / 2f;
        for (int i = 0; i < 3; i++) {
            if (navIcons[i] == null) continue;
            float itemCentre = dp(8) + itemW * (i + 0.5f);
            float prox = Math.max(0f, 1f - Math.abs(centre - itemCentre) / itemW);
            float e = prox * prox * (3f - 2f * prox); // smoothstep
            float grow = lensPressed ? 0.06f : 0f;
            navIcons[i].setScaleX(1f + 0.36f * e + grow * e);
            navIcons[i].setScaleY(1f + 0.36f * e + grow * e);
            navLabels[i].setScaleX(1f + 0.20f * e + grow * e);
            navLabels[i].setScaleY(1f + 0.20f * e + grow * e);
            int c = blend(muted, accentText, e);
            navIcons[i].setTextColor(c);
            navLabels[i].setTextColor(c);
            // constant typeface: switching weight mid-slide jiggled layout
        }
    }
    private Drawable rowBoxBg() {
        return rounded(card, 14); // boxes stay as before in both themes
    }
    private boolean pref(String k, boolean def) { return prefs.getBoolean(k, def); }
    private void setPref(String k, boolean v) { prefs.edit().putBoolean(k, v).commit(); }

    private int blend(int a, int b, float t) {
        return Color.rgb(Math.round(Color.red(a) + (Color.red(b) - Color.red(a)) * t),
                Math.round(Color.green(a) + (Color.green(b) - Color.green(a)) * t),
                Math.round(Color.blue(a) + (Color.blue(b) - Color.blue(a)) * t));
    }
    private int contrastOn(int c) {
        int darkText = Color.rgb(18, 18, 28);
        return contrastRatio(darkText, c) >= contrastRatio(Color.WHITE, c) ? darkText : Color.WHITE;
    }
    private double luminance(int c) { // WCAG relative luminance
        double r = Color.red(c) / 255.0, g = Color.green(c) / 255.0, b = Color.blue(c) / 255.0;
        r = r <= 0.03928 ? r / 12.92 : Math.pow((r + 0.055) / 1.055, 2.4);
        g = g <= 0.03928 ? g / 12.92 : Math.pow((g + 0.055) / 1.055, 2.4);
        b = b <= 0.03928 ? b / 12.92 : Math.pow((b + 0.055) / 1.055, 2.4);
        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }
    private double contrastRatio(int a, int b) {
        double la = luminance(a), lb = luminance(b);
        return (Math.max(la, lb) + 0.05) / (Math.min(la, lb) + 0.05);
    }
    /** Nudge lightness (hue kept) until WCAG contrast vs `against` is met. */
    private int ensureContrast(int c, int against, double minRatio) {
        int out = c;
        int target = luminance(against) < 0.18 ? Color.WHITE : Color.BLACK;
        for (int i = 0; i < 40 && contrastRatio(out, against) < minRatio; i++)
            out = blend(out, target, 0.08f);
        return out;
    }
    private int ensureVisible(int c, int against) { return ensureContrast(c, against, 3.0); }
    private int sysColor(int res, int fallback) {
        try { return getResources().getColor(res, getTheme()); } catch (Exception e) { return fallback; }
    }

    private void applyTheme() {
        String theme = prefs.getString("theme", "System");
        if ("Light".equals(theme)) dark = false;
        else if ("System".equals(theme)) {
            int mode = getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
            dark = mode == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        } else dark = true;
        String color = prefs.getString("color", "System");
        boolean oled = "OLED".equals(color);
        if (oled) dark = true; // OLED is pure black by definition
        // Accent per color scheme. "Universal Send" is the logo indigo/violet.
        if (oled) accent = Color.rgb(197, 205, 245);
        else if ("Yaru".equals(color)) accent = Color.rgb(233, 84, 32); // Ubuntu Yaru orange
        else if ("Custom".equals(color)) accent = prefs.getInt("customColor", Color.rgb(99, 102, 241));
        else if ("System".equals(color) && Build.VERSION.SDK_INT >= 31) {
            // Material You dynamic color from the wallpaper palette
            accent = sysColor(dark ? android.R.color.system_accent1_200
                    : android.R.color.system_accent1_600, Color.rgb(99, 102, 241));
        } else accent = dark ? Color.rgb(165, 180, 252) : Color.rgb(79, 70, 229);

        if (oled) {
            bg = Color.BLACK; surface = Color.rgb(8, 8, 10);
            card = Color.rgb(18, 18, 22); cardHi = Color.rgb(30, 30, 36);
            ink = Color.rgb(242, 243, 248); muted = Color.rgb(155, 158, 170);
        } else if ("Yaru".equals(color)) {
            if (dark) { // warm aubergine
                bg = Color.rgb(28, 16, 24); surface = Color.rgb(38, 24, 34);
                card = Color.rgb(58, 40, 52); cardHi = Color.rgb(72, 50, 64);
                ink = Color.rgb(247, 243, 240); muted = Color.rgb(196, 178, 182);
            } else {
                bg = Color.rgb(250, 246, 242); surface = Color.WHITE;
                card = Color.rgb(243, 233, 226); cardHi = Color.rgb(236, 220, 208);
                ink = Color.rgb(44, 28, 24); muted = Color.rgb(122, 102, 96);
            }
        } else if ("System".equals(color) && Build.VERSION.SDK_INT >= 31) {
            if (dark) {
                bg = sysColor(android.R.color.system_neutral1_900, Color.rgb(17, 19, 26));
                surface = sysColor(android.R.color.system_neutral1_800, Color.rgb(24, 27, 37));
                card = sysColor(android.R.color.system_neutral2_800, Color.rgb(52, 58, 76));
                cardHi = sysColor(android.R.color.system_neutral2_700, Color.rgb(63, 70, 90));
                ink = sysColor(android.R.color.system_neutral1_50, Color.rgb(238, 240, 248));
                muted = sysColor(android.R.color.system_neutral2_200, Color.rgb(158, 165, 184));
            } else {
                bg = sysColor(android.R.color.system_neutral1_50, Color.rgb(246, 247, 251));
                surface = Color.WHITE;
                card = sysColor(android.R.color.system_neutral2_100, Color.rgb(232, 235, 246));
                cardHi = sysColor(android.R.color.system_neutral2_200, Color.rgb(221, 226, 242));
                ink = sysColor(android.R.color.system_neutral1_900, Color.rgb(22, 26, 40));
                muted = sysColor(android.R.color.system_neutral2_600, Color.rgb(100, 110, 135));
            }
        } else { // Universal Send (logo-derived indigo) / Custom (tinted by accent)
            int tint = "Custom".equals(color) ? accent : Color.rgb(99, 102, 241);
            // Extreme custom picks (white/yellow in dark, black in light)
            // must not drag cards to the opposite lightness of the page —
            // that is what made text vanish on some surfaces. Normalise
            // the tint used for surfaces; the accent itself stays as picked.
            if (dark) { while (luminance(tint) > 0.08) tint = blend(tint, Color.BLACK, 0.25f); }
            else { while (luminance(tint) < 0.35) tint = blend(tint, Color.WHITE, 0.25f); }
            if (dark) {
                bg = blend(Color.rgb(15, 16, 26), tint, 0.10f);
                surface = blend(Color.rgb(22, 24, 38), tint, 0.12f);
                card = blend(Color.rgb(48, 52, 74), tint, 0.18f);
                cardHi = blend(Color.rgb(60, 65, 92), tint, 0.20f);
                ink = Color.rgb(238, 240, 250); muted = Color.rgb(160, 166, 190);
            } else {
                bg = blend(Color.rgb(246, 247, 252), tint, 0.05f);
                surface = Color.WHITE;
                card = blend(Color.rgb(231, 233, 246), tint, 0.10f);
                cardHi = blend(Color.rgb(220, 224, 243), tint, 0.12f);
                ink = Color.rgb(24, 26, 44); muted = Color.rgb(102, 108, 138);
            }
        }
        accentSoft = dark ? blend(accent, Color.WHITE, 0.18f) : accent;
        accentSoft = ensureVisible(accentSoft, bg);
        accentSoft = ensureVisible(accentSoft, card);
        // Text visibility audit (all themes incl. OLED/Yaru/Custom/System):
        // ink/muted must stay readable on bg AND surface/card/cardHi, where
        // rows, dialogs, chips and settings boxes actually place them.
        int[] grounds = {bg, surface, card, cardHi};
        for (int g : grounds) { ink = ensureContrast(ink, g, 7.0); }
        for (int g : grounds) { muted = ensureContrast(muted, g, 4.5); }
        // Accent used AS text (Troubleshoot questions, links): stricter than
        // accent-as-fill, and checked against the highlighted question wash.
        accentText = accentSoft;
        for (int g : grounds) accentText = ensureContrast(accentText, g, 4.5);
        accentText = ensureContrast(accentText,
                blend(bg, accentSoft, dark ? 0.16f : 0.12f), 4.5);
        onAccent = contrastOn(accentSoft);
        // Primary-button label must reach 4.5:1 on the accent fill; if the
        // fill is mid-tone, move the fill (not the label) until it does.
        for (int i = 0; i < 40 && contrastRatio(onAccent, accentSoft) < 4.5; i++) {
            accentSoft = blend(accentSoft,
                    luminance(onAccent) > 0.5 ? Color.BLACK : Color.WHITE, 0.08f);
            onAccent = contrastOn(accentSoft);
        }
        // Bottom pill: accent mixed into the background (not a separate grey),
        // so it belongs to the theme in OLED/Yaru/Custom alike.
        pillColor = blend(bg, accentSoft, dark ? 0.30f : 0.22f);
        divider = Color.argb(dark ? 40 : 30, dark ? 255 : 0, dark ? 255 : 0, dark ? 255 : 0);
        if (rootFrame != null) rootFrame.setBackgroundColor(bg);
        if (hostFrame != null) hostFrame.setBackgroundColor(bg);
        // Cached tab pages keep their ScrollView: repaint every one, or the
        // main area stays on the old grey while nav/status change (OLED/Yaru).
        for (ScrollView sc : cachedScroll.values()) sc.setBackgroundColor(bg);
        if (currentScroll != null) currentScroll.setBackgroundColor(bg);
        if (navBar != null) { applyNavStyle(); updateNavColors(); }
        getWindow().setBackgroundDrawable(new ColorDrawable(bg));
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);
        View decor = getWindow().getDecorView();
        int flags = decor.getSystemUiVisibility();
        if (dark) flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        else flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        decor.setSystemUiVisibility(flags);
    }
    /** Theme/font changed: cached tab pages rebuild on next visit, scroll kept. */

    // Launcher icon follows the theme color via activity-alias variants.
    // Android cannot recolor a launcher icon at runtime; the standard way is
    // one alias per color, enabling exactly one. Custom/System colors map to
    // the nearest variant hue. Switching may briefly refresh the home icon.
    private void updateLauncherIcon() {
        try {
            String color = prefs.getString("color", "System");
            String variant = null; // null = default dark icon (MainActivity itself)
            if ("OLED".equals(color)) variant = "oled";
            else if ("Yaru".equals(color)) variant = "yaru";
            else {
                int c;
                if ("Custom".equals(color)) c = prefs.getInt("customColor", Color.rgb(99, 102, 241));
                else if ("System".equals(color) && Build.VERSION.SDK_INT >= 31)
                    c = sysColor(android.R.color.system_accent1_200, Color.rgb(99, 102, 241));
                else c = Color.rgb(99, 102, 241);
                float[] hsv = new float[3]; Color.colorToHSV(c, hsv);
                if (hsv[1] < 0.18f) variant = hsv[2] < 0.25f ? "oled" : null;
                else {
                    float h = hsv[0];
                    if (h < 15 || h >= 345) variant = "red";
                    else if (h < 45) variant = "yaru";
                    else if (h < 75) variant = "amber";
                    else if (h < 165) variant = "green";
                    else if (h < 200) variant = "teal";
                    else if (h < 255) variant = null; // indigo/blue family = default dark icon
                    else if (h < 300) variant = "purple";
                    else variant = "pink";
                }
            }
            String[] variants = {"oled", "yaru", "amber", "green", "teal", "purple", "pink", "red"};
            android.content.pm.PackageManager pm = getPackageManager();
            String pkg = getPackageName();
            // Enable the target first, then disable the rest, so the app
            // never has zero launcher icons.
            if (variant != null) setComponent(pm, pkg + ".Icon" + cap(variant), true);
            else setComponent(pm, pkg + ".MainActivity", true);
            setComponent(pm, pkg + ".MainActivity", variant == null);
            for (String v : variants) setComponent(pm, pkg + ".Icon" + cap(v), v.equals(variant));
        } catch (Exception ignored) {}
    }
    private String cap(String v) { return v.substring(0, 1).toUpperCase(Locale.US) + v.substring(1); }
    private void setComponent(android.content.pm.PackageManager pm, String cls, boolean enabled) {
        pm.setComponentEnabledSetting(new android.content.ComponentName(getPackageName(), cls),
                enabled ? android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                        : android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                android.content.pm.PackageManager.DONT_KILL_APP);
    }

    private void invalidatePageCache() { themeVersion++; deviceSignature = null; }

    // ---------------------------------------------------------- UI helpers
    private int dp(float v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    private GradientDrawable rounded(int color, float radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color); g.setCornerRadius(dp(radiusDp));
        return g;
    }
    private GradientDrawable roundedStroke(int color, float radiusDp, int strokeColor, float strokeDp) {
        GradientDrawable g = rounded(color, radiusDp);
        g.setStroke(dp(strokeDp), strokeColor);
        return g;
    }
    private LinearLayout.LayoutParams lp(int w, int h) { return new LinearLayout.LayoutParams(w, h); }
    private LinearLayout.LayoutParams lpM(int w, int h, int l, int t, int r, int b) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h);
        p.setMargins(dp(l), dp(t), dp(r), dp(b)); return p;
    }

    private TextView text(String s, float sp, int color, Typeface tf) {
        TextView t = new TextView(this);
        t.setText(tr(s)); t.setTextSize(sp); t.setTextColor(color);
        t.setTypeface(tf == null ? fontReg : tf);
        t.setLineSpacing(dp(2), 1.05f);
        return t;
    }
    private TextView icon(String glyph, float sp, int color) {
        TextView t = new TextView(this);
        t.setText(glyph); t.setTextSize(sp); t.setTextColor(color);
        t.setTypeface(fontIcons); t.setGravity(Gravity.CENTER);
        t.setIncludeFontPadding(false);
        return t;
    }

    /** Press animation: gentle scale down, spring back. */
    private void pressable(final View v) {
        v.setClickable(true);
        v.setOnTouchListener(new View.OnTouchListener() {
            @Override public boolean onTouch(View view, MotionEvent e) {
                if (!animationsOn()) return false;
                if (e.getAction() == MotionEvent.ACTION_DOWN) {
                    view.animate().scaleX(0.97f).scaleY(0.97f).setDuration(110).start();
                } else if (e.getAction() == MotionEvent.ACTION_UP || e.getAction() == MotionEvent.ACTION_CANCEL) {
                    view.animate().scaleX(1f).scaleY(1f).setDuration(280)
                            .setInterpolator(new OvershootInterpolator(1.25f)).start();
                }
                return false;
            }
        });
    }
    private void fadeIn(View v, int delayMs) {
        if (!animationsOn()) return;
        v.setAlpha(0.4f); v.setTranslationY(dp(10));
        v.animate().alpha(1f).translationY(0).setStartDelay(delayMs).setDuration(320)
                .setInterpolator(new PathInterpolator(0.22f,1f,0.36f,1f)).start();
    }

    /** Animated Material-style switch inside a card row, like the reference UI. */
    private View toggleView(final boolean initial, final java.util.concurrent.Callable<Boolean> dummy,
                            final ToggleListener listener) {
        final FrameLayout track = new FrameLayout(this);
        track.setLayoutParams(lp(dp(52), dp(32)));
        final boolean[] state = {initial};
        final View thumb = new View(this) {
            @Override protected void onDraw(Canvas cv) {
                if (!liquidGlass()) { super.onDraw(cv); return; }
                // Crystal-clear lens thumb, same material as bottom nav:
                // near-zero fill, chromatic fringe, bright rim, sheen.
                float w=getWidth(), h=getHeight(), r=h/2f;
                RectF rect=new RectF(1,1,w-1,h-1);
                Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
                // Matte liquid-glass thumb: OFF = white, ON = black.
                paint.setShader(new LinearGradient(0,0,0,h,
                        state[0]
                          ? new int[]{Color.argb(245,58,60,66),
                                      Color.argb(245,18,19,22),
                                      Color.argb(245,0,0,0)}
                          : new int[]{Color.argb(245,255,255,255),
                                      Color.argb(242,242,244,248),
                                      Color.argb(232,225,230,238)},
                        new float[]{0f,0.5f,1f}, Shader.TileMode.CLAMP));
                cv.drawRoundRect(rect,r,r,paint);
                paint.setShader(null);
                // No black/white outline on the toggle thumb: the matte
                // white (off) / black (on) fill alone defines it.
            }
        };
        final Runnable paint = new Runnable() {
            @Override public void run() {
                if (liquidGlass()) {
                    // Crystal track: clear neutral when off, translucent
                    // accent tint when on — no milky surrounding fill.
                    GradientDrawable g = new GradientDrawable(
                            GradientDrawable.Orientation.TOP_BOTTOM,
                            state[0]
                              ? new int[]{withAlpha(blend(accent,Color.WHITE,0.30f), dark?150:165),
                                          withAlpha(accent, dark?125:145),
                                          withAlpha(accent, dark?140:155)}
                              : new int[]{Color.argb(dark?58:128,255,255,255),
                                          Color.argb(dark?30:88,255,255,255),
                                          Color.argb(dark?46:112,255,255,255)});
                    g.setCornerRadius(dp(999));
                    // contrasting outline: visible in light and dark
                    g.setStroke(Math.max(1,dp(1.2f)),
                            dark ? Color.argb(165,255,255,255) : Color.argb(115,30,34,44));
                    track.setBackground(g);
                    thumb.setBackground(null); thumb.invalidate();
                } else {
                    track.setBackground(roundedStroke(state[0] ? accentSoft : blend(card, muted, 0.45f), 999, state[0] ? accentSoft : muted, 1));
                    thumb.setBackground(roundedStroke(state[0] ? onAccent : (dark ? ink : Color.WHITE), 999, muted, 1));
                }
            }
        };
        thumb.setLayoutParams(new FrameLayout.LayoutParams(dp(24), dp(24)));
        track.addView(thumb);
        thumb.setTranslationX(dp(initial ? 24 : 4));
        thumb.setTranslationY(dp(4));
        paint.run();
        track.setClickable(true);
        track.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                state[0] = !state[0];
                paint.run();
                if (animationsOn()) {
                    // liquid thumb stretches while travelling, settles round
                    thumb.animate().translationX(dp(state[0] ? 24 : 4))
                            .scaleX(liquidGlass() ? 1.38f : 1f)
                            .scaleY(liquidGlass() ? 1.16f : 1f).setDuration(190)
                            .setInterpolator(new PathInterpolator(0.22f,1f,0.36f,1f))
                            .withEndAction(new Runnable() {
                                @Override public void run() {
                                    thumb.animate().scaleX(1f).scaleY(1f).setDuration(240)
                                            .setInterpolator(new PathInterpolator(0.22f,1f,0.36f,1f)).start();
                                }
                            }).start();
                    // no track scale/bounce: that surrounding pulse looked bad
                } else thumb.setTranslationX(dp(state[0] ? 24 : 4));
                if (listener != null) listener.onToggle(state[0]);
            }
        });
        return track;
    }
    private interface ToggleListener { void onToggle(boolean value); }
    private interface Action { void run(); }

    /**
     * Universal Send logo (original design): a clean 3D-shaded paper plane —
     * four gradient facets, soft shadow, no disc/blotches/marks — inside the
     * dashed orbit ring, which rotates smoothly and continuously.
     * The plane is pre-rendered to a bitmap once per size; each frame only
     * rotates the ring and blits the bitmap (no per-frame path/gradient work,
     * which was a flicker/jank source).
     */
    private View logoView(final int sizeDp, final boolean spin) {
        View v = new View(this) {
            private float angle = 0;
            private long lastFrame = 0;
            private boolean ticking = false;
            private Bitmap planeBmp = null;
            private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint bmpPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
            private final Runnable ticker = new Runnable() {
                @Override public void run() {
                    if (!spin || !isAttachedToWindow() || getVisibility() != View.VISIBLE) {
                        ticking = false; lastFrame = 0; return;
                    }
                    long now = System.nanoTime();
                    if (lastFrame != 0) {
                        float dt = (now - lastFrame) / 1000000000f;
                        if (dt > 0.05f) dt = 0.05f;
                        angle = (angle + dt * 30f) % 360f; // 12s per revolution
                    }
                    lastFrame = now;
                    invalidate(0, 0, getWidth(), getHeight()); // this view only
                    postOnAnimation(this);
                }
            };
            private void startTicker() {
                if (spin && !ticking) { ticking = true; lastFrame = 0; postOnAnimation(ticker); }
            }
            @Override protected void onAttachedToWindow() { super.onAttachedToWindow(); startTicker(); }
            @Override protected void onDetachedFromWindow() {
                ticking = false; lastFrame = 0; removeCallbacks(ticker);
                super.onDetachedFromWindow();
            }
            @Override protected void onVisibilityChanged(View c, int vis) {
                super.onVisibilityChanged(c, vis);
                if (vis == View.VISIBLE) startTicker();
            }
            @Override protected void onSizeChanged(int w, int h, int ow, int oh) {
                super.onSizeChanged(w, h, ow, oh);
                if (w > 0 && h > 0) planeBmp = renderPlane(w, h);
                float R = w * 0.405f; // inset so dashes are never clipped
                float dash = (float) (2 * Math.PI * R / 12.0);
                ringPaint.setStyle(Paint.Style.STROKE);
                ringPaint.setStrokeWidth(w * (liquidGlass() ? 0.05f : 0.045f));
                ringPaint.setStrokeCap(Paint.Cap.ROUND);
                ringPaint.setColor(ensureVisible(accentSoft, bg));
                if (liquidGlass()) {
                    // Glass ring: light sweeps around the dashes as it spins
                    int rc = ensureVisible(accentSoft, bg);
                    ringPaint.setShader(new android.graphics.SweepGradient(w/2f, h/2f,
                            new int[]{Color.argb(235,255,255,255), withAlpha(rc,235),
                                    Color.argb(120,255,255,255), withAlpha(rc,235),
                                    Color.argb(235,255,255,255)}, null));
                } else { ringPaint.setShader(null); ringPaint.clearShadowLayer(); }
                ringPaint.setPathEffect(new DashPathEffect(new float[]{dash * 0.60f, dash * 0.40f}, 0));
            }
            private Path poly(float cx, float cy, float w, float[][] pts) {
                Path path = new Path();
                for (int i = 0; i < pts.length; i++) {
                    float x = cx + pts[i][0] * w, y = cy + pts[i][1] * w;
                    if (i == 0) path.moveTo(x, y); else path.lineTo(x, y);
                }
                path.close();
                return path;
            }
            private Bitmap renderPlane(int w, int h) {
                Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
                Canvas canvas = new Canvas(bmp);
                float cx = w / 2f, cy = h / 2f;
                // Original plane geometry: nose top-right, sweeping left wing,
                // folded keel pointing down. Four shaded facets only.
                float[] N = {0.235f, -0.225f}, L = {-0.245f, 0.015f}, Nt = {-0.075f, 0.085f},
                        T = {-0.015f, 0.245f}, I = {0.085f, 0.065f}, C = {0.015f, -0.02f};
                Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
                // Palette follows the active theme/custom color, normalised
                // so the plane stays clearly visible on dark and light alike.
                int la = ensureVisible(accentSoft, bg);
                int top = blend(la, Color.WHITE, dark ? 0.62f : 0.38f);
                int top2 = blend(la, Color.WHITE, dark ? 0.34f : 0.16f);
                int mid = la;
                int low = blend(la, Color.BLACK, 0.14f);
                int keel = blend(la, Color.BLACK, dark ? 0.28f : 0.38f);
                int keel2 = blend(la, Color.BLACK, dark ? 0.42f : 0.52f);
                // soft shadow (drawn once into the bitmap)
                p.setColor(Color.argb(dark ? 70 : 55, 0, 0, 0));
                p.setMaskFilter(new android.graphics.BlurMaskFilter(w * 0.018f,
                        android.graphics.BlurMaskFilter.Blur.NORMAL));
                canvas.save(); canvas.translate(w * 0.012f, w * 0.028f);
                canvas.drawPath(poly(cx, cy, w, new float[][]{N, L, Nt, T, I}), p);
                canvas.restore(); p.setMaskFilter(null);
                // top wing — brightest
                p.setShader(new LinearGradient(cx - w * 0.24f, cy, cx + w * 0.24f, cy - w * 0.22f,
                        top, top2, Shader.TileMode.CLAMP));
                canvas.drawPath(poly(cx, cy, w, new float[][]{N, L, C}), p);
                // right wing
                p.setShader(new LinearGradient(cx, cy - w * 0.2f, cx + w * 0.09f, cy + w * 0.07f,
                        top2, mid, Shader.TileMode.CLAMP));
                canvas.drawPath(poly(cx, cy, w, new float[][]{N, C, I}), p);
                // lower-left facet
                p.setShader(new LinearGradient(cx - w * 0.24f, cy, cx, cy + w * 0.09f,
                        mid, low, Shader.TileMode.CLAMP));
                canvas.drawPath(poly(cx, cy, w, new float[][]{L, Nt, C}), p);
                // keel — darkest, gives the 3D fold
                p.setShader(new LinearGradient(cx - w * 0.07f, cy + w * 0.08f, cx, cy + w * 0.25f,
                        low, keel2, Shader.TileMode.CLAMP));
                canvas.drawPath(poly(cx, cy, w, new float[][]{Nt, T, I, C}), p);
                p.setShader(null);
                // crisp fold lines + outline (keeps the plane readable on light bg)
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(Math.max(1f, w * 0.005f));
                p.setColor(Color.argb(140, Color.red(keel), Color.green(keel), Color.blue(keel)));
                canvas.drawPath(poly(cx, cy, w, new float[][]{N, L, Nt, T, I}), p);
                canvas.drawLine(cx + N[0] * w, cy + N[1] * w, cx + C[0] * w, cy + C[1] * w, p);
                canvas.drawLine(cx + C[0] * w, cy + C[1] * w, cx + Nt[0] * w, cy + Nt[1] * w, p);
                canvas.drawLine(cx + C[0] * w, cy + C[1] * w, cx + I[0] * w, cy + I[1] * w, p);
                return bmp;
            }
            @Override protected void onDraw(Canvas canvas) {
                float w = getWidth(), h = getHeight();
                if (w <= 0 || h <= 0) return;
                canvas.save();
                canvas.rotate(angle, w / 2f, h / 2f);
                canvas.drawCircle(w / 2f, h / 2f, w * 0.405f, ringPaint);
                canvas.restore();
                if (planeBmp != null) canvas.drawBitmap(planeBmp, 0, 0, bmpPaint);
            }
        };
        v.setLayoutParams(lp(dp(sizeDp), dp(sizeDp)));
        v.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        return v;
    }

    // ---------------------------------------------------------- navigation
    private boolean isMainTab(String name) {
        return "receive".equals(name) || "send".equals(name) || "settings".equals(name);
    }

    private void showPage(String name) { showPage(name, null); }

    /** Open a main tab from inside another page (e.g. the settings icon in
     *  Send's Nearby devices header) as a pushed page, so Back returns to
     *  the page you came from instead of resetting to Receive. Bottom-nav
     *  tab switches still clear the stack via showPage(). */
    private void showPagePushed(String name) {
        if (navStack.isEmpty() || !navStack.get(navStack.size() - 1).name.equals(name)) {
            navStack.add(new NavEntry(name, null));
        }
        renderPage(name, null);
    }

    private void showPage(String name, Device device) {
        if (isMainTab(name)) {
            navStack.clear();
            navStack.add(new NavEntry(name, null));
        } else if (!navStack.isEmpty() && navStack.get(navStack.size() - 1).name.equals(name)) {
            navStack.set(navStack.size() - 1, new NavEntry(name, device != null ? device : pageDevice));
        } else {
            navStack.add(new NavEntry(name, device));
        }
        renderPage(name, device);
    }

    private void saveScroll() {
        if (currentScroll != null && page != null) scrollPos.put(page, currentScroll.getScrollY());
    }
    private void restoreScroll(final ScrollView scroll, final String name) {
        final Integer y = scrollPos.get(name);
        if (y == null) return;
        restoreScrollY(scroll, y);
    }
    /** Restore after the rebuilt content has actually laid out (font/theme
     *  rebuilds change heights; a single post() runs too early and the
     *  ScrollView clamps/jumps). One-shot layout listener + post. */
    private void restoreScrollY(final ScrollView scroll, final int y) {
        if (scroll == null) return;
        scroll.post(new Runnable() {
            @Override public void run() { scroll.scrollTo(0, y); }
        });
        scroll.getViewTreeObserver().addOnGlobalLayoutListener(
                new android.view.ViewTreeObserver.OnGlobalLayoutListener() {
                    @Override public void onGlobalLayout() {
                        scroll.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                        scroll.scrollTo(0, y);
                    }
                });
    }
    private void buildInto(String name) {
        if ("receive".equals(name)) buildReceive();
        else if ("send".equals(name)) buildSend();
        else if ("settings".equals(name)) buildSettings();
        else if ("link".equals(name)) buildReceiveLink();
        else if ("channels".equals(name)) buildChannels();
        else if ("troubleshoot".equals(name)) buildTroubleshoot();
        else if ("device".equals(name)) buildDeviceDetails();
        else if ("verify".equals(name)) buildVerify();
        else if ("apps".equals(name)) buildApps();
        else if ("about".equals(name)) buildAbout();
        else if ("history".equals(name)) buildHistory();
        else if ("favorites".equals(name)) buildFavorites();
        else if ("debugging".equals(name)) buildDebugging();
        else if ("changelog".equals(name)) buildChangelog();
        else if ("privacy".equals(name)) buildTextPage("Privacy Policy", privacyText());
        else if ("license".equals(name)) buildTextPage("License Notices", licenseText());
    }
    private void attachPage(ScrollView scroll, boolean mainTab) {
        if (scroll.getParent() != hostFrame) {
            if (scroll.getParent() instanceof ViewGroup)
                ((ViewGroup) scroll.getParent()).removeView(scroll);
            hostFrame.removeAllViews();
            hostFrame.addView(scroll, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }
        currentScroll = scroll;
        navBar.setVisibility(mainTab ? View.VISIBLE : View.GONE);
    }

    private void renderPage(String name, Device device) { renderPage(name, device, false); }

    private void renderPage(String name, Device device, boolean back) {
        final boolean samePage = name.equals(page) && currentScroll != null;
        final String fromPage = page;
        saveScroll(); // always: same-page rebuilds (font/theme) need current Y
        page = name;
        if (device != null) pageDevice = device;
        else if (!navStack.isEmpty()) pageDevice = navStack.get(navStack.size() - 1).device;
        boolean mainTab = isMainTab(name);

        if (mainTab && cachedScroll.containsKey(name)) {
            ScrollView scroll = cachedScroll.get(name);
            contentBox = cachedContent.get(name);
            boolean stale = cachedThemeVer.get(name) == null
                    || cachedThemeVer.get(name) != themeVersion;
            attachPage(scroll, true);
            updateNav(name, !samePage);
            if (stale) {
                // theme/font changed: rebuild this tab in place, keep scroll, no stagger
                contentBox.removeAllViews();
                buildInto(name);
                cachedThemeVer.put(name, themeVersion);
                restoreScroll(scroll, name);
                if (animationsOn() && !samePage) animateTabIn(scroll, fromPage, name);
            } else if (samePage) {
                refreshMainInPlace(name); // update only what changed; scroll untouched
            } else if (back) {
                restoreScroll(scroll, name);
                animateTabIn(scroll, fromPage, name);
            } else {
                if ("send".equals(name)) { updateSelectionUI(); renderDevices(); updateGroupButton(); }
                if ("receive".equals(name)) updateReceiveHeader();
                animateTabIn(scroll, fromPage, name);
            }
            return;
        }

        ScrollView scroll;
        if (samePage && currentScroll != null) {
            scroll = currentScroll; // refresh subpage in place, keep its scroll view
            contentBox.removeAllViews();
        } else {
            scroll = new ScrollView(this);
            scroll.setFillViewport(true);
            scroll.setBackgroundColor(bg);
            scroll.setVerticalScrollBarEnabled(false);
            contentBox = new LinearLayout(this);
            contentBox.setOrientation(LinearLayout.VERTICAL);
            contentBox.setPadding(dp(20), dp(14), dp(20), dp(mainTab ? 116 : 28));
            scroll.addView(contentBox);
        }
        buildInto(name);
        if (mainTab) {
            cachedScroll.put(name, scroll);
            cachedContent.put(name, contentBox);
            cachedThemeVer.put(name, themeVersion);
        }
        attachPage(scroll, mainTab);
        if (mainTab) updateNav(name, !samePage);
        if (samePage || back) {
            // Back from a subpage (e.g. Debugging -> About) rebuilds the
            // previous page in a fresh ScrollView: restore where the user
            // was instead of jumping to the top.
            restoreScroll(scroll, name);
            if (!mainTab && animationsOn()) {
                contentBox.setAlpha(0f);
                contentBox.setTranslationY(dp(30));
                contentBox.animate().alpha(1f).translationY(0)
                        .setDuration(420).setInterpolator(new PathInterpolator(0.22f,1f,0.36f,1f)).start();
            }
        } else if (mainTab) {
            animateTabIn(scroll, fromPage, name);
        } else if (animationsOn()) {
            // subpage open: stronger fade + slide + scale, single container
            contentBox.setAlpha(0f);
            contentBox.setTranslationY(dp(30));
            contentBox.setScaleX(0.97f); contentBox.setScaleY(0.97f);
            contentBox.animate().alpha(1f).translationY(0).scaleX(1f).scaleY(1f)
                    .setDuration(420).setInterpolator(new PathInterpolator(0.22f,1f,0.36f,1f)).start();
        }
    }

    private void refreshMainInPlace(String name) {
        if ("receive".equals(name)) { updateReceiveHeader(); return; }
        if ("send".equals(name)) {
            updateSelectionUI(); renderDevices(); updateGroupButton(); return;
        }
        // settings: rebuild rows (values/toggles changed) inside the same
        // scroll view, restore scroll, no fade-from-zero -> no flicker, no jump
        final int y = currentScroll != null ? currentScroll.getScrollY() : 0;
        contentBox.removeAllViews();
        buildSettings();
        restoreScrollY(currentScroll, y);
    }

    private void animateTabIn(View scroll, String fromPage, String toPage) {
        if (!animationsOn()) { scroll.setAlpha(1f); scroll.setTranslationX(0); return; }
        int from = tabIndex(fromPage), to = tabIndex(toPage);
        float dir = (from < 0 || to < 0 || to >= from) ? 1f : -1f;
        scroll.animate().cancel();
        scroll.setAlpha(0.35f);
        scroll.setTranslationX(dp(28) * dir);
        scroll.animate().alpha(1f).translationX(0).setDuration(300)
                .setInterpolator(new PathInterpolator(0.22f,1f,0.36f,1f)).start();
    }
    private int tabIndex(String name) {
        for (int i = 0; i < tabNames.length; i++) if (tabNames[i].equals(name)) return i;
        return -1;
    }

    @Override public void onBackPressed() {
        if (navStack.size() > 1) {
            saveScroll();
            navStack.remove(navStack.size() - 1);
            NavEntry prev = navStack.get(navStack.size() - 1);
            renderPage(prev.name, prev.device, true);
            return;
        }
        if (!"receive".equals(page)) { showPage("receive"); return; }
        super.onBackPressed();
    }

    /** Persistent bottom bar: built once; the pill slides between tabs. */
    private FrameLayout buildBottomNav() {
        // Liquid Glass: drag/swipe across the floating capsule and the pill
        // follows the finger with a liquid stretch, snapping to the nearest
        // tab on release. Taps still go to the items (intercept only after
        // a real horizontal drag). Material keeps the v3.7 tap-only bar.
        FrameLayout nav = new FrameLayout(this) {
            private float downX = 0, lastX = 0;
            @Override protected void onDraw(Canvas cv) {
                super.onDraw(cv);
                if (!liquidGlass()) return;
                float w=getWidth(), h=getHeight();
                float inset=dp(1.35f)/2f; // half the outline: never clipped
                RectF outer=new RectF(inset,inset,w-inset,h-inset);
                float r=outer.height()/2f; // true semicircular ends, not cut
                // Light matte glass capsule with a TOTALLY TRANSPARENT
                // cutout where the inner active pill is: even-odd path
                // punches a real hole, so page background shows exactly.
                Path path=new Path();
                path.setFillType(Path.FillType.EVEN_ODD);
                path.addRoundRect(outer,r,r,Path.Direction.CW);
                if (navPill!=null && navPill.getWidth()>0) {
                    float pw=navPill.getWidth()*navPill.getScaleX();
                    float ph=navPill.getHeight()*navPill.getScaleY();
                    float cx=navPill.getTranslationX()+navPill.getWidth()/2f;
                    float cy=dp(6)+navPill.getHeight()/2f;
                    RectF hole=new RectF(cx-pw/2f,cy-ph/2f,cx+pw/2f,cy+ph/2f);
                    path.addRoundRect(hole,ph/2f,ph/2f,Path.Direction.CW);
                }
                // Frosted/blurry outer capsule: blurred backdrop snapshot
                // clipped to capsule-minus-pill-hole, then a light frost
                // tint. Background stays visible, just blurred. Inner pill
                // hole gets neither bitmap nor tint = full transparent.
                Bitmap backdrop = captureNavBackdrop(this);
                int save = cv.save();
                cv.clipPath(path);
                if (backdrop != null) {
                    Paint bp = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
                    // Shift the frost with the page between captures so
                    // scrolling text glides instead of jumping/stuttering.
                    float pad = dp(600);
                    float dy = (currentScrollY() - navBackdropScrollY);
                    RectF dst = new RectF(outer.left, outer.top - pad - dy,
                            outer.right, outer.bottom + pad - dy);
                    cv.drawBitmap(backdrop, null, dst, bp);
                }
                Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
                paint.setShader(new LinearGradient(0,0,0,h,
                    dark ? new int[]{Color.argb(34,58,62,72),Color.argb(26,38,41,50),Color.argb(30,26,28,36)}
                         : new int[]{Color.argb(54,255,255,255),Color.argb(40,244,246,250),Color.argb(48,228,232,240)},
                    new float[]{0f,0.5f,1f}, Shader.TileMode.CLAMP));
                cv.drawRect(outer,paint);
                paint.setShader(null);
                cv.restoreToCount(save);
                drawSimpleOutline(cv, outer, r);
                // No timed invalidate loop (it fought the scroll and
                // stuttered): the scroll listener below redraws us in
                // sync with the page instead.
            }
            private boolean dragging = false;
            @Override public boolean onInterceptTouchEvent(MotionEvent e) {
                // Liquid: the capsule owns every touch. Child click
                // listeners made between-tab presses uncertain/jiggly;
                // here a tap deterministically picks the NEAREST tab.
                return liquidGlass();
            }
            @Override public boolean onTouchEvent(MotionEvent e) {
                if (!liquidGlass()) return super.onTouchEvent(e);
                float itemW = (getWidth() - dp(16)) / 3f;
                float pillW = Math.max(dp(64), itemW - dp(10));
                if (e.getActionMasked() == MotionEvent.ACTION_DOWN) {
                    downX = lastX = e.getX(); dragging = false;
                    lensPressed = true; lensEnergy = Math.max(lensEnergy, 0.6f);
                    if (navPill != null && (pillAnimator == null || !pillAnimator.isRunning())) {
                        navPill.animate().scaleX(1.22f).scaleY(1.24f).setDuration(160)
                                .setInterpolator(new PathInterpolator(0.22f,1f,0.36f,1f)).start();
                    }
                    updateLens();
                    return true;
                }
                if (e.getActionMasked() == MotionEvent.ACTION_MOVE
                        && Math.abs(e.getX() - downX) > dp(10)) {
                    if (!dragging) { dragging = true; if (pillAnimator != null) pillAnimator.cancel(); }
                }
                if (e.getActionMasked() == MotionEvent.ACTION_MOVE && dragging) {
                    float x = Math.max(dp(8), Math.min(getWidth() - dp(8) - pillW,
                            e.getX() - pillW / 2f));
                    navPill.animate().cancel();
                    navPill.setTranslationX(x);
                    float vel = Math.abs(e.getX() - lastX);
                    lensEnergy = 1f;
                    // Lens stays LARGE for the whole drag (reference video):
                    // a constant big base size, velocity only adds stretch.
                    // It must not shrink while held and pop on release.
                    navPill.setScaleX(1.34f + Math.min(0.45f, vel / dp(60)));
                    navPill.setScaleY(1.26f + Math.min(0.10f, vel / dp(300)));
                    lastX = e.getX();
                    updateLens();
                    return true;
                }
                if (e.getActionMasked() == MotionEvent.ACTION_UP
                        || e.getActionMasked() == MotionEvent.ACTION_CANCEL) {
                    boolean wasDragging = dragging;
                    dragging = false; lensPressed = false;
                    int idx;
                    if (wasDragging && navPill != null) {
                        // snap by where the lens centre actually is
                        float centre = navPill.getTranslationX() + pillW / 2f;
                        idx = Math.round((centre - dp(8)) / itemW - 0.5f);
                    } else {
                        // tap (incl. between tabs): nearest tab centre wins
                        idx = Math.round((e.getX() - dp(8)) / itemW - 0.5f);
                    }
                    idx = Math.max(0, Math.min(2, idx));
                    String target = tabNames[idx];
                    if (e.getActionMasked() == MotionEvent.ACTION_UP
                            && !target.equals(page)) showPage(target);
                    else positionPill(page, true);
                    return true;
                }
                return super.onTouchEvent(e);
            }
        };
        if (!navScrollHooked && hostFrame != null) {
            navScrollHooked = true;
            hostFrame.getViewTreeObserver().addOnScrollChangedListener(
                    new android.view.ViewTreeObserver.OnScrollChangedListener() {
                        @Override public void onScrollChanged() {
                            if (liquidGlass() && navBar != null) {
                                navBar.invalidate(); // translates frost, no capture
                                // Recapture BEFORE the pad runs out, posted
                                // between frames (not inside onDraw, where
                                // re-entrant hierarchy draw could blank):
                                // either scroll direction stays fluid.
                                if (Math.abs(currentScrollY() - navBackdropScrollY) > dp(360)
                                        && navBackdropPage != null) {
                                    navBackdropPage = null;
                                    ui.post(new Runnable() { @Override public void run() {
                                        if (navBar != null) {
                                            captureNavBackdrop(navBar);
                                            navBar.invalidate();
                                        }
                                    }});
                                }
                                if (navBackdropIdle != null) ui.removeCallbacks(navBackdropIdle);
                                navBackdropIdle = new Runnable() { @Override public void run() {
                                    navBackdropPage = null; // refresh once when scroll settles
                                    if (navBar != null) {
                                        captureNavBackdrop(navBar);
                                        navBar.invalidate();
                                    }
                                }};
                                ui.postDelayed(navBackdropIdle, 160);
                            }
                        }
                    });
        }
        nav.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(84), Gravity.BOTTOM));
        nav.setClipChildren(false); nav.setClipToPadding(false); nav.setWillNotDraw(false);
        navPill = new View(this) {
            @Override protected void onDraw(Canvas cv) {
                if (!liquidGlass()) { super.onDraw(cv); return; }
                // Pure liquid glass pill: ALWAYS transparent neutral,
                // never theme-coloured. Selected icon/label gets theme
                // colour (updateLens). Only a faint glow/chromatic hint
                // appears while the pill enlarges (lensEnergy).
                float w = getWidth(), h = getHeight(), r = h / 2f;
                RectF rect = new RectF(1, 1, w - 1, h - 1);
                Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
                // Fully transparent fill: background shows exactly,
                // no grey tint. Rim + enlarge-glow only.
                paint.setColor(Color.TRANSPARENT);
                cv.drawRoundRect(rect, r, r, paint);
                paint.setShader(null);
                // Inner pill: crystal-clear cutout WITH its simple outline
                // restored (without it the pill is invisible). Inset by
                // half the stroke so the rim is never clipped and the
                // roundness stays intact.
                float sw = Math.max(1f, dp(1.35f));
                RectF rim = new RectF(sw/2f, sw/2f, w-sw/2f, h-sw/2f);
                // Chromatic shine ONLY when the enlarging pill grows
                // beyond the outer capsule edge (scaleY past capsule/pill
                // height ratio) — a faint split-light hint at the pill's
                // own side, never a separate coloured outline.
                float overflow = (getScaleY() - 1.18f) / 0.14f;
                if (overflow > 0.02f) {
                    float e = Math.min(1f, overflow);
                    Paint shine = new Paint(Paint.ANTI_ALIAS_FLAG);
                    shine.setStyle(Paint.Style.STROKE);
                    shine.setStrokeWidth(Math.max(1f, dp(0.8f)));
                    int a = Math.round(42f * e);
                    float off = dp(0.7f) * e;
                    shine.setColor(Color.argb(a, 255, 110, 110));
                    cv.drawRoundRect(new RectF(rim.left-off, rim.top, rim.right-off, rim.bottom),
                            rim.height()/2f, rim.height()/2f, shine);
                    shine.setColor(Color.argb(a, 110, 220, 255));
                    cv.drawRoundRect(new RectF(rim.left+off, rim.top, rim.right+off, rim.bottom),
                            rim.height()/2f, rim.height()/2f, shine);
                }
                drawSimpleOutline(cv, rim, rim.height()/2f);
            }
        };
        navPill.setClickable(false); navPill.setFocusable(false);
        nav.addView(navPill);
        LinearLayout row = new LinearLayout(this);
        navRow = row;
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(dp(8), dp(8), dp(8), dp(12));
        row.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        String[][] tabs = {{"receive", IC_WIFI, tr("Receive")}, {"send", IC_SEND, tr("Send")},
                {"settings", IC_SETTINGS, tr("Settings")}};
        for (int i = 0; i < tabs.length; i++) {
            final String[] tab = tabs[i];
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams ip = lp(0, ViewGroup.LayoutParams.MATCH_PARENT);
            ip.weight = 1f;
            item.setLayoutParams(ip);
            // Identical fixed boxes for all three tabs: same icon centre,
            // same label baseline inside the pill, in both styles.
            TextView ic = icon(tab[1], 24, muted);
            ic.setLayoutParams(lp(dp(64), dp(34)));
            ic.setGravity(Gravity.CENTER);
            ic.setIncludeFontPadding(false);
            ic.setLineSpacing(0, 1f);
            item.addView(ic);
            TextView label = text(tab[2], 12, muted, fontReg);
            label.setLayoutParams(lp(dp(96), dp(18)));
            label.setGravity(Gravity.CENTER);
            label.setIncludeFontPadding(false);
            label.setLineSpacing(0, 1f);
            label.setSingleLine(true);
            label.setPadding(0, 0, 0, 0);
            item.addView(label);
            navIcons[i] = ic; navLabels[i] = label;
            item.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { if (!tab[0].equals(page)) showPage(tab[0]); }
            });
            row.addView(item);
        }
        nav.addView(row);
        // navBar field not set yet during construction: style via local ref
        FrameLayout savedNav = navBar; navBar = nav; applyNavStyle(); navBar = savedNav;
        nav.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override public void onLayoutChange(View v, int l, int t, int r, int b,
                    int ol, int ot, int orr, int ob) {
                // Only real width changes reposition. Label typeface changes
                // also fire layout and used to cancel the slide mid-flight,
                // making the pill snap instead of sliding.
                int w = r - l;
                if (w != lastNavWidth) {
                    lastNavWidth = w;
                    // Real width change (rotation / Material<->glass margins):
                    // reposition exactly, even mid-slide, or the pill lands
                    // offset. Typeface-only layouts keep the same width.
                    positionPill(page, false);
                }
            }
        });
        return nav;
    }
    private void positionPill(String current, boolean animate) {
        if (navBar == null || navPill == null) return;
        int idx = tabIndex(current);
        if (idx < 0) idx = 0;
        int w = navBar.getWidth();
        if (w <= 0) return;
        final float itemW = (w - dp(16)) / 3f;
        float pillW = liquidGlass() ? Math.max(dp(64), itemW - dp(10)) : dp(64);
        final float x = dp(8) + idx * itemW + (itemW - pillW) / 2f;
        navPill.setBackground(liquidGlass() ? null : rounded(pillColor, 999));
        if (pillAnimator != null) pillAnimator.cancel();
        navPill.animate().cancel();
        if (animate && animationsOn()) {
            final float from = navPill.getTranslationX();
            pillAnimator = android.animation.ValueAnimator.ofFloat(from, x);
            pillAnimator.setDuration(liquidGlass() ? 560 : 380);
            pillAnimator.setInterpolator(liquidGlass()
                    ? new PathInterpolator(0.22f, 1f, 0.36f, 1f) // smooth, no bounce/jiggle
                    : new PathInterpolator(0.2f, 0f, 0f, 1f));
            final float startSX = navPill.getScaleX(), startSY = navPill.getScaleY();
            pillAnimator.addUpdateListener(new android.animation.ValueAnimator.AnimatorUpdateListener() {
                @Override public void onAnimationUpdate(android.animation.ValueAnimator a) {
                    float v = (Float) a.getAnimatedValue();
                    navPill.setTranslationX(v);
                    // gentle stretch while travelling, settles round at rest
                    float travel = Math.abs(x - from);
                    float f = a.getAnimatedFraction();
                    // Plateau envelope: grow in the first 15%, stay LARGE
                    // for the whole journey, settle only in the last 15%.
                    // (A sine wave shrank mid-travel and popped at the end.)
                    float wave = f < 0.15f ? f / 0.15f
                            : f > 0.85f ? Math.max(0f, (1f - f) / 0.15f) : 1f;
                    wave = wave * wave * (3f - 2f * wave);
                    if (liquidGlass()) {
                        float wide = Math.min(0.85f, 0.38f + travel / itemW * 0.34f);
                        float tSX = 1f + wide, tSY = 1.30f;
                        // grow from CURRENT scale (press/drag size), hold
                        // large, settle to 1 only at the very end
                        if (f < 0.15f) {
                            navPill.setScaleX(startSX + (tSX - startSX) * wave);
                            navPill.setScaleY(startSY + (tSY - startSY) * wave);
                        } else if (f > 0.85f) {
                            navPill.setScaleX(1f + (tSX - 1f) * wave);
                            navPill.setScaleY(1f + (tSY - 1f) * wave);
                        } else { navPill.setScaleX(tSX); navPill.setScaleY(tSY); }
                        lensEnergy = wave;
                    } else {
                        navPill.setScaleX(1f + 0.16f * wave);
                    }
                    updateLens();
                }
            });
            pillAnimator.addListener(new android.animation.AnimatorListenerAdapter() {
                @Override public void onAnimationEnd(android.animation.Animator a) {
                    navPill.setScaleX(1f); navPill.setScaleY(1f);
                    lensEnergy = 0f; lensPressed = false; updateLens();
                }
                @Override public void onAnimationCancel(android.animation.Animator a) {
                    // keep lensEnergy: a new slide/drag takes over, zeroing
                    // it flickered the chromatic edge
                    updateLens();
                }
            });
            pillAnimator.start();
        } else {
            navPill.setScaleX(1f); navPill.setScaleY(1f);
            lensEnergy = 0f;
            navPill.setTranslationX(x);
            updateLens();
        }
    }
    /** Floating glass capsule (Liquid Glass) vs full-width bar (Material). */
    private void applyNavStyle() {
        if (navBar == null) return;
        boolean glass = liquidGlass();
        if (navScrim != null) {
            navScrim.setVisibility(glass ? View.VISIBLE : View.GONE);
            if (glass) {
                GradientDrawable scrim = new GradientDrawable(
                        GradientDrawable.Orientation.TOP_BOTTOM,
                        new int[]{withAlpha(bg, 0), withAlpha(bg, 36), withAlpha(bg, 84)});
                navScrim.setBackground(scrim);
            }
        }
        FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(glass ? 72 : 84), Gravity.BOTTOM);
        if (glass) flp.setMargins(dp(16), 0, dp(16), dp(14));
        navBar.setLayoutParams(flp);
        if (glass) {
            navBar.setBackground(null); // custom matte+cutout in onDraw
            navBar.setElevation(0);
            navBar.invalidate();
        } else {
            navBar.setBackgroundColor(bg);
            navBar.setElevation(0);
        }
        // Lens draws OVER the icons (glass over magnified glyphs);
        // Material pill stays behind them.
        if (navPill != null && navRow != null) {
            if (glass) navBar.bringChildToFront(navPill);
            else navBar.bringChildToFront(navRow);
        }
        if (glass) for (int i=0;i<3;i++) if (navLabels[i]!=null) navLabels[i].setTypeface(fontSemi);
        if (navRow != null)
            navRow.setPadding(dp(8), dp(glass ? 0 : 8), dp(8), dp(glass ? 0 : 12));
        if (navPill != null) {
            FrameLayout.LayoutParams pillLp = new FrameLayout.LayoutParams(
                    dp(64), dp(glass ? 60 : 38));
            pillLp.topMargin = dp(glass ? 6 : 12); // icon centre = pill centre both styles
            navPill.setLayoutParams(pillLp);
            // width depends on laid-out nav width; positionPill centres it,
            // and onLayoutChange repositions when the width settles.
            navBar.post(new Runnable() {
                @Override public void run() {
                    if (navPill != null && navBar.getWidth() > 0) {
                        float itemW = (navBar.getWidth() - dp(16)) / 3f;
                        int pw = liquidGlass() ? Math.max(dp(64), Math.round(itemW - dp(10))) : dp(64);
                        FrameLayout.LayoutParams lp2 =
                                (FrameLayout.LayoutParams) navPill.getLayoutParams();
                        if (lp2.width != pw) { lp2.width = pw; navPill.setLayoutParams(lp2); }
                    }
                    positionPill(page, false);
                }
            });
        }
    }
    private void updateNavLabels() {
        String[] labels = {tr("Receive"), tr("Send"), tr("Settings")};
        for (int i = 0; i < 3; i++)
            if (navLabels[i] != null) navLabels[i].setText(labels[i]);
    }
    private void updateNavColors() {
        if (liquidGlass()) {
            if (navPill != null) navPill.setBackground(null);
            updateLens();
            return;
        }
        for (int i = 0; i < 3; i++) {
            if (navIcons[i] == null) continue;
            boolean active = tabNames[i].equals(page);
            navIcons[i].setTextColor(active ? ink : muted);
            navLabels[i].setTextColor(active ? ink : muted);
            navLabels[i].setTypeface(active ? fontSemi : fontReg);
            navIcons[i].setScaleX(1f); navIcons[i].setScaleY(1f);
            navLabels[i].setScaleX(1f); navLabels[i].setScaleY(1f);
        }
        if (navPill != null) navPill.setBackground(rounded(pillColor, 999));
    }
    private void updateNav(String current, boolean animate) {
        updateNavColors();
        positionPill(current, animate);
        int idx = tabIndex(current);
        if (!liquidGlass() && animate && animationsOn() && idx >= 0 && navIcons[idx] != null) {
            navIcons[idx].setScaleX(0.82f); navIcons[idx].setScaleY(0.82f);
            navIcons[idx].animate().scaleX(1f).scaleY(1f).setDuration(420)
                    .setInterpolator(new OvershootInterpolator(1.25f)).start();
            if (navLabels[idx] != null) {
                navLabels[idx].setScaleX(0.92f); navLabels[idx].setScaleY(0.92f);
                navLabels[idx].animate().scaleX(1f).scaleY(1f).setDuration(420)
                        .setInterpolator(new OvershootInterpolator(1.25f)).start();
            }
        }
    }

    private void pageHeader(String title, final String backTo) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView back = icon(IC_BACK, 26, ink);
        back.setLayoutParams(lp(dp(44), dp(44)));
        back.setGravity(Gravity.CENTER);
        pressable(back);
        back.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { onBackPressed(); }
        });
        row.addView(back);
        row.addView(text(title, 19, ink, fontSemi));
        row.setPadding(0, dp(4), 0, dp(14));
        contentBox.addView(row);
    }

    private TextView sectionLabel(String s) {
        TextView t = text(s, 14, muted, fontSemi);
        t.setPadding(dp(2), dp(20), 0, dp(8));
        return t;
    }

    private LinearLayout cardBox(int bgColor, float radius) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackground(rounded(bgColor, radius));
        c.setPadding(dp(18), dp(16), dp(18), dp(16));
        c.setMinimumHeight(dp(64));
        c.setLayoutParams(lpM(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 12));
        return c;
    }

    private View primaryButton(String label, final Action action) {
        TextView b = text(label, 15, onAccent, fontSemi);
        b.setGravity(Gravity.CENTER);
        b.setBackground(rounded(accentSoft, 999));
        b.setPadding(dp(26), dp(13), dp(26), dp(13));
        pressable(b);
        b.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { action.run(); }
        });
        return b;
    }
    private View outlineButton(String glyph, String label, final Action action) {
        LinearLayout b = new LinearLayout(this);
        b.setOrientation(LinearLayout.HORIZONTAL);
        b.setGravity(Gravity.CENTER);
        b.setBackground(roundedStroke(Color.TRANSPARENT, 999, muted, 1));
        b.setPadding(dp(20), dp(11), dp(20), dp(11));
        if (glyph != null) {
            TextView i = icon(glyph, 19, ink); i.setPadding(0, 0, dp(8), 0); b.addView(i);
        }
        b.addView(text(label, 14, ink, fontSemi));
        pressable(b);
        b.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { action.run(); }
        });
        return b;
    }

    private void toast(final String msg) {
        ui.post(new Runnable() {
            @Override public void run() { Toast.makeText(MainActivity.this, tr(msg), Toast.LENGTH_LONG).show(); }
        });
    }
    private void log(final String msg) {
        Log.i(TAG, msg);
        String time = new SimpleDateFormat("h:mm a", Locale.US).format(new Date());
        synchronized (activityLog) {
            activityLog.insert(0, "[" + time + "] " + msg + "\n");
            if (activityLog.length() > 16000) activityLog.setLength(16000);
        }
    }
    private void addHistory(String entry) {
        if (!pref("saveHistory", true)) return;
        String old = prefs.getString("history", "");
        String time = new SimpleDateFormat("MMM d, h:mm a", Locale.US).format(new Date());
        String next = time + "  •  " + entry + "\n" + old;
        if (next.length() > 8000) next = next.substring(0, 8000);
        prefs.edit().putString("history", next).commit();
    }


    private static java.util.Map<String, java.util.Map<String,String>> I18N;
    private String tr(String en) {
        if (en == null) return null;
        String lang = prefs == null ? "English" : prefs.getString("language", "System");
        if ("System".equals(lang)) lang = Locale.getDefault().getDisplayLanguage(Locale.ENGLISH);
        if ("English".equals(lang)) return en;
        if ("Mode".equals(en)) {
            if ("Bengali".equals(lang)) return "মোড";
            if ("Hindi".equals(lang)) return "मोड";
            if ("Spanish".equals(lang) || "Portuguese".equals(lang)) return "Modo";
            if ("French".equals(lang)) return "Mode";
            if ("German".equals(lang)) return "Modus";
            if ("Arabic".equals(lang)) return "الوضع";
            if ("Russian".equals(lang)) return "Режим";
            if ("Chinese".equals(lang)) return "模式";
            if ("Japanese".equals(lang)) return "モード";
            if ("Korean".equals(lang)) return "모드";
            if ("Italian".equals(lang)) return "Modalità";
            if ("Turkish".equals(lang)) return "Mod";
            if ("Urdu".equals(lang)) return "موڈ";
            if ("Indonesian".equals(lang)) return "Mode";
        }
        if (I18N == null) {
            I18N = new java.util.HashMap<>();
            String[] keys = {"Receive","Send","Settings","Ready to receive","Offline","Send/Receive by link","More sharing options","Nearby devices","General","Theme","Color","Language","Font","Animations","Quick Save","Require PIN","Save to folder","Save media to gallery","Auto Finish","Save to history","Network","Server","Device name","Advanced settings","Other","About Universal Send","Support Universal Send","Privacy Policy","Selection","File","Media","Paste","Text","Folder","App","History","Favorites","Troubleshoot","Search apps","Select Multiple Apps","Add device manually","Device Details","Verify","Favorite","Name","Version","Model","Address","Channels","Logs","Cancel","Accept","Confirm","Clear","Clear all","Open","Share","Save","Add","Done","System","Light","Dark","Custom","Regular","Encryption","Automatically accept requests","Available now","Active","Upcoming","Open Send","Open link","Manual IP address","Web link (browser)","LocalSend-compatible devices","Choose an option","Custom color","Brightness","Saturation","Apps (APK)","Author","Credits","Links","Changelog","Debugging","License Notices","More","Incoming","Outgoing","Searching for devices…","Loading apps…","Link copied","Server restarted","Server started","not set","All","Port","Device type","Device model","Discovery Timeout","Multicast address","Open this link in your browser:","Type a message…","Add to favorites","Added to favorites","Clear history","Unknown device","Upcoming — info only","Anyone on the same Wi-Fi network can open this link and upload files to this device. No app is needed on the other device.","Quick Save for \"Favorites\"","Exclude system apps","Exclude non-launchable apps","No transfers yet.\nSent and received files will appear here.","Serif","Mono","Condensed","Version","Share Universal Send","Copy Link","Set PIN","Change","Security","Discovery","Clear settings","Clear settings?","Settings cleared","No logs yet.","Discovery announcement sent","Debug Mode","Portable Mode","Running","Stopped","Fingerprint","Device","LocalSend source code (GitHub)","Universal Send is a free, open-source app for securely sharing files and messages with nearby devices over your local network, without internet.","It speaks the LocalSend protocol, so it works with LocalSend apps on Android, iOS, macOS, Windows and Linux, and with any browser through the send/receive link.","Salman Al Arafat — developer of Universal Send.","Built on the LocalSend protocol by Tien Do Nam (@Tienisto) and contributors. Full credit for the protocol and original app goes to them.","Material Icons by Google (Apache License 2.0). Inter typeface (SIL Open Font License 1.1).","Universal Send is independent and not affiliated with or endorsed by the LocalSend project.","Universal Send does not collect, store or share your personal data.","No account, analytics or advertising.","Files travel directly between devices on your local network and are not uploaded to a developer server.","Your device name, settings, favorites and history stay only on this device. Remove them with Clear settings in Debugging.","Anyone on the same Wi-Fi with the send/receive link can send or receive files. Use a PIN and turn off Quick Save on untrusted networks.","Developer: Salman Al Arafat.","What's new","More fonts, System defaults, full translations, and sharing the actual app APK.","Features","Send files, media, folders, text, clipboard content and app APKs.","Group sharing to several devices at once.","Send/Receive by link from any browser on the same Wi-Fi.","Favorites, manual adding, verification, Quick Save and PIN protection.","Theme, color and custom accent options.","Compatibility","Speaks LocalSend protocol v2 and works with LocalSend apps on other platforms.","First release: discovery, file and text transfer, group sharing and web sharing.","Ways to exchange files with Universal Send. Only working channels have an action button.","Discovery and transfer with LocalSend apps over your local network (protocol v2). Nearby devices appear on Send when online.","Anyone on the same Wi-Fi can open the link in a browser and send or receive files \u2014 no app is needed on the other device.","If discovery is blocked, type the other device's IP address on Send to connect directly.","KDE Connect uses its own pairing and protocol; use the KDE Connect app for that channel.","Planned. Google Quick Share has no public third-party API yet; the web link covers devices without the app.","Planned. For now the web link gives no-install browser send and receive on local Wi-Fi.","Encryption preference saved.","No browser found to open this link.","Senders will need this PIN before they can send files to you.","PIN saved","PIN cleared","Copyright © 2026 Salman Al Arafat. Free and open source.","Implements LocalSend protocol v2. LocalSend is copyright Tien Do Nam (@Tienisto) and contributors, Apache License 2.0.","Material Icons copyright Google LLC, Apache License 2.0. Inter copyright its authors, SIL Open Font License 1.1.","Not affiliated with or endorsed by LocalSend or Google.","Reset to default","Reset","Reset all settings to default?","All settings will return to their defaults. Favorites, history and received files will not be deleted.","Settings reset to default","Settings now stay saved, Reset to default added, and About back scroll fixed."};
            addLang(I18N, "Bengali", keys, new String[]{"গ্রহণ","পাঠান","সেটিংস","গ্রহণের জন্য প্রস্তুত","অফলাইন","লিংক দিয়ে পাঠান/গ্রহণ","আরো শেয়ারিং অপশন","কাছের ডিভাইস","সাধারণ","থিম","রঙ","ভাষা","ফন্ট","অ্যানিমেশন","কুইক সেভ","PIN লাগবে","ফোল্ডারে সেভ","গ্যালারিতে মিডিয়া সেভ","অটো ফিনিশ","হিস্ট্রিতে সেভ","নেটওয়ার্ক","সার্ভার","ডিভাইসের নাম","অ্যাডভান্সড সেটিংস","অন্যান্য","Universal Send সম্পর্কে","Universal Send সাপোর্ট","প্রাইভেসি পলিসি","নির্বাচন","ফাইল","মিডিয়া","পেস্ট","টেক্সট","ফোল্ডার","অ্যাপ","হিস্ট্রি","ফেভারিট","সমস্যা সমাধান","অ্যাপ খুঁজুন","একাধিক অ্যাপ নির্বাচন","ম্যানুয়ালি ডিভাইস যোগ","ডিভাইসের বিবরণ","যাচাই","ফেভারিট","নাম","ভার্সন","মডেল","ঠিকানা","চ্যানেল","লগ","বাতিল","গ্রহণ করুন","নিশ্চিত করুন","মুছুন","সব মুছুন","খুলুন","শেয়ার","সেভ","যোগ করুন","হয়ে গেছে","সিস্টেম","লাইট","ডার্ক","কাস্টম","রেগুলার","এনক্রিপশন","অটোমেটিক অনুরোধ গ্রহণ","এখন পাওয়া যাচ্ছে","চালু","আসছে","Send খুলুন","লিংক খুলুন","ম্যানুয়াল IP ঠিকানা","ওয়েব লিংক (ব্রাউজার)","LocalSend-সামঞ্জস্যপূর্ণ ডিভাইস","একটি অপশন বেছে নিন","কাস্টম রঙ","উজ্জ্বলতা","স্যাচুরেশন","অ্যাপস (APK)","লেখক","ক্রেডিট","লিংক","চেঞ্জলগ","ডিবাগিং","লাইসেন্স নোটিশ","আরো","আসছে (ইনকামিং)","যাচ্ছে (আউটগোয়িং)","ডিভাইস খুঁজছে…","অ্যাপ লোড হচ্ছে…","লিংক কপি হয়েছে","সার্ভার রিস্টার্ট হয়েছে","সার্ভার চালু হয়েছে","সেট করা নেই","সব","পোর্ট","ডিভাইসের ধরন","ডিভাইস মডেল","ডিসকভারি টাইমআউট","মাল্টিকাস্ট ঠিকানা","ব্রাউজারে এই লিংক খুলুন:","মেসেজ লিখুন…","ফেভারিটে যোগ করুন","ফেভারিটে যোগ হয়েছে","হিস্ট্রি মুছুন","অজানা ডিভাইস","আসছে — শুধু তথ্য","একই Wi-Fi-তে থাকা যে কেউ এই লিংক খুলে এই ডিভাইসে ফাইল আপলোড করতে পারবে। অন্য ডিভাইসে অ্যাপ লাগবে না।","\"ফেভারিট\"-এর জন্য কুইক সেভ","সিস্টেম অ্যাপ বাদ দিন","চালু হয় না এমন অ্যাপ বাদ দিন","এখনো কোনো ট্রান্সফার নেই।\nপাঠানো ও পাওয়া ফাইল এখানে দেখা যাবে।","Mono","Condensed","সংস্করণ","Universal Send শেয়ার করুন","লিঙ্ক কপি করুন","PIN সেট করুন","পরিবর্তন করুন","নিরাপত্তা","ডিসকভারি","সেটিংস মুছুন","সেটিংস মুছবেন?","সেটিংস মুছে ফেলা হয়েছে","এখনও কোনো লগ নেই।","ডিসকভারি ঘোষণা পাঠানো হয়েছে","ডিবাগ মোড","পোর্টেবল মোড","চলছে","বন্ধ","ফিঙ্গারপ্রিন্ট","ডিভাইস","LocalSend সোর্স কোড (GitHub)","Universal Send একটি বিনামূল্যের, ওপেন-সোর্স অ্যাপ, যার মাধ্যমে ইন্টারনেট ছাড়াই আপনার লোকাল নেটওয়ার্কে কাছাকাছি ডিভাইসের সঙ্গে নিরাপদে ফাইল ও বার্তা শেয়ার করা যায়।","এটি LocalSend প্রোটোকল ব্যবহার করে, তাই Android, iOS, macOS, Windows ও Linux-এ LocalSend অ্যাপের সঙ্গে এবং রিসিভ লিঙ্কের মাধ্যমে যেকোনো ব্রাউজারের সঙ্গে কাজ করে।","Salman Al Arafat — Universal Send-এর ডেভেলপার।","Tien Do Nam (@Tienisto) ও অবদানকারীদের LocalSend প্রোটোকলের উপর ভিত্তি করে তৈরি। প্রোটোকল ও মূল অ্যাপের সম্পূর্ণ কৃতিত্ব তাঁদেরই।","Google-এর Material Icons (Apache License 2.0)। Inter টাইপফেস (SIL Open Font License 1.1)।","Universal Send স্বাধীন এবং LocalSend প্রকল্পের সঙ্গে যুক্ত বা তাদের দ্বারা অনুমোদিত নয়।","Universal Send আপনার ব্যক্তিগত তথ্য সংগ্রহ, সংরক্ষণ বা শেয়ার করে না।","কোনো অ্যাকাউন্ট, অ্যানালিটিক্স বা বিজ্ঞাপন নেই।","ফাইল আপনার লোকাল নেটওয়ার্কে সরাসরি ডিভাইসগুলোর মধ্যে যাতায়াত করে এবং ডেভেলপারের সার্ভারে আপলোড করা হয় না।","আপনার ডিভাইসের নাম, সেটিংস, পছন্দের তালিকা ও ইতিহাস শুধু এই ডিভাইসেই থাকে। ডিবাগিং-এ সেটিংস মুছুন দিয়ে এগুলো সরিয়ে ফেলুন।","একই Wi-Fi-তে থাকা যে কেউ রিসিভ লিঙ্ক দিয়ে ফাইল আপলোড করতে পারবেন। অবিশ্বস্ত নেটওয়ার্কে PIN ব্যবহার করুন এবং দ্রুত সংরক্ষণ বন্ধ রাখুন।","ডেভেলপার: Salman Al Arafat।","নতুন কী আছে","আরও ফন্ট, সিস্টেম ডিফল্ট, সম্পূর্ণ অনুবাদ এবং আসল অ্যাপ APK শেয়ার করার সুবিধা।","বৈশিষ্ট্য","ফাইল, মিডিয়া, ফোল্ডার, টেক্সট, ক্লিপবোর্ডের বিষয়বস্তু ও অ্যাপ APK পাঠান।","একসঙ্গে একাধিক ডিভাইসে গ্রুপ শেয়ারিং।","একই Wi-Fi-তে যেকোনো ব্রাউজার থেকে লিঙ্কের মাধ্যমে গ্রহণ করুন।","একই Wi-Fi-তে যেকোনো ব্রাউজার থেকে লিংক দিয়ে পাঠান/গ্রহণ করুন।","থিম, রঙ ও কাস্টম অ্যাকসেন্ট বিকল্প।","সামঞ্জস্য","LocalSend প্রোটোকল v2 ব্যবহার করে এবং অন্যান্য প্ল্যাটফর্মের LocalSend অ্যাপের সঙ্গে কাজ করে।","প্রথম প্রকাশ: ডিসকভারি, ফাইল ও টেক্সট স্থানান্তর, গ্রুপ শেয়ারিং ও ওয়েব শেয়ারিং।","Universal Send দিয়ে ফাইল আদান-প্রদানের উপায়। শুধু কার্যকর চ্যানেলগুলোতেই অ্যাকশন বোতাম আছে।","আপনার লোকাল নেটওয়ার্কে LocalSend অ্যাপের সঙ্গে ডিসকভারি ও স্থানান্তর (প্রোটোকল v2)। কাছাকাছি ডিভাইস অনলাইন থাকলে Send-এ দেখা যায়।","একই Wi-Fi-তে থাকা যে কেউ ব্রাউজারে আপনার রিসিভ লিঙ্ক খুলে ফাইল আপলোড করতে পারবেন, কোনো অ্যাপের প্রয়োজন নেই।","ডিসকভারি ব্লক হলে সরাসরি সংযোগ করতে Send-এ অন্য ডিভাইসের IP ঠিকানা লিখুন।","KDE Connect তার নিজস্ব পেয়ারিং ও প্রোটোকল ব্যবহার করে; ওই চ্যানেলের জন্য KDE Connect অ্যাপ ব্যবহার করুন।","পরিকল্পিত। Google Quick Share-এর এখনও কোনো পাবলিক তৃতীয়-পক্ষ API নেই; অ্যাপ ছাড়া ডিভাইসের জন্য ওয়েব লিঙ্কই যথেষ্ট।","পরিকল্পিত। আপাতত ওয়েব লিঙ্ক লোকাল Wi-Fi-তে ইনস্টল ছাড়াই ব্রাউজার থেকে আপলোডের সুবিধা দেয়।","এনক্রিপশন পছন্দ সংরক্ষণ করা হয়েছে।","এই লিঙ্ক খোলার জন্য কোনো ব্রাউজার পাওয়া যায়নি।","আপনাকে ফাইল পাঠানোর আগে প্রেরকদের এই PIN লাগবে।","PIN সংরক্ষণ করা হয়েছে","PIN মুছে ফেলা হয়েছে","কপিরাইট © 2026 Salman Al Arafat। বিনামূল্যে ও ওপেন সোর্স।","LocalSend প্রোটোকল v2 বাস্তবায়ন করে। LocalSend-এর কপিরাইট Tien Do Nam (@Tienisto) ও অবদানকারীদের, Apache License 2.0।","Material Icons-এর কপিরাইট Google LLC, Apache License 2.0। Inter-এর কপিরাইট এর লেখকদের, SIL Open Font License 1.1।","LocalSend বা Google-এর সঙ্গে যুক্ত বা তাদের দ্বারা অনুমোদিত নয়।","LocalSend বা Google-এর সঙ্গে যুক্ত বা তাদের দ্বারা অনুমোদিত নয়।","ডিফল্টে রিসেট","রিসেট","সব সেটিংস ডিফল্টে রিসেট করবেন?","সব সেটিংস ডিফল্টে ফিরে যাবে। ফেভারিট, হিস্ট্রি আর পাওয়া ফাইল মুছবে না।","সেটিংস ডিফল্টে রিসেট হয়েছে","সেটিংস এখন সেভ থাকে, ডিফল্টে রিসেট যোগ হয়েছে, আর About থেকে back-এ scroll ঠিক হয়েছে।"});
            addLang(I18N, "Hindi", keys, new String[]{"प्राप्त करें","भेजें","सेटिंग्स","प्राप्त करने के लिए तैयार","ऑफ़लाइन","लिंक से भेजें/प्राप्त करें","अधिक साझाकरण विकल्प","पास के डिवाइस","सामान्य","थीम","रंग","भाषा","फ़ॉन्ट","एनिमेशन","क्विक सेव","PIN आवश्यक","फ़ोल्डर में सेव","गैलरी में मीडिया सेव","ऑटो फ़िनिश","इतिहास में सेव","नेटवर्क","सर्वर","डिवाइस का नाम","उन्नत सेटिंग्स","अन्य","Universal Send के बारे में","Universal Send समर्थन","गोपनीयता नीति","चयन","फ़ाइल","मीडिया","पेस्ट","टेक्स्ट","फ़ोल्डर","ऐप","इतिहास","पसंदीदा","समस्या समाधान","ऐप खोजें","कई ऐप चुनें","मैन्युअल डिवाइस जोड़ें","डिवाइस विवरण","सत्यापित करें","पसंदीदा","नाम","संस्करण","मॉडल","पता","चैनल","लॉग","रद्द करें","स्वीकार करें","पुष्टि करें","साफ़ करें","सब साफ़ करें","खोलें","साझा करें","सेव करें","जोड़ें","हो गया","सिस्टम","लाइट","डार्क","कस्टम","रेगुलर","एन्क्रिप्शन","अनुरोध स्वतः स्वीकार करें","अभी उपलब्ध","सक्रिय","आगामी","Send खोलें","लिंक खोलें","मैन्युअल IP पता","वेब लिंक (ब्राउज़र)","LocalSend-संगत डिवाइस","एक विकल्प चुनें","कस्टम रंग","चमक","संतृप्ति","ऐप्स (APK)","लेखक","क्रेडिट","लिंक","परिवर्तन लॉग","डिबगिंग","लाइसेंस सूचना","अधिक","आने वाला","जाने वाला","डिवाइस खोज रहे हैं…","ऐप लोड हो रहे हैं…","लिंक कॉपी हुआ","सर्वर पुनः आरंभ हुआ","सर्वर शुरू हुआ","सेट नहीं","सभी","पोर्ट","डिवाइस प्रकार","डिवाइस मॉडल","डिस्कवरी टाइमआउट","मल्टीकास्ट पता","ब्राउज़र में यह लिंक खोलें:","संदेश लिखें…","पसंदीदा में जोड़ें","पसंदीदा में जोड़ा गया","इतिहास साफ़ करें","अज्ञात डिवाइस","आगामी — केवल जानकारी","एक ही Wi-Fi पर कोई भी यह लिंक खोलकर इस डिवाइस पर फ़ाइल अपलोड कर सकता है। दूसरे डिवाइस पर ऐप की ज़रूरत नहीं।","\"पसंदीदा\" के लिए क्विक सेव","सिस्टम ऐप हटाएँ","न चलने वाले ऐप हटाएँ","अभी कोई ट्रांसफ़र नहीं।\nभेजी और प्राप्त फ़ाइलें यहाँ दिखेंगी।","Mono","Condensed","संस्करण","Universal Send साझा करें","लिंक कॉपी करें","PIN सेट करें","बदलें","सुरक्षा","डिस्कवरी","सेटिंग्स साफ़ करें","सेटिंग्स साफ़ करें?","सेटिंग्स साफ़ की गईं","अभी तक कोई लॉग नहीं।","डिस्कवरी घोषणा भेजी गई","डीबग मोड","पोर्टेबल मोड","चल रहा है","रुका हुआ","फ़िंगरप्रिंट","डिवाइस","LocalSend स्रोत कोड (GitHub)","Universal Send एक मुफ़्त, ओपन-सोर्स ऐप है जिससे बिना इंटरनेट के अपने स्थानीय नेटवर्क पर नज़दीकी डिवाइसों के साथ फ़ाइलें और संदेश सुरक्षित रूप से साझा किए जा सकते हैं।","यह LocalSend प्रोटोकॉल का उपयोग करता है, इसलिए Android, iOS, macOS, Windows और Linux पर LocalSend ऐप्स के साथ तथा रिसीव लिंक के ज़रिए किसी भी ब्राउज़र के साथ काम करता है।","Salman Al Arafat — Universal Send के डेवलपर।","Tien Do Nam (@Tienisto) और योगदानकर्ताओं के LocalSend प्रोटोकॉल पर आधारित। प्रोटोकॉल और मूल ऐप का पूरा श्रेय उन्हीं को जाता है।","Google के Material Icons (Apache License 2.0)। Inter टाइपफ़ेस (SIL Open Font License 1.1)।","Universal Send स्वतंत्र है और LocalSend परियोजना से संबद्ध या उसके द्वारा समर्थित नहीं है।","Universal Send आपका व्यक्तिगत डेटा एकत्र, संग्रहीत या साझा नहीं करता।","कोई खाता, एनालिटिक्स या विज्ञापन नहीं।","फ़ाइलें आपके स्थानीय नेटवर्क पर सीधे डिवाइसों के बीच जाती हैं और किसी डेवलपर सर्वर पर अपलोड नहीं होतीं।","आपके डिवाइस का नाम, सेटिंग्स, पसंदीदा और इतिहास केवल इसी डिवाइस पर रहते हैं। डीबगिंग में सेटिंग्स साफ़ करें से इन्हें हटाएँ।","एक ही Wi-Fi पर मौजूद कोई भी व्यक्ति रिसीव लिंक से फ़ाइलें अपलोड कर सकता है। अविश्वसनीय नेटवर्क पर PIN का उपयोग करें और त्वरित सहेजें बंद रखें।","डेवलपर: Salman Al Arafat।","नया क्या है","और फ़ॉन्ट, सिस्टम डिफ़ॉल्ट, पूर्ण अनुवाद और असली ऐप APK साझा करने की सुविधा।","विशेषताएँ","फ़ाइलें, मीडिया, फ़ोल्डर, टेक्स्ट, क्लिपबोर्ड सामग्री और ऐप APK भेजें।","एक साथ कई डिवाइसों पर समूह साझाकरण।","एक ही Wi-Fi पर किसी भी ब्राउज़र से लिंक के ज़रिए प्राप्त करें।","एक ही Wi-Fi पर किसी भी ब्राउज़र से लिंक द्वारा भेजें/प्राप्त करें।","थीम, रंग और कस्टम एक्सेंट विकल्प।","संगतता","LocalSend प्रोटोकॉल v2 का उपयोग करता है और अन्य प्लेटफ़ॉर्म पर LocalSend ऐप्स के साथ काम करता है।","पहला संस्करण: डिस्कवरी, फ़ाइल और टेक्स्ट स्थानांतरण, समूह साझाकरण और वेब साझाकरण।","Universal Send से फ़ाइलों का आदान-प्रदान करने के तरीके। केवल कार्यरत चैनलों पर एक्शन बटन है।","आपके स्थानीय नेटवर्क पर LocalSend ऐप्स के साथ डिस्कवरी और स्थानांतरण (प्रोटोकॉल v2)। नज़दीकी डिवाइस ऑनलाइन होने पर Send में दिखाई देते हैं।","एक ही Wi-Fi पर मौजूद कोई भी व्यक्ति ब्राउज़र में आपका रिसीव लिंक खोलकर फ़ाइलें अपलोड कर सकता है, किसी ऐप की आवश्यकता नहीं।","यदि डिस्कवरी अवरुद्ध हो, तो सीधे जुड़ने के लिए Send में दूसरे डिवाइस का IP पता लिखें।","KDE Connect अपनी स्वयं की पेयरिंग और प्रोटोकॉल का उपयोग करता है; उस चैनल के लिए KDE Connect ऐप का उपयोग करें।","योजनाबद्ध। Google Quick Share का अभी कोई सार्वजनिक तृतीय-पक्ष API नहीं है; बिना ऐप वाले डिवाइसों के लिए वेब लिंक उपलब्ध है।","योजनाबद्ध। फ़िलहाल वेब लिंक स्थानीय Wi-Fi पर बिना इंस्टॉल किए ब्राउज़र से अपलोड की सुविधा देता है।","एन्क्रिप्शन प्राथमिकता सहेजी गई।","यह लिंक खोलने के लिए कोई ब्राउज़र नहीं मिला।","आपको फ़ाइलें भेजने से पहले भेजने वालों को इस PIN की आवश्यकता होगी।","PIN सहेजा गया","PIN साफ़ किया गया","कॉपीराइट © 2026 Salman Al Arafat। मुफ़्त और ओपन सोर्स।","LocalSend प्रोटोकॉल v2 लागू करता है। LocalSend का कॉपीराइट Tien Do Nam (@Tienisto) और योगदानकर्ताओं का है, Apache License 2.0।","Material Icons का कॉपीराइट Google LLC, Apache License 2.0। Inter का कॉपीराइट इसके लेखकों का है, SIL Open Font License 1.1।","LocalSend या Google से संबद्ध या उनके द्वारा समर्थित नहीं।","LocalSend या Google से संबद्ध या उनके द्वारा समर्थित नहीं।","डिफ़ॉल्ट पर रीसेट","रीसेट","सभी सेटिंग्स डिफ़ॉल्ट पर रीसेट करें?","सभी सेटिंग्स डिफ़ॉल्ट पर लौट जाएंगी। पसंदीदा, इतिहास और प्राप्त फ़ाइलें नहीं हटेंगी।","सेटिंग्स डिफ़ॉल्ट पर रीसेट हो गईं","सेटिंग्स अब सेव रहती हैं, डिफ़ॉल्ट पर रीसेट जोड़ा गया, और About से back पर scroll ठीक हुआ।"});
            addLang(I18N, "Spanish", keys, new String[]{"Recibir","Enviar","Ajustes","Listo para recibir","Sin conexión","Enviar/Recibir por enlace","Más opciones para compartir","Dispositivos cercanos","General","Tema","Color","Idioma","Fuente","Animaciones","Guardado rápido","Requerir PIN","Guardar en carpeta","Guardar medios en galería","Finalizar automático","Guardar en historial","Red","Servidor","Nombre del dispositivo","Ajustes avanzados","Otros","Acerca de Universal Send","Apoyar Universal Send","Política de privacidad","Selección","Archivo","Medios","Pegar","Texto","Carpeta","App","Historial","Favoritos","Solucionar problemas","Buscar apps","Seleccionar varias apps","Añadir dispositivo manualmente","Detalles del dispositivo","Verificar","Favorito","Nombre","Versión","Modelo","Dirección","Canales","Registros","Cancelar","Aceptar","Confirmar","Borrar","Borrar todo","Abrir","Compartir","Guardar","Añadir","Hecho","Sistema","Claro","Oscuro","Personalizado","Regular","Aceptar solicitudes automáticamente","Disponible ahora","Activo","Próximamente","Abrir Enviar","Abrir enlace","Dirección IP manual","Enlace web (navegador)","Dispositivos compatibles con LocalSend","Elige una opción","Color personalizado","Brillo","Saturación","Aplicaciones (APK)","Autor","Créditos","Enlaces","Registro de cambios","Depuración","Avisos de licencia","Más","Entrante","Saliente","Buscando dispositivos…","Cargando aplicaciones…","Enlace copiado","Servidor reiniciado","Servidor iniciado","sin configurar","Todo","Puerto","Tipo de dispositivo","Modelo del dispositivo","Tiempo de espera de descubrimiento","Dirección de multidifusión","Abre este enlace en tu navegador:","Escribe un mensaje…","Añadir a favoritos","Añadido a favoritos","Borrar historial","Dispositivo desconocido","Próximamente — solo información","Cualquiera en la misma red Wi-Fi puede abrir este enlace y subir archivos a este dispositivo. No se necesita ninguna aplicación en el otro dispositivo.","Guardado rápido para «Favoritos»","Excluir aplicaciones del sistema","Excluir aplicaciones que no se pueden iniciar","Aún no hay transferencias.\nLos archivos enviados y recibidos aparecerán aquí.","Serif","Mono","Condensed","Versión","Compartir Universal Send","Copiar enlace","Establecer PIN","Cambiar","Seguridad","Descubrimiento","Borrar ajustes","¿Borrar ajustes?","Ajustes borrados","Aún no hay registros.","Anuncio de descubrimiento enviado","Modo de depuración","Modo portátil","En ejecución","Detenido","Huella digital","Dispositivo","Código fuente de LocalSend (GitHub)","Universal Send es una aplicación gratuita y de código abierto para compartir archivos y mensajes de forma segura con dispositivos cercanos en tu red local, sin internet.","Utiliza el protocolo LocalSend, por lo que funciona con las aplicaciones LocalSend en Android, iOS, macOS, Windows y Linux, y con cualquier navegador mediante el enlace de recepción.","Salman Al Arafat, desarrollador de Universal Send.","Basado en el protocolo LocalSend de Tien Do Nam (@Tienisto) y colaboradores. Todo el crédito del protocolo y de la aplicación original es para ellos.","Material Icons de Google (Apache License 2.0). Tipografía Inter (SIL Open Font License 1.1).","Universal Send es independiente y no está afiliado ni respaldado por el proyecto LocalSend.","Universal Send no recopila, almacena ni comparte tus datos personales.","Sin cuenta, analíticas ni publicidad.","Los archivos viajan directamente entre dispositivos en tu red local y no se suben a un servidor del desarrollador.","El nombre de tu dispositivo, los ajustes, los favoritos y el historial permanecen solo en este dispositivo. Elimínalos con Borrar ajustes en Depuración.","Cualquiera en la misma Wi-Fi con el enlace de recepción puede subir archivos. Usa un PIN y desactiva el Guardado rápido en redes no confiables.","Desarrollador: Salman Al Arafat.","Novedades","Más fuentes, valores predeterminados del sistema, traducciones completas y la posibilidad de compartir el APK real de la aplicación.","Funciones","Envía archivos, contenido multimedia, carpetas, texto, contenido del portapapeles y APK de aplicaciones.","Compartido en grupo con varios dispositivos a la vez.","Recibe mediante un enlace desde cualquier navegador en la misma Wi-Fi.","Envía/recibe por enlace desde cualquier navegador en la misma Wi-Fi.","Opciones de tema, color y acento personalizado.","Compatibilidad","Utiliza el protocolo LocalSend v2 y funciona con aplicaciones LocalSend en otras plataformas.","Primera versión: descubrimiento, transferencia de archivos y texto, compartido en grupo y compartido web.","Formas de intercambiar archivos con Universal Send. Solo los canales funcionales tienen un botón de acción.","Descubrimiento y transferencia con aplicaciones LocalSend en tu red local (protocolo v2). Los dispositivos cercanos aparecen en Enviar cuando están en línea.","Cualquiera en la misma Wi-Fi puede abrir tu enlace de recepción en un navegador y subir archivos, sin necesidad de aplicación.","Si el descubrimiento está bloqueado, escribe la dirección IP del otro dispositivo en Enviar para conectarte directamente.","KDE Connect usa su propio emparejamiento y protocolo; usa la aplicación KDE Connect para ese canal.","Previsto. Google Quick Share aún no tiene una API pública para terceros; el enlace web cubre los dispositivos sin la aplicación.","Previsto. Por ahora, el enlace web permite subir desde el navegador sin instalar nada en la Wi-Fi local.","Preferencia de cifrado guardada.","No se encontró ningún navegador para abrir este enlace.","Los remitentes necesitarán este PIN antes de poder enviarte archivos.","PIN guardado","PIN borrado","Copyright © 2026 Salman Al Arafat. Gratuito y de código abierto.","Implementa el protocolo LocalSend v2. LocalSend es copyright de Tien Do Nam (@Tienisto) y colaboradores, Apache License 2.0.","Material Icons es copyright de Google LLC, Apache License 2.0. Inter es copyright de sus autores, SIL Open Font License 1.1.","Sin afiliación ni respaldo de LocalSend ni de Google.","Sin afiliación ni respaldo de LocalSend ni de Google.","Restablecer valores predeterminados","Restablecer","¿Restablecer todos los ajustes?","Todos los ajustes volverán a sus valores predeterminados. Favoritos, historial y archivos recibidos no se borrarán.","Ajustes restablecidos","Los ajustes ahora se guardan, se añadió restablecer y se corrigió el desplazamiento al volver desde Acerca de."});
            addLang(I18N, "French", keys, new String[]{"Recevoir","Envoyer","Paramètres","Prêt à recevoir","Hors ligne","Envoyer/Recevoir par lien","Plus d'options de partage","Appareils à proximité","Général","Thème","Couleur","Langue","Police","Animations","Enregistrement rapide","PIN requis","Enregistrer dans un dossier","Enregistrer les médias dans la galerie","Terminer auto","Enregistrer dans l'historique","Réseau","Serveur","Nom de l'appareil","Paramètres avancés","Autres","À propos d'Universal Send","Soutenir Universal Send","Politique de confidentialité","Sélection","Fichier","Média","Coller","Texte","Dossier","App","Historique","Favoris","Dépannage","Rechercher des apps","Sélectionner plusieurs apps","Ajouter un appareil manuellement","Détails de l'appareil","Vérifier","Favori","Nom","Version","Modèle","Adresse","Canaux","Journaux","Annuler","Accepter","Confirmer","Effacer","Tout effacer","Ouvrir","Partager","Enregistrer","Ajouter","Terminé","Système","Clair","Sombre","Personnalisé","Régulier","Accepter automatiquement les demandes","Disponible maintenant","Actif","À venir","Ouvrir Envoyer","Ouvrir le lien","Adresse IP manuelle","Lien web (navigateur)","Appareils compatibles avec LocalSend","Choisissez une option","Couleur personnalisée","Luminosité","Saturation","Applications (APK)","Auteur","Crédits","Liens","Journal des modifications","Débogage","Mentions de licence","Plus","Entrant","Sortant","Recherche d’appareils…","Chargement des applications…","Lien copié","Serveur redémarré","Serveur démarré","non défini","Tout","Port","Type d’appareil","Modèle d’appareil","Délai de découverte","Adresse multicast","Ouvrez ce lien dans votre navigateur :","Écrivez un message…","Ajouter aux favoris","Ajouté aux favoris","Effacer l’historique","Appareil inconnu","À venir — information uniquement","Toute personne sur le même réseau Wi-Fi peut ouvrir ce lien et téléverser des fichiers vers cet appareil. Aucune application n’est nécessaire sur l’autre appareil.","Enregistrement rapide pour « Favoris »","Exclure les applications système","Exclure les applications non lançables","Aucun transfert pour le moment.\nLes fichiers envoyés et reçus apparaîtront ici.","Serif","Mono","Condensed","Version","Partager Universal Send","Copier le lien","Définir un PIN","Modifier","Sécurité","Découverte","Effacer les paramètres","Effacer les paramètres ?","Paramètres effacés","Aucun journal pour le moment.","Annonce de découverte envoyée","Mode débogage","Mode portable","En cours d’exécution","Arrêté","Empreinte","Appareil","Code source de LocalSend (GitHub)","Universal Send est une application gratuite et open source pour partager en toute sécurité des fichiers et des messages avec des appareils proches sur votre réseau local, sans internet.","Elle utilise le protocole LocalSend et fonctionne donc avec les applications LocalSend sur Android, iOS, macOS, Windows et Linux, ainsi qu’avec tout navigateur via le lien de réception.","Salman Al Arafat — développeur d’Universal Send.","Basé sur le protocole LocalSend de Tien Do Nam (@Tienisto) et des contributeurs. Tout le mérite du protocole et de l’application originale leur revient.","Material Icons de Google (Apache License 2.0). Police Inter (SIL Open Font License 1.1).","Universal Send est indépendant et n’est ni affilié au projet LocalSend ni approuvé par lui.","Universal Send ne collecte, ne stocke ni ne partage vos données personnelles.","Aucun compte, aucune analyse, aucune publicité.","Les fichiers transitent directement entre les appareils sur votre réseau local et ne sont pas téléversés sur un serveur du développeur.","Le nom de votre appareil, vos paramètres, vos favoris et votre historique restent uniquement sur cet appareil. Supprimez-les avec Effacer les paramètres dans Débogage.","Toute personne sur le même Wi-Fi disposant du lien de réception peut téléverser des fichiers. Utilisez un PIN et désactivez l’Enregistrement rapide sur les réseaux non fiables.","Développeur : Salman Al Arafat.","Nouveautés","Plus de polices, valeurs par défaut du système, traductions complètes et partage de l’APK réel de l’application.","Fonctionnalités","Envoyez des fichiers, des médias, des dossiers, du texte, le contenu du presse-papiers et des APK d’applications.","Partage en groupe vers plusieurs appareils à la fois.","Recevez via un lien depuis tout navigateur sur le même Wi-Fi.","Envoyez/recevez par lien depuis n'importe quel navigateur sur le même Wi-Fi.","Options de thème, de couleur et d’accent personnalisé.","Compatibilité","Utilise le protocole LocalSend v2 et fonctionne avec les applications LocalSend sur d’autres plateformes.","Première version : découverte, transfert de fichiers et de texte, partage en groupe et partage web.","Moyens d’échanger des fichiers avec Universal Send. Seuls les canaux fonctionnels ont un bouton d’action.","Découverte et transfert avec les applications LocalSend sur votre réseau local (protocole v2). Les appareils proches apparaissent dans Envoyer lorsqu’ils sont en ligne.","Toute personne sur le même Wi-Fi peut ouvrir votre lien de réception dans un navigateur et téléverser des fichiers, sans application.","Si la découverte est bloquée, saisissez l’adresse IP de l’autre appareil dans Envoyer pour vous connecter directement.","KDE Connect utilise son propre appairage et son propre protocole ; utilisez l’application KDE Connect pour ce canal.","Prévu. Google Quick Share n’a pas encore d’API publique pour les tiers ; le lien web couvre les appareils sans l’application.","Prévu. Pour l’instant, le lien web permet un téléversement depuis le navigateur sans installation sur le Wi-Fi local.","Préférence de chiffrement enregistrée.","Aucun navigateur trouvé pour ouvrir ce lien.","Les expéditeurs auront besoin de ce PIN avant de pouvoir vous envoyer des fichiers.","PIN enregistré","PIN effacé","Copyright © 2026 Salman Al Arafat. Gratuit et open source.","Implémente le protocole LocalSend v2. LocalSend est sous copyright de Tien Do Nam (@Tienisto) et des contributeurs, Apache License 2.0.","Material Icons est sous copyright de Google LLC, Apache License 2.0. Inter est sous copyright de ses auteurs, SIL Open Font License 1.1.","Non affilié à LocalSend ou Google et non approuvé par eux.","Non affilié à LocalSend ou Google et non approuvé par eux.","Réinitialiser par défaut","Réinitialiser","Réinitialiser tous les paramètres ?","Tous les paramètres reviendront par défaut. Favoris, historique et fichiers reçus ne seront pas supprimés.","Paramètres réinitialisés","Les paramètres restent enregistrés, réinitialisation ajoutée et défilement au retour depuis À propos corrigé."});
            addLang(I18N, "German", keys, new String[]{"Empfangen","Senden","Einstellungen","Bereit zum Empfangen","Offline","Per Link senden/empfangen","Weitere Freigabeoptionen","Geräte in der Nähe","Allgemein","Design","Farbe","Sprache","Schrift","Animationen","Schnellspeichern","PIN erforderlich","In Ordner speichern","Medien in Galerie speichern","Auto-Fertig","Im Verlauf speichern","Netzwerk","Server","Gerätename","Erweiterte Einstellungen","Sonstiges","Über Universal Send","Universal Send unterstützen","Datenschutz","Auswahl","Datei","Medien","Einfügen","Text","Ordner","App","Verlauf","Favoriten","Fehlerbehebung","Apps suchen","Mehrere Apps auswählen","Gerät manuell hinzufügen","Gerätedetails","Prüfen","Favorit","Name","Version","Modell","Adresse","Kanäle","Protokolle","Abbrechen","Annehmen","Bestätigen","Löschen","Alles löschen","Öffnen","Teilen","Speichern","Hinzufügen","Fertig","System","Hell","Dunkel","Benutzerdefiniert","Regular","Anfragen automatisch annehmen","Jetzt verfügbar","Aktiv","Demnächst","Senden öffnen","Link öffnen","Manuelle IP-Adresse","Weblink (Browser)","Mit LocalSend kompatible Geräte","Wählen Sie eine Option","Benutzerdefinierte Farbe","Helligkeit","Sättigung","Apps (APK)","Autor","Credits","Links","Änderungsprotokoll","Fehlerbehebung","Lizenzhinweise","Mehr","Eingehend","Ausgehend","Geräte werden gesucht…","Apps werden geladen…","Link kopiert","Server neu gestartet","Server gestartet","nicht festgelegt","Alle","Port","Gerätetyp","Gerätemodell","Erkennungs-Timeout","Multicast-Adresse","Öffnen Sie diesen Link in Ihrem Browser:","Nachricht eingeben…","Zu Favoriten hinzufügen","Zu Favoriten hinzugefügt","Verlauf löschen","Unbekanntes Gerät","Demnächst — nur zur Information","Jeder im selben Wi-Fi-Netzwerk kann diesen Link öffnen und Dateien auf dieses Gerät hochladen. Auf dem anderen Gerät ist keine App erforderlich.","Schnellspeichern für „Favoriten“","System-Apps ausschließen","Nicht startbare Apps ausschließen","Noch keine Übertragungen.\nGesendete und empfangene Dateien erscheinen hier.","Serif","Mono","Condensed","Version","Universal Send teilen","Link kopieren","PIN festlegen","Ändern","Sicherheit","Erkennung","Einstellungen löschen","Einstellungen löschen?","Einstellungen gelöscht","Noch keine Protokolle.","Erkennungsankündigung gesendet","Debug-Modus","Portabler Modus","Läuft","Gestoppt","Fingerabdruck","Gerät","LocalSend-Quellcode (GitHub)","Universal Send ist eine kostenlose Open-Source-App zum sicheren Teilen von Dateien und Nachrichten mit Geräten in der Nähe über Ihr lokales Netzwerk, ohne Internet.","Sie verwendet das LocalSend-Protokoll und funktioniert daher mit LocalSend-Apps unter Android, iOS, macOS, Windows und Linux sowie über den Empfangslink mit jedem Browser.","Salman Al Arafat — Entwickler von Universal Send.","Aufgebaut auf dem LocalSend-Protokoll von Tien Do Nam (@Tienisto) und Mitwirkenden. Die gesamte Anerkennung für das Protokoll und die ursprüngliche App gebührt ihnen.","Material Icons von Google (Apache License 2.0). Schriftart Inter (SIL Open Font License 1.1).","Universal Send ist unabhängig und nicht mit dem LocalSend-Projekt verbunden oder von ihm unterstützt.","Universal Send sammelt, speichert oder teilt Ihre persönlichen Daten nicht.","Kein Konto, keine Analyse, keine Werbung.","Dateien werden direkt zwischen Geräten in Ihrem lokalen Netzwerk übertragen und nicht auf einen Entwicklerserver hochgeladen.","Ihr Gerätename, Ihre Einstellungen, Favoriten und Ihr Verlauf bleiben nur auf diesem Gerät. Entfernen Sie sie mit Einstellungen löschen unter Fehlerbehebung.","Jeder im selben Wi-Fi mit dem Empfangslink kann Dateien hochladen. Verwenden Sie eine PIN und schalten Sie Schnellspeichern in nicht vertrauenswürdigen Netzwerken aus.","Entwickler: Salman Al Arafat.","Neuigkeiten","Mehr Schriftarten, Systemstandards, vollständige Übersetzungen und das Teilen der tatsächlichen App-APK.","Funktionen","Senden Sie Dateien, Medien, Ordner, Text, Zwischenablageinhalte und App-APKs.","Gruppenfreigabe an mehrere Geräte gleichzeitig.","Empfangen Sie über einen Link von jedem Browser im selben Wi-Fi.","Per Link aus jedem Browser im selben WLAN senden/empfangen.","Optionen für Design, Farbe und benutzerdefinierte Akzentfarbe.","Kompatibilität","Verwendet das LocalSend-Protokoll v2 und funktioniert mit LocalSend-Apps auf anderen Plattformen.","Erste Version: Erkennung, Datei- und Textübertragung, Gruppenfreigabe und Webfreigabe.","Möglichkeiten zum Dateiaustausch mit Universal Send. Nur funktionierende Kanäle haben eine Aktionsschaltfläche.","Erkennung und Übertragung mit LocalSend-Apps in Ihrem lokalen Netzwerk (Protokoll v2). Geräte in der Nähe erscheinen unter Senden, wenn sie online sind.","Jeder im selben Wi-Fi kann Ihren Empfangslink in einem Browser öffnen und Dateien hochladen, ohne App.","Wenn die Erkennung blockiert ist, geben Sie unter Senden die IP-Adresse des anderen Geräts ein, um sich direkt zu verbinden.","KDE Connect verwendet seine eigene Kopplung und sein eigenes Protokoll; verwenden Sie für diesen Kanal die KDE-Connect-App.","Geplant. Google Quick Share hat noch keine öffentliche API für Dritte; der Weblink deckt Geräte ohne App ab.","Geplant. Vorerst ermöglicht der Weblink einen Upload über den Browser ohne Installation im lokalen Wi-Fi.","Verschlüsselungseinstellung gespeichert.","Kein Browser zum Öffnen dieses Links gefunden.","Absender benötigen diese PIN, bevor sie Ihnen Dateien senden können.","PIN gespeichert","PIN gelöscht","Copyright © 2026 Salman Al Arafat. Kostenlos und Open Source.","Implementiert das LocalSend-Protokoll v2. LocalSend ist urheberrechtlich geschützt durch Tien Do Nam (@Tienisto) und Mitwirkende, Apache License 2.0.","Material Icons urheberrechtlich geschützt durch Google LLC, Apache License 2.0. Inter urheberrechtlich geschützt durch seine Autoren, SIL Open Font License 1.1.","Nicht mit LocalSend oder Google verbunden oder von ihnen unterstützt.","Nicht mit LocalSend oder Google verbunden oder von ihnen unterstützt.","Auf Standard zurücksetzen","Zurücksetzen","Alle Einstellungen zurücksetzen?","Alle Einstellungen werden auf Standard zurückgesetzt. Favoriten, Verlauf und empfangene Dateien werden nicht gelöscht.","Einstellungen zurückgesetzt","Einstellungen bleiben gespeichert, Zurücksetzen hinzugefügt und Scrollen bei Zurück aus Info korrigiert."});
            addLang(I18N, "Portuguese", keys, new String[]{"Receber","Enviar","Configurações","Pronto para receber","Offline","Enviar/Receber por link","Mais opções de compartilhamento","Dispositivos próximos","Geral","Tema","Cor","Idioma","Fonte","Animações","Salvar rápido","Exigir PIN","Salvar em pasta","Salvar mídia na galeria","Concluir automático","Salvar no histórico","Rede","Servidor","Nome do dispositivo","Configurações avançadas","Outros","Sobre o Universal Send","Apoiar o Universal Send","Política de privacidade","Seleção","Arquivo","Mídia","Colar","Texto","Pasta","App","Histórico","Favoritos","Solução de problemas","Buscar apps","Selecionar vários apps","Adicionar dispositivo manualmente","Detalhes do dispositivo","Verificar","Favorito","Nome","Versão","Modelo","Endereço","Canais","Registros","Cancelar","Aceitar","Confirmar","Limpar","Limpar tudo","Abrir","Compartilhar","Salvar","Adicionar","Concluído","Sistema","Claro","Escuro","Personalizado","Regular","Aceitar solicitações automaticamente","Disponível agora","Ativo","Em breve","Abrir Enviar","Abrir link","Endereço IP manual","Link da web (navegador)","Dispositivos compatíveis com LocalSend","Escolha uma opção","Cor personalizada","Brilho","Saturação","Aplicativos (APK)","Autor","Créditos","Links","Registro de alterações","Depuração","Avisos de licença","Mais","Recebidos","Enviados","Procurando dispositivos…","Carregando aplicativos…","Link copiado","Servidor reiniciado","Servidor iniciado","não definido","Todos","Porta","Tipo de dispositivo","Modelo do dispositivo","Tempo limite de descoberta","Endereço multicast","Abra este link no seu navegador:","Digite uma mensagem…","Adicionar aos favoritos","Adicionado aos favoritos","Limpar histórico","Dispositivo desconhecido","Em breve — apenas informações","Qualquer pessoa na mesma rede Wi-Fi pode abrir este link e enviar arquivos para este dispositivo. Nenhum aplicativo é necessário no outro dispositivo.","Salvamento rápido para \"Favoritos\"","Excluir aplicativos do sistema","Excluir aplicativos que não podem ser abertos","Ainda não há transferências.\nArquivos enviados e recebidos aparecerão aqui.","Serif","Mono","Condensada","Versão","Compartilhar Universal Send","Copiar link","Definir PIN","Alterar","Segurança","Descoberta","Limpar configurações","Limpar configurações?","Configurações limpas","Ainda não há registros.","Anúncio de descoberta enviado","Modo de depuração","Modo portátil","Em execução","Parado","Impressão digital","Dispositivo","Código-fonte do LocalSend (GitHub)","O Universal Send é um aplicativo gratuito e de código aberto para compartilhar arquivos e mensagens com segurança com dispositivos próximos pela sua rede local, sem internet.","Ele usa o protocolo LocalSend, então funciona com aplicativos LocalSend no Android, iOS, macOS, Windows e Linux, e com qualquer navegador pelo link de recebimento.","Salman Al Arafat — desenvolvedor do Universal Send.","Construído sobre o protocolo LocalSend por Tien Do Nam (@Tienisto) e colaboradores. Todo o crédito pelo protocolo e pelo aplicativo original vai para eles.","Material Icons do Google (Apache License 2.0). Fonte Inter (SIL Open Font License 1.1).","O Universal Send é independente e não é afiliado nem endossado pelo projeto LocalSend.","O Universal Send não coleta, armazena nem compartilha seus dados pessoais.","Sem conta, análises ou publicidade.","Os arquivos viajam diretamente entre dispositivos na sua rede local e não são enviados para um servidor do desenvolvedor.","O nome do seu dispositivo, configurações, favoritos e histórico ficam apenas neste dispositivo. Remova-os com Limpar configurações em Depuração.","Qualquer pessoa no mesmo Wi-Fi com o link de recebimento pode enviar arquivos. Use um PIN e desative o Salvamento rápido em redes não confiáveis.","Desenvolvedor: Salman Al Arafat.","Novidades","Mais fontes, padrões do sistema, traduções completas e compartilhamento do APK real do aplicativo.","Recursos","Envie arquivos, mídia, pastas, texto, conteúdo da área de transferência e APKs de aplicativos.","Compartilhamento em grupo para vários dispositivos de uma vez.","Receba por link de qualquer navegador no mesmo Wi-Fi.","Envie/receba por link de qualquer navegador no mesmo Wi-Fi.","Opções de tema, cor e destaque personalizado.","Compatibilidade","Usa o protocolo LocalSend v2 e funciona com aplicativos LocalSend em outras plataformas.","Primeira versão: descoberta, transferência de arquivos e texto, compartilhamento em grupo e compartilhamento pela web.","Formas de trocar arquivos com o Universal Send. Apenas canais funcionais têm botão de ação.","Descoberta e transferência com aplicativos LocalSend pela sua rede local (protocolo v2). Dispositivos próximos aparecem em Enviar quando estão online.","Qualquer pessoa no mesmo Wi-Fi pode abrir seu link de recebimento em um navegador e enviar arquivos, sem precisar de aplicativo.","Se a descoberta estiver bloqueada, digite o endereço IP do outro dispositivo em Enviar para conectar diretamente.","O KDE Connect usa seu próprio pareamento e protocolo; use o aplicativo KDE Connect para esse canal.","Planejado. O Google Quick Share ainda não tem API pública para terceiros; o link da web cobre dispositivos sem o aplicativo.","Planejado. Por enquanto, o link da web oferece envio pelo navegador sem instalação no Wi-Fi local.","Preferência de criptografia salva.","Nenhum navegador encontrado para abrir este link.","Os remetentes precisarão deste PIN antes de poder enviar arquivos para você.","PIN salvo","PIN apagado","Copyright © 2026 Salman Al Arafat. Gratuito e de código aberto.","Implementa o protocolo LocalSend v2. O LocalSend é copyright de Tien Do Nam (@Tienisto) e colaboradores, Apache License 2.0.","Material Icons copyright Google LLC, Apache License 2.0. Inter copyright de seus autores, SIL Open Font License 1.1.","Não afiliado nem endossado pelo LocalSend ou Google.","Não afiliado nem endossado pelo LocalSend ou Google.","Redefinir para o padrão","Redefinir","Redefinir todas as configurações?","Todas as configurações voltarão ao padrão. Favoritos, histórico e arquivos recebidos não serão apagados.","Configurações redefinidas","As configurações agora ficam salvas, redefinição adicionada e rolagem ao voltar de Sobre corrigida."});
            addLang(I18N, "Arabic", keys, new String[]{"استلام","إرسال","الإعدادات","جاهز للاستلام","غير متصل","الإرسال/الاستلام عبر الرابط","المزيد من خيارات المشاركة","الأجهزة القريبة","عام","المظهر","اللون","اللغة","الخط","الرسوم المتحركة","حفظ سريع","يتطلب PIN","الحفظ في مجلد","حفظ الوسائط في المعرض","إنهاء تلقائي","الحفظ في السجل","الشبكة","الخادم","اسم الجهاز","إعدادات متقدمة","أخرى","حول Universal Send","دعم Universal Send","سياسة الخصوصية","التحديد","ملف","وسائط","لصق","نص","مجلد","تطبيق","السجل","المفضلة","استكشاف الأخطاء","بحث التطبيقات","تحديد تطبيقات متعددة","إضافة جهاز يدويًا","تفاصيل الجهاز","تحقق","مفضل","الاسم","الإصدار","الطراز","العنوان","القنوات","السجلات","إلغاء","قبول","تأكيد","مسح","مسح الكل","فتح","مشاركة","حفظ","إضافة","تم","النظام","فاتح","داكن","مخصص","عادي","قبول الطلبات تلقائيًا","متاح الآن","نشط","قادم","فتح الإرسال","فتح الرابط","عنوان IP يدوي","رابط الويب (المتصفح)","أجهزة متوافقة مع LocalSend","اختر خيارًا","لون مخصص","السطوع","التشبع","التطبيقات (APK)","المؤلف","الشكر والتقدير","الروابط","سجل التغييرات","تصحيح الأخطاء","إشعارات الترخيص","المزيد","الوارد","الصادر","جارٍ البحث عن الأجهزة…","جارٍ تحميل التطبيقات…","تم نسخ الرابط","أُعيد تشغيل الخادم","بدأ الخادم","غير معيّن","الكل","المنفذ","نوع الجهاز","طراز الجهاز","مهلة الاكتشاف","عنوان البث المتعدد","افتح هذا الرابط في متصفحك:","اكتب رسالة…","إضافة إلى المفضلة","أُضيف إلى المفضلة","مسح السجل","جهاز غير معروف","قادم — للمعلومات فقط","يمكن لأي شخص على شبكة Wi-Fi نفسها فتح هذا الرابط وتحميل الملفات إلى هذا الجهاز. لا حاجة إلى تطبيق على الجهاز الآخر.","الحفظ السريع لـ \"المفضلة\"","استبعاد تطبيقات النظام","استبعاد التطبيقات غير القابلة للتشغيل","لا توجد عمليات نقل بعد.\nستظهر الملفات المرسلة والمستلمة هنا.","Serif","Mono","مضغوط","الإصدار","مشاركة Universal Send","نسخ الرابط","تعيين PIN","تغيير","الأمان","الاكتشاف","مسح الإعدادات","مسح الإعدادات؟","تم مسح الإعدادات","لا توجد سجلات بعد.","تم إرسال إعلان الاكتشاف","وضع تصحيح الأخطاء","الوضع المحمول","يعمل","متوقف","بصمة الإصبع","الجهاز","الشيفرة المصدرية لـ LocalSend (GitHub)","Universal Send هو تطبيق مجاني ومفتوح المصدر لمشاركة الملفات والرسائل بأمان مع الأجهزة القريبة عبر شبكتك المحلية، دون إنترنت.","يستخدم بروتوكول LocalSend، لذا يعمل مع تطبيقات LocalSend على Android وiOS وmacOS وWindows وLinux، ومع أي متصفح عبر رابط الاستلام.","Salman Al Arafat — مطوّر Universal Send.","مبني على بروتوكول LocalSend من Tien Do Nam (@Tienisto) والمساهمين. يعود الفضل الكامل في البروتوكول والتطبيق الأصلي إليهم.","Material Icons من Google (Apache License 2.0). خط Inter (SIL Open Font License 1.1).","Universal Send مستقل وغير تابع لمشروع LocalSend ولا معتمد منه.","لا يجمع Universal Send بياناتك الشخصية ولا يخزنها ولا يشاركها.","لا حساب ولا تحليلات ولا إعلانات.","تنتقل الملفات مباشرة بين الأجهزة على شبكتك المحلية ولا تُحمَّل إلى خادم المطوّر.","يبقى اسم جهازك وإعداداتك ومفضلتك وسجلك على هذا الجهاز فقط. احذفها باستخدام مسح الإعدادات في تصحيح الأخطاء.","يمكن لأي شخص على Wi-Fi نفسه لديه رابط الاستلام تحميل الملفات. استخدم PIN وأوقف الحفظ السريع على الشبكات غير الموثوقة.","المطوّر: Salman Al Arafat.","ما الجديد","المزيد من الخطوط، وإعدادات النظام الافتراضية، وترجمات كاملة، ومشاركة APK التطبيق الفعلي.","الميزات","أرسل الملفات والوسائط والمجلدات والنصوص ومحتوى الحافظة وAPK التطبيقات.","مشاركة جماعية إلى عدة أجهزة دفعة واحدة.","الاستلام عبر رابط من أي متصفح على Wi-Fi نفسه.","الإرسال/الاستلام عبر الرابط من أي متصفح على نفس شبكة Wi-Fi.","خيارات السمة واللون والتمييز المخصص.","التوافق","يستخدم بروتوكول LocalSend v2 ويعمل مع تطبيقات LocalSend على منصات أخرى.","الإصدار الأول: الاكتشاف، ونقل الملفات والنصوص، والمشاركة الجماعية، والمشاركة عبر الويب.","طرق تبادل الملفات مع Universal Send. القنوات العاملة فقط لديها زر إجراء.","الاكتشاف والنقل مع تطبيقات LocalSend عبر شبكتك المحلية (البروتوكول v2). تظهر الأجهزة القريبة في الإرسال عند الاتصال.","يمكن لأي شخص على Wi-Fi نفسه فتح رابط الاستلام الخاص بك في متصفح وتحميل الملفات، دون حاجة إلى تطبيق.","إذا كان الاكتشاف محظورًا، اكتب عنوان IP للجهاز الآخر في الإرسال للاتصال مباشرة.","يستخدم KDE Connect الاقتران والبروتوكول الخاصين به؛ استخدم تطبيق KDE Connect لتلك القناة.","مخطط له. لا يملك Google Quick Share بعد واجهة برمجة عامة لجهات خارجية؛ يغطي رابط الويب الأجهزة دون التطبيق.","مخطط له. في الوقت الحالي يوفّر رابط الويب تحميلًا عبر المتصفح دون تثبيت على Wi-Fi المحلي.","تم حفظ تفضيل التشفير.","لم يُعثر على متصفح لفتح هذا الرابط.","سيحتاج المرسلون إلى PIN هذا قبل أن يتمكنوا من إرسال الملفات إليك.","تم حفظ PIN","تم مسح PIN","حقوق النشر © 2026 Salman Al Arafat. مجاني ومفتوح المصدر.","ينفّذ بروتوكول LocalSend v2. LocalSend حقوق نشر Tien Do Nam (@Tienisto) والمساهمين، Apache License 2.0.","Material Icons حقوق نشر Google LLC، Apache License 2.0. Inter حقوق نشر مؤلفيه، SIL Open Font License 1.1.","غير تابع لـ LocalSend أو Google ولا معتمد منهما.","غير تابع لـ LocalSend أو Google ولا معتمد منهما.","إعادة التعيين إلى الافتراضي","إعادة تعيين","إعادة تعيين كل الإعدادات؟","ستعود كل الإعدادات إلى الافتراضي. لن تُحذف المفضلة والسجل والملفات المستلمة.","تمت إعادة تعيين الإعدادات","الإعدادات تبقى محفوظة الآن، أُضيفت إعادة التعيين وأُصلح التمرير عند الرجوع من حول."});
            addLang(I18N, "Russian", keys, new String[]{"Получить","Отправить","Настройки","Готов к получению","Не в сети","Отправить/получить по ссылке","Другие варианты обмена","Устройства рядом","Общие","Тема","Цвет","Язык","Шрифт","Анимации","Быстрое сохранение","Требуется PIN","Сохранять в папку","Сохранять медиа в галерею","Автозавершение","Сохранять в историю","Сеть","Сервер","Имя устройства","Расширенные настройки","Прочее","О Universal Send","Поддержать Universal Send","Политика конфиденциальности","Выбор","Файл","Медиа","Вставить","Текст","Папка","Приложение","История","Избранное","Устранение неполадок","Поиск приложений","Выбрать несколько приложений","Добавить устройство вручную","Сведения об устройстве","Проверить","Избранное","Имя","Версия","Модель","Адрес","Каналы","Журналы","Отмена","Принять","Подтвердить","Очистить","Очистить всё","Открыть","Поделиться","Сохранить","Добавить","Готово","Система","Светлая","Тёмная","Пользовательский","Обычный","Автоматически принимать запросы","Доступно сейчас","Активно","Скоро","Открыть «Отправить»","Открыть ссылку","IP-адрес вручную","Веб-ссылка (браузер)","Устройства, совместимые с LocalSend","Выберите вариант","Пользовательский цвет","Яркость","Насыщенность","Приложения (APK)","Автор","Благодарности","Ссылки","Журнал изменений","Отладка","Уведомления о лицензиях","Ещё","Входящие","Исходящие","Поиск устройств…","Загрузка приложений…","Ссылка скопирована","Сервер перезапущен","Сервер запущен","не задано","Все","Порт","Тип устройства","Модель устройства","Тайм-аут обнаружения","Адрес многоадресной рассылки","Откройте эту ссылку в браузере:","Введите сообщение…","Добавить в избранное","Добавлено в избранное","Очистить историю","Неизвестное устройство","Скоро — только информация","Любой человек в той же сети Wi-Fi может открыть эту ссылку и загрузить файлы на это устройство. Приложение на другом устройстве не требуется.","Быстрое сохранение для «Избранного»","Исключить системные приложения","Исключить приложения, которые нельзя запустить","Передач пока нет.\nОтправленные и полученные файлы появятся здесь.","Serif","Mono","Узкий","Версия","Поделиться Universal Send","Копировать ссылку","Задать PIN","Изменить","Безопасность","Обнаружение","Сбросить настройки","Сбросить настройки?","Настройки сброшены","Журналов пока нет.","Объявление об обнаружении отправлено","Режим отладки","Портативный режим","Работает","Остановлено","Отпечаток","Устройство","Исходный код LocalSend (GitHub)","Universal Send — бесплатное приложение с открытым исходным кодом для безопасного обмена файлами и сообщениями с устройствами поблизости по локальной сети, без интернета.","Оно использует протокол LocalSend, поэтому работает с приложениями LocalSend на Android, iOS, macOS, Windows и Linux, а также с любым браузером через ссылку для получения.","Salman Al Arafat — разработчик Universal Send.","Создано на основе протокола LocalSend от Tien Do Nam (@Tienisto) и участников. Вся заслуга за протокол и оригинальное приложение принадлежит им.","Material Icons от Google (Apache License 2.0). Шрифт Inter (SIL Open Font License 1.1).","Universal Send независим и не связан с проектом LocalSend и не одобрен им.","Universal Send не собирает, не хранит и не передаёт ваши персональные данные.","Без аккаунта, аналитики и рекламы.","Файлы передаются напрямую между устройствами в локальной сети и не загружаются на сервер разработчика.","Имя устройства, настройки, избранное и история остаются только на этом устройстве. Удалите их через «Сбросить настройки» в разделе «Отладка».","Любой человек в той же сети Wi-Fi со ссылкой для получения может загружать файлы. Используйте PIN и отключайте быстрое сохранение в недоверенных сетях.","Разработчик: Salman Al Arafat.","Что нового","Больше шрифтов, системные значения по умолчанию, полные переводы и передача самого APK приложения.","Возможности","Отправляйте файлы, медиа, папки, текст, содержимое буфера обмена и APK приложений.","Групповой обмен сразу с несколькими устройствами.","Получение по ссылке из любого браузера в той же сети Wi-Fi.","Отправляйте/получайте по ссылке из любого браузера в той же Wi-Fi сети.","Параметры темы, цвета и пользовательского акцента.","Совместимость","Использует протокол LocalSend v2 и работает с приложениями LocalSend на других платформах.","Первый выпуск: обнаружение, передача файлов и текста, групповой обмен и веб-обмен.","Способы обмена файлами с Universal Send. Кнопка действия есть только у работающих каналов.","Обнаружение и передача с приложениями LocalSend по локальной сети (протокол v2). Устройства поблизости появляются в «Отправить», когда они в сети.","Любой человек в той же сети Wi-Fi может открыть вашу ссылку для получения в браузере и загрузить файлы, приложение не нужно.","Если обнаружение заблокировано, введите IP-адрес другого устройства в «Отправить», чтобы подключиться напрямую.","KDE Connect использует собственное сопряжение и протокол; для этого канала используйте приложение KDE Connect.","Запланировано. У Google Quick Share пока нет публичного API для третьих сторон; веб-ссылка покрывает устройства без приложения.","Запланировано. Пока веб-ссылка даёт загрузку через браузер без установки в локальной сети Wi-Fi.","Настройка шифрования сохранена.","Браузер для открытия этой ссылки не найден.","Отправителям понадобится этот PIN, прежде чем они смогут отправлять вам файлы.","PIN сохранён","PIN очищен","Copyright © 2026 Salman Al Arafat. Бесплатно и с открытым исходным кодом.","Реализует протокол LocalSend v2. LocalSend — copyright Tien Do Nam (@Tienisto) и участников, Apache License 2.0.","Material Icons — copyright Google LLC, Apache License 2.0. Inter — copyright его авторов, SIL Open Font License 1.1.","Не связан с LocalSend или Google и не одобрен ими.","Не связан с LocalSend или Google и не одобрен ими.","Сбросить к стандартным","Сбросить","Сбросить все настройки?","Все настройки вернутся к стандартным. Избранное, история и полученные файлы не удалятся.","Настройки сброшены","Настройки теперь сохраняются, добавлен сброс и исправлена прокрутка при возврате из О программе."});
            addLang(I18N, "Chinese", keys, new String[]{"接收","发送","设置","准备接收","离线","通过链接发送/接收","更多分享选项","附近设备","通用","主题","颜色","语言","字体","动画","快速保存","需要 PIN","保存到文件夹","将媒体保存到相册","自动完成","保存到历史","网络","服务器","设备名称","高级设置","其他","关于 Universal Send","支持 Universal Send","隐私政策","选择","文件","媒体","粘贴","文本","文件夹","应用","历史","收藏","故障排除","搜索应用","选择多个应用","手动添加设备","设备详情","验证","收藏","名称","版本","型号","地址","通道","日志","取消","接受","确认","清除","全部清除","打开","分享","保存","添加","完成","系统","浅色","深色","自定义","常规","自动接受请求","现在可用","活跃","即将推出","打开发送","打开链接","手动 IP 地址","网页链接（浏览器）","与 LocalSend 兼容的设备","选择一个选项","自定义颜色","亮度","饱和度","应用（APK）","作者","致谢","链接","更新日志","调试","许可证声明","更多","接收","发送","正在搜索设备…","正在加载应用…","链接已复制","服务器已重启","服务器已启动","未设置","全部","端口","设备类型","设备型号","发现超时","组播地址","在浏览器中打开此链接：","输入消息…","添加到收藏","已添加到收藏","清除历史记录","未知设备","即将推出 — 仅供参考","同一 Wi-Fi 网络上的任何人都可以打开此链接并将文件上传到此设备。另一台设备无需安装应用。","为“收藏”启用快速保存","排除系统应用","排除无法启动的应用","尚无传输记录。\n已发送和已接收的文件将显示在此处。","Serif","Mono","窄体","版本","分享 Universal Send","复制链接","设置 PIN","更改","安全","发现","清除设置","清除设置？","设置已清除","尚无日志。","已发送发现广播","调试模式","便携模式","运行中","已停止","指纹","设备","LocalSend 源代码（GitHub）","Universal Send 是一款免费开源应用，可通过本地网络与附近设备安全共享文件和消息，无需互联网。","它使用 LocalSend 协议，因此可与 Android、iOS、macOS、Windows 和 Linux 上的 LocalSend 应用配合使用，也可通过接收链接与任何浏览器配合使用。","Salman Al Arafat — Universal Send 的开发者。","基于 Tien Do Nam (@Tienisto) 和贡献者开发的 LocalSend 协议。协议和原始应用的全部功劳归于他们。","Google 的 Material Icons（Apache License 2.0）。Inter 字体（SIL Open Font License 1.1）。","Universal Send 是独立应用，与 LocalSend 项目无关联，也未获其认可。","Universal Send 不会收集、存储或分享您的个人数据。","无账户、无分析、无广告。","文件直接在本地网络的设备之间传输，不会上传到开发者服务器。","您的设备名称、设置、收藏和历史记录仅保留在此设备上。可通过调试中的“清除设置”将其删除。","同一 Wi-Fi 上拥有接收链接的任何人都可以上传文件。在不受信任的网络上，请使用 PIN 并关闭快速保存。","开发者：Salman Al Arafat。","更新内容","更多字体、系统默认值、完整翻译，以及分享应用本身的 APK。","功能","发送文件、媒体、文件夹、文本、剪贴板内容和应用 APK。","同时向多台设备进行群组共享。","通过同一 Wi-Fi 上任何浏览器的链接接收。","通过同一 Wi-Fi 下的任何浏览器使用链接发送/接收。","主题、颜色和自定义强调色选项。","兼容性","使用 LocalSend 协议 v2，可与其他平台上的 LocalSend 应用配合使用。","首个版本：发现、文件和文本传输、群组共享和网页共享。","使用 Universal Send 交换文件的方式。只有可用的渠道才有操作按钮。","通过本地网络与 LocalSend 应用进行发现和传输（协议 v2）。附近设备在线时会出现在“发送”中。","同一 Wi-Fi 上的任何人都可以在浏览器中打开您的接收链接并上传文件，无需应用。","如果发现被阻止，请在“发送”中输入另一台设备的 IP 地址以直接连接。","KDE Connect 使用其自己的配对和协议；请使用 KDE Connect 应用使用该渠道。","计划中。Google Quick Share 尚无公开的第三方 API；网页链接可覆盖未安装应用的设备。","计划中。目前，网页链接可在本地 Wi-Fi 上提供免安装的浏览器上传。","加密偏好已保存。","未找到可打开此链接的浏览器。","发送者需要此 PIN 才能向您发送文件。","PIN 已保存","PIN 已清除","版权所有 © 2026 Salman Al Arafat。免费且开源。","实现 LocalSend 协议 v2。LocalSend 版权归 Tien Do Nam (@Tienisto) 和贡献者所有，Apache License 2.0。","Material Icons 版权归 Google LLC 所有，Apache License 2.0。Inter 版权归其作者所有，SIL Open Font License 1.1。","与 LocalSend 或 Google 无关联，也未获其认可。","与 LocalSend 或 Google 无关联，也未获其认可。","重置为默认","重置","重置所有设置？","所有设置将恢复默认。收藏、历史和接收的文件不会被删除。","设置已重置为默认","设置现在会保存，已添加重置为默认，并修复从关于返回时的滚动。"});
            addLang(I18N, "Japanese", keys, new String[]{"受信","送信","設定","受信準備完了","オフライン","リンクで送信/受信","その他の共有オプション","近くのデバイス","一般","テーマ","色","言語","フォント","アニメーション","クイック保存","PIN が必要","フォルダに保存","メディアをギャラリーに保存","自動完了","履歴に保存","ネットワーク","サーバー","デバイス名","詳細設定","その他","Universal Send について","Universal Send をサポート","プライバシーポリシー","選択","ファイル","メディア","貼り付け","テキスト","フォルダ","アプリ","履歴","お気に入り","トラブルシューティング","アプリを検索","複数のアプリを選択","デバイスを手動で追加","デバイスの詳細","確認","お気に入り","名前","バージョン","モデル","アドレス","チャンネル","ログ","キャンセル","受け入れる","確認","クリア","すべてクリア","開く","共有","保存","追加","完了","システム","ライト","ダーク","カスタム","レギュラー","リクエストを自動的に受け入れる","現在利用可能","アクティブ","近日公開","送信を開く","リンクを開く","手動 IP アドレス","Web リンク（ブラウザ）","LocalSend 互換デバイス","オプションを選択","カスタムカラー","明るさ","彩度","アプリ（APK）","作者","クレジット","リンク","変更履歴","デバッグ","ライセンス通知","その他","受信","送信","デバイスを検索中…","アプリを読み込み中…","リンクをコピーしました","サーバーを再起動しました","サーバーを開始しました","未設定","すべて","ポート","デバイスタイプ","デバイスモデル","検出タイムアウト","マルチキャストアドレス","このリンクをブラウザで開いてください：","メッセージを入力…","お気に入りに追加","お気に入りに追加しました","履歴を消去","不明なデバイス","近日公開 — 情報のみ","同じ Wi-Fi ネットワーク上の誰でもこのリンクを開いて、このデバイスにファイルをアップロードできます。もう一方のデバイスにアプリは不要です。","「お気に入り」のクイック保存","システムアプリを除外","起動できないアプリを除外","まだ転送はありません。\n送信および受信したファイルがここに表示されます。","Serif","Mono","コンデンス","バージョン","Universal Send を共有","リンクをコピー","PIN を設定","変更","セキュリティ","検出","設定を消去","設定を消去しますか？","設定を消去しました","まだログはありません。","検出アナウンスを送信しました","デバッグモード","ポータブルモード","実行中","停止中","フィンガープリント","デバイス","LocalSend ソースコード（GitHub）","Universal Send は、インターネットなしでローカルネットワーク経由で近くのデバイスとファイルやメッセージを安全に共有できる、無料のオープンソースアプリです。","LocalSend プロトコルを使用しているため、Android、iOS、macOS、Windows、Linux の LocalSend アプリや、受信リンク経由であらゆるブラウザと連携します。","Salman Al Arafat — Universal Send の開発者。","Tien Do Nam (@Tienisto) と貢献者による LocalSend プロトコルを基に構築されています。プロトコルと元のアプリの功績はすべて彼らに帰属します。","Google の Material Icons（Apache License 2.0）。Inter 書体（SIL Open Font License 1.1）。","Universal Send は独立しており、LocalSend プロジェクトと提携しておらず、その承認も受けていません。","Universal Send は個人データを収集、保存、共有しません。","アカウント、分析、広告はありません。","ファイルはローカルネットワーク上のデバイス間を直接移動し、開発者のサーバーにアップロードされません。","デバイス名、設定、お気に入り、履歴はこのデバイスにのみ保存されます。デバッグの「設定を消去」で削除できます。","受信リンクを持つ同じ Wi-Fi 上の誰でもファイルをアップロードできます。信頼できないネットワークでは PIN を使用し、クイック保存をオフにしてください。","開発者：Salman Al Arafat。","新着情報","より多くのフォント、システムのデフォルト、完全な翻訳、実際のアプリ APK の共有。","機能","ファイル、メディア、フォルダ、テキスト、クリップボードの内容、アプリの APK を送信します。","複数のデバイスへ一度にグループ共有します。","同じ Wi-Fi 上のあらゆるブラウザからリンク経由で受信します。","同じWi-Fi上の任意のブラウザからリンクで送信/受信。","テーマ、カラー、カスタムアクセントのオプション。","互換性","LocalSend プロトコル v2 を使用し、他のプラットフォームの LocalSend アプリと連携します。","初回リリース：検出、ファイルとテキストの転送、グループ共有、Web 共有。","Universal Send でファイルを交換する方法。動作するチャネルにのみアクションボタンがあります。","ローカルネットワーク経由で LocalSend アプリと検出および転送します（プロトコル v2）。近くのデバイスはオンライン時に「送信」に表示されます。","同じ Wi-Fi 上の誰でもブラウザで受信リンクを開いてファイルをアップロードできます。アプリは不要です。","検出がブロックされている場合は、「送信」で相手のデバイスの IP アドレスを入力して直接接続してください。","KDE Connect は独自のペアリングとプロトコルを使用します。そのチャネルには KDE Connect アプリを使用してください。","予定。Google Quick Share にはまだ公開されたサードパーティ API がありません。Web リンクがアプリのないデバイスをカバーします。","予定。現在は Web リンクにより、ローカル Wi-Fi 上でインストール不要のブラウザアップロードが可能です。","暗号化の設定を保存しました。","このリンクを開くブラウザが見つかりませんでした。","送信者は、あなたにファイルを送信する前にこの PIN が必要です。","PIN を保存しました","PIN を消去しました","Copyright © 2026 Salman Al Arafat。無料でオープンソースです。","LocalSend プロトコル v2 を実装しています。LocalSend は Tien Do Nam (@Tienisto) と貢献者の著作物で、Apache License 2.0 です。","Material Icons は Google LLC の著作物で、Apache License 2.0 です。Inter はその作者の著作物で、SIL Open Font License 1.1 です。","LocalSend や Google と提携しておらず、その承認も受けていません。","LocalSend や Google と提携しておらず、その承認も受けていません。","デフォルトにリセット","リセット","すべての設定をリセットしますか？","すべての設定がデフォルトに戻ります。お気に入り、履歴、受信ファイルは削除されません。","設定をリセットしました","設定が保存されるようになり、リセットが追加され、概要から戻るスクロールが修正されました。"});
            addLang(I18N, "Korean", keys, new String[]{"받기","보내기","설정","받을 준비 완료","오프라인","링크로 보내기/받기","더 많은 공유 옵션","주변 기기","일반","테마","색상","언어","글꼴","애니메이션","빠른 저장","PIN 필요","폴더에 저장","미디어를 갤러리에 저장","자동 완료","기록에 저장","네트워크","서버","기기 이름","고급 설정","기타","Universal Send 정보","Universal Send 지원","개인정보 정책","선택","파일","미디어","붙여넣기","텍스트","폴더","앱","기록","즐겨찾기","문제 해결","앱 검색","여러 앱 선택","기기 수동 추가","기기 세부정보","확인","즐겨찾기","이름","버전","모델","주소","채널","로그","취소","수락","확인","지우기","모두 지우기","열기","공유","저장","추가","완료","시스템","라이트","다크","사용자 지정","일반","자동으로 요청 수락","지금 사용 가능","활성","예정","보내기 열기","링크 열기","수동 IP 주소","웹 링크 (브라우저)","LocalSend 호환 기기","옵션 선택","사용자 지정 색상","밝기","채도","앱 (APK)","제작자","크레딧","링크","변경 로그","디버깅","라이선스 고지","더보기","수신","발신","기기 검색 중…","앱 불러오는 중…","링크가 복사되었습니다","서버가 재시작되었습니다","서버가 시작되었습니다","설정되지 않음","모두","포트","기기 유형","기기 모델","검색 시간 초과","멀티캐스트 주소","브라우저에서 이 링크를 여세요:","메시지를 입력하세요…","즐겨찾기에 추가","즐겨찾기에 추가됨","기록 지우기","알 수 없는 기기","예정 — 정보만","같은 Wi-Fi 네트워크에 있는 누구나 이 링크를 열어 이 기기로 파일을 업로드할 수 있습니다. 다른 기기에는 앱이 필요하지 않습니다.","\"즐겨찾기\"에 대한 빠른 저장","시스템 앱 제외","실행할 수 없는 앱 제외","아직 전송 기록이 없습니다.\n보낸 파일과 받은 파일이 여기에 표시됩니다.","세리프","모노","콘덴스드","버전","Universal Send 공유","링크 복사","PIN 설정","변경","보안","검색","설정 지우기","설정을 지우시겠습니까?","설정이 지워졌습니다","아직 로그가 없습니다.","검색 알림이 전송되었습니다","디버그 모드","포터블 모드","실행 중","중지됨","지문","기기","LocalSend 소스 코드 (GitHub)","Universal Send는 인터넷 없이 로컬 네트워크를 통해 근처 기기와 파일과 메시지를 안전하게 공유할 수 있는 무료 오픈 소스 앱입니다.","LocalSend 프로토콜을 사용하므로 Android, iOS, macOS, Windows 및 Linux용 LocalSend 앱과 수신 링크를 통한 모든 브라우저에서 작동합니다.","Salman Al Arafat — Universal Send 개발자입니다.","Tien Do Nam(@Tienisto)과 기여자들이 만든 LocalSend 프로토콜을 기반으로 합니다. 프로토콜과 원본 앱에 대한 모든 공로는 그들에게 있습니다.","Google의 Material Icons(Apache License 2.0). Inter 서체(SIL Open Font License 1.1).","Universal Send는 독립적이며 LocalSend 프로젝트와 제휴하거나 그 승인을 받지 않았습니다.","Universal Send는 개인정보를 수집, 저장 또는 공유하지 않습니다.","계정, 분석 또는 광고가 없습니다.","파일은 로컬 네트워크에서 기기 간에 직접 이동하며 개발자 서버에 업로드되지 않습니다.","기기 이름, 설정, 즐겨찾기 및 기록은 이 기기에만 남아 있습니다. 디버깅에서 설정 지우기를 사용해 삭제하세요.","같은 Wi-Fi에 있고 수신 링크가 있는 누구나 파일을 업로드할 수 있습니다. 신뢰할 수 없는 네트워크에서는 PIN을 사용하고 빠른 저장을 끄세요.","개발자: Salman Al Arafat.","새로운 기능","더 많은 글꼴, 시스템 기본값, 전체 번역, 실제 앱 APK 공유.","기능","파일, 미디어, 폴더, 텍스트, 클립보드 내용 및 앱 APK를 보내세요.","여러 기기에 동시에 그룹 공유.","같은 Wi-Fi의 모든 브라우저에서 링크를 통해 받으세요.","같은 Wi-Fi의 모든 브라우저에서 링크로 보내기/받기.","테마, 색상 및 사용자 지정 강조 옵션.","호환성","LocalSend 프로토콜 v2를 사용하며 다른 플랫폼의 LocalSend 앱과 작동합니다.","첫 릴리스: 검색, 파일 및 텍스트 전송, 그룹 공유 및 웹 공유.","Universal Send로 파일을 교환하는 방법입니다. 작동하는 채널에만 작업 버튼이 있습니다.","로컬 네트워크를 통한 LocalSend 앱과의 검색 및 전송(프로토콜 v2). 근처 기기는 온라인일 때 보내기에 나타납니다.","같은 Wi-Fi에 있는 누구나 브라우저에서 수신 링크를 열어 파일을 업로드할 수 있으며 앱이 필요하지 않습니다.","검색이 차단된 경우 보내기에서 다른 기기의 IP 주소를 입력해 직접 연결하세요.","KDE Connect는 자체 페어링과 프로토콜을 사용합니다. 해당 채널에는 KDE Connect 앱을 사용하세요.","계획 중입니다. Google Quick Share에는 아직 공개된 타사 API가 없습니다. 웹 링크는 앱이 없는 기기를 지원합니다.","계획 중입니다. 현재는 웹 링크를 통해 로컬 Wi-Fi에서 설치 없이 브라우저로 업로드할 수 있습니다.","암호화 기본 설정이 저장되었습니다.","이 링크를 열 브라우저를 찾을 수 없습니다.","발신자는 파일을 보내기 전에 이 PIN이 필요합니다.","PIN이 저장되었습니다","PIN이 지워졌습니다","Copyright © 2026 Salman Al Arafat. 무료 오픈 소스입니다.","LocalSend 프로토콜 v2를 구현합니다. LocalSend의 저작권은 Tien Do Nam(@Tienisto)과 기여자들에게 있으며 Apache License 2.0이 적용됩니다.","Material Icons 저작권 Google LLC, Apache License 2.0. Inter 저작권은 해당 제작자들에게 있으며 SIL Open Font License 1.1이 적용됩니다.","LocalSend 또는 Google과 제휴하거나 그 승인을 받지 않았습니다.","LocalSend 또는 Google과 제휴하거나 그 승인을 받지 않았습니다.","기본값으로 재설정","재설정","모든 설정을 재설정할까요?","모든 설정이 기본값으로 돌아갑니다. 즐겨찾기, 기록, 받은 파일은 삭제되지 않습니다.","설정이 기본값으로 재설정됨","설정이 이제 저장되고, 기본값 재설정이 추가되었으며, 정보에서 뒤로 갈 때 스크롤이 수정되었습니다."});
            addLang(I18N, "Italian", keys, new String[]{"Ricevi","Invia","Impostazioni","Pronto a ricevere","Offline","Invia/Ricevi tramite link","Altre opzioni di condivisione","Dispositivi vicini","Generale","Tema","Colore","Lingua","Carattere","Animazioni","Salvataggio rapido","PIN richiesto","Salva in cartella","Salva media in galleria","Fine automatica","Salva nella cronologia","Rete","Server","Nome dispositivo","Impostazioni avanzate","Altro","Informazioni su Universal Send","Supporta Universal Send","Informativa privacy","Selezione","File","Media","Incolla","Testo","Cartella","App","Cronologia","Preferiti","Risoluzione problemi","Cerca app","Seleziona più app","Aggiungi dispositivo manualmente","Dettagli dispositivo","Verifica","Preferito","Nome","Versione","Modello","Indirizzo","Canali","Registri","Annulla","Accetta","Conferma","Cancella","Cancella tutto","Apri","Condividi","Salva","Aggiungi","Fatto","Sistema","Chiaro","Scuro","Personalizzato","Regolare","Accetta automaticamente le richieste","Disponibile ora","Attivo","In arrivo","Apri Invia","Apri link","Indirizzo IP manuale","Link web (browser)","Dispositivi compatibili con LocalSend","Scegli un'opzione","Colore personalizzato","Luminosità","Saturazione","App (APK)","Autore","Crediti","Link","Registro delle modifiche","Debug","Avvisi di licenza","Altro","In entrata","In uscita","Ricerca dispositivi…","Caricamento app…","Link copiato","Server riavviato","Server avviato","non impostato","Tutti","Porta","Tipo di dispositivo","Modello del dispositivo","Timeout di rilevamento","Indirizzo multicast","Apri questo link nel browser:","Scrivi un messaggio…","Aggiungi ai preferiti","Aggiunto ai preferiti","Cancella cronologia","Dispositivo sconosciuto","In arrivo — solo informazioni","Chiunque sulla stessa rete Wi-Fi può aprire questo link e caricare file su questo dispositivo. Sull'altro dispositivo non serve alcuna app.","Salvataggio rapido per \"Preferiti\"","Escludi app di sistema","Escludi app non avviabili","Ancora nessun trasferimento.\nI file inviati e ricevuti appariranno qui.","Serif","Mono","Condensato","Versione","Condividi Universal Send","Copia link","Imposta PIN","Modifica","Sicurezza","Rilevamento","Cancella impostazioni","Cancellare le impostazioni?","Impostazioni cancellate","Ancora nessun registro.","Annuncio di rilevamento inviato","Modalità debug","Modalità portatile","In esecuzione","Arrestato","Impronta digitale","Dispositivo","Codice sorgente di LocalSend (GitHub)","Universal Send è un'app gratuita e open source per condividere in sicurezza file e messaggi con i dispositivi vicini tramite la rete locale, senza internet.","Utilizza il protocollo LocalSend, quindi funziona con le app LocalSend su Android, iOS, macOS, Windows e Linux, e con qualsiasi browser tramite il link di ricezione.","Salman Al Arafat — sviluppatore di Universal Send.","Basata sul protocollo LocalSend di Tien Do Nam (@Tienisto) e dei collaboratori. Tutto il merito per il protocollo e l'app originale va a loro.","Material Icons di Google (Apache License 2.0). Carattere Inter (SIL Open Font License 1.1).","Universal Send è indipendente e non è affiliata né approvata dal progetto LocalSend.","Universal Send non raccoglie, conserva né condivide i tuoi dati personali.","Nessun account, analisi o pubblicità.","I file viaggiano direttamente tra i dispositivi sulla rete locale e non vengono caricati su un server dello sviluppatore.","Il nome del dispositivo, le impostazioni, i preferiti e la cronologia restano solo su questo dispositivo. Rimuovili con Cancella impostazioni in Debug.","Chiunque sulla stessa Wi-Fi con il link di ricezione può caricare file. Usa un PIN e disattiva il Salvataggio rapido sulle reti non attendibili.","Sviluppatore: Salman Al Arafat.","Novità","Più caratteri, impostazioni predefinite di sistema, traduzioni complete e condivisione dell'APK effettivo dell'app.","Funzionalità","Invia file, contenuti multimediali, cartelle, testo, contenuti degli appunti e APK delle app.","Condivisione di gruppo con più dispositivi contemporaneamente.","Ricevi tramite link da qualsiasi browser sulla stessa Wi-Fi.","Invia/ricevi tramite link da qualsiasi browser sulla stessa Wi-Fi.","Opzioni di tema, colore e accento personalizzato.","Compatibilità","Utilizza il protocollo LocalSend v2 e funziona con le app LocalSend su altre piattaforme.","Prima versione: rilevamento, trasferimento di file e testo, condivisione di gruppo e condivisione web.","Modi per scambiare file con Universal Send. Solo i canali funzionanti hanno un pulsante di azione.","Rilevamento e trasferimento con le app LocalSend tramite la rete locale (protocollo v2). I dispositivi vicini appaiono in Invia quando sono online.","Chiunque sulla stessa Wi-Fi può aprire il tuo link di ricezione in un browser e caricare file, senza bisogno di un'app.","Se il rilevamento è bloccato, digita l'indirizzo IP dell'altro dispositivo in Invia per connetterti direttamente.","KDE Connect usa il proprio abbinamento e protocollo; usa l'app KDE Connect per quel canale.","Pianificato. Google Quick Share non ha ancora un'API pubblica per terze parti; il link web copre i dispositivi senza l'app.","Pianificato. Per ora il link web consente il caricamento dal browser senza installazione sulla Wi-Fi locale.","Preferenza di crittografia salvata.","Nessun browser trovato per aprire questo link.","I mittenti avranno bisogno di questo PIN prima di poterti inviare file.","PIN salvato","PIN cancellato","Copyright © 2026 Salman Al Arafat. Gratuita e open source.","Implementa il protocollo LocalSend v2. LocalSend è copyright di Tien Do Nam (@Tienisto) e dei collaboratori, Apache License 2.0.","Material Icons copyright Google LLC, Apache License 2.0. Inter copyright dei suoi autori, SIL Open Font License 1.1.","Non affiliata né approvata da LocalSend o Google.","Non affiliata né approvata da LocalSend o Google.","Ripristina predefiniti","Ripristina","Ripristinare tutte le impostazioni?","Tutte le impostazioni torneranno predefinite. Preferiti, cronologia e file ricevuti non saranno eliminati.","Impostazioni ripristinate","Le impostazioni ora restano salvate, aggiunto il ripristino e corretta lo scorrimento al ritorno da Informazioni."});
            addLang(I18N, "Turkish", keys, new String[]{"Al","Gönder","Ayarlar","Almaya hazır","Çevrimdışı","Bağlantıyla gönder/al","Daha fazla paylaşım seçeneği","Yakındaki cihazlar","Genel","Tema","Renk","Dil","Yazı tipi","Animasyonlar","Hızlı kaydet","PIN gerekli","Klasöre kaydet","Medyayı galeriye kaydet","Otomatik bitir","Geçmişe kaydet","Ağ","Sunucu","Cihaz adı","Gelişmiş ayarlar","Diğer","Universal Send hakkında","Universal Send'i destekle","Gizlilik politikası","Seçim","Dosya","Medya","Yapıştır","Metin","Klasör","Uygulama","Geçmiş","Favoriler","Sorun giderme","Uygulama ara","Birden çok uygulama seç","Cihazı elle ekle","Cihaz ayrıntıları","Doğrula","Favori","Ad","Sürüm","Model","Adres","Kanallar","Günlükler","İptal","Kabul et","Onayla","Temizle","Tümünü temizle","Aç","Paylaş","Kaydet","Ekle","Bitti","Sistem","Açık","Koyu","Özel","Normal","İstekleri otomatik kabul et","Şimdi kullanılabilir","Aktif","Yakında","Gönder'i aç","Bağlantıyı aç","Manuel IP adresi","Web bağlantısı (tarayıcı)","LocalSend uyumlu cihazlar","Bir seçenek seçin","Özel renk","Parlaklık","Doygunluk","Uygulamalar (APK)","Yazar","Katkıda bulunanlar","Bağlantılar","Değişiklik günlüğü","Hata ayıklama","Lisans Bildirimleri","Daha fazla","Gelen","Giden","Cihazlar aranıyor…","Uygulamalar yükleniyor…","Bağlantı kopyalandı","Sunucu yeniden başlatıldı","Sunucu başlatıldı","ayarlanmadı","Tümü","Bağlantı noktası","Cihaz türü","Cihaz modeli","Keşif Zaman Aşımı","Çok noktaya yayın adresi","Bu bağlantıyı tarayıcınızda açın:","Bir mesaj yazın…","Favorilere ekle","Favorilere eklendi","Geçmişi temizle","Bilinmeyen cihaz","Yakında — yalnızca bilgi","Aynı Wi-Fi ağındaki herkes bu bağlantıyı açıp bu cihaza dosya yükleyebilir. Diğer cihazda uygulama gerekmez.","\"Favoriler\" için Hızlı Kaydet","Sistem uygulamalarını hariç tut","Başlatılamayan uygulamaları hariç tut","Henüz aktarım yok.\nGönderilen ve alınan dosyalar burada görünecek.","Serif","Mono","Yoğunlaştırılmış","Sürüm","Universal Send'i paylaş","Bağlantıyı kopyala","PIN ayarla","Değiştir","Güvenlik","Keşif","Ayarları temizle","Ayarlar temizlensin mi?","Ayarlar temizlendi","Henüz günlük yok.","Keşif duyurusu gönderildi","Hata Ayıklama Modu","Taşınabilir Mod","Çalışıyor","Durduruldu","Parmak izi","Cihaz","LocalSend kaynak kodu (GitHub)","Universal Send, internet olmadan yerel ağınız üzerinden yakındaki cihazlarla dosya ve mesajları güvenli bir şekilde paylaşmak için ücretsiz, açık kaynaklı bir uygulamadır.","LocalSend protokolünü kullanır, bu nedenle Android, iOS, macOS, Windows ve Linux'taki LocalSend uygulamalarıyla ve alma bağlantısı aracılığıyla herhangi bir tarayıcıyla çalışır.","Salman Al Arafat — Universal Send geliştiricisi.","Tien Do Nam (@Tienisto) ve katkıda bulunanların LocalSend protokolü üzerine inşa edilmiştir. Protokol ve orijinal uygulama için tüm kredi onlara aittir.","Google'dan Material Icons (Apache License 2.0). Inter yazı tipi (SIL Open Font License 1.1).","Universal Send bağımsızdır ve LocalSend projesiyle bağlantılı değildir veya onun tarafından onaylanmamıştır.","Universal Send kişisel verilerinizi toplamaz, saklamaz veya paylaşmaz.","Hesap, analiz veya reklam yok.","Dosyalar yerel ağınızda cihazlar arasında doğrudan hareket eder ve bir geliştirici sunucusuna yüklenmez.","Cihaz adınız, ayarlarınız, favorileriniz ve geçmişiniz yalnızca bu cihazda kalır. Bunları Hata ayıklama bölümündeki Ayarları temizle ile kaldırın.","Aynı Wi-Fi'da alma bağlantısına sahip herkes dosya yükleyebilir. Güvenilmeyen ağlarda PIN kullanın ve Hızlı Kaydet'i kapatın.","Geliştirici: Salman Al Arafat.","Yenilikler","Daha fazla yazı tipi, Sistem varsayılanları, tam çeviriler ve gerçek uygulama APK'sını paylaşma.","Özellikler","Dosya, medya, klasör, metin, pano içeriği ve uygulama APK'ları gönderin.","Birden fazla cihaza aynı anda grup paylaşımı.","Aynı Wi-Fi'daki herhangi bir tarayıcıdan bağlantı yoluyla alın.","Aynı Wi-Fi'deki herhangi bir tarayıcıdan bağlantıyla gönder/al.","Tema, renk ve özel vurgu seçenekleri.","Uyumluluk","LocalSend protokolü v2'yi kullanır ve diğer platformlardaki LocalSend uygulamalarıyla çalışır.","İlk sürüm: keşif, dosya ve metin aktarımı, grup paylaşımı ve web paylaşımı.","Universal Send ile dosya alışverişi yapmanın yolları. Yalnızca çalışan kanallarda eylem düğmesi vardır.","Yerel ağınız üzerinden LocalSend uygulamalarıyla keşif ve aktarım (protokol v2). Yakındaki cihazlar çevrimiçi olduklarında Gönder'de görünür.","Aynı Wi-Fi'daki herkes alma bağlantınızı bir tarayıcıda açıp uygulama gerekmeden dosya yükleyebilir.","Keşif engellenirse, doğrudan bağlanmak için Gönder'de diğer cihazın IP adresini yazın.","KDE Connect kendi eşleştirmesini ve protokolünü kullanır; o kanal için KDE Connect uygulamasını kullanın.","Planlanıyor. Google Quick Share'in henüz herkese açık üçüncü taraf API'si yok; web bağlantısı uygulaması olmayan cihazları kapsar.","Planlanıyor. Şimdilik web bağlantısı yerel Wi-Fi'da kurulum gerektirmeyen tarayıcı yüklemesi sağlar.","Şifreleme tercihi kaydedildi.","Bu bağlantıyı açacak tarayıcı bulunamadı.","Gönderenlerin size dosya gönderebilmesi için bu PIN'e ihtiyacı olacak.","PIN kaydedildi","PIN temizlendi","Copyright © 2026 Salman Al Arafat. Ücretsiz ve açık kaynak.","LocalSend protokolü v2'yi uygular. LocalSend, Tien Do Nam (@Tienisto) ve katkıda bulunanların telif hakkıdır, Apache License 2.0.","Material Icons telif hakkı Google LLC, Apache License 2.0. Inter telif hakkı yazarlarına aittir, SIL Open Font License 1.1.","LocalSend veya Google ile bağlantılı değildir veya onlar tarafından onaylanmamıştır.","LocalSend veya Google ile bağlantılı değildir veya onlar tarafından onaylanmamıştır.","Varsayılana sıfırla","Sıfırla","Tüm ayarlar sıfırlansın mı?","Tüm ayarlar varsayılana dönecek. Favoriler, geçmiş ve alınan dosyalar silinmeyecek.","Ayarlar varsayılana sıfırlandı","Ayarlar artık kayıtlı kalıyor, varsayılana sıfırlama eklendi ve Hakkında sayfasından dönüşte kaydırma düzeltildi."});
            addLang(I18N, "Urdu", keys, new String[]{"وصول کریں","بھیجیں","ترتیبات","وصول کے لیے تیار","آف لائن","لنک سے بھیجیں/وصول کریں","مزید اشتراک کے اختیارات","قریبی آلات","عام","تھیم","رنگ","زبان","فونٹ","اینیمیشن","فوری محفوظ","PIN درکار","فولڈر میں محفوظ کریں","میڈیا گیلری میں محفوظ کریں","خودکار تکمیل","تاریخ میں محفوظ کریں","نیٹ ورک","سرور","ڈیوائس کا نام","اعلیٰ ترتیبات","دیگر","Universal Send کے بارے میں","Universal Send کی حمایت","رازداری کی پالیسی","انتخاب","فائل","میڈیا","پیسٹ","متن","فولڈر","ایپ","تاریخ","پسندیدہ","مسئلہ حل","ایپس تلاش کریں","متعدد ایپس منتخب کریں","ڈیوائس دستی شامل کریں","ڈیوائس تفصیلات","تصدیق کریں","پسندیدہ","نام","ورژن","ماڈل","پتہ","چینلز","لاگز","منسوخ","قبول کریں","تصدیق کریں","صاف کریں","سب صاف کریں","کھولیں","شیئر کریں","محفوظ کریں","شامل کریں","ہو گیا","سسٹم","لائٹ","ڈارک","حسب ضرورت","باقاعدہ","درخواستوں کو خودکار طور پر قبول کریں","اب دستیاب ہے","فعال","آنے والا","بھیجیں کھولیں","لنک کھولیں","دستی IP پتہ","ویب لنک (براؤزر)","LocalSend سے مطابقت رکھنے والے آلات","ایک اختیار منتخب کریں","حسب ضرورت رنگ","چمک","سیچوریشن","ایپس (APK)","مصنف","کریڈٹس","لنکس","تبدیلی لاگ","ڈیبگنگ","لائسنس نوٹس","مزید","آنے والا","جانے والا","آلات تلاش کیے جا رہے ہیں…","ایپس لوڈ ہو رہی ہیں…","لنک کاپی ہو گیا","سرور دوبارہ شروع ہو گیا","سرور شروع ہو گیا","مقرر نہیں","تمام","پورٹ","آلے کی قسم","آلے کا ماڈل","دریافت کا وقت ختم","ملٹی کاسٹ پتہ","یہ لنک اپنے براؤزر میں کھولیں:","پیغام لکھیں…","پسندیدہ میں شامل کریں","پسندیدہ میں شامل کر دیا گیا","تاریخ صاف کریں","نامعلوم آلہ","آنے والا — صرف معلومات","اسی Wi-Fi نیٹ ورک پر کوئی بھی یہ لنک کھول کر اس آلے پر فائلیں اپ لوڈ کر سکتا ہے۔ دوسرے آلے پر کسی ایپ کی ضرورت نہیں ہے۔","\"پسندیدہ\" کے لیے فوری محفوظ کریں","سسٹم ایپس کو خارج کریں","ناقابل آغاز ایپس کو خارج کریں","ابھی کوئی منتقلی نہیں۔\nبھیجی اور موصول شدہ فائلیں یہاں ظاہر ہوں گی۔","Serif","Mono","Condensed","ورژن","Universal Send شیئر کریں","لنک کاپی کریں","PIN مقرر کریں","تبدیل کریں","سیکیورٹی","دریافت","ترتیبات صاف کریں","ترتیبات صاف کریں؟","ترتیبات صاف ہو گئیں","ابھی کوئی لاگ نہیں۔","دریافت کا اعلان بھیج دیا گیا","ڈیبگ موڈ","پورٹیبل موڈ","چل رہا ہے","رک گیا","فنگر پرنٹ","آلہ","LocalSend سورس کوڈ (GitHub)","Universal Send ایک مفت، اوپن سورس ایپ ہے جو انٹرنیٹ کے بغیر آپ کے مقامی نیٹ ورک پر قریبی آلات کے ساتھ فائلیں اور پیغامات محفوظ طریقے سے شیئر کرنے کے لیے ہے۔","یہ LocalSend پروٹوکول استعمال کرتی ہے، اس لیے یہ Android، iOS، macOS، Windows اور Linux پر LocalSend ایپس کے ساتھ، اور موصول لنک کے ذریعے کسی بھی براؤزر کے ساتھ کام کرتی ہے۔","Salman Al Arafat — Universal Send کے ڈویلپر۔","Tien Do Nam (@Tienisto) اور شراکت داروں کے LocalSend پروٹوکول پر بنائی گئی ہے۔ پروٹوکول اور اصل ایپ کا مکمل کریڈٹ انہی کو جاتا ہے۔","Google کے Material Icons (Apache License 2.0)۔ Inter ٹائپ فیس (SIL Open Font License 1.1)۔","Universal Send آزاد ہے اور LocalSend پروجیکٹ سے وابستہ یا اس کی توثیق شدہ نہیں ہے۔","Universal Send آپ کا ذاتی ڈیٹا جمع، ذخیرہ یا شیئر نہیں کرتی۔","کوئی اکاؤنٹ، تجزیات یا اشتہار نہیں۔","فائلیں آپ کے مقامی نیٹ ورک پر آلات کے درمیان براہ راست سفر کرتی ہیں اور ڈویلپر سرور پر اپ لوڈ نہیں ہوتیں۔","آپ کے آلے کا نام، ترتیبات، پسندیدہ اور تاریخ صرف اسی آلے پر رہتی ہیں۔ انہیں ڈیبگنگ میں ترتیبات صاف کریں سے ہٹائیں۔","اسی Wi-Fi پر موصول لنک رکھنے والا کوئی بھی فائلیں اپ لوڈ کر سکتا ہے۔ غیر معتبر نیٹ ورکس پر PIN استعمال کریں اور فوری محفوظ کریں بند کریں۔","ڈویلپر: Salman Al Arafat۔","نیا کیا ہے","مزید فونٹس، سسٹم ڈیفالٹس، مکمل ترجمے، اور اصل ایپ APK شیئر کرنا۔","خصوصیات","فائلیں، میڈیا، فولڈرز، متن، کلپ بورڈ مواد اور ایپ APKs بھیجیں۔","ایک ساتھ کئی آلات کے ساتھ گروپ شیئرنگ۔","اسی Wi-Fi پر کسی بھی براؤزر سے لنک کے ذریعے موصول کریں۔","اسی Wi-Fi پر کسی بھی براؤزر سے لنک کے ذریعے بھیجیں/وصول کریں۔","تھیم، رنگ اور حسب ضرورت لہجے کے اختیارات۔","مطابقت","LocalSend پروٹوکول v2 استعمال کرتی ہے اور دوسرے پلیٹ فارمز پر LocalSend ایپس کے ساتھ کام کرتی ہے۔","پہلی ریلیز: دریافت، فائل اور متن کی منتقلی، گروپ شیئرنگ اور ویب شیئرنگ۔","Universal Send کے ساتھ فائلوں کا تبادلہ کرنے کے طریقے۔ صرف کام کرنے والے چینلز میں ایکشن بٹن ہوتا ہے۔","آپ کے مقامی نیٹ ورک پر LocalSend ایپس کے ساتھ دریافت اور منتقلی (پروٹوکول v2)۔ قریبی آلات آن لائن ہونے پر بھیجیں میں ظاہر ہوتے ہیں۔","اسی Wi-Fi پر کوئی بھی آپ کا موصول لنک براؤزر میں کھول کر فائلیں اپ لوڈ کر سکتا ہے، ایپ کی ضرورت نہیں۔","اگر دریافت مسدود ہے تو براہ راست جڑنے کے لیے بھیجیں میں دوسرے آلے کا IP پتہ لکھیں۔","KDE Connect اپنی جوڑی اور پروٹوکول استعمال کرتا ہے؛ اس چینل کے لیے KDE Connect ایپ استعمال کریں۔","منصوبہ بند ہے۔ Google Quick Share کے پاس ابھی کوئی عوامی تھرڈ پارٹی API نہیں ہے؛ ویب لنک ایپ کے بغیر آلات کو پورا کرتا ہے۔","منصوبہ بند ہے۔ فی الحال ویب لنک مقامی Wi-Fi پر بغیر انسٹال براؤزر اپ لوڈ فراہم کرتا ہے۔","خفیہ کاری کی ترجیح محفوظ ہو گئی۔","یہ لنک کھولنے کے لیے کوئی براؤزر نہیں ملا۔","بھیجنے والوں کو آپ کو فائلیں بھیجنے سے پہلے اس PIN کی ضرورت ہوگی۔","PIN محفوظ ہو گیا","PIN صاف ہو گیا","Copyright © 2026 Salman Al Arafat۔ مفت اور اوپن سورس۔","LocalSend پروٹوکول v2 نافذ کرتی ہے۔ LocalSend Tien Do Nam (@Tienisto) اور شراکت داروں کا کاپی رائٹ ہے، Apache License 2.0۔","Material Icons کاپی رائٹ Google LLC، Apache License 2.0۔ Inter کاپی رائٹ اس کے مصنفین کا ہے، SIL Open Font License 1.1۔","LocalSend یا Google سے وابستہ یا ان کی توثیق شدہ نہیں ہے۔","LocalSend یا Google سے وابستہ یا ان کی توثیق شدہ نہیں ہے۔","ڈیفالٹ پر ری سیٹ","ری سیٹ","تمام ترتیبات ری سیٹ کریں؟","تمام ترتیبات ڈیفالٹ پر واپس جائیں گی۔ پسندیدہ، تاریخ اور موصول فائلیں حذف نہیں ہوں گی۔","ترتیبات ڈیفالٹ پر ری سیٹ ہو گئیں","ترتیبات اب محفوظ رہتی ہیں، ڈیفالٹ ری سیٹ شامل ہوا اور About سے واپسی پر scroll ٹھیک ہوا۔"});
            addLang(I18N, "Indonesian", keys, new String[]{"Terima","Kirim","Pengaturan","Siap menerima","Offline","Kirim/Terima via tautan","Opsi berbagi lainnya","Perangkat terdekat","Umum","Tema","Warna","Bahasa","Font","Animasi","Simpan cepat","Perlu PIN","Simpan ke folder","Simpan media ke galeri","Selesai otomatis","Simpan ke riwayat","Jaringan","Server","Nama perangkat","Pengaturan lanjutan","Lainnya","Tentang Universal Send","Dukung Universal Send","Kebijakan privasi","Pilihan","File","Media","Tempel","Teks","Folder","Aplikasi","Riwayat","Favorit","Pemecahan masalah","Cari aplikasi","Pilih beberapa aplikasi","Tambah perangkat manual","Detail perangkat","Verifikasi","Favorit","Nama","Versi","Model","Alamat","Saluran","Log","Batal","Terima","Konfirmasi","Hapus","Hapus semua","Buka","Bagikan","Simpan","Tambah","Selesai","Sistem","Terang","Gelap","Kustom","Reguler","Terima permintaan secara otomatis","Tersedia sekarang","Aktif","Akan datang","Buka Kirim","Buka tautan","Alamat IP manual","Tautan web (browser)","Perangkat yang kompatibel dengan LocalSend","Pilih opsi","Warna kustom","Kecerahan","Saturasi","Aplikasi (APK)","Penulis","Kredit","Tautan","Catatan perubahan","Debugging","Pemberitahuan Lisensi","Lainnya","Masuk","Keluar","Mencari perangkat…","Memuat aplikasi…","Tautan disalin","Server dimulai ulang","Server dimulai","belum diatur","Semua","Port","Jenis perangkat","Model perangkat","Batas Waktu Penemuan","Alamat multicast","Buka tautan ini di browser Anda:","Ketik pesan…","Tambahkan ke favorit","Ditambahkan ke favorit","Hapus riwayat","Perangkat tidak dikenal","Akan datang — hanya info","Siapa pun di jaringan Wi-Fi yang sama dapat membuka tautan ini dan mengunggah file ke perangkat ini. Tidak diperlukan aplikasi di perangkat lain.","Simpan Cepat untuk \"Favorit\"","Kecualikan aplikasi sistem","Kecualikan aplikasi yang tidak dapat diluncurkan","Belum ada transfer.\nFile yang dikirim dan diterima akan muncul di sini.","Serif","Mono","Condensed","Versi","Bagikan Universal Send","Salin tautan","Atur PIN","Ubah","Keamanan","Penemuan","Hapus pengaturan","Hapus pengaturan?","Pengaturan dihapus","Belum ada log.","Pengumuman penemuan terkirim","Mode Debug","Mode Portabel","Berjalan","Berhenti","Sidik jari","Perangkat","Kode sumber LocalSend (GitHub)","Universal Send adalah aplikasi gratis dan sumber terbuka untuk berbagi file dan pesan dengan aman ke perangkat di sekitar melalui jaringan lokal Anda, tanpa internet.","Aplikasi ini menggunakan protokol LocalSend, sehingga berfungsi dengan aplikasi LocalSend di Android, iOS, macOS, Windows dan Linux, serta dengan browser apa pun melalui tautan penerimaan.","Salman Al Arafat — pengembang Universal Send.","Dibangun di atas protokol LocalSend oleh Tien Do Nam (@Tienisto) dan kontributor. Seluruh kredit untuk protokol dan aplikasi aslinya adalah milik mereka.","Material Icons oleh Google (Apache License 2.0). Jenis huruf Inter (SIL Open Font License 1.1).","Universal Send bersifat independen dan tidak berafiliasi dengan atau didukung oleh proyek LocalSend.","Universal Send tidak mengumpulkan, menyimpan, atau membagikan data pribadi Anda.","Tidak ada akun, analitik, atau iklan.","File berjalan langsung antarperangkat di jaringan lokal Anda dan tidak diunggah ke server pengembang.","Nama perangkat, pengaturan, favorit, dan riwayat Anda hanya tersimpan di perangkat ini. Hapus dengan Hapus pengaturan di Debugging.","Siapa pun di Wi-Fi yang sama dengan tautan penerimaan dapat mengunggah file. Gunakan PIN dan matikan Simpan Cepat di jaringan yang tidak tepercaya.","Pengembang: Salman Al Arafat.","Yang baru","Lebih banyak font, default Sistem, terjemahan lengkap, dan berbagi APK aplikasi yang sebenarnya.","Fitur","Kirim file, media, folder, teks, konten papan klip, dan APK aplikasi.","Berbagi grup ke beberapa perangkat sekaligus.","Terima melalui tautan dari browser apa pun di Wi-Fi yang sama.","Kirim/terima via tautan dari browser apa pun di Wi-Fi yang sama.","Opsi tema, warna, dan aksen kustom.","Kompatibilitas","Menggunakan protokol LocalSend v2 dan berfungsi dengan aplikasi LocalSend di platform lain.","Rilis pertama: penemuan, transfer file dan teks, berbagi grup, dan berbagi web.","Cara bertukar file dengan Universal Send. Hanya saluran yang berfungsi yang memiliki tombol tindakan.","Penemuan dan transfer dengan aplikasi LocalSend melalui jaringan lokal Anda (protokol v2). Perangkat di sekitar muncul di Kirim saat online.","Siapa pun di Wi-Fi yang sama dapat membuka tautan penerimaan Anda di browser dan mengunggah file, tanpa aplikasi.","Jika penemuan terblokir, ketik alamat IP perangkat lain di Kirim untuk terhubung langsung.","KDE Connect menggunakan pemasangan dan protokolnya sendiri; gunakan aplikasi KDE Connect untuk saluran tersebut.","Direncanakan. Google Quick Share belum memiliki API pihak ketiga publik; tautan web mencakup perangkat tanpa aplikasi.","Direncanakan. Untuk saat ini tautan web memberikan unggahan browser tanpa instalasi di Wi-Fi lokal.","Preferensi enkripsi disimpan.","Tidak ada browser yang ditemukan untuk membuka tautan ini.","Pengirim akan memerlukan PIN ini sebelum dapat mengirim file kepada Anda.","PIN disimpan","PIN dihapus","Copyright © 2026 Salman Al Arafat. Gratis dan sumber terbuka.","Mengimplementasikan protokol LocalSend v2. LocalSend adalah hak cipta Tien Do Nam (@Tienisto) dan kontributor, Apache License 2.0.","Material Icons hak cipta Google LLC, Apache License 2.0. Inter hak cipta penulisnya, SIL Open Font License 1.1.","Tidak berafiliasi dengan atau didukung oleh LocalSend atau Google.","Tidak berafiliasi dengan atau didukung oleh LocalSend atau Google.","Atur ulang ke default","Atur ulang","Atur ulang semua pengaturan?","Semua pengaturan akan kembali ke default. Favorit, riwayat, dan file diterima tidak akan dihapus.","Pengaturan diatur ulang ke default","Pengaturan kini tersimpan, atur ulang ke default ditambahkan, dan gulir saat kembali dari Tentang diperbaiki."});
        }
        java.util.Map<String,String> m = I18N.get(lang);
        if (m == null) return en;
        String v = m.get(en);
        return v == null ? en : v;
    }
    private static void addLang(java.util.Map<String, java.util.Map<String,String>> all,
            String lang, String[] keys, String[] vals) {
        java.util.Map<String,String> m = new java.util.HashMap<>();
        for (int i = 0; i < vals.length && i < keys.length; i++) m.put(keys[i], vals[i]);
        all.put(lang, m);
    }
    // ---------------------------------------------------------- Receive tab
    private void buildReceive() {
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        TextView hist = icon(IC_HISTORY, 25, ink);
        pressable(hist);
        hist.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { showPage("history"); }
        });
        hist.setLayoutParams(lp(dp(44), dp(44)));
        hist.setGravity(Gravity.CENTER);
        top.addView(hist);
        contentBox.addView(top);

        LinearLayout center = new LinearLayout(this);
        center.setOrientation(LinearLayout.VERTICAL);
        center.setGravity(Gravity.CENTER_HORIZONTAL);
        center.setPadding(0, dp(56), 0, 0);
        View logo = logoView(168, true);
        center.addView(logo);
        receiveName = text(alias, 30, ink, fontBold);
        receiveName.setGravity(Gravity.CENTER);
        receiveName.setPadding(0, dp(26), 0, 0);
        center.addView(receiveName);
        receiveStatus = text("", 15, muted, fontReg);
        receiveStatus.setGravity(Gravity.CENTER);
        receiveStatus.setPadding(0, dp(6), 0, 0);
        center.addView(receiveStatus);
        updateReceiveHeader();
        contentBox.addView(center);

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setGravity(Gravity.CENTER);
        btnRow.setPadding(0, dp(64), 0, 0);
        btnRow.addView(outlineButton(IC_GLOBE, tr("Send/Receive by link"), new Action() {
            @Override public void run() { showPage("link"); }
        }));
        contentBox.addView(btnRow);
        LinearLayout chanRow = new LinearLayout(this);
        chanRow.setGravity(Gravity.CENTER);
        chanRow.setPadding(0, dp(14), 0, 0);
        chanRow.addView(outlineButton(IC_SWAP, tr("More sharing options"), new Action() {
            @Override public void run() { showPage("channels"); }
        }));
        contentBox.addView(chanRow);
    }

    private void updateReceiveHeader() {
        if (receiveName != null) receiveName.setText(alias);
        String ip = localIp();
        boolean online = serverUp && !"127.0.0.1".equals(ip);
        if (receiveStatus != null)
            receiveStatus.setText(online ? tr("Ready to receive") : tr("Offline"));
    }

    // ---------------------------------------------------------- sharing channels
    private View channelRow(String glyph, String title, String chipLabel, String body,
                            String actionLabel, final Action action) {
        LinearLayout cardView = cardBox(card, 18);
        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        TextView ic = icon(glyph, 26, ink);
        ic.setLayoutParams(lp(dp(44), dp(44)));
        ic.setGravity(Gravity.CENTER);
        head.addView(ic);
        TextView t = text(title, 16, ink, fontSemi);
        t.setLayoutParams(lp(0, ViewGroup.LayoutParams.WRAP_CONTENT));
        ((LinearLayout.LayoutParams) t.getLayoutParams()).weight = 1f;
        head.addView(t);
        head.addView(chip(chipLabel));
        cardView.addView(head);
        TextView b = text(body, 13, muted, fontReg);
        b.setPadding(dp(44), dp(4), 0, 0);
        cardView.addView(b);
        if (actionLabel != null && action != null) {
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.END);
            row.setPadding(0, dp(12), 0, 0);
            row.addView(outlineButton(null, actionLabel, action));
            cardView.addView(row);
        }
        return cardView;
    }

    private void buildChannels() {
        pageHeader("More sharing options", "receive");
        contentBox.addView(text("Ways to exchange files with Universal Send. Only working channels have an action button.", 13, muted, fontReg));
        contentBox.addView(sectionLabel("Available now"));
        contentBox.addView(channelRow(IC_NEAR, "LocalSend-compatible devices", "Active",
                "Discovery and transfer with LocalSend apps over your local network (protocol v2). Nearby devices appear on Send when online.",
                "Open Send", new Action() {
                    @Override public void run() { showPage("send"); }
                }));
        contentBox.addView(channelRow(IC_GLOBE, "Web link (browser)", "Active",
                "Anyone on the same Wi-Fi can open the link in a browser and send or receive files \u2014 no app is needed on the other device.",
                "Open link", new Action() {
                    @Override public void run() { showPage("link"); }
                }));
        contentBox.addView(channelRow(IC_LINK, "Manual IP address", "Active",
                "If discovery is blocked, type the other device's IP address on Send to connect directly.",
                "Open Send", new Action() {
                    @Override public void run() { showPage("send"); }
                }));
        contentBox.addView(sectionLabel("Upcoming \u2014 info only"));
        contentBox.addView(channelRow(IC_DEVICES, "KDE Connect", "Upcoming",
                "KDE Connect uses its own pairing and protocol; use the KDE Connect app for that channel.", null, null));
        contentBox.addView(channelRow(IC_WIFI, "Quick Share / Nearby Share", "Upcoming",
                "Planned. Google Quick Share has no public third-party API yet; the web link covers devices without the app.", null, null));
        contentBox.addView(channelRow(IC_GLOBE, "Snapdrop / PairDrop network", "Upcoming",
                "Planned. For now the web link gives no-install browser send and receive on local Wi-Fi.",
                null, null));
    }

    private void buildReceiveLink() {
        pageHeader("Send/Receive by link", "receive");
        contentBox.addView(text("Open this link in your browser:", 14, muted, fontReg));
        List<String> links = allWebLinks();
        if (!links.isEmpty()) resetLinkCards(links.get(0));
        if (!links.isEmpty()) contentBox.addView(webLinkCard("LocalSend Compatible", links.get(0)));
        contentBox.addView(alternativeLinksSection(links));
        contentBox.addView(text("If the first link does not open, tap Alternative Links and try another. Tapping a link activates and copies it; tap its QR icon to show the QR code. Several links can be active at once; tap an active link again to deactivate only that one. Your active links stay as you left them. LocalSend apps connect automatically on the same network.", 12, muted, fontReg));
        contentBox.addView(text("Anyone on the same Wi-Fi can open this link and send files to this device. No app is needed on the other device. Tap the QR icon above to show the QR code.", 13, muted, fontReg));
        contentBox.addView(checkRow("Encryption", pref("encryption", false), new ToggleListener() {
            @Override public void onToggle(boolean v) {
                setPref("encryption", v);
                toast(v ? "Encryption preference saved. Universal Send uses the LocalSend protocol; HTTPS peers stay encrypted."
                        : "Encryption preference saved.");
            }
        }));
        contentBox.addView(checkRow("Automatically accept requests", pref("quickSave", false), new ToggleListener() {
            @Override public void onToggle(boolean v) { setPref("quickSave", v); }
        }));
        contentBox.addView(checkRow("Require PIN", pref("requirePin", false), new ToggleListener() {
            @Override public void onToggle(boolean v) {
                setPref("requirePin", v);
                if (v && prefs.getString("pin", "").length() == 0) askPinToSet();
            }
        }));
        if (pref("requirePin", false)) {
            LinearLayout pinRow = new LinearLayout(this);
            pinRow.setGravity(Gravity.CENTER);
            pinRow.setPadding(0, dp(18), 0, 0);
            pinRow.addView(outlineButton(IC_KEY, "PIN: " + prefs.getString("pin", "not set") + "  •  Change", new Action() {
                @Override public void run() { askPinToSet(); }
            }));
            contentBox.addView(pinRow);
        }
    }

    private View checkRow(String label, boolean initial, final ToggleListener listener) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(2), dp(10), dp(2), dp(10));
        row.setMinimumHeight(dp(56));
        TextView t = text(label, 15, ink, fontReg);
        t.setLayoutParams(lp(0, ViewGroup.LayoutParams.WRAP_CONTENT));
        ((LinearLayout.LayoutParams) t.getLayoutParams()).weight = 1f;
        row.addView(t);
        final CheckBox cb = new CheckBox(this);
        cb.setChecked(initial);
        cb.setButtonTintList(android.content.res.ColorStateList.valueOf(accentSoft));
        cb.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(android.widget.CompoundButton b, boolean checked) {
                if (animationsOn()) {
                    b.setScaleX(0.7f); b.setScaleY(0.7f);
                    b.animate().scaleX(1f).scaleY(1f).setDuration(220)
                            .setInterpolator(new OvershootInterpolator(1.25f)).start();
                }
                listener.onToggle(checked);
            }
        });
        row.addView(cb);
        pressable(row);
        row.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { cb.setChecked(!cb.isChecked()); }
        });
        return row;
    }

    private void copyToClipboard(String s) {
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("Universal Send", s));
    }
    private void openUrl(String url) {
        try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); }
        catch (Exception e) { toast("No browser found to open this link."); }
    }

    private Bitmap qrBitmap(String link, int px) {
        io.nayuki.qrcodegen.QrCode qr = io.nayuki.qrcodegen.QrCode.encodeText(link, io.nayuki.qrcodegen.QrCode.Ecc.MEDIUM);
        int border = 4, total = qr.size + border * 2;
        Bitmap bmp = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        c.drawColor(Color.WHITE);
        Paint paint = new Paint(); paint.setColor(Color.BLACK);
        float cell = (float) px / total;
        for (int y = 0; y < qr.size; y++) for (int x = 0; x < qr.size; x++)
            if (qr.getModule(x, y)) c.drawRect((x+border)*cell, (y+border)*cell, (x+border+1)*cell+1, (y+border+1)*cell+1, paint);
        return bmp;
    }
    private ImageView qrImage(String link, int dpSize) {
        ImageView iv = new ImageView(this);
        iv.setImageBitmap(qrBitmap(link, dp(dpSize)));
        iv.setBackground(rounded(Color.WHITE, 18));
        iv.setPadding(dp(8), dp(8), dp(8), dp(8));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(dpSize), dp(dpSize));
        lp.gravity = Gravity.CENTER_HORIZONTAL;
        lp.setMargins(0, dp(12), 0, dp(8));
        iv.setLayoutParams(lp);
        return iv;
    }
    private void showQrDialog(final String link) { showQrDialog(link, "Send/Receive by link"); }
    private void showQrDialog(final String link, String title) {
        LinearLayout box = dialogBox(title);
        box.addView(qrImage(link, 240));
        TextView t = text("Scan to open in a browser on the same Wi-Fi network:\n" + link, 14, ink, fontSemi);
        t.setGravity(Gravity.CENTER);
        t.setTextIsSelectable(true);
        box.addView(t);
        showDialog(box, "Copy Link", new Action() {
            @Override public void run() { copyToClipboard(link); toast("Link copied"); }
        });
    }

    private LinearLayout dialogBox(String title) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(rounded(surface, 26));
        box.setPadding(dp(24), dp(22), dp(24), dp(18));
        if (title != null) {
            TextView t = text(title, 19, ink, fontSemi);
            t.setPadding(0, 0, 0, dp(14));
            box.addView(t);
        }
        return box;
    }
    private AlertDialog showDialog(LinearLayout box, String confirmLabel, final Action onConfirm) {
        final AlertDialog dialog = new AlertDialog.Builder(this).setView(box).create();
        if (dialog.getWindow() != null) dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(18), 0, 0);
        TextView cancel = text("Cancel", 15, muted, fontSemi);
        cancel.setPadding(dp(16), dp(10), dp(16), dp(10));
        pressable(cancel);
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dialog.dismiss(); }
        });
        row.addView(cancel);
        if (confirmLabel != null) {
            TextView confirm = text(confirmLabel, 15, onAccent, fontSemi);
            confirm.setBackground(rounded(accentSoft, 999));
            confirm.setPadding(dp(24), dp(11), dp(24), dp(11));
            pressable(confirm);
            confirm.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    // Run confirm BEFORE dismiss: the incoming-transfer dialog
                    // counts its latch down on dismiss, and dismissing first
                    // let the server thread see accepted=false and reject a
                    // transfer the user had just accepted.
                    if (onConfirm != null) onConfirm.run();
                    dialog.dismiss();
                }
            });
            row.addView(confirm);
        }
        box.addView(row);
        dialog.show();
        if (animationsOn() && dialog.getWindow() != null) {
            View decor = dialog.getWindow().getDecorView();
            decor.setAlpha(0f); decor.setScaleX(0.92f); decor.setScaleY(0.92f);
            decor.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(240)
                    .setInterpolator(new OvershootInterpolator(1.25f)).start();
        }
        return dialog;
    }
    private EditText dialogInput(String hint, String value, boolean number) {
        EditText e = new EditText(this);
        e.setHint(tr(hint));
        e.setText(value == null ? "" : value);
        e.setTextColor(ink);
        e.setHintTextColor(muted);
        e.setTypeface(fontReg);
        e.setTextSize(15);
        e.setBackground(rounded(card, 14));
        e.setPadding(dp(16), dp(13), dp(16), dp(13));
        e.setLayoutParams(lpM(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 12));
        if (number) e.setInputType(InputType.TYPE_CLASS_NUMBER);
        return e;
    }
    private void askPinToSet() {
        LinearLayout box = dialogBox("Set PIN");
        box.addView(text("Senders will need this PIN before they can send files to you.", 13, muted, fontReg));
        final EditText input = dialogInput("PIN", prefs.getString("pin", ""), true);
        input.setLayoutParams(lpM(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 12, 0, 0));
        box.addView(input);
        showDialog(box, "Save", new Action() {
            @Override public void run() {
                String pin = input.getText().toString().trim();
                prefs.edit().putString("pin", pin).commit();
                toast(pin.length() == 0 ? "PIN cleared" : "PIN saved");
                showPage(page);
            }
        });
    }

    // ---------------------------------------------------------- Send tab
    private int selectionCount() {
        return pendingUris.size() + pendingFiles.size() + (pendingText != null ? 1 : 0);
    }
    private String selectionSummary() {
        int n = selectionCount();
        if (n == 0) return "Selection";
        List<String> parts = new ArrayList<String>();
        if (!pendingUris.isEmpty()) parts.add(pendingUris.size() + " file(s)");
        if (!pendingFiles.isEmpty()) parts.add(pendingFiles.size() + " app(s)");
        if (pendingText != null) parts.add("1 message");
        StringBuilder sb = new StringBuilder("Selection  •  ");
        for (int i = 0; i < parts.size(); i++) { if (i > 0) sb.append(", "); sb.append(parts.get(i)); }
        return sb.toString();
    }

    private void buildSend() {
        selectionLabel = text(selectionSummary(), 14, muted, fontSemi);
        selectionLabel.setPadding(dp(2), dp(6), 0, dp(10));
        contentBox.addView(selectionLabel);
        previewHost = new LinearLayout(this);
        previewHost.setOrientation(LinearLayout.VERTICAL);
        contentBox.addView(previewHost);
        updateSelectionUI();

        String[][] tiles = {
                {IC_FILE, "File"}, {IC_MEDIA, "Media"}, {IC_PASTE, "Paste"},
                {IC_TEXT, "Text"}, {IC_FOLDER, "Folder"}, {IC_APPS, "App"}};
        for (int r = 0; r < 2; r++) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = 0; c < 3; c++) {
                final String label = tiles[r * 3 + c][1];
                LinearLayout tile = new LinearLayout(this);
                tile.setOrientation(LinearLayout.VERTICAL);
                tile.setGravity(Gravity.CENTER);
                tile.setBackground(rounded(card, 16));
                tile.setPadding(0, dp(12), 0, dp(12));
                LinearLayout.LayoutParams tp = lp(0, dp(92));
                tp.weight = 1f;
                tp.setMargins(c == 0 ? 0 : dp(6), 0, c == 2 ? 0 : dp(6), dp(12));
                tile.setLayoutParams(tp);
                TextView tileIcon = icon(tiles[r * 3 + c][0], 26, ink);
                tileIcon.setLayoutParams(lp(dp(44), dp(40)));
                tileIcon.setGravity(Gravity.CENTER);
                tile.addView(tileIcon);
                TextView lt = text(label, 13, ink, fontReg);
                lt.setGravity(Gravity.CENTER);
                lt.setPadding(0, dp(7), 0, 0);
                tile.addView(lt);
                pressable(tile);
                tile.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) { onTile(label); }
                });
                row.addView(tile);
            }
            contentBox.addView(row);
        }

        webSendRow = new LinearLayout(this);
        webSendRow.setGravity(Gravity.CENTER);
        webSendRow.setPadding(0, dp(2), 0, dp(6));
        webSendBtn = new LinearLayout(this);
        webSendBtn.setOrientation(LinearLayout.HORIZONTAL);
        webSendBtn.setGravity(Gravity.CENTER);
        webSendBtn.setPadding(dp(20), dp(11), dp(20), dp(11));
        // Mini orbit: paper plane flies a small dashed ring while link
        // sharing is active. Orbit radius + glyph fit well inside the
        // 36dp box, so the plane is never clipped by the pill.
        webSendIcon = new View(this) {
            private final Paint ringP = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint planeP = new Paint(Paint.ANTI_ALIAS_FLAG);
            @Override protected void onDraw(Canvas canvas) {
                float cx = getWidth() / 2f, cy = getHeight() / 2f;
                float R = dp(9);
                ringP.setStyle(Paint.Style.STROKE);
                ringP.setStrokeWidth(dp(2));
                ringP.setStrokeCap(Paint.Cap.ROUND);
                ringP.setColor(ensureVisible(accentSoft, bg));
                ringP.setAlpha(webShareActive ? 150 : 90);
                float dash = (float) (2 * Math.PI * R / 10.0);
                ringP.setPathEffect(new DashPathEffect(new float[]{dash * 0.55f, dash * 0.45f}, 0));
                canvas.drawCircle(cx, cy, R, ringP);
                ringP.setPathEffect(null); ringP.setAlpha(255);
                double a = Math.toRadians(webPlaneAngle);
                float px = cx + (float) Math.cos(a) * R;
                float py = cy + (float) Math.sin(a) * R;
                planeP.setTypeface(fontIcons);
                planeP.setTextSize(dp(14));
                planeP.setColor(webShareActive ? accentText : ink);
                planeP.setTextAlign(Paint.Align.CENTER);
                Paint.FontMetrics fm = planeP.getFontMetrics();
                canvas.save();
                canvas.translate(px, py);
                canvas.rotate(webPlaneAngle + 45f); // nose along tangent
                canvas.drawText(IC_SEND, 0, -(fm.ascent + fm.descent) / 2f, planeP);
                canvas.restore();
            }
        };
        LinearLayout.LayoutParams iconLp = lp(dp(36), dp(36));
        iconLp.setMargins(0, 0, dp(6), 0);
        webSendIcon.setLayoutParams(iconLp);
        webSendBtn.addView(webSendIcon);
        webSendLabel = text("Send via Web Link", 14, ink, fontSemi);
        webSendBtn.addView(webSendLabel);
        pressable(webSendBtn);
        webSendBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { showSendViaWebLink(); }
        });
        webSendRow.addView(webSendBtn);
        updateWebSendPill();
        webSendRow.setVisibility(selectionCount() > 0 ? View.VISIBLE : View.GONE);
        contentBox.addView(webSendRow);

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setPadding(dp(2), dp(10), dp(2), dp(10));
        TextView title = text(tr("Nearby devices"), 14, muted, fontSemi);
        title.setLayoutParams(lp(0, ViewGroup.LayoutParams.WRAP_CONTENT));
        ((LinearLayout.LayoutParams) title.getLayoutParams()).weight = 1f;
        head.addView(title);
        head.addView(headIcon(IC_REFRESH, new Action() {
            @Override public void run() { announceBurst(); toast("Searching for devices…"); }
        }));
        head.addView(headIcon(IC_NEAR, new Action() {
            @Override public void run() { showManualAdd(); }
        }));
        head.addView(headIcon(IC_HEART, new Action() {
            @Override public void run() { showPage("favorites"); }
        }));
        // No settings gear here: refresh / manual-add / favorites sit
        // neatly at the right edge in equal boxes.
        contentBox.addView(head);

        deviceListBox = new LinearLayout(this);
        deviceListBox.setOrientation(LinearLayout.VERTICAL);
        contentBox.addView(deviceListBox);
        renderDevices();

        groupBtn = new LinearLayout(this);
        groupBtn.setGravity(Gravity.CENTER);
        groupBtn.setPadding(0, dp(14), 0, 0);
        groupBtnLabel = text("", 15, onAccent, fontSemi);
        groupBtnLabel.setGravity(Gravity.CENTER);
        groupBtnLabel.setBackground(rounded(accentSoft, 999));
        groupBtnLabel.setPadding(dp(28), dp(13), dp(28), dp(13));
        pressable(groupBtnLabel);
        groupBtnLabel.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { sendSelection(checkedDevices()); }
        });
        groupBtn.addView(groupBtnLabel);
        contentBox.addView(groupBtn);
        updateGroupButton();

        LinearLayout troubleRow = new LinearLayout(this);
        troubleRow.setGravity(Gravity.CENTER);
        troubleRow.setPadding(0, dp(22), 0, 0);
        // Pill must read as a button in every theme (OLED surface was
        // near-black on black): soft theme-tinted fill + gentle accent
        // outline + full-strength label. Tinted, not aggressive.
        TextView trouble = text("Troubleshoot", 13, ink, fontSemi);
        trouble.setBackground(roundedStroke(
                blend(bg, accentSoft, dark ? 0.24f : 0.18f), 999,
                blend(bg, accentSoft, dark ? 0.65f : 0.55f), 1));
        trouble.setPadding(dp(22), dp(10), dp(22), dp(10));
        pressable(trouble);
        trouble.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { showPage("troubleshoot"); }
        });
        troubleRow.addView(trouble);
        contentBox.addView(troubleRow);

        TextView ensure = text("Please ensure that the desired target is also on the same Wi-Fi network.", 13, muted, fontReg);
        ensure.setGravity(Gravity.CENTER);
        ensure.setPadding(dp(18), dp(18), dp(18), 0);
        contentBox.addView(ensure);
    }

    /** Send-by-link pill state: idle = outline "Send via Web Link";
     *  active (link live after Copy Link closes the panel) = soft accent
     *  fill, rotating globe and animated "Sending by Link…" dots inside
     *  the same pill, so it is clear sharing is running. Tapping the
     *  pill while active reopens the link / Stop Sharing panel. */
    private void updateWebSendPill() {
        if (webSendBtn == null || webSendLabel == null) return;
        if (webSendAnim != null) { ui.removeCallbacks(webSendAnim); webSendAnim = null; }
        webSendBtn.animate().cancel();
        if (!webShareActive) {
            webSendBtn.setBackground(roundedStroke(Color.TRANSPARENT, 999, muted, 1));
            webSendLabel.setText(tr("Send via Web Link")); webSendLabel.setTextColor(ink);
            webSendBtn.setAlpha(1f);
            webSendBtn.animate().scaleX(1f).scaleY(1f).setDuration(300).start();
            // Plane flies back to its original position (top of orbit)
            // instead of freezing wherever Stop Sharing caught it.
            final float from = webPlaneAngle;
            float delta = ((-90f - from) % 360f + 540f) % 360f - 180f;
            if (!animationsOn() || Math.abs(delta) < 1f) {
                webPlaneAngle = -90f;
                if (webSendIcon != null) webSendIcon.invalidate();
                return;
            }
            final float totalDelta = delta;
            final long t0 = System.currentTimeMillis();
            webSendAnim = new Runnable() {
                @Override public void run() {
                    if (webShareActive || webSendIcon == null) return;
                    float t = Math.min(1f, (System.currentTimeMillis() - t0) / 520f);
                    float e = 1f - (1f - t) * (1f - t) * (1f - t); // ease-out cubic
                    webPlaneAngle = from + totalDelta * e;
                    webSendIcon.invalidate();
                    if (t < 1f) ui.postDelayed(this, 16);
                    else { webPlaneAngle = -90f; webSendIcon.invalidate(); webSendAnim = null; }
                }
            };
            ui.post(webSendAnim);
            return;
        }
        webSendBtn.setBackground(roundedStroke(
                blend(bg, accentSoft, dark ? 0.30f : 0.20f), 999,
                blend(bg, accentSoft, dark ? 0.75f : 0.60f), 1));
        webSendLabel.setTextColor(ink);
        webSendPhase = 0;
        final long startMs = System.currentTimeMillis();
        webSendAnim = new Runnable() {
            @Override public void run() {
                if (!webShareActive || webSendBtn == null) return;
                long elapsed = System.currentTimeMillis() - startMs;
                int phase = (int) (elapsed / 450);
                String dots = phase % 4 == 0 ? "" : phase % 4 == 1 ? "." : phase % 4 == 2 ? ".." : "...";
                webSendLabel.setText(tr("Sending by Link") + dots);
                if (animationsOn()) {
                    webPlaneAngle = (webPlaneAngle + 5.4f) % 360f; // orbit ~2.2s
                    if (webSendIcon != null) webSendIcon.invalidate();
                    float pulse = 1f + 0.02f * (0.5f + 0.5f * (float) Math.sin(elapsed / 450.0 * Math.PI));
                    webSendBtn.setScaleX(pulse); webSendBtn.setScaleY(pulse);
                }
                ui.postDelayed(this, 33);
            }
        };
        ui.post(webSendAnim);
    }

    private void showSendViaWebLink() {
        if (selectionCount() == 0) { toast("Select files, media, text or an app first, then tap Send via Web Link."); return; }
        webSharedUris = new ArrayList<Uri>(pendingUris);
        webSharedFiles = new ArrayList<File>(pendingFiles);
        webSharedText = pendingText;
        webShareActive = true;
        updateWebSendPill();
        final String link = "http://" + localIp() + ":" + port;
        resetLinkCards(link); // keep previously active links (main active by default first time)
        LinearLayout box = dialogBox("Send via Web Link");
        box.addView(text(selectionCount() + " selected item(s) can now be downloaded from this link in a browser on the same Wi-Fi network. No app is needed on the other device.", 14, muted, fontReg));
        LinearLayout mainCard = new LinearLayout(this);
        mainCard.setOrientation(LinearLayout.VERTICAL);
        mainCard.setGravity(Gravity.CENTER_HORIZONTAL);
        mainCard.setPadding(dp(12), dp(12), dp(12), dp(12));
        mainCard.setLayoutParams(lpM(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 12, 0, 4));
        TextView linkText = text(link, 15, ink, fontSemi);
        linkText.setGravity(Gravity.CENTER); linkText.setTextIsSelectable(true);
        mainCard.addView(linkText);
        LinearLayout mainLabRow = new LinearLayout(this);
        mainLabRow.setGravity(Gravity.CENTER);
        mainLabRow.setPadding(0, dp(4), 0, 0);
        TextView mainLab = text("LocalSend Compatible", 12, accentSoft, fontSemi);
        mainLabRow.addView(mainLab);
        View mainBadge = activeLinkBadge();
        LinearLayout.LayoutParams mbLp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mbLp.setMargins(dp(8), 0, 0, 0); mainBadge.setLayoutParams(mbLp);
        mainLabRow.addView(mainBadge);
        mainCard.addView(mainLabRow);
        pressable(mainCard);
        mainCard.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { toggleActiveWebLink(link); }
        });
        box.addView(mainCard);
        registerLinkCard(mainCard, link, mainBadge);
        box.addView(alternativeLinksSection(allWebLinks()));
        // Fixed footer: alternative list scrolls inside its own capped
        // area above, so these two pills can never be pushed off-panel.
        // Same size as each other, normal (smaller) pill height.
        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        btnRow.setGravity(Gravity.CENTER_VERTICAL);
        btnRow.setPadding(0, dp(10), 0, 0);
        View qrBtn = outlineButton(IC_QR, "Show QR Code", new Action() {
            @Override public void run() { showQrDialog(primaryActiveLink(link), "Send via Web Link"); }
        });
        qrBtn.setPadding(dp(10), dp(8), dp(10), dp(8));
        LinearLayout.LayoutParams qrLp = lp(0, dp(42)); qrLp.weight = 1f;
        qrLp.setMargins(0, 0, dp(6), 0); qrBtn.setLayoutParams(qrLp);
        btnRow.addView(qrBtn);
        final AlertDialog[] holder = new AlertDialog[1];
        View stopBtn = outlineButton(IC_CLOSE, "Stop Sharing", new Action() {
            @Override public void run() {
                webShareActive = false;
                webSharedUris = new ArrayList<Uri>();
                webSharedFiles = new ArrayList<File>();
                webSharedText = null;
                updateWebSendPill();
                if (holder[0] != null) holder[0].dismiss();
                toast("Web sharing stopped.");
            }
        });
        stopBtn.setPadding(dp(10), dp(8), dp(10), dp(8));
        LinearLayout.LayoutParams stopLp = lp(0, dp(42)); stopLp.weight = 1f;
        stopLp.setMargins(dp(6), 0, 0, 0); stopBtn.setLayoutParams(stopLp);
        btnRow.addView(stopBtn);
        box.addView(btnRow);
        holder[0] = showDialog(box, "Copy Link", new Action() {
            @Override public void run() { copyToClipboard(primaryActiveLink(link)); toast("Link copied"); }
        });
    }

    private View headIcon(String glyph, final Action action) {
        TextView i = icon(glyph, 23, ink);
        i.setLayoutParams(lp(dp(42), dp(42)));
        i.setIncludeFontPadding(false);
        i.setGravity(Gravity.CENTER);
        pressable(i);
        i.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { action.run(); }
        });
        return i;
    }

    private void onDevicesChanged() {
        // Coalesce discovery bursts: at most one list update per 600ms.
        if (devicesUpdatePending) return;
        devicesUpdatePending = true;
        ui.postDelayed(new Runnable() {
            @Override public void run() {
                devicesUpdatePending = false;
                if ("send".equals(page) && deviceListBox != null) {
                    renderDevices(); updateGroupButton();
                }
            }
        }, 600);
    }

    private List<Device> sortedDevices() {
        long now = System.currentTimeMillis();
        for (Device d : new ArrayList<Device>(devices.values())) {
            if (now - d.lastSeen > 60000) devices.remove(d.key()); // only live devices; no demo/seeded entries
        }
        List<Device> list = new ArrayList<Device>(devices.values());
        Collections.sort(list, new java.util.Comparator<Device>() {
            @Override public int compare(Device a, Device b) {
                return String.valueOf(a.alias).compareToIgnoreCase(String.valueOf(b.alias));
            }
        });
        return list;
    }
    private boolean isFavorite(Device d) {
        return prefs.getStringSet("favorites", new HashSet<String>()).contains(d.ip + ":" + d.port);
    }

    private void renderDevices() {
        if (deviceListBox == null) return;
        List<Device> list = sortedDevices();
        // Only live discovered devices are ever shown (no sample/demo entries).
        // Skip the rebuild entirely when the visible list has not changed.
        StringBuilder sig = new StringBuilder();
        for (Device d : list) sig.append(d.key()).append('|').append(d.alias).append('|')
                .append(d.type).append('|').append(d.model).append('|').append(d.protocol)
                .append('|').append(isFavorite(d)).append(';');
        if (sig.toString().equals(deviceSignature) && deviceListBox.getChildCount() > 0) return;
        deviceSignature = sig.toString();
        deviceListBox.removeAllViews();
        if (list.isEmpty()) {
            TextView empty = text("No devices found yet.\nOpen Universal Send or LocalSend on another device on the same Wi-Fi network, then tap refresh.", 13, muted, fontReg);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(16), dp(22), dp(16), dp(10));
            deviceListBox.addView(empty);
            return;
        }
        int idx = 0;
        for (final Device d : list) {
            LinearLayout cardRow = new LinearLayout(this);
            cardRow.setOrientation(LinearLayout.HORIZONTAL);
            cardRow.setGravity(Gravity.CENTER_VERTICAL);
            cardRow.setBackground(rounded(card, 18));
            cardRow.setPadding(dp(12), dp(9), dp(8), dp(9));
            cardRow.setMinimumHeight(dp(80));
            cardRow.setLayoutParams(lpM(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 10));

            String glyph = IC_LAPTOP;
            String type = d.type == null ? "" : d.type.toLowerCase(Locale.US);
            if (type.contains("mobile") || type.contains("phone")) glyph = IC_PHONE;
            else if (type.contains("tablet")) glyph = IC_TABLET;
            else if (type.contains("tv")) glyph = IC_TV;
            else if (type.contains("desktop") || type.contains("computer")) glyph = IC_COMPUTER;
            TextView devIcon = icon(glyph, 34, ink);
            devIcon.setLayoutParams(lp(dp(56), dp(56)));
            devIcon.setGravity(Gravity.CENTER);
            cardRow.addView(devIcon);

            LinearLayout texts = new LinearLayout(this);
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.setLayoutParams(lp(0, ViewGroup.LayoutParams.WRAP_CONTENT));
            ((LinearLayout.LayoutParams) texts.getLayoutParams()).weight = 1f;
            texts.addView(text(d.alias == null ? "Unknown device" : d.alias, 16, ink, fontSemi));
            LinearLayout chips = new LinearLayout(this);
            chips.setOrientation(LinearLayout.HORIZONTAL);
            chips.setPadding(0, dp(6), 0, 0);
            chips.addView(chip((d.protocol == null ? "HTTP" : d.protocol.toUpperCase(Locale.US))));
            if (d.model != null && d.model.length() > 0) chips.addView(chip(d.model));
            if (isFavorite(d)) chips.addView(chip("Favorite"));
            texts.addView(chips);
            cardRow.addView(texts);

            final CheckBox cb = new CheckBox(this);
            cb.setChecked(d.checked);
            cb.setButtonTintList(android.content.res.ColorStateList.valueOf(accentSoft));
            cb.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
                @Override public void onCheckedChanged(android.widget.CompoundButton b, boolean checked) {
                    d.checked = checked;
                    updateGroupButton();
                }
            });
            cardRow.addView(cb);

            TextView info = icon(IC_INFO, 23, muted);
            info.setLayoutParams(lp(dp(44), dp(44)));
            info.setGravity(Gravity.CENTER);
            pressable(info);
            info.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { showPage("device", d); }
            });
            cardRow.addView(info);

            pressable(cardRow);
            cardRow.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    if (selectionCount() == 0) {
                        toast("Select files, media, text or an app first, then tap a device to send.");
                        return;
                    }
                    List<Device> one = new ArrayList<Device>();
                    one.add(d);
                    sendSelection(one);
                }
            });
            cardRow.setOnLongClickListener(new View.OnLongClickListener() {
                @Override public boolean onLongClick(View v) { showPage("device", d); return true; }
            });
            deviceListBox.addView(cardRow);
            idx++;
        }
    }
    private View chip(String label) {
        TextView c = text(label, 11, ink, fontSemi);
        c.setBackground(roundedStroke(blend(card, accentSoft, dark ? 0.22f : 0.16f), 8, muted, 1));
        c.setPadding(dp(8), dp(3), dp(8), dp(3));
        c.setLayoutParams(lpM(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 6, 0));
        return c;
    }
    private void updateGroupButton() {
        if (groupBtn == null) return;
        int checked = checkedDevices().size();
        boolean show = checked > 0 && selectionCount() > 0;
        groupBtn.setVisibility(show ? View.VISIBLE : View.GONE);
        if (show) groupBtnLabel.setText("Send to " + checked + " selected device(s)");
    }
    private List<Device> checkedDevices() {
        List<Device> list = new ArrayList<Device>();
        for (Device d : devices.values()) if (d.checked) list.add(d);
        return list;
    }


    /** Nicer return after picking photo/file/folder/text/app: the Send
     *  page eases in and the fresh selection preview springs up with a
     *  gentle overshoot (staggered cells already animate individually). */
    private void animatePickerReturn() {
        if (!animationsOn()) return;
        try { overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out); }
        catch (Exception ignored) {}
        ui.post(new Runnable() {
            @Override public void run() {
                if (currentScroll != null) {
                    currentScroll.setAlpha(0.35f);
                    currentScroll.setTranslationY(dp(14));
                    currentScroll.animate().alpha(1f).translationY(0)
                            .setDuration(340).setInterpolator(new PathInterpolator(0.22f,1f,0.36f,1f)).start();
                }
                if (previewHost != null && previewHost.getChildCount() > 0) {
                    previewHost.setAlpha(0f);
                    previewHost.setTranslationY(dp(22));
                    previewHost.setScaleX(0.96f); previewHost.setScaleY(0.96f);
                    previewHost.animate().alpha(1f).translationY(0).scaleX(1f).scaleY(1f)
                            .setStartDelay(60).setDuration(420)
                            .setInterpolator(new OvershootInterpolator(1.25f)).start();
                }
                if (selectionLabel != null) {
                    selectionLabel.setAlpha(0f);
                    selectionLabel.animate().alpha(1f).setStartDelay(120)
                            .setDuration(300).start();
                }
            }
        });
    }
    private void onTile(String label) {
        if ("File".equals(label)) pickFiles("*/*", REQ_FILE);
        else if ("Media".equals(label)) pickFiles("image/*", REQ_MEDIA);
        else if ("Folder".equals(label)) {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
            try { startActivityForResult(intent, REQ_FOLDER); }
            catch (Exception e) { toast("No folder picker found on this device."); }
        } else if ("Text".equals(label)) showTextDialog(null);
        else if ("Paste".equals(label)) {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            String clip = "";
            if (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip().getItemCount() > 0) {
                CharSequence cs = cm.getPrimaryClip().getItemAt(0).coerceToText(this);
                if (cs != null) clip = cs.toString();
            }
            if (clip.trim().length() == 0) toast("Your clipboard is empty. Copy some text first.");
            else showTextDialog(clip);
        } else if ("App".equals(label)) showPage("apps");
    }

    private void pickFiles(String type, int request) {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType(type);
        if (REQ_MEDIA == request) intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"image/*", "video/*"});
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        try { startActivityForResult(intent, request); }
        catch (Exception e) { toast("No file picker found on this device."); }
    }

    private void showTextDialog(String prefill) {
        LinearLayout box = dialogBox("Type message");
        final EditText input = new EditText(this);
        input.setHint(tr("Type a message…"));
        if (prefill != null) input.setText(prefill);
        input.setTextColor(ink); input.setHintTextColor(muted);
        input.setTypeface(fontReg); input.setTextSize(15);
        input.setBackground(rounded(card, 14));
        input.setPadding(dp(16), dp(13), dp(16), dp(13));
        input.setMinLines(3);
        input.setGravity(Gravity.TOP);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        box.addView(input);
        box.addView(text("The message is sent as a text file and shown on the receiving device.", 12, muted, fontReg));
        showDialog(box, "Confirm", new Action() {
            @Override public void run() {
                String t = input.getText().toString();
                if (t.trim().length() == 0) { toast("Write something first."); return; }
                pendingText = t;
                showPage("send");
                animatePickerReturn();
                toast("Message ready. Tap a device to send it.");
            }
        });
    }

    private void showManualAdd() {
        LinearLayout box = dialogBox("Add device manually");
        box.addView(text("Enter the IP address of a device on the same Wi-Fi network. This helps when automatic discovery is blocked.", 13, muted, fontReg));
        final EditText ipInput = dialogInput("IP address, e.g. 192.168.1.20", "", false);
        ipInput.setLayoutParams(lpM(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 14, 0, 12));
        final EditText portInput = dialogInput("Port", String.valueOf(port), true);
        box.addView(ipInput); box.addView(portInput);
        showDialog(box, "Add", new Action() {
            @Override public void run() {
                final String ip = ipInput.getText().toString().trim();
                int p = port;
                try { p = Integer.parseInt(portInput.getText().toString().trim()); } catch (Exception ignored) {}
                if (ip.length() == 0) { toast("Enter an IP address first."); return; }
                final int finalPort = p;
                toast("Contacting " + ip + "…");
                pool.execute(new Runnable() {
                    @Override public void run() {
                        Device d = probeDevice(ip, finalPort);
                        if (d == null) toast("Could not reach " + ip + ":" + finalPort + ". Check the address and Wi-Fi network.");
                        else { log("Added device manually: " + d.alias + " (" + ip + ")"); onDevicesChanged(); }
                    }
                });
            }
        });
    }

    private Device probeDevice(String ip, int p) {
        String[] protocols = {"https", "http"};
        for (String proto : protocols) {
            try {
                HttpURLConnection c = openConnection(proto + "://" + ip + ":" + p + "/api/localsend/v2/info", 4000, 4000);
                c.setRequestMethod("GET");
                int code = c.getResponseCode();
                if (code >= 200 && code < 300) {
                    String resp = readAllString(c.getInputStream());
                    JSONObject o = new JSONObject(resp);
                    o.put("protocol", proto);
                    o.put("port", p);
                    addDevice(o, ip);
                    String fp = o.optString("fingerprint", "");
                    Device d = devices.get(fp.length() > 0 ? fp : ip + ":" + p);
                    c.disconnect();
                    return d;
                }
                c.disconnect();
            } catch (Exception ignored) {}
        }
        return null;
    }

    // ---------------------------------------------------------- Troubleshoot
    private void buildTroubleshoot() {
        pageHeader("Troubleshoot", "send");
        TextView intro = text("Does the app not work as expected? Here you can find some common solutions to problems.", 14, muted, fontReg);
        intro.setPadding(dp(2), 0, dp(2), dp(4));
        contentBox.addView(intro);
        troubleQA("This device cannot discover other devices.",
                "Solution:\nPlease make sure that all devices are on the same Wi-Fi network and share the same configuration (port, multicast address, encryption). You can try to type the IP address of the target device manually with the nearby-devices button. If this works, consider adding this device to the favorites so it can be automatically discovered in the future.");
        troubleQA("Both devices cannot discover each other nor can they share files.",
                "Solution:\nDoes the problem exist on both sides? If so, you need to make sure that both devices are on the same Wi-Fi network and share the same configuration (port, multicast address, encryption). The Wi-Fi network may not allow communication between participants due to Access Point (AP) isolation. In this case, this option must be disabled on the router.");
        troubleQA("A device is visible, but sending fails.",
                "Solution:\nMake sure the receiving app is open and not busy with another transfer. If the receiver requires a PIN, enter the correct PIN when asked. On Windows, allow Universal Send or LocalSend through the firewall for private networks. Only one app can use port " + port + " at a time, so close the other sharing app if needed.");
        troubleQA("Web link does not open.",
                "Solution:\nCheck that both devices use the same Wi-Fi network and that the address starts with http:// and ends with :" + port + ". Some guest Wi-Fi networks block device-to-device traffic completely.");
    }
    /** Question highlighted in the theme accent on a soft accent wash,
     *  answer in plain full-strength ink below it — Q vs A unmistakable
     *  in every theme. */
    private void troubleQA(String question, String answer) {
        TextView q = text(question, 15, accentText, fontSemi);
        q.setBackground(roundedStroke(blend(bg, accentSoft, dark ? 0.16f : 0.12f), 14,
                blend(bg, accentSoft, dark ? 0.45f : 0.38f), 1));
        q.setPadding(dp(16), dp(12), dp(16), dp(12));
        q.setLayoutParams(lpM(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, 0, 18, 0, 0));
        contentBox.addView(q);
        TextView a = text(answer, 14, ink, fontReg);
        a.setPadding(dp(16), dp(10), dp(16), dp(2));
        contentBox.addView(a);
    }

    // ---------------------------------------------------------- Device details
    private void buildDeviceDetails() {
        pageHeader("Device Details", "send");
        final Device d = pageDevice;
        if (d == null) { contentBox.addView(text("No device selected.", 14, muted, fontReg)); return; }
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.addView(detailAction(IC_HEART_O, isFavorite(d) ? "Favorite ✓" : "Favorite", new Action() {
            @Override public void run() { showAddFavorite(d); }
        }));
        View spacer = new View(this); spacer.setLayoutParams(lp(dp(12), 1)); row.addView(spacer);
        row.addView(detailAction(IC_SHIELD, "Verify", new Action() {
            @Override public void run() { showPage("verify", d); }
        }));
        contentBox.addView(row);

        contentBox.addView(infoRow("Name", d.alias == null ? "Unknown" : d.alias));
        contentBox.addView(infoRow("Version", "Protocol " + (d.version == null || d.version.length() == 0 ? "v2" : "v" + d.version)));
        if (d.model != null && d.model.length() > 0) contentBox.addView(infoRow("Model", d.model));
        contentBox.addView(infoRow("Address", d.ip + ":" + d.port));

        contentBox.addView(sectionLabel("Channels"));
        LinearLayout channel = cardBox(card, 18);
        channel.addView(text((d.protocol == null ? "HTTP" : d.protocol.toUpperCase(Locale.US)), 13, muted, fontSemi));
        LinearLayout chanRow = new LinearLayout(this);
        chanRow.setOrientation(LinearLayout.HORIZONTAL);
        chanRow.setGravity(Gravity.CENTER_VERTICAL);
        chanRow.setPadding(0, dp(12), 0, dp(4));
        chanRow.addView(text("You", 14, ink, fontReg));
        TextView swap = icon(IC_SWAP, 26, ink); swap.setPadding(dp(16), 0, dp(16), 0);
        chanRow.addView(swap);
        chanRow.addView(text(d.alias == null ? "Device" : d.alias, 14, ink, fontReg));
        channel.addView(chanRow);
        pressable(channel);
        channel.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { showChannelSheet(d); }
        });
        contentBox.addView(channel);

        LinearLayout logsHead = new LinearLayout(this);
        logsHead.setOrientation(LinearLayout.HORIZONTAL);
        logsHead.setGravity(Gravity.CENTER_VERTICAL);
        TextView logsTitle = text("Logs", 14, muted, fontSemi);
        logsTitle.setLayoutParams(lp(0, ViewGroup.LayoutParams.WRAP_CONTENT));
        ((LinearLayout.LayoutParams) logsTitle.getLayoutParams()).weight = 1f;
        logsHead.addView(logsTitle);
        TextView copy = icon(IC_COPY, 21, muted); copy.setPadding(dp(8), dp(6), dp(2), dp(6));
        pressable(copy);
        copy.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                synchronized (activityLog) { copyToClipboard(activityLog.toString()); }
                toast("Logs copied");
            }
        });
        logsHead.addView(copy);
        logsHead.setPadding(0, dp(14), 0, dp(8));
        contentBox.addView(logsHead);
        String logs;
        synchronized (activityLog) { logs = activityLog.toString(); }
        TextView logText = text(logs.length() == 0 ? "No activity yet." : logs, 12, muted, fontReg);
        logText.setTextIsSelectable(true);
        contentBox.addView(logText);
    }
    private View detailAction(String glyph, String label, final Action action) {
        LinearLayout b = new LinearLayout(this);
        b.setOrientation(LinearLayout.VERTICAL);
        b.setGravity(Gravity.CENTER);
        b.setBackground(rounded(card, 16));
        b.setPadding(0, dp(12), 0, dp(12));
        LinearLayout.LayoutParams p = lp(0, dp(96)); p.weight = 1f;
        b.setLayoutParams(p);
        TextView ic = icon(glyph, 25, ink);
        ic.setLayoutParams(lp(dp(48), dp(44)));
        ic.setGravity(Gravity.CENTER);
        b.addView(ic);
        TextView t = text(label, 13, ink, fontReg);
        t.setGravity(Gravity.CENTER);
        t.setSingleLine(true);
        t.setLayoutParams(lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(24)));
        b.addView(t);
        pressable(b);
        b.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { action.run(); }
        });
        return b;
    }
    private View infoRow(String label, String value) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(dp(2), dp(8), dp(2), dp(8));
        row.setMinimumHeight(dp(44));
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView l = text(label, 13, muted, fontReg);
        l.setLayoutParams(lp(dp(92), ViewGroup.LayoutParams.WRAP_CONTENT));
        row.addView(l);
        row.addView(text(value, 14, ink, fontReg));
        return row;
    }
    private void showChannelSheet(final Device d) {
        LinearLayout box = dialogBox((d.protocol == null ? "HTTP" : d.protocol.toUpperCase(Locale.US)));
        box.addView(text(d.ip + ":" + d.port, 14, ink, fontReg));
        box.addView(infoRow("Outgoing", "Works"));
        box.addView(infoRow("Incoming", "Works"));
        showDialog(box, "OK", null);
    }
    private void showAddFavorite(final Device d) {
        LinearLayout box = dialogBox("Add to favorites");
        box.addView(text("Device name", 12, muted, fontSemi));
        final EditText name = dialogInput("Device name", d.alias, false);
        box.addView(name);
        box.addView(text("IP Address", 12, muted, fontSemi));
        final EditText ip = dialogInput("IP Address", d.ip, false);
        box.addView(ip);
        box.addView(text("Port", 12, muted, fontSemi));
        final EditText portInput = dialogInput("Port", String.valueOf(d.port), true);
        box.addView(portInput);
        showDialog(box, "Confirm", new Action() {
            @Override public void run() {
                String ipVal = ip.getText().toString().trim();
                int p = d.port;
                try { p = Integer.parseInt(portInput.getText().toString().trim()); } catch (Exception ignored) {}
                Set<String> favs = new HashSet<String>(prefs.getStringSet("favorites", new HashSet<String>()));
                favs.add(ipVal + ":" + p);
                prefs.edit().putStringSet("favorites", favs)
                        .putString("favName_" + ipVal + ":" + p, name.getText().toString().trim()).commit();
                d.alias = name.getText().toString().trim();
                toast("Added to favorites");
                showPage("device", d);
            }
        });
    }

    private void buildVerify() {
        pageHeader("Verify", "device");
        final Device d = pageDevice;
        final boolean[] iconsMode = {true};
        final LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        final LinearLayout seg = new LinearLayout(this);
        seg.setOrientation(LinearLayout.HORIZONTAL);
        seg.setGravity(Gravity.CENTER);
        seg.setPadding(0, dp(8), 0, dp(26));
        final TextView segIcons = text("✓  Icons", 14, ink, fontSemi);
        final TextView segText = text("Text", 14, muted, fontReg);
        for (TextView s : new TextView[]{segIcons, segText}) {
            s.setGravity(Gravity.CENTER);
            s.setPadding(dp(30), dp(10), dp(30), dp(10));
            pressable(s);
        }
        seg.addView(segIcons); seg.addView(segText);
        contentBox.addView(seg);
        contentBox.addView(body);

        final Runnable render = new Runnable() {
            @Override public void run() {
                segIcons.setBackground(iconsMode[0] ? rounded(card, 999) : roundedStroke(Color.TRANSPARENT, 999, muted, 1));
                segText.setBackground(!iconsMode[0] ? rounded(card, 999) : roundedStroke(Color.TRANSPARENT, 999, muted, 1));
                segIcons.setText(iconsMode[0] ? "✓  Icons" : "Icons");
                segText.setText(!iconsMode[0] ? "✓  Text" : "Text");
                segIcons.setTextColor(iconsMode[0] ? ink : muted);
                segText.setTextColor(!iconsMode[0] ? ink : muted);
                body.removeAllViews();
                String fp = d != null && d.fingerprint != null && d.fingerprint.length() > 0 ? d.fingerprint : fingerprint;
                if (iconsMode[0]) {
                    String[] glyphs = {IC_WIFI, IC_APPS, IC_LAPTOP, IC_FOLDER, IC_ANDROID, IC_MONITOR, IC_GLOBE, IC_NEAR,
                            IC_STAR, IC_LOCK, IC_MEDIA, IC_FILE, IC_SHIELD, IC_LINK, IC_PERSON_GLYPH, IC_GROUP};
                    int seed = fp.hashCode();
                    for (int r = 0; r < 4; r++) {
                        LinearLayout row = new LinearLayout(MainActivity.this);
                        row.setOrientation(LinearLayout.HORIZONTAL);
                        row.setGravity(Gravity.CENTER);
                        for (int c = 0; c < 4; c++) {
                            int pick = Math.abs(seed >> ((r * 4 + c) % 24)) % glyphs.length;
                            TextView g = icon(glyphs[pick], 34, ink);
                            g.setPadding(dp(20), dp(14), dp(20), dp(14));
                            row.addView(g);
                        }
                        body.addView(row);
                    }
                } else {
                    TextView hex = text(sha256Hex(fp), 14, ink, fontReg);
                    hex.setTypeface(Typeface.MONOSPACE);
                    hex.setTextIsSelectable(true);
                    body.addView(hex);
                }
                TextView q = text("Does it look the same on the other device?", 13, muted, fontReg);
                q.setGravity(Gravity.CENTER);
                q.setPadding(0, dp(26), 0, 0);
                body.addView(q);
                fadeIn(body, 0);
            }
        };
        segIcons.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { iconsMode[0] = true; render.run(); }
        });
        segText.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { iconsMode[0] = false; render.run(); }
        });
        render.run();
    }
    private static final String IC_PERSON_GLYPH = "\ue7fd";
    private String sha256Hex(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(input.getBytes(UTF8));
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < hash.length; i++) {
                sb.append(String.format(Locale.US, "%02X", hash[i]));
                if (i % 16 == 15 && i < hash.length - 1) sb.append("\n");
            }
            return sb.toString();
        } catch (Exception e) { return input.toUpperCase(Locale.US); }
    }

    // ---------------------------------------------------------- Settings tab
    private void buildSettings() {
        TextView title = text(tr("Settings"), 20, ink, fontSemi);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, dp(8), 0, dp(6));
        contentBox.addView(title);

        contentBox.addView(sectionLabel("General"));
        // Theme = design language first, then Mode (light/dark), then Color.
        contentBox.addView(settingDropdown("Theme", prefs.getString("uiStyle", "Material"),
                new String[]{"Material", "Liquid Glass"}, new ValueListener() {
                    @Override public void onValue(String v) {
                        prefs.edit().putString("uiStyle", v).commit();
                        applyTheme(); invalidatePageCache(); showPage("settings");
                    }
                }));
        contentBox.addView(settingDropdown("Mode", prefs.getString("theme", "System"),
                new String[]{"System", "Light", "Dark"}, new ValueListener() {
                    @Override public void onValue(String v) {
                        prefs.edit().putString("theme", v).commit();
                        applyTheme(); invalidatePageCache(); showPage("settings");
                    }
                }));
        contentBox.addView(settingDropdown("Color", prefs.getString("color", "System"),
                new String[]{"System", "Universal Send", "OLED", "Yaru", "Custom"}, new ValueListener() {
                    @Override public void onValue(String v) {
                        if ("Custom".equals(v)) { showCustomColor(); return; }
                        prefs.edit().putString("color", v).commit();
                        applyTheme(); updateLauncherIcon(); invalidatePageCache(); showPage("settings");
                    }
                }));
        contentBox.addView(settingDropdown("Language", prefs.getString("language", "System"),
                new String[]{"System","English","Bengali","Hindi","Spanish","French","German","Portuguese","Arabic","Russian","Chinese","Japanese","Korean","Italian","Turkish","Urdu","Indonesian"}, new ValueListener() {
                    public void onValue(String v) {
                        prefs.edit().putString("language", v).commit();
                        updateNavLabels();
                        invalidatePageCache();
                        showPage("settings");
                    }
                }));
        String fontChoice = prefs.getString("fontWeight", "Regular");
        contentBox.addView(settingDropdown("Font", fontChoice,
                new String[]{"System", "Regular", "Serif", "Mono", "Condensed"}, new ValueListener() {
                    @Override public void onValue(String v) {
                        prefs.edit().putString("fontWeight", v).commit();
                        loadFonts(); invalidatePageCache(); showPage("settings");
                    }
                }));
        contentBox.addView(settingToggle("Animations", animationsOn(), new ToggleListener() {
            @Override public void onToggle(boolean v) { setPref("animations", v); }
        }));

        contentBox.addView(sectionLabel(tr("Receive")));
        contentBox.addView(settingToggle("Quick Save", pref("quickSave", false), new ToggleListener() {
            @Override public void onToggle(boolean v) { setPref("quickSave", v); }
        }));
        contentBox.addView(settingToggle("Quick Save for \"Favorites\"", pref("quickSaveFav", false), new ToggleListener() {
            @Override public void onToggle(boolean v) { setPref("quickSaveFav", v); }
        }));
        contentBox.addView(settingToggle("Require PIN", pref("requirePin", false), new ToggleListener() {
            @Override public void onToggle(boolean v) {
                setPref("requirePin", v);
                if (v && prefs.getString("pin", "").length() == 0) askPinToSet();
                else showPage("settings");
            }
        }));
        if (pref("requirePin", false)) {
            contentBox.addView(settingValue("PIN", prefs.getString("pin", "not set"), new Action() {
                @Override public void run() { askPinToSet(); }
            }));
        }
        contentBox.addView(settingValue("Save to folder", saveFolderShortLabel(), new Action() {
            @Override public void run() { showSaveFolderDialog(); }
        }));
        contentBox.addView(settingToggle("Save media to gallery", pref("saveToGallery", true), new ToggleListener() {
            @Override public void onToggle(boolean v) { setPref("saveToGallery", v); }
        }));
        contentBox.addView(settingToggle("Auto Finish", pref("autoFinish", false), new ToggleListener() {
            @Override public void onToggle(boolean v) { setPref("autoFinish", v); }
        }));
        contentBox.addView(settingToggle("Save to history", pref("saveHistory", true), new ToggleListener() {
            @Override public void onToggle(boolean v) { setPref("saveHistory", v); }
        }));

        contentBox.addView(sectionLabel("Network"));
        LinearLayout serverRow = settingRowBase("Server");
        LinearLayout serverBtns = new LinearLayout(this);
        serverBtns.setOrientation(LinearLayout.HORIZONTAL);
        serverBtns.setGravity(Gravity.CENTER);
        serverBtns.setBackground(rowBoxBg());
        serverBtns.setPadding(dp(8), 0, dp(8), 0);
        serverBtns.setLayoutParams(lp(dp(164), dp(52)));
        TextView restart = icon(IC_RESTART, 24, ink);
        restart.setPadding(dp(26), dp(6), dp(26), dp(6));
        pressable(restart);
        restart.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { restartServices(); toast("Server restarted"); }
        });
        TextView stop = icon(serverUp ? IC_STOP : IC_PLAY, 24, ink);
        stop.setPadding(dp(26), dp(6), dp(26), dp(6));
        pressable(stop);
        stop.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (serverUp) { stopServices(); toast("Server stopped. You cannot receive files now."); }
                else { startServices(); toast("Server started"); }
                ui.postDelayed(new Runnable() {
                    @Override public void run() { if ("settings".equals(page)) showPage("settings"); }
                }, 600);
            }
        });
        serverBtns.addView(restart); serverBtns.addView(stop);
        serverRow.addView(serverBtns);
        contentBox.addView(serverRow);

        contentBox.addView(settingValue("Device name", alias, new Action() {
            @Override public void run() { askEditText("Device name (clear for a random bird name each launch)", alias, false, new ValueListener() {
                @Override public void onValue(String v) {
                    if (v.trim().length() == 0) {
                        alias = randomAlias();
                        prefs.edit().putString("alias", alias).putBoolean("customName", false).commit();
                        toast("Random bird name on each launch: " + alias);
                    } else {
                        alias = v.trim();
                        prefs.edit().putString("alias", alias).putBoolean("customName", true).commit();
                    }
                    announceBurst(); showPage("settings");
                }
            }); }
        }));

        boolean advanced = pref("advanced", false);
        if (advanced) {
            contentBox.addView(settingDropdown("Device type", prefs.getString("deviceType", "mobile"),
                    new String[]{"mobile", "desktop", "tablet", "tv", "headless"}, new ValueListener() {
                        @Override public void onValue(String v) {
                            prefs.edit().putString("deviceType", v).commit();
                            announceBurst(); showPage("settings");
                        }
                    }));
            contentBox.addView(settingValue("Device model", prefs.getString("deviceModel", Build.BRAND == null ? "Android" : Build.BRAND), new Action() {
                @Override public void run() { askEditText("Device model", prefs.getString("deviceModel", Build.BRAND), false, new ValueListener() {
                    @Override public void onValue(String v) {
                        prefs.edit().putString("deviceModel", v.trim()).commit();
                        announceBurst(); showPage("settings");
                    }
                }); }
            }));
            contentBox.addView(settingValue("Port", String.valueOf(port), new Action() {
                @Override public void run() { askEditText("Port", String.valueOf(port), true, new ValueListener() {
                    @Override public void onValue(String v) {
                        try {
                            int p = Integer.parseInt(v.trim());
                            if (p < 1024 || p > 65535) { toast("Port must be between 1024 and 65535."); return; }
                            port = p;
                            prefs.edit().putInt("port", p).commit();
                            restartServices();
                            toast("Port changed to " + p + ". Other devices must use the same port to find you.");
                        } catch (Exception e) { toast("Enter a valid port number."); }
                        showPage("settings");
                    }
                }); }
            }));
            contentBox.addView(settingValue("Network", "All", new Action() {
                @Override public void run() { toast("Universal Send listens on all local network interfaces."); }
            }));
            contentBox.addView(settingValue("Discovery Timeout", String.valueOf(prefs.getInt("discoveryTimeout", 500)), new Action() {
                @Override public void run() { askEditText("Discovery Timeout (ms)", String.valueOf(prefs.getInt("discoveryTimeout", 500)), true, new ValueListener() {
                    @Override public void onValue(String v) {
                        try { prefs.edit().putInt("discoveryTimeout", Integer.parseInt(v.trim())).commit(); }
                        catch (Exception ignored) {}
                        showPage("settings");
                    }
                }); }
            }));
            contentBox.addView(settingToggle("Encryption", pref("encryption", false), new ToggleListener() {
                @Override public void onToggle(boolean v) { setPref("encryption", v); }
            }));
            contentBox.addView(settingValue("Multicast address", MULTICAST, new Action() {
                @Override public void run() { toast("The multicast address is fixed to " + MULTICAST + " for LocalSend compatibility."); }
            }));
        }

        contentBox.addView(sectionLabel("Other"));
        contentBox.addView(settingValue("About Universal Send", "Open", new Action() {
            @Override public void run() { showPage("about"); }
        }));
        contentBox.addView(settingValue("Support Universal Send", "Share", new Action() {
            @Override public void run() { shareApp(); }
        }));
        contentBox.addView(settingValue("More sharing options", "Open", new Action() {
            @Override public void run() { showPage("channels"); }
        }));
        contentBox.addView(settingValue("Privacy Policy", "Open", new Action() {
            @Override public void run() { showPage("privacy"); }
        }));
        contentBox.addView(settingValue("Reset to default", "Reset", new Action() {
            @Override public void run() {
                LinearLayout box = dialogBox("Reset all settings to default?");
                box.addView(text("All settings will return to their defaults. Favorites, history and received files will not be deleted.", 14, ink, fontReg));
                showDialog(box, "Reset", new Action() {
                    @Override public void run() { resetToDefault(); }
                });
            }
        }));

        LinearLayout advRow = new LinearLayout(this);
        advRow.setOrientation(LinearLayout.HORIZONTAL);
        advRow.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        advRow.setPadding(0, dp(16), 0, 0);
        advRow.addView(text("Advanced settings", 13, muted, fontReg));
        final CheckBox adv = new CheckBox(this);
        adv.setChecked(advanced);
        adv.setButtonTintList(android.content.res.ColorStateList.valueOf(accentSoft));
        adv.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(android.widget.CompoundButton b, boolean checked) {
                setPref("advanced", checked);
                showPage("settings");
            }
        });
        advRow.addView(adv);
        contentBox.addView(advRow);

        LinearLayout footer = new LinearLayout(this);
        footer.setOrientation(LinearLayout.VERTICAL);
        footer.setGravity(Gravity.CENTER_HORIZONTAL);
        footer.setPadding(0, dp(30), 0, dp(6));
        footer.addView(logoView(120, true));
        TextView appName = text("Universal Send", 22, ink, fontBold);
        appName.setGravity(Gravity.CENTER);
        appName.setPadding(0, dp(14), 0, 0);
        footer.addView(appName);
        TextView ver = text("Version: " + VERSION, 12, muted, fontReg);
        ver.setGravity(Gravity.CENTER);
        ver.setPadding(0, dp(4), 0, 0);
        footer.addView(ver);
        TextView copy = text("© 2026 Salman Al Arafat", 12, muted, fontReg);
        copy.setGravity(Gravity.CENTER);
        copy.setPadding(0, dp(3), 0, 0);
        footer.addView(copy);
        contentBox.addView(footer);
    }

    /** Reset every setting to its default. Favorites, history, received
     *  files and the device fingerprint are kept. */
    private void resetToDefault() {
        alias = randomAlias();
        prefs.edit()
                .putString("theme", "System").putString("color", "System")
                .putString("uiStyle", "Material")
                .putString("language", "System").putString("fontWeight", "Regular")
                .putBoolean("animations", true)
                .putBoolean("quickSave", false).putBoolean("quickSaveFav", false)
                .putBoolean("requirePin", false).remove("pin")
                .remove("saveFolderUri").remove("saveFolderName")
                .putBoolean("saveToGallery", true).putBoolean("autoFinish", false)
                .putBoolean("saveHistory", true).putBoolean("advanced", false)
                .putBoolean("encryption", false)
                .putString("alias", alias).putBoolean("customName", false)
                .putString("deviceType", "mobile").remove("deviceModel")
                .putInt("port", 53317).putInt("discoveryTimeout", 500)
                .remove("customColor")
                .commit();
        port = 53317;
        loadFonts();
        applyTheme();
        updateNavLabels();
        updateLauncherIcon();
        invalidatePageCache();
        restartServices();
        toast("Settings reset to default");
        showPage("settings");
    }

    private interface ValueListener { void onValue(String v); }

    private LinearLayout settingRowBase(String label) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(2), dp(4), dp(2), dp(4));
        row.setMinimumHeight(dp(60));
        TextView l = text(label, 14, ink, fontReg);
        l.setLayoutParams(lp(0, ViewGroup.LayoutParams.WRAP_CONTENT));
        ((LinearLayout.LayoutParams) l.getLayoutParams()).weight = 1f;
        row.addView(l);
        return row;
    }
    private View settingValue(String label, String value, final Action action) {
        LinearLayout row = settingRowBase(label);
        TextView v = text(value, 14, ink, fontReg);
        v.setGravity(Gravity.CENTER);
        v.setSingleLine(true);
        v.setEllipsize(TextUtils.TruncateAt.END);
        v.setBackground(rowBoxBg());
        v.setPadding(dp(14), 0, dp(14), 0);
        v.setLayoutParams(lp(dp(164), dp(52)));
        pressable(v);
        v.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) { action.run(); }
        });
        row.addView(v);
        return row;
    }
    private View settingDropdown(String label, final String value, final String[] options, final ValueListener listener) {
        LinearLayout row = settingRowBase(label);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.HORIZONTAL);
        box.setGravity(Gravity.CENTER);
        box.setBackground(rowBoxBg());
        box.setPadding(dp(14), 0, dp(10), 0);
        box.setLayoutParams(lp(dp(164), dp(52)));
        TextView v = text(value, 14, ink, fontReg);
        v.setGravity(Gravity.CENTER);
        v.setLayoutParams(lp(0, ViewGroup.LayoutParams.WRAP_CONTENT));
        ((LinearLayout.LayoutParams) v.getLayoutParams()).weight = 1f;
        box.addView(v);
        box.addView(icon(IC_DROP, 20, muted));
        pressable(box);
        box.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) { showChoiceDialog(labelForDialog(options), options, value, listener); }
        });
        row.addView(box);
        return row;
    }
    private String labelForDialog(String[] options) { return "Choose an option"; }
    private View settingToggle(String label, boolean initial, final ToggleListener listener) {
        LinearLayout row = settingRowBase(label);
        LinearLayout box = new LinearLayout(this);
        box.setGravity(Gravity.CENTER);
        box.setBackground(rowBoxBg());
        box.setPadding(0, 0, 0, 0);
        box.setLayoutParams(lp(dp(164), dp(52)));
        box.addView(toggleView(initial, null, listener));
        row.addView(box);
        return row;
    }
    private void showChoiceDialog(String title, final String[] options, String current, final ValueListener listener) {
        LinearLayout box = dialogBox(null);
        box.setPadding(dp(10), dp(12), dp(10), dp(12));
        final AlertDialog[] holder = new AlertDialog[1];
        for (final String option : options) {
            TextView row = text((option.equals(current) ? "\u2713  " : "") + option, 15,
                    option.equals(current) ? ink : muted,
                    option.equals(current) ? fontSemi : fontReg);
            row.setGravity(Gravity.CENTER);
            row.setPadding(dp(20), dp(14), dp(20), dp(14));
            if (option.equals(current)) row.setBackground(rounded(card, 12));
            pressable(row);
            row.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    if (holder[0] != null) holder[0].dismiss();
                    listener.onValue(option);
                }
            });
            box.addView(row);
        }
        AlertDialog dialog = new AlertDialog.Builder(this).setView(box).create();
        holder[0] = dialog;
        if (dialog.getWindow() != null) dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.show();
        if (animationsOn() && dialog.getWindow() != null) {
            View decor = dialog.getWindow().getDecorView();
            decor.setAlpha(0f); decor.setTranslationY(dp(18));
            decor.animate().alpha(1f).translationY(0).setDuration(240)
                    .setInterpolator(new PathInterpolator(0.22f,1f,0.36f,1f)).start();
        }
    }
    private void askEditText(String title, String value, boolean number, final ValueListener listener) {
        LinearLayout box = dialogBox(title);
        final EditText input = dialogInput(title, value, number);
        box.addView(input);
        showDialog(box, "Confirm", new Action() {
            @Override public void run() { listener.onValue(input.getText().toString()); }
        });
    }
    private void styleModernSlider(SeekBar bar, int[] gradient) {
        GradientDrawable track = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT, gradient);
        track.setCornerRadius(dp(999));
        track.setSize(0, dp(12));
        bar.setProgressDrawable(track);
        GradientDrawable thumb = new GradientDrawable();
        thumb.setShape(GradientDrawable.OVAL);
        thumb.setColor(Color.WHITE);
        thumb.setStroke(dp(2), Color.argb(70, 0, 0, 0));
        thumb.setSize(dp(28), dp(28));
        bar.setThumb(thumb);
        bar.setThumbOffset(dp(14));
        bar.setSplitTrack(false);
        bar.setPadding(dp(16), dp(10), dp(16), dp(10));
        bar.setMinimumHeight(dp(48));
        bar.setLayoutParams(lpM(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 6));
    }

    private void showCustomColor() {
        LinearLayout box = dialogBox("Custom color");
        final float[] hsv = new float[3];
        Color.colorToHSV(prefs.getInt("customColor", Color.rgb(99, 102, 241)), hsv);
        // no forced saturation/brightness: every color is selectable;
        // ensureVisible() keeps the UI/logo readable for extreme picks
        final int[] chosen = {Color.HSVToColor(hsv)};

        final TextView preview = text("", 16, Color.WHITE, fontSemi);
        preview.setGravity(Gravity.CENTER);
        preview.setPadding(dp(20), dp(14), dp(20), dp(14));
        preview.setLayoutParams(lpM(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 14));
        box.addView(preview);

        // circular hue wheel (ring with selector dot, drag to pick)
        final View[] wheelHolder = new View[1];
        final SeekBar sat = new SeekBar(this);
        final SeekBar val = new SeekBar(this);
        final Runnable refresh = new Runnable() {
            @Override public void run() {
                chosen[0] = Color.HSVToColor(hsv);
                preview.setBackground(rounded(chosen[0], 999));
                preview.setTextColor(contrastOn(chosen[0]));
                preview.setText(String.format(Locale.US, "#%06X", chosen[0] & 0xFFFFFF));
                int full = Color.HSVToColor(new float[]{hsv[0], 1f, Math.max(hsv[2], 0.6f)});
                styleModernSlider(sat, new int[]{
                        Color.HSVToColor(new float[]{hsv[0], 0f, Math.max(hsv[2], 0.6f)}), full});
                styleModernSlider(val, new int[]{Color.BLACK,
                        Color.HSVToColor(new float[]{hsv[0], hsv[1], 1f})});
                if (wheelHolder[0] != null) wheelHolder[0].invalidate();
            }
        };
        View wheel = new View(this) {
            private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
            @Override protected void onDraw(Canvas canvas) {
                float w = getWidth(), h = getHeight(), cx = w / 2f, cy = h / 2f;
                float r = Math.min(w, h) / 2f - dp(22);
                int[] rainbow = new int[13];
                for (int i = 0; i <= 12; i++)
                    rainbow[i] = Color.HSVToColor(new float[]{i * 30f, 1f, 1f});
                ring.setStyle(Paint.Style.STROKE);
                ring.setStrokeWidth(dp(26));
                ring.setShader(new SweepGradient(cx, cy, rainbow, null));
                canvas.save();
                canvas.rotate(-90, cx, cy);
                canvas.drawCircle(cx, cy, r, ring);
                canvas.restore();
                ring.setShader(null);
                double a = Math.toRadians(hsv[0] - 90);
                float dx = cx + (float) Math.cos(a) * r;
                float dy = cy + (float) Math.sin(a) * r;
                dot.setStyle(Paint.Style.FILL);
                dot.setColor(Color.HSVToColor(new float[]{hsv[0], 1f, 1f}));
                canvas.drawCircle(dx, dy, dp(15), dot);
                dot.setStyle(Paint.Style.STROKE);
                dot.setStrokeWidth(dp(3));
                dot.setColor(Color.WHITE);
                canvas.drawCircle(dx, dy, dp(15), dot);
                // centre preview disc
                dot.setStyle(Paint.Style.FILL);
                dot.setColor(chosen[0]);
                canvas.drawCircle(cx, cy, r - dp(30), dot);
            }
            @Override public boolean onTouchEvent(MotionEvent e) {
                if (e.getAction() == MotionEvent.ACTION_DOWN
                        || e.getAction() == MotionEvent.ACTION_MOVE) {
                    double deg = Math.toDegrees(Math.atan2(
                            e.getY() - getHeight() / 2f, e.getX() - getWidth() / 2f)) + 90;
                    hsv[0] = (float) ((deg % 360 + 360) % 360);
                    refresh.run();
                    return true;
                }
                return super.onTouchEvent(e);
            }
        };
        wheelHolder[0] = wheel;
        LinearLayout wheelRow = new LinearLayout(this);
        wheelRow.setGravity(Gravity.CENTER);
        wheel.setLayoutParams(lp(dp(220), dp(220)));
        wheelRow.addView(wheel);
        box.addView(wheelRow);

        TextView satLabel = text("Saturation", 12, muted, fontSemi);
        satLabel.setPadding(dp(4), dp(8), 0, 0);
        box.addView(satLabel);
        sat.setMax(100); sat.setProgress((int) (hsv[1] * 100));
        box.addView(sat);
        TextView valLabel = text("Brightness", 12, muted, fontSemi);
        valLabel.setPadding(dp(4), 0, 0, 0);
        box.addView(valLabel);
        val.setMax(100); val.setProgress((int) (hsv[2] * 100));
        box.addView(val);
        SeekBar.OnSeekBarChangeListener listener = new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar sbar, int progress, boolean fromUser) {
                hsv[1] = sat.getProgress() / 100f;
                hsv[2] = val.getProgress() / 100f;
                refresh.run();
            }
            @Override public void onStartTrackingTouch(SeekBar sbar) {}
            @Override public void onStopTrackingTouch(SeekBar sbar) {}
        };
        sat.setOnSeekBarChangeListener(listener);
        val.setOnSeekBarChangeListener(listener);
        refresh.run();
        showDialog(box, "Confirm", new Action() {
            @Override public void run() {
                prefs.edit().putString("color", "Custom").putInt("customColor", chosen[0]).commit();
                applyTheme(); updateLauncherIcon(); invalidatePageCache(); showPage("settings");
            }
        });
    }
    private void shareApp() {
        try {
            java.io.File src = new java.io.File(getPackageCodePath());
            java.io.File dir = new java.io.File(getCacheDir(), "shared");
            if (!dir.exists()) dir.mkdirs();
            java.io.File dst = new java.io.File(dir, "Universal-Send.apk");
            java.io.InputStream in = new java.io.FileInputStream(src);
            java.io.OutputStream out = new java.io.FileOutputStream(dst);
            byte[] buf = new byte[65536]; int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            in.close(); out.close();
            android.net.Uri uri = android.net.Uri.parse(
                    "content://com.salmanalarafat.universalsend.apkprovider/Universal-Send.apk");
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("application/vnd.android.package-archive");
            intent.putExtra(Intent.EXTRA_STREAM, uri);
            intent.putExtra(Intent.EXTRA_TEXT, tr("Share Universal Send"));
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(intent, tr("Share Universal Send")));
        } catch (Exception e) { toast("No app found to share with."); }
    }

    // ---------------------------------------------------------- Apps (APK)
    private void buildApps() {
        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        TextView back = icon(IC_BACK, 26, ink);
        back.setLayoutParams(lp(dp(44), dp(44)));
        back.setGravity(Gravity.CENTER);
        pressable(back);
        back.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { onBackPressed(); }
        });
        head.addView(back);
        TextView title = text("Apps (APK)", 19, ink, fontSemi);
        title.setLayoutParams(lp(0, ViewGroup.LayoutParams.WRAP_CONTENT));
        ((LinearLayout.LayoutParams) title.getLayoutParams()).weight = 1f;
        head.addView(title);
        final TextView dots = icon(IC_DOTS, 25, ink);
        dots.setPadding(dp(10), dp(8), dp(2), dp(8));
        pressable(dots);
        head.addView(dots);
        contentBox.addView(head);

        LinearLayout searchBox = new LinearLayout(this);
        searchBox.setOrientation(LinearLayout.HORIZONTAL);
        searchBox.setGravity(Gravity.CENTER_VERTICAL);
        searchBox.setBackground(rounded(card, 14));
        searchBox.setPadding(dp(14), dp(4), dp(14), dp(4));
        searchBox.setLayoutParams(lpM(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 8, 0, 12));
        searchBox.addView(icon(IC_SEARCH, 22, muted));
        final EditText search = new EditText(this);
        search.setHint(tr("Search apps"));
        search.setHintTextColor(muted);
        search.setTextColor(ink);
        search.setTypeface(fontReg);
        search.setTextSize(15);
        search.setBackgroundColor(Color.TRANSPARENT);
        search.setPadding(dp(12), dp(12), 0, dp(12));
        search.setLayoutParams(lp(0, ViewGroup.LayoutParams.WRAP_CONTENT));
        ((LinearLayout.LayoutParams) search.getLayoutParams()).weight = 1f;
        searchBox.addView(search);
        contentBox.addView(searchBox);

        LinearLayout meta = new LinearLayout(this);
        meta.setOrientation(LinearLayout.HORIZONTAL);
        meta.setGravity(Gravity.CENTER_VERTICAL);
        final TextView count = text("Loading apps…", 13, muted, fontReg);
        count.setLayoutParams(lp(0, ViewGroup.LayoutParams.WRAP_CONTENT));
        ((LinearLayout.LayoutParams) count.getLayoutParams()).weight = 1f;
        meta.addView(count);
        meta.addView(text("Select Multiple Apps", 13, ink, fontReg));
        View multiToggle = toggleView(appsMulti, null, new ToggleListener() {
            @Override public void onToggle(boolean v) {
                appsMulti = v;
                if (!v) selectedApps.clear();
                showPage("apps");
            }
        });
        LinearLayout toggleWrap = new LinearLayout(this);
        toggleWrap.setPadding(dp(12), 0, 0, 0);
        toggleWrap.addView(multiToggle);
        meta.addView(toggleWrap);
        contentBox.addView(meta);

        final LinearLayout listBox = new LinearLayout(this);
        listBox.setOrientation(LinearLayout.VERTICAL);
        listBox.setPadding(0, dp(12), 0, 0);
        contentBox.addView(listBox);

        final View[] doneBtn = new View[1];
        final Runnable render = new Runnable() {
            @Override public void run() {
                String q = search.getText().toString().trim().toLowerCase(Locale.US);
                listBox.removeAllViews();
                int shown = 0;
                for (final AppItem app : allApps) {
                    if (appsExcludeSystem && app.system) continue;
                    if (appsExcludeNonLaunch && !app.launchable) continue;
                    if (q.length() > 0 && !app.name.toLowerCase(Locale.US).contains(q)
                            && !app.pkg.toLowerCase(Locale.US).contains(q)) continue;
                    shown++;
                    LinearLayout row = new LinearLayout(MainActivity.this);
                    row.setOrientation(LinearLayout.HORIZONTAL);
                    row.setGravity(Gravity.CENTER_VERTICAL);
                    boolean selected = selectedApps.contains(app.pkg);
                    row.setBackground(rounded(selected ? cardHi : surface, 16));
                    row.setPadding(dp(12), dp(10), dp(12), dp(10));
                    row.setMinimumHeight(dp(76));
                    row.setLayoutParams(lpM(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 8));
                    ImageView iv = new ImageView(MainActivity.this);
                    iv.setImageDrawable(app.icon);
                    iv.setLayoutParams(lp(dp(46), dp(46)));
                    row.addView(iv);
                    LinearLayout texts = new LinearLayout(MainActivity.this);
                    texts.setOrientation(LinearLayout.VERTICAL);
                    texts.setPadding(dp(14), 0, 0, 0);
                    texts.setLayoutParams(lp(0, ViewGroup.LayoutParams.WRAP_CONTENT));
                    ((LinearLayout.LayoutParams) texts.getLayoutParams()).weight = 1f;
                    texts.addView(text(app.name, 15, ink, fontSemi));
                    texts.addView(text(humanSize(app.size) + "  •  v" + app.version, 12, muted, fontReg));
                    texts.addView(text(app.pkg, 11, muted, fontReg));
                    row.addView(texts);
                    if (appsMulti) {
                        CheckBox cb = new CheckBox(MainActivity.this);
                        cb.setChecked(selected);
                        cb.setButtonTintList(android.content.res.ColorStateList.valueOf(accentSoft));
                        cb.setClickable(false);
                        row.addView(cb);
                    }
                    pressable(row);
                    row.setOnClickListener(new View.OnClickListener() {
                        @Override public void onClick(View v) {
                            if (appsMulti) {
                                if (selectedApps.contains(app.pkg)) selectedApps.remove(app.pkg);
                                else selectedApps.add(app.pkg);
                                run();
                                updateAppsDone(doneBtn[0]);
                            } else {
                                pendingFiles.clear();
                                pendingFiles.add(app.apk);
                                toast(app.name + " APK ready. Tap a device to send it.");
                                showPage("send");
                                animatePickerReturn();
                            }
                        }
                    });
                    listBox.addView(row);
                }
                count.setText(shown + " Apps");
            }
        };
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { render.run(); }
            @Override public void afterTextChanged(Editable s) {}
        });
        dots.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                LinearLayout box = dialogBox(null);
                box.setPadding(dp(18), dp(14), dp(18), dp(14));
                box.addView(checkRow("Exclude system apps", appsExcludeSystem, new ToggleListener() {
                    @Override public void onToggle(boolean val) { appsExcludeSystem = val; render.run(); }
                }));
                box.addView(checkRow("Exclude non-launchable apps", appsExcludeNonLaunch, new ToggleListener() {
                    @Override public void onToggle(boolean val) { appsExcludeNonLaunch = val; render.run(); }
                }));
                showDialog(box, "Done", null);
            }
        });

        if (appsMulti) {
            LinearLayout doneRow = new LinearLayout(this);
            doneRow.setGravity(Gravity.CENTER);
            doneRow.setPadding(0, dp(16), 0, 0);
            View done = primaryButton("Add selected apps", new Action() {
                @Override public void run() {
                    pendingFiles.clear();
                    for (AppItem app : allApps) if (selectedApps.contains(app.pkg)) pendingFiles.add(app.apk);
                    if (pendingFiles.isEmpty()) { toast("Select at least one app first."); return; }
                    toast(pendingFiles.size() + " app APK(s) ready. Tap a device to send.");
                    showPage("send");
                    animatePickerReturn();
                }
            });
            doneBtn[0] = done;
            doneRow.addView(done);
            contentBox.addView(doneRow);
            updateAppsDone(done);
        }

        if (allApps.isEmpty()) {
            pool.execute(new Runnable() {
                @Override public void run() {
                    loadApps();
                    ui.post(new Runnable() {
                        @Override public void run() { if ("apps".equals(page)) render.run(); }
                    });
                }
            });
        } else render.run();
    }
    private void updateAppsDone(View done) {
        if (done instanceof TextView) {
            ((TextView) done).setText(selectedApps.isEmpty()
                    ? "Add selected apps" : "Add " + selectedApps.size() + " selected app(s)");
        }
    }
    private void loadApps() {
        try {
            PackageManager pm = getPackageManager();
            List<PackageInfo> packages = pm.getInstalledPackages(0);
            List<AppItem> items = new ArrayList<AppItem>();
            for (PackageInfo pi : packages) {
                try {
                    ApplicationInfo ai = pi.applicationInfo;
                    if (ai == null || ai.sourceDir == null) continue;
                    AppItem item = new AppItem();
                    CharSequence label = pm.getApplicationLabel(ai);
                    item.name = label == null ? pi.packageName : label.toString();
                    item.pkg = pi.packageName;
                    item.version = pi.versionName == null ? "1.0" : pi.versionName;
                    item.apk = new File(ai.sourceDir);
                    item.size = item.apk.length();
                    item.icon = pm.getApplicationIcon(ai);
                    item.system = (ai.flags & ApplicationInfo.FLAG_SYSTEM) != 0;
                    item.launchable = pm.getLaunchIntentForPackage(pi.packageName) != null;
                    items.add(item);
                } catch (Exception ignored) {}
            }
            Collections.sort(items, new java.util.Comparator<AppItem>() {
                @Override public int compare(AppItem a, AppItem b) {
                    return a.name.compareToIgnoreCase(b.name);
                }
            });
            allApps = items;
        } catch (Exception e) { Log.w(TAG, "loadApps", e); }
    }

    // ---------------------------------------------------------- History / Favorites
    private void buildHistory() {
        pageHeader("History", "receive");
        String history = prefs.getString("history", "");
        if (history.trim().length() == 0) {
            TextView empty = text("No transfers yet.\nSent and received files will appear here.", 14, muted, fontReg);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0, dp(60), 0, 0);
            contentBox.addView(empty);
        } else {
            for (String line : history.split("\n")) {
                if (line.trim().length() == 0) continue;
                LinearLayout row = cardBox(surface, 16);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                TextView i = icon(line.contains("Received") ? IC_DOWNLOAD : IC_UPLOAD, 22, accentSoft);
                i.setPadding(0, 0, dp(14), 0);
                row.addView(i);
                row.addView(text(line, 13, ink, fontReg));
                contentBox.addView(row);
            }
            LinearLayout clearRow = new LinearLayout(this);
            clearRow.setGravity(Gravity.CENTER);
            clearRow.setPadding(0, dp(10), 0, 0);
            clearRow.addView(outlineButton(IC_DELETE, "Clear history", new Action() {
                @Override public void run() {
                    prefs.edit().remove("history").commit();
                    showPage("history");
                }
            }));
            contentBox.addView(clearRow);
        }
    }

    private void buildFavorites() {
        pageHeader("Favorites", "send");
        Set<String> favs = prefs.getStringSet("favorites", new HashSet<String>());
        if (favs.isEmpty()) {
            TextView empty = text("No favorite devices yet.\nOpen a device's details and tap Favorite to add it here. Favorites are discovered automatically and can use Quick Save.", 14, muted, fontReg);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(16), dp(50), dp(16), 0);
            contentBox.addView(empty);
            return;
        }
        for (final String key : favs) {
            String name = prefs.getString("favName_" + key, key);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setBackground(rounded(card, 18));
            row.setPadding(dp(16), dp(14), dp(8), dp(14));
            row.setLayoutParams(lpM(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 10));
            TextView heart = icon(IC_HEART, 26, accentSoft);
            heart.setPadding(0, 0, dp(14), 0);
            row.addView(heart);
            LinearLayout texts = new LinearLayout(this);
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.setLayoutParams(lp(0, ViewGroup.LayoutParams.WRAP_CONTENT));
            ((LinearLayout.LayoutParams) texts.getLayoutParams()).weight = 1f;
            texts.addView(text(name, 15, ink, fontSemi));
            texts.addView(text(key, 12, muted, fontReg));
            row.addView(texts);
            TextView del = icon(IC_DELETE, 22, muted);
            del.setPadding(dp(10), dp(8), dp(10), dp(8));
            pressable(del);
            del.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    Set<String> next = new HashSet<String>(prefs.getStringSet("favorites", new HashSet<String>()));
                    next.remove(key);
                    prefs.edit().putStringSet("favorites", next).commit();
                    showPage("favorites");
                }
            });
            row.addView(del);
            pressable(row);
            row.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    String[] parts = key.split(":");
                    if (parts.length != 2) return;
                    final String ip = parts[0];
                    final int p = Integer.parseInt(parts[1]);
                    toast("Contacting " + ip + "…");
                    pool.execute(new Runnable() {
                        @Override public void run() {
                            Device d = probeDevice(ip, p);
                            if (d == null) toast("Favorite device is not reachable on this Wi-Fi network.");
                            else ui.post(new Runnable() {
                                @Override public void run() { showPage("send"); }
                            });
                        }
                    });
                }
            });
            contentBox.addView(row);
        }
    }

    // ---------------------------------------------------------- About / credits
    private void buildAbout() {
        pageHeader("About Universal Send", "settings");
        LinearLayout center = new LinearLayout(this);
        center.setOrientation(LinearLayout.VERTICAL);
        center.setGravity(Gravity.CENTER_HORIZONTAL);
        center.addView(logoView(140, true));
        TextView name = text("Universal Send", 26, ink, fontBold);
        name.setGravity(Gravity.CENTER);
        name.setPadding(0, dp(18), 0, 0);
        center.addView(name);
        TextView copy = text("© 2026 Salman Al Arafat", 13, muted, fontReg);
        copy.setGravity(Gravity.CENTER);
        copy.setPadding(0, dp(5), 0, 0);
        center.addView(copy);
        TextView ver = text("Version " + VERSION, 12, muted, fontReg);
        ver.setGravity(Gravity.CENTER);
        ver.setPadding(0, dp(3), 0, 0);
        center.addView(ver);
        contentBox.addView(center);

        TextView desc = text("Universal Send is a free, open-source app for securely sharing files and messages with nearby devices over your local network, without internet.", 14, ink, fontReg);
        contentBox.addView(desc);
        desc = text("It speaks the LocalSend protocol, so it works with LocalSend apps on Android, iOS, macOS, Windows and Linux, and with any browser through the send/receive link.", 14, ink, fontReg);
        desc.setPadding(0, dp(22), 0, 0);
        contentBox.addView(desc);

        LinearLayout social = new LinearLayout(this);
        social.setOrientation(LinearLayout.HORIZONTAL);
        social.setGravity(Gravity.CENTER);
        social.setPadding(0, dp(20), 0, dp(4));
        social.addView(socialButton("Facebook", "https://facebook.com/salman.al.arafat"));
        View sp = new View(this); sp.setLayoutParams(lp(dp(8), 1)); social.addView(sp);
        social.addView(socialButton("Instagram", "https://instagram.com/salman_al_arafat"));
        View sp2 = new View(this); sp2.setLayoutParams(lp(dp(8), 1)); social.addView(sp2);
        social.addView(socialButton("GitHub", "https://github.com/Salman-Al-Arafat"));
        contentBox.addView(social);

        contentBox.addView(sectionLabel("Author"));
        contentBox.addView(text("Salman Al Arafat — developer of Universal Send.", 14, ink, fontReg));

        contentBox.addView(sectionLabel("Credits"));
        contentBox.addView(text("Built on the LocalSend protocol by Tien Do Nam (@Tienisto) and contributors. Full credit for the protocol and original app goes to them.", 14, ink, fontReg));
        contentBox.addView(text("Material Icons by Google (Apache License 2.0). Inter typeface (SIL Open Font License 1.1).", 14, ink, fontReg));
        contentBox.addView(text("Universal Send is independent and not affiliated with or endorsed by the LocalSend project.", 14, ink, fontReg));

        contentBox.addView(sectionLabel("Links"));
        contentBox.addView(linkRow("Universal Send on GitHub", new Action() {
            @Override public void run() { openUrl("https://github.com/Salman-Al-Arafat/Universal-Send"); }
        }));
        contentBox.addView(linkRow("GitHub profile", new Action() {
            @Override public void run() { openUrl("https://github.com/Salman-Al-Arafat"); }
        }));
        contentBox.addView(linkRow("LocalSend source code (GitHub)", new Action() {
            @Override public void run() { openUrl("https://github.com/localsend/localsend"); }
        }));
        contentBox.addView(linkRow("Apache License 2.0", new Action() {
            @Override public void run() { openUrl("https://www.apache.org/licenses/LICENSE-2.0"); }
        }));
        contentBox.addView(linkRow("License Notices", new Action() {
            @Override public void run() { showPage("license"); }
        }));
        contentBox.addView(linkRow("Changelog", new Action() {
            @Override public void run() { showPage("changelog"); }
        }));
        contentBox.addView(linkRow("Debugging", new Action() {
            @Override public void run() { showPage("debugging"); }
        }));
    }
    private View socialButton(String label, final String url) {
        TextView b = text(label, 14, ink, fontSemi);
        b.setBackground(rounded(card, 999));
        b.setPadding(dp(18), dp(11), dp(18), dp(11));
        pressable(b);
        b.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { openUrl(url); }
        });
        return b;
    }
    private View linkRow(String label, final Action action) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(2), dp(8), dp(2), dp(8));
        row.setMinimumHeight(dp(52));
        TextView t = text(label, 14, ink, fontReg);
        t.setLayoutParams(lp(0, ViewGroup.LayoutParams.WRAP_CONTENT));
        ((LinearLayout.LayoutParams) t.getLayoutParams()).weight = 1f;
        row.addView(t);
        row.addView(icon(IC_OPEN, 19, muted));
        pressable(row);
        row.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { action.run(); }
        });
        return row;
    }

    private void buildDebugging() {
        pageHeader("Debugging", "about");
        contentBox.addView(debugRow("Debug Mode", "false"));
        contentBox.addView(debugRow("Portable Mode", "false"));
        contentBox.addView(debugRow("Server", serverUp ? "Running on port " + port : "Stopped"));
        contentBox.addView(debugRow("Device name", alias));
        contentBox.addView(debugRow("Android", Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")"));
        contentBox.addView(debugRow("Device", (Build.BRAND == null ? "" : Build.BRAND + " ") + (Build.MODEL == null ? "" : Build.MODEL)));
        contentBox.addView(debugRow("Fingerprint", fingerprint));
        contentBox.addView(sectionLabel("More"));
        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        row1.addView(debugButton("Security", new Action() {
            @Override public void run() { showPage("verify"); }
        }));
        row1.addView(debugButton("Discovery", new Action() {
            @Override public void run() { announceBurst(); toast("Discovery announcement sent"); }
        }));
        row1.addView(debugButton("HTTP Logs", new Action() {
            @Override public void run() {
                LinearLayout box = dialogBox("HTTP Logs");
                String logs;
                synchronized (activityLog) { logs = activityLog.toString(); }
                TextView t = text(logs.length() == 0 ? "No logs yet." : logs, 12, muted, fontReg);
                t.setTextIsSelectable(true);
                ScrollView sv = new ScrollView(MainActivity.this);
                sv.addView(t);
                sv.setLayoutParams(lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(360)));
                box.addView(sv);
                showDialog(box, "OK", null);
            }
        }));
        contentBox.addView(row1);
        LinearLayout row2 = new LinearLayout(this);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        row2.setPadding(0, dp(12), 0, 0);
        row2.addView(debugButton("Clear settings", new Action() {
            @Override public void run() {
                LinearLayout box = dialogBox("Clear settings?");
                box.addView(text("All Universal Send settings, favorites and history on this device will be removed. Received files are not deleted.", 14, ink, fontReg));
                showDialog(box, "Clear", new Action() {
                    @Override public void run() {
                        String fp = fingerprint;
                        prefs.edit().clear().putString("fingerprint", fp).commit();
                        alias = randomAlias();
                        prefs.edit().putString("alias", alias).putBoolean("customName", false).commit();
                        port = 53317;
                        applyTheme(); invalidatePageCache();
                        restartServices();
                        toast("Settings cleared");
                        showPage("settings");
                    }
                });
            }
        }));
        contentBox.addView(row2);
    }
    private View debugRow(String label, String value) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(2), dp(10), dp(2), dp(2));
        box.addView(text(label, 14, ink, fontSemi));
        TextView v = text(value, 13, muted, fontReg);
        v.setTextIsSelectable(true);
        box.addView(v);
        return box;
    }
    private View debugButton(String label, final Action action) {
        TextView b = text(label, 13, onAccent, fontSemi);
        b.setGravity(Gravity.CENTER);
        b.setBackground(rounded(accentSoft, 999));
        b.setPadding(dp(18), dp(11), dp(18), dp(11));
        b.setLayoutParams(lpM(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 10, 0));
        pressable(b);
        b.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { action.run(); }
        });
        return b;
    }

    private void buildChangelog() {
        pageHeader("Changelog", "about");
        LinearLayout cardView = cardBox(card, 18);
        cardView.addView(text(VERSION, 16, ink, fontSemi));
        cardView.addView(text("2026", 12, muted, fontReg));
        cardView.addView(text("\n✦  " + tr("What's new") + "\n•  " + tr("Sending and receiving use the Material animation style, with only the thin orbit ring carrying the Liquid Glass light effect. GitHub profile and repository links added to About. Universal Send now appears in the Android share sheet: share photos and files from Gallery or any app and they load straight into Send. Several web links can be active at once and are remembered, with Liquid Glass, Send/Receive by link with QR, and full LocalSend compatibility.")
                + "\n\n✦  " + tr("Features")
                + "\n•  " + tr("Send files, media, folders, text, clipboard content and app APKs.")
                + "\n•  " + tr("Group sharing to several devices at once.")
                + "\n•  " + tr("Send/Receive by link from any browser on the same Wi-Fi.")
                + "\n•  " + tr("Favorites, manual adding, verification, Quick Save and PIN protection.")
                + "\n•  " + tr("Theme, color and custom accent options.")
                + "\n\n" + tr("Compatibility") + "\n•  " + tr("Speaks LocalSend protocol v2 and works with LocalSend apps on other platforms."), 13, ink, fontReg));
        contentBox.addView(cardView);
    }

    private void buildTextPage(String title, String body) {
        pageHeader(title, "about");
        TextView t = text(body, 14, ink, fontReg);
        t.setTextIsSelectable(true);
        contentBox.addView(t);
    }
    private String privacyText() {
        return tr("Universal Send does not collect, store or share your personal data.") + "\n\n•  "
                + tr("No account, analytics or advertising.") + "\n•  "
                + tr("Files travel directly between devices on your local network and are not uploaded to a developer server.") + "\n•  "
                + tr("Your device name, settings, favorites and history stay only on this device. Remove them with Clear settings in Debugging.") + "\n•  "
                + tr("Anyone on the same Wi-Fi with the send/receive link can send or receive files. Use a PIN and turn off Quick Save on untrusted networks.") + "\n\n"
                + tr("Developer: Salman Al Arafat.");
    }
    private String licenseText() {
        return "Universal Send\n" + tr("Copyright © 2026 Salman Al Arafat. Free and open source.") + "\n\n"
                + tr("Implements LocalSend protocol v2. LocalSend is copyright Tien Do Nam (@Tienisto) and contributors, Apache License 2.0.") + "\n\n"
                + tr("Material Icons copyright Google LLC, Apache License 2.0. Inter copyright its authors, SIL Open Font License 1.1.") + "\n\n"
                + tr("Not affiliated with or endorsed by LocalSend or Google.");
    }


    // ---------------------------------------------------------- save folder
    private String saveFolderLabel() {
        String uri = prefs.getString("saveFolderUri", null);
        if (uri == null || uri.length() == 0) return "Download/UniversalSend";
        String name = prefs.getString("saveFolderName", null);
        return name == null || name.length() == 0 ? "your chosen folder" : name;
    }
    private String saveFolderShortLabel() {
        String uri = prefs.getString("saveFolderUri", null);
        if (uri == null || uri.length() == 0) return "(Downloads)";
        String name = prefs.getString("saveFolderName", null);
        return name == null || name.length() == 0 ? "Chosen folder" : name;
    }
    private String treeDisplayName(Uri tree) {
        Cursor c = null;
        try {
            String docId = DocumentsContract.getTreeDocumentId(tree);
            Uri docUri = DocumentsContract.buildDocumentUriUsingTree(tree, docId);
            c = getContentResolver().query(docUri,
                    new String[]{DocumentsContract.Document.COLUMN_DISPLAY_NAME}, null, null, null);
            if (c != null && c.moveToFirst()) {
                String n = c.getString(0);
                if (n != null && n.length() > 0) return n;
            }
        } catch (Exception ignored) {
        } finally { if (c != null) c.close(); }
        String seg = tree.getLastPathSegment();
        if (seg != null) {
            int slash = Math.max(seg.lastIndexOf('/'), seg.lastIndexOf(':'));
            if (slash >= 0 && slash + 1 < seg.length()) return seg.substring(slash + 1);
            if (seg.length() > 0) return seg;
        }
        return "Chosen folder";
    }
    private void showSaveFolderDialog() {
        final AlertDialog[] holder = new AlertDialog[1];
        LinearLayout box = dialogBox("Save to folder");
        box.addView(text("Current: " + saveFolderLabel()
                + "\n\nChoose a folder and received files will be saved there. "
                + "If that folder becomes unavailable, Universal Send falls back to Download/UniversalSend. "
                + "A chosen folder takes priority over \"Save media to gallery\".", 13, muted, fontReg));
        if (prefs.getString("saveFolderUri", null) != null) {
            LinearLayout resetRow = new LinearLayout(this);
            resetRow.setGravity(Gravity.CENTER);
            resetRow.setPadding(0, dp(16), 0, 0);
            resetRow.addView(outlineButton(IC_FOLDER, "Use Downloads instead", new Action() {
                @Override public void run() {
                    prefs.edit().remove("saveFolderUri").remove("saveFolderName").commit();
                    if (holder[0] != null) holder[0].dismiss();
                    toast("Received files will be saved to Download/UniversalSend.");
                    showPage("settings");
                }
            }));
            box.addView(resetRow);
        }
        holder[0] = showDialog(box, "Choose folder", new Action() {
            @Override public void run() {
                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                        | Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                        | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
                try { startActivityForResult(intent, REQ_SAVE_FOLDER); }
                catch (Exception e) { toast("No folder picker found on this device."); }
            }
        });
    }

    // ---------------------------------------------------------- selection preview
    private String uriDisplayName(Uri uri) {
        Cursor c = null;
        try {
            c = getContentResolver().query(uri, null, null, null, null);
            if (c != null && c.moveToFirst()) {
                int i = c.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (i >= 0 && c.getString(i) != null) return c.getString(i);
            }
        } catch (Exception ignored) {
        } finally { if (c != null) c.close(); }
        String seg = uri.getLastPathSegment();
        return seg == null || seg.length() == 0 ? "file" : new File(seg).getName();
    }
    private long uriSize(Uri uri) {
        Cursor c = null;
        try {
            c = getContentResolver().query(uri, null, null, null, null);
            if (c != null && c.moveToFirst()) {
                int i = c.getColumnIndex(OpenableColumns.SIZE);
                if (i >= 0 && !c.isNull(i)) return c.getLong(i);
            }
        } catch (Exception ignored) {
        } finally { if (c != null) c.close(); }
        return -1;
    }
    private Bitmap imageThumbnail(Uri uri) {
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                return getContentResolver().loadThumbnail(uri, new Size(dp(96), dp(96)), null);
            }
        } catch (Exception ignored) {}
        InputStream in = null;
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            in = getContentResolver().openInputStream(uri);
            if (in == null) return null;
            BitmapFactory.decodeStream(in, null, bounds);
            in.close(); in = null;
            int sample = 1;
            while (bounds.outWidth / (sample * 2) >= 96 && bounds.outHeight / (sample * 2) >= 96) sample *= 2;
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            in = getContentResolver().openInputStream(uri);
            return in == null ? null : BitmapFactory.decodeStream(in, null, opts);
        } catch (Exception ignored) {
            return null;
        } finally { if (in != null) try { in.close(); } catch (Exception ignored) {} }
    }
    private String selectionSignature() {
        StringBuilder sb = new StringBuilder();
        for (Uri u : pendingUris) sb.append('u').append(u).append(';');
        for (File f : pendingFiles) sb.append('f').append(f.getAbsolutePath()).append(';');
        if (pendingText != null) sb.append('t').append(pendingText.hashCode());
        return sb.toString();
    }

    /** Update only the selection area of the Send tab (no page rebuild).
     *  Glitch fix: previously every update tore down and rebuilt the whole
     *  preview card and re-ran a whole-card alpha/scale animation, and
     *  thumbnails popped in abruptly — that read as flicker. Now an
     *  unchanged selection is left completely untouched, existing cells
     *  are never re-animated, and only newly added cells animate in. */
    private void updateSelectionUI() {
        if (selectionLabel != null) selectionLabel.setText(selectionSummary());
        if (webSendRow != null) webSendRow.setVisibility(selectionCount() > 0 ? View.VISIBLE : View.GONE);
        if (selectionCount() == 0 && webShareActive) { webShareActive = false; updateWebSendPill(); }
        if (previewHost == null) return;
        String sig = selectionSignature();
        if (sig.equals(previewSignature) && previewHost.getChildCount() > 0) {
            updateGroupButton();
            return;
        }
        previewSignature = sig;
        if (selectionCount() == 0) seenPreviewKeys.clear();
        previewHost.removeAllViews();
        if (selectionCount() > 0) previewHost.addView(buildSelectionPreview());
        updateGroupButton();
    }

    /** Entrance animation for a preview cell, only the first time its
     *  item appears; re-renders of an existing item stay perfectly still. */
    private void animatePreviewCell(View cell, String key) {
        if (!animationsOn() || seenPreviewKeys.contains(key)) return;
        seenPreviewKeys.add(key);
        int delay = Math.min(180, seenPreviewKeys.size() * 28);
        cell.setAlpha(0f);
        cell.setTranslationY(dp(10));
        cell.setScaleX(0.92f); cell.setScaleY(0.92f);
        cell.animate().alpha(1f).translationY(0).scaleX(1f).scaleY(1f)
                .setStartDelay(delay).setDuration(300)
                .setInterpolator(new OvershootInterpolator(1.25f)).start();
    }

    private View thumbCell(View thumb, long sizeBytes, String key, final Action onRemove) {
        LinearLayout cell = new LinearLayout(this);
        cell.setOrientation(LinearLayout.VERTICAL);
        cell.setGravity(Gravity.CENTER_HORIZONTAL);
        LinearLayout.LayoutParams cp = lp(0, ViewGroup.LayoutParams.WRAP_CONTENT);
        cp.weight = 1f;
        cell.setLayoutParams(cp);
        cell.setPadding(dp(4), dp(4), dp(4), dp(4));
        FrameLayout box = new FrameLayout(this);
        box.setLayoutParams(lp(dp(58), dp(58)));
        box.setBackground(rounded(cardHi, 14));
        if (thumb != null) {
            thumb.setLayoutParams(new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            box.addView(thumb);
        }
        TextView x = icon(IC_CLOSE, 13, ink);
        x.setGravity(Gravity.CENTER);
        x.setBackground(rounded(surface, 999));
        FrameLayout.LayoutParams xp = new FrameLayout.LayoutParams(dp(20), dp(20), Gravity.TOP | Gravity.END);
        xp.setMargins(0, dp(2), dp(2), 0);
        x.setLayoutParams(xp);
        pressable(x);
        x.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { onRemove.run(); }
        });
        box.addView(x);
        cell.addView(box);
        TextView size = text(sizeBytes >= 0 ? humanSize(sizeBytes) : "", 10, muted, fontReg);
        size.setGravity(Gravity.CENTER);
        size.setSingleLine(true);
        size.setPadding(0, dp(4), 0, 0);
        cell.addView(size);
        animatePreviewCell(cell, key);
        return cell;
    }

    private View buildSelectionPreview() {
        LinearLayout cardView = cardBox(card, 18);
        cardView.setPadding(dp(14), dp(12), dp(14), dp(10));
        // collect cells first so the header can show count + total size
        List<View> cells = new ArrayList<View>();
        long total = 0;
        final int cap = 40;
        for (final Uri uri : new ArrayList<Uri>(pendingUris)) {
            if (cells.size() >= cap) break;
            String name = uriDisplayName(uri);
            String mime = null;
            try { mime = getContentResolver().getType(uri); } catch (Exception ignored) {}
            long sz = uriSize(uri);
            if (sz > 0) total += sz;
            View thumb;
            if (mime != null && mime.startsWith("image/")) {
                final ImageView iv = new ImageView(this);
                iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                iv.setBackground(rounded(cardHi, 14));
                iv.setClipToOutline(true);
                iv.setOutlineProvider(new ViewOutlineProvider() {
                    @Override public void getOutline(View view, Outline outline) {
                        outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dp(14));
                    }
                });
                final String key = uri.toString();
                iv.setTag(key);
                Bitmap cached = thumbCache.get(key);
                if (cached != null) iv.setImageBitmap(cached);
                else {
                    // decode off the UI thread; placeholder shows instantly
                    iv.setImageDrawable(null);
                    pool.execute(new Runnable() {
                        @Override public void run() {
                            final Bitmap bmp = imageThumbnail(uri);
                            if (bmp == null) return;
                            synchronized (thumbCache) {
                                thumbCache.put(key, bmp);
                                while (thumbCache.size() > 80) {
                                    java.util.Iterator<String> it = thumbCache.keySet().iterator();
                                    if (!it.hasNext()) break;
                                    it.next(); it.remove(); // evict eldest only
                                }
                            }
                            ui.post(new Runnable() {
                                @Override public void run() {
                                    if (!key.equals(iv.getTag())) return;
                                    iv.setImageBitmap(bmp);
                                    if (animationsOn() && iv.isAttachedToWindow()) {
                                        iv.setAlpha(0f);
                                        iv.animate().alpha(1f).setDuration(200)
                                                .setInterpolator(new PathInterpolator(0.22f,1f,0.36f,1f)).start();
                                    }
                                }
                            });
                        }
                    });
                }
                thumb = iv;
            } else {
                String glyph = IC_FILE;
                if (mime != null && mime.startsWith("video/")) glyph = IC_PLAY;
                else if (mime != null && mime.startsWith("audio/")) glyph = IC_MEDIA;
                else if (isText(mime, name)) glyph = IC_TEXT;
                TextView gi = icon(glyph, 26, ink);
                gi.setGravity(Gravity.CENTER);
                thumb = gi;
            }
            cells.add(thumbCell(thumb, sz, "u" + uri, new Action() {
                @Override public void run() { pendingUris.remove(uri); seenPreviewKeys.remove("u" + uri); updateSelectionUI(); }
            }));
        }
        for (final File file : new ArrayList<File>(pendingFiles)) {
            if (cells.size() >= cap) break;
            total += file.length();
            Drawable appIcon = null;
            for (AppItem app : allApps) {
                if (app.apk != null && app.apk.getAbsolutePath().equals(file.getAbsolutePath())) {
                    appIcon = app.icon; break;
                }
            }
            View thumb;
            if (appIcon != null) {
                ImageView iv = new ImageView(this);
                iv.setImageDrawable(appIcon);
                iv.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
                iv.setPadding(dp(8), dp(8), dp(8), dp(8));
                thumb = iv;
            } else {
                TextView gi = icon(IC_APPS, 26, ink);
                gi.setGravity(Gravity.CENTER);
                thumb = gi;
            }
            cells.add(thumbCell(thumb, file.length(), "f" + file.getAbsolutePath(), new Action() {
                @Override public void run() {
                    pendingFiles.remove(file);
                    for (AppItem app : allApps) {
                        if (app.apk != null && app.apk.getAbsolutePath().equals(file.getAbsolutePath())) {
                            selectedApps.remove(app.pkg);
                        }
                    }
                    updateSelectionUI();
                }
            }));
        }
        if (pendingText != null && cells.size() < cap) {
            long sz = pendingText.getBytes(UTF8).length;
            total += sz;
            TextView gi = icon(IC_TEXT, 26, ink);
            gi.setGravity(Gravity.CENTER);
            cells.add(thumbCell(gi, sz, "text", new Action() {
                @Override public void run() { pendingText = null; seenPreviewKeys.remove("text"); updateSelectionUI(); }
            }));
        }

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setPadding(dp(4), 0, 0, dp(6));
        TextView title = text("Preview  \u2022  " + selectionCount() + " item(s)"
                + (total > 0 ? "  \u2022  " + humanSize(total) : ""), 13, ink, fontSemi);
        title.setLayoutParams(lp(0, ViewGroup.LayoutParams.WRAP_CONTENT));
        ((LinearLayout.LayoutParams) title.getLayoutParams()).weight = 1f;
        head.addView(title);
        TextView clearAll = text("Clear all", 13, muted, fontSemi);
        clearAll.setPadding(dp(12), dp(8), dp(4), dp(8));
        pressable(clearAll);
        clearAll.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                pendingUris.clear(); pendingFiles.clear(); pendingText = null; selectedApps.clear();
                updateSelectionUI();
            }
        });
        head.addView(clearAll);
        cardView.addView(head);

        int cols = 4;
        for (int i = 0; i < cells.size(); i += cols) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = 0; c < cols; c++) {
                if (i + c < cells.size()) row.addView(cells.get(i + c));
                else {
                    View spacer = new View(this);
                    LinearLayout.LayoutParams sp = lp(0, 1); sp.weight = 1f;
                    spacer.setLayoutParams(sp);
                    row.addView(spacer);
                }
            }
            cardView.addView(row);
        }
        if (selectionCount() > cells.size()) {
            TextView more = text("+ " + (selectionCount() - cells.size()) + " more item(s)",
                    12, muted, fontReg);
            more.setGravity(Gravity.CENTER);
            more.setPadding(0, dp(4), 0, dp(2));
            cardView.addView(more);
        }
        return cardView;
    }


    // ---------------------------------------------------------- sending animation
    /** Full-screen sending overlay (like LocalSend's progress page, plus a
     *  unique touch): the paper plane flies around a dashed orbit ring,
     *  leaving a progress arc behind it, with live %, speed and size. */

    // Cancel cross choreography: the cross enters along the orbit from
    // behind the plane (the side the transfer came from cancelled) or
    // from in front of it (the receiving side blocked it), meets the
    // stopped plane, then moves to the centre and grows.
    // Returns {x, y, sizeDp, planeAlpha} for the cross at time now.
    private float[] cancelCrossPos(float cx, float cy, float R, float angle,
            int dir, boolean fromFront, long startMs) {
        float t = animationsOn() && startMs > 0
                ? Math.min(1f, (System.currentTimeMillis() - startMs) / 950f) : 1f;
        double a = Math.toRadians(angle);
        float px = cx + (float) Math.cos(a) * R;
        float py = cy + (float) Math.sin(a) * R;
        if (t < 0.55f) {
            float u = t / 0.55f; u = 1f - (1f - u) * (1f - u); // ease-out
            float off = dir * (fromFront ? 62f : -62f) * (1f - u);
            double ca = Math.toRadians(angle + off);
            return new float[]{cx + (float) Math.cos(ca) * R,
                    cy + (float) Math.sin(ca) * R, 30f + 12f * u,
                    255f * (1f - Math.max(0f, u - 0.7f) / 0.3f)};
        }
        float u = (t - 0.55f) / 0.45f; u = u * u * (3f - 2f * u); // smoothstep
        return new float[]{px + (cx - px) * u, py + (cy - py) * u,
                42f + 14f * u, 0f};
    }


    /** Liquid Glass disc behind transfer animation: clear neutral glass,
     *  bright rim, top sheen — no theme colour fill. */
    private void drawLiquidGlassDisc(Canvas canvas, float cx, float cy, float R) {
        if (!liquidGlass()) return;
        Paint g = new Paint(Paint.ANTI_ALIAS_FLAG);
        float rr = R + dp(18);
        g.setShader(new LinearGradient(cx, cy-rr, cx, cy+rr,
                new int[]{Color.argb(dark?46:104,255,255,255),
                        Color.argb(dark?18:58,255,255,255),
                        Color.argb(dark?34:84,255,255,255)},
                new float[]{0f,0.5f,1f}, Shader.TileMode.CLAMP));
        canvas.drawCircle(cx, cy, rr, g);
        g.setShader(null); g.setStyle(Paint.Style.STROKE);
        g.setStrokeWidth(Math.max(1f, dp(1)));
        g.setColor(Color.argb(dark?110:140,255,255,255));
        canvas.drawCircle(cx, cy, rr, g);
        // centre glass bubble for %
        float cr = dp(42);
        g.setStyle(Paint.Style.FILL);
        g.setShader(new LinearGradient(cx, cy-cr, cx, cy+cr,
                new int[]{Color.argb(dark?54:118,255,255,255),
                        Color.argb(dark?20:64,255,255,255)},
                null, Shader.TileMode.CLAMP));
        canvas.drawCircle(cx, cy, cr, g);
        g.setShader(null); g.setStyle(Paint.Style.STROKE);
        g.setColor(Color.argb(dark?100:130,255,255,255));
        canvas.drawCircle(cx, cy, cr, g);
    }
    private void drawLiquidPlaneBubble(Canvas canvas, float px, float py) {
        if (!liquidGlass()) return;
        Paint g = new Paint(Paint.ANTI_ALIAS_FLAG);
        float rr = dp(26);
        g.setShader(new LinearGradient(px, py-rr, px, py+rr,
                new int[]{Color.argb(dark?72:140,255,255,255),
                        Color.argb(dark?28:80,255,255,255)},
                null, Shader.TileMode.CLAMP));
        canvas.drawCircle(px, py, rr, g);
        g.setShader(null); g.setStyle(Paint.Style.STROKE);
        g.setStrokeWidth(Math.max(1f, dp(1)));
        g.setColor(Color.argb(dark?140:165,255,255,255));
        canvas.drawCircle(px, py, rr, g);
    }
    private View buildSendAnimView() {
        View v = new View(this) {
            private float angle = -90f;
            private long lastFrame = 0;
            private boolean ticking = false;
            private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint arc = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint plane = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Runnable ticker = new Runnable() {
                @Override public void run() {
                    if (!isAttachedToWindow() || getVisibility() != View.VISIBLE
                            || sendOverlay == null || sendOverlay.getVisibility() != View.VISIBLE) {
                        ticking = false; lastFrame = 0; return;
                    }
                    long now = System.nanoTime();
                    if (lastFrame != 0 && animationsOn() && sendState == 0) {
                        float dt = (now - lastFrame) / 1000000000f;
                        if (dt > 0.05f) dt = 0.05f;
                        angle = (angle + dt * 150f) % 360f; // one orbit ~2.4s
                    }
                    lastFrame = now;
                    invalidate();
                    postOnAnimation(this);
                }
            };
            private void startTicker() {
                if (!ticking) { ticking = true; lastFrame = 0; postOnAnimation(ticker); }
            }
            @Override protected void onAttachedToWindow() { super.onAttachedToWindow(); startTicker(); }
            @Override protected void onDetachedFromWindow() {
                ticking = false; lastFrame = 0; removeCallbacks(ticker);
                super.onDetachedFromWindow();
            }
            @Override protected void onVisibilityChanged(View c, int vis) {
                super.onVisibilityChanged(c, vis);
                if (vis == View.VISIBLE) startTicker();
            }
            @Override protected void onDraw(Canvas canvas) {
                float cx = getWidth() / 2f, cy = getHeight() / 2f;
                float R = Math.min(cx, cy) - dp(26);
                float frac = sendTotalBytes > 0
                        ? Math.min(1f, (float) sendDoneBytes / (float) sendTotalBytes) : 0f;
                // Material sending animation (v10.0): plane, progress arc,
                // dots and % stay normal Material. In Liquid Glass style
                // ONLY the thin dashed orbit ring gets the liquid effect —
                // the same sweeping-light gradient as the Receive home
                // logo ring. No glass disc, no plane bubble.
                ring.setStyle(Paint.Style.STROKE);
                ring.setStrokeCap(Paint.Cap.ROUND);
                int ringColor = ensureVisible(accentSoft, bg);
                ring.setColor(ringColor);
                if (liquidGlass()) {
                    ring.setStrokeWidth(dp(2.5f));
                    ring.setAlpha(235);
                    android.graphics.SweepGradient sweep =
                            new android.graphics.SweepGradient(cx, cy,
                            new int[]{Color.argb(235,255,255,255), withAlpha(ringColor,235),
                                    Color.argb(120,255,255,255), withAlpha(ringColor,235),
                                    Color.argb(235,255,255,255)}, null);
                    android.graphics.Matrix m = new android.graphics.Matrix();
                    m.setRotate(angle, cx, cy); // light travels with the plane
                    sweep.setLocalMatrix(m);
                    ring.setShader(sweep);
                } else {
                    ring.setStrokeWidth(dp(3));
                    ring.setAlpha(90);
                    ring.setShader(null);
                }
                float dash = (float) (2 * Math.PI * R / 24.0);
                ring.setPathEffect(new DashPathEffect(new float[]{dash * 0.55f, dash * 0.45f}, 0));
                canvas.drawCircle(cx, cy, R, ring);
                ring.setPathEffect(null); ring.setAlpha(255); ring.setShader(null);
                // progress arc
                arc.setStyle(Paint.Style.STROKE);
                arc.setStrokeWidth(dp(5));
                arc.setStrokeCap(Paint.Cap.ROUND);
                arc.setColor(sendState == 2 ? Color.rgb(239, 83, 80)
                        : ensureVisible(accentSoft, bg));
                RectF oval = new RectF(cx - R, cy - R, cx + R, cy + R);
                canvas.drawArc(oval, -90f, frac * 360f, false, arc);
                // trailing dots behind the plane
                for (int i = 1; i <= 4; i++) {
                    double a = Math.toRadians(angle - i * 16);
                    dot.setStyle(Paint.Style.FILL);
                    dot.setColor(ensureVisible(accentSoft, bg));
                    dot.setAlpha(150 - i * 32);
                    canvas.drawCircle(cx + (float) Math.cos(a) * R,
                            cy + (float) Math.sin(a) * R, dp(4 - i * 0.6f), dot);
                }
                // paper plane flying the orbit, nose along the tangent
                double a = Math.toRadians(angle);
                float px = cx + (float) Math.cos(a) * R;
                float py = cy + (float) Math.sin(a) * R;
                float[] cross = sendState == 2 ? cancelCrossPos(cx, cy, R, angle, 1,
                        sendCancelFromFront, sendCancelStartMs) : null;
                plane.setTypeface(fontIcons);
                plane.setTextSize(dp(34));
                plane.setColor(ink);
                if (cross != null) plane.setAlpha((int) cross[3]);
                plane.setTextAlign(Paint.Align.CENTER);
                Paint.FontMetrics fm = plane.getFontMetrics();
                if (cross == null || cross[3] > 0) {
                    canvas.save();
                    canvas.translate(px, py);
                    canvas.rotate(angle + 45f); // send glyph points NE by default
                    canvas.drawText(IC_SEND, 0, -(fm.ascent + fm.descent) / 2f, plane);
                    canvas.restore();
                }
                plane.setAlpha(255);
                // centre: percent, or the cancel cross arriving
                if (sendState == 2) {
                    plane.setTypeface(fontIcons);
                    plane.setTextSize(dp(cross[2]));
                    plane.setColor(Color.rgb(239, 83, 80));
                    fm = plane.getFontMetrics();
                    canvas.drawText(IC_CLOSE, cross[0],
                            cross[1] - (fm.ascent + fm.descent) / 2f, plane);
                } else {
                    plane.setTypeface(fontSemi);
                    plane.setTextSize(dp(30));
                    plane.setColor(ink);
                    fm = plane.getFontMetrics();
                    canvas.drawText(Math.round(frac * 100) + "%", cx,
                            cy - (fm.ascent + fm.descent) / 2f, plane);
                }
            }
        };
        v.setLayoutParams(lp(dp(190), dp(190)));
        return v;
    }

    private void showSendOverlay(String deviceNames, int itemCount) {
        ui.post(new Runnable() {
            @Override public void run() {
                if (sendOverlay == null) {
                    sendOverlay = new FrameLayout(MainActivity.this);
                    sendOverlay.setBackgroundColor(Color.argb(dark ? 215 : 200,
                            Color.red(bg), Color.green(bg), Color.blue(bg)));
                    sendOverlay.setClickable(true); // block touches underneath
                    LinearLayout cardView = cardBox(surface, 28);
                    cardView.setGravity(Gravity.CENTER_HORIZONTAL);
                    cardView.setPadding(dp(26), dp(26), dp(26), dp(22));
                    FrameLayout.LayoutParams clp = new FrameLayout.LayoutParams(
                            Math.min(dp(360), getResources().getDisplayMetrics().widthPixels - dp(40)),
                            ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
                    cardView.setLayoutParams(clp);
                    sendAnimView = buildSendAnimView();
                    cardView.addView(sendAnimView);
                    sendTitle = text("Sending…", 20, ink, fontSemi);
                    sendTitle.setGravity(Gravity.CENTER);
                    sendTitle.setPadding(0, dp(14), 0, 0);
                    cardView.addView(sendTitle);
                    sendSub = text("", 14, muted, fontReg);
                    sendSub.setGravity(Gravity.CENTER);
                    sendSub.setPadding(0, dp(4), 0, 0);
                    cardView.addView(sendSub);
                    // progress bar: track + fill (width set by fraction)
                    sendBarTrack = new FrameLayout(MainActivity.this);
                    sendBarTrack.setBackground(rounded(cardHi, 999));
                    sendBarTrack.setLayoutParams(lpM(ViewGroup.LayoutParams.MATCH_PARENT, dp(8), 0, 18, 0, 0));
                    sendBarFill = new View(MainActivity.this);
                    sendBarFill.setBackground(rounded(accentSoft, 999));
                    sendBarFill.setLayoutParams(new FrameLayout.LayoutParams(0, dp(8)));
                    ((FrameLayout) sendBarTrack).addView(sendBarFill);
                    cardView.addView(sendBarTrack);
                    sendPct = text("", 13, muted, fontReg);
                    sendPct.setGravity(Gravity.CENTER);
                    sendPct.setPadding(0, dp(10), 0, 0);
                    cardView.addView(sendPct);
                    sendInfo = text("", 12, muted, fontReg);
                    sendInfo.setGravity(Gravity.CENTER);
                    sendInfo.setPadding(0, dp(2), 0, 0);
                    cardView.addView(sendInfo);
                    View cancel = outlineButton(IC_CLOSE, "Cancel", new Action() {
                        @Override public void run() { cancelSending(true); }
                    });
                    sendCancelBtn = cancel;
                    LinearLayout.LayoutParams xlp = lp(ViewGroup.LayoutParams.WRAP_CONTENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT);
                    xlp.gravity = Gravity.CENTER_HORIZONTAL;
                    xlp.setMargins(0, dp(18), 0, 0);
                    cancel.setLayoutParams(xlp);
                    cardView.addView(cancel);
                    sendOverlay.addView(cardView);
                    rootFrame.addView(sendOverlay, new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                }
                sendState = 0;
                if (sendCancelBtn != null) sendCancelBtn.setVisibility(View.VISIBLE);
                sendTitle.setText(tr("Sending…"));
                sendSub.setText(deviceNames + "  •  " + itemCount + " item(s)");
                sendPct.setText(tr("Waiting for receiver…"));
                sendInfo.setText("");
                sendOverlay.setVisibility(View.VISIBLE);
                sendOverlay.bringToFront();
                if (animationsOn()) {
                    sendOverlay.setAlpha(0f);
                    sendOverlay.animate().alpha(1f).setDuration(220).start();
                } else sendOverlay.setAlpha(1f);
                updateSendProgress(true);
            }
        });
    }

    private void updateSendProgress(final boolean force) {
        long now = System.currentTimeMillis();
        if (!force && now - lastSendUiMs < 120) return;
        lastSendUiMs = now;
        ui.post(new Runnable() {
            @Override public void run() {
                if (sendOverlay == null || sendOverlay.getVisibility() != View.VISIBLE) return;
                float frac = sendTotalBytes > 0
                        ? Math.min(1f, (float) sendDoneBytes / (float) sendTotalBytes) : 0f;
                if (sendBarTrack != null && sendBarTrack.getWidth() > 0) {
                    ViewGroup.LayoutParams flp = sendBarFill.getLayoutParams();
                    flp.width = Math.max(dp(8), (int) (sendBarTrack.getWidth() * frac));
                    sendBarFill.setLayoutParams(flp);
                }
                if (sendDoneBytes > 0) {
                    long elapsed = Math.max(1, System.currentTimeMillis() - sendStartMs);
                    long speed = sendDoneBytes * 1000 / elapsed;
                    sendPct.setText(humanSize(sendDoneBytes) + " / " + humanSize(sendTotalBytes)
                            + "  •  " + humanSize(speed) + "/s");
                }
                if (sendAnimView != null) sendAnimView.invalidate();
            }
        });
    }

    private void setSendStatus(final String status) {
        ui.post(new Runnable() {
            @Override public void run() {
                if (sendInfo != null) sendInfo.setText(status);
            }
        });
    }

    private void hideSendOverlay() {
        ui.post(new Runnable() {
            @Override public void run() {
                if (sendOverlay == null) return;
                if (animationsOn()) {
                    sendOverlay.animate().alpha(0f).setDuration(200)
                            .withEndAction(new Runnable() {
                                @Override public void run() { sendOverlay.setVisibility(View.GONE); }
                            }).start();
                } else sendOverlay.setVisibility(View.GONE);
            }
        });
    }

    /** Local cancel (button) or remote cancel (receiver sent /cancel or
     *  dropped the upload): stop the transfer, tell the receiver via the
     *  LocalSend /cancel endpoint, and play the cancelled animation. */
    private void cancelSending(final boolean local) {
        if (sendState == 2) return;
        sendCancelled = true;
        final Device target = activeSendTarget;
        final String sid = activeSendSessionId;
        HttpURLConnection c = activeUpload;
        if (c != null) c.disconnect();
        HttpURLConnection pr = activePrep;
        if (pr != null) pr.disconnect();
        if (local && target != null && sid != null) {
            pool.execute(new Runnable() {
                @Override public void run() {
                    try {
                        String url = target.protocol + "://" + target.ip + ":" + target.port
                                + "/api/localsend/v2/cancel?sessionId=" + urlEncode(sid);
                        HttpURLConnection cc = openConnection(url, 5000, 5000, target.fingerprint);
                        cc.setRequestMethod("POST");
                        cc.setDoOutput(true);
                        cc.setFixedLengthStreamingMode(0);
                        cc.getOutputStream().close();
                        cc.getResponseCode();
                        cc.disconnect();
                    } catch (Exception ignored) {}
                }
            });
        }
        showSendCancelled(local);
    }

    private void showSendCancelled(final boolean local) {
        // Set synchronously so the orbit stops at once and a racing
        // finishSendOverlay(false) cannot close the panel instantly.
        if (sendState != 2) {
            sendState = 2;
            // Self-cancel: cross from behind. Receiver cancelled: from front.
            sendCancelFromFront = !local;
            sendCancelStartMs = System.currentTimeMillis();
        }
        ui.post(new Runnable() {
            @Override public void run() {
                if (sendOverlay == null || sendOverlay.getVisibility() != View.VISIBLE) return;
                sendTitle.setText(tr("Cancelled"));
                sendPct.setText(local ? tr("Sending cancelled")
                        : tr("Cancelled by receiver"));
                sendInfo.setText("");
                if (sendCancelBtn != null) sendCancelBtn.setVisibility(View.GONE);
                if (sendAnimView != null) {
                    sendAnimView.invalidate();
                    if (animationsOn()) {
                        sendAnimView.setScaleX(0.85f); sendAnimView.setScaleY(0.85f);
                        sendAnimView.animate().scaleX(1f).scaleY(1f).setDuration(420)
                                .setInterpolator(new OvershootInterpolator(1.25f)).start();
                    }
                }
                ui.postDelayed(new Runnable() {
                    @Override public void run() { hideSendOverlay(); }
                }, 1950);
            }
        });
    }

    private void finishSendOverlay(final boolean success) {
        ui.post(new Runnable() {
            @Override public void run() {
                if (sendOverlay == null || sendOverlay.getVisibility() != View.VISIBLE) return;
                if (sendState == 2) return; // cancelled animation already playing
                if (success) {
                    sendState = 1;
                    if (sendCancelBtn != null) sendCancelBtn.setVisibility(View.GONE);
                    sendDoneBytes = sendTotalBytes;
                    updateSendProgress(true);
                    sendTitle.setText(tr("Sent Successfully"));
                    sendPct.setText(humanSize(sendTotalBytes));
                    sendInfo.setText("");
                    if (animationsOn() && sendAnimView != null) {
                        sendAnimView.setScaleX(0.92f); sendAnimView.setScaleY(0.92f);
                        sendAnimView.animate().scaleX(1f).scaleY(1f).setDuration(420)
                                .setInterpolator(new OvershootInterpolator(1.25f)).start();
                    }
                    ui.postDelayed(new Runnable() {
                        @Override public void run() { hideSendOverlay(); }
                    }, 1000);
                } else {
                    hideSendOverlay();
                }
            }
        });
    }


    // Receiving animation, as polished as sending: the paper plane flies
    // a dashed orbit ring (counter-clockwise, coming in to land) leaving a
    // thick circular progress arc, with trailing dots and a big centre %.
    private View buildRecvAnimView() {
        View v = new View(this) {
            private float angle = -90f;
            private long lastFrame = 0;
            private boolean ticking = false;
            private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint arc = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint plane = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Runnable ticker = new Runnable() {
                @Override public void run() {
                    if (!isAttachedToWindow() || getVisibility() != View.VISIBLE
                            || recvOverlay == null || recvOverlay.getVisibility() != View.VISIBLE) {
                        ticking = false; lastFrame = 0; return;
                    }
                    long now = System.nanoTime();
                    if (lastFrame != 0 && animationsOn() && recvState == 0) {
                        float dt = (now - lastFrame) / 1000000000f;
                        if (dt > 0.05f) dt = 0.05f;
                        angle = (angle - dt * 150f) % 360f; // counter-clockwise orbit
                    }
                    lastFrame = now;
                    invalidate();
                    postOnAnimation(this);
                }
            };
            private void startTicker() {
                if (!ticking) { ticking = true; lastFrame = 0; postOnAnimation(ticker); }
            }
            @Override protected void onAttachedToWindow() { super.onAttachedToWindow(); startTicker(); }
            @Override protected void onDetachedFromWindow() {
                ticking = false; lastFrame = 0; removeCallbacks(ticker);
                super.onDetachedFromWindow();
            }
            @Override protected void onVisibilityChanged(View c, int vis) {
                super.onVisibilityChanged(c, vis);
                if (vis == View.VISIBLE) startTicker();
            }
            @Override protected void onDraw(Canvas canvas) {
                float cx = getWidth() / 2f, cy = getHeight() / 2f;
                float R = Math.min(cx, cy) - dp(26);
                float frac = recvTotalBytes > 0
                        ? Math.min(1f, (float) recvDoneBytes / (float) recvTotalBytes) : 0f;
                int accent = ensureVisible(accentSoft, bg);
                // Material receiving animation (v10.0): same as sending —
                // plane, progress arc, pulse, dots and % stay normal
                // Material. In Liquid Glass style ONLY the thin dashed
                // orbit ring gets the liquid sweeping-light effect.
                // No glass disc, no plane bubble.
                // soft inward pulse rings
                if (recvState == 0) {
                    long t = System.currentTimeMillis();
                    for (int i = 0; i < 2; i++) {
                        float ph = ((t / 1600f) + i / 2f) % 1f;
                        ring.setStyle(Paint.Style.STROKE);
                        ring.setStrokeWidth(dp(2));
                        ring.setPathEffect(null);
                        ring.setColor(accent);
                        ring.setAlpha((int) (90 * (1f - ph)));
                        canvas.drawCircle(cx, cy, R * (1f - 0.38f * ph), ring);
                    }
                }
                // dashed orbit ring — liquid light only on this thin ring
                ring.setStyle(Paint.Style.STROKE);
                ring.setStrokeCap(Paint.Cap.ROUND);
                ring.setColor(accent);
                if (liquidGlass()) {
                    ring.setStrokeWidth(dp(2.5f));
                    ring.setAlpha(235);
                    android.graphics.SweepGradient sweep =
                            new android.graphics.SweepGradient(cx, cy,
                            new int[]{Color.argb(235,255,255,255), withAlpha(accent,235),
                                    Color.argb(120,255,255,255), withAlpha(accent,235),
                                    Color.argb(235,255,255,255)}, null);
                    android.graphics.Matrix m = new android.graphics.Matrix();
                    m.setRotate(angle, cx, cy); // light travels with the plane
                    sweep.setLocalMatrix(m);
                    ring.setShader(sweep);
                } else {
                    ring.setStrokeWidth(dp(3));
                    ring.setAlpha(90);
                    ring.setShader(null);
                }
                float dash = (float) (2 * Math.PI * R / 24.0);
                ring.setPathEffect(new DashPathEffect(new float[]{dash * 0.55f, dash * 0.45f}, 0));
                canvas.drawCircle(cx, cy, R, ring);
                ring.setPathEffect(null); ring.setAlpha(255); ring.setShader(null);
                // circular progress arc: how much has been received
                arc.setStyle(Paint.Style.STROKE);
                arc.setStrokeWidth(dp(5));
                arc.setStrokeCap(Paint.Cap.ROUND);
                arc.setColor(recvState == 2 ? Color.rgb(239, 83, 80) : accent);
                canvas.drawArc(new RectF(cx - R, cy - R, cx + R, cy + R),
                        -90f, frac * 360f, false, arc);
                // trailing dots behind the plane (orbit runs counter-clockwise)
                for (int i = 1; i <= 4; i++) {
                    double a = Math.toRadians(angle + i * 16);
                    dot.setStyle(Paint.Style.FILL);
                    dot.setColor(accent);
                    dot.setAlpha(150 - i * 32);
                    canvas.drawCircle(cx + (float) Math.cos(a) * R,
                            cy + (float) Math.sin(a) * R, dp(4 - i * 0.6f), dot);
                }
                // paper plane flying the orbit, nose along the tangent
                double a = Math.toRadians(angle);
                float px = cx + (float) Math.cos(a) * R;
                float py = cy + (float) Math.sin(a) * R;
                float[] cross = recvState == 2 ? cancelCrossPos(cx, cy, R, angle, -1,
                        recvCancelFromFront, recvCancelStartMs) : null;
                plane.setTypeface(fontIcons);
                plane.setTextSize(dp(34));
                plane.setColor(ink);
                if (cross != null) plane.setAlpha((int) cross[3]);
                plane.setTextAlign(Paint.Align.CENTER);
                Paint.FontMetrics fm = plane.getFontMetrics();
                if (cross == null || cross[3] > 0) {
                    canvas.save();
                    canvas.translate(px, py);
                    canvas.rotate(angle - 135f); // counter-clockwise tangent
                    canvas.drawText(IC_SEND, 0, -(fm.ascent + fm.descent) / 2f, plane);
                    canvas.restore();
                }
                plane.setAlpha(255);
                // centre: percent + download glyph, or the cancel cross arriving
                if (recvState == 2) {
                    plane.setTypeface(fontIcons);
                    plane.setTextSize(dp(cross[2]));
                    plane.setColor(Color.rgb(239, 83, 80));
                    fm = plane.getFontMetrics();
                    canvas.drawText(IC_CLOSE, cross[0],
                            cross[1] - (fm.ascent + fm.descent) / 2f, plane);
                } else {
                    plane.setTypeface(fontSemi);
                    plane.setTextSize(dp(30));
                    plane.setColor(ink);
                    fm = plane.getFontMetrics();
                    canvas.drawText(Math.round(frac * 100) + "%", cx,
                            cy - dp(8) - (fm.ascent + fm.descent) / 2f, plane);
                    plane.setTypeface(fontIcons);
                    plane.setTextSize(dp(22));
                    plane.setColor(accent);
                    fm = plane.getFontMetrics();
                    canvas.drawText(IC_DOWNLOAD, cx,
                            cy + dp(24) - (fm.ascent + fm.descent) / 2f, plane);
                }
            }
        };
        v.setLayoutParams(lp(dp(190), dp(190)));
        return v;
    }
    private void showRecvOverlay(final String sender, final int count, final long total) {
        recvTotalBytes=total; recvDoneBytes=0; recvRemaining=count; recvStartMs=System.currentTimeMillis();
        recvCancelled=false; recvState=0;
        ui.post(new Runnable(){ @Override public void run(){
            if (recvOverlay==null) {
                recvOverlay=new FrameLayout(MainActivity.this);
                recvOverlay.setBackgroundColor(Color.argb(dark?215:200,Color.red(bg),Color.green(bg),Color.blue(bg)));
                recvOverlay.setClickable(true);
                LinearLayout cardView=cardBox(surface,28);
                cardView.setGravity(Gravity.CENTER_HORIZONTAL);
                cardView.setPadding(dp(26),dp(26),dp(26),dp(22));
                cardView.setLayoutParams(new FrameLayout.LayoutParams(
                    Math.min(dp(360),getResources().getDisplayMetrics().widthPixels-dp(40)),
                    ViewGroup.LayoutParams.WRAP_CONTENT,Gravity.CENTER));
                recvAnimView=buildRecvAnimView(); cardView.addView(recvAnimView);
                recvTitle=text("Receiving…",20,ink,fontSemi); recvTitle.setGravity(Gravity.CENTER);
                recvTitle.setPadding(0,dp(14),0,0); cardView.addView(recvTitle);
                recvSub=text("",14,muted,fontReg); recvSub.setGravity(Gravity.CENTER);
                recvSub.setPadding(0,dp(4),0,0); cardView.addView(recvSub);
                recvBarTrack=new FrameLayout(MainActivity.this);
                recvBarTrack.setBackground(rounded(cardHi,999));
                recvBarTrack.setLayoutParams(lpM(ViewGroup.LayoutParams.MATCH_PARENT,dp(8),0,18,0,0));
                recvBarFill=new View(MainActivity.this); recvBarFill.setBackground(rounded(accentSoft,999));
                recvBarFill.setLayoutParams(new FrameLayout.LayoutParams(0,dp(8)));
                ((FrameLayout)recvBarTrack).addView(recvBarFill); cardView.addView(recvBarTrack);
                recvPct=text("",13,muted,fontReg); recvPct.setGravity(Gravity.CENTER);
                recvPct.setPadding(0,dp(10),0,0); cardView.addView(recvPct);
                View rcancel = outlineButton(IC_CLOSE, "Cancel", new Action() {
                    @Override public void run() { cancelReceiving(true); }
                });
                recvCancelBtn = rcancel;
                LinearLayout.LayoutParams rlp = lp(ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
                rlp.gravity = Gravity.CENTER_HORIZONTAL;
                rlp.setMargins(0, dp(18), 0, 0);
                rcancel.setLayoutParams(rlp);
                cardView.addView(rcancel);
                recvOverlay.addView(cardView);
                rootFrame.addView(recvOverlay,new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.MATCH_PARENT));
            }
            if (recvCancelBtn != null) recvCancelBtn.setVisibility(View.VISIBLE);
            recvTitle.setText(tr("Receiving…"));
            recvSub.setText(count>0 ? sender+"  •  "+count+" item(s)" : sender);
            recvPct.setText("");
            recvOverlay.setVisibility(View.VISIBLE); recvOverlay.bringToFront();
            if (animationsOn()){ recvOverlay.setAlpha(0f);
                recvOverlay.animate().alpha(1f).setDuration(220).start();
                if(recvAnimView!=null){recvAnimView.setScaleX(.85f);recvAnimView.setScaleY(.85f);
                    recvAnimView.animate().scaleX(1f).scaleY(1f).setDuration(450)
                        .setInterpolator(new OvershootInterpolator(1.25f)).start();}
            } else recvOverlay.setAlpha(1f);
            updateRecvProgress(true);
        }});
    }
    private void updateRecvProgress(final boolean force){
        long now=System.currentTimeMillis();
        if(!force && now-lastRecvUiMs<120) return; lastRecvUiMs=now;
        ui.post(new Runnable(){ @Override public void run(){
            if(recvOverlay==null||recvOverlay.getVisibility()!=View.VISIBLE) return;
            float frac=recvTotalBytes>0?Math.min(1f,(float)recvDoneBytes/recvTotalBytes):0f;
            if(recvBarTrack!=null&&recvBarTrack.getWidth()>0){
                ViewGroup.LayoutParams flp=recvBarFill.getLayoutParams();
                flp.width=Math.max(dp(8),(int)(recvBarTrack.getWidth()*frac));
                recvBarFill.setLayoutParams(flp);
            }
            if(recvDoneBytes>0){
                long elapsed=Math.max(1,System.currentTimeMillis()-recvStartMs);
                long speed=recvDoneBytes*1000/elapsed;
                recvPct.setText(Math.round(frac*100)+"%  •  "+humanSize(recvDoneBytes)
                    +" / "+humanSize(recvTotalBytes)+"  •  "+humanSize(speed)+"/s");
            }
            if(recvAnimView!=null) recvAnimView.invalidate();
        }});
    }
    /** Local cancel (button) or remote cancel (sender sent /cancel or
     *  dropped the upload): abort the incoming transfer, tell the sender
     *  via /cancel when we cancelled locally, play cancelled animation. */
    private void cancelReceiving(final boolean local) {
        if (recvState == 2) return;
        recvCancelled = true;
        recvRemaining = 0;
        String sid = activeRecvSessionId;
        if (sid != null) sessions.remove(sid);
        // Closing the sockets aborts the in-flight upload read at once;
        // the partial file is deleted by saveStream's cleanup.
        synchronized (activeRecvSockets) {
            for (Socket sk : new ArrayList<Socket>(activeRecvSockets)) {
                try { sk.close(); } catch (Exception ignored) {}
            }
        }
        if (local) notifySenderCancelled(sid);
        showRecvCancelled(local);
    }

    private void notifySenderCancelled(final String sid) {
        // Best effort: tell the sender so its side shows cancelled too.
        // The sender address is the last device that prepared an upload.
        final Device sender = lastRecvSender;
        if (sender == null || sid == null) return;
        pool.execute(new Runnable() {
            @Override public void run() {
                try {
                    String url = sender.protocol + "://" + sender.ip + ":" + sender.port
                            + "/api/localsend/v2/cancel?sessionId=" + urlEncode(sid);
                    HttpURLConnection cc = openConnection(url, 5000, 5000, sender.fingerprint);
                    cc.setRequestMethod("POST");
                    cc.setDoOutput(true);
                    cc.setFixedLengthStreamingMode(0);
                    cc.getOutputStream().close();
                    cc.getResponseCode();
                    cc.disconnect();
                } catch (Exception ignored) {}
            }
        });
    }

    private void showRecvCancelled(final boolean local) {
        if (recvState != 2) {
            recvState = 2;
            // Sender cancelled: cross from behind. Self-cancel: from front.
            recvCancelFromFront = local;
            recvCancelStartMs = System.currentTimeMillis();
        }
        ui.post(new Runnable() { @Override public void run() {
            if (recvOverlay == null || recvOverlay.getVisibility() != View.VISIBLE) return;
            recvTitle.setText(tr("Cancelled"));
            recvPct.setText(local ? tr("Receiving cancelled")
                    : tr("Cancelled by sender"));
            if (recvCancelBtn != null) recvCancelBtn.setVisibility(View.GONE);
            if (recvAnimView != null) {
                recvAnimView.invalidate();
                if (animationsOn()) {
                    recvAnimView.setScaleX(.85f); recvAnimView.setScaleY(.85f);
                    recvAnimView.animate().scaleX(1f).scaleY(1f).setDuration(420)
                        .setInterpolator(new OvershootInterpolator(1.25f)).start();
                }
            }
            ui.postDelayed(new Runnable() { @Override public void run() {
                if (recvOverlay == null) return;
                if (animationsOn()) recvOverlay.animate().alpha(0f).setDuration(200)
                    .withEndAction(new Runnable() { @Override public void run() {
                        recvOverlay.setVisibility(View.GONE); }}).start();
                else recvOverlay.setVisibility(View.GONE);
            }}, 1950);
        }});
    }

    private void hideRecvOverlayNow(){
        ui.post(new Runnable(){ @Override public void run(){
            if(recvOverlay!=null) recvOverlay.setVisibility(View.GONE);
        }});
    }
    private void finishRecvFile(){
        if(recvRemaining>0) recvRemaining--;
        if(recvRemaining>0){ updateRecvProgress(true); return; }
        ui.post(new Runnable(){ @Override public void run(){
            if(recvOverlay==null||recvOverlay.getVisibility()!=View.VISIBLE) return;
            if(recvState==2) return; // cancelled animation already playing
            recvState=1;
            if (recvCancelBtn != null) recvCancelBtn.setVisibility(View.GONE);
            recvDoneBytes=recvTotalBytes; updateRecvProgress(true);
            recvTitle.setText(tr("Received successfully"));
            if(animationsOn()&&recvAnimView!=null){
                recvAnimView.setScaleX(.92f);recvAnimView.setScaleY(.92f);
                recvAnimView.animate().scaleX(1f).scaleY(1f).setDuration(420)
                    .setInterpolator(new OvershootInterpolator(1.25f)).start();
            }
            ui.postDelayed(new Runnable(){ @Override public void run(){
                if(recvOverlay==null) return;
                if(animationsOn()) recvOverlay.animate().alpha(0f).setDuration(200)
                    .withEndAction(new Runnable(){ @Override public void run(){
                        recvOverlay.setVisibility(View.GONE); }}).start();
                else recvOverlay.setVisibility(View.GONE);
            }},1000);
        }});
    }

    private void addSentBytes(long n) {
        sendDoneBytes += n;
        updateSendProgress(false);
    }

    // ---------------------------------------------------------- picking & sending
    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null) return;
        if (requestCode == REQ_WEB_SHARE) {
            ClipData clip2 = data.getClipData();
            if (clip2 != null) { for (int i = 0; i < clip2.getItemCount(); i++) { Uri u = clip2.getItemAt(i).getUri(); if (u != null) pendingUris.add(u); } }
            else if (data.getData() != null) pendingUris.add(data.getData());
            for (Uri uri : pendingUris) { try { getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION); } catch (Exception ignored) {} }
            toast("Shared for download on the web link.");
            showPage("link");
        } else if (requestCode == REQ_FILE || requestCode == REQ_MEDIA) {
            int before = pendingUris.size();
            ClipData clip = data.getClipData();
            if (clip != null) {
                for (int i = 0; i < clip.getItemCount(); i++) {
                    Uri uri = clip.getItemAt(i).getUri();
                    if (uri != null) pendingUris.add(uri);
                }
            } else if (data.getData() != null) pendingUris.add(data.getData());
            for (Uri uri : pendingUris) {
                try { getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION); }
                catch (Exception ignored) {}
            }
            toast((pendingUris.size() - before) + " file(s) selected. Tap a device to send.");
            showPage("send");
            animatePickerReturn();
        } else if (requestCode == REQ_SAVE_FOLDER && data.getData() != null) {
            Uri tree = data.getData();
            try {
                getContentResolver().takePersistableUriPermission(tree,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            } catch (Exception ignored) {}
            String name = treeDisplayName(tree);
            prefs.edit().putString("saveFolderUri", tree.toString())
                    .putString("saveFolderName", name).commit();
            toast("Received files will be saved to " + name);
            if ("settings".equals(page)) showPage("settings");
        } else if (requestCode == REQ_FOLDER && data.getData() != null) {
            final Uri tree = data.getData();
            try {
                getContentResolver().takePersistableUriPermission(tree,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            } catch (Exception ignored) {}
            toast("Reading folder…");
            pool.execute(new Runnable() {
                @Override public void run() {
                    final List<Uri> found = new ArrayList<Uri>();
                    collectFolderFiles(tree, DocumentsContract.getTreeDocumentId(tree), found, 0);
                    ui.post(new Runnable() {
                        @Override public void run() {
                            if (found.isEmpty()) toast("No files found in that folder.");
                            else {
                                pendingUris.addAll(found);
                                toast(found.size() + " file(s) selected from the folder. Tap a device to send.");
                            }
                            showPage("send");
                            animatePickerReturn();
                        }
                    });
                }
            });
        }
    }

    private void collectFolderFiles(Uri tree, String parentId, List<Uri> out, int depth) {
        if (depth > 6 || out.size() > 500) return;
        Cursor c = null;
        try {
            Uri children = DocumentsContract.buildChildDocumentsUriUsingTree(tree, parentId);
            c = getContentResolver().query(children,
                    new String[]{DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                            DocumentsContract.Document.COLUMN_MIME_TYPE}, null, null, null);
            if (c == null) return;
            while (c.moveToNext()) {
                String docId = c.getString(0);
                String mime = c.getString(1);
                if (DocumentsContract.Document.MIME_TYPE_DIR.equals(mime)) {
                    collectFolderFiles(tree, docId, out, depth + 1);
                } else {
                    out.add(DocumentsContract.buildDocumentUriUsingTree(tree, docId));
                }
            }
        } catch (Exception e) { Log.w(TAG, "folder", e); }
        finally { if (c != null) c.close(); }
    }

    private void sendSelection(final List<Device> targets) {
        if (targets == null || targets.isEmpty()) { toast("Select at least one device first."); return; }
        if (selectionCount() == 0) { toast("Select files, media, text or an app first."); return; }
        final List<Uri> uris = new ArrayList<Uri>(pendingUris);
        final List<File> files = new ArrayList<File>(pendingFiles);
        final String textMsg = pendingText;
        sendCancelled = false;
        sendState = 0;
        activeSendTarget = null;
        activeSendSessionId = null;
        sendPendingPin = 0;
        StringBuilder names = new StringBuilder();
        for (Device d : targets) {
            if (names.length() > 0) names.append(", ");
            names.append(d.alias);
        }
        showSendOverlay(names.toString(), selectionCount());
        pool.execute(new Runnable() {
            @Override public void run() {
                List<OutFile> out = new ArrayList<OutFile>();
                for (Uri uri : uris) {
                    OutFile f = describeUri(uri);
                    if (f != null) out.add(f);
                }
                for (File file : files) {
                    OutFile f = new OutFile();
                    f.id = UUID.randomUUID().toString();
                    f.file = file;
                    f.name = sanitize(file.getName().endsWith(".apk") ? file.getName() : file.getName() + ".apk");
                    // nicer name for apps: use parent-based fallback only if generic
                    if ("base.apk".equals(f.name)) {
                        String parent = file.getParentFile() == null ? "app" : file.getParentFile().getName();
                        f.name = sanitize(parent) + ".apk";
                    }
                    f.size = file.length();
                    f.type = "application/vnd.android.package-archive";
                    out.add(f);
                }
                if (textMsg != null) {
                    OutFile f = new OutFile();
                    f.id = UUID.randomUUID().toString();
                    f.name = "message.txt";
                    f.type = "text/plain";
                    f.bytes = textMsg.getBytes(UTF8);
                    f.size = f.bytes.length;
                    f.preview = textMsg;
                    out.add(f);
                }
                if (out.isEmpty()) {
                    toast("Could not read the selected items.");
                    finishSendOverlay(false);
                    return;
                }
                long total = 0;
                for (OutFile f : out) total += Math.max(0, f.size);
                sendTotalBytes = total * targets.size();
                sendDoneBytes = 0;
                sendStartMs = System.currentTimeMillis();
                updateSendProgress(true);
                int okCount = sendToDevices(targets, out);
                if (sendPendingPin == 0) finishSendOverlay(okCount > 0 && !sendCancelled);
                final boolean sentOk = okCount > 0 && !sendCancelled;
                ui.post(new Runnable() {
                    @Override public void run() {
                        // Keep the selection after cancel/failure so the
                        // user can retry without picking files again.
                        if (sentOk) {
                            pendingUris.clear(); pendingFiles.clear(); pendingText = null; selectedApps.clear();
                        }
                        if ("send".equals(page)) showPage("send");
                    }
                });
            }
        });
    }

    private OutFile describeUri(Uri uri) {
        try {
            OutFile f = new OutFile();
            f.id = UUID.randomUUID().toString();
            f.uri = uri;
            f.name = "file";
            f.size = -1;
            Cursor c = null;
            try {
                c = getContentResolver().query(uri, null, null, null, null);
                if (c != null && c.moveToFirst()) {
                    int nameIdx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    int sizeIdx = c.getColumnIndex(OpenableColumns.SIZE);
                    if (nameIdx >= 0 && c.getString(nameIdx) != null) f.name = sanitize(c.getString(nameIdx));
                    if (sizeIdx >= 0 && !c.isNull(sizeIdx)) f.size = c.getLong(sizeIdx);
                }
            } finally { if (c != null) c.close(); }
            String mime = getContentResolver().getType(uri);
            f.type = mime == null ? guessMime(f.name) : mime;
            if (f.size < 0) {
                InputStream in = getContentResolver().openInputStream(uri);
                long total = 0;
                byte[] buf = new byte[65536];
                int n;
                if (in != null) {
                    while ((n = in.read(buf)) != -1) total += n;
                    in.close();
                }
                f.size = total;
            }
            if (isText(f.type, f.name) && f.size > 0 && f.size <= 100 * 1024) {
                InputStream in = getContentResolver().openInputStream(uri);
                if (in != null) {
                    f.preview = new String(readAll(in, 100 * 1024), UTF8);
                    in.close();
                }
            }
            return f;
        } catch (Exception e) {
            log("Could not read a selected file: " + e.getMessage());
            return null;
        }
    }

    private int sendToDevices(List<Device> targets, List<OutFile> files) {
        log("Sending " + files.size() + " item(s) to " + targets.size() + " device(s)…");
        int ok = 0;
        for (Device target : targets) {
            if (sendCancelled) break;
            try {
                sendToDevice(target, files, null);
                ok++;
                log("Sent to " + target.alias + " (" + target.ip + ")");
                addHistory("Sent " + files.size() + " item(s) to " + target.alias);
            } catch (PinRequiredException pinEx) {
                sendPendingPin++;
                setSendStatus("Waiting for PIN…");
                final Device t = target;
                final List<OutFile> fs = files;
                ui.post(new Runnable() {
                    @Override public void run() { askPinForSend(t, fs); }
                });
            } catch (Exception e) {
                log("Failed sending to " + target.alias + " (" + target.ip + "): " + e.getMessage());
                if (!sendCancelled) toast("Failed: " + target.alias + " — " + e.getMessage());
            }
        }
        if (ok > 0) toast("Sent Successfully to " + ok + " device(s)");
        if (pref("autoFinish", false) && ok == targets.size()) {
            ui.post(new Runnable() {
                @Override public void run() { showPage("receive"); }
            });
        }
        return ok;
    }
    private static class PinRequiredException extends Exception {}

    private void askPinForSend(final Device target, final List<OutFile> files) {
        LinearLayout box = dialogBox("PIN required");
        box.addView(text(target.alias + " requires a PIN to receive files. Enter the PIN shown on that device.", 13, muted, fontReg));
        final EditText input = dialogInput("PIN", "", true);
        input.setLayoutParams(lpM(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 14, 0, 0));
        box.addView(input);
        showDialog(box, "Send", new Action() {
            @Override public void run() {
                final String pin = input.getText().toString().trim();
                pool.execute(new Runnable() {
                    @Override public void run() {
                        boolean pinOk = false;
                        try {
                            sendStartMs = System.currentTimeMillis();
                            sendToDevice(target, files, pin);
                            pinOk = true;
                            log("Sent to " + target.alias + " (" + target.ip + ")");
                            addHistory("Sent " + files.size() + " item(s) to " + target.alias);
                            toast("Sent Successfully to " + target.alias);
                        } catch (Exception e) {
                            toast("Failed: " + target.alias + " — check the PIN and try again.");
                        } finally {
                            sendPendingPin = Math.max(0, sendPendingPin - 1);
                            if (sendPendingPin == 0) {
                                finishSendOverlay(pinOk && !sendCancelled);
                                if (pinOk && !sendCancelled) {
                                    ui.post(new Runnable() {
                                        @Override public void run() {
                                            pendingUris.clear(); pendingFiles.clear(); pendingText = null; selectedApps.clear();
                                            if ("send".equals(page)) showPage("send");
                                        }
                                    });
                                }
                            }
                        }
                    }
                });
            }
        });
    }

    private void sendToDevice(Device target, List<OutFile> files, String pin) throws Exception {
        activeSendTarget = target;
        String base = target.protocol + "://" + target.ip + ":" + target.port;
        JSONObject filesJson = new JSONObject();
        for (OutFile f : files) {
            JSONObject fj = new JSONObject();
            fj.put("id", f.id);
            fj.put("fileName", f.name);
            fj.put("size", f.size);
            fj.put("fileType", f.type);
            fj.put("sha256", JSONObject.NULL);
            if (f.preview != null) fj.put("preview", f.preview);
            filesJson.put(f.id, fj);
        }
        JSONObject req = new JSONObject();
        req.put("info", infoJson(false));
        req.put("files", filesJson);
        byte[] reqBody = req.toString().getBytes(UTF8);

        String prepUrl = base + "/api/localsend/v2/prepare-upload"
                + (pin != null && pin.length() > 0 ? "?pin=" + urlEncode(pin) : "");
        HttpURLConnection prep = openConnection(prepUrl, 10000, 60000, target.fingerprint);
        activePrep = prep;
        prep.setRequestMethod("POST");
        prep.setDoOutput(true);
        prep.setRequestProperty("Content-Type", "application/json");
        prep.setFixedLengthStreamingMode(reqBody.length);
        OutputStream pout = prep.getOutputStream();
        pout.write(reqBody);
        pout.close();
        setSendStatus("Waiting for " + target.alias + "…");
        int prepCode = prep.getResponseCode();
        String prepResp = readAllString(prepCode >= 200 && prepCode < 300 ? prep.getInputStream() : prep.getErrorStream());
        prep.disconnect();
        activePrep = null;
        if (sendCancelled) throw new IOException("Cancelled");
        if (prepCode == 401) throw new PinRequiredException();
        if (prepCode == 403) throw new IOException("Declined by receiver");
        if (prepCode == 204) { // receiver accepted a text-only message, nothing to upload
            for (OutFile f : files) addSentBytes(Math.max(0, f.size));
            return;
        }
        if (prepCode < 200 || prepCode >= 300) {
            throw new IOException("prepare-upload HTTP " + prepCode + " " + prepResp);
        }
        JSONObject resp = new JSONObject(prepResp);
        String sessionId = resp.optString("sessionId", "");
        activeSendSessionId = sessionId;
        JSONObject tokens = resp.optJSONObject("files");
        if (sessionId.length() == 0 || tokens == null) throw new IOException("Bad prepare-upload response");

        for (OutFile f : files) {
            String token = tokens.optString(f.id, "");
            if (token.length() == 0) {
                log("  " + target.alias + " skipped " + f.name);
                addSentBytes(Math.max(0, f.size));
                continue;
            }
            if (sendCancelled) throw new IOException("Cancelled");
            setSendStatus(f.name + "  →  " + target.alias);
            String url = base + "/api/localsend/v2/upload?sessionId=" + urlEncode(sessionId)
                    + "&fileId=" + urlEncode(f.id) + "&token=" + urlEncode(token);
            HttpURLConnection up = openConnection(url, 10000, 300000, target.fingerprint);
            up.setRequestMethod("POST");
            up.setDoOutput(true);
            up.setRequestProperty("Content-Type", "application/octet-stream");
            if (f.size >= 0) up.setFixedLengthStreamingMode(f.size);
            else up.setChunkedStreamingMode(65536);
            activeUpload = up;
            OutputStream out = up.getOutputStream();
            if (f.bytes != null) {
                out.write(f.bytes);
                addSentBytes(f.bytes.length);
            } else {
                InputStream in = f.file != null
                        ? new java.io.FileInputStream(f.file)
                        : getContentResolver().openInputStream(f.uri);
                if (in == null) throw new IOException("Cannot open " + f.name);
                byte[] buf = new byte[65536];
                int n;
                while ((n = in.read(buf)) != -1) {
                    if (sendCancelled) { in.close(); throw new IOException("Cancelled"); }
                    out.write(buf, 0, n);
                    addSentBytes(n);
                }
                in.close();
            }
            activeUpload = null;
            out.flush();
            out.close();
            int code = up.getResponseCode();
            String respText = readAllString(code >= 200 && code < 300 ? up.getInputStream() : up.getErrorStream());
            up.disconnect();
            if (code == 403 && !sendCancelled) {
                // Receiver cancelled the session mid-transfer.
                sendCancelled = true;
                showSendCancelled(false);
                throw new IOException("Cancelled by receiver");
            }
            if (code < 200 || code >= 300) throw new IOException("upload " + f.name + " HTTP " + code + " " + respText);
            log("  → " + f.name + " (" + humanSize(f.size) + ") to " + target.alias);
        }
    }

    private String urlEncode(String s) {
        try { return java.net.URLEncoder.encode(s, "UTF-8"); }
        catch (Exception e) { return s; }
    }

    /**
     * Opens an HTTP(S) connection. Official LocalSend HTTPS endpoints use
     * mutual TLS: the client MUST present a certificate and the fingerprint
     * claimed in register / prepare-upload JSON must equal the SHA-256 of
     * that certificate. Without a client certificate the handshake is
     * aborted ("Failure in SSL library" / certificate required), which was
     * the v3.0 bug. The server certificate is pinned to the fingerprint
     * learned during discovery when one is known.
     */
    private HttpURLConnection openConnection(String url, int connectTimeout, int readTimeout) throws Exception {
        return openConnection(url, connectTimeout, readTimeout, null);
    }

    private HttpURLConnection openConnection(String url, int connectTimeout, int readTimeout,
                                             String expectedFingerprint) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(connectTimeout);
        c.setReadTimeout(readTimeout);
        c.setUseCaches(false);
        if (c instanceof HttpsURLConnection) {
            HttpsURLConnection https = (HttpsURLConnection) c;
            https.setSSLSocketFactory(mtlsFactory(expectedFingerprint));
            https.setHostnameVerifier(new HostnameVerifier() {
                @Override public boolean verify(String hostname, SSLSession session) { return true; }
            });
        }
        return c;
    }

    private final Map<String, SSLSocketFactory> sslFactoryCache =
            new ConcurrentHashMap<String, SSLSocketFactory>();

    private SSLSocketFactory mtlsFactory(final String expectedFingerprint) throws Exception {
        String key = normalizeFingerprint(expectedFingerprint);
        SSLSocketFactory cached = sslFactoryCache.get(key);
        if (cached != null) return cached;
        ensureClientCertificate();
        final String expected = key;
        TrustManager[] trust = new TrustManager[]{new X509TrustManager() {
            @Override public void checkClientTrusted(X509Certificate[] chain, String authType) {}
            @Override public void checkServerTrusted(X509Certificate[] chain, String authType)
                    throws CertificateException {
                if (expected.length() == 64 && chain != null && chain.length > 0) {
                    String actual = sha256Hex(chain[0].getEncoded());
                    if (!expected.equals(actual)) {
                        throw new CertificateException(
                                "Server fingerprint mismatch (expected " + expected
                                        + ", got " + actual + ")");
                    }
                }
            }
            @Override public X509Certificate[] getAcceptedIssuers() { return new X509Certificate[0]; }
        }};
        SSLContext ctx = SSLContext.getInstance("TLS");
        ctx.init(clientKeyManagers(), trust, new SecureRandom());
        // TLS 1.2 only for outgoing mTLS: LocalSend peers (rustls/BoringSSL)
        // accept it, and it avoids TLS 1.3 RSA-PSS CertificateVerify, which
        // is the step that aborted the handshake ("Failure in SSL library").
        SSLSocketFactory f = new Tls12SocketFactory(ctx.getSocketFactory());
        sslFactoryCache.put(key, f);
        return f;
    }

    private static String normalizeFingerprint(String fp) {
        if (fp == null) return "";
        return fp.replace(":", "").replace(" ", "").trim().toUpperCase(Locale.US);
    }

    private static String sha256Hex(byte[] data) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(data);
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) sb.append(String.format(Locale.US, "%02X", b & 0xff));
            return sb.toString();
        } catch (Exception e) { return ""; }
    }

    private KeyManager[] cachedKeyManagers = null;

    /**
     * Persistent software RSA-2048 identity, the same shape official
     * LocalSend generates (self-signed, CN=..., SHA-256). v3.1 used an
     * AndroidKeyStore key: hardware-backed RSA keys there are restricted
     * (digest/padding authorizations), so the TLS CertificateVerify
     * signature could not be produced the way the LocalSend server
     * (rustls/BoringSSL, mandatory client certificate verified as a
     * time-valid self-signed cert) requires, and the handshake aborted
     * with "Failure in SSL library". A plain software key in the app's
     * private preferences signs exactly like LocalSend's own identity.
     */
    private byte[] tlsCertDer = null;
    private PrivateKey tlsPrivateKey = null;

    private synchronized void ensureClientCertificate() {
        if (tlsCertDer != null && tlsPrivateKey != null) return;
        try {
            if (prefs != null) {
                String certB64 = prefs.getString("tlsCertDer", null);
                String keyB64 = prefs.getString("tlsKeyPkcs8", null);
                if (certB64 != null && keyB64 != null) {
                    tlsCertDer = Base64.decode(certB64, Base64.NO_WRAP);
                    tlsPrivateKey = KeyFactory.getInstance("RSA").generatePrivate(
                            new PKCS8EncodedKeySpec(Base64.decode(keyB64, Base64.NO_WRAP)));
                }
            }
            if (tlsCertDer == null || tlsPrivateKey == null) {
                KeyPairGenerator gen = KeyPairGenerator.getInstance("RSA");
                gen.initialize(2048, new SecureRandom());
                KeyPair pair = gen.generateKeyPair();
                tlsPrivateKey = pair.getPrivate();
                tlsCertDer = selfSignedCertDer(pair);
                cachedKeyManagers = null;
                sslFactoryCache.clear();
                if (prefs != null) {
                    prefs.edit()
                            .putString("tlsCertDer", Base64.encodeToString(tlsCertDer, Base64.NO_WRAP))
                            .putString("tlsKeyPkcs8", Base64.encodeToString(
                                    tlsPrivateKey.getEncoded(), Base64.NO_WRAP))
                            .commit();
                }
            }
            String fp = sha256Hex(tlsCertDer);
            if (fp.length() == 64 && !fp.equals(fingerprint)) {
                fingerprint = fp;
                if (prefs != null) prefs.edit().putString("fingerprint", fp).commit();
            }
        } catch (Exception e) {
            Log.w(TAG, "client certificate", e);
            tlsCertDer = null;
            tlsPrivateKey = null;
        }
    }

    // Minimal X.509 v3 self-signed certificate encoder (DER), so the
    // identity does not depend on AndroidKeyStore or BouncyCastle.
    private static byte[] selfSignedCertDer(KeyPair pair) throws Exception {
        byte[] sigAlg = derSeq(concat(
                derOid(new int[]{1, 2, 840, 113549, 1, 1, 11}), // sha256WithRSAEncryption
                new byte[]{0x05, 0x00}));                        // NULL parameters
        byte[] name = derSeq(derSet(derSeq(concat(
                derOid(new int[]{2, 5, 4, 3}),                   // CN
                derUtf8("Universal Send")))));
        long now = System.currentTimeMillis();
        byte[] validity = derSeq(concat(
                derTime(new Date(now - 86400000L)),
                derTime(new Date(now + 10L * 365 * 86400000L))));
        byte[] serial = derInt(new BigInteger(64, new SecureRandom()).add(BigInteger.ONE));
        byte[] version = derExplicit(0, derInt(BigInteger.valueOf(2)));
        // extensions: basicConstraints CA:FALSE, keyUsage digitalSignature|keyEncipherment
        byte[] basicConstraints = derSeq(concat(
                derOid(new int[]{2, 5, 29, 19}),
                derOctetString(derSeq(new byte[0]))));
        byte[] keyUsage = derSeq(concat(
                derOid(new int[]{2, 5, 29, 15}),
                derOctetString(new byte[]{0x03, 0x02, 0x05, (byte) 0xA0})));
        byte[] extensions = derExplicit(3, derSeq(concat(basicConstraints, keyUsage)));
        byte[] tbs = derSeq(concat(version, serial, sigAlg, name, validity, name,
                pair.getPublic().getEncoded(), extensions));
        Signature signer = Signature.getInstance("SHA256withRSA");
        signer.initSign(pair.getPrivate());
        signer.update(tbs);
        byte[] signature = signer.sign();
        byte[] sigBits = new byte[signature.length + 1];
        System.arraycopy(signature, 0, sigBits, 1, signature.length);
        return derSeq(concat(tbs, sigAlg, derTlv(0x03, sigBits)));
    }

    private static byte[] concat(byte[]... parts) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (byte[] part : parts) out.write(part);
        return out.toByteArray();
    }

    private static byte[] derTlv(int tag, byte[] content) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write(tag);
        int len = content.length;
        if (len < 128) {
            out.write(len);
        } else if (len < 256) {
            out.write(0x81); out.write(len);
        } else {
            out.write(0x82); out.write(len >> 8); out.write(len & 0xff);
        }
        out.write(content);
        return out.toByteArray();
    }

    private static byte[] derSeq(byte[] content) throws IOException { return derTlv(0x30, content); }
    private static byte[] derSet(byte[] content) throws IOException { return derTlv(0x31, content); }
    private static byte[] derOctetString(byte[] content) throws IOException { return derTlv(0x04, content); }
    private static byte[] derUtf8(String s) throws IOException { return derTlv(0x0C, s.getBytes(UTF8)); }
    private static byte[] derExplicit(int n, byte[] content) throws IOException {
        return derTlv(0xA0 + n, content);
    }

    private static byte[] derInt(BigInteger v) throws IOException {
        return derTlv(0x02, v.toByteArray());
    }

    private static byte[] derOid(int[] arcs) throws IOException {
        ByteArrayOutputStream body = new ByteArrayOutputStream();
        body.write(arcs[0] * 40 + arcs[1]);
        for (int i = 2; i < arcs.length; i++) {
            int v = arcs[i];
            if (v == 0) { body.write(0); continue; }
            byte[] tmp = new byte[5];
            int pos = tmp.length;
            while (v > 0) { tmp[--pos] = (byte) (v & 0x7f); v >>= 7; }
            for (int j = pos; j < tmp.length - 1; j++) tmp[j] |= (byte) 0x80;
            body.write(tmp, pos, tmp.length - pos);
        }
        return derTlv(0x06, body.toByteArray());
    }

    private static byte[] derTime(Date d) throws IOException {
        // UTCTime is only valid through 2049; our 10-year cert ends later.
        SimpleDateFormat fmt = new SimpleDateFormat("yyyyMMddHHmmss'Z'", Locale.US);
        fmt.setTimeZone(TimeZone.getTimeZone("UTC"));
        return derTlv(0x18, fmt.format(d).getBytes(UTF8)); // GeneralizedTime
    }

    private synchronized KeyManager[] clientKeyManagers() throws Exception {
        if (cachedKeyManagers != null) return cachedKeyManagers;
        ensureClientCertificate();
        if (tlsCertDer == null || tlsPrivateKey == null)
            throw new IOException("No TLS identity");
        Certificate cert = CertificateFactory.getInstance("X.509")
                .generateCertificate(new ByteArrayInputStream(tlsCertDer));
        KeyStore ks = KeyStore.getInstance("PKCS12");
        ks.load(null, null);
        ks.setKeyEntry(CERT_ALIAS, tlsPrivateKey, new char[0], new Certificate[]{cert});
        KeyManagerFactory kmf = KeyManagerFactory.getInstance(
                KeyManagerFactory.getDefaultAlgorithm());
        kmf.init(ks, new char[0]);
        KeyManager[] managers = kmf.getKeyManagers();
        for (int i = 0; i < managers.length; i++) {
            if (managers[i] instanceof X509ExtendedKeyManager) {
                final X509ExtendedKeyManager delegate = (X509ExtendedKeyManager) managers[i];
                // Always offer our certificate, even when the server sends an
                // empty acceptable-issuers list (self-signed LocalSend peers),
                // which otherwise makes Android send no certificate at all.
                managers[i] = new X509ExtendedKeyManager() {
                    @Override public String chooseClientAlias(String[] keyType, Principal[] issuers, Socket socket) {
                        return CERT_ALIAS;
                    }
                    @Override public String chooseEngineClientAlias(String[] keyType, Principal[] issuers, SSLEngine engine) {
                        return CERT_ALIAS;
                    }
                    @Override public String[] getClientAliases(String keyType, Principal[] issuers) {
                        return new String[]{CERT_ALIAS};
                    }
                    @Override public String chooseServerAlias(String keyType, Principal[] issuers, Socket socket) {
                        // Always present our identity as the TLS server too;
                        // delegate can return null for some keyTypes, which
                        // aborts the incoming handshake (no server cert).
                        return CERT_ALIAS;
                    }
                    @Override public String chooseEngineServerAlias(String keyType, Principal[] issuers, SSLEngine engine) {
                        return CERT_ALIAS;
                    }
                    @Override public String[] getServerAliases(String keyType, Principal[] issuers) {
                        return delegate.getServerAliases(keyType, issuers);
                    }
                    @Override public X509Certificate[] getCertificateChain(String alias) {
                        return delegate.getCertificateChain(alias);
                    }
                    @Override public PrivateKey getPrivateKey(String alias) {
                        return delegate.getPrivateKey(alias);
                    }
                };
            }
        }
        cachedKeyManagers = managers;
        return managers;
    }

    /** Forces TLS 1.2 on outgoing sockets (see mtlsFactory). */
    private static class Tls12SocketFactory extends SSLSocketFactory {
        private final SSLSocketFactory delegate;
        Tls12SocketFactory(SSLSocketFactory delegate) { this.delegate = delegate; }
        private Socket tls12(Socket s) {
            if (s instanceof SSLSocket)
                ((SSLSocket) s).setEnabledProtocols(new String[]{"TLSv1.2"});
            return s;
        }
        @Override public String[] getDefaultCipherSuites() { return delegate.getDefaultCipherSuites(); }
        @Override public String[] getSupportedCipherSuites() { return delegate.getSupportedCipherSuites(); }
        @Override public Socket createSocket() throws IOException { return tls12(delegate.createSocket()); }
        @Override public Socket createSocket(String host, int port) throws IOException {
            return tls12(delegate.createSocket(host, port));
        }
        @Override public Socket createSocket(String host, int port, InetAddress localHost, int localPort)
                throws IOException {
            return tls12(delegate.createSocket(host, port, localHost, localPort));
        }
        @Override public Socket createSocket(InetAddress host, int port) throws IOException {
            return tls12(delegate.createSocket(host, port));
        }
        @Override public Socket createSocket(InetAddress address, int port,
                InetAddress localAddress, int localPort) throws IOException {
            return tls12(delegate.createSocket(address, port, localAddress, localPort));
        }
        @Override public Socket createSocket(Socket s, String host, int port, boolean autoClose)
                throws IOException {
            return tls12(delegate.createSocket(s, host, port, autoClose));
        }
    }
    private SSLContext cachedServerContext = null;

    private synchronized SSLContext serverSslContext() throws Exception {
        if (cachedServerContext != null) return cachedServerContext;
        TrustManager[] trustAll = new TrustManager[]{new X509TrustManager() {
            @Override public void checkClientTrusted(X509Certificate[] chain, String authType) {}
            @Override public void checkServerTrusted(X509Certificate[] chain, String authType) {}
            @Override public X509Certificate[] getAcceptedIssuers() { return new X509Certificate[0]; }
        }};
        SSLContext ctx = SSLContext.getInstance("TLS");
        ctx.init(clientKeyManagers(), trustAll, new SecureRandom());
        cachedServerContext = ctx;
        return cachedServerContext;
    }

    /**
     * TLS server connection over an already-peeked stream, via SSLEngine.
     * Android has no public SSLSocketFactory.createSocket(socket, consumed
     * stream) (hidden API), and layering an SSLSocket on the raw socket
     * after peeking loses the unread 0x16 ClientHello byte held in the
     * PushbackInputStream -- that broke every incoming HTTPS handshake
     * from official LocalSend (PC showed HTTP / "outgoing failed") while
     * phone->PC worked. SSLEngine reads from the peek stream, so no byte
     * is lost. Requests client auth (mTLS) like official LocalSend, but
     * does not require it, matching its trust-any-self-signed model.
     */
    private static class TlsConnection {
        final InputStream in;
        final OutputStream out;
        private final SSLEngine engine;
        private final InputStream netIn;
        private final OutputStream netOut;
        private final ByteBuffer netInBuf;
        private final ByteBuffer netOutBuf;
        private final ByteBuffer appInBuf;
        private boolean inboundDone = false;
        private byte[] pendingApp = null; // app bytes unwrapped during handshake
        private int pendingOff = 0;

        TlsConnection(SSLContext ctx, InputStream netIn, OutputStream netOut) throws Exception {
            this.netIn = netIn;
            this.netOut = netOut;
            engine = ctx.createSSLEngine();
            engine.setUseClientMode(false);
            engine.setWantClientAuth(true);
            if (Build.VERSION.SDK_INT >= 29) {
                try {
                    javax.net.ssl.SSLParameters params = engine.getSSLParameters();
                    // Select http/1.1 explicitly: rustls/hyper clients (official
                    // LocalSend on Windows) offer ALPN and may abort or assume
                    // h2 when the server selects nothing.
                    params.setApplicationProtocols(new String[]{"http/1.1"});
                    engine.setSSLParameters(params);
                } catch (Exception ignored) {}
            }
            try {
                engine.setEnabledProtocols(new String[]{"TLSv1.3", "TLSv1.2"});
            } catch (Exception ignored) {}
            int packet = Math.max(16384, engine.getSession().getPacketBufferSize());
            int app = Math.max(16384, engine.getSession().getApplicationBufferSize());
            netInBuf = ByteBuffer.allocate(packet + 1024);
            netOutBuf = ByteBuffer.allocate(packet + 1024);
            appInBuf = ByteBuffer.allocate(Math.max(app, 65536));
            appInBuf.flip(); // empty, ready to read
            handshake();
            in = new InputStream() {
                @Override public int read() throws IOException {
                    byte[] one = new byte[1];
                    int n = read(one, 0, 1);
                    return n == -1 ? -1 : (one[0] & 0xff);
                }
                public int read(byte[] b, int off, int len) throws IOException {
                    if (len == 0) return 0;
                    if (pendingApp != null && pendingOff < pendingApp.length) {
                        int n = Math.min(len, pendingApp.length - pendingOff);
                        System.arraycopy(pendingApp, pendingOff, b, off, n);
                        pendingOff += n;
                        if (pendingOff >= pendingApp.length) pendingApp = null;
                        return n;
                    }
                    while (!appInBuf.hasRemaining()) {
                        if (!fillApp()) return -1;
                    }
                    int n = Math.min(len, appInBuf.remaining());
                    appInBuf.get(b, off, n);
                    return n;
                }
            };
            out = new OutputStream() {
                @Override public void write(int b) throws IOException {
                    write(new byte[]{(byte) b}, 0, 1);
                }
                @Override public void write(byte[] b, int off, int len) throws IOException {
                    ByteBuffer src = ByteBuffer.wrap(b, off, len);
                    while (src.hasRemaining()) {
                        netOutBuf.clear();
                        SSLEngineResult r = engine.wrap(src, netOutBuf);
                        netOutBuf.flip();
                        while (netOutBuf.hasRemaining()) {
                            byte[] chunk = new byte[netOutBuf.remaining()];
                            netOutBuf.get(chunk);
                            netOut.write(chunk);
                        }
                        if (r.getStatus() == SSLEngineResult.Status.CLOSED)
                            throw new IOException("TLS closed");
                        if (r.bytesConsumed() == 0
                                && r.getStatus() == SSLEngineResult.Status.BUFFER_OVERFLOW)
                            throw new IOException("TLS wrap overflow");
                    }
                }
                @Override public void flush() throws IOException { netOut.flush(); }
            };
        }

        private boolean readNet() throws IOException {
            // netInBuf is in write mode; returns false on EOF
            if (!netInBuf.hasRemaining()) throw new IOException("TLS record too large");
            byte[] tmp = new byte[netInBuf.remaining()];
            int n = netIn.read(tmp, 0, tmp.length);
            if (n < 0) return false;
            netInBuf.put(tmp, 0, n);
            return true;
        }

        private void writeNet() throws IOException {
            netOutBuf.flip();
            while (netOutBuf.hasRemaining()) {
                byte[] chunk = new byte[netOutBuf.remaining()];
                netOutBuf.get(chunk);
                netOut.write(chunk);
            }
            netOut.flush();
            netOutBuf.clear();
        }

        private void handshake() throws Exception {
            engine.beginHandshake();
            ByteBuffer empty = ByteBuffer.allocate(0);
            ByteBuffer dummy = ByteBuffer.allocate(65536);
            SSLEngineResult.HandshakeStatus hs = engine.getHandshakeStatus();
            while (hs != SSLEngineResult.HandshakeStatus.FINISHED
                    && hs != SSLEngineResult.HandshakeStatus.NOT_HANDSHAKING) {
                switch (hs) {
                    case NEED_UNWRAP: {
                        netInBuf.flip();
                        dummy.clear();
                        SSLEngineResult r = engine.unwrap(netInBuf, dummy);
                        netInBuf.compact();
                        dummy.flip();
                        if (dummy.hasRemaining()) {
                            // Client sent its request coalesced with the
                            // Finished flight; keep those bytes instead of
                            // discarding them (dropping them hangs/reset
                            // the transfer).
                            byte[] extra = new byte[dummy.remaining()];
                            dummy.get(extra);
                            if (pendingApp == null) pendingApp = extra;
                            else {
                                byte[] merged = new byte[pendingApp.length + extra.length];
                                System.arraycopy(pendingApp, 0, merged, 0, pendingApp.length);
                                System.arraycopy(extra, 0, merged, pendingApp.length, extra.length);
                                pendingApp = merged;
                            }
                        }
                        hs = r.getHandshakeStatus();
                        if (r.getStatus() == SSLEngineResult.Status.BUFFER_UNDERFLOW) {
                            if (!readNet()) throw new IOException("EOF during TLS handshake");
                            hs = engine.getHandshakeStatus();
                            if (hs == SSLEngineResult.HandshakeStatus.NOT_HANDSHAKING
                                    || hs == SSLEngineResult.HandshakeStatus.FINISHED) break;
                            hs = SSLEngineResult.HandshakeStatus.NEED_UNWRAP;
                        } else if (r.getStatus() == SSLEngineResult.Status.CLOSED) {
                            throw new IOException("TLS handshake closed by peer");
                        }
                        break;
                    }
                    case NEED_WRAP: {
                        netOutBuf.clear();
                        SSLEngineResult r = engine.wrap(empty, netOutBuf);
                        writeNet();
                        hs = r.getHandshakeStatus();
                        break;
                    }
                    case NEED_TASK: {
                        Runnable task;
                        while ((task = engine.getDelegatedTask()) != null) task.run();
                        hs = engine.getHandshakeStatus();
                        break;
                    }
                    default:
                        hs = engine.getHandshakeStatus();
                        break;
                }
            }
        }

        /** Send TLS close_notify so the peer sees a clean EOF, not a reset. */
        void close() {
            try {
                engine.closeOutbound();
                ByteBuffer empty = ByteBuffer.allocate(0);
                for (int i = 0; i < 10 && !engine.isOutboundDone(); i++) {
                    netOutBuf.clear();
                    SSLEngineResult r = engine.wrap(empty, netOutBuf);
                    writeNet();
                    if (r.getStatus() == SSLEngineResult.Status.CLOSED) break;
                }
            } catch (Exception ignored) {}
        }

        /** Unwrap more app data into appInBuf; false at end of stream. */
        private boolean fillApp() throws IOException {
            if (inboundDone) return false;
            while (true) {
                netInBuf.flip();
                appInBuf.clear();
                SSLEngineResult r;
                try {
                    r = engine.unwrap(netInBuf, appInBuf);
                } finally {
                    netInBuf.compact();
                }
                appInBuf.flip();
                if (appInBuf.hasRemaining()) return true;
                if (r.getStatus() == SSLEngineResult.Status.CLOSED
                        || engine.isInboundDone()) {
                    inboundDone = true;
                    return false;
                }
                if (r.getStatus() == SSLEngineResult.Status.BUFFER_UNDERFLOW
                        || r.bytesConsumed() == 0) {
                    if (!readNet()) { inboundDone = true; return false; }
                }
                // TLS 1.3 post-handshake messages (session tickets) unwrap
                // to zero app bytes; loop to read the real request.
            }
        }
    }
    // ------------------------------------------------------------- services
    private void startServices() {
        if (running) return;
        running = true;
        try {
            WifiManager wifi = (WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE);
            if (wifi != null) {
                multicastLock = wifi.createMulticastLock("universal-send");
                multicastLock.setReferenceCounted(true);
                multicastLock.acquire();
            }
        } catch (Exception e) { Log.w(TAG, "multicast lock", e); }
        startAlternativeServers();
        pool.execute(new Runnable() { @Override public void run() { runHttpServer(); } });
        pool.execute(new Runnable() { @Override public void run() { runDiscovery(); } });
        pool.execute(new Runnable() {
            @Override public void run() {
                while (running) {
                    announceBurst();
                    try { Thread.sleep(15000); } catch (InterruptedException e) { return; }
                }
            }
        });
    }

    private void stopServices() {
        running = false;
        serverUp = false;
        try { if (serverSocket != null) serverSocket.close(); } catch (Exception ignored) {}
        closeAlternativeServers();
        try { if (multicastSocket != null) multicastSocket.close(); } catch (Exception ignored) {}
        try { if (multicastLock != null && multicastLock.isHeld()) multicastLock.release(); } catch (Exception ignored) {}
        log("Server stopped.");
    }
    private void restartServices() {
        stopServices();
        ui.postDelayed(new Runnable() {
            @Override public void run() { startServices(); announceBurst(); }
        }, 500);
    }

    @Override protected void onDestroy() {
        running = false;
        try { if (serverSocket != null) serverSocket.close(); } catch (Exception ignored) {}
        closeAlternativeServers();
        try { if (multicastSocket != null) multicastSocket.close(); } catch (Exception ignored) {}
        try { if (multicastLock != null && multicastLock.isHeld()) multicastLock.release(); } catch (Exception ignored) {}
        pool.shutdownNow();
        super.onDestroy();
    }

    private JSONObject infoJson(boolean announce) {
        JSONObject o = new JSONObject();
        try {
            o.put("alias", alias);
            o.put("version", "2.2");
            o.put("deviceModel", prefs.getString("deviceModel", Build.BRAND == null ? "Android" : Build.BRAND));
            o.put("deviceType", prefs.getString("deviceType", "mobile"));
            o.put("fingerprint", fingerprint);
            o.put("port", port);
            // We serve HTTPS (mTLS) on this same port and our fingerprint
            // is the certificate hash, so announce https like official
            // LocalSend. Announcing http made HTTPS peers ignore/mismatch
            // us for incoming transfers. Browser link stays plain HTTP.
            o.put("protocol", "https");
            o.put("download", true);
            o.put("announce", announce);
        } catch (Exception ignored) {}
        return o;
    }


    /** Real local IP addresses only, main (Wi-Fi) IP first.
     *  The web server binds the wildcard address on `port`, so every
     *  address returned here is genuinely served on that port.
     *  No hostname/.local guesses and no path variants: those did not
     *  resolve on the user's network. On a single-IP phone this
     *  honestly returns just the main IP and no alternatives. */
    private List<String> allLocalHosts() {
        List<String> hosts = new ArrayList<String>();
        String primary = localIp();
        if (primary != null && !"127.0.0.1".equals(primary)) hosts.add(primary);
        try {
            Enumeration<NetworkInterface> ifs = NetworkInterface.getNetworkInterfaces();
            while (ifs.hasMoreElements()) {
                NetworkInterface ni = ifs.nextElement();
                if (!ni.isUp() || ni.isLoopback() || ni.isVirtual()) continue;
                String name = ni.getName() == null ? "" : ni.getName().toLowerCase();
                // Skip VPN / cellular / tunnel interfaces: their IPs are
                // not reachable from another device on the local network.
                if (name.startsWith("tun") || name.startsWith("ppp")
                        || name.startsWith("rmnet") || name.startsWith("ccmni")
                        || name.startsWith("clat") || name.startsWith("dummy")) continue;
                Enumeration<InetAddress> addrs = ni.getInetAddresses();
                while (addrs.hasMoreElements()) {
                    InetAddress a = addrs.nextElement();
                    if (a.isLoopbackAddress() || a.isLinkLocalAddress()
                            || a.isMulticastAddress() || a.isAnyLocalAddress()) continue;
                    // IPv4 site-local (Wi-Fi/hotspot/Ethernet/USB tether)
                    // only. IPv6 link-local needs a zone id browsers
                    // cannot use, and global IPv6 is not a LAN link.
                    if (!(a instanceof Inet4Address) || !a.isSiteLocalAddress()) continue;
                    String h = a.getHostAddress();
                    if (h != null && !hosts.contains(h)) hosts.add(h);
                }
            }
        } catch (Exception ignored) {}
        if (hosts.isEmpty()) hosts.add("127.0.0.1");
        return hosts;
    }
    /** Planned alternative ports: the four ports right after the main
     *  port (wrapping below it if the main port is near 65535). */
    private List<Integer> plannedAltPorts() {
        List<Integer> ports = new ArrayList<Integer>();
        for (int i = 1; ports.size() < 4 && i <= 40; i++) {
            int cand = port + i;
            if (cand > 65535) cand = port - (i - (65535 - port));
            if (cand > 1024 && cand != port && !ports.contains(cand)) ports.add(cand);
        }
        return ports;
    }
    /** Bind the alternative-port listeners. Called from startServices;
     *  binding is quick, and doing it here means allWebLinks() can show
     *  the ports that are actually bound. If a planned port is taken by
     *  another app, the next free port is used instead, so the four
     *  alternative links always point at a live listener. */
    private void startAlternativeServers() {
        closeAlternativeServers();
        List<Integer> bound = new ArrayList<Integer>();
        List<Integer> candidates = plannedAltPorts();
        for (int extra = 5; candidates.size() < 24 && extra <= 40; extra++) {
            int cand = port + extra;
            if (cand <= 65535 && !candidates.contains(cand)) candidates.add(cand);
        }
        for (int cand : candidates) {
            if (bound.size() >= 4) break;
            try {
                final ServerSocket ss = new ServerSocket();
                ss.setReuseAddress(true);
                ss.bind(new java.net.InetSocketAddress(cand));
                altServerSockets.add(ss);
                bound.add(cand);
                pool.execute(new Runnable() {
                    @Override public void run() { runAlternativeServer(ss); }
                });
            } catch (Exception e) {
                Log.w(TAG, "alternative port " + cand + " unavailable: " + e.getMessage());
            }
        }
        altPorts = bound;
        if (!bound.isEmpty()) log("Alternative web links listening on ports " + bound + ".");
    }
    private void runAlternativeServer(ServerSocket ss) {
        try {
            while (running && !ss.isClosed()) {
                final Socket socket = ss.accept();
                pool.execute(new Runnable() {
                    @Override public void run() { handleClient(socket); }
                });
            }
        } catch (Exception e) {
            if (running && !ss.isClosed())
                Log.w(TAG, "alternative server error: " + e.getMessage());
        }
    }
    private void closeAlternativeServers() {
        synchronized (altServerSockets) {
            for (ServerSocket ss : altServerSockets) {
                try { ss.close(); } catch (Exception ignored) {}
            }
            altServerSockets.clear();
        }
        altPorts = new ArrayList<Integer>();
    }
    /** Total 5 working links, all on the same local IP: the main
     *  LocalSend-compatible link first (main port), then four
     *  alternative links on the alternative ports the server is
     *  actually listening on, serving the same web page. */
    private List<String> allWebLinks() {
        List<String> links = new ArrayList<String>();
        String ip = localIp();
        links.add("http://" + ip + ":" + port);
        List<Integer> ports = altPorts;
        if (ports == null || ports.isEmpty()) ports = plannedAltPorts();
        for (int p : ports) {
            if (links.size() >= 5) break;
            String l = "http://" + ip + ":" + p;
            if (!links.contains(l)) links.add(l);
        }
        return links;
    }
    /** Register a fresh set of link cards WITHOUT resetting which links
     *  are active: reopening the panel shows the exact same active /
     *  deactivated state the user left. First ever use: main link active.
     *  Active ports are persisted, so the state also survives restarts
     *  and IP changes (links are rebuilt on the current IP). */
    private void resetLinkCards(String mainLink) {
        linkCardViews.clear(); linkCardUrls.clear(); linkActiveBadges.clear();
        String prefix = mainLink.substring(0, mainLink.lastIndexOf(':') + 1);
        if (!activeLinksLoaded) {
            activeLinksLoaded = true;
            if (prefs != null && prefs.contains("activeLinkPorts")) {
                String csv = prefs.getString("activeLinkPorts", "");
                if (csv != null && csv.length() > 0) {
                    for (String part : csv.split(",")) {
                        try { activeWebLinks.add(prefix + Integer.parseInt(part.trim())); }
                        catch (Exception ignored) {}
                    }
                }
                String last = prefs.getString("lastActiveLinkPort", "");
                if (last != null && last.length() > 0) lastActiveWebLink = prefix + last;
            } else {
                activeWebLinks.add(mainLink);
                lastActiveWebLink = mainLink;
                persistActiveLinks();
            }
        } else {
            // Rebuild active links on the current IP, keeping ports.
            java.util.Set<String> remapped = new java.util.LinkedHashSet<String>();
            synchronized (activeWebLinks) {
                for (String u : activeWebLinks) remapped.add(prefix + portOf(u));
                activeWebLinks.clear(); activeWebLinks.addAll(remapped);
            }
            if (lastActiveWebLink != null)
                lastActiveWebLink = prefix + portOf(lastActiveWebLink);
        }
    }
    private String portOf(String url) {
        int i = url == null ? -1 : url.lastIndexOf(':');
        return i >= 0 ? url.substring(i + 1) : String.valueOf(port);
    }
    private void persistActiveLinks() {
        if (prefs == null) return;
        StringBuilder csv = new StringBuilder();
        java.util.List<String> snapshot;
        synchronized (activeWebLinks) { snapshot = new ArrayList<String>(activeWebLinks); }
        for (String u : snapshot) {
            if (csv.length() > 0) csv.append(',');
            csv.append(portOf(u));
        }
        prefs.edit().putString("activeLinkPorts", csv.toString())
                .putString("lastActiveLinkPort",
                        lastActiveWebLink == null ? "" : portOf(lastActiveWebLink))
                .apply();
    }
    /** Link used by Show QR Code / Copy Link: most recently activated
     *  link that is still active, else any active link, else fallback. */
    private String primaryActiveLink(String fallback) {
        if (lastActiveWebLink != null && activeWebLinks.contains(lastActiveWebLink))
            return lastActiveWebLink;
        synchronized (activeWebLinks) {
            for (String u : activeWebLinks) return u;
        }
        return fallback;
    }
    /** Is the web link on this port currently active? Deactivated
     *  links really stop serving the web page (LocalSend API routes on
     *  the main port are never gated, so app-to-app transfer keeps
     *  working). Before the panel is ever opened, the main link is
     *  active by default; a saved choice is always respected. */
    private boolean isLinkPortActive(int localPort) {
        if (!activeLinksLoaded) {
            if (prefs != null && prefs.contains("activeLinkPorts")) {
                String csv = prefs.getString("activeLinkPorts", "");
                if (csv != null && csv.length() > 0) {
                    for (String part : csv.split(","))
                        if (String.valueOf(localPort).equals(part.trim())) return true;
                }
                return false;
            }
            return localPort == port;
        }
        synchronized (activeWebLinks) {
            for (String u : activeWebLinks)
                if (String.valueOf(localPort).equals(portOf(u))) return true;
        }
        return false;
    }
    private TextView activeLinkBadge() {
        TextView b = text("Active", 10, onAccent, fontSemi);
        b.setBackground(rounded(accentSoft, 999));
        b.setPadding(dp(7), dp(1), dp(7), dp(1));
        b.setVisibility(View.GONE);
        return b;
    }
    private void registerLinkCard(View cardView, String url, View badge) {
        linkCardViews.add(cardView); linkCardUrls.add(url); linkActiveBadges.add(badge);
        refreshLinkHighlights();
    }
    /** Activate one link WITHOUT deactivating the others: several
     *  ports/links stay active simultaneously. */
    private void setActiveWebLink(String url) {
        if (url == null) return;
        activeWebLinks.add(url);
        lastActiveWebLink = url;
        persistActiveLinks();
        refreshLinkHighlights();
    }
    /** Tap a link: toggle only that link. Active -> grey deactivated;
     *  inactive -> active + copied. Other links are untouched. */
    private void toggleActiveWebLink(String url) {
        if (url != null && activeWebLinks.contains(url)) {
            activeWebLinks.remove(url);
            if (url.equals(lastActiveWebLink)) lastActiveWebLink = null;
            persistActiveLinks();
            refreshLinkHighlights();
            toast("Link deactivated");
        } else {
            setActiveWebLink(url);
            copyToClipboard(url); toast("Link copied");
        }
    }
    private void refreshLinkHighlights() {
        for (int i = 0; i < linkCardViews.size(); i++) {
            boolean active = linkCardUrls.get(i) != null && activeWebLinks.contains(linkCardUrls.get(i));
            View c = linkCardViews.get(i);
            if (active) {
                // Distinct highlight: stronger accent fill, thick accent
                // outline, raised elevation, visible Active badge.
                c.setBackground(roundedStroke(blend(card, accentSoft, dark ? 0.38f : 0.26f), 18, accentSoft, 2));
                c.setElevation(dp(5));
            } else {
                // Deactivated / inactive: plain grey default, no accent.
                c.setBackground(roundedStroke(blend(card, muted, dark ? 0.10f : 0.06f), 18, blend(muted, card, 0.45f), 1));
                c.setElevation(dp(1));
            }
            if (c instanceof LinearLayout) {
                LinearLayout ll = (LinearLayout) c;
                for (int j = 0; j < ll.getChildCount(); j++) {
                    View ch = ll.getChildAt(j);
                    if ("linkIcon".equals(ch.getTag()))
                        ch.setBackground(rounded(active ? accentSoft : muted, 999));
                }
            }
            View badge = linkActiveBadges.get(i);
            if (badge != null) badge.setVisibility(active ? View.VISIBLE : View.GONE);
        }
    }
    /** Expandable "Alternative Links": card tap activates/copies only;
     *  QR opens only from the side QR button. List scrolls in a capped
     *  area so panel footer buttons are never hidden. */
    private View alternativeLinksSection(final List<String> links) {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        final LinearLayout bodyInner = new LinearLayout(this);
        bodyInner.setOrientation(LinearLayout.VERTICAL);
        final ScrollView body = new ScrollView(this);
        body.setFillViewport(false);
        body.setVerticalScrollBarEnabled(true);
        body.addView(bodyInner);
        body.setLayoutParams(lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(228)));
        body.setVisibility(View.GONE);
        final int altCount = Math.min(4, Math.max(0, links.size() - 1));
        View head = outlineButton(IC_LINK, "Alternative Links (" + altCount + ")", new Action() {
            @Override public void run() {
                body.setVisibility(body.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE);
            }
        });
        LinearLayout headRow = new LinearLayout(this);
        headRow.setGravity(Gravity.CENTER); headRow.setPadding(0, dp(8), 0, dp(4));
        headRow.addView(head); wrap.addView(headRow);
        for (int i = 1; i <= altCount; i++) {
            final String alt = links.get(i);
            LinearLayout cardRow = new LinearLayout(this);
            cardRow.setOrientation(LinearLayout.HORIZONTAL);
            cardRow.setGravity(Gravity.CENTER_VERTICAL);
            cardRow.setBackground(roundedStroke(blend(card, accentSoft, dark ? 0.14f : 0.08f), 18, blend(muted, accentSoft, 0.35f), 1));
            cardRow.setPadding(dp(12), dp(12), dp(8), dp(12));
            cardRow.setElevation(dp(2));
            cardRow.setLayoutParams(lpM(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 4, 0, 4));
            TextView badge = icon(IC_LINK, 20, onAccent);
            badge.setTag("linkIcon"); badge.setBackground(rounded(muted, 999));
            badge.setLayoutParams(lp(dp(36), dp(36)));
            cardRow.addView(badge);
            LinearLayout texts = new LinearLayout(this);
            texts.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams tp = lp(0, ViewGroup.LayoutParams.WRAP_CONTENT);
            tp.weight = 1f; tp.setMargins(dp(12), 0, dp(4), 0);
            texts.setLayoutParams(tp);
            LinearLayout titleRow = new LinearLayout(this);
            titleRow.setGravity(Gravity.CENTER_VERTICAL);
            titleRow.addView(text("Alternative " + i, 13, ink, fontSemi));
            View altBadge = activeLinkBadge();
            LinearLayout.LayoutParams abLp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            abLp.setMargins(dp(8), 0, 0, 0); altBadge.setLayoutParams(abLp);
            titleRow.addView(altBadge);
            texts.addView(titleRow);
            TextView altLink = text(alt, 12, muted, fontReg);
            altLink.setSingleLine(true);
            altLink.setEllipsize(android.text.TextUtils.TruncateAt.END);
            texts.addView(altLink);
            cardRow.addView(texts);
            TextView copyIc = icon(IC_COPY, 20, muted); copyIc.setPadding(dp(8), dp(8), dp(8), dp(8));
            pressable(copyIc);
            copyIc.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    setActiveWebLink(alt); copyToClipboard(alt); toast("Link copied");
                }
            });
            cardRow.addView(copyIc);
            TextView qrIc = icon(IC_QR, 20, muted); qrIc.setPadding(dp(8), dp(8), dp(8), dp(8));
            pressable(qrIc);
            qrIc.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    setActiveWebLink(alt); showQrDialog(alt, "Alternative Link");
                }
            });
            cardRow.addView(qrIc);
            pressable(cardRow);
            cardRow.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { toggleActiveWebLink(alt); }
            });
            registerLinkCard(cardRow, alt, altBadge);
            bodyInner.addView(cardRow);
        }
        if (altCount == 0) {
            TextView none = text("No alternative link right now \u2014 the main link above is the working one.", 12, muted, fontReg);
            none.setPadding(dp(12), dp(10), dp(12), dp(10));
            bodyInner.addView(none);
        }
        wrap.addView(body);
        return wrap;
    }
    private View webLinkCard(final String label, final String link) {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setLayoutParams(lpM(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 8));
        LinearLayout labRow = new LinearLayout(this);
        labRow.setGravity(Gravity.CENTER_VERTICAL);
        labRow.setPadding(dp(4), 0, 0, dp(4));
        TextView lab = text(label, 12, accentSoft, fontSemi);
        labRow.addView(lab);
        View mainBadge = activeLinkBadge();
        LinearLayout.LayoutParams mbLp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mbLp.setMargins(dp(8), 0, 0, 0); mainBadge.setLayoutParams(mbLp);
        labRow.addView(mainBadge);
        wrap.addView(labRow);
        LinearLayout linkCard = new LinearLayout(this);
        linkCard.setOrientation(LinearLayout.HORIZONTAL);
        linkCard.setGravity(Gravity.CENTER_VERTICAL);
        linkCard.setBackground(rounded(card, 16));
        linkCard.setPadding(dp(16), dp(12), dp(10), dp(12));
        TextView linkText = text(link, 14, ink, fontReg);
        linkText.setLayoutParams(lp(0, ViewGroup.LayoutParams.WRAP_CONTENT));
        ((LinearLayout.LayoutParams) linkText.getLayoutParams()).weight = 1f;
        linkText.setTextIsSelectable(true);
        linkCard.addView(linkText);
        TextView copy = icon(IC_COPY, 22, ink); copy.setPadding(dp(8), dp(6), dp(8), dp(6));
        pressable(copy);
        copy.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { setActiveWebLink(link); copyToClipboard(link); toast("Link copied"); }
        });
        TextView qr = icon(IC_QR, 22, ink); qr.setPadding(dp(8), dp(6), dp(8), dp(6));
        pressable(qr);
        qr.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { setActiveWebLink(link); showQrDialog(link); }
        });
        TextView open = icon(IC_MONITOR, 22, ink); open.setPadding(dp(8), dp(6), dp(8), dp(6));
        pressable(open);
        open.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { openUrl(link); }
        });
        linkCard.addView(copy); linkCard.addView(qr); linkCard.addView(open);
        pressable(linkCard);
        linkCard.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { toggleActiveWebLink(link); }
        });
        registerLinkCard(linkCard, link, mainBadge);
        wrap.addView(linkCard);
        return wrap;
    }

    private String localIp() {
        try {
            Enumeration<NetworkInterface> ifs = NetworkInterface.getNetworkInterfaces();
            String fallback = null;
            while (ifs.hasMoreElements()) {
                NetworkInterface ni = ifs.nextElement();
                if (!ni.isUp() || ni.isLoopback()) continue;
                Enumeration<InetAddress> addrs = ni.getInetAddresses();
                while (addrs.hasMoreElements()) {
                    InetAddress a = addrs.nextElement();
                    if (a instanceof Inet4Address && !a.isLoopbackAddress()) {
                        if (a.isSiteLocalAddress()) return a.getHostAddress();
                        fallback = a.getHostAddress();
                    }
                }
            }
            if (fallback != null) return fallback;
        } catch (Exception ignored) {}
        return "127.0.0.1";
    }

    // ------------------------------------------------------------ discovery
    private void runDiscovery() {
        try {
            multicastSocket = new MulticastSocket(null);
            multicastSocket.setReuseAddress(true);
            multicastSocket.bind(new java.net.InetSocketAddress(port));
            InetAddress group = InetAddress.getByName(MULTICAST);
            try {
                NetworkInterface wifiIf = wifiInterface();
                if (wifiIf != null) {
                    multicastSocket.setNetworkInterface(wifiIf);
                    multicastSocket.joinGroup(
                            new java.net.InetSocketAddress(group, port), wifiIf);
                } else {
                    multicastSocket.joinGroup(group);
                }
            } catch (Exception e) {
                Log.w(TAG, "multicast join on wifi interface", e);
                multicastSocket.joinGroup(group);
            }
            log("Discovery listening on " + MULTICAST + ":" + port);
            announceBurst();
            byte[] buf = new byte[8192];
            while (running) {
                DatagramPacket packet = new DatagramPacket(buf, buf.length);
                multicastSocket.receive(packet);
                String msg = new String(packet.getData(), packet.getOffset(), packet.getLength(), UTF8);
                try {
                    JSONObject o = new JSONObject(msg);
                    String fp = o.optString("fingerprint", "");
                    if (fp.equals(fingerprint)) continue; // ourselves
                    String ip = packet.getAddress().getHostAddress();
                    boolean isNew = addDevice(o, ip);
                    if (isNew) log("Found device: " + o.optString("alias", ip) + " (" + ip + ")");
                    if (o.optBoolean("announce", false)) {
                        long now = System.currentTimeMillis();
                        if (now - lastMulticastReply > 1500) {
                            lastMulticastReply = now;
                            sendMulticast(infoJson(false));
                        }
                        // LocalSend peers also expect an HTTP register so they learn about us.
                        final Device peer = devices.get(fp.length() > 0 ? fp : ip + ":" + o.optInt("port", port));
                        if (peer != null && now - peer.lastRegister > 10000) {
                            peer.lastRegister = now;
                            pool.execute(new Runnable() {
                                @Override public void run() { registerWith(peer); }
                            });
                        }
                    }
                } catch (Exception e) {
                    Log.w(TAG, "discovery parse: " + msg, e);
                }
            }
        } catch (Exception e) {
            if (running) log("Discovery error: " + e.getMessage());
        }
    }

    private NetworkInterface wifiInterface() {
        try {
            String ip = localIp();
            Enumeration<NetworkInterface> ifs = NetworkInterface.getNetworkInterfaces();
            NetworkInterface fallback = null;
            while (ifs.hasMoreElements()) {
                NetworkInterface ni = ifs.nextElement();
                if (!ni.isUp() || ni.isLoopback() || !ni.supportsMulticast()) continue;
                Enumeration<InetAddress> addrs = ni.getInetAddresses();
                while (addrs.hasMoreElements()) {
                    InetAddress a = addrs.nextElement();
                    if (a instanceof Inet4Address && ip.equals(a.getHostAddress())) return ni;
                    if (a instanceof Inet4Address && a.isSiteLocalAddress()) fallback = ni;
                }
            }
            return fallback;
        } catch (Exception e) { return null; }
    }

    private void sendMulticast(JSONObject o) {
        try {
            byte[] data = o.toString().getBytes(UTF8);
            DatagramPacket p = new DatagramPacket(data, data.length, InetAddress.getByName(MULTICAST), port);
            if (multicastSocket != null && !multicastSocket.isClosed()) {
                multicastSocket.send(p);
            } else {
                MulticastSocket s = new MulticastSocket();
                s.send(p);
                s.close();
            }
        } catch (Exception e) { Log.w(TAG, "announce", e); }
    }

    private void announceBurst() {
        pool.execute(new Runnable() {
            @Override public void run() {
                for (int i = 0; i < 3 && running; i++) {
                    sendMulticast(infoJson(true));
                    try { Thread.sleep(300); } catch (InterruptedException e) { return; }
                }
                ui.post(new Runnable() { @Override public void run() { onDevicesChanged(); } });
            }
        });
    }

    /** Returns true if this is a newly seen device. */
    private boolean addDevice(JSONObject o, String ip) {
        if (o == null || ip == null) return false;
        String fp = o.optString("fingerprint", "");
        if (fp.equals(fingerprint)) return false;
        String key = fp.length() > 0 ? fp : ip + ":" + o.optInt("port", port);
        Device d = devices.get(key);
        boolean isNew = d == null;
        if (isNew) { d = new Device(); d.checked = false; }
        d.alias = o.optString("alias", ip);
        d.ip = ip;
        d.model = o.optString("deviceModel", "");
        d.type = o.optString("deviceType", "");
        d.fingerprint = fp;
        d.port = o.optInt("port", port);
        d.protocol = o.optString("protocol", "http");
        d.version = o.optString("version", "");
        if (!"https".equalsIgnoreCase(d.protocol)) d.protocol = "http";
        d.lastSeen = System.currentTimeMillis();
        devices.put(key, d);
        ui.post(new Runnable() { @Override public void run() { onDevicesChanged(); } });
        return isNew;
    }

    private void registerWith(Device peer) {
        try {
            String url = peer.protocol + "://" + peer.ip + ":" + peer.port + "/api/localsend/v2/register";
            byte[] body = infoJson(false).toString().getBytes(UTF8);
            HttpURLConnection c = openConnection(url, 4000, 4000, peer.fingerprint);
            c.setRequestMethod("POST");
            c.setDoOutput(true);
            c.setRequestProperty("Content-Type", "application/json");
            c.setFixedLengthStreamingMode(body.length);
            OutputStream out = c.getOutputStream();
            out.write(body);
            out.close();
            int code = c.getResponseCode();
            if (code >= 200 && code < 300) {
                String resp = readAllString(c.getInputStream());
                if (resp.length() > 0) addDevice(new JSONObject(resp), peer.ip);
            }
            c.disconnect();
        } catch (Exception e) {
            Log.w(TAG, "register with " + peer.ip + " failed: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------ HTTP server
    private void runHttpServer() {
        try {
            serverSocket = new ServerSocket();
            serverSocket.setReuseAddress(true);
            serverSocket.bind(new java.net.InetSocketAddress(port));
            serverUp = true;
            log("Server listening on port " + port + ".");
            while (running) {
                final Socket socket = serverSocket.accept();
                pool.execute(new Runnable() {
                    @Override public void run() { handleClient(socket); }
                });
            }
        } catch (Exception e) {
            serverUp = false;
            if (running) {
                log("Server error: " + e.getMessage() + " (is port " + port + " already used by LocalSend?)");
                toast("Could not start server on port " + port);
            }
        }
    }

    private void handleClient(Socket socket) {
        activeRecvSockets.add(socket);
        TlsConnection tls = null;
        java.io.PushbackInputStream peek = null;
        try {
            socket.setTcpNoDelay(true);
            socket.setSoTimeout(120000);
            // Same port serves plain HTTP (browser link) and HTTPS/mTLS
            // (official LocalSend sending to us): sniff the first byte,
            // 0x16 is a TLS ClientHello, anything else is an HTTP method.
            peek = new java.io.PushbackInputStream(socket.getInputStream(), 1);
            int first = peek.read();
            if (first < 0) return;
            peek.unread(first);
            InputStream rawIn;
            OutputStream out;
            if (first == 0x16) {
                // SSLEngine over the peek stream: no ClientHello byte lost
                // (see TlsConnection). This is the PC->phone HTTPS path.
                tls = new TlsConnection(serverSslContext(), peek, socket.getOutputStream());
                rawIn = tls.in;
                out = tls.out;
            } else {
                rawIn = peek;
                out = socket.getOutputStream();
            }
            BufferedInputStream in = new BufferedInputStream(rawIn, 65536);
            String remoteIp = socket.getInetAddress() == null ? "" : socket.getInetAddress().getHostAddress();

            // Keep-alive loop: official LocalSend (hyper/rustls) pools the
            // connection and sends prepare-upload and then upload over it.
            // Answering one request and then abruptly closing the socket
            // (no TLS close_notify, unread bytes in the receive buffer)
            // makes Windows report the next request as "connection
            // forcibly closed by the remote host (os error 10054)".
            boolean firstRequest = true;
            while (true) {
                if (!firstRequest) socket.setSoTimeout(30000); // idle pooled conn
                String requestLine = readLine(in);
                if (requestLine == null || requestLine.length() == 0) break;
                firstRequest = false;
                socket.setSoTimeout(300000);
                String[] parts = requestLine.split(" ");
                String method = parts.length > 0 ? parts[0].toUpperCase(Locale.US) : "GET";
                String target = parts.length > 1 ? parts[1] : "/";
                String httpVersion = parts.length > 2 ? parts[2] : "HTTP/1.1";
                Map<String, String> headers = new HashMap<String, String>();
                String line;
                while ((line = readLine(in)) != null && line.length() > 0) {
                    int idx = line.indexOf(':');
                    if (idx > 0) headers.put(line.substring(0, idx).trim().toLowerCase(Locale.US),
                            line.substring(idx + 1).trim());
                }
                String connHdr = headers.get("connection");
                boolean keepAlive = "HTTP/1.0".equalsIgnoreCase(httpVersion)
                        ? (connHdr != null && connHdr.toLowerCase(Locale.US).contains("keep-alive"))
                        : (connHdr == null || !connHdr.toLowerCase(Locale.US).contains("close"));
                connKeepAlive.set(Boolean.valueOf(keepAlive));
                String expect = headers.get("expect");
                if (expect != null && expect.toLowerCase(Locale.US).contains("100-continue")) {
                    out.write("HTTP/1.1 100 Continue\r\n\r\n".getBytes(UTF8));
                    out.flush();
                }
                String path = target;
                String query = "";
                int q = target.indexOf('?');
                if (q >= 0) { path = target.substring(0, q); query = target.substring(q + 1); }
                Map<String, String> params = parseQuery(query);
                InputStream body = bodyStream(in, headers);
                try {
                    boolean webPath = "/".equals(path) || path.startsWith("/web-");
                    if (webPath && !isLinkPortActive(socket.getLocalPort())) {
                        // Deactivated link: web page/download/upload off
                        // on this port only. Other active links and the
                        // LocalSend API keep working.
                        drainQuietly(body);
                        connKeepAlive.set(Boolean.FALSE);
                        respond(out, 403, "text/html; charset=utf-8",
                                ("<!doctype html><html><head><meta name=\"viewport\" content=\"width=device-width,initial-scale=1\"><title>Universal Send</title></head>"
                                + "<body style=\"font-family:sans-serif;text-align:center;padding:48px 20px\">"
                                + "<h2>This link is deactivated</h2><p>Activate it in Universal Send to use this link.</p></body></html>").getBytes(UTF8));
                        out.flush();
                        break;
                    } else if ("OPTIONS".equals(method)) {
                        drainQuietly(body);
                        respond(out, 200, "text/plain", "OK".getBytes(UTF8));
                    } else if ("/".equals(path) && "GET".equals(method)) {
                        drainQuietly(body);
                        respond(out, 200, "text/html; charset=utf-8", webPage().getBytes(UTF8));
                    } else if ("/web-dl-status".equals(path) && "GET".equals(method)) {
                        drainQuietly(body);
                        String tok = params.get("t");
                        respond(out, 200, "text/plain",
                                (tok != null && webDlDone.contains(tok) ? "1" : "0").getBytes(UTF8));
                    } else if ("/web-download".equals(path) && "GET".equals(method)) {
                        drainQuietly(body);
                        handleWebDownload(params, out, remoteIp);
                    } else if ("/web-download-all".equals(path) && "GET".equals(method)) {
                        drainQuietly(body);
                        handleWebDownloadAll(params, out, remoteIp);
                    } else if ("/web-upload".equals(path) && "POST".equals(method)) {
                        handleWebUpload(body, headers, out, remoteIp);
                    } else if ("/api/localsend/v2/info".equals(path)) {
                        drainQuietly(body);
                        respondJson(out, 200, infoJson(false));
                    } else if ("/api/localsend/v2/register".equals(path) && "POST".equals(method)) {
                        String text = new String(readAll(body, 1024 * 1024), UTF8);
                        if (text.trim().length() > 0) {
                            try {
                                JSONObject o = new JSONObject(text);
                                JSONObject info = o.has("info") ? o.optJSONObject("info") : o;
                                if (info != null && addDevice(info, remoteIp)) {
                                    log("Found device: " + info.optString("alias", remoteIp) + " (" + remoteIp + ")");
                                }
                            } catch (Exception e) { Log.w(TAG, "register parse", e); }
                        }
                        respondJson(out, 200, infoJson(false));
                    } else if ("/api/localsend/v2/prepare-upload".equals(path) && "POST".equals(method)) {
                        handlePrepareUpload(body, out, remoteIp, params);
                    } else if ("/api/localsend/v2/upload".equals(path) && "POST".equals(method)) {
                        handleUpload(body, headers, params, out, remoteIp);
                    } else if ("/api/localsend/v2/cancel".equals(path)) {
                        drainQuietly(body);
                        String sid = params.get("sessionId");
                        if (sid != null) sessions.remove(sid);
                        log("Transfer cancelled by " + remoteIp);
                        respondJson(out, 200, new JSONObject());
                        out.flush();
                        // Remote side cancelled: show the cancelled
                        // animation on this side right away.
                        if (sid != null && sid.equals(activeSendSessionId)) {
                            cancelSending(false);
                        } else if (sid != null && sid.equals(activeRecvSessionId)) {
                            cancelReceiving(false);
                        }
                    } else {
                        drainQuietly(body);
                        respond(out, 404, "text/plain", "Not found".getBytes(UTF8));
                    }
                } catch (Exception e) {
                    if (recvCancelled) break; // we aborted it ourselves
                    // Never just drop the socket mid-request: that is exactly
                    // the 10054 reset the sender reports. Drain what is left
                    // of the body, answer 500, then close gracefully.
                    Log.w(TAG, "client request " + method + " " + path, e);
                    log("Receive error (" + method + " " + path + "): " + e.getMessage());
                    try { socket.setSoTimeout(10000); drainQuietly(body); } catch (Exception ignored) {}
                    connKeepAlive.set(Boolean.FALSE);
                    try { respond(out, 500, "text/plain",
                            ("Error: " + e.getMessage()).getBytes(UTF8)); } catch (Exception ignored) {}
                    out.flush();
                    break;
                }
                out.flush();
                if (!keepAlive) break;
            }
        } catch (Exception e) {
            Log.w(TAG, "client", e);
        } finally {
            activeRecvSockets.remove(socket);
            connKeepAlive.remove();
            // Graceful close: TLS close_notify, FIN, then drain anything the
            // peer already sent. Closing a socket with unread received data
            // makes the kernel send RST instead of FIN, which can discard
            // our response and shows up as os error 10054 on Windows.
            try { if (tls != null) tls.close(); } catch (Exception ignored) {}
            try { socket.shutdownOutput(); } catch (Exception ignored) {}
            try {
                socket.setSoTimeout(1500);
                InputStream drainIn = peek != null ? peek : socket.getInputStream();
                byte[] buf = new byte[16384];
                long deadline = System.currentTimeMillis() + 2000;
                while (System.currentTimeMillis() < deadline && drainIn.read(buf) != -1) { /* drain */ }
            } catch (Exception ignored) {}
            try { socket.close(); } catch (Exception ignored) {}
        }
    }

    private void handlePrepareUpload(InputStream body, OutputStream out, String remoteIp, Map<String, String> params) throws Exception {
        String text = new String(readAll(body, 4 * 1024 * 1024), UTF8);
        if (pref("requirePin", false)) {
            String expected = prefs.getString("pin", "");
            String given = params == null ? null : params.get("pin");
            if (expected.length() > 0 && !expected.equals(given)) {
                log("Rejected transfer from " + remoteIp + ": PIN required or incorrect.");
                respond(out, 401, "text/plain", "PIN required".getBytes(UTF8));
                return;
            }
        }
        JSONObject req = new JSONObject(text);
        JSONObject info = req.optJSONObject("info");
        if (info != null) addDevice(info, remoteIp);
        String sender = info == null ? remoteIp : info.optString("alias", remoteIp);
        JSONObject files = req.optJSONObject("files");
        Session session = new Session();
        session.id = UUID.randomUUID().toString();
        JSONObject tokens = new JSONObject();
        int count = 0;
        if (files != null) {
            Iterator<String> keys = files.keys();
            while (keys.hasNext()) {
                String fileId = keys.next();
                JSONObject f = files.optJSONObject(fileId);
                if (f == null) continue;
                FileMeta m = new FileMeta();
                m.id = f.optString("id", fileId);
                m.fileName = sanitize(f.optString("fileName", "file"));
                m.size = f.optLong("size", 0);
                m.fileType = f.optString("fileType", "application/octet-stream");
                m.preview = f.isNull("preview") ? null : f.optString("preview", null);
                m.token = UUID.randomUUID().toString();
                session.files.put(m.id, m);
                tokens.put(m.id, m.token);
                count++;
                log("Incoming from " + sender + ": " + m.fileName + " (" + humanSize(m.size) + ")");
                if (m.preview != null && m.preview.length() > 0 && isText(m.fileType, m.fileName)) {
                    log("Text message from " + sender + ":\n" + m.preview);
                }
            }
        }
        boolean autoAccept = pref("quickSave", false);
        if (!autoAccept && pref("quickSaveFav", false)) {
            for (String fav : prefs.getStringSet("favorites", new HashSet<String>())) {
                if (fav.startsWith(remoteIp + ":")) { autoAccept = true; break; }
            }
        }
        if (!autoAccept && count > 0) {
            final CountDownLatch latch = new CountDownLatch(1);
            final boolean[] accepted = {false};
            final String senderName = sender;
            final int fileCount = count;
            ui.post(new Runnable() {
                @Override public void run() {
                    LinearLayout box = dialogBox("Incoming files");
                    box.addView(text(senderName + " wants to send you " + fileCount + " item(s). Accept?", 14, ink, fontReg));
                    final AlertDialog dialog = showDialog(box, "Accept", new Action() {
                        @Override public void run() { accepted[0] = true; latch.countDown(); }
                    });
                    dialog.setOnDismissListener(new android.content.DialogInterface.OnDismissListener() {
                        @Override public void onDismiss(android.content.DialogInterface d) { latch.countDown(); }
                    });
                }
            });
            try { latch.await(60, TimeUnit.SECONDS); } catch (InterruptedException ignored) {}
            if (!accepted[0]) {
                log("Declined transfer from " + sender);
                respond(out, 403, "text/plain", "Declined".getBytes(UTF8));
                return;
            }
        }
        sessions.put(session.id, session);
        activeRecvSessionId = session.id;
        Device snd = new Device();
        snd.alias = sender;
        snd.ip = remoteIp;
        snd.port = info == null ? 53317 : info.optInt("port", 53317);
        snd.protocol = info == null ? "https" : info.optString("protocol", "https");
        snd.fingerprint = info == null ? null : info.optString("fingerprint", null);
        lastRecvSender = snd;
        JSONObject resp = new JSONObject();
        resp.put("sessionId", session.id);
        resp.put("files", tokens);
        respondJson(out, 200, resp);
        if (count > 0) { long tot=0; for (FileMeta fm2: session.files.values()) tot+=Math.max(0,fm2.size);
            showRecvOverlay(sender, count, tot); }
    }

    private void handleUpload(InputStream body, Map<String, String> headers,
                              Map<String, String> params, OutputStream out, String remoteIp) throws Exception {
        String sessionId = params.get("sessionId");
        String fileId = params.get("fileId");
        String token = params.get("token");
        FileMeta meta = null;
        Session session = sessionId == null ? null : sessions.get(sessionId);
        if (session != null && fileId != null) meta = session.files.get(fileId);
        if (meta == null || token == null || !token.equals(meta.token)) {
            drainQuietly(body);
            respond(out, 403, "text/plain", "Invalid token".getBytes(UTF8));
            return;
        }
        String fileName = meta != null ? meta.fileName : "received-" + System.currentTimeMillis();
        String mime = meta != null && meta.fileType != null ? meta.fileType : headers.get("content-type");
        if (mime == null || mime.length() == 0) mime = guessMime(fileName);
        // LocalSend fileType may be a bare extension like "txt"/"png"
        if (!mime.contains("/")) mime = guessMime(fileName);
        long declared = meta != null ? meta.size : -1;
        boolean textLike = isText(mime, fileName);
        recvTransferActive = true;
        SavedFile saved;
        try {
            saved = saveStream(body, fileName, mime, textLike && (declared < 0 || declared <= 2 * 1024 * 1024), declared);
        } finally { recvTransferActive = false; }
        if (declared > 0 && saved.size != declared) {
            log("Incomplete upload " + saved.name + ": got " + saved.size + " of " + declared + " bytes");
            respond(out, 500, "text/plain", "Incomplete upload".getBytes(UTF8));
            return;
        }
        addHistory("Received " + saved.name + " from " + remoteIp);
        log("Saved " + saved.name + " (" + humanSize(saved.size) + ") to " + saved.location + " from " + remoteIp);
        toast("Received " + saved.name);
        if (textLike && saved.textContent != null && saved.textContent.trim().length() > 0) {
            log("Text received (" + saved.name + "):\n" + saved.textContent.trim());
        }
        if (session != null && fileId != null) {
            session.files.remove(fileId);
            if (session.files.isEmpty()) sessions.remove(session.id);
        }
        finishRecvFile();
        respondJson(out, 200, new JSONObject());
    }

    private void handleWebUpload(InputStream body, Map<String, String> headers,
                                 OutputStream out, String remoteIp) throws Exception {
        String contentType = headers.get("content-type");
        String boundary = null;
        if (contentType != null) {
            for (String part : contentType.split(";")) {
                part = part.trim();
                if (part.startsWith("boundary=")) {
                    boundary = part.substring("boundary=".length()).replace("\"", "");
                }
            }
        }
        if (boundary == null) {
            drainQuietly(body);
            respond(out, 400, "text/html; charset=utf-8", webPage("No file received.").getBytes(UTF8));
            return;
        }
        // Stream the multipart body to a temp file first: reading it all
        // into memory (old code, 512 MB cap) OOMs / rejects large files.
        // Show the same receiving animation as app-to-app transfers while
        // the browser uploads, with live progress from Content-Length.
        long webTotal = 0;
        try { webTotal = Long.parseLong(headers.get("content-length")); } catch (Exception ignored) {}
        showRecvOverlay("Web Browser (" + remoteIp + ")", 0, webTotal);
        recvRemaining = 1;
        recvTransferActive = true;
        recvCountInSaveStream = false; // bytes counted here, not again in saveStream
        File tmp = File.createTempFile("web-upload-", ".bin", getCacheDir());
        try {
            OutputStream fos = new java.io.BufferedOutputStream(new FileOutputStream(tmp), 65536);
            try {
                byte[] buf = new byte[65536]; int n;
                while ((n = body.read(buf)) != -1) {
                    if (recvCancelled) throw new IOException("Cancelled");
                    fos.write(buf, 0, n);
                    recvDoneBytes += n;
                    updateRecvProgress(false);
                }
            } finally { fos.close(); }
            List<String[]> savedNames = parseMultipartFile(tmp, boundary);
            if (savedNames == null) { // PIN required / wrong
                hideRecvOverlayNow();
                respond(out, 401, "text/html; charset=utf-8",
                        webPage("PIN required or incorrect. Nothing was saved.").getBytes(UTF8));
                return;
            }
            for (String[] s : savedNames) {
                addHistory("Received " + s[0] + " via web link");
                log("Web upload from " + remoteIp + ": " + s[0] + " (" + humanSize(Long.parseLong(s[1])) + ") saved to " + s[2]);
            }
            if (!savedNames.isEmpty()) toast("Received " + savedNames.size() + " file(s) via web sharing");
            String msg = savedNames.isEmpty() ? "No file received." : "Uploaded " + savedNames.size() + " file(s) successfully. Thank you!";
            if (savedNames.isEmpty()) hideRecvOverlayNow(); else finishRecvFile();
            respond(out, 200, "text/html; charset=utf-8", webPage(msg).getBytes(UTF8));
        } catch (Exception e) {
            if (!recvCancelled) hideRecvOverlayNow();
            throw e;
        } finally {
            recvTransferActive = false;
            recvCountInSaveStream = true;
            tmp.delete();
        }
    }

    /** Returns list of [name, size, location], or null if PIN check fails. */
    private List<String[]> parseMultipartFile(File tmp, String boundary) throws Exception {
        byte[] marker = ("--" + boundary).getBytes(UTF8);
        List<Long> positions = new ArrayList<Long>();
        InputStream scan = new java.io.BufferedInputStream(new java.io.FileInputStream(tmp), 65536);
        try {
            byte[] chunk = new byte[65536];
            byte[] carry = new byte[0];
            long base = 0; int n;
            while ((n = scan.read(chunk)) != -1) {
                byte[] all = new byte[carry.length + n];
                System.arraycopy(carry, 0, all, 0, carry.length);
                System.arraycopy(chunk, 0, all, carry.length, n);
                int from = 0;
                while (true) {
                    int idx = indexOf(all, marker, from, all.length);
                    if (idx < 0) break;
                    long pos = base - carry.length + idx;
                    if (positions.isEmpty() || positions.get(positions.size() - 1) != pos) positions.add(pos);
                    from = idx + marker.length;
                }
                int keep = Math.min(marker.length - 1, all.length);
                carry = new byte[keep];
                System.arraycopy(all, all.length - keep, carry, 0, keep);
                base += n;
            }
        } finally { scan.close(); }

        // First pass: collect parts + PIN field, save nothing yet.
        List<Object[]> parts = new ArrayList<Object[]>(); // [fileName, dataStart, dataEnd]
        String givenPin = null;
        java.io.RandomAccessFile raf = new java.io.RandomAccessFile(tmp, "r");
        try {
            for (int p = 0; p + 1 < positions.size(); p++) {
                long start = positions.get(p) + marker.length;
                long end = positions.get(p + 1);
                if (start + 1 < tmp.length()) {
                    raf.seek(start);
                    int b0 = raf.read(), b1 = raf.read();
                    if (b0 == '-' && b1 == '-') continue;
                    if (b0 == '\r' && b1 == '\n') start += 2;
                    else if (b0 == '\n') start += 1;
                }
                long headerLimit = Math.min(end, start + 65536);
                byte[] head = new byte[(int) (headerLimit - start)];
                raf.seek(start); raf.readFully(head);
                int headerEnd = indexOf(head, new byte[]{'\r', '\n', '\r', '\n'}, 0, head.length);
                int sepLen = 4;
                if (headerEnd < 0) { headerEnd = indexOf(head, new byte[]{'\n', '\n'}, 0, head.length); sepLen = 2; }
                if (headerEnd < 0) continue;
                String partHeaders = new String(head, 0, headerEnd, UTF8);
                String fileName = null, fieldName = null;
                for (String hLine : partHeaders.split("\\r?\\n")) {
                    String lower = hLine.toLowerCase(Locale.US);
                    int fn = lower.indexOf("filename=");
                    if (fn >= 0) {
                        String rest = hLine.substring(fn + "filename=".length()).trim();
                        if (rest.startsWith("\"")) {
                            int close = rest.indexOf('"', 1);
                            fileName = close > 0 ? rest.substring(1, close) : rest.substring(1);
                        } else {
                            int semi = rest.indexOf(';');
                            fileName = (semi >= 0 ? rest.substring(0, semi) : rest).trim();
                        }
                    }
                    int nm = lower.indexOf("name=");
                    if (nm >= 0 && (fn < 0 || nm < fn)) {
                        String rest = hLine.substring(nm + "name=".length()).trim();
                        if (rest.startsWith("\"")) {
                            int close = rest.indexOf('"', 1);
                            fieldName = close > 0 ? rest.substring(1, close) : rest.substring(1);
                        }
                    }
                }
                long dataStart = start + headerEnd + sepLen;
                long dataEnd = end;
                if (dataEnd - dataStart >= 2) {
                    raf.seek(dataEnd - 2);
                    if (raf.read() == '\r' && raf.read() == '\n') dataEnd -= 2;
                    else { raf.seek(dataEnd - 1); if (raf.read() == '\n') dataEnd -= 1; }
                }
                if (dataEnd < dataStart) dataEnd = dataStart;
                if ("pin".equals(fieldName) && fileName == null) {
                    byte[] v = new byte[(int) Math.min(64, dataEnd - dataStart)];
                    raf.seek(dataStart); raf.readFully(v);
                    givenPin = new String(v, UTF8).trim();
                } else if (fileName != null && fileName.length() > 0) {
                    parts.add(new Object[]{fileName, dataStart, dataEnd});
                }
            }
        } finally { raf.close(); }

        if (pref("requirePin", false)) {
            String expected = prefs.getString("pin", "");
            if (expected.length() > 0 && !expected.equals(givenPin)) return null;
        }

        List<String[]> result = new ArrayList<String[]>();
        for (Object[] part : parts) {
            String safe = sanitize(new File((String) part[0]).getName());
            final long dataStart = (Long) part[1];
            final long len = (Long) part[2] - dataStart;
            InputStream fin = new java.io.FileInputStream(tmp);
            long skipped = 0;
            while (skipped < dataStart) {
                long sk = fin.skip(dataStart - skipped);
                if (sk <= 0) { if (fin.read() == -1) break; sk = 1; }
                skipped += sk;
            }
            InputStream bounded = new java.io.FilterInputStream(fin) {
                private long remaining = len;
                @Override public int read(byte[] b, int off, int l) throws IOException {
                    if (remaining <= 0) return -1;
                    int n = super.read(b, off, (int) Math.min(l, remaining));
                    if (n > 0) remaining -= n;
                    return n;
                }
                @Override public int read() throws IOException {
                    if (remaining <= 0) return -1;
                    int v = super.read();
                    if (v != -1) remaining--;
                    return v;
                }
            };
            try {
                SavedFile saved = saveStream(bounded, safe, guessMime(safe),
                        isText(guessMime(safe), safe) && len <= 2 * 1024 * 1024, len);
                result.add(new String[]{saved.name, String.valueOf(saved.size), saved.location});
                if (saved.textContent != null && saved.textContent.trim().length() > 0)
                    log("Text received (" + safe + "):\n" + saved.textContent.trim());
            } finally { fin.close(); }
        }
        return result;
    }

    private int indexOf(byte[] hay, byte[] needle, int from, int to) {
        outer:
        for (int i = from; i + needle.length <= to && i + needle.length <= hay.length; i++) {
            for (int j = 0; j < needle.length; j++) {
                if (hay[i + j] != needle[j]) continue outer;
            }
            return i;
        }
        return -1;
    }

    /** Completion cookie so the web page animation knows when a
     *  browser download actually finished streaming. */
    private void markDlDone(Map<String, String> params) {
        String t = params == null ? null : params.get("t");
        if (t != null && t.matches("[A-Za-z0-9_]{1,64}")) webDlDone.add(t);
    }
    private String dlCookieHeader(Map<String, String> params) {
        String t = params == null ? null : params.get("t");
        if (t == null || !t.matches("[A-Za-z0-9_]{1,64}")) return "";
        return "Set-Cookie: usdl_" + t + "=1; Path=/; Max-Age=600\r\n";
    }

    private void handleWebDownload(Map<String, String> params, OutputStream out, String remoteIp) throws Exception {
        if (!webShareActive) { respond(out, 404, "text/plain", "File not shared".getBytes(UTF8)); return; }
        if ("text".equals(params.get("i")) && webSharedText != null) {
            byte[] data = webSharedText.getBytes(UTF8);
            String head = "HTTP/1.1 200 OK\r\nContent-Type: text/plain; charset=utf-8\r\n"
                    + "Content-Length: " + data.length + "\r\n"
                    + "Content-Disposition: attachment; filename=\"message.txt\"\r\n"
                    + dlCookieHeader(params) + "Connection: close\r\n\r\n";
            connKeepAlive.set(Boolean.FALSE);
            out.write(head.getBytes(UTF8)); out.write(data); out.flush(); markDlDone(params);
            addHistory("Sent message.txt via web link");
            log("Web download by " + remoteIp + ": message.txt");
            return;
        }
        int idx = -1;
        try { idx = Integer.parseInt(params.get("i")); } catch (Exception ignored) {}
        List<Uri> uris = new ArrayList<Uri>(webSharedUris);
        List<File> files = new ArrayList<File>(webSharedFiles);
        String name = null; long size = -1; InputStream in = null; String mime = "application/octet-stream";
        if (idx >= 0 && idx < uris.size()) {
            Uri u = uris.get(idx); name = uriDisplayName(u); size = uriSize(u);
            String t = getContentResolver().getType(u); if (t != null) mime = t;
            in = getContentResolver().openInputStream(u);
        } else if (idx >= uris.size() && idx - uris.size() < files.size()) {
            File f = files.get(idx - uris.size()); name = f.getName(); size = f.length();
            mime = guessMime(name); in = new java.io.FileInputStream(f);
        }
        if (in == null || name == null) { respond(out, 404, "text/plain", "File not shared".getBytes(UTF8)); return; }
        String safe = sanitize(name).replace("\"", "");
        String head = "HTTP/1.1 200 OK\r\nContent-Type: " + mime + "\r\n"
                + (size >= 0 ? "Content-Length: " + size + "\r\n" : "")
                + "Content-Disposition: attachment; filename=\"" + safe.replaceAll("[^\\x20-\\x7E]", "_")
                + "\"; filename*=UTF-8''" + urlEncode(safe).replace("+", "%20") + "\r\n"
                + dlCookieHeader(params) + "Connection: close\r\n\r\n";
        connKeepAlive.set(Boolean.FALSE);
        out.write(head.getBytes(UTF8));
        byte[] buf = new byte[65536]; int n;
        try { while ((n = in.read(buf)) != -1) out.write(buf, 0, n); } finally { in.close(); }
        out.flush(); markDlDone(params);
        addHistory("Sent " + name + " via web link");
        log("Web download by " + remoteIp + ": " + name);
    }

    private String webFileBadge(String name) {
        String n = name == null ? "" : name.toLowerCase(Locale.US);
        String ext = "FILE";
        int d = n.lastIndexOf('.');
        if (d >= 0 && d < n.length() - 1) ext = n.substring(d + 1).toUpperCase(Locale.US);
        if (ext.length() > 4) ext = ext.substring(0, 4);
        String bg = "#2a2f42";
        if (n.matches(".*\\.(jpg|jpeg|png|gif|webp|bmp)$")) bg = "#14532d";
        else if (n.matches(".*\\.(mp4|mkv|mov|webm)$")) bg = "#581c87";
        else if (n.matches(".*\\.(mp3|wav|ogg|m4a)$")) bg = "#7c2d12";
        else if (n.matches(".*\\.(pdf|doc|docx|txt|md)$")) bg = "#1e3a5f";
        else if (n.matches(".*\\.(zip|rar|7z)$")) bg = "#713f12";
        else if (n.endsWith(".apk")) bg = "#134e4a";
        return "<span style='flex:0 0 38px;height:38px;border-radius:10px;background:" + bg
                + ";color:#eef0f8;display:flex;align-items:center;justify-content:center;"
                + "font-size:10px;font-weight:bold;letter-spacing:.3px'>" + escapeHtml(ext) + "</span>";
    }

    private String webFileRow(int i, String name, long size) {
        return "<a class='dl-row' href='/web-download?i=" + i + "' style='display:flex;align-items:center;gap:10px;"
                + "padding:7px 8px;margin:0 0 6px;background:#11131a;border:1px solid #24293c;"
                + "border-radius:12px;color:#eef0f8;text-decoration:none'>"
                + webFileBadge(name)
                + "<span style='flex:1;min-width:0'>"
                + "<span style='display:block;font-size:13px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis'>"
                + escapeHtml(name) + "</span>"
                + "<span style='display:block;font-size:11px;color:#9ea5b8;margin-top:2px'>"
                + (size >= 0 ? humanSize(size) : "") + "</span></span>"
                + "<span style='flex:0 0 auto;color:#a5b4fc;font-size:18px'>&#8595;</span></a>";
    }

    private void handleWebDownloadAll(Map<String, String> params, OutputStream out, String remoteIp) throws Exception {
        if (!webShareActive) { respond(out, 404, "text/plain", "File not shared".getBytes(UTF8)); return; }
        List<Uri> uris = new ArrayList<Uri>(webSharedUris);
        List<File> files = new ArrayList<File>(webSharedFiles);
        if (uris.isEmpty() && files.isEmpty() && webSharedText == null) {
            respond(out, 404, "text/plain", "File not shared".getBytes(UTF8)); return;
        }
        String head = "HTTP/1.1 200 OK\r\nContent-Type: application/zip\r\n"
                + "Content-Disposition: attachment; filename=\"UniversalSend.zip\"\r\n"
                + dlCookieHeader(params) + "Connection: close\r\n\r\n";
        connKeepAlive.set(Boolean.FALSE);
        out.write(head.getBytes(UTF8));
        java.util.zip.ZipOutputStream zip = new java.util.zip.ZipOutputStream(out);
        zip.setLevel(0); // NO_COMPRESSION: stream straight through, no pre-zip wait
        java.util.Set<String> used = new java.util.HashSet<String>();
        byte[] buf = new byte[65536];
        int count = 0;
        for (Uri u : uris) {
            String name = uniqueZipName(used, sanitize(uriDisplayName(u)));
            InputStream in = null;
            try {
                in = getContentResolver().openInputStream(u);
                if (in == null) continue;
                zip.putNextEntry(new java.util.zip.ZipEntry(name));
                int n; while ((n = in.read(buf)) != -1) zip.write(buf, 0, n);
                zip.closeEntry(); count++;
            } catch (Exception e) { log("Web zip skip " + name + ": " + e.getMessage()); }
            finally { if (in != null) try { in.close(); } catch (Exception ignored) {} }
        }
        for (File f : files) {
            String name = uniqueZipName(used, sanitize(f.getName()));
            InputStream in = null;
            try {
                in = new java.io.FileInputStream(f);
                zip.putNextEntry(new java.util.zip.ZipEntry(name));
                int n; while ((n = in.read(buf)) != -1) zip.write(buf, 0, n);
                zip.closeEntry(); count++;
            } catch (Exception e) { log("Web zip skip " + name + ": " + e.getMessage()); }
            finally { if (in != null) try { in.close(); } catch (Exception ignored) {} }
        }
        if (webSharedText != null) {
            zip.putNextEntry(new java.util.zip.ZipEntry(uniqueZipName(used, "message.txt")));
            zip.write(webSharedText.getBytes(UTF8));
            zip.closeEntry(); count++;
        }
        zip.finish(); zip.flush(); out.flush(); markDlDone(params);
        addHistory("Sent " + count + " file(s) via web link (Download All)");
        log("Web download-all by " + remoteIp + ": " + count + " file(s)");
    }

    private String uniqueZipName(java.util.Set<String> used, String name) {
        if (name == null || name.length() == 0) name = "file";
        if (used.add(name.toLowerCase(Locale.US))) return name;
        int dot = name.lastIndexOf('.');
        String base = dot > 0 ? name.substring(0, dot) : name;
        String ext = dot > 0 ? name.substring(dot) : "";
        for (int i = 1; ; i++) {
            String cand = base + " (" + i + ")" + ext;
            if (used.add(cand.toLowerCase(Locale.US))) return cand;
        }
    }

    private String webDownloadList() {
        StringBuilder sb = new StringBuilder();
        List<Uri> uris = webShareActive ? new ArrayList<Uri>(webSharedUris) : new ArrayList<Uri>();
        List<File> files = webShareActive ? new ArrayList<File>(webSharedFiles) : new ArrayList<File>();
        boolean hasText = webShareActive && webSharedText != null;
        int total = uris.size() + files.size() + (hasText ? 1 : 0);
        if (total == 0)
            return "<p style='color:#9ea5b8'>No files shared for download yet. On the device, select files on Send and tap Send via web link.</p>";
        long totalSize = 0;
        for (Uri u : uris) { long sz = uriSize(u); if (sz > 0) totalSize += sz; }
        for (File f : files) totalSize += f.length();
        if (hasText) totalSize += webSharedText.getBytes(UTF8).length;
        // Download All opens a choice prompt: Direct (each file as-is,
        // sequential) or ZIP (one streamed, uncompressed archive).
        // Browsers may block multiple automatic downloads and cannot ask
        // permission while another app's bubble/overlay is on screen, so
        // the prompt explains that and ZIP remains the always-works path.
        sb.append("<button id='dlAll' type='button' style='display:block;width:100%;text-align:center;padding:12px;"
                + "margin:0 0 6px;box-sizing:border-box;border:0;cursor:pointer;border-radius:999px;background:#a5b4fc;color:#181b2d;"
                + "font-size:15px;font-weight:700;letter-spacing:.1px'>Download All (").append(total)
                .append(total == 1 ? " file" : " files");
        if (totalSize > 0) sb.append(" \u2022 ").append(humanSize(totalSize));
        sb.append(")</button>");
        sb.append("<noscript><a href='/web-download-all' style='display:block;text-align:center;margin:0 0 6px;color:#a5b4fc'>Download All as ZIP</a></noscript>");
        sb.append("<p id='dlNote' style='margin:0 0 12px;text-align:center;font-size:13px;line-height:1.5;color:#9ea5b8'>Tap Download All and choose Direct Download or ZIP Download. Or tap a file below to download it directly, exactly as it is.</p>");
        // Choice modal
        sb.append("<div id='dlModal' role='dialog' aria-modal='true' aria-labelledby='dlModalTitle' style='display:none;position:fixed;inset:0;z-index:60;background:rgba(10,11,18,.66);backdrop-filter:blur(6px);-webkit-backdrop-filter:blur(6px);align-items:flex-end;justify-content:center;padding:16px;box-sizing:border-box'>"
                + "<div style='width:100%;max-width:440px;background:linear-gradient(160deg,#22273a,#171b28 60%);border:1px solid rgba(165,180,252,.28);border-radius:28px;padding:24px;box-sizing:border-box;box-shadow:0 24px 60px rgba(0,0,0,.55),inset 0 1px 0 rgba(255,255,255,.08);animation:dlUp .28s cubic-bezier(.22,1,.36,1)'>"
                + "<h3 id='dlModalTitle' style='margin:0 0 6px;font-size:19px;font-weight:700;letter-spacing:.1px;color:#eef0f8'>Download All</h3>"
                + "<p style='margin:0 0 16px;font-size:13px;line-height:1.5;color:#9ea5b8'>How do you want to download these files?</p>"
                + "<button id='dlDirect' type='button' style='display:block;width:100%;text-align:left;padding:16px 18px;margin:0 0 10px;border:0;cursor:pointer;border-radius:18px;background:linear-gradient(135deg,#b7c2fd,#a5b4fc);box-shadow:0 8px 22px rgba(165,180,252,.25);transition:transform .15s,box-shadow .15s;color:#181b2d'>"
                + "<span style='display:block;font-size:15px;font-weight:700'>&#8595;&nbsp; Direct Download</span>"
                + "<span style='display:block;margin-top:4px;font-size:13px;line-height:1.5;opacity:.85'>Each file downloads separately, exactly as it is. Your browser may ask permission for multiple downloads.</span></button>"
                + "<button id='dlZip' type='button' style='display:block;width:100%;text-align:left;padding:16px 18px;margin:0 0 10px;cursor:pointer;border-radius:18px;background:rgba(255,255,255,.04);color:#eef0f8;border:1px solid rgba(165,180,252,.35);transition:transform .15s,background .15s'>"
                + "<span style='display:block;font-size:15px;font-weight:700'>&#128230;&nbsp; ZIP Download</span>"
                + "<span style='display:block;margin-top:4px;font-size:13px;line-height:1.5;color:#9ea5b8'>All files in one ZIP, streamed straight away with no compression wait.</span></button>"
                + "<p style='margin:4px 2px 16px;font-size:12px;line-height:1.5;color:#7c849c'>If Direct Download says the site can't ask for permission, close any chat bubble or overlay from other apps, then try again \u2014 or use ZIP Download.</p>"
                + "<button id='dlCancel' type='button' style='display:block;width:100%;padding:14px;border:1px solid rgba(165,180,252,.30);cursor:pointer;border-radius:999px;background:rgba(255,255,255,.05);color:#eef0f8;font-size:15px;font-weight:600;letter-spacing:.1px;transition:background .15s,transform .15s'>Cancel</button>"
                + "</div></div>");
        sb.append("<div style='max-height:320px;overflow-y:auto;padding-right:2px'>");
        int i = 0;
        for (Uri u : uris) sb.append(webFileRow(i++, uriDisplayName(u), uriSize(u)));
        for (File f : files) sb.append(webFileRow(i++, f.getName(), f.length()));
        if (hasText) sb.append(webFileRow(-1, "message.txt", webSharedText.getBytes(UTF8).length)
                .replace("/web-download?i=-1", "/web-download?i=text"));
        sb.append("</div>");
        // Download animation overlay (ZIP preparing/downloading and
        // direct multiple downloads): orbiting paper plane, status and
        // progress bar. Completion is detected via the usdl_ cookie the
        // server sets when a download finishes streaming.
        sb.append("<div id='dlAnim' style='display:none;position:fixed;inset:0;background:rgba(10,11,18,.88);z-index:70;align-items:center;justify-content:center'>"
                + "<div style='text-align:center;padding:24px;max-width:340px;width:100%;box-sizing:border-box'>"
                + "<div style='position:relative;width:170px;height:170px;margin:0 auto'>"
                + "<svg width='170' height='170' viewBox='0 0 170 170' style='position:absolute;inset:0'>"
                + "<circle cx='85' cy='85' r='74' fill='none' stroke='#2a2f42' stroke-width='5' stroke-dasharray='4 9' stroke-linecap='round'/></svg>"
                + "<div style='position:absolute;inset:0;animation:spin 2.6s linear infinite'>"
                + "<svg width='32' height='32' viewBox='0 0 24 24' style='position:absolute;top:-2px;left:69px;transform:rotate(45deg)'><path d='M2 21l21-9L2 3v7l15 2-15 2z' fill='#a5b4fc'/></svg></div>"
                + "<div style='position:absolute;inset:0;display:flex;align-items:center;justify-content:center'>"
                + "<span id='dlAnimIcon' style='font-size:40px;color:#a5b4fc'>&#8595;</span></div></div>"
                + "<div id='dlAnimTitle' style='margin-top:16px;font-size:18px;font-weight:700;color:#eef0f8'>Downloading\u2026</div>"
                + "<div id='dlAnimSub' style='margin-top:6px;font-size:13px;line-height:1.5;color:#9ea5b8'></div>"
                + "<div style='height:8px;border-radius:999px;background:#24293c;margin:16px 0 4px;overflow:hidden'>"
                + "<div id='dlAnimBar' style='height:100%;width:8%;border-radius:999px;background:#a5b4fc;transition:width .5s ease'></div></div>"
                + "<button id='dlAnimClose' type='button' style='margin-top:16px;padding:12px 36px;border:1px solid rgba(165,180,252,.35);border-radius:999px;background:rgba(255,255,255,.05);color:#eef0f8;font-size:15px;font-weight:600;cursor:pointer'>Close</button>"
                + "</div></div>");
        sb.append("<script>(function(){var all=document.getElementById('dlAll'),m=document.getElementById('dlModal'),"
                + "direct=document.getElementById('dlDirect'),zip=document.getElementById('dlZip'),"
                + "cancel=document.getElementById('dlCancel'),n=document.getElementById('dlNote');"
                + "if(!all||!m)return;function open(){m.style.display='flex'}function close(){m.style.display='none'}"
                + "all.onclick=open;cancel.onclick=close;"
                + "m.addEventListener('click',function(e){if(e.target===m)close()});"
                + "document.addEventListener('keydown',function(e){if(e.key==='Escape')close()});"
                + "var anim=document.getElementById('dlAnim'),aT=document.getElementById('dlAnimTitle'),"
                + "aS=document.getElementById('dlAnimSub'),aB=document.getElementById('dlAnimBar'),aI=document.getElementById('dlAnimIcon'),poll=null;"
                + "function showAnim(t,sub,bar){anim.style.display='flex';aT.textContent=t;aS.textContent=sub;aB.style.width=bar+'%';aI.innerHTML='&#8595;'}"
                + "function doneAnim(t,sub){aT.textContent=t;aS.textContent=sub;aB.style.width='100%';aI.innerHTML='&#10003;';"
                + "setTimeout(function(){anim.style.display='none'},1600)}"
                + "document.getElementById('dlAnimClose').onclick=function(){anim.style.display='none';if(poll)clearInterval(poll)};"
                + "function checkDone(tok,cb){fetch('/web-dl-status?t='+tok).then(function(r){return r.text()})"
                + ".then(function(t){cb(t==='1')}).catch(function(){cb(false)})}"
                + "function trigger(href){var a=document.createElement('a');a.href=href;a.download='';document.body.appendChild(a);a.click();a.remove()}"
                + "zip.onclick=function(){close();var tok='z'+Date.now();"
                + "showAnim('Preparing ZIP\\u2026','Putting all files into one ZIP file.',18);"
                + "trigger('/web-download-all?t='+tok);"
                + "setTimeout(function(){checkDone(tok,function(d){if(!d&&anim.style.display!=='none'){aT.textContent='Downloading ZIP\\u2026';"
                + "aS.textContent='UniversalSend.zip is downloading. Keep this page open.';aB.style.width='55%'}})},900);"
                + "var waited=0;poll=setInterval(function(){waited+=600;checkDone(tok,function(d){"
                + "if(d){clearInterval(poll);doneAnim('Downloaded','ZIP download finished.');"
                + "if(n)n.textContent='ZIP downloaded.'}"
                + "else if(waited>600000){clearInterval(poll);aS.textContent='Still downloading in your browser. You can close this.'}})},600)};"
                + "direct.onclick=function(){var rows=document.querySelectorAll('a.dl-row');close();if(!rows.length)return;"
                + "all.disabled=true;var toks=[],i=0,base='d'+Date.now();"
                + "showAnim('Downloading Files\\u2026','Starting direct downloads.',8);"
                + "function next(){if(i>=rows.length){watch();return}"
                + "var tok=base+'_'+i;toks.push(tok);"
                + "trigger(rows[i].href+(rows[i].href.indexOf('?')>=0?'&':'?')+'t='+tok);i++;"
                + "aS.textContent='Downloading file '+i+' of '+rows.length+'\\u2026';"
                + "if(n)n.textContent='Downloading file '+i+' of '+rows.length+'\\u2026';setTimeout(next,800)}"
                + "function watch(){var waited=0;poll=setInterval(function(){waited+=600;var done=0,left=toks.length;"
                + "toks.forEach(function(tok){checkDone(tok,function(d){if(d)done++;if(--left>0)return;"
                + "aB.style.width=Math.max(8,Math.round(done*100/toks.length))+'%';"
                + "if(done>=toks.length){clearInterval(poll);all.disabled=false;"
                + "doneAnim('Downloaded',done+' file(s) downloaded.');if(n)n.textContent=done+' file(s) downloaded.'}"
                + "else{aS.textContent='Downloaded '+done+' of '+toks.length+' file(s)\\u2026';"
                + "if(waited>=8400&&waited<9000&&done===0)aS.textContent='If downloads were blocked, close any chat bubble or overlay, allow multiple downloads, or use ZIP Download.';"
                + "if(waited>600000){clearInterval(poll);all.disabled=false;"
                + "aS.textContent='Downloads are continuing in your browser. You can close this.'}}})})},600)}"
                + "next()};"
                + "var rowsAll=document.querySelectorAll('a.dl-row');"
                + "for(var r=0;r<rowsAll.length;r++)(function(row){row.addEventListener('click',function(e){e.preventDefault();"
                + "var tok='s'+Date.now();showAnim('Downloading\\u2026','Your file is downloading.',30);"
                + "trigger(row.href+(row.href.indexOf('?')>=0?'&':'?')+'t='+tok);"
                + "var waited=0;poll=setInterval(function(){waited+=600;checkDone(tok,function(d){"
                + "if(d){clearInterval(poll);doneAnim('Downloaded','Download finished.')}"
                + "else if(waited>600000){clearInterval(poll);aS.textContent='Download is continuing in your browser. You can close this.'}})},600)})})(rowsAll[r]);"
                + "})();</script>");
        return sb.toString();
    }

    private String webPage() { return webPage(null); }

    private String webPage(String message) {
        String msg = message == null ? "" :
                "<p style='background:#1e2a3a;color:#7dd3fc;padding:12px 16px;border-radius:14px'>" + escapeHtml(message) + "</p>";
        return "<!DOCTYPE html><html><head><meta charset='utf-8'>"
                + "<meta name='viewport' content='width=device-width,initial-scale=1'>"
                + "<title>Universal Send</title></head>"
                + "<body style='font-family:sans-serif;background:#11131a;color:#eef0f8;margin:0;padding:24px'>"
                + "<div style='max-width:520px;margin:40px auto;background:#181b25;border:1px solid #2a2f42;border-radius:24px;padding:28px;box-shadow:0 8px 30px rgba(0,0,0,.35)'>"
                + "<h1 style='margin:0 0 6px'>Universal Send</h1>"
                + "<p style='color:#9ea5b8;margin:0 0 18px'>Two-way sharing with <b>" + escapeHtml(alias) + "</b> on this Wi-Fi network.</p>"
                + msg
                + "<h2 style='font-size:17px;margin:18px 0 8px'>Send to This Device</h2>"
                + "<form id='upForm' method='POST' action='/web-upload' enctype='multipart/form-data'>"
                + "<label id='dropZone' for='fileInput' tabindex='0' role='button' aria-label='Choose files to upload' style='display:block;width:100%;padding:30px 20px 26px;border:1.5px dashed rgba(165,180,252,.55);background:linear-gradient(145deg,rgba(165,180,252,.13),rgba(165,180,252,.04) 55%,rgba(125,211,252,.08));color:#eef0f8;border-radius:22px;box-sizing:border-box;text-align:center;cursor:pointer;transition:border-color .2s,background .2s,transform .15s;-webkit-tap-highlight-color:transparent'>"
                + "<span style='display:flex;align-items:center;justify-content:center;width:58px;height:58px;margin:0 auto 14px;border-radius:50%;background:rgba(165,180,252,.16);border:1px solid rgba(165,180,252,.28);box-shadow:inset 0 1px 0 rgba(255,255,255,.14)'><svg width='27' height='27' viewBox='0 0 24 24' fill='none'><path d='M12 16V4m0 0L7.5 8.5M12 4l4.5 4.5' stroke='#a5b4fc' stroke-width='2' stroke-linecap='round' stroke-linejoin='round'/><path d='M4 16.5V19a1.5 1.5 0 0 0 1.5 1.5h13A1.5 1.5 0 0 0 20 19v-2.5' stroke='#a5b4fc' stroke-width='2' stroke-linecap='round'/></svg></span>"
                + "<span id='dropTitle' style='display:block;font-size:16px;font-weight:650;letter-spacing:.1px'>Tap to Choose Files</span>"
                + "<span style='display:block;margin-top:6px;font-size:13px;line-height:1.45;color:#9ea5b8'>Photos, videos or any file<br>Tap anywhere in this area</span>"
                + "<span id='fileList' style='display:none;margin-top:16px;text-align:left'></span>"
                + "</label>"
                + "<input id='fileInput' type='file' name='file' multiple style='position:absolute;width:1px;height:1px;opacity:0;overflow:hidden;clip:rect(0 0 0 0);clip-path:inset(50%);white-space:nowrap'>"
                + (pref("requirePin", false) && prefs.getString("pin", "").length() > 0
                        ? "<input type='password' name='pin' inputmode='numeric' placeholder='PIN' required style='display:block;width:100%;margin-top:12px;padding:14px;border:1px solid #4c5578;background:#11131a;color:#eef0f8;border-radius:16px;box-sizing:border-box'>"
                        : "")
                + "<button id='upBtn' type='submit' style='margin-top:16px;width:100%;padding:14px;border:0;border-radius:999px;background:#a5b4fc;color:#181b2d;font-size:15px;font-weight:700;letter-spacing:.1px;cursor:pointer;opacity:.55'>Upload to Device</button>"
                + "</form>"
                + "<h2 style='font-size:17px;margin:26px 0 8px'>Download from This Device</h2>"
                + webDownloadList()
                + "<p style='color:#7c849c;font-size:13px;margin-top:18px'>Universal Send \u2022 Developer: Salman Al Arafat \u2022 "
                + "LocalSend protocol compatible</p>"

                + "<div id='sendAnim' style='display:none;position:fixed;inset:0;background:rgba(10,11,18,.88);z-index:50;align-items:center;justify-content:center'>"
                + "<div style='text-align:center;padding:24px'>"
                + "<div style='position:relative;width:190px;height:190px;margin:0 auto'>"
                + "<svg width='190' height='190' viewBox='0 0 190 190' style='position:absolute;inset:0'>"
                + "<circle cx='95' cy='95' r='82' fill='none' stroke='#2a2f42' stroke-width='5' stroke-dasharray='4 9' stroke-linecap='round'/>"
                + "<circle id='progRing' cx='95' cy='95' r='70' fill='none' stroke='#a5b4fc' stroke-width='6' stroke-linecap='round' stroke-dasharray='440' stroke-dashoffset='440' transform='rotate(-90 95 95)' style='transition:stroke-dashoffset .15s linear'/></svg>"
                + "<div id='orbit' style='position:absolute;inset:0;animation:spin 2.6s linear infinite'>"
                + "<svg width='34' height='34' viewBox='0 0 24 24' style='position:absolute;top:-4px;left:78px;transform:rotate(45deg)'><path d='M2 21l21-9L2 3v7l15 2-15 2z' fill='#a5b4fc'/></svg></div>"
                + "<div style='position:absolute;inset:0;display:flex;flex-direction:column;align-items:center;justify-content:center'>"
                + "<div id='pct' style='font-size:34px;font-weight:bold'>0%</div>"
                + "<div id='spd' style='color:#9ea5b8;font-size:13px;margin-top:4px'>Sending\u2026</div></div></div>"
                + "<div id='animName' style='margin-top:16px;color:#c7ccdd;font-size:14px;max-width:320px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis'></div>"
                + "<button id='cancelUp' type='button' style='margin-top:18px;padding:13px 38px;border:1px solid rgba(165,180,252,.35);border-radius:999px;background:rgba(255,255,255,.05);color:#eef0f8;font-size:15px;font-weight:600;cursor:pointer'>Cancel</button>"
                + "</div></div>"
                + "<style>@keyframes spin{to{transform:rotate(360deg)}}@keyframes dlUp{from{opacity:0;transform:translateY(26px) scale(.98)}to{opacity:1;transform:none}}</style>"
                + "<script>(function(){var f=document.getElementById('upForm');if(!f||!window.XMLHttpRequest||!window.FormData)return;"
                + "var anim=document.getElementById('sendAnim'),pct=document.getElementById('pct'),spd=document.getElementById('spd'),"
                + "ring=document.getElementById('progRing'),nm=document.getElementById('animName'),btn=document.getElementById('upBtn'),xhr=null;"
                + "function fmt(b){if(b<1024)return b+' B';var u=['KB','MB','GB'],v=b,i=-1;while(v>=1024&&i<2){v/=1024;i++}return v.toFixed(1)+' '+u[i]}"
                + "document.getElementById('cancelUp').onclick=function(){if(xhr)xhr.abort();anim.style.display='none';btn.disabled=false};"
                + "var dz=document.getElementById('dropZone'),fi=document.getElementById('fileInput'),fl=document.getElementById('fileList'),dt=document.getElementById('dropTitle');"
                + "function esc(t){var d=document.createElement('div');d.textContent=t;return d.innerHTML}"
                + "function showFiles(){if(!fi.files.length){fl.style.display='none';fl.innerHTML='';dt.textContent='Tap to Choose Files';btn.style.opacity=.55;return}"
                + "var h='';for(var i=0;i<fi.files.length;i++){var x=fi.files[i];h+='<span style=\"display:flex;gap:10px;align-items:center;padding:9px 11px;margin-top:7px;border-radius:13px;background:rgba(17,19,26,.55);border:1px solid rgba(165,180,252,.16)\"><span style=\"flex:1;min-width:0;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;font-size:13px\">'+esc(x.name)+'</span><span style=\"flex:0 0 auto;font-size:11px;color:#9ea5b8\">'+fmt(x.size)+'</span></span>'}"
                + "fl.innerHTML=h;fl.style.display='block';dt.textContent=fi.files.length===1?'1 File Selected':fi.files.length+' Files Selected';btn.style.opacity=1}"
                + "fi.addEventListener('change',showFiles);"
                + "dz.addEventListener('keydown',function(e){if(e.key==='Enter'||e.key===' '){e.preventDefault();fi.click()}});"
                + "['dragenter','dragover'].forEach(function(ev){dz.addEventListener(ev,function(e){e.preventDefault();dz.style.borderColor='#a5b4fc';dz.style.background='linear-gradient(145deg,rgba(165,180,252,.24),rgba(125,211,252,.13))';dz.style.transform='scale(1.01)'})});"
                + "['dragleave','drop'].forEach(function(ev){dz.addEventListener(ev,function(e){e.preventDefault();dz.style.borderColor='rgba(165,180,252,.55)';dz.style.background='linear-gradient(145deg,rgba(165,180,252,.13),rgba(165,180,252,.04) 55%,rgba(125,211,252,.08))';dz.style.transform=''})});"
                + "dz.addEventListener('drop',function(e){if(e.dataTransfer&&e.dataTransfer.files.length){try{fi.files=e.dataTransfer.files}catch(err){}showFiles()}});"
                + "f.addEventListener('submit',function(e){e.preventDefault();var inp=f.querySelector('input[type=file]');"
                + "if(!inp.files.length){inp.click();return;}var names=[];for(var i=0;i<inp.files.length;i++)names.push(inp.files[i].name);"
                + "nm.textContent=names.length===1?names[0]:names.length+' files';"
                + "anim.style.display='flex';btn.disabled=true;pct.textContent='0%';spd.textContent='Sending\\u2026';ring.style.strokeDashoffset=440;"
                + "xhr=new XMLHttpRequest();var t0=Date.now();xhr.open('POST','/web-upload');"
                + "xhr.upload.onprogress=function(ev){if(!ev.lengthComputable)return;var p=Math.round(ev.loaded*100/ev.total);"
                + "pct.textContent=p+'%';ring.style.strokeDashoffset=440-(440*p/100);"
                + "var el=(Date.now()-t0)/1000;spd.textContent=fmt(ev.loaded)+' / '+fmt(ev.total)+(el>0.3?' \\u2022 '+fmt(ev.loaded/el)+'/s':'')};"
                + "xhr.onload=function(){if(xhr.status>=200&&xhr.status<300){pct.textContent='\\u2713';ring.style.strokeDashoffset=0;spd.textContent='Sent Successfully';"
                + "setTimeout(function(){location.reload()},1100)}else{anim.style.display='none';btn.disabled=false;"
                + "alert(xhr.status===401?'Wrong PIN':'Upload failed ('+xhr.status+')')}};"
                + "xhr.onerror=function(){anim.style.display='none';btn.disabled=false;alert('Upload failed. Check Wi-Fi and try again.')};"
                + "xhr.send(new FormData(f))})})();</script>"
                + "</div></body></html>";
    }

    private String escapeHtml(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    // ---------------------------------------------------------------- saving
    static class SavedFile {
        String name, location, textContent;
        long size;
    }

    private SavedFile saveBytes(byte[] data, String fileName, String mime) throws IOException {
        return saveStream(new java.io.ByteArrayInputStream(data), fileName, mime, false);
    }

    private SavedFile saveStream(InputStream in, String fileName, String mime, boolean captureText) throws IOException {
        return saveStream(in, fileName, mime, captureText, -1);
    }

    private SavedFile saveStream(InputStream in, String fileName, String mime, boolean captureText, long expectedSize) throws IOException {
        SavedFile saved = new SavedFile();
        saved.name = sanitize(fileName);
        ByteArrayOutputStream capture = captureText ? new ByteArrayOutputStream() : null;
        OutputStream out = null;
        Uri mediaUri = null;
        Uri docUriSaved = null;
        File file = null;
        try {
            String folderUriStr = prefs.getString("saveFolderUri", null);
            if (folderUriStr != null && folderUriStr.length() > 0) {
                try {
                    Uri tree = Uri.parse(folderUriStr);
                    String treeDocId = DocumentsContract.getTreeDocumentId(tree);
                    Uri parentUri = DocumentsContract.buildDocumentUriUsingTree(tree, treeDocId);
                    String docMime = mime == null || !mime.contains("/") ? "application/octet-stream" : mime;
                    Uri docUri = DocumentsContract.createDocument(
                            getContentResolver(), parentUri, docMime, saved.name);
                    docUriSaved = docUri;
                    if (docUri != null) {
                        out = getContentResolver().openOutputStream(docUri, "w");
                        if (out != null) {
                            saved.location = saveFolderLabel();
                            String real = uriDisplayName(docUri);
                            if (real != null && real.length() > 0) saved.name = real;
                        }
                    }
                } catch (Exception e) {
                    log("Chosen save folder unavailable (" + e.getMessage()
                            + "); falling back to Download/UniversalSend.");
                    out = null;
                }
            }
            if (out == null && Build.VERSION.SDK_INT >= 29) {
                // Each MediaStore collection only allows its own primary
                // directory: Downloads rejects Pictures/Movies (the 500
                // "Primary directory Pictures not allowed" error), so media
                // must go through Images/Video/Audio to be gallery-visible.
                Uri collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI;
                String relPath = Environment.DIRECTORY_DOWNLOADS + "/UniversalSend";
                if (pref("saveToGallery", true) && mime != null && mime.startsWith("image/")) {
                    collection = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
                    relPath = Environment.DIRECTORY_PICTURES + "/UniversalSend";
                } else if (pref("saveToGallery", true) && mime != null && mime.startsWith("video/")) {
                    collection = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
                    relPath = Environment.DIRECTORY_MOVIES + "/UniversalSend";
                } else if (pref("saveToGallery", true) && mime != null && mime.startsWith("audio/")) {
                    collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
                    relPath = Environment.DIRECTORY_MUSIC + "/UniversalSend";
                }
                ContentValues values = new ContentValues();
                values.put(MediaStore.MediaColumns.DISPLAY_NAME, saved.name);
                values.put(MediaStore.MediaColumns.MIME_TYPE, mime);
                values.put(MediaStore.MediaColumns.RELATIVE_PATH, relPath);
                values.put(MediaStore.MediaColumns.IS_PENDING, 1);
                ContentResolver resolver = getContentResolver();
                mediaUri = resolver.insert(collection, values);
                if (mediaUri != null) out = resolver.openOutputStream(mediaUri);
                saved.location = relPath;
            }
            if (out == null) {
                File dir = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
                if (dir == null) dir = getFilesDir();
                File target = new File(dir, "UniversalSend");
                if (!target.exists()) target.mkdirs();
                file = uniqueFile(target, saved.name);
                saved.name = file.getName();
                out = new FileOutputStream(file);
                saved.location = file.getAbsolutePath();
            }
            byte[] buf = new byte[65536];
            int n;
            long total = 0;
            while ((n = in.read(buf)) != -1) {
                if (recvCancelled && recvTransferActive) {
                    throw new IOException("Cancelled");
                }
                out.write(buf, 0, n);
                total += n;
                if (recvRemaining>0 && recvCountInSaveStream) { recvDoneBytes += n; updateRecvProgress(false); }
                if (capture != null && capture.size() < 2 * 1024 * 1024) capture.write(buf, 0, n);
            }
            out.flush();
            if (expectedSize > 0 && total != expectedSize)
                throw new IOException("Incomplete upload: got " + total + " of " + expectedSize + " bytes");
            saved.size = total;
        } catch (IOException e) {
            // Cancelled or broken transfer: remove the partial file so a
            // half-received photo never shows up in the gallery.
            if (out != null) try { out.close(); } catch (Exception ignored) {}
            out = null;
            try {
                if (mediaUri != null) getContentResolver().delete(mediaUri, null, null);
            } catch (Exception ignored) {}
            try {
                if (docUriSaved != null) DocumentsContract.deleteDocument(
                        getContentResolver(), docUriSaved);
            } catch (Exception ignored) {}
            try { if (file != null) file.delete(); } catch (Exception ignored) {}
            throw e;
        } finally {
            if (out != null) try { out.close(); } catch (Exception ignored) {}
        }
        if (mediaUri != null && Build.VERSION.SDK_INT >= 29) {
            ContentValues done = new ContentValues();
            done.put(MediaStore.MediaColumns.IS_PENDING, 0);
            try { getContentResolver().update(mediaUri, done, null, null); } catch (Exception ignored) {}
            // MediaStore may have renamed on collision; read the real display name back.
            Cursor c = null;
            try {
                c = getContentResolver().query(mediaUri,
                        new String[]{MediaStore.MediaColumns.DISPLAY_NAME}, null, null, null);
                if (c != null && c.moveToFirst()) {
                    String real = c.getString(0);
                    if (real != null && real.length() > 0) saved.name = real;
                }
            } catch (Exception ignored) {
            } finally { if (c != null) c.close(); }
        }
        if (capture != null) saved.textContent = new String(capture.toByteArray(), UTF8);
        return saved;
    }

    private File uniqueFile(File dir, String name) {
        File f = new File(dir, name);
        if (!f.exists()) return f;
        int dot = name.lastIndexOf('.');
        String base = dot > 0 ? name.substring(0, dot) : name;
        String ext = dot > 0 ? name.substring(dot) : "";
        for (int i = 1; i < 1000; i++) {
            f = new File(dir, base + " (" + i + ")" + ext);
            if (!f.exists()) return f;
        }
        return new File(dir, base + "-" + System.currentTimeMillis() + ext);
    }

    private String sanitize(String name) {
        if (name == null) return "file";
        name = new File(name.replace("\\", "/")).getName();
        name = name.replaceAll("[\\\\/:*?\"<>|\\u0000-\\u001f]", "_").trim();
        if (name.length() == 0 || ".".equals(name) || "..".equals(name)) name = "file";
        if (name.length() > 180) name = name.substring(0, 180);
        return name;
    }

    private boolean isText(String mime, String name) {
        if (mime != null && mime.toLowerCase(Locale.US).startsWith("text/")) return true;
        String n = name == null ? "" : name.toLowerCase(Locale.US);
        return n.endsWith(".txt") || n.endsWith(".md") || n.endsWith(".log")
                || n.endsWith(".json") || n.endsWith(".csv");
    }

    private String guessMime(String name) {
        String n = name == null ? "" : name.toLowerCase(Locale.US);
        if (n.endsWith(".txt") || n.endsWith(".md") || n.endsWith(".log")) return "text/plain";
        if (n.endsWith(".jpg") || n.endsWith(".jpeg")) return "image/jpeg";
        if (n.endsWith(".png")) return "image/png";
        if (n.endsWith(".gif")) return "image/gif";
        if (n.endsWith(".webp")) return "image/webp";
        if (n.endsWith(".mp4")) return "video/mp4";
        if (n.endsWith(".mp3")) return "audio/mpeg";
        if (n.endsWith(".pdf")) return "application/pdf";
        if (n.endsWith(".zip")) return "application/zip";
        if (n.endsWith(".apk")) return "application/vnd.android.package-archive";
        if (n.endsWith(".json")) return "application/json";
        return "application/octet-stream";
    }

    private String humanSize(long bytes) {
        if (bytes < 0) return "unknown size";
        if (bytes < 1024) return bytes + " B";
        String[] units = {"KB", "MB", "GB", "TB"};
        double v = bytes;
        int u = -1;
        while (v >= 1024 && u < units.length - 1) { v /= 1024; u++; }
        return String.format(Locale.US, "%.1f %s", v, units[u]);
    }

    // ---------------------------------------------------------- HTTP helpers
    private String readLine(InputStream in) throws IOException {
        ByteArrayOutputStream line = new ByteArrayOutputStream();
        int b;
        boolean any = false;
        while ((b = in.read()) != -1) {
            any = true;
            if (b == '\n') break;
            if (b != '\r') line.write(b);
            if (line.size() > 16384) break;
        }
        if (!any && line.size() == 0) return null;
        return new String(line.toByteArray(), UTF8);
    }

    private InputStream bodyStream(final InputStream in, Map<String, String> headers) {
        String te = headers.get("transfer-encoding");
        if (te != null && te.toLowerCase(Locale.US).contains("chunked")) {
            return new InputStream() {
                private long remainingInChunk = 0;
                private boolean done = false;
                @Override public int read() throws IOException {
                    byte[] one = new byte[1];
                    int n = read(one, 0, 1);
                    return n == -1 ? -1 : (one[0] & 0xff);
                }
                @Override public int read(byte[] b, int off, int len) throws IOException {
                    if (done) return -1;
                    if (remainingInChunk == 0) {
                        String sizeLine = readLine(in);
                        if (sizeLine == null) { done = true; return -1; }
                        int semi = sizeLine.indexOf(';');
                        if (semi >= 0) sizeLine = sizeLine.substring(0, semi);
                        long size;
                        try { size = Long.parseLong(sizeLine.trim(), 16); }
                        catch (Exception e) { done = true; return -1; }
                        if (size == 0) {
                            String trailer;
                            while ((trailer = readLine(in)) != null && trailer.length() > 0) { /* skip */ }
                            done = true;
                            return -1;
                        }
                        remainingInChunk = size;
                    }
                    int toRead = (int) Math.min(len, remainingInChunk);
                    int n = in.read(b, off, toRead);
                    if (n == -1) { done = true; return -1; }
                    remainingInChunk -= n;
                    if (remainingInChunk == 0) {
                        // consume trailing CRLF of this chunk
                        int c1 = in.read();
                        if (c1 == '\r') in.read();
                    }
                    return n;
                }
            };
        }
        String cl = headers.get("content-length");
        long length = 0;
        if (cl != null) try { length = Long.parseLong(cl.trim()); } catch (Exception ignored) {}
        final long total = length;
        return new InputStream() {
            private long remaining = total;
            @Override public int read() throws IOException {
                byte[] one = new byte[1];
                int n = read(one, 0, 1);
                return n == -1 ? -1 : (one[0] & 0xff);
            }
            @Override public int read(byte[] b, int off, int len) throws IOException {
                if (remaining <= 0) return -1;
                int n = in.read(b, off, (int) Math.min(len, remaining));
                if (n > 0) remaining -= n;
                return n;
            }
        };
    }

    private byte[] readAll(InputStream in, long maxBytes) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[65536];
        int n;
        long total = 0;
        while ((n = in.read(buf)) != -1) {
            total += n;
            if (total > maxBytes) throw new IOException("Body too large");
            out.write(buf, 0, n);
        }
        return out.toByteArray();
    }

    private String readAllString(InputStream in) {
        try { return new String(readAll(in, 1024 * 1024), UTF8); }
        catch (Exception e) { return ""; }
    }

    private void drainQuietly(InputStream in) {
        try {
            byte[] buf = new byte[16384];
            long total = 0;
            int n;
            while ((n = in.read(buf)) != -1) {
                total += n;
                if (total > 64L * 1024 * 1024) break;
            }
        } catch (Exception ignored) {}
    }

    private Map<String, String> parseQuery(String query) {
        Map<String, String> map = new HashMap<String, String>();
        if (query == null || query.length() == 0) return map;
        for (String pair : query.split("&")) {
            int eq = pair.indexOf('=');
            try {
                if (eq > 0) map.put(URLDecoder.decode(pair.substring(0, eq), "UTF-8"),
                        URLDecoder.decode(pair.substring(eq + 1), "UTF-8"));
                else if (pair.length() > 0) map.put(URLDecoder.decode(pair, "UTF-8"), "");
            } catch (Exception ignored) {}
        }
        return map;
    }

    private void respondJson(OutputStream out, int code, JSONObject json) throws IOException {
        respond(out, code, "application/json; charset=utf-8", json.toString().getBytes(UTF8));
    }

    private void respond(OutputStream out, int code, String contentType, byte[] body) throws IOException {
        String status = code == 200 ? "OK" : code == 401 ? "Unauthorized" : code == 400 ? "Bad Request"
                : code == 403 ? "Forbidden" : code == 404 ? "Not Found"
                : code == 500 ? "Internal Server Error" : "Status";
        Boolean ka = connKeepAlive.get();
        boolean keepAlive = ka != null && ka.booleanValue();
        String head = "HTTP/1.1 " + code + " " + status + "\r\n"
                + "Content-Type: " + contentType + "\r\n"
                + "Content-Length: " + body.length + "\r\n"
                + "Access-Control-Allow-Origin: *\r\n"
                + "Access-Control-Allow-Methods: GET, POST, OPTIONS\r\n"
                + "Access-Control-Allow-Headers: *\r\n"
                + (keepAlive ? "Connection: keep-alive\r\nKeep-Alive: timeout=30\r\n"
                             : "Connection: close\r\n")
                + "\r\n";
        out.write(head.getBytes(UTF8));
        out.write(body);
        out.flush();
    }

}

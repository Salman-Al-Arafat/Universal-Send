# Universal Send for Windows

Free and open source. **Developer: Salman Al Arafat.**

Send files and text between a Windows PC and nearby devices over local Wi-Fi.
Compatible with the **LocalSend protocol v2** (credit to the LocalSend project,
localsend.org; this is an independent implementation, not affiliated with LocalSend).

## Use

- Run `Universal-Send.exe` — portable, no installation. Single instance.
- Allow it through Windows Firewall on **Private** networks when asked
  (port **53317 TCP + UDP**). Both devices must be on the same Wi-Fi;
  VPN / router AP-isolation can block discovery.
- Nearby devices appear automatically (UDP multicast `224.0.0.167:53317`
  plus broadcast fallback, and HTTP `register`). Tick one or more devices
  for group send, then **Send File** (multi-select, or drag & drop onto the
  window) or type a message and **Send Text**.
- Incoming transfers are accepted automatically and saved to
  `Downloads\UniversalSend`. Text previews are shown in the Activity log.
- **Web sharing:** any browser on the same network can open
  `http://<PC-IP>:53317/` and upload files/text (multipart `POST /web-upload`).
- HTTPS peers (e.g. LocalSend apps with self-signed certificates) are
  contacted via WinHTTP with certificate errors ignored, as LocalSend does.

## Protocol endpoints (port 53317)

- `GET  /` — web upload page
- `POST /web-upload` — multipart file/text upload
- `GET  /api/localsend/v2/info`
- `POST /api/localsend/v2/register`
- `POST /api/localsend/v2/prepare-upload` — auto-accept, returns `sessionId` + per-file tokens
- `POST /api/localsend/v2/upload?sessionId&fileId&token` — streamed to disk
  (Content-Length and chunked both supported)
- `POST /api/localsend/v2/cancel`

Note: this PC serves plain HTTP. If the official LocalSend app is already
running, TCP 53317 will be busy and receiving will not work until it is
closed (the app logs this).

## Build

Requires mingw-w64 (`x86_64-w64-mingw32-gcc`, `windres`):

```sh
./build.sh Universal-Send.exe
```

Single-file C Win32 app (`main.c`), statically linked — only Windows system
DLLs are used. `app.ico`/`icon.png` are the app icon; `resource.rc` embeds
the icon, version info and DPI-awareness manifest.

# Universal Send

<p align="center">
  <b>Fast, private file sharing on your local network</b><br>
  LocalSend compatible · Send/Receive by link · Material &amp; Liquid Glass
</p>

<p align="center">
  <a href="https://github.com/Salman-Al-Arafat/Universal-Send/releases/download/v10.0/Universal-Send-v10.0.apk"><img alt="Download APK" src="https://img.shields.io/badge/⬇_Download-Universal_Send_v10.0_APK-2ea44f?style=for-the-badge"></a>
</p>

<p align="center">
  <a href="https://github.com/Salman-Al-Arafat/Universal-Send/releases/latest"><img alt="Latest release" src="https://img.shields.io/github/v/release/Salman-Al-Arafat/Universal-Send?label=latest&color=blue"></a>
  <img alt="Platform" src="https://img.shields.io/badge/platform-Android-3DDC84">
  <img alt="License" src="https://img.shields.io/badge/license-Apache--2.0-green">
  <img alt="LocalSend" src="https://img.shields.io/badge/LocalSend-compatible-orange">
  <a href="https://github.com/Salman-Al-Arafat/Universal-Send/releases"><img alt="Downloads" src="https://img.shields.io/github/downloads/Salman-Al-Arafat/Universal-Send/total?label=downloads"></a>
</p>

Universal Send lets you exchange files, media, folders, text and apps with
devices on the same Wi-Fi network — **no internet connection and no account
needed**. It speaks the open LocalSend protocol, so it works with LocalSend
apps on Android, iOS, macOS, Windows and Linux. And anyone with a browser —
phone, tablet, TV or computer — can send or receive through the built-in
web link, without installing anything.

## ⬇️ Download

<p align="center">
  <a href="https://github.com/Salman-Al-Arafat/Universal-Send/releases/download/v10.0/Universal-Send-v10.0.apk"><img alt="Download Universal Send v10.0 APK" src="https://img.shields.io/badge/Download_APK-v10.0_(648_KB)-2ea44f?style=for-the-badge&logo=android&logoColor=white"></a>
</p>

Click the button above to download the APK directly, or browse all versions
on the [**Releases**](https://github.com/Salman-Al-Arafat/Universal-Send/releases)
page. Then open the downloaded file on your Android phone to install.
Updates install directly over the previous version — your settings,
favorites and history are kept.

## 📸 Screenshots

<p align="center">
  <img src="screenshots/05-receive-material.jpg" width="30%" alt="Receive — Material">
  <img src="screenshots/04-receive-light.jpg" width="30%" alt="Receive — Liquid Glass Light">
  <img src="screenshots/01-receive-liquid-glass.jpg" width="30%" alt="Receive — Liquid Glass Dark">
</p>
<p align="center">
  <img src="screenshots/02-send.jpg" width="30%" alt="Send">
  <img src="screenshots/03-settings.jpg" width="30%" alt="Settings">
  <img src="screenshots/06-send-receive-by-link.jpg" width="30%" alt="Send/Receive by link">
</p>

## ✨ Features

### 📡 LocalSend compatible
- Discovers nearby LocalSend devices automatically on the same network
- Encrypted HTTPS transfers with device fingerprint verification
- Works with LocalSend on Android, iOS, macOS, Windows and Linux
- Favorites, manual device adding (by IP), and device details/verify

### 🔗 Send/Receive by link
- Share a link or QR code — anyone on the same Wi-Fi can open it in a
  browser and send files to you or download files from you, **no app needed**
- Up to **5 simultaneous alternative links** (different ports), each can be
  activated/deactivated independently; active state is remembered
- Modern web page with drag-and-drop upload, file previews, progress,
  speed, and cancel
- **Download All** as direct files or a streaming ZIP
- Optional PIN protection for the web page

### 📤 Send anything
- Files, photos, videos, folders, text, clipboard and installed apps (APK)
- **Group sharing** — send to several devices at once
- Share-sheet support: share from Gallery, Files or any app straight into
  Universal Send
- Animated sending/receiving screens with progress, speed and cancel from
  either side

### 📥 Receive your way
- Accept/decline prompt, or **Quick Save** to receive automatically
- Choose your save folder; photos and videos can save straight to the gallery
- Transfer history, Auto Finish, and server on/off controls

### 🎨 Material & Liquid Glass
- Two full themes: **Material** and frosted **Liquid Glass** with a floating
  glass navigation capsule and crystal-clear selected pill
- Accent colors with a custom color picker, light/dark/system modes
- 15+ languages, multiple fonts, and a random friendly device name

### ⚙️ Advanced
- Port, discovery timeout, encryption, multicast and network settings
- Debugging tools and a full in-app changelog

## 🔄 How it works

1. **Install** Universal Send and connect to Wi-Fi.
2. **Send:** pick files, text or apps, then tap a nearby device — or tap
   *Send/Receive by link* and share the link/QR code.
3. **Receive:** accept the incoming transfer (or enable Quick Save), and the
   files land in your chosen folder or gallery.

Discovery uses the LocalSend protocol (multicast + HTTP registration), and
transfers run over encrypted HTTPS with fingerprint verification, so your
files stay on your local network and never touch a cloud server.

## 📱 Compatibility

| Device | How |
| --- | --- |
| Android phone/tablet | Install the APK from Releases |
| iPhone / iPad / Mac / Windows / Linux | Use the official LocalSend app — fully compatible |
| Any device with a browser (TV, console, old phone…) | Open the Send/Receive by link URL or scan the QR code |

Both devices must be on the **same Wi-Fi / local network**. No internet,
account or sign-up is required.

## 🔒 Privacy & Security

- **Local only** — files transfer directly between devices on your network;
  nothing is uploaded to any server
- **Encrypted** — app-to-app transfers use HTTPS with fingerprint
  verification, so you can confirm you're talking to the right device
- **You stay in control** — incoming transfers ask first (unless you enable
  Quick Save), web links can be PIN-protected and deactivated anytime
- **Open source** — the full source is in this repository under Apache-2.0;
  the release signing key is private and never published

## 🔨 Build from source

Requirements: JDK 17 and Android SDK build-tools 34 (no Gradle needed).

```bash
export KEYSTORE_PASSWORD=your-password
bash android/build.sh
```

> The official release signing key is **not** included in this repository.
> Builds signed with your own key will not install over the official
> release — uninstall first, or just use the APK from Releases.

A Windows companion source is included under `windows/`.

## 👨‍💻 Developer

**Salman Al Arafat**

- GitHub: [@Salman-Al-Arafat](https://github.com/Salman-Al-Arafat)
- Facebook: https://facebook.com/salman.al.arafat
- Instagram: https://instagram.com/salman_al_arafat

## 🙏 Credits

- [LocalSend](https://localsend.org) protocol by Tien Do Nam (@Tienisto)
  and contributors, Apache License 2.0. Universal Send is an independent
  app and is not affiliated with or endorsed by the LocalSend project.
- Material Icons by Google, Apache License 2.0.
- Inter typeface by Rasmus Andersson and contributors, SIL OFL 1.1.
- QR Code generator by Nayuki, MIT License.

## 📄 License

Copyright © 2026 Salman Al Arafat. Licensed under the
[Apache License 2.0](LICENSE).

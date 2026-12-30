# Dual Volume for Dual-Screen Handhelds

Dual Volume lets you control the volume of the top and bottom screens of your dual-screen handheld independently using your controller. Tested with the Retroid Pocket Duo handheld and with an external Bluetooth controller (AceMagic T50). The Retroid Pocket Duo has built-in support for **Select + L1/R1** to lower and raise the top screen volume. Dual Volume adds **Select + L2/R2** to lower and raise the bottom screen volume.

It also shows an on-screen notification as the volume goes up or down. You can choose which screen it appears on, or simply turn it off.

| Hold | Action |
|---|---|
| Select + R1 / L1 | Top screen volume up / down (the device’s own shortcut; Dual Volume shows a bar) |
| Select + R2 / L2 | Bottom screen volume up / down |

The volume bar can be turned off, or shown on either screen.

- Show the volume bar horizontally or vertically.
- Optionally link both screens to the physical volume buttons (off by default).
- The physical volume buttons never show the app’s volume bar.

## Screenshots

### Main App

![Dual Volume main app: controls, settings and permissions](screenshots/main-app-1.1.png)

| Top screen volume bar | Bottom screen volume bar |
|---|---|
| ![Top screen volume bar](screenshots/top-volume-bar.png) | ![Bottom screen volume bar](screenshots/bottom-volume-bar.png) |

| Top screen vertical bar | Bottom screen vertical bar |
|---|---|
| ![Top screen vertical volume bar](screenshots/top-vertical-bar.png) | ![Bottom screen vertical volume bar](screenshots/bottom-vertical-bar.png) |

## Tested on

- Retroid Pocket Duo

## Install

> **Unfortunately, a typical tap-to-install will not work.** Dual Volume has to target an older Android version (API 22), because that lets it change the bottom screen volume by itself. Newer Android versions block installing such apps the normal way, so **you must use one of the two methods below.**

First, download `DualVolume-1.1.apk` from the [latest release](https://github.com/CKRetroTech/dual-volume/releases/latest).

### Method 1: Shizuku (no PC)

**Set up Shizuku**

1. Install Shizuku from the [official site](https://shizuku.rikka.app/).
2. Enable Developer options: **Settings → About** and tap **Build number** seven times.
3. Connect to Wi-Fi, then turn on **Wireless debugging** in Developer options.
4. Open Shizuku and tap **Pairing** under “Start via Wireless debugging”.
5. In Wireless debugging, tap **Pair device with pairing code**, then enter the code in the Shizuku notification.
6. Back in Shizuku, tap **Start** and check that it says it is running.

**Install with aShell**

1. Install [aShell from F-Droid](https://f-droid.org/packages/in.sunilpaulmathew.ashell/).
2. Make sure the APK is in your **Download** folder.
3. Open aShell, allow Shizuku access and run:

```sh
cp /sdcard/Download/DualVolume-1.1.apk /data/local/tmp/ && pm install --bypass-low-target-sdk-block /data/local/tmp/DualVolume-1.1.apk
```

4. Wait for `Success`.

You may also see a red SELinux message, as below:

<img src="screenshots/ashell-success.png" alt="aShell showing Success followed by a red avc permission message" width="600">

`avc: could not determine enforcing mode: Permission denied` can be ignored **as long as `Success` appears**. If you don’t see `Success`, the app was not installed.

### Method 2: PC with adb

1. Download [Android SDK Platform-Tools](https://developer.android.com/tools/releases/platform-tools) and unzip it.
2. On the handheld, enable Developer options (tap **Build number** seven times), then turn on **USB debugging**.
3. Connect the handheld to the PC with a USB cable and accept the debugging prompt.
4. Put the APK in the unzipped `platform-tools` folder and open a terminal there.
5. Check the device is listed, then install:

```sh
./adb devices
./adb install --bypass-low-target-sdk-block DualVolume-1.1.apk
```

On Windows, PowerShell accepts the same commands. In Command Prompt, leave out `./`.

### After installing

Open Dual Volume and follow the setup guide. Set the triggers to **Digital** or **Both**. Shizuku and the PC are only needed to install.

## Permissions

- **Modify system settings:** changes the bottom screen volume.
- **Accessibility service:** receives button presses to detect the shortcuts. It does not request access to screen content.

## Build

See `build.sh`. Use your own signing key and never commit it.

## Development

Dual Volume was developed with the help of Claude, Anthropic’s AI assistant, which wrote the code. I have fully tested and quality-checked the app myself.

## YouTube Channel

<a href="https://www.youtube.com/@ckretrotech"><img src="https://img.shields.io/badge/-FF0000?style=flat&logo=youtube&logoColor=white" alt="YouTube" height="20" align="top"></a> My Youtube Channel: [CyberKewl's Retro Tech](https://www.youtube.com/@ckretrotech)

## Credits

[DuoVolumeLink](https://github.com/ctyldsley/DuoVolumeLink) showed the bottom screen volume setting and the low-target approach.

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

From version 1.2, **just tap the APK to install it**. No Shizuku, PC or scripts needed.

1. Download `DualVolume-1.2.apk` from the [latest release](https://github.com/CKRetroTech/Dual-Volume/releases/latest).
2. Tap the file, and allow installs from your browser or file manager if asked.
3. Open Dual Volume and turn on its accessibility service using the setup guide.
4. If Android says **Restricted setting**, open the app’s **App info** page, tap the ⋮ menu, choose **Allow restricted settings** and try again.
5. Set the triggers to **Digital** or **Both**.

Updating from 1.0 or 1.1 also works with a tap. To go back to an older version, uninstall 1.2 first.

## Requirements

Dual Volume 1.2 needs Retroid’s built-in PServer service (PServerBinder). The app shows **✓ On** for it when it is working. A firmware update could change or remove this service.

## Permissions

- **Accessibility service:** receives button presses to detect the shortcuts. It does not request access to screen content.
- **PServer:** Dual Volume uses this vendor root service to change the bottom screen volume. It only sends a check of its access and commands to read or set that one setting.

## Build

See `build.sh`. Use your own signing key and never commit it.

## Development

Dual Volume was developed with the help of Claude, Anthropic’s AI assistant, which wrote the code. I have fully tested and quality-checked the app myself.

## YouTube Channel

<a href="https://www.youtube.com/@ckretrotech"><img src="https://img.shields.io/badge/-FF0000?style=flat&logo=youtube&logoColor=white" alt="YouTube" height="20" align="top"></a> My Youtube Channel: [CyberKewl's Retro Tech](https://www.youtube.com/@ckretrotech)

## Credits

[DuoVolumeLink](https://github.com/ctyldsley/DuoVolumeLink) showed the bottom screen volume setting used by this app.

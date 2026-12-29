# Dual Volume

Controller shortcuts for the two screen volumes on the Retroid Pocket Duo.

| Hold | Action |
|---|---|
| Select + R2 / L2 | Bottom screen volume up / down |
| Select + R1 / L1 | Top screen volume up / down (the device’s own shortcut; Dual Volume shows a bar) |

The volume bar can be turned off, or shown on either screen.

## Install

Android blocks a normal install because the app targets API 22, which lets it change the bottom screen volume setting.

With Shizuku and a terminal app such as aShell You, with the APK in Download:

    cp /sdcard/Download/DualVolume-1.0.apk /data/local/tmp/ && pm install --bypass-low-target-sdk-block /data/local/tmp/DualVolume-1.0.apk

Or from a computer:

    adb install --bypass-low-target-sdk-block DualVolume-1.0.apk

Then open the app and follow the setup guide. Set the triggers to Digital or Both. Shizuku is only needed to install.

## Permissions

- **Modify system settings:** changes the bottom screen volume.
- **Accessibility service:** receives button presses to detect the shortcuts. It does not request access to screen content.

## Build

See `build.sh`. Use your own signing key and never commit it.

## Credits

[DuoVolumeLink](https://github.com/ctyldsley/DuoVolumeLink) showed the bottom screen volume setting and the low-target approach.

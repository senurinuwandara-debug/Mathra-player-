# Mathra Player

Android video player with a 3D dashboard, settings and about screens, and in-app updates.

## APK එක හදාගන්න (එක පාරයි setup)

1. https://github.com එකේ account එකක් හදලා **Public** repository එකක් හදන්න (නම: `MathraPlayer`).
   Public වෙන්න ඕනෙ, නැත්නම් auto update වැඩ කරන්නෙ නෑ.
2. Repository එකේ **Settings → Secrets and variables → Actions → New repository secret** එකෙන්
   `SECRETS-keep-private.txt` file එකේ තියෙන secrets දෙක දාන්න: `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`.
3. GitHub Desktop (https://desktop.github.com) එකෙන් repository එක clone කරලා,
   මේ folder එක ඇතුලෙ හැමදේම (`.github` folder එකත් එක්ක) copy කරලා **Commit** → **Push** කරන්න.
4. **Actions** tab එකේ build එක ඉවර වෙනකන් ඉන්න.
5. **Releases** එකෙන් `MathraPlayer.apk` download කරලා phone එකේ install කරන්න.

## Auto update

අලුත් වෙනසක් `main` branch එකට push කරපු ගමන් අලුත් release එකක් හැදෙනවා.
App එක open කරද්දි "New version available" පෙන්නනවා. **Update now** ඔබලා Android install confirm කරන්න.
(Play Store නැති app එකක් Android එක user confirm නැතුව install කරන්න දෙන්නෙ නෑ.)

`SECRETS-keep-private.txt` එක backup කරලා තියාගන්න. Repository එකට upload කරන්න එපා.
ඒක නැති වුනොත් පරණ app එක uninstall කරලා තමයි අලුත් එක දාන්න වෙන්නෙ.

## License

Mathra Player is a modified version of [Next Player](https://github.com/anilbeesetti/nextplayer)
by Anil Kumar Beesetti, modified in December 2026. It is licensed under the GNU GPL v3.0 (see `LICENSE`).
If you share the APK with others, the source code must be available to them under the same license.

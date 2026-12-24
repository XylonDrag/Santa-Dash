# Santa Dash v2

Android recreation of the Santa Dash game in Jesse's screen recording.
v2 uses the exact graphics cut directly from that video (sleigh team, snow pines,
decorated tree, cabin, presents, rocks, HUD icons, snow and aurora) and gameplay
matched to the recording.

## Play
- Swipe/drag anywhere: the purple joystick steers left/right and flies up/down.
  The sleigh banks as you steer and the camera rolls with the turn.
- Collect floating presents (up to 8 — SACK FULL) at their flying height.
  Presents pile up in the sleigh as you collect them.
- Fly through a cabin's purple chimney beam to deliver: too high and you get
  TOO HIGH, too low and you hit the roof.
- Avoid pines, decorated trees, snow rocks and cabins. 3 hearts, 60 seconds.
- Score is about 2 points per metre, +10 per present, +100 per delivered present.
- Zones: Pine Forest, Frozen Lake, Village Lights, Aurora Ridge, Candy Woods.
- Sparkle trail behind the sleigh, tracks in the snow when flying low.
- End panel shows score and metres with RETRY, LEADERBOARD (local top 5) and LOBBY.
- Pause with the top-right button; leave to Lobby with the top-left X.

## Install
Download `Santa_Dash_v2.apk` from the GitHub release and install it on Android
(allow install from your browser/files app if asked). Package
`com.jesse.santadash`, version 2.0, Android 8.0+. Installs over v1.

## Build
`./build_v2.sh` (no Gradle; uses the local JDK 17 + Android build-tools r34 +
android-34 jar paths in the script). Sprites live in `app/src/main/assets/`.

Attempt until Jesse phone-tests it.

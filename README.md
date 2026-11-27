Explode Arena for Android

Please note that all of the project was assisted by AI tools and the code is manually reviewed.

An unofficial Android remake of Infinite Dreams’ old Symbian game. I wanted to play it on a modern phone and keep the bits I remembered (possibly adding more stuff as time goes on).

The game is written in Kotlin and plays in portrait mode. Move with the on-screen D-pad, drop bombs, and try to get around a corner before they go off. Power-ups give you things like extra bombs and a longer blast. You lose your power-ups when you die, so enjoy them while they last.

What you can play
- Arcade (mostly playable)
- Deathmatch (some maps are bugged, still woriking on it)
- Last Man Standing (playable)
- Capture the Flag (ruleset still not implemented as the original game)
- Domination (playable)

Multiplayer is currently not implemented.

How to run it on Android:

1. Clone or download the repo. In Android Studio, open the folder that contains settings.gradle.kts.
2. Use JDK 17 for Gradle and install Android SDK 34 through SDK Manager. This version uses Gradle 8.7. If you're working from a ZIP without the wrapper scripts, point Android Studio at a local Gradle 8.7 installation.
3. Sync the project, select the app run configuration, and hit Run on a device or emulator running Android 7.0 (API 24) or newer.


Credits
The original Explode Arena is by Infinite Dreams. The original graphics, sounds, and music used in this fan project belong to their respective rights holders.

If you remember something working differently on Symbian, feel free to open an issue. The mode, map, and what happened are a good start.

KAKTUS mod - Minecraft Java 1.21.11 (Fabric, client side)

BUILD THE JAR (one time)
 1. Install Java 21 (JDK), for example from https://adoptium.net
 2. Unzip this folder.
 3. Windows: double-click BUILD-windows.bat
    Mac/Linux: open a terminal in the folder and run:  sh gradlew build
    The first build downloads Minecraft files and can take several minutes.
 4. Your mod: build/libs/kaktus-mod-1.0.0.jar

INSTALL
 1. Install Fabric Loader for 1.21.11 from https://fabricmc.net/use
 2. Put Fabric API (1.21.11) and kaktus-mod-1.0.0.jar in your .minecraft/mods folder.

COMMANDS
 /skin <player>   wear that player's skin       /skin reset
 /name <text>     show a different name         /name reset
 /hackcheck       start the fake hack
 /helpme          type it and press Enter to stop the hack

NOTES
 - Everything is visible only to you. Nothing changes for other players.
 - The new name shows in your chat and Tab list.
 - The game does not pause during /hackcheck, so mobs can still hurt you.
 - The screen flashes and glitches. Closing the game also ends it.
 - To use your own scary face, replace
   src/main/resources/assets/kaktus/textures/gui/face.png (256x256 PNG) and build again.

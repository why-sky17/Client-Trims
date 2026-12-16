# Client Trims

Apply cosmetic patterns to tools, weapons and elytra on your client.

## Install

Use Minecraft Java **26.3** with Fabric Loader 0.19.0 or newer, Java 25 and Fabric API for 26.3.

Download [`clienttrims-1.1.1+26.3.jar`](https://github.com/why-sky17/Client-Trims/releases/latest) and place it in your client-side `mods` folder. Remove any older copy and restart the game.

## Use

Press **U** to open the cosmetic smithing table. Choose an inventory item, a pattern and a colour, then click the hammer. The third strike saves the trim. Press Esc before it lands to cancel, or select Remove to clear that item.

The appearance is local to your client. Other players do not see these changes. The mod does not consume your materials or change server inventory. Reopen the screen after moving items. The key can be changed under Controls in the Inventory category.

## Build and check

Use Python 3.10+ and set `JAVA_HOME` to a JDK 25 installation. Launch Minecraft 26.3 with Fabric Loader 0.19.5 in Modrinth App once. Replace the paths below with your local copies. On Windows the metadata directory is usually `%APPDATA%/ModrinthApp/meta`.

```sh
python build.py "path/to/ModrinthApp/meta" "path/to/fabric-api-0.169.0+26.3.jar"
```

The build writes to `out/`. The build generates original inlay masks using the local client JAR. Checks cover 792 item definitions, 198 wing layers, per-item choices, removal and three Fabric mixin hooks. This build has not been tested in-game.

## License

[MIT](LICENSE)

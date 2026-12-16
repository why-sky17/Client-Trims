# Client Trims

Got two identical pickaxes? Give one a gold trim and the other a diamond one so you can tell them apart at a glance.

Press **U** to open the smithing table. Pick an item, choose a pattern and colour, then **click the hammer once**. Wait for the animation to finish and you're done. Changed your mind? Hit **Esc** while the hammer's still going, or pick **Remove** to take off a trim you've already applied.

You can trim weapons and elytra too. You don't need templates or materials, and other players still see your usual gear.

Hover over any piece of gear or the large preview to see its normal Minecraft tooltip, including enchantments. The line below the gear slots shows the hovered item's location and saved trim.

If a trim goes missing after you reconnect, **right-click the item** to cycle through unmatched saves for that type of gear. Click the hammer to apply the choice you want. Each Minecraft instance keeps its own saves. Identical items can still be hard to distinguish if the server replaces them.

If you've moved things around in your inventory, reopen the table to refresh the list. You can rebind **U** under **Controls → Inventory**.

## Installation

[Download clienttrims-1.1.3+26.3.jar](https://github.com/why-sky17/Client-Trims/releases/latest) for **Minecraft Java 26.3**. You'll need Java 25, Fabric Loader 0.19.0 or newer and Fabric API for 26.3.

Drop the JAR into your `mods` folder and restart Minecraft. If you're updating, take out the old JAR first.

## Building from source

Set `JAVA_HOME` to your JDK 25 folder and use Python 3.10 or newer. Launch Minecraft 26.3 with Fabric Loader 0.19.5 once in the Modrinth App so the build can find the game libraries.

From the repo folder, run this with the paths to your own files. On Windows, the Modrinth `meta` folder is usually at `%APPDATA%/ModrinthApp/meta`.

```sh
python build.py "path/to/ModrinthApp/meta" "path/to/fabric-api-0.169.0+26.3.jar"
```

The build uses your local Minecraft textures to work out where the inlays fit. It checks 792 item definitions, 198 wing layers and three mixin hooks. It also checks that changing or removing a trim only affects the item you picked. Once the checks pass, you'll find the JAR in `out/`.

[MIT license](LICENSE)

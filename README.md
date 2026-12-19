## Domum Ornamentum map colors

On NeoForge 1.21.1, Map Compatibilities uses the main crafting material of each Domum Ornamentum architecture block for Xaero’s World Map and Distant Horizons. Xaero uses that material in both Accurate and Vanilla block-color modes. The map and LOD use the material as a stand-in, so thin or translucent pieces can look different at map scale.

The supported versions are Domum Ornamentum 1.0.231, Xaero’s World Map 1.47.0, and Distant Horizons 3.3.3. Install Map Compatibilities on the client for either renderer and on the server if it supplies Distant Horizons LODs. Previously cached areas update as the map or LOD data is rebuilt.


Installation information
=======

This template repository can be directly cloned to get you started with a new
mod. Simply create a new repository cloned from this one, by following the
instructions provided by [GitHub](https://docs.github.com/en/repositories/creating-and-managing-repositories/creating-a-repository-from-a-template).

Once you have your clone, simply open the repository in the IDE of your choice. The usual recommendation for an IDE is either IntelliJ IDEA or Eclipse.

If at any point you are missing libraries in your IDE, or you've run into problems you can
run `gradlew --refresh-dependencies` to refresh the local cache. `gradlew clean` to reset everything 
{this does not affect your code} and then start the process again.

Mapping Names:
============
By default, the MDK is configured to use the official mapping names from Mojang for methods and fields 
in the Minecraft codebase. These names are covered by a specific license. All modders should be aware of this
license. For the latest license text, refer to the mapping file itself, or the reference copy here:
https://github.com/NeoForged/NeoForm/blob/main/Mojang.md

Additional Resources: 
==========
Community Documentation: https://docs.neoforged.net/  
NeoForged Discord: https://discord.neoforged.net/

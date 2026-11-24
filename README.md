# ProjectC:GlazeFlan

ProjectC:GlazeFlan 的前身是「糖果世界拓展版」（CandyCraft Extended Edition）。

Standalone Forge 1.20.1 candy-dimension mod with roots in CandyCraft.

- `src/main/java/` contains editable Java code.
- `src/main/resources/` contains assets, data and Forge metadata.
- `jar_contents/` supplies the recovered classes still needed by the build.

Use Java 17 and run `./gradlew.bat build --no-daemon`. The build uses the cached Forge
1.20.1-47.4.20 mappings and exports the release from `build/libs/` to the desktop.
Set `-PforgeGradleCache=<path>` if the cache is outside the Gradle user home.

`version.txt` records the version. Use `-PsmallUpdate=true` for a 0.01 increment
or `-PsmallUpdate=false` for a 0.1 increment after a successful build.

Starting with 0.11, the registry namespace is `glazeflan`. Start a new world
for this release. Older saves use the previous namespace and require migration.

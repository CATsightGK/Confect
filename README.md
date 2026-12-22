# Confect

Confect 是面向 Minecraft 1.20.1、Forge 47.4.20 及以上版本的糖果主题模组，作者为 CATsightGK。
前身为「糖果世界拓展版」（CandyCraft Extended Edition），源于 CandyCraft。

## 开发与验证

使用 JDK 17，通过项目自带的 Gradle Wrapper 执行。

```powershell
.\gradlew.bat build
.\gradlew.bat runClient
.\gradlew.bat runServer
.\gradlew.bat runGameTestServer
.\gradlew.bat spotlessApply
```

`build` 编译全部 Java 源码，检查 Spotless 格式并通过 ForgeGradle 重映射发布 JAR。
产物位于 `build/libs/`，成功构建后同时导出至当前配置的桌面目录。
使用 `-PexportDirectory=<目录>` 可更改导出位置。
`runGameTestServer` 运行独立测试源码中的服务端回归测试。

`version.txt` 保存版本号。`build -PsmallUpdate=true` 在成功构建后增加 0.01，
`build -PsmallUpdate=false` 增加 0.1。直接编辑该文件可指定发布版本。

## 源码结构

所有实现均位于 `src/main/java/io/github/catsightgk/confect/`，使用 ForgeGradle 从源码构建。

- `registry` 集中注册游戏对象。
- `block`、`block/entity`、`item`、`entity` 分别保存方块、方块实体、物品和实体行为。
- `entity/projectile` 与 `entity/monster/jelly` 保存弹射物和果冻怪物。
- `client` 按渲染器、模型、界面、客户端事件和扩展划分。
- `world/levelgen` 保存世界生成，`world/dungeon` 保存地牢进度和重置。
- `event`、`network`、`recipe`、`integration`、`mixin` 按职责保存事件、网络、配方、兼容和注入。
- `src/main/resources` 保存模型、贴图、数据包与模组元数据。
- `src/gameTest` 保存开发环境回归测试，发布 JAR 包含主源码产物。

注册命名空间为 `confect`。Java 包名调整后的存档仍通过注册 ID 和 NBT 字段识别内容。

## 代码惯例

使用四空格 Java 格式，运行 `spotlessApply` 自动整理，`build` 校验格式。
注册采用 `DeferredRegister`，客户端渲染通过 `client` 包和 Forge 客户端扩展接入。
方块模型通过 `render_type` 声明渲染层。

工程整理参考 Forge 1.20.1 官方文档。

- https://docs.minecraftforge.net/en/1.20.1/gettingstarted/structuring/
- https://docs.minecraftforge.net/en/1.20.1/concepts/sides/
- https://docs.minecraftforge.net/en/1.20.1/concepts/registries/
- https://docs.minecraftforge.net/en/1.20.1/misc/gametest/

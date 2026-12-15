# 构建目标与版本适配

ModSets 使用 Gradle Kotlin DSL 和 Cloche 构建下表中的六个发行目标。`version:*` 是开发运行目标：它指定测试用的游戏环境，不会为该环境额外发布 ModSets。每个发行目标的运行依赖和字节码都必须适配表中对应的游戏环境。

| Minecraft | 加载器 | Java 字节码 |
|---|---|---|
| 1.20.1 | Fabric、Forge | 17 |
| 1.21.1 | Fabric、NeoForge | 21 |
| 26.1.2 | Fabric、NeoForge | 25 |

Minecraft 1.20.1 只匹配该版本，1.21 系列匹配 [1.21, 1.22)。26.x 共用代码按 V26 范围 [26.1, 27) 加载，屏幕 API 分为 V261 和 V262 两个基线。允许后续小版本加载不表示已实测。

`MinecraftVersion.select` 按数字段比较正式版，接受精确版本、含下界不含上界的区间或只有下界的范围。先过滤不匹配的候选，再取起始版本最高者；起点相同时精确版本优先。最高优先级仍并列或没有候选时失败，不依赖服务注册顺序。

26.x 配置页通过 `ScreenOwner` 读取和恢复父页面。`Minecraft` 实现仅用于 [26.1, 26.2)，`Gui` 实现用于 [26.2, 27)，缺失对应实现时必须报错。后者在独立源码集中用 26.3 的 API 编译。Fabric 和 NeoForge 各自的 26.x 包都要包含两个实现。关闭配置页时应返回打开它之前的页面，包括没有父页面的情况。

## 依赖和源码归属

根构建用 `MultiversionDependencies` 按 Minecraft 和加载器解析目标依赖，不另设 Gradle 版本目录。各目标随后把依赖交给实际使用它的配置，例如旧 Forge 系目标的 `legacyClasspath`。公共源码能从 API 桩编译时，Fzzy Config 和 Preloading Tricks 的实际制品应接在具体目标上。

生产目标按编译版本从 `bootstrapSources` 和 `minecraftSources` 选择源码。Fabric 组合两组，Forge 与 NeoForge 分开编译。NeoForge 合包按游戏版本升序处理实际成员，复用编译时的选择结果。共享类由首个提供该源码集的成员打包，后续成员按包路径和 `SourceFile` 去重。Kotlin 内联类的 `SourceFile` 可能指向标准库，此时根据 `EnclosingMethod` 的外层类判断源码归属。服务描述符单独合并。

不依赖 Minecraft 的公共代码不得引用游戏的资源标识类型。Minecraft 适配器使用 `settingdust.mod_sets.minecraft` 包；涉及具体版本的 Fzzy 配置与游戏 API 放在相应版本的源码目录。Minecraft 实现使用 Kotlin，Mixin 类可以保留 Java。Kotlin 遇到同名类型时优先使用导入别名。

## 服务入口与构建验收

加载器和 bootstrap 入口显式调用配置加载逻辑。组件、标识符、规则编解码器、配置和加载器适配器通过 Java 服务声明提供实现。移动实现类时，必须同步更新 `META-INF/services` 中的类名，否则对应目标在运行时无法发现服务。开发日志配置使用加载器现有的 Log4j 插件，不要求环境提供 `LoggerNamePatternSelector`。

维护 `buildSrc` 时，对比 `cloche-project` 的标准源码，保留项目定义的目标、身份、服务和嵌套打包关系。项目身份与语言由 Gradle 配置；不要用 Copier 重新生成项目。完成结构性变更后运行 `./gradlew.bat build`，并检查最终归档中的入口、服务文件、嵌套成员及字节码。规则编解码往返和旧格式迁移另用 Minecraft GameTest 验证。

验收 GameTest 时，先核对报告中实际发现的用例，再检查每个必测用例的结果。没有发现用例、游戏在测试开始前退出或任一必测用例失败，都不能记为通过。无界面的服务端可以检查版本适配和配置数据；配置页显示与点击行为须在客户端另行验证。

在 JDK 25 下运行 `./gradlew.bat runVersionFabric263Test`，可以用 Fabric 26.3 的隔离服务端测试当前发行 JAR。运行结束后查看 `build/gametest/fabric-26.3/results.xml`，检查版本适配、旧规则备份和单选目标三项测试。

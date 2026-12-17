# 模组集合与启动加载

作者可以在 `config/mod_sets/modsets.json` 中用集合名关联若干模组 ID。例如，`rendering` 集合可以同时包含 `sodium` 和 `indium`。集合没有填写 `text` 时，界面使用集合名作为显示文字。从旧目录升级的步骤见[旧规则文件](rule-configuration.md#旧规则文件)。

## 集合索引

ModSets 读取作者定义的集合后会调用 `ModSetLoadCallback`，让加载器补充发现的集合。回调结束后才按模组 ID 建立反向索引，因此按 ID 查找时也能找到回调加入的集合。

## 下次启动的加载结果

预加载入口先读取 `config/mod_sets/disabled_mods.json`。收集候选模组时，它检查 `mods/` 的直属子目录，跳过名称以点开头的目录，只收集每个入选目录直属的 `*.jar`。例如，`mods/rendering/a.jar` 会进入候选名单；`mods/.backup/a.jar` 不会由这一步加入。

在 Forge 和 NeoForge 上，ModSets 在提交候选前检查当前加载器的模组定位器、依赖定位器和 NeoForge 文件读取器服务声明。识别模块描述符中的 `provides` 和 `META-INF/services` 中的有效声明，忽略空行和注释，不实例化提供者。同一 JAR 匹配多个服务只提交一次。启动日志给出路径和区分大小写的 `module:<模块名>`。模块名优先使用显式模块描述符，其次使用清单中的 `Automatic-Module-Name`，否则由当前加载器的 SecureJarHandler 或 FML 推导。

规则可以直接引用该目标，也可以将它和普通模组 ID 放在同一集合中。命中禁用清单的服务 JAR 不提交早期服务或依赖源。同目录普通 JAR 不受影响。

启用的服务 JAR 经 `ForgeLikePreloadingCallbacks.ADD_EARLY_SERVICES` 提交。Forge 和使用 ModLauncher 的 NeoForge 还识别 `ITransformationService`，由 Preloading Tricks 将新增的转换服务并入 ModLauncher，并通过 `COLLECT_ADDITIONAL_DEPENDENCY_SOURCES` 注册服务容器为依赖源。NeoForge 1.21.1 还识别单独声明的 `GraphicsBootstrapper`，由 Preloading Tricks 在开窗前调用新增的提供者。NeoForge 26.x 使用 FML 原生早期服务列表，仅声明上述转换或图形服务的 JAR 不作为服务容器。

加载器负责发现 JarJar 内嵌模组。服务外壳本身不作为普通候选，也不传给 Connector。此机制不撤销其他来源注册的服务，也不重放已经执行的启动阶段。Fabric 仍只收集普通候选。

在 `SETUP_MODS` 阶段，预加载入口按禁用清单中的模组 ID 移除候选项。因此验收一次禁用操作时，应保存选择并重新启动游戏，再检查目标模组是否加载。界面如何修改这份清单见[规则配置](rule-configuration.md)。

# 模组集合与启动加载

作者可以在 `config/mod_sets/modsets.json` 中用集合名关联若干模组 ID。例如，`rendering` 集合可以同时包含 `sodium` 和 `indium`。集合没有填写 `text` 时，界面使用集合名作为显示文字。从旧目录升级的步骤见[旧规则文件](rule-configuration.md#旧规则文件)。

## 集合索引

ModSets 读取作者定义的集合后会调用 `ModSetLoadCallback`，让加载器补充发现的集合。回调结束后才按模组 ID 建立反向索引，因此按 ID 查找时也能找到回调加入的集合。

## 下次启动的加载结果

预加载入口先读取 `config/mod_sets/disabled_mods.json`。收集候选模组时，它检查 `mods/` 的直属子目录，跳过名称以点开头的目录，只收集每个入选目录直属的 `*.jar`。例如，`mods/rendering/a.jar` 会进入候选名单；`mods/.backup/a.jar` 不会由这一步加入。

在 `SETUP_MODS` 阶段，预加载入口按禁用清单中的模组 ID 移除候选项。因此验收一次禁用操作时，应保存选择并重新启动游戏，再检查目标模组是否加载。界面如何修改这份清单见[规则配置](rule-configuration.md)。

# 更新日志

每个版本对应一个 `## v<mod_version>-<minecraft_version>` 小节，GitHub Release 与 CurseForge 更新说明均从这里读取。

## v0.1.2-1.21.1

### 中文

适用于 NeoForge 1.21.1 (Java 21)。建议搭配 XLVLib 0.5.3。

- 新增弓弩改装卡，包括「弱点感应」和「关键延迟」，并扩充裂罅碎银掉落池。弓弩卡的属性、动态数值及「灵快节拍」触发效果改用 JSON 配置。
- 新增近战改装卡和角斗士套装加成，接入 XLVLib 连击系统。移除专家暴击卡。
- 「镀层斩铁」击杀后叠加暴击伤害，单层加成取决于卡牌强化等级。更新卡牌贴图，增益图标与触发卡牌一致，卡牌按 XLVLib 稀有度顺序排列。

### English

For NeoForge 1.21.1 (Java 21). Recommended with XLVLib 0.5.3.

- Added bow and crossbow mods, including Weakness Sense and Critical Delay, and expanded Rift Silver drops. Bow attributes, dynamic values and the Deft Tempo trigger are now configured in JSON.
- Added melee mods and a Gladiator set bonus that works with the XLVLib combo system. Removed the expert critical-hit cards.
- Gilded Steel Slash stacks critical damage on kills, with the bonus per stack determined by card rank. Updated card textures, matched buff icons to their source cards and adopted XLVLib rarity ordering.

## v0.1.1-1.21.1

### 中文

适用于 NeoForge 1.21.1（Java 21）。需要 XLVLib 0.5.1。

- 适配 XLVLib 0.5.1：依赖库 modid 改为 `xlvlib`，物品／配方／属性等命名空间与数据结构字段（`xlvlib_modding`、`xlvlib_attribute_modifiers`、`xlvlib_variant` 等）同步更新；CurseMaven 坐标改用 `curse.maven:xlvlib-1853695`。
- 随 XLVLib 0.5.1 获得泰辛工作台极性更换改进：更换极性不再要求槽位为空；改后容量不足时只自动卸下被改极性槽位的卡牌到背包，放不下则掉落在玩家身边。
- 破坏性：旧版数据包字段（`tcc_variant` 等）与旧存档物品 NBT 不自动迁移，升级前请备份。

### English

For NeoForge 1.21.1 (Java 21). Requires XLVLib 0.5.1.

- Adapted to XLVLib 0.5.1: the library mod id is now `xlvlib`; namespaces and data fields (`xlvlib_modding`, `xlvlib_attribute_modifiers`, `xlvlib_variant`, ...) were updated, and the CurseMaven coordinate is now `curse.maven:xlvlib-1853695`.
- Picks up the XLVLib 0.5.1 Teshin workbench polarity change: polarizing a slot no longer requires an empty slot; if the build exceeds capacity afterwards, only the card in the changed slot is uninstalled to the player's inventory (or dropped next to the player if the inventory is full).
- Breaking: old datapack fields (`tcc_variant`, ...) and old item NBT are not migrated automatically; back up saves before upgrading.

## v0.1.0-1.21.1

### 中文

适用于 NeoForge 1.21.1（Java 21）。需要 XLVLib 0.5.0。

- XLCustom 首个版本：面向通用武器改装件的 XLVLib 扩展内容包，后续会继续加入更多改装件。
- 首批提供 10 张近战改装卡及其变体、通用裂罅 `riven_general` 与专属卡「一骑当千」；支持剑、斧、镐、锹、锄与重锤，可通过数据包标签扩展可安装武器。
- 复用 XLVLib 的泰辛与裂罅工作台、容量与极性规则、融合升级和共享裂罅碎银。
- 裂罅池由数据包声明产物；裂罅碎银从已安装内容包的贡献条目中按权重抽取，包含恢复的 6 张近战卡掉落。

### English

For NeoForge 1.21.1 (Java 21). Requires XLVLib 0.5.0.

- Initial XLCustom release: a XLVLib content pack for general-purpose weapon modification cards, with more cards planned.
- Includes the first 10 melee modification cards and their variants, the general Riven, and Kikaku Ichijin. Swords, axes, pickaxes, shovels, hoes, and maces are supported; datapack tags can extend the valid weapon list.
- Reuses XLVLib's Teshin and Riven workbenches, capacity and polarity rules, fusion upgrades, and shared Rift Silver.
- Riven pools declare their output item and variant in datapack JSON. Rift Silver rolls once across weighted entries from installed content packs, including the six restored melee drops.

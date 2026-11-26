# GearInsight 更新日志（内部维护版）

本文件用于记录 **GearInsight（装备洞察）** 每个里程碑与版本的功能新增、数值调整、Bug 修复及构建状态。

---

## [0.1.0] - 2026-11-26

### Phase 3：轻量快捷键交互与发布元数据收尾

* **新增双端可自定义快捷键（零额外依赖）**：[GearInsightKeys.java](common/src/main/java/com/henry/gearinsight/client/GearInsightKeys.java) / [GearInsightState.java](common/src/main/java/com/henry/gearinsight/client/GearInsightState.java)
  * 默认 **`G` 键**：在背包/容器界面悬停武器时即时循环切换计算目标（`通用` → `对亡灵` → `对节肢` → `对水生`），同步重算对比主手与 10 格 DPS 条，非通用目标下在标题栏右上角显示青色目标徽标。
  * 默认 **`H` 键**：随时一键隐藏或恢复侧边对比卡片。
  * 仅在未聚焦输入框（如创造搜索框、铁砧重命名框）时触发，绝不劫持正常打字输入。
* **新增 `AQUATIC`（穿刺 Impaling）目标计算**：补全三叉戟穿刺附魔对水生生物的实时 DPS 对比。
* **补全发布元信息**：在 `fabric.mod.json` 与 `neoforge.mods.toml` 中接入 GitHub 主页、源码与 Issues 链接。
* **全品类装备与附魔真实数值适配**
  * **新增远程武器卡（弓 / 弩）**：计算满蓄力基础箭伤、平均暴击箭伤、装填耗时（`快速装填` -0.25s/级）与持续 DPS，并在 Shift 展示 `力量`、`冲击`、`火矢`、`无限`、`多重射击`、`穿透`。
  * **新增挖掘工具卡（镐 / 铲 / 锄 / 剪刀 / 工具组件物品）**：提取 `DataComponents.TOOL` 挖掘速度并计算 `效率`（`+lvl²+1`）与 `耐久` 倍率，并在 Shift 展示 `时运`（真实倍率 `1.33x / 1.75x / 2.2x`）、`精准采集`、`耐久`、`经验修补`；斧头保留战斗卡并在 Shift 同时展示挖掘附魔。
  * **新增功能装备卡（鞘翅 / 盾牌 / 钓鱼竿）**：分别展示有效耐久与滑翔分钟数、正面 100% 格挡、上钩等待缩减（`饵钓` -5s/级）与 `海之眷顾` 加成。
  * **清理无意义的 `Lv.X` 展示**：将 `深海探索者`（`-33% / -67% / -100% 水阻`）、`灵魂疾行`（`+40.5% / +51.0% / +61.5% 魂速`）、`迅捷潜行`（`45% / 60% / 75%`）、`风爆`（`1.2x / 1.75x / 2.2x`）、`激流`（`1.5x / 2.25x / 3.0x`）、`水下速掘`（`5x`）、`冰霜行者`（`3/4 格`）、`耐久`（非护甲 `2x/3x/4x`、护甲 `1.25x/1.36x/1.43x`）与 `经验修补` 全部替换为真实数值效果。

### Phase 2：RPG 像素风可视化对比卡片 UI

* **新增自定义像素风贴图（`assets/gearinsight/textures/gui/`）**
  * `card_weapon.png`（24×24，9-slice 鎏金斜角 RPG 边框 + 深石板底色）。
  * `card_armor.png`（24×24，9-slice 亮青金边框 + 金色角钉）。
  * `icons.png`（48×16，包含 16×16 像素剑、盾牌、红心图标）。
* **新增独立侧边对比卡片渲染（`GearCardRenderer` / `CardLayout` / `GearCardContext`）**
  * 通过共享 Mixin（`AbstractContainerScreenMixin` + `GuiGraphicsMixin`）在 Fabric 与 NeoForge 两端统一拦截物品 Tooltip 渲染，在原版提示框旁侧弹出独立卡片，支持屏幕边缘自动左右翻转与上下防越界钳位。
  * 绘制多彩分段式 RPG 对比进度条（金/青底色 + 翠绿升级增益段 + 绯红降级损失段）与紧致清晰的数值行，不破坏原版 Tooltip 排版且避免重复文字。
* **新增布局与进度条单元测试（`CardLayoutTest`）**
  * 覆盖左右自动翻转、上下屏幕边界钳位及分段进度条计算。

* **稳定性加固（`0.1.0` 实测前修复）**
  * **防崩溃兜底**：在 `GuiGraphicsMixin` 与 `GearCardRenderer` 加上异常捕获与单次日志限频，遇到异常模组物品时只跳过卡片渲染，绝不闪退客户端。
  * **OpenGL 渲染状态与 Z 轴分层修复**：渲染卡片前重置 `ShaderColor` 与 `defaultBlendFunc`，阴影（399）→ 9-slice 边框（400）→ 图标文字与进度条（401）严格分层并 `flush()`，末尾不再误关全局 `Blend`。
  * **NeoForge 共存清理**：以 `EventPriority.LOWEST` + `receiveCanceled = true` 监听 `RenderTooltipEvent.Pre`，被其他模组取消提示框时立刻清理 `GearCardContext`，杜绝状态残留。
  * **非有限属性安全钳位**：`CombatMath` 与 `GearExtractor` 过滤 `NaN` / `Infinity` 属性及缺失属性槽位。

* **卡片布局与交互精修（V4 版）**
  * **粗格子 + 非整格真实比例条**：保留 10 格 RPG 粗格子分隔线，支持单格内按精确像素比例填充（如综合减伤严格对应 `0–100%`，DPS / EHP 严格对应 `实际数值 / max(候选, 已装备)`）。
  * **武器双栏并列与纯数值差值**：将 `普攻` 与 `暴击` 并列分栏展示各自单次伤害、对应 DPS 与纯数值差值（去掉百分比），下方配一条统一 DPS 比例条；防具等效生命（EHP）同步去掉百分比括号，仅保留净增量数值。
  * **默认极简 + 按住 `Shift` 展开详情（`EnchantmentBonusExtractor`）**：平时悬停保持小巧紧凑；按住 `Shift` 时展开武器附魔真实数值收益（锋利/亡灵/节肢/穿刺/火焰附加/横扫之刃/抢夺/击退/致密/破甲/风爆，左右对齐无省略号）及防具四件套总属性三栏与防具附魔收益（保护/专项保护/摔落/荆棘/水下呼吸/深海探索者/灵魂疾行/迅捷潜行）。

### Phase 1：装备实战数值提取与 Tooltip 实时对比（`120010d`）

* **新增 MC 1.21.1 属性与附魔提取器（`GearExtractor`）**
  * 按原版 `AttributeModifier.Operation` 顺序解析 `ATTACK_DAMAGE`、`ATTACK_SPEED`、`ARMOR`、`ARMOR_TOUGHNESS`，兼容 Data Components 自定义属性与第三方模组装备。
  * 自动读取锋利（Sharpness）、亡灵杀手（Smite）、节肢杀手（Bane of Arthropods）、火焰附加（Fire Aspect）、保护（Protection）及火/爆/弹射物专项保护等级。
  * 仅识别人类护甲槽位（`HEAD` / `CHEST` / `LEGS` / `FEET`），自动排除雕刻南瓜、头颅、鞘翅和动物护甲。
* **新增装备实时对比模型（`GearComparison`）**
  * **武器对比**：对比玩家当前主手武器，计算持续 DPS、单次普攻/暴击伤害、暴击 DPS 及 `▲ / ▼` 百分比差值；带有亡灵杀手或节肢杀手时额外给出对应目标 DPS。
  * **护甲对比**：采用“4 件套虚拟替换”算法，结合当前已穿戴护甲重新计算护甲值 + 韧性衰减 + 保护 EPF 后的综合减伤率与等效生命值（EHP）差值；专项保护仅单独提示，不虚增通用 EHP。
* **新增双端游戏内 Tooltip 渲染（`GearTooltipHandler`）**
  * 接入 Fabric（`ItemTooltipCallback.EVENT`）与 NeoForge（`ItemTooltipEvent`），悬停装备即可显示中英文自适应的实战分析与对比结果。
  * 防护启动期搜索树构建（`player == null`）空指针问题，移除 `javax.annotation.Nullable` 以保证 Fabric 类路径编译通过。
* **新增单元测试与打包验证**
  * 添加 `CombatMathTest`（JUnit 5），9 项测试全部通过（覆盖武器附魔、钻石/下界合金保护 IV EHP、EPF 上限 20、差值计算与边界钳位）。
  * 全模块 `./gradlew build` 通过，已打出可用成品包：`gearinsight-fabric-1.21.1-0.1.0.jar`、`gearinsight-neoforge-1.21.1-0.1.0.jar`。

### 工程初始化（`0230033`）

* 基于 `MultiLoader-Template (1.21.1)` 搭建 `common` + `fabric` + `neoforge` 三模块纯客户端工程，移除旧版 `forge` 子模块。
* 完成核心数学引擎 `CombatMath`（1.21.1 伤害/暴击/DPS/护甲韧性/EPF/EHP 公式）、`GearCardRenderer` 脚手架、`en_us` / `zh_cn` 本地化文本、128×128 像素风图标、MIT 开源协议及 `DESIGN.md` 设计文档。

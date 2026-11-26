# GearInsight 更新日志（内部维护版）

本文件用于记录 **GearInsight（装备洞察）** 每个里程碑与版本的功能新增、数值调整、Bug 修复及构建状态。

---

## [开发中 / Phase 2–3 规划]

### 计划中
* **Phase 2 — RPG 像素风可视化对比卡片 UI**
  * 将 `GearCardRenderer` 实现为悬浮在原版 Tooltip 旁边的独立像素风侧边卡片。
  * 绘制 9-slice 边框、16×16 武器/护甲图标、属性进度条与红绿差值箭头。
* **Phase 3 — 交互优化、模组兼容与发布**
  * 悬停装备时按快捷键切换目标生物类型（通用 / 亡灵 / 节肢）。
  * 验证热门模组整合包武器/护甲兼容性，准备 Modrinth 与 CurseForge 发布素材。

---

## [0.1.0] - 2026-11-26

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

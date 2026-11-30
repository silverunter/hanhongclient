# HanHongClient

Minecraft **1.21.11 / Fabric** 暴力端（战斗辅助客户端）。UI 参考 SilverClient：
深色玻璃面板 + 霓虹红强调色 + 左侧图标栏 + 模块卡片开关 + 右侧实时设置面板。

![icon](src/main/resources/assets/hanhongclient/icon.png)

## 构建

需要 **JDK 25**（Loom 1.19 的构建要求；编译目标仍是 Java 21）、**Gradle 9.8**。

```bash
./gradlew build          # Windows: gradlew.bat build
```

> Mod Menu 的 Terraformers maven 在部分网络下不可达，因此编译依赖用仓库内的
> `libs/modmenu-17.0.0-beta.1.jar`（`modCompileOnly files(...)`），该 jar 不会打进产物。

产物：`build/libs/hanhongclient-1.2.0.jar`

## 安装

把 jar 丢进 `mods` 文件夹，同时安装 **Fabric API 0.141.5+1.21.11** 与 **Mod Menu 17.x**。

依赖：Minecraft 1.21.11、Fabric Loader ≥ 0.18、Fabric API、Mod Menu（可选但推荐）、Java 21 运行时。

## 使用

**打开方式：模组菜单**（不再占用任何快捷键）

1. 主界面或暂停菜单点 **Mods / 模组**（Mod Menu 提供的按钮）；
2. 列表里找到 **HanHongClient**，点右侧的齿轮 / 配置按钮。

关闭面板（右上角 × 或 `ESC`）会回到模组菜单，而不是直接回到游戏。

| 操作 | 说明 |
| --- | --- |
| 左键模块卡片 | 开关模块 |
| 左键卡片右侧箭头 | 选中模块，右侧显示设置 |
| 拖动滑条 | 调数值 |
| 点击色块 | 循环切换颜色预设 |
| 标题栏拖动 | 移动面板 |
| 搜索框 | 跨分类搜索模块 |
| `ESC` / × | 关闭（自动保存配置） |

配置保存在 `.minecraft/config/hanhongclient/config.json`。

## 模块

### Combat 战斗
- **KillAura** — 多目标光环：命中箱最近点测距、视线/穿墙双距离、角度·距离·血量排序、Cooldown/CPS 两种攻速、Always/OnHit/None 转向（改朝向 + 发 Look 包）
- **Reach** — 扩展实体与方块交互距离（`ENTITY_INTERACTION_RANGE` / `BLOCK_INTERACTION_RANGE`）
- **Velocity** — Vanilla 按百分比缩放击退（0% 无击退）/ Jump 起跳重置（`onEntityVelocityUpdate` 注入）
- **AutoClicker** — 按住左键按 CPS 连点 / 自动攻击准星目标
- **Criticals** — 攻击前起跳，让每一刀变成暴击（Jump / MiniJump）
- **AutoTotem** — 副手没有图腾时自动补上
- **KeepSprint** — 击打后保持疾跑
- **HitBox** — 放大其他实体的碰撞箱（`getBoundingBox` 注入）

### Movement 移动
- **Sprint** — 按前进键自动疾跑
- **Speed** — Strafe（每 tick 直接改写水平速度，暴力向）/ Vanilla（`MOVEMENT_SPEED` 属性倍率）
- **Flight** — Velocity（每 tick 覆写速度，高兼容）/ Abilities（创造飞行标记）
- **NoFall** — 下落时向服务器发 `OnGroundOnly` 包（本地改 fallDistance 对服务器无效）
- **Step** — `STEP_HEIGHT` 属性抬高跨步高度

### Render 渲染
- **ESP** — 实体描边（角标 / 完整盒 / 玩家·生物过滤 / 距离限制）
- **Tracers** — 视线拉线
- **Fullbright** — 夜视式全亮
- **Hud** — 水印、ArrayList、FPS/延迟/坐标

### Player 玩家
- **ChestStealer** — 开箱自动搬空
- **AutoTool** — 挖方块自动切最快工具，松手还原
- **FastPlace** — 取消放置冷却

### Misc 杂项
- **AntiAfk** — 定时随机转头 + 小跳 + 前后走（按键有释放计数，不会卡住前进键）
- **FastBreak** — 每 tick 追加挖掘进度

## 结构

```
com.hanhong.client
├── HanHongClient        入口：注册 HUD、世界渲染、tick
├── integration/         ModMenuIntegration（把 ClickGUI 注册为模组配置界面）
├── module/              Module / Category / ModuleManager，含 WorldRenderable、HudRenderable
├── modules/{combat,movement,render,player,misc}
├── setting/             Boolean / Number / Mode / Color 四种设置项
├── config/ConfigManager Gson 持久化
├── ui/                  Theme、Render2D、Icons、ClickGuiScreen、HudRenderer、WorldRenderer
├── utils/               PlayerUtils、RotationUtils、InvUtils、AttributeUtils、WorldDraw、Timer
└── mixin/               ClientPlayNetworkHandlerMixin、EntityMixin、MinecraftClientAccessor、DrawContextAccessor
```

## 1.21.9+ 渲染管线适配说明

1.21.9 之后 GUI 改成「收集 render state → 帧末统一回放」。实测**自己实现
`SimpleGuiElementRenderState` 提交的几何体不会显示**（文字走另一条通道所以正常），
因此渲染层现在只用原版接口：

- 所有实心矩形/渐变 = `DrawContext.fill` / `fillGradient`（内部就是原版
  `ColoredQuadGuiElementRenderState`）；
- 圆角矩形 = 中间一块 + 上下角各若干条 1px 横向带，按圆弧算左右内缩；
- 斜线（图标笔画）= 沿 x 轴切 1px 竖条，逐条算上下边界后 `fill`；
- 裁剪直接用 `context.enableScissor`（它会把矩形乘上当前矩阵，缩放后依然准确）；
- 面板整体按窗口自适应缩放（GUI scale 大到放不下 600×376 时等比缩小），
  鼠标坐标再用逆变换换回面板空间做命中测试。

这样文字、图形、原版控件全在同一条已验证的路径上，不再依赖自定义 render state。

## 注意

只在自己有权限的服务器 / 单人世界使用。多数公共服务器禁止此类客户端，
被发现会封号；部分反作弊会拦截属性类修改（Reach / Speed / Flight）。

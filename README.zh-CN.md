<h1 align="center"><img src="docs/readme/billiards-logo.gif" width="336" height="86" alt="台球"></h1>
<p align="center">
  <a href="https://github.com/arty12124/builard_physics/releases/download/v1.7.0/billiards-v1.7.0.jar"><img src="docs/readme/download-zh.png" width="148" height="42" alt="下载游戏"></a>
  <a href="https://github.com/arty12124/builard_physics/releases/tag/v1.7.0"><img src="docs/readme/release-zh.png" width="134" height="42" alt="v1.7.0 发布页"></a>
  <a href="https://t.me/artysolo"><img src="docs/readme/telegram.png" width="152" height="42" alt="Telegram @artysolo"></a>
</p>
<p align="center">
  <a href="README.md"><img src="docs/readme/language-ru.png" width="78" height="30" alt="Русский"></a>
  <a href="README.en.md"><img src="docs/readme/language-en.png" width="76" height="30" alt="English"></a>
  <img src="docs/readme/language-zh-active.png" width="81" height="30" alt="简体中文">
</p>

一款用 Java 编写的台球游戏。可以单人练球、在同一台电脑上双人打八球，也可以通过图表复盘每次击球。游戏内的按钮使用俄语。

![v1.7.0 的启动菜单，左侧选择模式，右侧演示开球](docs/screenshots/club-menu.gif)

<p>
  <a href="#快速开始"><img src="docs/readme/nav-start-zh.png" width="80" height="34" alt="快速开始"></a>
  <a href="#操作方法"><img src="docs/readme/nav-controls-zh.png" width="80" height="34" alt="操作方法"></a>
  <a href="#双人对局"><img src="docs/readme/nav-two-player-zh.png" width="80" height="34" alt="双人对局"></a>
  <a href="#击球图表"><img src="docs/readme/nav-charts-zh.png" width="80" height="34" alt="击球图表"></a>
  <a href="#游戏特效"><img src="docs/readme/nav-effects-zh.png" width="80" height="34" alt="游戏特效"></a>
</p>

## 快速开始

<p>
  <a href="https://github.com/arty12124/builard_physics/releases/download/v1.7.0/billiards-v1.7.0.jar"><img src="docs/readme/download-zh.png" width="148" height="42" alt="下载游戏"></a>
  <a href="https://adoptium.net/temurin/releases/?version=21"><img src="docs/readme/java-zh.png" width="115" height="42" alt="下载 Java 21+"></a>
</p>

在下载目录打开终端，运行以下命令。

![在终端输入启动命令后，游戏菜单打开](docs/readme/launch-demo.gif)

~~~sh
java -jar billiards-v1.7.0.jar
~~~

选择 **Играть одному** 开始单人练习，或选择 **Играть вдвоём** 开始本地双人游戏。菜单中的开球演示可以停止或重播。

## 操作方法

![v1.7.0 单人练习界面，桌面显示瞄准线，右侧是彩色力度刻度](docs/screenshots/v1.7.0/solo-match.png)

| 动作 | 操作 | 演示 |
| --- | --- | --- |
| **瞄准** | 在台面上按住鼠标左键，沿球杆的横向拖动。也可以直接输入角度。 | ![拖动鼠标瞄准](docs/readme/control-aim.gif) |
| **击球** | 在右侧刻度上向下拉动球杆，然后松开。绿色表示力度较小，红色表示力度较大。 | ![下拉球杆再松开击球](docs/readme/control-pull.gif) |
| **单独设定力度** | 点击力度刻度，再点击 **Удар** 或按 **Enter**。 | ![点击选择力度再击球](docs/readme/control-set.gif) |

**瞄准线。** 金色线显示母球第一次碰撞前的路径。白色虚线和浅绿色线分别表示碰撞后母球和目标球的大致走向。

**单人练习。** 将 15 颗目标球全部打入袋中。可以在游戏内的选择面板中更换球杆和球桌。在 **Настройки → Показывать результаты ударов** 中可以开关进球和未进球动画。

## 双人对局

![在樱花球桌上的双人对局，计分板分别显示全色球和条纹球](docs/screenshots/v1.7.0/two-player-match.png)

- **开局前**为两位玩家分别选一支球杆，再选一张共用球桌。对局中不能更换。
- **玩家 1** 打 1–7 号全色球，**玩家 2** 打 9–15 号条纹球。打进对手的球，记入对手的那一组。
- **继续击球**的条件是打进本组球且母球没有落袋。否则，等所有球停稳后换对手击球。
- **获胜条件**是先打进本组全部七颗球，再用单独的一杆打进 8 号球。提前打进 8 号球，或同一杆让 8 号球和母球都落袋，对手获胜。

**Новая партия** 会重置比分，**Режим игры** 会返回启动菜单。

## 击球图表

![v1.7.0 的击球图表，展示开球后的记录、数据摘要和曲线](docs/screenshots/v1.7.0/trends.png)

等球停稳后打开 **Тренды**。游戏保留当前对局最近 30 次已完成的击球。选择一条记录，开启想看的指标，将鼠标移到图表上即可查看采样值。也可以将记录保存为 `.bil` 文件，之后重新打开。

**События** 会打开碰撞、碰库和落袋事件的日志。

## 游戏特效

### 龙焰球杆

![龙焰球杆击球时喷出火焰](docs/screenshots/dragon-maw.gif)

<details>
<summary>机械球杆、樱花球桌与击球反馈</summary>

#### 机械球杆

![机械球杆](docs/screenshots/cyborg-cannon.gif)

#### 樱花球桌上的飘落花瓣

![樱花球桌上的飘落花瓣](docs/screenshots/table-sakura-motion.gif)

#### 进球动画

![进球动画](docs/screenshots/pocket-ball-rise.gif)

#### 未进球动画

![未进球动画](docs/screenshots/miss-lettering.gif)

</details>

<details>
<summary>构建、测试与物理模型</summary>

在 Windows 上使用 JDK 21 或更新版本，并配置 `PATH` 或 `JAVA_HOME`。

~~~powershell
.\run.cmd          # 构建并运行
.\run.cmd build    # 在 build 目录生成 JAR
.\run.cmd test     # 运行模型测试
~~~

在 IntelliJ IDEA 中，将 `src` 标记为 Sources Root，再运行 `billiards.BilliardsApp`。

物理模型采用 **1/240 秒**的固定时间步长，模拟球之间的弹性碰撞、碰库反弹、落袋以及 **0.32 米/秒²** 的摩擦减速度。模型只计算平面运动，不考虑球的旋转。

[课程设计报告（俄语）](%D0%9A%D1%83%D1%80%D1%81%D0%BE%D0%B2%D0%B0%D1%8F%20%D1%80%D0%B0%D0%B1%D0%BE%D1%82%D0%B0%20%E2%80%94%20%D0%A6%D0%B8%D1%84%D1%80%D0%BE%D0%B2%D0%B0%D1%8F%20%D0%BC%D0%BE%D0%B4%D0%B5%D0%BB%D1%8C%20%D0%B8%D0%B3%D1%80%D1%8B%20%D0%B2%20%D0%B1%D0%B8%D0%BB%D1%8C%D1%8F%D1%80%D0%B4.docx) · [物理模型代码](src/billiards/BilliardsModel.java) · [模型测试](test/billiards/ModelChecks.java)

</details>

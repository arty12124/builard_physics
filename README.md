<h1 align="center"><img src="docs/readme/billiards-logo.gif" width="336" height="86" alt="Бильярд"></h1>
<p align="center">
  <a href="https://github.com/arty12124/builard_physics/releases/download/v1.7.0/billiards-v1.7.0.jar"><img src="docs/readme/download-ru.png" width="148" height="42" alt="Скачать игру"></a>
  <a href="https://github.com/arty12124/builard_physics/releases/tag/v1.7.0"><img src="docs/readme/release-ru.png" width="134" height="42" alt="Релиз v1.7.0"></a>
  <a href="https://t.me/artysolo"><img src="docs/readme/telegram.png" width="152" height="42" alt="Telegram @artysolo"></a>
</p>
<p align="center">
  <img src="docs/readme/language-ru-active.png" width="78" height="30" alt="Русский">
  <a href="#english"><img src="docs/readme/language-en.png" width="76" height="30" alt="English"></a>
  <a href="#简体中文"><img src="docs/readme/language-zh.png" width="81" height="30" alt="简体中文"></a>
</p>

Бильярд на Java. Тренируй удары в одиночку, сыграй в восьмёрку вдвоём за одним компьютером или разбери удар по графикам.

![Стартовое меню v1.7.0. Слева выбор режима, справа бильярдный стол с демонстрацией разбоя](docs/screenshots/club-menu.gif)

<p>
  <a href="#быстрый-запуск"><img src="docs/readme/nav-start-ru.png" width="125" height="34" alt="Быстрый запуск"></a>
  <a href="#управление"><img src="docs/readme/nav-controls-ru.png" width="100" height="34" alt="Управление"></a>
  <a href="#игра-вдвоём"><img src="docs/readme/nav-two-player-ru.png" width="106" height="34" alt="Игра вдвоём"></a>
  <a href="#тренды"><img src="docs/readme/nav-charts-ru.png" width="80" height="34" alt="Тренды"></a>
  <a href="#эффекты"><img src="docs/readme/nav-effects-ru.png" width="82" height="34" alt="Эффекты"></a>
</p>

## Быстрый запуск

<p>
  <a href="https://github.com/arty12124/builard_physics/releases/download/v1.7.0/billiards-v1.7.0.jar"><img src="docs/readme/download-ru.png" width="148" height="42" alt="Скачать игру"></a>
  <a href="https://adoptium.net/temurin/releases/?version=21"><img src="docs/readme/java-ru.png" width="129" height="42" alt="Скачать Java 21+"></a>
</p>

Открой терминал в папке загрузки и выполни команду.

![Команда запуска набирается в терминале, затем открывается меню игры](docs/readme/launch-demo.gif)

~~~sh
java -jar billiards-v1.7.0.jar
~~~

В меню выбери **Играть одному** или **Играть вдвоём**. Демонстрацию разбоя справа можно остановить или повторить.

## Управление

![Одиночная игра v1.7.0. На сукне видны линии прицела, справа — цветная шкала силы](docs/screenshots/v1.7.0/solo-match.png)

| Действие | Как сделать | Демонстрация |
| --- | --- | --- |
| **Прицелиться** | Зажми левую кнопку мыши на сукне и потяни поперёк кия. Угол можно ввести вручную. | ![Наведение прицела мышью](docs/readme/control-aim.gif) |
| **Ударить** | Потяни кий на правой шкале вниз и отпусти. Зелёные риски показывают слабый удар, красные — сильный. | ![Натяжение кия и удар](docs/readme/control-pull.gif) |
| **Задать силу отдельно** | Щёлкни по шкале, затем нажми **Удар** или **Enter**. | ![Выбор силы щелчком и кнопка «Удар»](docs/readme/control-set.gif) |

**Линии прицела.** Золотая — путь битка до первого контакта. Белый пунктир и мятная линия — примерные направления битка и прицельного шара после контакта.

**Одиночная игра.** Забей все 15 прицельных шаров. Кий и стол меняются через встроенные галереи. Анимации промаха и попадания отключаются в **Настройки → Показывать результаты ударов**.

## Игра вдвоём

![Партия вдвоём на столе «Сакура». На табло отдельно видны сплошные и полосатые шары](docs/screenshots/v1.7.0/two-player-match.png)

- **До партии** выберите два кия и общий стол. Оформление фиксируется до конца игры.
- **Игрок 1** забивает сплошные шары № 1–7. **Игрок 2** — полосатые № 9–15. Если забил шар соперника, он идёт в счёт его группы.
- **Ход остаётся у тебя**, если забил шар своей группы и биток остался на столе. В остальных случаях ход переходит после остановки шаров.
- **Для победы** забей все семь своих шаров, затем отдельным ударом — восьмёрку. Если восьмёрка падает раньше или вместе с битком, выигрывает соперник.

Кнопка **Новая партия** сбрасывает счёт. **Режим игры** возвращает в меню.

## Тренды

![Окно «Тренды» v1.7.0 после разбоя. Слева история ударов, справа сводка и графики](docs/screenshots/v1.7.0/trends.png)

Открой **Тренды** после остановки шаров. В истории текущей партии доступны последние 30 завершённых ударов. Выбери удар, включи нужные показатели и наведи курсор на график, чтобы увидеть отсчёт. Запись можно сохранить в `.bil` и открыть позже.

Окно **События** показывает журнал столкновений, отскоков и попаданий в лузы.

## Эффекты

### Кий «Дракон»

![Кий «Дракон» выпускает пламя при ударе](docs/screenshots/dragon-maw.gif)

<details>
<summary>Кий «Киборг», стол «Сакура» и результаты удара</summary>

#### Кий «Киборг»

![Кий «Киборг»](docs/screenshots/cyborg-cannon.gif)

#### Лепестки на столе «Сакура»

![Лепестки на столе «Сакура»](docs/screenshots/table-sakura-motion.gif)

#### Вылет забитого шара

![Вылет забитого шара](docs/screenshots/pocket-ball-rise.gif)

#### Анимация «МИМО»

![Анимация «МИМО»](docs/screenshots/miss-lettering.gif)

</details>

<details>
<summary>Сборка, проверки и физическая модель</summary>

На Windows понадобится JDK 21 или новее в `PATH` или `JAVA_HOME`.

~~~powershell
.\run.cmd          # собрать и запустить
.\run.cmd build    # собрать JAR в build
.\run.cmd test     # запустить проверки модели
~~~

Из IntelliJ IDEA отметь `src` как Sources Root и запусти `billiards.BilliardsApp`.

Модель считает движение с шагом **1/240 с**. В ней учитываются упругие столкновения шаров, отскоки от бортов, попадания в лузы и торможение с замедлением **0,32 м/с²**. Движение моделируется в плоскости без вращения.

[Пояснительная записка к курсовой](%D0%9A%D1%83%D1%80%D1%81%D0%BE%D0%B2%D0%B0%D1%8F%20%D1%80%D0%B0%D0%B1%D0%BE%D1%82%D0%B0%20%E2%80%94%20%D0%A6%D0%B8%D1%84%D1%80%D0%BE%D0%B2%D0%B0%D1%8F%20%D0%BC%D0%BE%D0%B4%D0%B5%D0%BB%D1%8C%20%D0%B8%D0%B3%D1%80%D1%8B%20%D0%B2%20%D0%B1%D0%B8%D0%BB%D1%8C%D1%8F%D1%80%D0%B4.docx) · [Код модели](src/billiards/BilliardsModel.java) · [Проверки](test/billiards/ModelChecks.java)

</details>

---

## English
<p align="center">
  <a href="https://github.com/arty12124/builard_physics/releases/download/v1.7.0/billiards-v1.7.0.jar"><img src="docs/readme/download-en.png" width="148" height="42" alt="Download game"></a>
  <a href="https://github.com/arty12124/builard_physics/releases/tag/v1.7.0"><img src="docs/readme/release-en.png" width="134" height="42" alt="Release v1.7.0"></a>
  <a href="https://t.me/artysolo"><img src="docs/readme/telegram.png" width="152" height="42" alt="Telegram @artysolo"></a>
</p>
<p align="center">
  <a href="#readme"><img src="docs/readme/language-ru.png" width="78" height="30" alt="Русский"></a>
  <img src="docs/readme/language-en-active.png" width="76" height="30" alt="English">
  <a href="#简体中文"><img src="docs/readme/language-zh.png" width="81" height="30" alt="简体中文"></a>
</p>

A Java pool game for solo practice and local eight-ball. Review completed shots in the built-in charts. The game’s controls are labeled in Russian.

![The v1.7.0 start menu with mode selection on the left and a break demonstration on the right](docs/screenshots/club-menu.gif)

<p>
  <a href="#quick-start"><img src="docs/readme/nav-start-en.png" width="90" height="34" alt="Quick start"></a>
  <a href="#controls"><img src="docs/readme/nav-controls-en.png" width="80" height="34" alt="Controls"></a>
  <a href="#two-players"><img src="docs/readme/nav-two-player-en.png" width="97" height="34" alt="Two players"></a>
  <a href="#shot-charts"><img src="docs/readme/nav-charts-en.png" width="92" height="34" alt="Shot charts"></a>
  <a href="#effects"><img src="docs/readme/nav-effects-en.png" width="80" height="34" alt="Effects"></a>
</p>

### Quick start

<p>
  <a href="https://github.com/arty12124/builard_physics/releases/download/v1.7.0/billiards-v1.7.0.jar"><img src="docs/readme/download-en.png" width="148" height="42" alt="Download game"></a>
  <a href="https://adoptium.net/temurin/releases/?version=21"><img src="docs/readme/java-en.png" width="101" height="42" alt="Get Java 21+"></a>
</p>

Open a terminal in your downloads folder and run the command.

![The launch command is typed in the terminal, then the game menu opens](docs/readme/launch-demo.gif)

~~~sh
java -jar billiards-v1.7.0.jar
~~~

Choose **Играть одному** for solo practice or **Играть вдвоём** for a local match. You can stop or replay the break demonstration.

### Controls

![Solo practice in v1.7.0, with aiming guides and the color-coded power scale on the right](docs/screenshots/v1.7.0/solo-match.png)

| Action | How | Demo |
| --- | --- | --- |
| **Aim** | Hold the left mouse button on the felt and drag across the cue. You can also enter the angle directly. | ![Aim by dragging the mouse](docs/readme/control-aim.gif) |
| **Shoot** | Pull the cue down on the right-hand scale and release. Green marks indicate low power and red marks indicate high power. | ![Pull and release the cue](docs/readme/control-pull.gif) |
| **Set power separately** | Click the scale, then press **Удар** or **Enter**. | ![Click to set power, then shoot](docs/readme/control-set.gif) |

**Aiming guides.** Gold marks the cue ball's path to first contact. The white dashed line and the mint line show the approximate paths of the cue ball and object ball after contact.

**Solo practice.** Pocket all 15 object balls. Use the in-game galleries to change the cue and table. Toggle miss and pocket animations under **Настройки → Показывать результаты ударов**.

### Two players

![A local match on the Sakura table, with separate sets of solids and stripes on the scoreboard](docs/screenshots/v1.7.0/two-player-match.png)

- **Before the match**, pick a cue for each player and a shared table. Those choices stay fixed until the match ends.
- **Player 1** plays solids 1–7. **Player 2** plays stripes 9–15. Pocketing an opponent’s ball counts toward their group.
- **Keep your turn** if you pocket a ball from your group and the cue ball stays on the table. Otherwise the turn passes once the balls stop.
- **To win**, clear your seven balls, then pocket the eight on a separate shot. Pocket the eight early or scratch on the eight and your opponent wins.

**Новая партия** resets the score. **Режим игры** returns to the start menu.

### Shot charts

![Shot charts in v1.7.0 after a break, with shot history, summary and graphs](docs/screenshots/v1.7.0/trends.png)

Open **Тренды** after the balls stop. The current match keeps its last 30 completed shots. Select one, toggle the measurements you want to see, and hover over the chart to read a sample. Save a recording as a `.bil` file to open it again later.

**События** opens a log of ball collisions, cushion rebounds, and pockets.

### Effects

#### Dragon cue

![The Dragon cue sends out a burst of flame on impact](docs/screenshots/dragon-maw.gif)

<details>
<summary>Cyborg cue, Sakura table, and shot feedback</summary>

##### Cyborg cue

![Cyborg cue](docs/screenshots/cyborg-cannon.gif)

##### Petals on the Sakura table

![Petals on the Sakura table](docs/screenshots/table-sakura-motion.gif)

##### Pocketed ball animation

![Pocketed ball animation](docs/screenshots/pocket-ball-rise.gif)

##### Miss animation

![Miss animation](docs/screenshots/miss-lettering.gif)

</details>

<details>
<summary>Build instructions, tests, and physics</summary>

On Windows, use JDK 21 or later on `PATH` or in `JAVA_HOME`.

~~~powershell
.\run.cmd          # build and run
.\run.cmd build    # build the JAR in build
.\run.cmd test     # run the model checks
~~~

In IntelliJ IDEA, mark `src` as Sources Root and run `billiards.BilliardsApp`.

The model runs at a fixed **1/240-second** step. It simulates elastic ball collisions, cushion rebounds, pockets, and friction at **0.32 m/s²**. Motion is two-dimensional without spin.

[Coursework report in Russian](%D0%9A%D1%83%D1%80%D1%81%D0%BE%D0%B2%D0%B0%D1%8F%20%D1%80%D0%B0%D0%B1%D0%BE%D1%82%D0%B0%20%E2%80%94%20%D0%A6%D0%B8%D1%84%D1%80%D0%BE%D0%B2%D0%B0%D1%8F%20%D0%BC%D0%BE%D0%B4%D0%B5%D0%BB%D1%8C%20%D0%B8%D0%B3%D1%80%D1%8B%20%D0%B2%20%D0%B1%D0%B8%D0%BB%D1%8C%D1%8F%D1%80%D0%B4.docx) · [Physics model](src/billiards/BilliardsModel.java) · [Model checks](test/billiards/ModelChecks.java)

</details>

---

## 简体中文
<p align="center">
  <a href="https://github.com/arty12124/builard_physics/releases/download/v1.7.0/billiards-v1.7.0.jar"><img src="docs/readme/download-zh.png" width="148" height="42" alt="下载游戏"></a>
  <a href="https://github.com/arty12124/builard_physics/releases/tag/v1.7.0"><img src="docs/readme/release-zh.png" width="134" height="42" alt="v1.7.0 发布页"></a>
  <a href="https://t.me/artysolo"><img src="docs/readme/telegram.png" width="152" height="42" alt="Telegram @artysolo"></a>
</p>
<p align="center">
  <a href="#readme"><img src="docs/readme/language-ru.png" width="78" height="30" alt="Русский"></a>
  <a href="#english"><img src="docs/readme/language-en.png" width="76" height="30" alt="English"></a>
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

### 快速开始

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

### 操作方法

![v1.7.0 单人练习界面，桌面显示瞄准线，右侧是彩色力度刻度](docs/screenshots/v1.7.0/solo-match.png)

| 动作 | 操作 | 演示 |
| --- | --- | --- |
| **瞄准** | 在台面上按住鼠标左键，沿球杆的横向拖动。也可以直接输入角度。 | ![拖动鼠标瞄准](docs/readme/control-aim.gif) |
| **击球** | 在右侧刻度上向下拉动球杆，然后松开。绿色表示力度较小，红色表示力度较大。 | ![下拉球杆再松开击球](docs/readme/control-pull.gif) |
| **单独设定力度** | 点击力度刻度，再点击 **Удар** 或按 **Enter**。 | ![点击选择力度再击球](docs/readme/control-set.gif) |

**瞄准线。** 金色线显示母球第一次碰撞前的路径。白色虚线和浅绿色线分别表示碰撞后母球和目标球的大致走向。

**单人练习。** 将 15 颗目标球全部打入袋中。可以在游戏内的选择面板中更换球杆和球桌。在 **Настройки → Показывать результаты ударов** 中可以开关进球和未进球动画。

### 双人对局

![在樱花球桌上的双人对局，计分板分别显示全色球和条纹球](docs/screenshots/v1.7.0/two-player-match.png)

- **开局前**为两位玩家分别选一支球杆，再选一张共用球桌。对局中不能更换。
- **玩家 1** 打 1–7 号全色球，**玩家 2** 打 9–15 号条纹球。打进对手的球，记入对手的那一组。
- **继续击球**的条件是打进本组球且母球没有落袋。否则，等所有球停稳后换对手击球。
- **获胜条件**是先打进本组全部七颗球，再用单独的一杆打进 8 号球。提前打进 8 号球，或同一杆让 8 号球和母球都落袋，对手获胜。

**Новая партия** 会重置比分，**Режим игры** 会返回启动菜单。

### 击球图表

![v1.7.0 的击球图表，展示开球后的记录、数据摘要和曲线](docs/screenshots/v1.7.0/trends.png)

等球停稳后打开 **Тренды**。游戏保留当前对局最近 30 次已完成的击球。选择一条记录，开启想看的指标，将鼠标移到图表上即可查看采样值。也可以将记录保存为 `.bil` 文件，之后重新打开。

**События** 会打开碰撞、碰库和落袋事件的日志。

### 游戏特效

#### 龙焰球杆

![龙焰球杆击球时喷出火焰](docs/screenshots/dragon-maw.gif)

<details>
<summary>机械球杆、樱花球桌与击球反馈</summary>

##### 机械球杆

![机械球杆](docs/screenshots/cyborg-cannon.gif)

##### 樱花球桌上的飘落花瓣

![樱花球桌上的飘落花瓣](docs/screenshots/table-sakura-motion.gif)

##### 进球动画

![进球动画](docs/screenshots/pocket-ball-rise.gif)

##### 未进球动画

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

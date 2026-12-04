<h1 align="center"><img src="docs/readme/billiards-logo.gif" width="336" height="86" alt="Billiards"></h1>
<p align="center">
  <a href="https://github.com/arty12124/builard_physics/releases/download/v1.7.0/billiards-v1.7.0.jar"><img src="docs/readme/download-en.png" width="148" height="42" alt="Download game"></a>
  <a href="https://github.com/arty12124/builard_physics/releases/tag/v1.7.0"><img src="docs/readme/release-en.png" width="134" height="42" alt="Release v1.7.0"></a>
  <a href="https://t.me/artysolo"><img src="docs/readme/telegram.png" width="152" height="42" alt="Telegram @artysolo"></a>
</p>
<p align="center">
  <a href="README.md"><img src="docs/readme/language-ru.png" width="78" height="30" alt="Русский"></a>
  <img src="docs/readme/language-en-active.png" width="76" height="30" alt="English">
  <a href="README.zh-CN.md"><img src="docs/readme/language-zh.png" width="81" height="30" alt="简体中文"></a>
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

## Quick start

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

## Controls

![Solo practice in v1.7.0, with aiming guides and the color-coded power scale on the right](docs/screenshots/v1.7.0/solo-match.png)

| Action | How | Demo |
| --- | --- | --- |
| **Aim** | Hold the left mouse button on the felt and drag across the cue. You can also enter the angle directly. | ![Aim by dragging the mouse](docs/readme/control-aim.gif) |
| **Shoot** | Pull the cue down on the right-hand scale and release. Green marks indicate low power and red marks indicate high power. | ![Pull and release the cue](docs/readme/control-pull.gif) |
| **Set power separately** | Click the scale, then press **Удар** or **Enter**. | ![Click to set power, then shoot](docs/readme/control-set.gif) |

**Aiming guides.** Gold marks the cue ball's path to first contact. The white dashed line and the mint line show the approximate paths of the cue ball and object ball after contact.

**Solo practice.** Pocket all 15 object balls. Use the in-game galleries to change the cue and table. Toggle miss and pocket animations under **Настройки → Показывать результаты ударов**.

## Two players

![A local match on the Sakura table, with separate sets of solids and stripes on the scoreboard](docs/screenshots/v1.7.0/two-player-match.png)

- **Before the match**, pick a cue for each player and a shared table. Those choices stay fixed until the match ends.
- **Player 1** plays solids 1–7. **Player 2** plays stripes 9–15. Pocketing an opponent’s ball counts toward their group.
- **Keep your turn** if you pocket a ball from your group and the cue ball stays on the table. Otherwise the turn passes once the balls stop.
- **To win**, clear your seven balls, then pocket the eight on a separate shot. Pocket the eight early or scratch on the eight and your opponent wins.

**Новая партия** resets the score. **Режим игры** returns to the start menu.

## Shot charts

![Shot charts in v1.7.0 after a break, with shot history, summary and graphs](docs/screenshots/v1.7.0/trends.png)

Open **Тренды** after the balls stop. The current match keeps its last 30 completed shots. Select one, toggle the measurements you want to see, and hover over the chart to read a sample. Save a recording as a `.bil` file to open it again later.

**События** opens a log of ball collisions, cushion rebounds, and pockets.

## Effects

### Dragon cue

![The Dragon cue sends out a burst of flame on impact](docs/screenshots/dragon-maw.gif)

<details>
<summary>Cyborg cue, Sakura table, and shot feedback</summary>

#### Cyborg cue

![Cyborg cue](docs/screenshots/cyborg-cannon.gif)

#### Petals on the Sakura table

![Petals on the Sakura table](docs/screenshots/table-sakura-motion.gif)

#### Pocketed ball animation

![Pocketed ball animation](docs/screenshots/pocket-ball-rise.gif)

#### Miss animation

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

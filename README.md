<p align="center"><img src="kisa/packaging/kisa.png" width="120" alt="Kisa icon"></p>

# Kisa: a task planner with a cat that keeps you on time

Kisa is a desktop to-do app written in **Java 21** with **JavaFX 21**. You plan tasks by date, time and
priority, and Kisa (the cat) keeps an eye on your deadlines:

- **Date + time for every task.** Pick a date with the calendar and an optional time with the built-in
  time picker. Tasks without a time are due at the end of their day.
- **"Well done!"**: checking a task off shows a congratulation message.
- **30-minute reminder**: a yellow *Deadline coming up* alert pops up 30 minutes before a deadline.
- **Overdue warning**: a red *Overdue* alert pops up when a deadline passes and the task isn't done.
  Both alerts are small **always-on-top windows**, so they appear above every other app on the desktop.
- Weekly calendar with dots on days that have tasks, colour-coded priorities (High / Medium / Low),
  edit/delete via double-click or right-click, and a mood line ("Kisa is happy / mad / bored").
- Packaged as a **double-clickable app** with its own icon (Linux desktop shortcut, `Kisa.app` on macOS,
  `Kisa.exe` on Windows).


## Required software

| Software | Version | Notes |
|---|---|---|
| JDK (Java Development Kit) | **21 or newer** (tested with OpenJDK 25.0.5) | Must include `jlink` and `jpackage` to build the clickable app (all standard JDKs do). |
| Apache Maven | 3.8 or newer | Downloads all libraries automatically. |
| Internet connection | first build only | Maven downloads JavaFX and JUnit from Maven Central. |

Tested on **Kali Linux (x86-64)**. The code and build script also support macOS and Windows (see below),
but those were not tested.

## Dependencies

Declared in [`kisa/pom.xml`](kisa/pom.xml) and downloaded automatically by Maven:

| Library | Version | Purpose |
|---|---|---|
| `org.openjfx:javafx-controls` (+ `javafx-graphics`, `javafx-base`) | 21.0.5 | GUI toolkit. Maven picks the right native build for your OS/CPU. |
| `org.junit.jupiter:junit-jupiter` | 5.11.3 | Unit tests (test scope only). |
| `org.openjfx:javafx-maven-plugin` | 0.0.8 | `mvn javafx:run` |
| `maven-surefire-plugin` | 3.5.2 | Runs the JUnit 5 tests |
| `maven-dependency-plugin` | 3.8.1 | Copies JavaFX jars for packaging |

## Setup

```bash
git clone https://github.com/govher-s/Kisa.git
cd Kisa/kisa          # the Maven project lives in the kisa/ folder
java -version         # should print 21 or higher
mvn -version
```

**Installing the tools**
- *Linux (Debian/Ubuntu/Kali):* `sudo apt install openjdk-21-jdk maven`
- *macOS (Homebrew):* `brew install openjdk@21 maven`, then
  `sudo ln -sfn "$(brew --prefix openjdk@21)/libexec/openjdk.jdk" /Library/Java/JavaVirtualMachines/openjdk-21.jdk`
- *Windows:* install a JDK 21 (e.g. Eclipse Temurin) and Maven, and add both to `PATH`.

## How to run

Run all commands below inside the `kisa/` folder (`cd kisa`).

### Option 1: run from source (quickest)
```bash
mvn javafx:run
```

### Option 2: build the double-clickable app
```bash
./build-app.sh
```
This compiles Kisa, bundles a small Java runtime with JavaFX inside it (no Java install needed to run the
result), and creates:

| OS | Result | How to open |
|---|---|---|
| Linux | `dist/Kisa/bin/Kisa` + a **Kisa** icon on the desktop and in the app menu | Double-click the cat icon |
| macOS | `dist/Kisa.app` | Drag into *Applications*, open from Launchpad/Spotlight |
| Windows (Git Bash) | `dist/Kisa/Kisa.exe` | Double-click `Kisa.exe` (put an icon at `packaging/kisa.ico` first) |

The app must be built on the OS it will run on (a Linux machine can't produce a Windows `.exe`).
If macOS says *"Kisa can't be opened"* for a copy built on another Mac, right-click → **Open** once, or
run `xattr -cr /Applications/Kisa.app`.

### Try the alerts with example tasks
```bash
tools/demo.sh
```
Opens Kisa with example tasks: one due in 10 minutes and one already overdue, so the yellow
reminder and red overdue alerts appear straight away. `tools/demo.sh --screenshot 30` waits 30 seconds
(time to minimise other windows), takes a full-screen screenshot into `docs/screenshots/`, then closes.

### Run the tests
```bash
mvn test
```
Expected result: `Tests run: 14, Failures: 0, Errors: 0`. Sample output is in
`test-results/` in the submission ZIP.

## How to use

1. Click **+** to add a task: enter a title, choose a priority and date, and optionally tick **Set time** and
   choose the hour and minute.
2. Click a day in the calendar to see its tasks. Use ‹ › to change week, and **Calendar** to collapse it.
3. **Double-click** a task to edit it; **right-click** for *Edit / Delete*.
4. Tick the circle to finish a task, and Kisa says **"Well done!"**.
5. Keep Kisa running (it can be minimised). 30 minutes before a deadline a yellow reminder appears in
   the top-right corner of the screen. If the deadline passes, a red *Overdue* alert appears. Click an
   alert to dismiss it. Alerts close by themselves when the task is finished, rescheduled or deleted.

## Known limitations

- Tasks are kept **in memory only**; they are lost when Kisa is closed.
- Alerts only appear while Kisa is running.
- Alerts are shown on the primary monitor.
- The time picker uses the 24-hour clock.

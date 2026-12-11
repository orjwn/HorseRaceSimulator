# Horse Race Simulator

Race horses in a Java console simulation or on an animated JavaFX track. Written by orjuwan.

## Part 2 · JavaFX simulator

![Three horses and jockeys racing toward the chequered finish line, with the live leader and race progress displayed](docs/images/race-in-progress.png)

The JavaFX app shows the live leader, marks fallen horses, and highlights the winner. You can create and edit horses, view their wins and odds, choose a race distance, and place a simulated bet.

### Run the JavaFX app

Install JDK 22 and set `JAVA_HOME` to its installation directory. The included Maven wrapper downloads Maven and the project dependencies on the first run.

From the repository root, run these commands in Windows PowerShell.

```powershell
cd Part2
.\mvnw.cmd javafx:run
```

On macOS or Linux, run these commands.

```sh
cd Part2
sh ./mvnw javafx:run
```

In the app, choose a horse in **Bet on**, enter a simulated bet amount, select a distance, and click **Start race**.

## Part 1 · Console simulator

Open `Part1` in your Java IDE and run [`Part1/src/Main.java`](Part1/src/Main.java). It starts a four-horse race in the terminal.

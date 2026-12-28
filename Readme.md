# 🎮 Hangman Game (Java Swing)

An interactive **Hangman Game** built using **Java Swing**, featuring animations, multiple categories, hints, and a timer-based challenge.

---

## 🚀 Features

* 🎯 Multiple Categories: Fruits, Vegetables, Cars, Cricket
* ⌨️ Keyboard-based input (A–Z)
* ⏱️ 60-second countdown timer
* 💡 Hint system with limited usage
* 🎬 Smooth animations (fade + letter pop effects)
* 🧍 Hangman visual progression (image-based)
* 🔁 Restart and Main Menu functionality
* 🏆 Win / Lose / Timeout game states
* 🎨 Custom UI rendering using `Graphics2D`

---

## 🛠️ Tech Stack

* Java
* Java Swing (GUI)
* AWT Graphics
* Event Handling (KeyListener, Timer)

---

## 📁 Project Structure

```
HangmanGame.java   → Main game logic & UI  
Word.java          → Word lists & hints  
images/            → Hangman images (hm0.png → hm7.png)
```

---

## ▶️ How to Run

This project uses Gradle and Java 21.
Open the project in IntelliJ and load it as a Gradle project. To resync an already-open project, use the Gradle tool window's reload button.
Run the Swing game with `gradlew.bat run` on Windows (or `./gradlew run` on macOS/Linux). Run the browser version with `gradlew.bat runBrowser` (or `./gradlew runBrowser`). 
The browser task opens `http://127.0.0.1:8000/`. Run the test suite with `gradlew.bat test` (or `./gradlew test`).

## 🌐 Browser Version

A browser-friendly version is available in the `web/` folder. It includes the same four categories and word and hint data as the Java game, with an inline vector Hangman illustration that progresses with each miss.

### Run locally

Double-click `run-browser-game.bat` on Windows to start the Gradle browser task. It serves the `web/` folder locally and opens `http://127.0.0.1:8000/`, so the address bar shows no local folder or HTML filename. Keep the run window open while playing; press Ctrl+C in the batch window to stop the server. Opening `web/index.html` directly will still show its local file path in the address bar.

The game does not need an external backend or the Java game's `images/` folder; its Hangman drawing is built into the page.

The browser version includes category selection, a 60-second timer, seven wrong guesses, one clue hint per round (with a five-second timer penalty), clickable letters, and keyboard input.

The Swing game follows the same round rules and now includes an on-screen alphabet keyboard as well as physical keyboard input. Non-letter characters in answers, such as the numbers in `XUV500`, are shown automatically. IntelliJ has a shared `Hangman Swing` run configuration for launching it.

## 🧪 Unit Tests

The JUnit and Mockito tests are in the existing `test/` folder and run with the Gradle `test` task.

JaCoCo measures Java line coverage. On Windows, run `gradlew.bat jacocoTestReport` to run tests and generate the HTML report in `build/reports/jacoco/test/html/index.html`. Run `gradlew.bat check` to enforce the minimum 85% overall line coverage. On macOS or Linux, use `./gradlew` in place of `gradlew.bat`.

The JavaScript browser game is outside this Java coverage measurement.

---

## 🎮 Gameplay

* Choose a category
* Guess letters using keyboard
* Each wrong guess draws part of the hangman
* Use hints wisely (limited)
* Win by guessing the word before:

    * ❌ Running out of tries
    * ⏱️ Timer reaches 0

---

## 📌 Future Enhancements

* 🔊 Sound effects
* 🏆 Score & leaderboard system
* 🌐 Backend integration (Spring Boot)
* 📱 Android version

---

## 👨‍💻 Author

**Ashutosh Kamboj**

---

⭐ If you like this project, feel free to star the repo!

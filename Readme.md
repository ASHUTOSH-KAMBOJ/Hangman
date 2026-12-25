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

1. Clone the repository
2. Open in IntelliJ / Eclipse
3. Make sure `images/` folder is in project root
4. Run `HangmanGame.java`

## 🌐 Browser Version

A browser-friendly version is available in the `web/` folder. It includes the same four categories and word and hint data as the Java game, with an inline vector Hangman illustration that progresses with each miss.

### Run locally

Double-click `run-browser-game.bat` on Windows, or run `BrowserGameServer` from IntelliJ. It serves the `web/` folder locally and opens `http://127.0.0.1:8000/`, so the address bar shows no local folder or HTML filename. Keep the run window open while playing; stop it with Ctrl+C in the batch window or IntelliJ's Stop button. Opening `web/index.html` directly will still show its local file path in the address bar.

The game does not need a build step, an external backend, or the Java game's `images/` folder; its Hangman drawing is built into the page. The launcher uses the project's Java 21 runtime.

The browser version includes category selection, a 60-second timer, seven wrong guesses, one clue hint per round (with a five-second timer penalty), clickable letters, and keyboard input.

The Swing game follows the same round rules and now includes an on-screen alphabet keyboard as well as physical keyboard input. Non-letter characters in answers, such as the numbers in `XUV500`, are shown automatically. IntelliJ has a shared `Hangman Swing` run configuration for launching it.

## 🧪 Unit Tests

The project uses Maven to manage JUnit Jupiter and Mockito. In IntelliJ, reload the Maven project after opening `pom.xml`, then run `BrowserGameServerTest` from the `test/` folder or run `test` from the Maven tool window. The existing Java source layout stays in `src/`.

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

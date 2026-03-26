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

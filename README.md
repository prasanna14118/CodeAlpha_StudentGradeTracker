# 🎓 Student Grade Tracker

![Java](https://img.shields.io/badge/Java-17%2B-orange?style=for-the-badge&logo=openjdk)
![Dependencies](https://img.shields.io/badge/Dependencies-Zero-brightgreen?style=for-the-badge)
![CodeAlpha](https://img.shields.io/badge/CodeAlpha-Java%20Internship-blueviolet?style=for-the-badge)
![UI](https://img.shields.io/badge/Terminal-ANSI%20%2B%20Unicode-cyan?style=for-the-badge)

A polished, zero-dependency console application built in plain Java (JDK 17+) for tracking student grades, computing class statistics, ranking top performers, and persisting records to CSV — complete with ANSI color styling, Unicode box-drawing menus, progress bar charts, and smooth terminal animations.

---

## ✨ Features

- 🎨 **Animated ASCII Banner & Boxed Menu** — Startup ASCII-art banner with typing animation and a Unicode box-drawn navigation menu with emoji icons.
- ➕ **Student Management** — Add students with duplicate-ID protection (case-insensitive) and remove students with confirmation.
- 📝 **Batch Grade Entry** — Enter multiple scores (0–100) for a student in one flow, typing `done` when finished.
- 📊 **Color-Coded Summary Report** — Bordered class table with tier-colored scores (`75+` green, `50–74` yellow, `<50` red) plus a 20-block horizontal bar chart (`█`).
- 🏆 **Ranked Leaderboard** — Automatically sorts students from highest to lowest average with `🥇🥈🥉` medals for the top three.
- 👤 **Student Profile Card** — Detailed card view showing all recorded grades, average, highest, lowest, letter grade (`A+` to `F`), and a visual progress bar.
- 💾 **Automatic CSV Persistence** — Loads `students.csv` on startup and auto-saves on exit.
- 🛡️ **Graceful Plain-Text Fallback** — Detects ANSI support automatically (with a `USE_COLOR` toggle in `Ui.java`) and falls back cleanly when color is unsupported.

---

## 🧠 Concepts Used

- **Object-Oriented Programming (OOP)** — Encapsulated `Student` and `GradeTracker` classes with separation of concerns from UI (`Ui`) and control flow (`Main`).
- **`ArrayList` Collections** — Dynamic storage for student rosters and per-student grade histories.
- **Sorting with `Comparator`** — Multi-key ranking (`Comparator.comparingDouble(Student::getAverage).reversed()`) with case-insensitive tie-breaking.
- **File I/O (`try-with-resources`)** — UTF-8 `BufferedReader` and `BufferedWriter` persistence to `students.csv`.
- **Exception Handling & Validation** — Handling `IOException`, `NumberFormatException`, out-of-range scores, empty/comma inputs, and missing records.
- **ANSI Escape Styling** — Color-coded status output, screen clearing, Unicode box drawing, and `Thread.sleep` typing animations.

---

 ## 🚀 How to Run

Requires **JDK 17 or higher** (no external libraries or build tools needed).

```bash
# 1. Compile all Java source files
javac *.java

# 2. Run the application
java Main
```

> **Windows users:** for the box-drawing characters and emojis to display correctly, use **Windows Terminal** and run:
>
> ```powershell
> chcp 65001
> [Console]::OutputEncoding = [System.Text.Encoding]::UTF8
> javac -encoding UTF-8 *.java
> java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" Main
> ```

> **Tip:** Set `USE_COLOR = false` in `Ui.java` (or set the `NO_COLOR=1` environment variable) to switch to plain-text mode.

---

## 🖥️ Sample Terminal Output

```text
╔═════════════════════════════════════════════════════════════════════════════════╗
║  ████  █████   ███   ████   █████    █████ █████   ███   ████  █  █ █████ █████ ║
║ █      █   █  █   █  █   █  █          █   █   █  █   █  █     █ █  █     █   █ ║
║ █  ██  ████   █████  █   █  ████       █   ████   █████  █     ██   ████  ████  ║
║ █   █  █  █   █   █  █   █  █          █   █  █   █   █  █     █ █  █     █  █  ║
║  ████  █   █  █   █  ████   █████      █   █   █  █   █  ████  █  █ █████ █   █ ║
╠═════════════════════════════════════════════════════════════════════════════════╣
║  Built for CodeAlpha Java Internship                                            ║
╚═════════════════════════════════════════════════════════════════════════════════╝

╔════════════════════════════════════════════════╗
║  🎓  STUDENT GRADE TRACKER       [3 students]  ║
╠════════════════════════════════════════════════╣
║   1. ➕  Add student                           ║
║   2. 📝  Add grades to a student               ║
║   3. 📊  View summary report                   ║
║   4. 🏆  View leaderboard                      ║
║   5. 👤  View one student's profile            ║
║   6. ❌  Remove student                        ║
║   7. 💾  Save and exit                         ║
╚════════════════════════════════════════════════╝

🏆  STUDENT LEADERBOARD
  🥇   Aarav Sharma         (S101)        ███████████░   92.5% (A+)
  🥈   Maya Patel           (S102)        ██████████░░   81.0% (A)
  🥉   Liam Chen            (S103)        ████████░░░░   68.5% (C)
```

---

## 📁 Project Structure

```text
CodeAlpha_StudentGradeTracker/
├── Student.java        # Student model, loop-based stats, and letter grade logic
├── GradeTracker.java   # Roster management, ranking Comparator, and CSV I/O
├── Ui.java             # ANSI colors, ASCII banner, tables, charts, and animations
├── Main.java           # Scanner menu loop and full input validation
├── .gitignore          # Ignores compiled *.class files and students.csv
└── README.md           # Project documentation
```

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;

/**
 * Console UI utilities: ANSI colors with graceful fallback, ASCII banner,
 * Unicode boxed menus, bordered tables, bar charts, leaderboard, and animations.
 */
public final class Ui {
    /**
     * Master switch to turn ANSI styling on or off manually.
     */
    public static final boolean USE_COLOR = true;

    private static final boolean COLOR_ENABLED = USE_COLOR && detectAnsiSupport();
    private static final PrintStream OUT = new PrintStream(System.out, true, StandardCharsets.UTF_8);

    // ANSI escape codes
    private static final String RESET = "\033[0m";
    private static final String BOLD = "\033[1m";
    private static final String DIM = "\033[2m";

    private static final String RED = "\033[31m";
    private static final String GREEN = "\033[32m";
    private static final String YELLOW = "\033[33m";
    private static final String BLUE = "\033[34m";
    private static final String MAGENTA = "\033[35m";
    private static final String CYAN = "\033[36m";
    private static final String WHITE = "\033[37m";

    private static final String BRIGHT_CYAN = "\033[96m";
    private static final String BRIGHT_GREEN = "\033[92m";
    private static final String BRIGHT_YELLOW = "\033[93m";
    private static final String BRIGHT_RED = "\033[91m";
    private static final String BRIGHT_MAGENTA = "\033[95m";

    private static final int BAR_WIDTH = 20;

    private Ui() {
    }

    /**
     * Detects whether the current terminal environment likely supports ANSI escape codes.
     */
    private static boolean detectAnsiSupport() {
        if (System.getenv("NO_COLOR") != null) {
            return false;
        }
        if (System.getenv("FORCE_COLOR") != null) {
            return true;
        }
        String term = System.getenv("TERM");
        if ("dumb".equalsIgnoreCase(term)) {
            return false;
        }
        String os = System.getProperty("os.name", "").toLowerCase();
        if (os.contains("win")) {
            return System.console() != null
                || System.getenv("WT_SESSION") != null
                || System.getenv("TERM_PROGRAM") != null
                || term != null
                || System.getenv("ANSICON") != null
                || "ON".equalsIgnoreCase(System.getenv("ConEmuANSI"));
        }
        return System.console() != null || term != null;
    }

    public static boolean isColorEnabled() {
        return COLOR_ENABLED;
    }

    private static String colorize(String ansiCode, String text) {
        if (!COLOR_ENABLED) {
            return text;
        }
        return ansiCode + text + RESET;
    }

    public static void printSuccess(String message) {
        OUT.println(colorize(BOLD + BRIGHT_GREEN, "✔ " + message));
    }

    public static void printError(String message) {
        OUT.println(colorize(BOLD + BRIGHT_RED, "✖ " + message));
    }

    public static void printWarning(String message) {
        OUT.println(colorize(BOLD + BRIGHT_YELLOW, "⚠ " + message));
    }

    public static void printInfo(String message) {
        OUT.println(colorize(CYAN, "ℹ " + message));
    }

    public static void printHeader(String title) {
        String line = "═".repeat(Math.max(24, visibleWidth(title) + 4));
        OUT.println(colorize(BOLD + BRIGHT_CYAN, "╔" + line + "╗"));
        OUT.println(colorize(BOLD + BRIGHT_CYAN, "║  " + padRight(title, line.length() - 2) + "║"));
        OUT.println(colorize(BOLD + BRIGHT_CYAN, "╚" + line + "╝"));
    }

    public static void printPrompt(String prompt) {
        OUT.print(colorize(BOLD + CYAN, prompt));
        OUT.flush();
    }

    /**
     * Clears the terminal screen when ANSI is supported, or prints a clean separator otherwise.
     */
    public static void clearScreen() {
        if (COLOR_ENABLED) {
            OUT.print("\033[H\033[2J");
            OUT.flush();
        } else {
            OUT.println();
            OUT.println("------------------------------------------------------------------------");
        }
    }

    /**
     * Waits for the user to press Enter before returning to the menu.
     */
    public static void pause(Scanner scanner) {
        OUT.println();
        OUT.print(colorize(DIM + CYAN, "Press Enter to continue..."));
        OUT.flush();
        if (scanner.hasNextLine()) {
            scanner.nextLine();
        }
    }

    /**
     * Displays the startup ASCII-art banner with a brief typing animation.
     */
    public static void showStartupBanner() {
        clearScreen();
        String[] bannerLines = {
            " ████  █████   ███   ████   █████    █████ █████   ███   ████  █  █ █████ █████",
            "█      █   █  █   █  █   █  █          █   █   █  █   █  █     █ █  █     █   █",
            "█  ██  ████   █████  █   █  ████       █   ████   █████  █     ██   ████  ████ ",
            "█   █  █  █   █   █  █   █  █          █   █  █   █   █  █     █ █  █     █  █ ",
            " ████  █   █  █   █  ████   █████      █   █   █  █   █  ████  █  █ █████ █   █"
        };
        String[] palette = {BRIGHT_CYAN, CYAN, BLUE, BRIGHT_MAGENTA, MAGENTA};

        OUT.println(colorize(BOLD + CYAN, "╔" + "═".repeat(81) + "╗"));
        for (int i = 0; i < bannerLines.length; i++) {
            String styledLine = colorize(BOLD + palette[i], bannerLines[i]);
            OUT.println(colorize(BOLD + CYAN, "║ ") + styledLine + colorize(BOLD + CYAN, " ║"));
            sleepQuietly(35);
        }
        OUT.println(colorize(BOLD + CYAN, "╠" + "═".repeat(81) + "╣"));
        OUT.print(colorize(BOLD + CYAN, "║  "));
        String tagline = "Built for CodeAlpha Java Internship";
        typeAnimate(tagline, BOLD + BRIGHT_YELLOW, 15);
        int trailingSpaces = 81 - 2 - visibleWidth(tagline);
        OUT.println(" ".repeat(Math.max(0, trailingSpaces)) + colorize(BOLD + CYAN, "║"));
        OUT.println(colorize(BOLD + CYAN, "╚" + "═".repeat(81) + "╝"));
        OUT.println();
    }

    /**
     * Plays a brief typing animation when saving student records.
     */
    public static void showSavingAnimation(String fileName) {
        OUT.println();
        String prefix = "💾 Saving records to " + fileName;
        typeAnimate(prefix, BOLD + CYAN, 15);
        for (int i = 0; i < 3; i++) {
            OUT.print(colorize(BOLD + BRIGHT_GREEN, "."));
            OUT.flush();
            sleepQuietly(90);
        }
        OUT.println();
    }

    /**
     * Displays the main menu inside a Unicode box with colored title and emoji icons.
     */
    public static void showMainMenu(int studentCount) {
        int innerWidth = 48;
        String border = "═".repeat(innerWidth);

        OUT.println(colorize(BOLD + CYAN, "╔" + border + "╗"));

        String title = "🎓  STUDENT GRADE TRACKER";
        String countTag = "[" + studentCount + " student" + (studentCount == 1 ? "" : "s") + "]";
        int gap = innerWidth - 4 - visibleWidth(title) - visibleWidth(countTag);
        String titleRow = "  " + colorize(BOLD + BRIGHT_YELLOW, title)
            + " ".repeat(Math.max(1, gap))
            + colorize(DIM + WHITE, countTag) + "  ";
        OUT.println(colorize(BOLD + CYAN, "║") + titleRow + colorize(BOLD + CYAN, "║"));

        OUT.println(colorize(BOLD + CYAN, "╠" + border + "╣"));

        String[] options = {
            "1. ➕  Add student",
            "2. 📝  Add grades to a student",
            "3. 📊  View summary report",
            "4. 🏆  View leaderboard",
            "5. 👤  View one student's profile",
            "6. ❌  Remove student",
            "7. 💾  Save and exit"
        };

        for (String option : options) {
            int pad = innerWidth - 3 - visibleWidth(option);
            String row = "   " + colorize(WHITE, option) + " ".repeat(Math.max(0, pad));
            OUT.println(colorize(BOLD + CYAN, "║") + row + colorize(BOLD + CYAN, "║"));
        }

        OUT.println(colorize(BOLD + CYAN, "╚" + border + "╝"));
        OUT.println();
    }

    /**
     * Displays a bordered summary table (with color-coded scores) and a horizontal bar chart.
     */
    public static void showSummaryReport(List<Student> students) {
        printHeader("📊  CLASS SUMMARY REPORT");
        OUT.println();

        if (students.isEmpty()) {
            printWarning("No students found. Add a student first to view the summary report.");
            return;
        }

        // Column widths
        int wId = 10;
        int wName = 20;
        int wCount = 6;
        int wAvg = 8;
        int wHigh = 8;
        int wLow = 8;
        int wGrade = 6;

        String top = "┌" + "─".repeat(wId + 2) + "┬" + "─".repeat(wName + 2) + "┬"
            + "─".repeat(wCount + 2) + "┬" + "─".repeat(wAvg + 2) + "┬"
            + "─".repeat(wHigh + 2) + "┬" + "─".repeat(wLow + 2) + "┬"
            + "─".repeat(wGrade + 2) + "┐";
        String mid = "├" + "─".repeat(wId + 2) + "┼" + "─".repeat(wName + 2) + "┼"
            + "─".repeat(wCount + 2) + "┼" + "─".repeat(wAvg + 2) + "┼"
            + "─".repeat(wHigh + 2) + "┼" + "─".repeat(wLow + 2) + "┼"
            + "─".repeat(wGrade + 2) + "┤";
        String bot = "└" + "─".repeat(wId + 2) + "┴" + "─".repeat(wName + 2) + "┴"
            + "─".repeat(wCount + 2) + "┴" + "─".repeat(wAvg + 2) + "┴"
            + "─".repeat(wHigh + 2) + "┴" + "─".repeat(wLow + 2) + "┴"
            + "─".repeat(wGrade + 2) + "┘";

        OUT.println(colorize(CYAN, top));
        OUT.println(
            colorize(CYAN, "│ ") + colorize(BOLD + BRIGHT_CYAN, padRight("ID", wId))
            + colorize(CYAN, " │ ") + colorize(BOLD + BRIGHT_CYAN, padRight("Name", wName))
            + colorize(CYAN, " │ ") + colorize(BOLD + BRIGHT_CYAN, padRight("Count", wCount))
            + colorize(CYAN, " │ ") + colorize(BOLD + BRIGHT_CYAN, padRight("Average", wAvg))
            + colorize(CYAN, " │ ") + colorize(BOLD + BRIGHT_CYAN, padRight("Highest", wHigh))
            + colorize(CYAN, " │ ") + colorize(BOLD + BRIGHT_CYAN, padRight("Lowest", wLow))
            + colorize(CYAN, " │ ") + colorize(BOLD + BRIGHT_CYAN, padRight("Grade", wGrade))
            + colorize(CYAN, " │")
        );
        OUT.println(colorize(CYAN, mid));

        double classSum = 0.0;
        int gradedStudents = 0;

        for (Student s : students) {
            boolean hasGrades = !s.getGrades().isEmpty();
            String idCell = padRight(truncate(s.getId(), wId), wId);
            String nameCell = padRight(truncate(s.getName(), wName), wName);
            String countCell = padRight(String.valueOf(s.getGrades().size()), wCount);

            String avgCell;
            String highCell;
            String lowCell;
            String letterCell;

            if (hasGrades) {
                double avg = s.getAverage();
                double high = s.getHighest();
                double low = s.getLowest();
                classSum += avg;
                gradedStudents++;

                avgCell = formatColoredScore(avg, wAvg);
                highCell = formatColoredScore(high, wHigh);
                lowCell = formatColoredScore(low, wLow);
                letterCell = colorize(BOLD + scoreColor(avg), padRight(s.getLetterGrade(), wGrade));
            } else {
                avgCell = colorize(DIM + WHITE, padRight("--", wAvg));
                highCell = colorize(DIM + WHITE, padRight("--", wHigh));
                lowCell = colorize(DIM + WHITE, padRight("--", wLow));
                letterCell = colorize(DIM + WHITE, padRight("N/A", wGrade));
            }

            OUT.println(
                colorize(CYAN, "│ ") + idCell
                + colorize(CYAN, " │ ") + nameCell
                + colorize(CYAN, " │ ") + countCell
                + colorize(CYAN, " │ ") + avgCell
                + colorize(CYAN, " │ ") + highCell
                + colorize(CYAN, " │ ") + lowCell
                + colorize(CYAN, " │ ") + letterCell
                + colorize(CYAN, " │")
            );
        }

        OUT.println(colorize(CYAN, bot));
        OUT.println();

        if (gradedStudents > 0) {
            double classAvg = classSum / gradedStudents;
            OUT.println(
                colorize(BOLD + CYAN, "Class Average (" + gradedStudents + " graded): ")
                + colorize(BOLD + scoreColor(classAvg), String.format("%.1f%%", classAvg))
            );
            OUT.println();
        }

        // Horizontal Bar Chart
        OUT.println(colorize(BOLD + BRIGHT_CYAN, "📈 Average Score Bar Chart"));
        OUT.println(colorize(DIM + WHITE, "   (Green: 75+ | Yellow: 50-74 | Red: <50)"));
        OUT.println();

        for (Student s : students) {
            String label = padRight(truncate(s.getName(), 18), 18);
            if (s.getGrades().isEmpty()) {
                String emptyBar = colorize(DIM + WHITE, "░".repeat(BAR_WIDTH));
                OUT.println("  " + label + " │ " + emptyBar + "  " + colorize(DIM + WHITE, "No grades"));
            } else {
                double avg = s.getAverage();
                String bar = buildBar(avg, BAR_WIDTH);
                String pct = colorize(BOLD + scoreColor(avg), String.format("%5.1f%%", avg));
                OUT.println("  " + label + " │ " + bar + "  " + pct);
            }
        }
    }

    /**
     * Displays the ranked leaderboard with medals for the top 3 performers.
     */
    public static void showLeaderboard(List<Student> ranked) {
        printHeader("🏆  STUDENT LEADERBOARD");
        OUT.println();

        if (ranked.isEmpty()) {
            printWarning("No students to rank yet.");
            return;
        }

        int rank = 1;
        for (Student s : ranked) {
            String medal;
            String rankColor;
            if (rank == 1) {
                medal = "🥇";
                rankColor = BOLD + BRIGHT_YELLOW;
            } else if (rank == 2) {
                medal = "🥈";
                rankColor = BOLD + WHITE;
            } else if (rank == 3) {
                medal = "🥉";
                rankColor = BOLD + YELLOW;
            } else {
                medal = String.format("#%-2d", rank);
                rankColor = CYAN;
            }

            String rankBadge = padRight(medal, 4);
            String nameCol = padRight(truncate(s.getName(), 20), 20);
            String idCol = colorize(DIM + WHITE, padRight("(" + truncate(s.getId(), 10) + ")", 12));

            if (s.getGrades().isEmpty()) {
                OUT.println("  " + colorize(rankColor, rankBadge) + " "
                    + nameCol + " " + idCol + "  "
                    + colorize(DIM + WHITE, "░".repeat(12) + "  No grades"));
            } else {
                double avg = s.getAverage();
                String bar = buildBar(avg, 12);
                String score = colorize(BOLD + scoreColor(avg), String.format("%5.1f%% (%s)", avg, s.getLetterGrade()));
                OUT.println("  " + colorize(rankColor, rankBadge) + " "
                    + colorize(BOLD + WHITE, nameCol) + " " + idCol + "  "
                    + bar + "  " + score);
            }
            rank++;
        }
    }

    /**
     * Displays a detailed profile card for a single student.
     */
    public static void showStudentProfile(Student student) {
        int cardWidth = 56;
        String border = "═".repeat(cardWidth);
        String divider = "─".repeat(cardWidth);

        OUT.println(colorize(BOLD + BRIGHT_CYAN, "╔" + border + "╗"));
        String header = "👤  STUDENT PROFILE CARD";
        OUT.println(colorize(BOLD + BRIGHT_CYAN, "║  ")
            + colorize(BOLD + BRIGHT_YELLOW, padRight(header, cardWidth - 2))
            + colorize(BOLD + BRIGHT_CYAN, "║"));
        OUT.println(colorize(BOLD + BRIGHT_CYAN, "╠" + border + "╣"));

        printCardRow("Name", student.getName(), cardWidth, BOLD + WHITE);
        printCardRow("Student ID", student.getId(), cardWidth, CYAN);

        List<Double> grades = student.getGrades();
        OUT.println(colorize(BOLD + BRIGHT_CYAN, "╟" + divider + "╢"));

        if (grades.isEmpty()) {
            printCardRow("Grades", "No grades recorded yet", cardWidth, DIM + WHITE);
            printCardRow("Average", "0.0%", cardWidth, DIM + WHITE);
            printCardRow("Highest", "0.0", cardWidth, DIM + WHITE);
            printCardRow("Lowest", "0.0", cardWidth, DIM + WHITE);
            printCardRow("Letter Grade", "F (No grades)", cardWidth, DIM + WHITE);
            printCardRow("Progress", buildBar(0.0, BAR_WIDTH) + "   0.0%", cardWidth, WHITE);
        } else {
            StringBuilder coloredGrades = new StringBuilder();
            StringBuilder plainGrades = new StringBuilder();
            for (int i = 0; i < grades.size(); i++) {
                double g = grades.get(i);
                String formatted = formatNumber(g);
                if (i > 0) {
                    coloredGrades.append(", ");
                    plainGrades.append(", ");
                }
                coloredGrades.append(colorize(scoreColor(g), formatted));
                plainGrades.append(formatted);
            }
            printWrappedCardRow("Grades (" + grades.size() + ")", plainGrades.toString(), coloredGrades.toString(), cardWidth);

            double avg = student.getAverage();
            double high = student.getHighest();
            double low = student.getLowest();
            String letter = student.getLetterGrade();

            printCardRow("Average", String.format("%.2f%%", avg), cardWidth, BOLD + scoreColor(avg));
            printCardRow("Highest", formatNumber(high), cardWidth, scoreColor(high));
            printCardRow("Lowest", formatNumber(low), cardWidth, scoreColor(low));
            printCardRow("Letter Grade", letter + "  (" + performanceLabel(avg) + ")", cardWidth, BOLD + scoreColor(avg));

            String progress = buildBar(avg, BAR_WIDTH) + "  "
                + colorize(BOLD + scoreColor(avg), String.format("%.1f%%", avg));
            printRawCardRow("Progress", progress, cardWidth);
        }

        OUT.println(colorize(BOLD + BRIGHT_CYAN, "╚" + border + "╝"));
    }

    private static void printCardRow(String label, String value, int cardWidth, String valueColor) {
        String styledValue = colorize(valueColor, truncate(value, cardWidth - 18));
        printRawCardRow(label, styledValue, cardWidth);
    }

    private static void printRawCardRow(String label, String styledValue, int cardWidth) {
        String labelText = label.isEmpty() ? "" : label + ":";
        String labelPart = colorize(BOLD + CYAN, padRight(labelText, 14));
        String content = "  " + labelPart + " " + styledValue;
        int pad = cardWidth - visibleWidth(content);
        OUT.println(colorize(BOLD + BRIGHT_CYAN, "║")
            + content
            + " ".repeat(Math.max(0, pad))
            + colorize(BOLD + BRIGHT_CYAN, "║"));
    }

    private static void printWrappedCardRow(String label, String plainValue, String styledValue, int cardWidth) {
        int maxValWidth = cardWidth - 18;
        if (plainValue.length() <= maxValWidth) {
            printRawCardRow(label, styledValue, cardWidth);
            return;
        }
        // Wrap plain values cleanly on comma boundaries when many grades exist
        String[] tokens = plainValue.split(", ");
        StringBuilder linePlain = new StringBuilder();
        StringBuilder lineStyled = new StringBuilder();
        boolean firstLine = true;

        for (String token : tokens) {
            String sep = linePlain.isEmpty() ? "" : ", ";
            if (linePlain.length() + sep.length() + token.length() > maxValWidth && !linePlain.isEmpty()) {
                printRawCardRow(firstLine ? label : "", lineStyled.toString(), cardWidth);
                firstLine = false;
                linePlain.setLength(0);
                lineStyled.setLength(0);
                sep = "";
            }
            linePlain.append(sep).append(token);
            double val = Double.parseDouble(token);
            lineStyled.append(sep).append(colorize(scoreColor(val), token));
        }
        if (!linePlain.isEmpty()) {
            printRawCardRow(firstLine ? label : "", lineStyled.toString(), cardWidth);
        }
    }

    private static String formatColoredScore(double score, int width) {
        String formatted = String.format("%.1f", score);
        return colorize(scoreColor(score), padRight(formatted, width));
    }

    private static String scoreColor(double score) {
        if (score >= 75.0) {
            return BRIGHT_GREEN;
        } else if (score >= 50.0) {
            return BRIGHT_YELLOW;
        } else {
            return BRIGHT_RED;
        }
    }

    private static String performanceLabel(double avg) {
        if (avg >= 90.0) {
            return "Outstanding";
        } else if (avg >= 75.0) {
            return "Great";
        } else if (avg >= 50.0) {
            return "Passing";
        } else {
            return "Needs Support";
        }
    }

    private static String buildBar(double percentage, int totalBlocks) {
        double clamped = Math.max(0.0, Math.min(100.0, percentage));
        int filled = (int) Math.round((clamped / 100.0) * totalBlocks);
        int empty = totalBlocks - filled;
        String filledPart = colorize(scoreColor(clamped), "█".repeat(filled));
        String emptyPart = colorize(DIM + WHITE, "░".repeat(empty));
        return filledPart + emptyPart;
    }

    private static String formatNumber(double value) {
        if (value == Math.floor(value)) {
            return String.format("%.0f", value);
        }
        return String.format("%.2f", value).replaceAll("0+$", "").replaceAll("\\.$", "");
    }

    private static void typeAnimate(String text, String ansiStyle, int delayMs) {
        if (!COLOR_ENABLED) {
            OUT.print(text);
            OUT.flush();
            return;
        }
        OUT.print(ansiStyle);
        for (int i = 0; i < text.length(); i++) {
            OUT.print(text.charAt(i));
            OUT.flush();
            sleepQuietly(delayMs);
        }
        OUT.print(RESET);
        OUT.flush();
    }

    private static void sleepQuietly(int millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static String truncate(String text, int maxWidth) {
        if (text == null) {
            return "";
        }
        if (text.length() <= maxWidth) {
            return text;
        }
        if (maxWidth <= 3) {
            return text.substring(0, maxWidth);
        }
        return text.substring(0, maxWidth - 3) + "...";
    }

    private static String padRight(String text, int width) {
        int currentWidth = visibleWidth(text);
        if (currentWidth >= width) {
            return text;
        }
        return text + " ".repeat(width - currentWidth);
    }

    /**
     * Computes approximate terminal column width, ignoring ANSI escape sequences
     * and accounting for double-width emoji code points.
     */
    private static int visibleWidth(String text) {
        String stripped = text.replaceAll("\033\\[[;\\d]*m", "");
        int width = 0;
        for (int i = 0; i < stripped.length(); ) {
            int cp = stripped.codePointAt(i);
            i += Character.charCount(cp);
            if (cp == 0xFE0F || cp == 0x200D) {
                continue;
            }
            if (isWideCodePoint(cp)) {
                width += 2;
            } else {
                width += 1;
            }
        }
        return width;
    }

    private static boolean isWideCodePoint(int cp) {
        return (cp >= 0x1F300 && cp <= 0x1FAFF)
            || cp == 0x2795 // ➕
            || cp == 0x274C // ❌
            || (cp >= 0x2600 && cp <= 0x27BF && cp != 0x2714 && cp != 0x2716 && cp != 0x26A0);
    }
}

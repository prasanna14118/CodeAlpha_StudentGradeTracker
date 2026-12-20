import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a student with an ID, name, and a collection of numeric grades.
 */
public class Student {
    private final String id;
    private final String name;
    private final ArrayList<Double> grades;

    /**
     * Creates a new Student with an empty grade list.
     *
     * @param id   Unique student identifier
     * @param name Student full name
     */
    public Student(String id, String name) {
        this.id = id;
        this.name = name;
        this.grades = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    /**
     * Returns an unmodifiable view of the student's grades.
     */
    public List<Double> getGrades() {
        return Collections.unmodifiableList(grades);
    }

    /**
     * Adds a grade (expected 0 to 100) to this student's record.
     *
     * @param grade Numeric score between 0 and 100
     */
    public void addGrade(double grade) {
        if (Double.isNaN(grade) || Double.isInfinite(grade) || grade < 0.0 || grade > 100.0) {
            throw new IllegalArgumentException("Grade must be between 0 and 100.");
        }
        grades.add(grade);
    }

    /**
     * Computes the arithmetic mean of all grades using a loop.
     *
     * @return Average grade, or 0.0 if no grades have been recorded
     */
    public double getAverage() {
        if (grades.isEmpty()) {
            return 0.0;
        }
        double sum = 0.0;
        for (double grade : grades) {
            sum += grade;
        }
        return sum / grades.size();
    }

    /**
     * Finds the highest recorded grade using a loop.
     *
     * @return Highest grade, or 0.0 if no grades have been recorded
     */
    public double getHighest() {
        if (grades.isEmpty()) {
            return 0.0;
        }
        double highest = grades.get(0);
        for (int i = 1; i < grades.size(); i++) {
            if (grades.get(i) > highest) {
                highest = grades.get(i);
            }
        }
        return highest;
    }

    /**
     * Finds the lowest recorded grade using a loop.
     *
     * @return Lowest grade, or 0.0 if no grades have been recorded
     */
    public double getLowest() {
        if (grades.isEmpty()) {
            return 0.0;
        }
        double lowest = grades.get(0);
        for (int i = 1; i < grades.size(); i++) {
            if (grades.get(i) < lowest) {
                lowest = grades.get(i);
            }
        }
        return lowest;
    }

    /**
     * Maps the student's average score to a standard letter grade.
     *
     * @return Letter grade: A+, A, B, C, D, or F
     */
    public String getLetterGrade() {
        double avg = getAverage();
        if (avg >= 90.0) {
            return "A+";
        } else if (avg >= 80.0) {
            return "A";
        } else if (avg >= 70.0) {
            return "B";
        } else if (avg >= 60.0) {
            return "C";
        } else if (avg >= 50.0) {
            return "D";
        } else {
            return "F";
        }
    }
}

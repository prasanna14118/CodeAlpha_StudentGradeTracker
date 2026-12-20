import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Manages the collection of students, ranking, and CSV persistence.
 */
public class GradeTracker {
    private static final String DEFAULT_FILE = "students.csv";

    private final ArrayList<Student> students;
    private final String filePath;

    public GradeTracker() {
        this(DEFAULT_FILE);
    }

    public GradeTracker(String filePath) {
        this.students = new ArrayList<>();
        this.filePath = filePath;
    }

    /**
     * Adds a new student if the ID does not already exist (case-insensitive).
     *
     * @param id   Student ID
     * @param name Student name
     * @return true if added, false if a student with the same ID already exists
     */
    public boolean addStudent(String id, String name) {
        if (findById(id) != null) {
            return false;
        }
        students.add(new Student(id.trim(), name.trim()));
        return true;
    }

    /**
     * Finds a student by ID (case-insensitive).
     *
     * @param id Student ID to search
     * @return Matching Student, or null if not found
     */
    public Student findById(String id) {
        if (id == null) {
            return null;
        }
        String target = id.trim();
        for (Student student : students) {
            if (student.getId().equalsIgnoreCase(target)) {
                return student;
            }
        }
        return null;
    }

    /**
     * Removes a student by ID (case-insensitive).
     *
     * @param id Student ID to remove
     * @return true if removed, false if not found
     */
    public boolean removeStudent(String id) {
        Student student = findById(id);
        if (student == null) {
            return false;
        }
        return students.remove(student);
    }

    /**
     * Returns an unmodifiable list of students in insertion order.
     */
    public List<Student> getStudents() {
        return Collections.unmodifiableList(students);
    }

    /**
     * Returns students sorted by average grade, highest first.
     * Ties are broken alphabetically by name, then by ID.
     */
    public List<Student> getRanking() {
        ArrayList<Student> ranked = new ArrayList<>(students);
        ranked.sort(
            Comparator.comparingDouble(Student::getAverage)
                .reversed()
                .thenComparing(Student::getName, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Student::getId, String.CASE_INSENSITIVE_ORDER)
        );
        return ranked;
    }

    /**
     * Saves all student records to students.csv in id,name,grade1;grade2;grade3 format.
     *
     * @return true if save succeeded, false on IOException
     */
    public boolean save() {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(filePath), StandardCharsets.UTF_8))) {
            for (Student student : students) {
                StringBuilder gradeBuilder = new StringBuilder();
                List<Double> grades = student.getGrades();
                for (int i = 0; i < grades.size(); i++) {
                    if (i > 0) {
                        gradeBuilder.append(';');
                    }
                    gradeBuilder.append(grades.get(i));
                }
                writer.write(student.getId() + "," + student.getName() + "," + gradeBuilder);
                writer.newLine();
            }
            return true;
        } catch (IOException e) {
            Ui.printError("Failed to save data to " + filePath + ": " + e.getMessage());
            return false;
        }
    }

    /**
     * Loads student records from students.csv.
     * Missing file is treated as an empty dataset on first launch.
     *
     * @return number of students loaded
     */
    public int load() {
        students.clear();
        File file = new File(filePath);
        if (!file.exists()) {
            return 0;
        }

        int skippedGrades = 0;
        int lineNumber = 0;

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] parts = line.split(",", -1);
                if (parts.length < 2) {
                    Ui.printWarning("Skipping malformed line " + lineNumber + " in " + filePath + ".");
                    continue;
                }

                String id = parts[0].trim();
                String name = parts[1].trim();
                if (id.isEmpty() || name.isEmpty() || findById(id) != null) {
                    Ui.printWarning("Skipping invalid or duplicate student on line " + lineNumber + ".");
                    continue;
                }

                Student student = new Student(id, name);
                if (parts.length >= 3 && !parts[2].trim().isEmpty()) {
                    String[] gradeTokens = parts[2].split(";");
                    for (String token : gradeTokens) {
                        String trimmed = token.trim();
                        if (trimmed.isEmpty()) {
                            continue;
                        }
                        try {
                            double grade = Double.parseDouble(trimmed);
                            if (grade >= 0.0 && grade <= 100.0 && !Double.isNaN(grade) && !Double.isInfinite(grade)) {
                                student.addGrade(grade);
                            } else {
                                skippedGrades++;
                            }
                        } catch (NumberFormatException e) {
                            skippedGrades++;
                        }
                    }
                }
                students.add(student);
            }
        } catch (IOException e) {
            Ui.printError("Failed to load data from " + filePath + ": " + e.getMessage());
        }

        if (skippedGrades > 0) {
            Ui.printWarning("Skipped " + skippedGrades + " invalid grade value(s) while reading " + filePath + ".");
        }
        return students.size();
    }
}

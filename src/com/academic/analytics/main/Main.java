package com.academic.analytics.main;

import com.academic.analytics.factory.ReportWriterFactory;
import com.academic.analytics.model.Student;
import com.academic.analytics.model.Subject;
import com.academic.analytics.service.AnalyticsService;
import com.academic.analytics.service.AnalyticsServiceImpl;
import com.academic.analytics.strategy.StandardGradeStrategy;
import com.academic.analytics.util.MarksCsvReader;
import com.academic.analytics.util.StudentCsvReader; 

import java.io.File;
import java.io.InputStream;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.List;
import java.util.Map;
import java.util.Comparator;
import java.util.Scanner;

public class Main {
    // Project-root absolute paths to avoid prompting for paths at runtime
    private static final String PROJECT_ROOT = "d:\\JAVA project batch 1\\JAVA PROJECT";
    private static final String STUDENTS_FILE = PROJECT_ROOT + File.separator + "students.csv";
    private static final String MARKS_FILE = PROJECT_ROOT + File.separator + "marks.csv";
    private static final String REPORT_FILE = PROJECT_ROOT + File.separator + "reports" + File.separator + "grades.csv";

    public static void main(String[] args) {
        try {
            // Ensure report parent directory exists
            File reportParent = new File(REPORT_FILE).getParentFile();
            if (reportParent != null) reportParent.mkdirs();

            System.out.println("Loading data...");
            // Use one scanner for prompts and interactive menu
            try (Scanner scanner = new Scanner(System.in)) {

                // Allow optional overrides via command-line args, otherwise use fixed project files
                String studentsCandidate = args.length >= 1 ? args[0] : STUDENTS_FILE;
                String marksCandidate = args.length >= 2 ? args[1] : MARKS_FILE;

                String studentsPath = resolvePath(studentsCandidate);
                if (studentsPath == null) {
                    System.err.println("Students file not found. Expected at: " + STUDENTS_FILE);
                    return;
                }

                String marksPath = resolvePath(marksCandidate);
                if (marksPath == null) {
                    System.err.println("Marks file not found. Expected at: " + MARKS_FILE);
                    return;
                }

                StudentCsvReader studentReader = new StudentCsvReader();
                List<Student> students = studentReader.read(studentsPath);

                MarksCsvReader marksReader = new MarksCsvReader(students);
                marksReader.read(marksPath);

                AnalyticsService analyticsService = new AnalyticsServiceImpl(new StandardGradeStrategy());
                analyticsService.calculateStats(students);

                while (true) {
                    System.out.println("\n=== Academic Performance Analytics System ===");
                    System.out.println("1. View Rank List");
                    System.out.println("2. View Subject Analytics"); 
                    System.out.println("3. Generate Report File");
                    System.out.println("4. View Grade Distribution");
                    System.out.println("6. Student Performance Inquiry");
                    System.out.println("5. Exit");
                    System.out.print("Select an option: ");

                    String choiceStr = scanner.nextLine().trim();
                    int choice;
                    try {
                        choice = Integer.parseInt(choiceStr);
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid option.");
                        continue;
                    }
                    switch (choice) {
                        case 1:
                            List<Student> ranked = analyticsService.getRankedList(students);
                            ReportWriterFactory.getWriter("console").generateReport(ranked, null);
                            break;
                        case 2:
                            System.out.println("Select Subject (MATH, PHYSICS, CHEMISTRY, ENGLISH, COMPUTER_SCIENCE): ");
                            String subStr = scanner.next();
                            Subject subject = Subject.fromString(subStr);
                            if (subject != null) {
                                Map<String, Double> stats = analyticsService.getSubjectStats(students, subject);
                                System.out.println("\n--- Analytics for " + subject + " ---");
                                stats.forEach((k, v) -> System.out.printf("%s: %.2f%n", k, v));
                            } else {
                                System.out.println("Invalid Subject.");
                            }
                            // consume rest of line to keep scanner consistent
                            scanner.nextLine();
                            break;
                        case 3:
                            List<Student> rankedForCsv = analyticsService.getRankedList(students);
                            ReportWriterFactory.getWriter("csv").generateReport(rankedForCsv, REPORT_FILE);
                            break;
                        case 4:
                            Map<String, Long> freq = analyticsService.getGradeFrequency(students);
                            System.out.println("\n--- Grade Distribution ---");
                            freq.forEach((k, v) -> System.out.println("Grade " + k + ": " + v));
                            break;
                        case 5:
                            System.out.println("Exiting...");
                            System.exit(0);
                        case 6:
                            System.out.print("Enter student name: ");
                            String studentName = scanner.nextLine().trim();
                            Student student = students.stream()
                                    .filter(s -> s.getName().equalsIgnoreCase(studentName)
                                            || s.getName().toLowerCase().contains(studentName.toLowerCase()))
                                    .findFirst()
                                    .orElse(null);
                            if (student == null) {
                                System.out.println("Student not found: " + studentName);
                                break;
                            }

                            System.out.println("Select Subject (MATH, PHYSICS, CHEMISTRY, ENGLISH, COMPUTER_SCIENCE): ");
                            String subjStr = scanner.next();
                            Subject subj = Subject.fromString(subjStr);
                            if (subj == null) {
                                System.out.println("Invalid Subject.");
                                break;
                            }

                            int mark = student.getMarkForSubject(subj);
                            int total = student.getTotalScore();
                            int subjectsCount = student.getMarks().size();
                            double average = subjectsCount == 0 ? 0.0 : (double) total / subjectsCount;

                            System.out.println("\n--- Performance for " + student.getName() + " ---");
                            System.out.println(subj + " mark: " + mark);

                            // Show pass/fail status based on assigned grade (F = fail)
                            String status;
                            if (student.getGrade() == null) {
                                status = "N/A";
                            } else if (student.getGrade().equalsIgnoreCase("F")) {
                                status = "Fail";
                            } else {
                                status = "Pass";
                            }
                            System.out.println("Status: " + status + (student.getGrade() == null ? "" : " (Grade: " + student.getGrade() + ")"));

                            // By default we don't show total/average or subject-to-improve; ask the user
                            System.out.print("Show total and average? (y/n): ");
                            String showTotals = scanner.next().trim();
                            if (showTotals.equalsIgnoreCase("y") || showTotals.equalsIgnoreCase("yes") || (showTotals.length() > 0 && showTotals.toLowerCase().charAt(0) == 'y')) {
                                System.out.printf("Total: %d | Average: %.2f%n", total, average);

                                // subject with lowest mark for the student (suggestion to improve)
                                student.getMarks().entrySet().stream()
                                        .min(Comparator.comparingInt(Map.Entry::getValue))
                                        .ifPresent(e -> System.out.println("Subject to improve: " + e.getKey() + " (" + e.getValue() + ")"));
                            }
                            // consume newline
                            scanner.nextLine();

                            // compare with class mean
                            Map<String, Double> subjStats = analyticsService.getSubjectStats(students, subj);
                            double classMean = subjStats.getOrDefault("Mean", 0.0);
                            if (mark < classMean) {
                                System.out.printf("Your mark in %s ( %d ) is below class average (%.2f). Consider improving.%n", subj, mark, classMean);
                            } else {
                                System.out.printf("Your mark in %s ( %d ) is at or above class average (%.2f).%n", subj, mark, classMean);
                            }
                            break;
                        default:
                            System.out.println("Invalid option.");
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Try common locations for filename and, if on classpath, copy to temp file and return path
    private static String resolvePath(String filename) {
        try {
            File f = new File(filename);
            if (f.exists() && f.canRead()) return f.getAbsolutePath();

            // Try classpath resource
            InputStream is = Main.class.getClassLoader().getResourceAsStream(filename);
            if (is == null) {
                // try with leading slash variant
                is = Main.class.getResourceAsStream("/" + filename);
            }
            if (is != null) {
                File temp = File.createTempFile("resource_", "_" + filename);
                try (OutputStream os = new FileOutputStream(temp)) {
                    byte[] buffer = new byte[8192];
                    int r;
                    while ((r = is.read(buffer)) != -1) os.write(buffer, 0, r);
                } finally {
                    is.close();
                }
                temp.deleteOnExit();
                return temp.getAbsolutePath();
            }
        } catch (Exception ignored) {
        }
        return null;
    }
}
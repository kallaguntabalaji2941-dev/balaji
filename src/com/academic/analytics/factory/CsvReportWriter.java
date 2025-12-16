package com.academic.analytics.factory;

import com.academic.analytics.model.Student;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

public class CsvReportWriter implements ReportWriter {
    @Override
    public void generateReport(List<Student> students, String destination) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(destination))) {
            writer.println("ID,Name,Total Score,Grade");
            for (Student s : students) {
                writer.printf("%s,%s,%d,%s%n", 
                        s.getId(), s.getName(), s.getTotalScore(), s.getGrade());
            }
            System.out.println("Report successfully generated at: " + destination);
        } catch (IOException e) {
            System.err.println("Error writing report: " + e.getMessage());
        }
    }
}

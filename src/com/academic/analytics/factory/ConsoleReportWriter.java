package com.academic.analytics.factory;

import com.academic.analytics.model.Student;
import java.util.List;

public class ConsoleReportWriter implements ReportWriter {
    @Override
    public void generateReport(List<Student> students, String destination) {
        System.out.println("\n--- Student Rank List ---");
        System.out.printf("%-10s %-20s %-10s %-10s%n", "ID", "Name", "Total", "Grade");
        System.out.println("-----------------------------------------------------");
        for (Student s : students) {
            System.out.printf("%-10s %-20s %-10d %-10s%n", 
                    s.getId(), s.getName(), s.getTotalScore(), s.getGrade());
        }
        System.out.println("-----------------------------------------------------");
    }
}

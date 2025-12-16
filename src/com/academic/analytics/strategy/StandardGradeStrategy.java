package com.academic.analytics.strategy;

import com.academic.analytics.model.Student;
import java.util.List;

public class StandardGradeStrategy implements GradeCalculationStrategy {
    @Override
    public void assignGrades(List<Student> students) {
        // Assuming Grade is based on Total Score (Average or Sum?)
        // Let's assume average for grade calculation if strictness isn't specified, 
        // OR simpler: Total Score ranges assuming 5 subjects * 100 = 500 max.
        // Let's stick to Average or Percentage for cleaner logic.
        
        for (Student s : students) {
            int total = s.getTotalScore();
            // Assuming 5 subjects for simplicity in this logic, or just raw total thresholds
            // Let's use percentage if we know max marks, but without metadata, let's assume arbitrary thresholds 
            // consistent with typical 5-subject total (500).
            // >= 450 (90%) -> A
            // >= 400 (80%) -> B
            // >= 350 (70%) -> C
            // >= 300 (60%) -> D
            // < 300 -> F
            
            String grade;
            if (total >= 450) grade = "A";
            else if (total >= 400) grade = "B";
            else if (total >= 350) grade = "C";
            else if (total >= 300) grade = "D";
            else grade = "F";
            
            s.setGrade(grade);
        }
    }
}

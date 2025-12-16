package com.academic.analytics.strategy;

import com.academic.analytics.model.Student;

public interface GradeCalculationStrategy {
    void assignGrades(java.util.List<Student> students);
}

package com.academic.analytics.service;

import com.academic.analytics.model.Student;
import com.academic.analytics.model.Subject;
import com.academic.analytics.strategy.GradeCalculationStrategy;

import java.util.*;
import java.util.stream.Collectors;

public class AnalyticsServiceImpl implements AnalyticsService {
    private final GradeCalculationStrategy gradeStrategy;

    public AnalyticsServiceImpl(GradeCalculationStrategy gradeStrategy) {
        this.gradeStrategy = gradeStrategy;
    }

    @Override
    public void calculateStats(List<Student> students) {
        gradeStrategy.assignGrades(students);
    }

    @Override
    public List<Student> getRankedList(List<Student> students) {
        return students.stream()
                .sorted(Comparator.comparingInt(Student::getTotalScore).reversed())
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Double> getSubjectStats(List<Student> students, Subject subject) {
        List<Integer> marks = students.stream()
                .map(s -> s.getMarkForSubject(subject))
                .sorted()
                .collect(Collectors.toList());

        if (marks.isEmpty()) return Collections.emptyMap();

        double mean = marks.stream().mapToInt(Integer::intValue).average().orElse(0.0);
        
        double median;
        int size = marks.size();
        if (size % 2 == 0) {
            median = (marks.get(size/2 - 1) + marks.get(size/2)) / 2.0;
        } else {
            median = marks.get(size/2);
        }

        // Standard Deviation
        double stdDev = 0.0;
        for (int mark : marks) {
            stdDev += Math.pow(mark - mean, 2);
        }
        stdDev = Math.sqrt(stdDev / size);

        Map<String, Double> stats = new HashMap<>();
        stats.put("Mean", mean);
        stats.put("Median", median);
        stats.put("Standard Deviation", stdDev);
        stats.put("Max", (double) marks.get(size - 1));
        stats.put("Min", (double) marks.get(0));
        
        return stats;
    }

    @Override
    public Map<String, Long> getGradeFrequency(List<Student> students) {
        return students.stream()
                .filter(s -> s.getGrade() != null)
                .collect(Collectors.groupingBy(Student::getGrade, Collectors.counting()));
    }
}

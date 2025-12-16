package com.academic.analytics.service;

import com.academic.analytics.model.Student;
import com.academic.analytics.model.Subject;
import java.util.List;
import java.util.Map;

public interface AnalyticsService {
    void calculateStats(List<Student> students);
    List<Student> getRankedList(List<Student> students);
    Map<String, Double> getSubjectStats(List<Student> students, Subject subject);
    Map<String, Long> getGradeFrequency(List<Student> students);
}

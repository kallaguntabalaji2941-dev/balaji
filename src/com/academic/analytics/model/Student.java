package com.academic.analytics.model;

import java.util.HashMap;
import java.util.Map;

public class Student extends Person {
    private Map<Subject, Integer> marks;
    private int totalScore;
    private String grade;

    public Student(String id, String name) {
        super(id, name);
        this.marks = new HashMap<>();
        this.totalScore = 0;
    }

    public void addMark(Subject subject, int mark) {
        marks.put(subject, mark);
        recalculateTotal();
    }

    private void recalculateTotal() {
        this.totalScore = marks.values().stream().mapToInt(Integer::intValue).sum();
    }

    public Map<Subject, Integer> getMarks() {
        return marks;
    }

    public int getTotalScore() {
        return totalScore;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }
    
    public int getMarkForSubject(Subject subject) {
        return marks.getOrDefault(subject, 0);
    }

    @Override
    public String toString() {
        return String.format("ID: %s | Name: %-15s | Total: %3d | Grade: %s", 
                getId(), getName(), totalScore, grade == null ? "N/A" : grade);
    }
}

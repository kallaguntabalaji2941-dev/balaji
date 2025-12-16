package com.academic.analytics.factory;

import com.academic.analytics.model.Student;
import java.util.List;

public interface ReportWriter {
    void generateReport(List<Student> students, String destination);
}

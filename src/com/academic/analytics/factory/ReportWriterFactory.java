package com.academic.analytics.factory;

public class ReportWriterFactory {
    public static ReportWriter getWriter(String type) {
        if ("console".equalsIgnoreCase(type)) {
            return new ConsoleReportWriter();
        } else if ("csv".equalsIgnoreCase(type)) {
            return new CsvReportWriter();
        }
        throw new IllegalArgumentException("Unknown report type: " + type);
    }
}

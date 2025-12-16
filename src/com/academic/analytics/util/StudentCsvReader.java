package com.academic.analytics.util;

import com.academic.analytics.exception.FileFormatException;
import com.academic.analytics.model.Student;

public class StudentCsvReader extends CsvReader<Student> {
    @Override
    protected Student parseLine(String line) throws FileFormatException {
        String[] parts = line.split(",");
        if (parts.length < 2) {
            throw new FileFormatException("Invalid student record: " + line);
        }
        return new Student(parts[0].trim(), parts[1].trim());
    }
}

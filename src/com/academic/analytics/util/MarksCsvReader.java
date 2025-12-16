package com.academic.analytics.util;

import com.academic.analytics.exception.FileFormatException;
import com.academic.analytics.exception.InvalidMarkException;
import com.academic.analytics.model.Student;
import com.academic.analytics.model.Subject;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class MarksCsvReader extends CsvReader<Void> {
    
    private final Map<String, Student> studentMap;

    public MarksCsvReader(List<Student> students) {
        this.studentMap = students.stream()
                .collect(Collectors.toMap(Student::getId, Function.identity()));
    }

    // Since we are updating existing students, we don't return a new list of objects.
    // However, CsvReader expects a return type. We can either return dummy objects or Void.
    // For this design, we'll return Void but side-effect populate the students.
    
    @Override
    protected Void parseLine(String line) throws FileFormatException, InvalidMarkException {
        String[] parts = line.split(",");
        if (parts.length < 3) {
            throw new FileFormatException("Invalid mark record: " + line);
        }

        String studentId = parts[0].trim();
        Subject subject = Subject.fromString(parts[1].trim());
        
        if (subject == null) {
            throw new FileFormatException("Unknown subject: " + parts[1]);
        }
        
        int mark;
        try {
            mark = Integer.parseInt(parts[2].trim());
        } catch (NumberFormatException e) {
            throw new FileFormatException("Invalid mark number: " + parts[2]);
        }

        if (mark < 0 || mark > 100) {
            throw new InvalidMarkException("Mark must be between 0 and 100, found: " + mark);
        }

        Student student = studentMap.get(studentId);
        if (student != null) {
            student.addMark(subject, mark);
        } else {
            // Log warning or ignore? For now, we ignore marks for unknown students
            // System.err.println("Warning: Student ID " + studentId + " not found.");
        }
        
        return null;
    }
}

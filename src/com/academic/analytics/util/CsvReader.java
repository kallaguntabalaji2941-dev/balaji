package com.academic.analytics.util;

import com.academic.analytics.exception.FileFormatException;
import com.academic.analytics.exception.InvalidMarkException;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public abstract class CsvReader<T> {
    
    public List<T> read(String filePath) throws IOException, FileFormatException, InvalidMarkException {
        List<T> items = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean isHeader = true;
            while ((line = br.readLine()) != null) {
                if (isHeader) {
                    isHeader = false;
                    continue;
                }
                if (line.trim().isEmpty()) continue;
                items.add(parseLine(line));
            }
        }
        return items;
    }

    protected abstract T parseLine(String line) throws FileFormatException, InvalidMarkException;
}

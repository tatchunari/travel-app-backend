package com.travel.backend.config;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.util.Arrays;
import java.util.List;
import java.util.Collections;
import java.util.stream.Collectors;

@Converter
public class StringListConverter implements AttributeConverter<List<String>, String> {

    // Must be a comma (,) to match the successful PostgreSQL ARRAY_TO_STRING conversion
    private static final String SPLIT_CHAR = ",";

    // Conversion: Java (List<String>) -> Database (String)
    @Override
    public String convertToDatabaseColumn(List<String> stringList) {
        if (stringList == null || stringList.isEmpty()) {
            return null;
        }
        // Ensure URLs/Tags don't contain the delimiter accidentally (though unlikely for a comma)
        return stringList.stream()
                .filter(s -> s != null && !s.trim().isEmpty())
                .collect(Collectors.joining(SPLIT_CHAR));
    }

    // Conversion: Database (String) -> Java (List<String>)
    @Override
    public List<String> convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.trim().isEmpty()) {
            return Collections.emptyList();
        }
        // Split the database string using the comma
        return Arrays.asList(dbData.split(SPLIT_CHAR));
    }
}
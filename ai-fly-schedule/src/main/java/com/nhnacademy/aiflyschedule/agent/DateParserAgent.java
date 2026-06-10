package com.nhnacademy.aiflyschedule.agent;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Objects;

@Component
public class DateParserAgent {

    public String parseDate(String dateInput) {
        if (Objects.isNull(dateInput) || dateInput.isBlank()) {
            return LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        }
        String normalized = dateInput.trim();
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Seoul"));

        return switch (normalized) {
            case "오늘" -> today.format(DateTimeFormatter.BASIC_ISO_DATE);
            case "내일" -> today.plusDays(1).format(DateTimeFormatter.BASIC_ISO_DATE);
            case "모레", "내일 모레", "내일모레" -> today.plusDays(2).format(DateTimeFormatter.BASIC_ISO_DATE);
            case "글피" -> today.plusDays(3).format(DateTimeFormatter.BASIC_ISO_DATE);
            default -> parseSpecificDate(normalized);
        };
    }

    private String parseSpecificDate(String input) {
        try {
            DateTimeFormatter formatter = input.matches("\\d{8}")
                    ? DateTimeFormatter.BASIC_ISO_DATE  // 20260610
                    : DateTimeFormatter.ISO_LOCAL_DATE;  // 2026-06-10
            return LocalDate.parse(input, formatter).format(DateTimeFormatter.BASIC_ISO_DATE);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("날짜 형식이 올바르지 않음");
        }
    }
}

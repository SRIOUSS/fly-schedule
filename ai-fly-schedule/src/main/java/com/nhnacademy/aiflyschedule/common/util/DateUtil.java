package com.nhnacademy.aiflyschedule.common.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class DateUtil {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    private DateUtil() {}  // 인스턴스 생성 방지

    public static String parseDate(String date) {
        if (date == null || date.isBlank()) {
            return LocalDate.now().format(DATE_FORMATTER);
        }

        return switch (date.trim().toLowerCase()) {
            case "오늘" -> LocalDate.now().format(DATE_FORMATTER);
            case "내일" -> LocalDate.now().plusDays(1).format(DATE_FORMATTER);
            case "모레", "내일모레" -> LocalDate.now().plusDays(2).format(DATE_FORMATTER);
            case "글피" -> LocalDate.now().plusDays(3).format(DATE_FORMATTER);
            default -> parseSpecificDate(date);
        };
    }

    private static String parseSpecificDate(String date) {
        if (date.matches("\\d{8}")) {
            return date;
        }
        if (date.matches("\\d{4}-\\d{2}-\\d{2}")) {
            return date.replace("-", "");
        }
        throw new IllegalArgumentException("날짜 형식이 올바르지 않습니다: %s".formatted(date));
    }
}
package com.nhnacademy.aiflyschedule.common.util;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DateUtilTest {

    @Test
    void parseToday() {
        String result = DateUtil.parseDate("오늘");
        assertThat(result).isEqualTo(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
    }

    @Test
    void parseTomorrow() {
        String result = DateUtil.parseDate("내일");
        assertThat(result).isEqualTo(LocalDate.now().plusDays(1).format(DateTimeFormatter.ofPattern("yyyyMMdd")));
    }

    @Test
    void parseDayAfterTomorrow() {
        String result = DateUtil.parseDate("모레");
        assertThat(result).isEqualTo(LocalDate.now().plusDays(2).format(DateTimeFormatter.ofPattern("yyyyMMdd")));
    }

    @Test
    void parseDayAfterAfterTomorrow() {
        String result = DateUtil.parseDate("글피");
        assertThat(result).isEqualTo(LocalDate.now().plusDays(3).format(DateTimeFormatter.ofPattern("yyyyMMdd")));
    }

    @Test
    void parseIsoDate() {
        String result = DateUtil.parseDate("2026-06-10");
        assertThat(result).isEqualTo("20260610");
    }

    @Test
    void parseBasicIsoDate() {
        String result = DateUtil.parseDate("20260610");
        assertThat(result).isEqualTo("20260610");
    }

    @Test
    void parseNull() {
        String result = DateUtil.parseDate(null);
        assertThat(result).isEqualTo(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
    }

    @Test
    void parseBlank() {
        String result = DateUtil.parseDate("");
        assertThat(result).isEqualTo(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
    }

    @Test
    void parseInvalidDate() {
        assertThatThrownBy(() -> DateUtil.parseDate("2026/06/10")).isInstanceOf(IllegalArgumentException.class);
    }
}
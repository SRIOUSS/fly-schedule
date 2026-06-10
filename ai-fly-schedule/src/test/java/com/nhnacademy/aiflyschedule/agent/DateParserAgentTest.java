package com.nhnacademy.aiflyschedule.agent;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DateParserAgentTest {

    private final DateParserAgent dateParserAgent = new DateParserAgent();

    @Test
    void parseDateNull() {
        String result = dateParserAgent.parseDate(null);
        assertThat(result).isEqualTo(LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE));
    }

    @Test
    void parseDateToday() {
        assertThat(dateParserAgent.parseDate("오늘"))
                .isEqualTo(LocalDate.now(ZoneId.of("Asia/Seoul"))
                        .format(DateTimeFormatter.BASIC_ISO_DATE));
    }

    @Test
    void parseDateTomorrow() {
        assertThat(dateParserAgent.parseDate("내일"))
                .isEqualTo(LocalDate.now(ZoneId.of("Asia/Seoul")).plusDays(1)
                        .format(DateTimeFormatter.BASIC_ISO_DATE));
    }

    @Test
    void parseDateDayAfterTomorrow() {
        assertThat(dateParserAgent.parseDate("모레"))
                .isEqualTo(LocalDate.now(ZoneId.of("Asia/Seoul")).plusDays(2)
                        .format(DateTimeFormatter.BASIC_ISO_DATE));
    }

    @Test
    void parseDateGlpi() {
        assertThat(dateParserAgent.parseDate("글피"))
                .isEqualTo(LocalDate.now(ZoneId.of("Asia/Seoul")).plusDays(3)
                        .format(DateTimeFormatter.BASIC_ISO_DATE));
    }

    @Test
    void parseDateIso() {
        assertThat(dateParserAgent.parseDate("2026-06-10")).isEqualTo("20260610");
    }

    @Test
    void parseDateBasicIso() {
        assertThat(dateParserAgent.parseDate("20260610")).isEqualTo("20260610");
    }

    @Test
    void parseDateInvalid() {
        assertThatThrownBy(() -> dateParserAgent.parseDate("2026/06/10"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
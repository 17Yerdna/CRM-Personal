package com.crm.personal.infrastructure.persistence.converter;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class LocalDateTimeToStringConverterTest {

    private final LocalDateTimeToStringConverter converter = new LocalDateTimeToStringConverter();

    @Test
    void readsIsoLocalDateTime() {
        assertEquals(
            LocalDateTime.of(2026, 7, 7, 19, 10, 0),
            converter.convertToEntityAttribute("2026-07-07T19:10:00")
        );
    }

    @Test
    void readsLegacyEpochMillis() {
        String legacyValue = "1783464263587";

        assertEquals(
            LocalDateTime.ofInstant(Instant.ofEpochMilli(Long.parseLong(legacyValue)), ZoneId.systemDefault()),
            converter.convertToEntityAttribute(legacyValue)
        );
    }

    @Test
    void handlesBlankValues() {
        assertNull(converter.convertToEntityAttribute(null));
        assertNull(converter.convertToEntityAttribute(" "));
    }
}

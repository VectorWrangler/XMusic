package com.imly.xmusic.server.converter;

import org.mapstruct.Named;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

public class DateConverter {
    @Named("toTimestamp")
    public static Long toTimestamp(LocalDateTime dateTime) {
        if (dateTime == null) return null;
        return dateTime.toInstant(ZoneOffset.of("+8")).toEpochMilli();
    }

    @Named("toLocalDateTime")
    public static LocalDateTime toLocalDateTime(Long timestamp) {
        if (timestamp == null) return null;
        return LocalDateTime.ofEpochSecond(timestamp / 1000, 0, ZoneOffset.of("+8"));
    }
}

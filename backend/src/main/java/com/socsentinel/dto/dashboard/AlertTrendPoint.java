package com.socsentinel.dto.dashboard;

public record AlertTrendPoint(
        String date,
        long total,
        long critical,
        long high,
        long medium,
        long low
) {
}

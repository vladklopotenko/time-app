package com.example.util;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

public final class TimezoneUtil {
    public static final String DEFAULT_TIMEZONE = "UTC";
    public static final String COOKIE_NAME = "lastTimezone";
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final Set<String> AVAILABLE_TIMEZONES = new HashSet<>(Arrays.asList(java.util.TimeZone.getAvailableIDs()));

    private TimezoneUtil() {
    }

    public static String resolveTimezone(HttpServletRequest request) {
        String requestTimezone = request.getParameter("timezone");
        if (requestTimezone != null && !requestTimezone.isBlank()) {
            return normalizeTimezone(requestTimezone);
        }

        Optional<String> cookieTimezone = readCookie(request, COOKIE_NAME);
        return cookieTimezone.map(TimezoneUtil::normalizeTimezone).orElse(DEFAULT_TIMEZONE);
    }

    public static String formatCurrentDateTime(String timezone) {
        ZoneOffset zoneOffset = parseOffset(timezone);
        LocalDateTime time = LocalDateTime.ofInstant(Instant.now(), zoneOffset);
        return DATE_TIME_FORMATTER.format(time);
    }

    public static boolean isValidTimezone(String timezone) {
        if (timezone == null || timezone.isBlank()) {
            return true;
        }

        String normalized = normalizeTimezone(timezone);
        if (DEFAULT_TIMEZONE.equals(normalized)) {
            return true;
        }

        if (AVAILABLE_TIMEZONES.contains(timezone)) {
            return true;
        }

        try {
            parseOffset(normalized);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static String normalizeTimezone(String timezone) {
        return timezone.trim().toUpperCase();
    }

    public static Cookie buildTimezoneCookie(String timezone) {
        Cookie cookie = new Cookie(COOKIE_NAME, normalizeTimezone(timezone));
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(60 * 60 * 24 * 30);
        return cookie;
    }

    private static Optional<String> readCookie(HttpServletRequest request, String cookieName) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return Optional.empty();
        }

        return Arrays.stream(cookies)
                .filter(cookie -> cookieName.equals(cookie.getName()))
                .map(Cookie::getValue)
                .findFirst();
    }

    private static ZoneOffset parseOffset(String timezone) {
        if (DEFAULT_TIMEZONE.equals(timezone)) {
            return ZoneOffset.UTC;
        }

        String candidate = timezone;
        if (candidate.startsWith("UTC")) {
            candidate = candidate.substring(3);
        }

        if (candidate.isBlank()) {
            return ZoneOffset.UTC;
        }

        if (!candidate.contains(":")) {
            if (candidate.matches("[+-]\\d{1,2}")) {
                candidate = String.format("%s%02d:00", candidate.substring(0, 1), Integer.parseInt(candidate.substring(1)));
            } else if (candidate.matches("[+-]\\d{2}\\d{2}")) {
                candidate = candidate.substring(0, 3) + ":" + candidate.substring(3);
            }
        }

        return ZoneOffset.of(candidate);
    }
}

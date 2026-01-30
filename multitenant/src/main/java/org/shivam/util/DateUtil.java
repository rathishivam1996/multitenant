package org.shivam.util;

import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Locale;

@Slf4j
public class DateUtil {

    public static final DateTimeFormatter DEFAULT_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withLocale(Locale.ENGLISH).withResolverStyle(ResolverStyle.STRICT);
    public static final LocalDate MAX_DATE = LocalDate.parse("31/01/2999", DEFAULT_FORMATTER);
    private static final List<DateTimeFormatter> SUPPORTED_FORMATS = List.of(
            DateTimeFormatter.ofPattern("dd-MM-uuuu")
                    .withLocale(Locale.ENGLISH)
                    .withResolverStyle(ResolverStyle.STRICT),
            DateTimeFormatter.ofPattern("dd/MM/uuuu")
                    .withLocale(Locale.ENGLISH)
                    .withResolverStyle(ResolverStyle.STRICT),
            DateTimeFormatter.ofPattern("dd MMMM uuuu")
                    .withLocale(Locale.ENGLISH)
                    .withResolverStyle(ResolverStyle.STRICT),
            DateTimeFormatter.ofPattern("dd MMM uuuu")
                    .withLocale(Locale.ENGLISH)
                    .withResolverStyle(ResolverStyle.STRICT),

            DateTimeFormatter.RFC_1123_DATE_TIME.withLocale(Locale.ENGLISH),

            // yyyy-MM-dd formats
            DateTimeFormatter.ofPattern("uuuu-MM-dd")
                    .withLocale(Locale.ENGLISH)
                    .withResolverStyle(ResolverStyle.STRICT),
            DateTimeFormatter.ofPattern("uuuu/MM/dd")
                    .withLocale(Locale.ENGLISH)
                    .withResolverStyle(ResolverStyle.STRICT),
            DateTimeFormatter.ofPattern("uuuu.MM.dd")
                    .withLocale(Locale.ENGLISH)
                    .withResolverStyle(ResolverStyle.STRICT),

            // yyyy/MMM/dd format (with month name)
            DateTimeFormatter.ofPattern("uuuu/MMM/dd")
                    .withLocale(Locale.ENGLISH)
                    .withResolverStyle(ResolverStyle.STRICT)
    );

    private DateUtil() {
        // have only static methods
    }

    /**
     * Parses a date string into a LocalDate object using supported formats.
     *
     * @param dateStr the date string to parse
     * @return the parsed LocalDate object
     * @throws IllegalArgumentException if the date cannot be parsed
     */
    public static LocalDate parseDate(String dateStr) {
        if (dateStr == null || dateStr.isBlank()) return null;
        for (DateTimeFormatter formatter : SUPPORTED_FORMATS) {
            try {
                return LocalDate.parse(dateStr, formatter);
            } catch (Exception ignored) {
                // Try the next format
            }
        }
        throw new IllegalArgumentException("Invalid date format: " + dateStr);
    }

    /**
     * Parse date string in format dd/MM/yyyy
     *
     * @param dateStr date string
     * @return parsed date
     * @throws DateTimeParseException if date string is not in correct format
     */
    public static LocalDate parseDate(String dateStr, String errorMessage) {
        if (dateStr == null || dateStr.isBlank()) return null;

        try {
            return LocalDate.parse(dateStr, DEFAULT_FORMATTER);
        } catch (DateTimeParseException e) {
            log.error(errorMessage, e);
            throw new IllegalArgumentException(errorMessage, e);
        }
    }

    /**
     * Formats a LocalDate into the default date format (dd/MM/yyyy).
     *
     * @param date the LocalDate to format
     * @return the formatted date string
     */
    public static String formatDate(LocalDate date) {
        if (date == null) {
            return null;
        }
        return date.format(DEFAULT_FORMATTER);
    }
}
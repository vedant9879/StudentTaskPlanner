package com.example.studenttaskplanner.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/**
 * Utility methods for consistent ISO date storage (yyyy-MM-dd),
 * user-friendly display formatting, overdue checks, and greetings.
 */
public final class DateUtils {

    public static final String ISO_PATTERN = "yyyy-MM-dd";
    private static final String DISPLAY_PATTERN = "EEE, dd MMM yyyy";
    private static final String SHORT_DISPLAY_PATTERN = "dd MMM";
    private static final String HEADER_DATE_PATTERN = "EEEE, dd MMM yyyy";

    private DateUtils() {
    }

    public static String getTodayIso() {
        return formatIso(new Date());
    }

    public static String getOffsetDateIso(int daysFromToday) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, daysFromToday);
        return formatIso(cal.getTime());
    }

    public static String formatIso(Date date) {
        SimpleDateFormat iso = new SimpleDateFormat(ISO_PATTERN, Locale.US);
        iso.setLenient(false);
        return iso.format(date);
    }

    public static String formatIso(int year, int monthZeroBased, int dayOfMonth) {
        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(year, monthZeroBased, dayOfMonth);
        return formatIso(cal.getTime());
    }

    public static Date parseIso(String isoDate) {
        if (isoDate == null || isoDate.trim().isEmpty()) {
            return null;
        }
        String trimmed = isoDate.trim();
        if (!trimmed.matches("\\d{4}-\\d{2}-\\d{2}")) {
            return null;
        }
        SimpleDateFormat iso = new SimpleDateFormat(ISO_PATTERN, Locale.US);
        iso.setLenient(false);
        try {
            return iso.parse(trimmed);
        } catch (ParseException e) {
            return null;
        }
    }

    public static boolean isValidIsoDate(String isoDate) {
        return parseIso(isoDate) != null;
    }

    public static String toDisplayDate(String isoDate) {
        Date date = parseIso(isoDate);
        if (date == null) {
            return isoDate == null ? "" : isoDate;
        }
        SimpleDateFormat display = new SimpleDateFormat(DISPLAY_PATTERN, Locale.getDefault());
        return display.format(date);
    }

    public static String toHeaderDate() {
        SimpleDateFormat header = new SimpleDateFormat(HEADER_DATE_PATTERN, Locale.getDefault());
        return header.format(new Date());
    }

    /**
     * Returns the signed difference in whole days: target - today.
     * Negative means overdue, 0 means today, 1 means tomorrow.
     */
    public static Integer daysFromToday(String isoDate) {
        return daysBetween(getTodayIso(), isoDate);
    }

    public static Integer daysBetween(String referenceIso, String targetIso) {
        Date ref = parseIso(referenceIso);
        Date target = parseIso(targetIso);
        if (ref == null || target == null) {
            return null;
        }
        long refDay = startOfDayMillis(ref);
        long targetDay = startOfDayMillis(target);
        long diffMs = targetDay - refDay;
        return (int) Math.round(diffMs / (double) TimeUnit.DAYS.toMillis(1));
    }

    private static long startOfDayMillis(Date date) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

    public static boolean isOverdue(String isoDate, boolean completed) {
        if (completed) {
            return false;
        }
        Integer diff = daysFromToday(isoDate);
        return diff != null && diff < 0;
    }

    public static boolean isDueToday(String isoDate) {
        Integer diff = daysFromToday(isoDate);
        return diff != null && diff == 0;
    }

    public static boolean isPastDate(String isoDate) {
        Integer diff = daysFromToday(isoDate);
        return diff != null && diff < 0;
    }

    public static String getRelativeDueLabel(String isoDate, boolean completed) {
        Date date = parseIso(isoDate);
        if (date == null) {
            return "No date";
        }
        SimpleDateFormat shortFmt = new SimpleDateFormat(SHORT_DISPLAY_PATTERN, Locale.getDefault());
        String formattedShort = shortFmt.format(date);

        if (completed) {
            return "Done • " + formattedShort;
        }
        Integer diff = daysFromToday(isoDate);
        if (diff == null) {
            return formattedShort;
        }
        if (diff < -1) {
            return Math.abs(diff) + " days overdue";
        }
        if (diff == -1) {
            return "Overdue • Yesterday";
        }
        if (diff == 0) {
            return "Due Today";
        }
        if (diff == 1) {
            return "Due Tomorrow";
        }
        if (diff <= 7) {
            return "In " + diff + " days • " + formattedShort;
        }
        return "Due " + formattedShort;
    }

    public static String getGreetingForHour(int hourOfDay) {
        if (hourOfDay >= 5 && hourOfDay < 12) {
            return "Good morning";
        }
        if (hourOfDay >= 12 && hourOfDay < 17) {
            return "Good afternoon";
        }
        if (hourOfDay >= 17 && hourOfDay < 21) {
            return "Good evening";
        }
        return "Study smart";
    }

    public static String getCurrentGreeting() {
        return getGreetingForHour(Calendar.getInstance().get(Calendar.HOUR_OF_DAY));
    }
}

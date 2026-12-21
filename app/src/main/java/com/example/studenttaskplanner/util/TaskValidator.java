package com.example.studenttaskplanner.util;

/**
 * Pure Java validation logic for task inputs so rules are shared
 * between UI forms and automated JUnit tests.
 */
public final class TaskValidator {

    public static final int MIN_TITLE_LENGTH = 2;
    public static final int MAX_TITLE_LENGTH = 80;
    public static final int MAX_DESCRIPTION_LENGTH = 300;

    public enum ErrorCode {
        NONE,
        TITLE_EMPTY,
        TITLE_TOO_SHORT,
        TITLE_TOO_LONG,
        DESCRIPTION_TOO_LONG,
        DATE_EMPTY,
        DATE_INVALID
    }

    private TaskValidator() {
    }

    public static ErrorCode validateTitle(String rawTitle) {
        if (rawTitle == null || rawTitle.trim().isEmpty()) {
            return ErrorCode.TITLE_EMPTY;
        }
        String trimmed = rawTitle.trim();
        if (trimmed.length() < MIN_TITLE_LENGTH) {
            return ErrorCode.TITLE_TOO_SHORT;
        }
        if (trimmed.length() > MAX_TITLE_LENGTH) {
            return ErrorCode.TITLE_TOO_LONG;
        }
        return ErrorCode.NONE;
    }

    public static ErrorCode validateDescription(String rawDescription) {
        if (rawDescription == null) {
            return ErrorCode.NONE;
        }
        if (rawDescription.trim().length() > MAX_DESCRIPTION_LENGTH) {
            return ErrorCode.DESCRIPTION_TOO_LONG;
        }
        return ErrorCode.NONE;
    }

    public static ErrorCode validateDueDate(String isoDate) {
        if (isoDate == null || isoDate.trim().isEmpty()) {
            return ErrorCode.DATE_EMPTY;
        }
        if (!DateUtils.isValidIsoDate(isoDate)) {
            return ErrorCode.DATE_INVALID;
        }
        return ErrorCode.NONE;
    }

    public static ErrorCode validateTask(String rawTitle, String rawDescription, String isoDate) {
        ErrorCode titleErr = validateTitle(rawTitle);
        if (titleErr != ErrorCode.NONE) {
            return titleErr;
        }
        ErrorCode descErr = validateDescription(rawDescription);
        if (descErr != ErrorCode.NONE) {
            return descErr;
        }
        return validateDueDate(isoDate);
    }
}

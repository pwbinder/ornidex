package io.github.pwbinder.ornidex;

import java.time.LocalDate;

/**
 * Turns a date into one of 48 weeks, four per month: days 1–7, 8–14, 15–21, and 22 to the end of
 * the month. The year is ignored.
 */
final class WeekOfYear {

    private WeekOfYear() {
    }

    static int from(LocalDate date) {
        int weekOfMonth = Math.min((date.getDayOfMonth() - 1) / 7, 3);
        return (date.getMonthValue() - 1) * 4 + weekOfMonth + 1;
    }
}

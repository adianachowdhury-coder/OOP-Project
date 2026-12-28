package fluxbank.model;

import java.io.Serializable;
import java.time.LocalDate;

/** Our own date class: day, month and year, with validation. */
public class Date implements Serializable, Comparable<Date> {
    private static final long serialVersionUID = 1L;

    private final int day;
    private final int month;
    private final int year;

    public Date(int day, int month, int year) {
        LocalDate.of(year, month, day); // throws if the date does not exist
        this.day = day;
        this.month = month;
        this.year = year;
    }

    public static Date today() {
        LocalDate d = LocalDate.now();
        return new Date(d.getDayOfMonth(), d.getMonthValue(), d.getYear());
    }

    public int getDay() { return day; }
    public int getMonth() { return month; }
    public int getYear() { return year; }

    @Override
    public int compareTo(Date o) {
        if (year != o.year) return year - o.year;
        if (month != o.month) return month - o.month;
        return day - o.day;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Date && compareTo((Date) o) == 0;
    }

    @Override
    public int hashCode() { return year * 10000 + month * 100 + day; }

    @Override
    public String toString() { return String.format("%02d-%02d-%04d", day, month, year); }
}

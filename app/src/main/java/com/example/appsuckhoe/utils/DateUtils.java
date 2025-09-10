package com.example.appsuckhoe.utils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class DateUtils {

    private static final String DEFAULT_PATTERN = "yyyy-MM-dd"; // Định dạng mặc định

    public static String getCurrentDate() {
        return formatDate(new Date(), DEFAULT_PATTERN);
    }

    public static String formatDate(Date date, String pattern) {
        if (date == null || pattern == null || pattern.isEmpty()) {
            return "";
        }
        SimpleDateFormat sdf = new SimpleDateFormat(pattern, Locale.getDefault());
        return sdf.format(date);
    }

    public static String getRandomSleepTime(int hour, int minute) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, hour);
        cal.set(Calendar.MINUTE, minute);
        cal.set(Calendar.SECOND, 0);
        return formatDate(cal.getTime(), "HH:mm");
    }
}


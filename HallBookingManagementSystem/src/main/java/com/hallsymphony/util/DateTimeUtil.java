package com.hallsymphony.util;
import java.time.*;
import java.time.format.*;
import java.time.temporal.*;

public class DateTimeUtil {
    public static final String FORMAT = "yyyy-MM-dd HH:mm";
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern(FORMAT);
    public static String now() { return LocalDateTime.now().format(FMT); }
    public static LocalDateTime parse(String s) { return LocalDateTime.parse(s, FMT); }
    public static String format(LocalDateTime dt) { return dt.format(FMT); }
    public static long hoursBetween(String s, String e) { return ChronoUnit.HOURS.between(parse(s), parse(e)); }
    public static boolean validateDateTime(String dt) { if(dt==null)return false; try{parse(dt);return true;}catch(Exception e){return false;} }
    public static boolean isWithinBusinessHours(String dt) { int h=parse(dt).getHour(); return h>=8&&h<18; }
    public static boolean isFuture(String dt) { return parse(dt).isAfter(LocalDateTime.now()); }
    public static boolean isAtLeastDaysFromNow(String dt, int days) { return parse(dt).isAfter(LocalDateTime.now().plusDays(days)); }
}

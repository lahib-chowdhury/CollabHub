package collabhub.util;

import java.text.SimpleDateFormat;
import java.util.Date;

/** Friendly time formatting. */
public final class Times {
    private Times() {}

    public static String ago(long timestamp) {
        long diff = System.currentTimeMillis() - timestamp;
        if (diff < 60_000) return "just now";
        long mins = diff / 60_000;
        if (mins < 60) return mins + " min ago";
        long hours = mins / 60;
        if (hours < 24) return hours + (hours == 1 ? " hour ago" : " hours ago");
        long days = hours / 24;
        if (days < 7) return days + (days == 1 ? " day ago" : " days ago");
        long weeks = days / 7;
        if (weeks < 5) return weeks + (weeks == 1 ? " week ago" : " weeks ago");
        return new SimpleDateFormat("d MMM yyyy").format(new Date(timestamp));
    }

    public static String clock(long timestamp) {
        return new SimpleDateFormat("h:mm a").format(new Date(timestamp));
    }

    public static String day(long timestamp) {
        return new SimpleDateFormat("EEE, d MMM").format(new Date(timestamp));
    }

    public static String date(long timestamp) {
        return new SimpleDateFormat("d MMM yyyy").format(new Date(timestamp));
    }
}

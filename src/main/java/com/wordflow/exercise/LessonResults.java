package com.wordflow.exercise;

import static com.wordflow.ui.InteractionHandler.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import com.wordflow.ui.AnsiColor;

public final class LessonResults {

    private LessonResults() {}

    public static void show(List<LessonResultRow> rows) {
    	LocalDateTime now = LocalDateTime.now();
    	DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
    	String timeLabel = now.format(formatter);

        clearScreen();
        displayMessage("\n ====== Lesson Results ( " + timeLabel + " ) ======\n");

        if (rows == null || rows.isEmpty()) {
            waitForEnter("Press Enter to finish lesson");
            return;
        }
        int maxRu = 2;
        int maxDe = 2;
        for (LessonResultRow row : rows) {
            String ru = safe(row.ruText());
            String de = safe(row.deText());
            if (ru.length() > maxRu) maxRu = ru.length();
            if (de.length() > maxDe) maxDe = de.length();
        }
        int ruWidth = maxRu + 2;
        int deWidth = maxDe + 2;

        String header = String.format("%-" + ruWidth + "s%-" + deWidth + "s%s",
                "RU", "DE", "Available in");
        String sep = "-".repeat(header.length() + 2);

        displayMessage(sep);
        displayMessage(header);
        displayMessage(sep);

        for (LessonResultRow r : rows) {
            String ru = safe(r.ruText());
            String de = safe(r.deText());
            
            String result = formatResult(r.successBefore(), r.successAfter(), r.minutesToNextRepeat());

            String line = String.format("%-" + ruWidth + "s%-" + deWidth + "s%s",
                    ru, de, result);
            displayMessage(line);
        }

        displayMessage(sep);
        displayMessage("");
        waitForEnter("Press Enter to finish lesson");
    }

    private static String safe(String s) {
        return s == null ? "" : s;
    }

    private static String formatResult(int before, int after, int minutes) {
        String symbol = (after > before)
                ? AnsiColor.GREEN + "▲" + AnsiColor.RESET
                : AnsiColor.RED   + "▼" + AnsiColor.RESET;
        return symbol + " " + formatInterval(minutes);
    }

    private static String formatInterval(int minutes) {
        if (minutes <= 0) return "0m";
        if (minutes < 60) return minutes + "m";

        int hours = minutes / 60;
        int mins  = minutes % 60;

        if (hours < 24) {
            return mins == 0 ? hours + "h" : hours + "h " + mins + "m";
        }

        int days = hours / 24;
        hours = hours % 24;

        return hours == 0 ? days + "d" : days + "d " + hours + "h";
    }
}

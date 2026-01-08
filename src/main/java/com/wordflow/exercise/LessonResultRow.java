package com.wordflow.exercise;

public record LessonResultRow(
        String ruText,
        String deText,
        int successBefore,
        int successAfter,
        int minutesToNextRepeat
) {}

package com.wordflow.lesson;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.wordflow.exercise.LessonResultRow;

/**
 * Отслеживает ход выполнения урока и накапливает результаты каждого упражнения.
 *
 * Хранит список объектов LessonResultRow, каждый из которых отражает
 * один законченный шаг упражнения (например, правильный или неправильный ответ).
 *
 * Класс не выполняет вычислений и не агрегирует статистику;
 * его задача — регистрация и безопасная выдача списка результатов.
 */

public final class LessonProgressTracker {

    private final List<LessonResultRow> results = new ArrayList<>();

    public void addResult(LessonResultRow row) {
        if (row != null) {
            results.add(row);
        }
    }

    public List<LessonResultRow> getResults() {
        return Collections.unmodifiableList(results);
    }
}

package com.wordflow.service;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import com.wordflow.config.AppDefaults;

/**
 * Сервис отслеживания количества новых слов, выученных пользователем за текущий день.
 *
 * Формат файла monitoring.ini:
 *   yyyy/MM/dd    — дата последнего обновления
 *   <count>       — число новых слов, выученных в этот день
 *
 * Если дата в файле отличается от текущей, данные автоматически сбрасываются в ноль.
 */

public final class NewWordsMonitoring {

	private static final String FILE_NAME = "src/main/resources/monitoring.ini";
	private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy/MM/dd");

	private final Path filePath;

/**
 * Создаёт экземпляр мониторинга, работающий с файлом monitoring.ini.
 */
	
	public NewWordsMonitoring() {
		this.filePath = Paths.get(FILE_NAME);
	}

/**
 * Возвращает количество новых слов, которые пользователь ещё может выучить сегодня.
 *
 * Расчёт:
 *   NUMBER_NEW_WORDS_PER_DAY - уже выученные слова
 * Значение не может быть отрицательным.
 *
 * @return оставшееся количество новых слов для изучения сегодня
 */
	
	public int getRemainingNewWordsForToday() {
		return Math.max(0, AppDefaults.NUMBER_NEW_WORDS_PER_DAY - readLessonMonitoring());
	}

/**
 * Увеличивает количество новых слов, выученных сегодня.
 * Если файл отсутствует или содержит устаревшую дату, счётчик предварительно сбрасывается.
 *
 * @param learnedNewWords количество добавляемых новых слов
 */
	
	public void addLearnedNewWords(int learnedNewWords) {
		int updated = readLessonMonitoring() + learnedNewWords;
		updateLessonMonitoring(updated);
	}
	
/**
 * Считывает текущее количество новых слов, выученных сегодня.
 *
 * Поведение:
 * - при отсутствии файла создаёт его со значением 0;
 * - при повреждённых данных сбрасывает значение в 0;
 * - при несовпадающей дате также сбрасывает значение в 0.
 *
 * @return число выученных новых слов за текущий день (неотрицательное)
 */
	
	private int readLessonMonitoring() {
		LocalDate today = LocalDate.now();

		if (!Files.exists(filePath)) {
			updateLessonMonitoring(0);
			return 0;
		}

		try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
			String dateLine = reader.readLine();
			String countLine = reader.readLine();

			if (dateLine == null || countLine == null) {
				updateLessonMonitoring(0);
				return 0;
			}

			LocalDate fileDate;
			int count;

			try {
				fileDate = LocalDate.parse(dateLine.trim(), FORMAT);
			} catch (Exception e) {
				updateLessonMonitoring(0);
				return 0;
			}

			try {
				count = Integer.parseInt(countLine.trim());
			} catch (Exception e) {
				updateLessonMonitoring(0);
				return 0;
			}

			if (!fileDate.equals(today)) {
				updateLessonMonitoring(0);
				return 0;
			}

			return Math.max(count, 0);

		} catch (IOException e) {
			System.err.println("Error reading monitoring.ini: " + e.getMessage());
			updateLessonMonitoring(0);
			return 0;
		}
	}

/**
 * Обновляет файл monitoring.ini текущей датой и значением счётчика.
 * При отсутствии директории создаёт её автоматически.
 *
 * Отрицательные значения приводятся к нулю.
 *
 * @param count новое значение счётчика
 */
	
	private void updateLessonMonitoring(int count) {
		LocalDate today = LocalDate.now();

		try {
			Path parent = filePath.getParent();
			if (parent != null && !Files.exists(parent)) {
				Files.createDirectories(parent);
			}

			try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
				writer.write(today.format(FORMAT));
				writer.newLine();
				writer.write(Integer.toString(Math.max(count, 0)));
				writer.newLine();
			}
		} catch (IOException e) {
			System.err.println("Error writing monitoring.ini: " + e.getMessage());
		}
	}
}

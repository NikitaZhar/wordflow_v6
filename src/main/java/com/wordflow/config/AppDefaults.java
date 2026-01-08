package com.wordflow.config;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.wordflow.exercise.*;
import com.wordflow.model.Dictionary;

public class AppDefaults {
	private AppDefaults() {
	}
	
	public static final int REVIEW_INTERVAL_IN_MINS = 30;
	public static final Language LANGUAGE = Language.GER;
	
//	Разобраться с этой константой - не понятно что это
	public static final int THRESHOLD_TO_START_USAGE_FORM_LEVEL = 1000;
	
	public static final int MAX_SUCCESSCOUNT_WORD = 14;
	
	public static final int MAX_INTERVAL_FOR_WORDS = 1440;
	public static final int THRESHOLD_FOR_NEXT_EXAMPLE = 500;
	public static final int PAGE_SIZE = 30;
	public static final int NUMBER_NEW_WORDS_PER_DAY = 5;
	public static final int NUMBER_NEW_EXAMPLES_PER_DAY = 5;
	
	public static final int MAX_DUE_WORDS_TO_ADD_NEW_WORDS = 5;
	
//	public static LearningLevel learningLevel;
	public static GrammarTag grammarTag = GrammarTag.alle_beispiele;
	
//	public enum LessonType {
//		@JsonProperty("lern_auswahl")
//		LERN_AUSWAHL,
//		@JsonProperty("haupt_auswahl")
//		HAUPT_AUSWAHL,
//		extra_auswahl,
//		test_auswahl
//	}
	
	public enum LearningLevel {
		@JsonProperty("word_level")
		WORD_LEVEL,
		@JsonProperty("usage_form_level")
		USAGE_FORM_LEVEL,
		@JsonProperty("sentence_level")
		SENTENCE_LEVEL
	}
	
	public enum GrammarTag {
		alle_beispiele,
		satz_beispiel,
		als_beispiel,
		wenn_praesens,
		wenn_zukunft,
		wenn_futur1,
		wenn_praeteritum
	}
	
//	Параметры для расчета интервала повторения
//	=====================================================
//	достичь интервала 2–3 дня → увеличиваем `MAX_INTERVAL`
//	сделать медленное начало → снизить `K` до 5.5–5.8
//	ускоряет рост в конце → увеличить BETA до 2.7+
	
//	public static final double INTERVAL_K = 6.82;
//	Специально уменьшаю К до К = 5.5, чтобы сделать наччальные интервалы короче
	public static final double INTERVAL_K = 5.5;
	
	public static final double INTERVAL_ALPHA = 1.0;
    public static final double INTERVAL_BETA = 2.14;
    public static final int INTERVAL_MIN_INTERVAL = 15;     // minutes
    public static final int INTERVAL_MAX_INTERVAL = 1440;
	
	public enum Language {
		GER, ENG, SLK
	}
	
	public static List<Exercise> lessonPlan(Dictionary dictionary) {
	    return List.of(
	            new ReviewWordsExercise(dictionary),
	            new NewWordsExercise(dictionary)
//	            new ReviewExamplesExercise(dictionary),
//	            new NewExamplesExercise(dictionary)
	        );
	}

	
	public static List<Exercise> lessonWithExamplesPlan(Dictionary dictionary) {
		return List.of(
				new NewExamplesExercise(dictionary)
				);
		};
}

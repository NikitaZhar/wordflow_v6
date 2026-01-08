package com.wordflow.lesson;

import java.util.List;

import com.wordflow.exercise.Exercise;
import com.wordflow.exercise.ExerciseInteraction;
import com.wordflow.exercise.LessonResults;
import com.wordflow.model.Dictionary;

public class Lesson {
	private Dictionary dictionary;
	private List<Exercise> exercises;

	public Lesson(Dictionary dictionary, List<Exercise> exercises) {
		this.dictionary = dictionary;
		this.exercises  = List.copyOf(exercises);
	}

	public void runLesson() {
		LessonProgressTracker tracker = new LessonProgressTracker();
		
		for (Exercise exercise : exercises) {
	        ((ExerciseInteraction) exercise).setLessonProgressTracker(tracker);
	    }
		
		for (Exercise ex : exercises) {
			ex.runExercise();
		}
		dictionary.saveDictionary();
		LessonResults.show(tracker.getResults());
	}
}
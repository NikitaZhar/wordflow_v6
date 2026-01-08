package com.wordflow.exercise;

import static com.wordflow.ui.InteractionHandler.displayMessage;
import static com.wordflow.ui.InteractionHandler.getStringInput;
import static com.wordflow.ui.InteractionHandler.waitForEnter;

import java.util.stream.Collectors;
import java.util.stream.IntStream;

import com.wordflow.lesson.LessonProgressTracker;
import com.wordflow.model.FlashCard;
import com.wordflow.model.Progress;
import com.wordflow.ui.AnsiColor;
import com.wordflow.ui.InteractionHandler;
import com.wordflow.model.Example;

public abstract class ExerciseInteraction implements Exercise {
	protected LessonProgressTracker lessonProgressTracker;
	private static final String QUESTION = AnsiColor.GREEN + " RU : " + AnsiColor.RESET + "%s";
	private static final String REVIEW_PROMPT =
			AnsiColor.WHITE + " DE >" + AnsiColor.RESET;
	private static final String EXERCISE_PROMPT =
			AnsiColor.WHITE + " DE : " + AnsiColor.RESET + "%s" + " >";
	
	public void showQuestion(FlashCard card) {
		displayMessage(String.format(QUESTION, card.getTranslateWord()));
	}
	
	public void setLessonProgressTracker(LessonProgressTracker tracker) {
        this.lessonProgressTracker = tracker;
    }
	
	public void displayFullCard(FlashCard card) {
		waitForEnter(String.format(InteractionHandler.FULL_CARD_TEMPLATE, card.getTranslateWord(), card.getDeWord()));
	}
	
//	public void displayFullExercise(FlashCard card) {
//		waitForEnter(String.format(InteractionHandler.FULL_CARD_TEMPLATE, card.getTranslateWord(), card.getExerciseFullText()));
//	}
	
	public String getUserAnswerWithPrompt() {
		return getStringInput(String.format(REVIEW_PROMPT));
	}
	
//	public String getUserAnswerWithPromptExercise(String prompt) {
//		return getStringInput(String.format(EXERCISE_PROMPT, prompt));
//	}
	
	public void messageCorrectAnswer() {
		waitForEnter("\n" + AnsiColor.GREEN + " ✔ " + AnsiColor.RESET+ "Correct. Press Enter to continue\n");
	}
	
	public void messageErrorAnswer() {
		waitForEnter("\n" + AnsiColor.RED + " ✘ " + AnsiColor.RESET + "WRONG. Press Enter to repeat\n");
	}
	
	public void displayTranslateExample(Example example) {
	    displayMessage(String.format(AnsiColor.GREEN + " RU : " + AnsiColor.RESET + "%s", example.getTranslateExample()));
	}
	
	public void displayExampleWithHiddenKeyword(Example example) {
		displayMessage(String.format(AnsiColor.WHITE + " DE : " + AnsiColor.RESET + "%s", example.getExampleWithHiddenKeyword()
        ));
	}

	public void displayExampleWithVisibleKeyword(Example example) {
	    String[] parts = example.getExampleWithVisibleKeyword();

	    String deExample = IntStream.range(0, parts.length)
	            .mapToObj(index -> (index % 2 == 1)
	                    ? AnsiColor.CYAN + parts[index] + AnsiColor.RESET
	                    : parts[index])
	            .collect(Collectors.joining());

	    waitForEnter(String.format(
	            InteractionHandler.FULL_CARD_TEMPLATE,
	            example.getTranslateExample(),
	            deExample
	    ));
	}
	
	protected void recordResult(
	        String ru,
	        String de,
	        int beforeSuccess,
	        Progress progressAfter
	) {
	    if (lessonProgressTracker == null || progressAfter == null) {
	        return;
	    }

	    lessonProgressTracker.addResult(
	        new LessonResultRow(
	            ru,
	            de,
	            beforeSuccess,
	            progressAfter.getSuccessCount(),
	            progressAfter.getMinsToRepeat()
	        )
	    );
	}

}

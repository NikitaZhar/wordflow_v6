package com.wordflow.exercise;

import static com.wordflow.ui.InteractionHandler.*;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import com.wordflow.config.AppDefaults;
import com.wordflow.model.Dictionary;
import com.wordflow.model.Example;
import com.wordflow.model.FlashCard;
import com.wordflow.model.Progress;

public final class ReviewWordsExercise extends ExerciseInteraction {

	private final Dictionary dictionary;
	private final List<FlashCard> cards;
	private final int limit;

	public ReviewWordsExercise(Dictionary dictionary) {
		this.dictionary = Objects.requireNonNull(dictionary, "dictionary must not be null");
		this.limit = getLimitByTime();
		this.cards = getLessonContent();
	}

	@Override
	public void runExercise() {
		if (cards.isEmpty()) {
			displayMessage("\nNo words for review available right now.\n");
			waitForEnter("Press Enter to return ");
			return;
		}
		clearScreen();
		waitForEnter("\n Review past words. Press Enter to begin\n");
		practice();
	}

	/** Отбор карточек: без активных примеров, due, отсортированы по сроку и ограничены по лимиту. */
	private List<FlashCard> getLessonContent() {
		List<FlashCard> cardsForLesson = new ArrayList<>();
		if (limit > 0) {
			List<FlashCard> allCards = dictionary.getAllFlashCards();
			for (FlashCard card : allCards) {
		        Progress progress = card.getProgress();
		        
//		        Обязательно изменить на строгий < после реализации примеров
		        
		        if (progress.getSuccessCount() <= AppDefaults.MAX_SUCCESSCOUNT_WORD && progress.isDue()) {
		            cardsForLesson.add(card);
		        }
		    }
			cardsForLesson.sort(Comparator.comparingInt(card -> card.getProgress().getMinsToRepeat()));

	        if (cardsForLesson.size() > limit) {
	            cardsForLesson = new ArrayList<>(cardsForLesson.subList(0, limit));
	        }
		}
		return cardsForLesson;
	}

	private int getLimitByTime() {
		int hour = LocalTime.now().getHour();
		return switch (hour) {
		case 9, 10, 12, 14, 17 -> 5;
		case 11, 13, 15, 16 -> 8;
		case 8, 18, 19, 20 -> 2;
		default -> 0;
		};
	}

	private void practice() {
		Collections.shuffle(cards);
		Set<FlashCard> errorCards = new HashSet<>();

		for (FlashCard card : cards) {
			Progress progressBefore = new Progress(card.getProgress());

			int successBefore = progressBefore.getSuccessCount();
			boolean correct = reviewCard(card);
			if (!correct) errorCards.add(card);
			card.registerWordProgress(correct);

			Progress progressAfter = card.getProgress();
			recordResult(
					card.getTranslateWord(),
					card.getDeWord(),
					successBefore,
					progressAfter
					);

			//            if(correct && card.getProgress().getSuccessCount() == 6) {
				//            	Example example = card.getExampleByIndex(0);
			//            	displayMessage("\n Word usage example \n");
			//            	displayNoMaskedExample(example);
			//            }

			if(correct) {
				int successCount = card.getProgress().getSuccessCount();
				switch(successCount) {
				case 8, 9 -> {
					displayMessage("\n ====== Word usage example ====== \n");
					Example example = card.getExampleByIndex(0);
					displayExampleWithVisibleKeyword(example);
				}
				case 10, 11, 12 -> {
					displayMessage("\n ====== Try to fill the gap ====== \n");
					Example example = card.getExampleByIndex(0);
					displayTranslateExample(example);
					displayExampleWithHiddenKeyword(example);
					if (example.checkUserAnswer(getUserAnswerWithPrompt())) {
						messageCorrectAnswer();
					} else {
						messageErrorAnswer();
						displayMessage("\n Correct answer \n");
						displayExampleWithVisibleKeyword(example);
					}
				}
				}
			}
		}

		if (!errorCards.isEmpty()) {
			clearScreen();
			waitForEnter("\n\n Repeat words with mistakes. Press Enter to continue ...");
			for (FlashCard card : errorCards) {
				reviewCard(card);
			}
		}

		//        displayMessage("\n Debug. Words availability after Lesson \n");
		//        DateTimeFormatter tf = DateTimeFormatter.ofPattern("HH:mm");
		//        for(FlashCard card : cards) {
		//        	Progress newProgress = card.getProgress();
		//        	int successCount = newProgress.getSuccessCount();
		//        	LocalDateTime lastReviewTime = newProgress.getLastReviewTime();
		//        	LocalDateTime nextReviewTimext = newProgress.getNextRepeatTime();
		//        	int minsToRepeat = newProgress.getMinsToRepeat();
		//        	String lastStr = (lastReviewTime == null) ? "--:--" : lastReviewTime.format(tf);
		//            String nextStr = (nextReviewTimext == null) ? "--:--" : nextReviewTimext.format(tf);
		//            String title = card.getDeWord() + " / " + card.getTranslateWord();
		//            displayMessage(title + " -> " + minsToRepeat + "m | last: " + lastStr + " | next: " + nextStr + " | sc: " + successCount);
		//        }

	}

	private boolean reviewCard(FlashCard card) {
		boolean hadError = false;
		while (true) {
			showQuestion(card);
			String userAnswer = getUserAnswerWithPrompt();
			String correctAnswer = card.getCleanAnswer();

			if (userAnswer.equals(correctAnswer)) {
				messageCorrectAnswer();
				return !hadError;
			} else {
				messageErrorAnswer();
				clearScreen();
				displayFullCard(card);
				clearScreen();
				hadError = true;
			}
		}
	}
}

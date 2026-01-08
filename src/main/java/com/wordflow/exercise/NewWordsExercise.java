package com.wordflow.exercise;

import static com.wordflow.ui.InteractionHandler.*;

import java.time.LocalTime;
import java.util.List;
import java.util.Objects;

import com.wordflow.config.AppDefaults;
import com.wordflow.model.Dictionary;
import com.wordflow.model.Example;
import com.wordflow.model.FlashCard;
import com.wordflow.model.Progress;
import com.wordflow.service.NewWordsMonitoring;

/**
 * Изучение новых слов.
 * Логика:
 * 1) Если много карточек/примеров на повтор — новые слова не выдаются (мягкая пауза).
 * 2) Лимит новых слов зависит от времени суток.
 * 3) Отбираются карточки со статусом "new", выполняется показ и самопроверка.
 * 4) По завершении фиксируется прогресс слов.
 *
 * Зависимости:
 * - Только Dictionary и AppDefaults (для типа урока и базового дневного лимита).
 * - Никакого ActivityMonitoring — можно добавить позже без ломки интерфейса.
 */
public final class NewWordsExercise extends ExerciseInteraction {

//    private static final int MAX_EXAMPLES_TO_REVIEW = 10;

    private final Dictionary dictionary;
    private final List<FlashCard> cards;
    private final NewWordsMonitoring lessonMonitoring;


    public NewWordsExercise(Dictionary dictionary) {
        this.dictionary = Objects.requireNonNull(dictionary, "dictionary must not be null");
        this.lessonMonitoring = new NewWordsMonitoring();
        this.cards = getLessonContent();
    }

    @Override
    public void runExercise() {
    	if (cards.isEmpty()) {
            displayMessage("\nNo new words available right now.\n");
            waitForEnter("Press Enter to return ");
            return;
        }
    	clearScreen();
        waitForEnter("\nLearn new words. Press Enter to begin\n");
        practice();
    }
    
    private void practice() {
    	displayNewItems();    // Надо придумать более понятное имя
    	clearScreen();
    	waitForEnter("\nReview new words. Press Enter to begin\n");
    	reviewCards();
    	applyProgress();
    }

    private List<FlashCard> getLessonContent() {
        List<FlashCard> allCards = dictionary.getAllFlashCards();
        
        long numberDueCards = dictionary.getNumberDueCards();

        long numberDueExamples = allCards.stream()
                .filter(FlashCard::hasActiveExample)
                .filter(card -> card.getExamples().stream()
                        .filter(Example::isActive)
                        .map(Example::getProgress)
                        .filter(Objects::nonNull)
                        .anyMatch(Progress::isDue))
                .count();
        
//	Это условие должно использоваться для ограничения новых слов, если есть много слов для повторения
//        int sessionLimit = (numberDueCards >= MAX_WORDS_TO_REVIEW || numberDueExamples >= MAX_EXAMPLES_TO_REVIEW)
//                ? 0
//                : getLimitByTime();
        
        int remainingToday = lessonMonitoring.getRemainingNewWordsForToday();
        int sessionLimit = (numberDueCards >= AppDefaults.MAX_DUE_WORDS_TO_ADD_NEW_WORDS || remainingToday <= 0)
                ? 0
                : Math.min(getLimitByTime(), remainingToday);
        
        return allCards.stream()
                .filter(card -> card.getProgress() != null && card.getProgress().isNew())
                .limit(Math.max(0, sessionLimit))
                .toList();
    }

    private int getLimitByTime() {
        int hour = LocalTime.now().getHour();
        return switch (hour) {
            case 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19 -> 1;
            default -> 0;
        };
    }

    private void reviewCards() {
        for (FlashCard card : cards) {
            while (true) {
                showQuestion(card);
                String userAnswer = getUserAnswerWithPrompt();
                String correctAnswer = card.getCleanAnswer();

                if (userAnswer.equals(correctAnswer)) {
                    messageCorrectAnswer();
                    break;
                } else {
                    messageErrorAnswer();
                    clearScreen();
                    displayFullCard(card);
                    clearScreen();
                }
            }
        }
    }

    private void displayNewItems() {
        for (FlashCard card : cards) {
            displayFullCard(card);
        }
    }

    private void applyProgress() {
    	int learned = 0;
        for (FlashCard card : cards) {
        	Progress progressBefore = card.getProgress();
        	int successBefore = progressBefore.getSuccessCount();
            card.registerWordProgress(true);
            learned++;
            recordResult(
                    card.getTranslateWord(),   // RU
                    card.getDeWord(),          // DE
                    successBefore,
                    progressBefore
                );
        }
        lessonMonitoring.addLearnedNewWords(learned);
    }

}

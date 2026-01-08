package com.wordflow.exercise;

import static com.wordflow.ui.InteractionHandler.*;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import com.wordflow.model.Dictionary;
import com.wordflow.model.Example;
import com.wordflow.model.FlashCard;
import com.wordflow.model.Progress;
import com.wordflow.ui.AnsiColor;

public final class NewExamplesExercise extends ExerciseInteraction {

    private static final int MAX_DUE_EXAMPLES = 10;

    private final Dictionary dictionary;
    private final List<FlashCard> cards;

    public NewExamplesExercise(Dictionary dictionary) {
        this.dictionary = Objects.requireNonNull(dictionary, "dictionary must not be null");
        this.cards = getLessonContent();
    }

    @Override
    public void runExercise() {
        if (cards.isEmpty()) {
            displayMessage("\nNo new examples available right now.\n");
            waitForEnter("Press Enter to return ");
            return;
        }
        clearScreen();
        waitForEnter("\nLearn new examples. Press Enter to begin\n");
        practice();
    }

    private void practice() {
        displayItemsToLearn();
        clearScreen();
        waitForEnter("\nReview new examples. Press Enter to begin\n");
        reviewCards();
        applyProgress();
    }

    private List<FlashCard> getLessonContent() {
        List<FlashCard> allCards = dictionary.getAllFlashCards();

        
        long numberDueExamples = allCards.stream()
                .filter(FlashCard::hasActiveExample)
                .flatMap(card -> card.getExamples().stream())
                .filter(Example::isActive)
                .map(Example::getProgress)
                .filter(Objects::nonNull)
                .filter(Progress::isDue)
                .count();

        int sessionLimit = (numberDueExamples >= MAX_DUE_EXAMPLES)
                ? 0
                : getLimitByTime();

        if (sessionLimit <= 0) {
            return List.of();
        }

        List<FlashCard> selectedCards = allCards.stream()
                .filter(FlashCard::hasActiveExample)
                .filter(card -> card.getExamples().stream()
                        .filter(Example::isActive)
                        .map(Example::getProgress)
                        .filter(Objects::nonNull)
                        .anyMatch(Progress::isNew))
                .toList();

        if (selectedCards.isEmpty()) {
            return List.of();
        }

        List<FlashCard> shuffled = new ArrayList<>(selectedCards);
        Collections.shuffle(shuffled);

        return shuffled.stream()
                .limit(sessionLimit)
                .toList();
    }

    private int getLimitByTime() {
        int hour = LocalTime.now().getHour();
        return switch (hour) {
            case 10, 11, 13, 14 -> 1;
            case 8, 9, 12, 15, 16, 17, 18, 19 -> 1;
            default -> 0;
        };
    }

    private void reviewCards() {
        for (FlashCard card : cards) {
            Example example = card.getActiveExample();
            while (true) {
                displayTranslateExample(example);
                displayExampleWithHiddenKeyword(example);

                String userAnswer = getUserAnswerWithPrompt();
                boolean isCorrect = example.checkUserAnswer(userAnswer);

                if (isCorrect) {
                    messageCorrectAnswer();
                    break;
                } else {
                    messageErrorAnswer();
                    clearScreen();
                    displayExampleWithVisibleKeyword(example);
                    clearScreen();
                }
            }
        }
    }

    private void displayItemsToLearn() {
        for (FlashCard card : cards) {
        	displayExampleWithVisibleKeyword(card.getActiveExample());
        }
    }

    private void applyProgress() {
        for (FlashCard card : cards) {
            card.getActiveExample().registerExampleProgress(true);
        }
    }
}

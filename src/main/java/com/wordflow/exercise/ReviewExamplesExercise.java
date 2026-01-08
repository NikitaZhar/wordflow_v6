package com.wordflow.exercise;

import static com.wordflow.ui.InteractionHandler.*;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import com.wordflow.config.AppDefaults;
import com.wordflow.model.Dictionary;
import com.wordflow.model.Example;
import com.wordflow.model.FlashCard;
import com.wordflow.model.Progress;

public final class ReviewExamplesExercise extends ExerciseInteraction {

    private final Dictionary dictionary;
    private final List<FlashCard> cardsToReview;

    public ReviewExamplesExercise(Dictionary dictionary) {
        this.dictionary = Objects.requireNonNull(dictionary, "dictionary must not be null");
        this.cardsToReview = getLessonContent();
    }

    @Override
    public void runExercise() {
        if (cardsToReview.isEmpty()) {
            displayMessage("\nNo examples to review available right now.\n");
            waitForEnter("Press Enter to return ");
            return;
        }

        Collections.shuffle(cardsToReview);
        clearScreen();
        waitForEnter("\nReview past examples. Press Enter to begin\n");

        practice();
        promoteExamples();
    }

    // --------------------------------------------------------
    // Main practice loop
    // --------------------------------------------------------

    private void practice() {
        List<Example> mistakes = new ArrayList<>();

        for (FlashCard card : cardsToReview) {
            Example example = card.getActiveExample();

            boolean correctFirstTry = reviewItem(example);
            example.registerExampleProgress(correctFirstTry);

            if (!correctFirstTry) {
                mistakes.add(example);
            }
        }

        if (!mistakes.isEmpty()) {
            repeatMistakes(mistakes);
        }
    }

    private void repeatMistakes(List<Example> mistakes) {
        clearScreen();
        waitForEnter("\nRepeat mistakes. Press Enter to continue...\n");

        for (Example example : mistakes) {
            reviewItem(example);
        }
    }

    // --------------------------------------------------------
    // Single example interaction
    // --------------------------------------------------------

    private boolean reviewItem(Example example) {
        boolean noErrors = true;

        while (true) {
            displayTranslateExample(example);
            displayExampleWithHiddenKeyword(example);

            if (example.checkUserAnswer(getUserAnswerWithPrompt())) {
                messageCorrectAnswer();
                return noErrors;
            }

            // была ошибка
            noErrors = false;
            messageErrorAnswer();

            clearScreen();
            displayExampleWithVisibleKeyword(example);
            clearScreen();
        }
    }

    // --------------------------------------------------------
    // Content selection
    // --------------------------------------------------------

    private List<FlashCard> getLessonContent() {
        int limit = getLimit();
        if (limit <= 0) return List.of();

        return dictionary.getAllFlashCards().stream()
                .filter(FlashCard::hasActiveExample)
                .filter(card -> {
                    Progress p = card.getActiveExample().getProgress();
                    return p != null && p.isDue();
                })
                .sorted(Comparator.comparingInt(
                        c -> c.getActiveExample().getProgress().getSuccessCount()
                ))
                .limit(limit)
                .toList();
    }

    private int getLimit() {
        return switch (LocalTime.now().getHour()) {
            case 9, 11, 13, 15, 17 -> 3;
            case 8, 10, 12, 14, 16, 18, 19 -> 2;
            default -> 0;
        };
    }

    // --------------------------------------------------------
    // Example promotion logic
    // --------------------------------------------------------

    private void promoteExamples() {
        for (FlashCard card : cardsToReview) {
            Example active = card.getActiveExample();
            Progress p = active.getProgress();
            if (p == null) continue;

            if (p.getMinsToRepeat() <= AppDefaults.THRESHOLD_FOR_NEXT_EXAMPLE) {
                continue;
            }

            List<Example> examples = card.getExamples();
            int index = card.getActiveExampleIndex();

            if (index < examples.size() - 1) {
                examples.get(index).setActive(false);
                examples.get(index + 1).setActive(true);
            } else {
                examples.get(index).setActive(false);
                waitForEnter("\nPassed last example: "
                        + active.getExampleWithVisibleKeyword()
                        + "\nPress Enter to continue...");
            }
        }
    }
}

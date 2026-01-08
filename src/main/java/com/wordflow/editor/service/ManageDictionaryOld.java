package com.wordflow.editor.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.wordflow.model.Dictionary;
import com.wordflow.model.FlashCard;
import com.wordflow.model.Progress;
import com.wordflow.ui.AnsiColor;
import com.wordflow.ui.InteractionHandler;

public class ManageDictionaryOld {
    private Dictionary dictionary;

    public ManageDictionaryOld(Dictionary dictionary) {
        this.dictionary = dictionary;
    }

    public void addWordsToDictionary() {
//        List<FlashCard> newCards = dictionary.addNewWordsToDictionary();
        List<FlashCard> cardsToAdd = new ArrayList<>();
        List<FlashCard> existingCards = dictionary.getSnapshotCopy();

//        for (FlashCard newCard : newCards) {
//            Optional<FlashCard> existingCardOpt = existingCards.stream()
//            		.filter(card -> card.getCleanAnswer().equalsIgnoreCase(newCard.getCleanAnswer()))
//                    .findFirst();
//
//            if (existingCardOpt.isPresent()) {
//                String prompt = "\nWord '" + newCard.getDeWord() + "' already exists in the dictionary.\n"
//                        + "RU (existing): " + existingCardOpt.get().getTranslateWord() + "\n"
//                        + "RU (new): " + newCard.getTranslateWord() + "\n"
//                        + "Is this a duplicate and should be skipped?";
//                boolean isDuplicate = InteractionHandler.getYesNoUserInputConsole(prompt);
//                if (isDuplicate) {
//                    continue;
//                }
//            }
//            newCard.setId(UUID.randomUUID().toString());
//            newCard.setProgress(new Progress(0));
//            cardsToAdd.add(newCard);
//        }

        if (!cardsToAdd.isEmpty()) {
            existingCards.addAll(cardsToAdd);
            dictionary.saveDictionary();
            InteractionHandler.waitForEnter("\n " + AnsiColor.GREEN + " ✔ " + AnsiColor.RESET+
                    " Successfully imported " + cardsToAdd.size() + " new cards. Press Enter to continue ... ");
        } else {
            InteractionHandler.waitForEnter("\n " + AnsiColor.RED + " ✘ " + AnsiColor.RESET +
                    "️ No new cards were added. Press Enter to continue ... ");
        }
    }
}
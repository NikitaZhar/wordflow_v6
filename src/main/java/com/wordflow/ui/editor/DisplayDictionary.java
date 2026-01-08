package com.wordflow.ui.editor;

import java.util.List;

import com.wordflow.config.AppDefaults;
import com.wordflow.model.FlashCard;
import com.wordflow.ui.InteractionHandler;

public class DisplayDictionary {

    private static final String HEADER_FORMAT = "    %-4s   %-50s      %-55s      %-20s%n";
    private static final int TOTAL_WIDTH = 120;

    public void showDictionary(List<FlashCard> allCards, int pageNumber) {
        int startIndex = (pageNumber - 1) * AppDefaults.PAGE_SIZE;
        int endIndex = Math.min(startIndex + AppDefaults.PAGE_SIZE, allCards.size());
        
        if (startIndex < endIndex) {
            List<FlashCard> cardsOnPage = allCards.subList(startIndex, endIndex);
            displayPageHeader();
            displayCards(cardsOnPage, startIndex);
        } else {
            InteractionHandler.displayMessage("Нет карточек для отображения на этой странице.");
        }
    }

    private void displayPageHeader() {
        StringBuilder header = new StringBuilder();
        header.append(String.format(HEADER_FORMAT, "#", "DE Word", "RU Translation", "Status"));
        header.append("    ").append("-".repeat(TOTAL_WIDTH)).append("\n");
        InteractionHandler.displayMessage(header.toString());
    }

    private void displayCards(List<FlashCard> cards, int offsetIndex) {
        StringBuilder listOfFlashCards = new StringBuilder();
        for (int i = 0; i < cards.size(); i++) {
            FlashCard card = cards.get(i);
            String status = getCardStatus(card);
            
            listOfFlashCards.append(String.format(
                HEADER_FORMAT,
                offsetIndex + i + 1,
                card.getDeWord(),
                card.getTranslateWord(),
                status
            ));
        }
        InteractionHandler.displayMessage(listOfFlashCards.toString());
    }

    private String getCardStatus(FlashCard card) {
        if (card.hasActiveExample()) {
            return "Complete";
        }
        
        if (card.getProgress().isNew()) {
            return "Ready to learn";
        }
        
        if (card.getProgress().isDue()) {
            return "Ready to review";
        }
        
        return "Not ready to review";
    }
}
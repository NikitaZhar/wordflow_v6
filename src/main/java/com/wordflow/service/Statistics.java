package com.wordflow.service;

import java.util.*;
import com.wordflow.model.Dictionary;
import com.wordflow.model.FlashCard;
import com.wordflow.ui.InteractionHandler;

public class Statistics {
	private long wordsToLearn;
	private long wordsToReview;
	private long wordsNotReady;
	
	public Statistics(Dictionary dictionary) {
		List<FlashCard> allCards = dictionary.getSnapshotCopy();
		long numberAllCards = allCards.size();
		this.wordsToLearn = dictionary.getNumberNewCards();
		this.wordsToReview = dictionary.getNumberDueCards();
		this.wordsNotReady = numberAllCards - wordsToLearn - wordsToReview;
	}
	
    public void displayStatistics() {
    	InteractionHandler.clearScreen();
        InteractionHandler.displayMessage("\n *** Words Status ***\n");
        InteractionHandler.displayMessage(
                String.format(
                        " Words : | %d to learn | %d to review | %d not ready",
                        wordsToLearn,
                        wordsToReview,
                        wordsNotReady
                )
        );
        InteractionHandler.waitForEnter("\n Press Enter to continue...");
    }
}

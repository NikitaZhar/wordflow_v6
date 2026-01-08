package com.wordflow.editor.service;

import java.util.List;

import com.wordflow.config.AppDefaults;
import com.wordflow.model.Dictionary;
import com.wordflow.model.FlashCard;
import com.wordflow.repository.DictionaryRepository;
import com.wordflow.ui.AnsiColor;
import com.wordflow.ui.InteractionHandler;
import com.wordflow.ui.editor.DisplayDictionary;

public class ViewDictionary {
	private DisplayDictionary displayDictionary;
	private Dictionary dictionary;
	private List<FlashCard> flashCards;
	private DictionaryRepository repository;
	
	public ViewDictionary(Dictionary dictionary) {
		this.displayDictionary = new DisplayDictionary();
		this.dictionary = dictionary;
		this.flashCards = dictionary.getSnapshotCopy();
	}
	
	public void runCardView() {
	    int currentPage = 1;
	    boolean isRunning = true;

	    while (isRunning) {
	        InteractionHandler.clearScreen();
	        displayDictionary.showDictionary(flashCards, currentPage);

	        displayNavigationMenu();

	        String choice = InteractionHandler.getStringInput(
	        		"\n" + AnsiColor.BRIGHT_BLACK + 
	        		"  Press Enter to continue" + AnsiColor.RESET + 
	        		"\n  > ");
	        switch (choice.toUpperCase()) {
	            case "N":
	                currentPage = navigateNextPage(currentPage, flashCards.size());
	                break;
	            case "P":
	                currentPage = navigatePreviousPage(currentPage);
	                break;
	            case "V":
	            	new EditDictionary(dictionary).runCardEditor();
	                break;
	            case "0":
	                isRunning = false;
	                break;
	            default:
	                InteractionHandler.displayMessage("Wrong selection. Please repeat");
	                InteractionHandler.waitForEnter("Press Enter to continue ");
	                break;
	        }
	    }
	}
	
	private void displayNavigationMenu() {
	    InteractionHandler.displayMessage("\n");
	    InteractionHandler.displayMessage(" [N] Next Page");
	    InteractionHandler.displayMessage(" [P] Previous Page");
	    InteractionHandler.displayMessage(" [V] View Card");
	    InteractionHandler.displayMessage("");
	    InteractionHandler.displayMessage(" [0] Exit");
	}
	
	private int navigateNextPage(int currentPage, int totalCards) {
		if (currentPage * AppDefaults.PAGE_SIZE < totalCards) {
			return currentPage + 1;
		} else {
			InteractionHandler.displayMessage("\n Last Page");
			return currentPage;
		}
	}

	private int navigatePreviousPage(int currentPage) {
		if (currentPage > 1) {
			return currentPage - 1;
		} else {
			InteractionHandler.displayMessage("\\n First Page");
			return currentPage;
		}
	}
}

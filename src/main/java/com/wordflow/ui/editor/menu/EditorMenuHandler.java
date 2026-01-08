package com.wordflow.ui.editor.menu;

import com.wordflow.editor.service.Editor;
import com.wordflow.model.Dictionary;
import com.wordflow.repository.DictionaryRepository;
import com.wordflow.ui.InteractionHandler;

public class EditorMenuHandler {
	private DictionaryRepository repository;
	private Dictionary dictionary;
	
	public EditorMenuHandler(Dictionary dictionary) {
		this.dictionary = dictionary;
	}
	
	public boolean handleViewMenu(int choice) {
		switch (choice) {
		case 1 -> {
//			View list of cards
			InteractionHandler.clearScreen();
			new Editor(dictionary).reviewFlashCards();
			return true;
		}
		case 2 -> {
//			Search card
			InteractionHandler.clearScreen();
			new Editor(dictionary).searchFlashCard();
			return true;
		}
		case 3 -> {
//			Add new cards
			new Editor(dictionary).addNewFlashCards();
			InteractionHandler.clearScreen();
			return true;
		}
		case 0 -> {
			return false;
		}
		default -> {
			System.out.println("Invalid selection. Try again.");
			InteractionHandler.waitForEnter("Press Enter to continue");
			return true;
		}
		}
	}
}

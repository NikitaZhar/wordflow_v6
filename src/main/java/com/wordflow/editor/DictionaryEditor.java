package com.wordflow.editor;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.wordflow.model.Dictionary;
import com.wordflow.model.Example;
import com.wordflow.model.FlashCard;
import com.wordflow.ui.AnsiColor;
import com.wordflow.ui.InteractionHandler;

public class DictionaryEditor {

	private final Dictionary dictionary;
	private static final ObjectMapper MAPPER = new ObjectMapper()
			.registerModule(new JavaTimeModule())
			.configure(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);


	public DictionaryEditor(Dictionary dictionary) {
		this.dictionary = dictionary;
	}

	public void displayMenu() {
		boolean running = true;
		while (running) {
			InteractionHandler.clearScreen();
			String menu = """


					   Dictionary Management

					[1] Add new cards
					[2] Move card to Dictionary Top
					
					[0] Exit
					""";

			InteractionHandler.displayMessage(menu);
			int choice = InteractionHandler.getIntInputConsole(
					AnsiColor.BRIGHT_BLACK +
					"  Please choose an option\n" +
					AnsiColor.RESET +
					"  > ");

			switch (choice) {
			case 4 -> editExamplesForCard();
			case 3 -> editWord();
			case 2 -> moveToTop();
			case 1 -> addNewCards();
			case 0 -> running = false;
			default -> InteractionHandler.displayMessage("Invalid option. Try again.");
			}
		}
	}

	private void moveToTop() {
	    String wordToMove = InteractionHandler.getStringInput(
	            "\n Enter German word (or part of it) to search: "
	    );
	    List<FlashCard> cardsToMove = dictionary.findCardsByPart(wordToMove);
	    if (cardsToMove.isEmpty()) {
	        InteractionHandler.displayMessage("\n Nothing found.\n");
	        return;
	    }
	    InteractionHandler.displayMessage("\n ────────────────────────────────");
	    InteractionHandler.displayMessage("\n Cards found: " + cardsToMove.size() + "\n");

	    for (int i = 0; i < cardsToMove.size(); i++) {
	        FlashCard card = cardsToMove.get(i);

	        InteractionHandler.displayMessage(" [" + (i + 1) + "] " + "DE : " + card.getDeWord());
	        InteractionHandler.displayMessage("     RU : " + card.getTranslateWord() + "\n");
	    }

	    InteractionHandler.displayMessage(" ────────────────────────────────\n");

	    int choice = InteractionHandler.getIntInputConsole(
	            " Enter card number to move (0 — cancel): "
	    );
	    if (choice == 0) return;
	    if (choice < 1 || choice > cardsToMove.size()) return;

	    FlashCard selectedCard = cardsToMove.get(choice - 1);

	    boolean confirm = InteractionHandler.getYesNoUserInputConsole(
	            "\n Move \"" + selectedCard.getDeWord() + "\" to top? [y/n]: "
	    );
	    if (!confirm) return;

	    selectedCard.initProgress();

	    List<Example> examples = selectedCard.getExamples();
	    if (examples != null) {
	        for (Example example : examples) {
	            example.setId();
	            example.initExampleProgress();
	        }
	    }
	    dictionary.moveCardToTop(selectedCard);
	    dictionary.saveDictionary();
	    InteractionHandler.displayMessage("\n ✅ Done. Card moved to top.\n");
	}

	
	private void editWord() {
		
	}

	private void editExamplesForCard() {

	}

	private void addNewCards() {
		String file = InteractionHandler.getAnyStringInput(" Path to JSON file with card(s): ").trim();
		Path src = Path.of(file.isEmpty() ? "new_words.json" : file);

		//	    Код для чтения JSON файла дублируется с методом в DictionaryRepository. Надо подумать как оптимизировать
		if (!Files.exists(src)) {
			InteractionHandler.displayMessage("File not found : " + src + "\n");
			return;
		}

		List<FlashCard> newFlashCards;
		try {
			newFlashCards = MAPPER.readValue(
					src.toFile(),
					MAPPER.getTypeFactory().constructCollectionType(List.class, FlashCard.class)
					);
		} catch (Exception e) {
			InteractionHandler.displayMessage("Error: " + e.getMessage() + "\n");
			return;
		}

		int added = 0;
		int replaced = 0;
		int skipped = 0;

		for (FlashCard newCard : newFlashCards) {
			newCard.setId(UUID.randomUUID().toString());
			newCard.setDeWord(checkDashes(newCard.getDeWord()));
			if (newCard.getDeWord() == null || newCard.getDeWord().trim().isEmpty()) {
				skipped++;
				continue;
			}
			newCard.initProgress();
			List<Example> examples = newCard.getExamples();
			if (examples != null) {
				for (Example example : examples) {
					example.setId();
					example.initExampleProgress();
				}
			}
			Optional<FlashCard> dupOpt = dictionary.findDuplicateCard(newCard);
			if (dupOpt.isEmpty()) {
				dictionary.addCardAtBeginning(newCard);
				added++;
				continue;
			}
			FlashCard dup = dupOpt.get();
			InteractionHandler.displayMessage("\n [1] Existing : ");
			InteractionHandler.displayMessage(
					"    de: " + dup.getDeWord() +
					"\n    ru: " + dup.getTranslateWord()
					);
			InteractionHandler.displayMessage("\n [2] New : ");
			InteractionHandler.displayMessage(
					"    de: " + newCard.getDeWord() +
					"\n    ru: " + newCard.getTranslateWord() + "\n"
					);
			String choice = InteractionHandler.getStringInput(" [1] existing, [2] new, [0] skip: ").trim();
			if ("2".equals(choice)) {
				if(dictionary.deleteCard(newCard)) {
					dictionary.addCardAtBeginning(newCard);
					replaced++;
				}
				else skipped++;
			} else {
				skipped++;
			}
		}
		dictionary.saveDictionary();
		InteractionHandler.displayMessage(
				"\n" + AnsiColor.GREEN + " ✔ " + AnsiColor.RESET +
				" Imported FlashCards : " + (added + replaced) +
				" (added: " + added + ", replaced: " + replaced + ", skipped: " + skipped + ")\n"
				);
		InteractionHandler.waitForEnter("\n Press Enter to continue ...");
	}

	private String checkDashes(String text) {
		if (text == null) return null;
		return text
				.replace('\u2010', '-') // HYPHEN
				.replace('\u2011', '-') // NON-BREAKING HYPHEN
				.replace('\u2012', '-') // FIGURE DASH
				.replace('\u2013', '-') // EN DASH
				.replace('\u2014', '-') // EM DASH
				.replace('\u2212', '-'); // MINUS SIGN
	}

}

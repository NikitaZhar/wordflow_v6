package com.wordflow.editor.service;

import java.util.ArrayList;
import java.util.List;

import com.wordflow.model.Dictionary;
import com.wordflow.model.Example;
import com.wordflow.model.FlashCard;
import com.wordflow.ui.AnsiColor;
import com.wordflow.ui.InteractionHandler;

public class EditDictionary {
	private Dictionary dictionary;
//	private DictionaryRepository repository;

	public EditDictionary(Dictionary doctionary) {
		this.dictionary = doctionary;
	}

	public void runCardEditor() {
		
		List<FlashCard> foundCards = findCardsToView();
		if (foundCards.isEmpty()) {
			InteractionHandler.displayMessage("\n No cards found");
			return;
		}

		FlashCard cardToView = selectCardToView(foundCards);
		if (cardToView != null) {
			displayFullCard(cardToView);
			handleEditMenu(cardToView);
		}
	}

	private List<FlashCard> findCardsToView() {
		String word = InteractionHandler.getStringInput("\n Enter word to view : ");
		if (word == null || word.trim().isEmpty()) {
			return List.of();
		}
		return dictionary.findFlashCardByWord(word.trim());
	}

	private FlashCard selectCardToView(List<FlashCard> cards) {
		if (cards.size() == 1) {
			return cards.get(0);
		}

		int deLength = 0;
		int ruLength = 0;

		InteractionHandler.displayMessage("\n There are a few Cards \n");
		for (FlashCard card : cards) {
			deLength = Math.max(deLength, card.getDeWord().length());
			ruLength = Math.max(ruLength, card.getTranslateWord().length());
		}

		String headerFormat = "%3s. %-" + deLength + "s   %-" + ruLength + "s%n";
		InteractionHandler.displayMessage(String.format(headerFormat, "#", "DE Word", "RU Translation"));
		InteractionHandler.displayMessage("------------------------------------------");

		for (int index = 0; index < cards.size(); index++) {
			String format = "%3d. %-" + deLength + "s   %-" + ruLength + "s%n";
			InteractionHandler.displayMessage(String.format(format, index + 1,
					cards.get(index).getDeWord(),
					cards.get(index).getTranslateWord()
					));
		}

		int choice;
		while (true) {
			choice = InteractionHandler.getIntInputConsole("\n Select word # : ");
			if (choice >= 1 && choice <= cards.size()) {
				break;
			}
			InteractionHandler.waitForEnter("\n Wrong number. Press Enter to try again ");
		}

		return cards.get(choice - 1);
	}

	private void displayFullCard(FlashCard card) {
		InteractionHandler.clearScreen();
		InteractionHandler.displayMessage("\n");
		String output = String.format(
				AnsiColor.GREEN + " RU : " + AnsiColor.RESET + "%s \n" +
						AnsiColor.WHITE + " DE : " + AnsiColor.RESET + "%s \n",
						card.getTranslateWord(),
						card.getDeWord()
				);
		InteractionHandler.displayMessage(output);

		if (!card.getExamples().isEmpty()) {
			InteractionHandler.displayMessage("\n");
			for (Example example : card.getExamples()) {

				output = String.format(
						AnsiColor.GREEN + " RU : " + AnsiColor.RESET + "%s \n" +
								AnsiColor.WHITE + " DE : " + AnsiColor.RESET + "%s \n",
								example.getTranslateExample(),
								example.getDeExample()
						);
				InteractionHandler.displayMessage(output);
			}
		}
	}
	
	private void handleEditMenu(FlashCard card) {
        InteractionHandler.displayMessage("\n");
        InteractionHandler.displayMessage(" [E] Edit Card");
        InteractionHandler.displayMessage(" [S] Save Card");
        InteractionHandler.displayMessage(" [R] Replace Card");
        InteractionHandler.displayMessage(" [D] Delete Card");
        InteractionHandler.displayMessage("");
        InteractionHandler.displayMessage(" [0] Exit");

        String choice = InteractionHandler.getStringInput(
        		"\n" + AnsiColor.BRIGHT_BLACK + 
        		"  Press Enter to continue" + AnsiColor.RESET + 
        		"\n  > ");
        switch (choice.toUpperCase()) {
            case "E":
                editCard(card);
                break;
            case "S":
//            	dictionary.saveCard(card);
            	break;
            case "R":
//            	dictionary.replaceCard(card);
            	break;
            case "D":
                deleteCard(card);
                break;
            case "0":
                // Возврат
                break;
            default:
                InteractionHandler.displayMessage("Wrong selection. Please repeat");
                InteractionHandler.waitForEnter("Press Enter to continue ");
                break;
        }
    }
	
	private void editCard(FlashCard card) {
        String oldDeWord = card.getDeWord();
        String oldRuWord = card.getTranslateWord();
        List<Example> oldExamples = new ArrayList<>(card.getExamples());

        String newDeWord = InteractionHandler.getAnyStringInput("\n Old DE : " + oldDeWord + "\n New DE :");
        if (!newDeWord.isEmpty()) card.setDeWord(newDeWord);

        String newRuWord = InteractionHandler.getAnyStringInput("\n Old RU : " + oldRuWord + "\n New DE :\n");
        if (!newRuWord.isEmpty()) card.setTranslateWord(newRuWord);

        editExamples(card, oldExamples);

        InteractionHandler.displayMessage("\n     * * * Changes * * *");
        displayChange(" DE : ", oldDeWord, card.getDeWord());
        displayChange(" RU : ", oldRuWord, card.getTranslateWord());
        displayExamplesChange(oldExamples, card.getExamples());

        String confirmation = InteractionHandler.getStringInput("\n To confirm changes? (y/n) : ");
        if (confirmation.equalsIgnoreCase("y")) {
            dictionary.saveDictionary();
            InteractionHandler.waitForEnter("\n Changes save. Press Enter to continue ...");
        } else {
            InteractionHandler.waitForEnter("\n Changes canceled. Press Enter to continue ... ");
        }
    }
    
	private void editExamples(FlashCard card, List<Example> oldExamples) {
        List<Example> newExamples = new ArrayList<>();

        for (int i = 0; i < oldExamples.size(); i++) {
            Example oldExample = oldExamples.get(i);
            String oldDeEx = oldExample.getDeExample();
            String newDeEx = InteractionHandler.getAnyStringInput("\n Old DE : " + oldDeEx + "\n New DE :");
            if (newDeEx.isEmpty()) {
                newDeEx = oldDeEx;
            }

            String oldRuEx = oldExample.getTranslateExample();
            String newRuEx = InteractionHandler.getAnyStringInput("\n Old RU : " + oldRuEx + "\n New RU :");
            if (newRuEx.isEmpty()) {
                newRuEx = oldRuEx;
            }

            Example editedExample = new Example();
            editedExample.setId(oldExample.getId());
            editedExample.setDeExample(newDeEx);
            editedExample.setTranslateExample(newRuEx);
            
         // копируем grammarTag безопасно
            List<String> srcTags = oldExample.getGrammarTag();
            editedExample.setGrammarTag(
                srcTags == null ? new ArrayList<>() : new ArrayList<>(srcTags)
            );

            // копируем collocations безопасно
            List<String> srcCollocs = oldExample.getCollocations();
            editedExample.setCollocations(
                srcCollocs == null ? new ArrayList<>() : new ArrayList<>(srcCollocs)
            );
            
            editedExample.setExampleProgress(oldExample.getProgress());
            editedExample.setActive(oldExample.isActive());
            
            newExamples.add(editedExample);
        }
        card.setExamples(newExamples);
    }
    
    private void displayChange(String field, String oldValue, String newValue) {
        if (!oldValue.equals(newValue)) {
            InteractionHandler.displayMessage(field + " " + oldValue + " -> " + newValue);
        }
    }
    
    private void displayExamplesChange(List<Example> oldExamples, List<Example> newExamples) {
        if (oldExamples.equals(newExamples)) {
            return;
        }

        for (int i = 0; i < newExamples.size(); i++) {
            Example oldEx = oldExamples.get(i);
            Example newEx = newExamples.get(i);

            String oldDe = oldEx.getDeExample() != null ? oldEx.getDeExample() : "";
            String newDe = newEx.getDeExample() != null ? newEx.getDeExample() : "";

            String oldRu = oldEx.getTranslateExample() != null ? oldEx.getTranslateExample() : "";
            String newRu = newEx.getTranslateExample() != null ? newEx.getTranslateExample() : "";

            if (!oldDe.equals(newDe) || !oldRu.equals(newRu)) {
                InteractionHandler.displayMessage("  Old DE : " + oldDe + " -> New DE : " + newDe);
                InteractionHandler.displayMessage("  Old RU : " + oldRu + " -> New RU : " + newRu);
            }
        }
    }

    private void deleteCard(FlashCard card) {
        InteractionHandler.displayMessage("Функция удаления пока не реализована.");
        // Здесь будет логика удаления
    }

}

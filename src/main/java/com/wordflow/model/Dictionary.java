package com.wordflow.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

import com.wordflow.config.AppDefaults;
import com.wordflow.repository.DictionaryRepository;

public class Dictionary {
	private final DictionaryRepository repository;
	private List<FlashCard> flashCards;
	private List<FlashCard> snapShot;

	public Dictionary(DictionaryRepository repository) {
		this.repository = repository;
		this.snapShot = repository.fetchDictionarySnapshot();  // Пока не ясно для чего нужно
		this.flashCards = repository.fetchAllFlashCards();
	}

	/** Get Immutable snapshot of the current dictionary */
	public List<FlashCard> getSnapshotCopy() {
		return snapShot;
	}

	/** Get Mutable list of the FlashCards */
	public List<FlashCard> getAllFlashCards() {
		return flashCards;
	}

	/** Save all FlashCards to disk */
	public void saveDictionary() {
		repository.storeAllCards(flashCards);
	}

	/** Add card at the beginning */	
	public void addCardAtBeginning(FlashCard card) {
		Objects.requireNonNull(card, "card");
		flashCards.add(0, card);
	}

	/** Add card at the end */	
	public void addCardAtEnd(FlashCard card) {
		Objects.requireNonNull(card, "card");
		flashCards.add(card);
	}

	/** Find duplicated card
	 * Метод возвращает:
	 * Optional<FlashCard> — найденную в словаре карточку-дубликат, которая уже есть в словаре
	 * 
	 * Варианты результата
	 * 
	 * Optional.empty() → дубликата нет
	 * Optional.of(existingCard) → найден дубликат в словаре
	 * */	
	public Optional<FlashCard> findDuplicateCard(FlashCard card) {
		Objects.requireNonNull(card, "card");
		Objects.requireNonNull(card.getDeWord(), "card.deWord");
		String deWordToFind = normalizeDeWord(card.getDeWord());
		for (FlashCard existing : flashCards) {
			String existingDeWord = existing.getDeWord();
			if (existingDeWord != null && normalizeDeWord(existingDeWord).equals(deWordToFind)) {
				return Optional.of(existing);
			}
		}
		return Optional.empty();
	}

	/** Find card by part of DE word */	
	public List<FlashCard> findCardsByPart(String deWord) {
		Objects.requireNonNull(deWord, "dePart");
		String part = normalizeDeWord(deWord);
		if (part.isEmpty()) return List.of();

		List<FlashCard> result = new ArrayList<>();
		for (FlashCard existing : flashCards) {
			String existingDeWord = existing.getDeWord();
			if (existingDeWord == null) continue;

			String normalizedExisting = normalizeDeWord(existingDeWord);
			if (normalizedExisting.contains(part)) {
				result.add(existing);
			}
		}
		return result;
	}

	/** Trim spaces around Word and convert to lowercase */	
	private String normalizeDeWord(String deWord) {
		return deWord == null ? "" : deWord.trim().toLowerCase(Locale.ROOT);
	}

	/** Delete card */	
	public boolean deleteCard(FlashCard card) {
		Optional<FlashCard> duplicate = findDuplicateCard(card);
		if (duplicate.isEmpty()) return false;
		flashCards.remove(duplicate.get());
		return true;
	}

	/** Replace card */	
	public boolean replaceCard(FlashCard cardToReplace) {
		Objects.requireNonNull(cardToReplace, "replacement");
		Optional<FlashCard> duplicate = findDuplicateCard(cardToReplace);
		if (duplicate.isEmpty()) return false;
		int index = flashCards.indexOf(duplicate.get());
		flashCards.set(index, cardToReplace);
		return true;
	}

	/** Get number of DUE cards */	
	public long getNumberDueCards() {
		long numberDueCards = 0;
		for(FlashCard card : flashCards) {
			if(card.getProgress().isDue()) numberDueCards++;
		}
		return numberDueCards;
	}

	/** Get number of NEW cards */	
	public long getNumberNewCards() {
		long numberNewCards = 0;
		for(FlashCard card : flashCards) {
			if(!card.hasActiveExample()) {
				if(card.getProgress().isNew()) numberNewCards++;
			}
		}
		return numberNewCards;
	}

	public long getNumberNewExamples() {
		long numberNewExamples = 0;
		for(FlashCard card : flashCards) {
			if(card.getProgress().getSuccessCount() >= AppDefaults.MAX_SUCCESSCOUNT_WORD) {
				List<Example> examples = card.getExamples();


			}
		}
		return numberNewExamples;
	}

	/** Move card to Top of Dictionary */	
	public void moveCardToTop(FlashCard selected) {
		if (selected == null) return;
		flashCards.remove(selected);
		flashCards.add(0, selected);
	}

	public void resetAllProgress() {
		List<FlashCard> cards = getAllFlashCards();

		for(FlashCard card : cards) {
			card.initProgress();
			List<Example> examples = card.getExamples();
			if (examples != null) {
				for (Example example : examples) {
					example.initExampleProgress();
				}
			}
		}
		saveDictionary();
	}

	//	=================================================
	//	
	//	Методы ниже скорее всего будут удалены

	private static String normDe(String s) {
		return null;
	}

	public List<FlashCard> findFlashCardByWord(String word) {
		if (word == null || word.trim().isEmpty()) return List.of();

		final String q = normDe(word);

		return flashCards.stream()
				.filter(card -> {
					String de = normDe(card.getDeWord());
					// если нужен «строгий» поиск — оставьте только equals
					return de.equals(q) || de.contains(q);
					// вариант для «начинается с»: return de.startsWith(q);
				})
				.toList();
	}
}
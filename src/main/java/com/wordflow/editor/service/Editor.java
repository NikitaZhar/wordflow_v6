package com.wordflow.editor.service;

import com.wordflow.model.Dictionary;
import com.wordflow.repository.DictionaryRepository;

public class Editor {
	private Dictionary dictionary;
	
	public Editor(Dictionary dictionary) {
		this.dictionary = dictionary;
	}
	
	public void reviewFlashCards() {
		new ViewDictionary(dictionary).runCardView();
	}
	
	public void addNewFlashCards() {
		new ManageDictionaryOld(dictionary).addWordsToDictionary();
	}
	
	public void searchFlashCard() {
		new EditDictionary(dictionary).runCardEditor();
	}
}

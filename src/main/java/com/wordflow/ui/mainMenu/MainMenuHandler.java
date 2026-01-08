// ver. 6

package com.wordflow.ui.mainMenu;

import java.util.List;

import com.wordflow.config.AppDefaults;
import com.wordflow.editor.DictionaryEditor;
import com.wordflow.exercise.Exercise;
import com.wordflow.lesson.Lesson;
import com.wordflow.model.Dictionary;
import com.wordflow.repository.DictionaryRepository;
import com.wordflow.service.Statistics;
import com.wordflow.ui.AnsiColor;
import com.wordflow.ui.InteractionHandler;

public class MainMenuHandler {
    private final DictionaryRepository repository;
    private Dictionary dictionary;
    
    public MainMenuHandler(DictionaryRepository repository) {
        this.repository = repository;
    }

    public boolean handleMenuOption(int choice) {
        switch (choice) {
            case MainMenuDisplay.ALL_WORDS -> {
                InteractionHandler.clearScreen();
                Dictionary dictionary = new Dictionary(repository);
                List<Exercise> lessonPlan = AppDefaults.lessonPlan(dictionary);
                new Lesson(dictionary, lessonPlan).runLesson();
                return true;
            }
            case MainMenuDisplay.PRIORITY_VOCAB -> {
                InteractionHandler.clearScreen();
//                AppDefaults.lessonType = LessonType.HAUPT_AUSWAHL;
                
//                AppDefaults.lessonType = LessonType.LERN_AUSWAHL;
//                InteractionHandler.displayMessage("Starting Priority Vocabulary Lesson...\n");
//                InteractionHandler.waitForEnter("Press Enter to return to menu ");
                
                Dictionary dictionary = new Dictionary(repository);
                List<Exercise> lessonPlan = AppDefaults.lessonWithExamplesPlan(dictionary);
                new Lesson(dictionary, lessonPlan).runLesson();
                
                return true;
            }
            case MainMenuDisplay.STATISTICS -> {
                InteractionHandler.clearScreen();
                Dictionary dictionary = new Dictionary(repository);
                new Statistics(dictionary).displayStatistics();
                return true;
            }
            case MainMenuDisplay.DICTIONARY_MGMT -> {
                InteractionHandler.clearScreen();
                Dictionary dictionary = new Dictionary(repository);
                new DictionaryEditor(dictionary).displayMenu();
                return true;
            }
            case MainMenuDisplay.DICTIONARY_RESET -> {
            	Dictionary dictionary = new Dictionary(repository);
            	dictionary.resetAllProgress();
            	return true;
            }
            case MainMenuDisplay.EXIT -> {
                return false;
            }
            case MainMenuDisplay.HIDDEN_CHECK -> {
                if (MainMenuDisplay.ENABLE_HIDDEN_CHECK) {
                    InteractionHandler.clearScreen();
//                    new Dictionary(repository).checkDictionary();
                } else {
                    unknown();
                }
                InteractionHandler.waitForEnter("Press Enter to return to menu ");
                return true;
            }
            default -> {
                unknown();
                InteractionHandler.waitForEnter("Press Enter to continue ");
                return true;
            }
        }
    }


    private void unknown() {
        System.out.println("\n" + AnsiColor.RED + " ✘ " + AnsiColor.RESET + "Wrong selection!\n");
    }
}
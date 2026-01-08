// ver. 6

package com.wordflow.ui.mainMenu;

import com.wordflow.ui.InteractionHandler;

public class MainMenuDisplay {

    public static final int ALL_WORDS = 1;
    public static final int PRIORITY_VOCAB = 2;
    public static final int STATISTICS = 3;
    public static final int DICTIONARY_MGMT = 4;
    public static final int EXIT = 0;
    public static final int DICTIONARY_RESET = 9;

    public static final boolean ENABLE_HIDDEN_CHECK = true;
    public static final int HIDDEN_CHECK = 11;

    public void displayMainMenu() {
        String menuItems = """
                
                
                   Main Menu ver. 6
            
                [1] Full Vocabulary Lesson
                [2] Priority Vocabulary Lesson
                
                [3] Statistics
                [4] Dictionary management
                
                [0] Exit
                """;
        InteractionHandler.displayMessage(menuItems);
    }
}

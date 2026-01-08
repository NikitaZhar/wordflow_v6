package com.wordflow.ui.editor.menu;

import com.wordflow.model.Dictionary;
import com.wordflow.ui.AnsiColor;
import com.wordflow.ui.InteractionHandler;

public class EditorMenuController {
    private EditorMenuDisplay editorMenu;
    private EditorMenuHandler editorMenuHandler;
    
    public EditorMenuController(Dictionary dictionary) {
    	this.editorMenu = new EditorMenuDisplay();
    	this.editorMenuHandler = new EditorMenuHandler(dictionary);
    }

    public void runEditorMenu() {
        boolean continueViewMenu = true;
        while (continueViewMenu) {
            InteractionHandler.clearScreen();
            editorMenu.displayMenuEditor();
            int choice = InteractionHandler.getIntInputConsole(
            		AnsiColor.BRIGHT_BLACK +
                            "  Please choose an option\n" +
                            AnsiColor.RESET +
                            "  > "
            );
            continueViewMenu = editorMenuHandler.handleViewMenu(choice);
        }
    }
}

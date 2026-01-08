// ver. 6

package com.wordflow.ui.mainMenu;

import com.wordflow.ui.AnsiColor;
import com.wordflow.ui.InteractionHandler;
import com.wordflow.repository.DictionaryRepository;

public class MainMenuController {
    private final MainMenuDisplay mainMenu = new MainMenuDisplay();
    private final MainMenuHandler menuHandler;

    public MainMenuController() {
        this.menuHandler = new MainMenuHandler(new DictionaryRepository());
    }

    public void runMainMenu() {
        boolean keepRunning = true;
        while (keepRunning) {
            InteractionHandler.clearScreen();
            mainMenu.displayMainMenu();
            int choice = InteractionHandler.getIntInputConsole(
                    AnsiColor.BRIGHT_BLACK +
                    "  Please choose an option\n" +
                    AnsiColor.RESET +
                    "  > ");
            keepRunning = menuHandler.handleMenuOption(choice);
        }
        InteractionHandler.displayMessage("\n" + AnsiColor.BRIGHT_BLACK + "Bye!" + AnsiColor.RESET + "\n");
    }
}

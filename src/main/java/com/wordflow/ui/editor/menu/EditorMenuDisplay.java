package com.wordflow.ui.editor.menu;
import com.wordflow.ui.InteractionHandler;

public class EditorMenuDisplay {
	
	public void displayMenuEditor() {
		String menuItems = """
				
				
				   Dictionary management
				
				[1] Review all cards
				[2] Search card
				[3] Add new cards
				
				[0] Exit
				""";
		InteractionHandler.displayMessage(menuItems);
	}
}

package pages;

import processing.core.PApplet;
import processing.core.PImage;
import java.util.ArrayList;
import java.util.List;

import game_main.GameMain;

/**
 * Represents a game screen or menu page.
 * Manages a background image and a list of interactive buttons.
 */
public class Page {
    public PApplet p; // Reference to the main PApplet
    private PImage backgroundImage;
    private List<Button> buttons;

    /**
     * Constructor.
     * @param p The main PApplet instance.
     */
    public Page(PApplet p) {
        this.p = p;
        this.buttons = new ArrayList<>();
    }

    /**
     * Sets the background image for this page.
     *  @param imagePath The file path to the image.
     */
    public void setBackground(String image_path) {
        try {
            this.backgroundImage = p.loadImage(image_path);
        } catch (Exception e) {
            System.out.println("Failed to load background: " + image_path);
        }
    }

    /**
     * Adds a button to this page.
     * @param button The Button object to add.
     */
    public void addButton(Button button) {
        buttons.add(button);
    }

    /**
     * Renders the background and all buttons.
     * Should be called inside the main draw() loop.
     */
    public void display() {
        // Draw background
        if (backgroundImage != null) {
            p.image(backgroundImage, 0, 0, p.width, p.height);
        } else {
            // Fallback color if no image is set
            p.background(100);
        }

        // Draw all buttons
        for (Button b : buttons) {
            b.draw(p);
        }
    }

    /**
     * Handles mouse press events. 
     * Checks all buttons on this page for collisions and triggers actions.
     * Should be called inside the main mousePressed() method.
     */
    public String handleMouseReleased() {
		for (Button b : buttons) {
			if (b.isMouseOver(p.mouseX, p.mouseY))
				return b.getLable(); 
		}
		return "";      
    }
	
	public void changeGameStatus(GameMain.Gamestate new_status){
		GameMain.currentState = new_status;
	}
}
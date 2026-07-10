package battle;

import processing.core.PApplet;
import processing.core.PImage;

/**
 * Represents a game level or combat scene.
 * Features a single ground level and custom background support.
 */
public class BattleScene {
	
	static final float GROUND_H = 250;
	
	
    public PApplet p;
    private PImage backgroundImage;
    
    // The Y coordinate where the floor is located.
    // Players cannot fall below this Y value.
    private float groundY;

    /**
     * Constructor.
     * @param p The main PApplet instance.
     */
    public BattleScene(PApplet p) {
        this.p = p;
        // Default ground level (bottom of screen with 50px padding)
        this.groundY = p.height - GROUND_H; 
    }

    /**
     * Loads and sets the background image for the scene.
     * @param imagePath Path to the image file (e.g., "bg.png").
     */
    public void setBackground(String imagePath) {
        try {
            this.backgroundImage = p.loadImage(imagePath);
            // Optional: Resize image to fit screen if needed
            if (this.backgroundImage != null) {
                this.backgroundImage.resize(p.width, p.height);
            }
        } catch (Exception e) {
            System.err.println("Failed to load background: " + imagePath);
        }
    }

    /**
     * Renders the scene background and debug ground line.
     */
    public void display() {
        // Draw background image
        if (backgroundImage != null) {
            p.image(backgroundImage, 0, 0);
        } else {
            // Default gray background if no image is loaded
            p.background(100);
        }

        // DEBUG: Draw a line representing the ground
//        p.stroke(0, 255, 0); // Green line
//        p.strokeWeight(2);
//        p.line(0, groundY, p.width, groundY);
    }
    
    /**
     * Gets the ground level Y coordinate.
     * Useful for logic that needs to know where the floor is.
     */
    public float getGroundY() { return groundY; }
	public float getWidth() { return p.width; }
}
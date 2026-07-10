package game_main;

import processing.core.PApplet;

import pages.StartPage;
import pages.TitlePage;
import pages.TutorialPage;
import pages.EndPage;
import battle.Battle;

public class GameMain extends PApplet {
	
	static final public int GAME_FRAME = 60;
	
	public static enum Gamestate {
		TITLE, START, TUTORIAL, BATTLE, END, EXIT
    }
	public static Gamestate currentState = Gamestate.TITLE;
	
	private TitlePage titlePage;
	private StartPage startPage;
	private TutorialPage tutorialPage;
	private EndPage endPage;
	private Battle battle;

    /**
     * Configures the window settings.
     */
	@Override
    public void settings() {
        // Set the window to fullscreen mode
        fullScreen();
		
        // Alternatively, use size(1920, 1080) if you want a specific window size
        // size(1920, 1080);
		
		noSmooth();
    }

    /**
     * Initial setup for the game environment.
     * Runs once at the start.
     */
	@Override
    public void setup() {
        // Lock the frame rate to 60 FPS
        frameRate(GAME_FRAME);
        
        titlePage = new TitlePage(this);
		startPage = new StartPage(this);
		tutorialPage = new TutorialPage(this);
		endPage = new EndPage(this);
		battle = new Battle(this);
    }

    /**
     * Main game loop.
     * Runs 60 times per second.
     */
	@Override
    public void draw() {
        // Clear the screen with a black background every frame
        background(0);
        
        // Game logic and rendering will be added here later
		switch(currentState)
		{
			case TITLE:
				titlePage.run();
				break;
			case START:
				startPage.run();
				break;
			case TUTORIAL:
				tutorialPage.run();
				break;
			case BATTLE:
				battle.run();
				break;
			case END:
				endPage.run();
				break;
			case EXIT:
				exit();
				break;
		}
    }
	
	@Override
	public void keyPressed()
	{
		if(currentState == Gamestate.BATTLE)
			battle.handleKeyPressed(key, keyCode);
	}
	
	@Override
	public void keyReleased()
	{
		if(currentState == Gamestate.BATTLE)
			battle.handleKeyReleased(key, keyCode);
	}
	
	@Override
	public void mouseReleased() {
		if (mouseButton == LEFT) {
			switch (currentState) {
				case TITLE:
					titlePage.getMouseReleased();
					break;
				case START:
					startPage.getMouseReleased();
					break;
				case TUTORIAL:
					tutorialPage.getMouseReleased();
					break;
				case END:
					endPage.getMouseReleased();
					break;
				default:
					break;
			}
		}
	}
	
	/**
     * Main entry point of the application.
     * This connects the Java class to the Processing PApplet runner.
     */
    public static void main(String[] args) {
        PApplet.main("game_main.GameMain");
    }
}
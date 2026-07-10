package pages;

import game_main.GameMain;
import processing.core.PApplet;

/**
 *
 * @author ohjun
 */
public class TutorialPage extends Page
{
	static final String BACKGROUND_PATH = "background_images/t1.png";
	
	public TutorialPage(PApplet p){
		super(p);
		this.setBackground(BACKGROUND_PATH);
		this.addButton(new Button(650, 900, 400, 100, "CONTINUE"));
	}
	
	public void run(){
		this.display();
	}
	
	public void getMouseReleased()
	{
		if("CONTINUE".equals(this.handleMouseReleased()))
			this.changeGameStatus(GameMain.Gamestate.BATTLE);
	}
}

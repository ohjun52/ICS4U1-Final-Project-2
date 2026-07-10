package pages;

import processing.core.PApplet;

import game_main.GameMain;

/**
 *
 * @author ohjun
 */
public class TitlePage extends Page
{
	static final String BACKGROUND_PATH = "background_images/title_background.png";
	
	public TitlePage(PApplet p){
		super(p);
		this.setBackground(BACKGROUND_PATH);
		this.addButton(new Button(650, 500, 400, 100, "START"));
		this.addButton(new Button(650, 700, 400, 100, "EXIT"));
	}
	
	public void run(){
		this.display();
	}
	
	public void getMouseReleased()
	{
		if("START".equals(this.handleMouseReleased()))
			this.changeGameStatus(GameMain.Gamestate.START);
		if("EXIT".equals(this.handleMouseReleased()))
			this.changeGameStatus(GameMain.Gamestate.EXIT);
	}
	
}

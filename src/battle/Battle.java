package battle;

import processing.core.PApplet;

import game_main.GameMain;

public class Battle
{
	static final String BACKGROUND_PATH = "background_images/background_glacial_mountains.png";
	
	BattleScene scene;
	Player player;
	Boss boss;
	
	public Battle(PApplet p)
	{
		scene = new BattleScene(p);
		scene.setBackground(BACKGROUND_PATH);
		player = new Player(p, 0, scene.getGroundY());
		boss = new Boss(p, scene.getWidth(), scene.getGroundY());
	}
	
	public void handleKeyPressed(int key, int keyCode)
	{
		player.handleKeyPressed(key, keyCode);
	}
	
	public void handleKeyReleased(int key, int keyCode)
	{
		player.handleKeyReleased(key, keyCode);
	}
	
	public void run()
	{
		scene.display();
		
		boss.update(player.getX(),scene.getGroundY(), scene.getWidth());
		player.update(scene.getGroundY(), scene.getWidth());
		
		boss.hit(player.checkCollision(boss.getX(), boss.getY(), boss.getW(), boss.getH()));
		player.hit(boss.checkCollision(player.getX(), player.getY(), player.getW(), player.getH()));
		
		boss.display();
		player.display();
		
		if(player.isGameOver())  GameMain.currentState = GameMain.Gamestate.TITLE;
		if(boss.isGameOver()) GameMain.currentState = GameMain.Gamestate.END;
	}
}

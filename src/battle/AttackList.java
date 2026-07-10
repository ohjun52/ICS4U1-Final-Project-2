package battle;

public class AttackList
{
	// int num, float w, float h, float vx, float vy, float offsetX, float offsetY, int duration, float damage
	static final public AttackData NORMAL = new AttackData(1, 110, 150, 0, 0, 0, -10, 15, 20);
	static final public AttackData UP = new AttackData(2, 90, 170, 0, 0, -70, -120, 12, 25);
	static final public AttackData DOWN = new AttackData(3, 100, 160, 0, 0, -80, 100, 12, 25);
	
	public static final AttackData BOSS_BODY = new AttackData(4, 180, 200, 0, 0, -180, 0, 1, 20);
	static final public AttackData BOSS_CHARGE = new AttackData(5, 180, 200, 18, 0, -180, 0, 300, 40);
	static final public AttackData BOSS_SMESH1 = new AttackData(6, 800, 80, 0, 0, -450, 60, 132, 40);
	static final public AttackData BOSS_SMESH2 = new AttackData(7, 800, 80, 0, -2, -450, 60, 132, 40);
	
	// ID, dir, frameW, frameH, frames, speed, scale, offsetX, offsetY
	public static final String[][] EFFECT_DATA = {
		{ "6", "effect_image/effect2.png", "371", "32", "1", "100", "2.1", "0", "0" },
		{ "7", "effect_image/effect2.png", "371", "32", "1", "100", "2.1", "0", "0" },
	};	
}

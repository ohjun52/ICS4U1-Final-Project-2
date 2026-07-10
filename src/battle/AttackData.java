package battle;

/**
 * A data container defining the properties of a specific attack.
 * Contains no logic, only configuration.
 */
public class AttackData {
	public int num; //serial number
    public float w, h;       // Dimensions of the hitbox
	public float vx, vy;       // Dimensions of the hitbox
    public int duration;     // How long the hitbox stays active (frames)
    public float damage;     // Damage value (for future use)
    
    // Offsets relative to the player's position
    // offsetX: Distance in front of the player
    // offsetY: Distance vertical (negative is up)
    public float offsetX, offsetY; 

    public AttackData(int num, float w, float h, float vx, float vy, float offsetX, float offsetY, int duration, float damage) {
		this.num = num; 
        this.w = w;
        this.h = h;
		this.vx = vx;
		this.vy = vy;
        this.offsetX = offsetX;
        this.offsetY = offsetY;
		this.duration = duration;
        this.damage = damage;
    }
}
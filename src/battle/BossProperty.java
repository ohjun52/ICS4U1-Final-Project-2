package battle;

public class BossProperty {
    
    // ==========================================
    // CONFIGURATION HEADER
    // ==========================================
    public static final float MAX_HP = 1200f;

    // Internal State
    private float hp;
    private boolean isDead = false;
    
    // Invulnerability logic
	private int invulTimer = 0;
    private boolean isInvulnerable = false;

    public BossProperty() {
        this.hp = MAX_HP;
    }

    public void update() {
        // Handle invulnerability timer
        if (isInvulnerable) {
            invulTimer--;
            if (invulTimer <= 0) {
                isInvulnerable = false;
            }
        }
    }

    /**
     * Applies damage to the boss.
     */
    public boolean takeDamage(AttackData data) {
        if (isInvulnerable) return false;

        hp -= data.damage;
        if (hp <= 0) {
            hp = 0;
            isDead = true;
        } else {
            // Trigger i-frames
            isInvulnerable = true;
            invulTimer = (int)data.duration;
        }
        return true;
    }

    public float getHp() { return hp; }
	public int getInvulTimer() { return invulTimer; }
    public boolean isDead() { return isDead; }
    public boolean isInvulnerable() { return isInvulnerable; }
}
package battle;

public class PlayerProperty {

    // --- Configuration Constants ---
    public static final float MAX_HP = 100f;
    public static final float MAX_SP = 100f;
	
	// Healing Config
    public static final int HEAL_DURATION = 45;       // Frames to wait (e.g., 1.5 seconds)
    public static final float HEAL_AMOUNT = 60f;      // HP restored
    public static final int MAX_HEAL_CHARGES = 160;    // Hits required to enable heal
	
	public static final int SP_REGEN_DELAY = 45;    
	public static final float SP_REGEN_NORMAL = 3f;
	public static final float SP_REGEN_FLOAT = 0.3f;
    
	public static final int IFRAME_ON_HIT = 80;          
	public static final int IFRAME_ON_D_ATTACK = 60;   
    public static final int IFRAME_ON_ROLL = 20;          

    // --- Costs ---
    public static final float COST_ROLL = 10f;
    public static final float COST_ATTACK = 8f;
    public static final float COST_JUMP = 10f;

    // --- State Variables ---
    private float currentHealth;
    private float currentStamina;
    
    // Timers
    private int iFrameTimer = 0;
    private int staminaRegenTimer = 0; 
	private int healCharges = 0;

    public PlayerProperty() {
        this.currentHealth = MAX_HP;
        this.currentStamina = MAX_SP;
		this.healCharges = MAX_HEAL_CHARGES;
    }

    public void update(float spRegen) {
        if (iFrameTimer > 0) iFrameTimer--;

        // Handle Stamina Regeneration
        if (staminaRegenTimer > 0) {
            staminaRegenTimer--;
        } else if (currentStamina < MAX_SP) {
            currentStamina += spRegen;
            if (currentStamina > MAX_SP) currentStamina = MAX_SP;
        }
    }
	
	/**
     * Increase charge when hitting an enemy.
     */
    public void addHealCharge() {
        if (healCharges < MAX_HEAL_CHARGES) {
            healCharges++;
			healCharges += 0;
        }
    }
	
	/**
     * Increase charge when hitting an enemy.
     */
    public void clearHealCharge() {
        healCharges = 0;
    }
	
	/**
     * Execute restoration: HP +, Stamina Full, Charges Reset.
     */
    public void executeHeal() {
        currentHealth += HEAL_AMOUNT;
        if (currentHealth > MAX_HP) currentHealth = MAX_HP;
        
        currentStamina = MAX_SP; // Fill stamina completely
    }

    public boolean takeDamage(float amount) {
        if (isInvincible()) return false;

        currentHealth -= amount;
        if (currentHealth < 0) currentHealth = 0;

        triggerInvincibility(IFRAME_ON_HIT);
        staminaRegenTimer = SP_REGEN_DELAY; 
        
        return true;
    }

    public boolean hasSP(float cost) {
        return currentStamina >= cost;
    }

    public void consumeSP(float cost) {
        currentStamina -= cost;
        if (currentStamina < 0) currentStamina = 0;
        staminaRegenTimer = SP_REGEN_DELAY;
    }

    public void triggerInvincibility(int frames) {
        if (frames > iFrameTimer) {
            iFrameTimer = frames;
        }
    }
	
	/**
     * Check if requirements are met.
     */
    public boolean canHeal() {
        return healCharges >= MAX_HEAL_CHARGES;
    }

    public boolean isInvincible() {
        return iFrameTimer > 0;
    }

    public boolean isDead() {
        return currentHealth <= 0;
    }

    public float getCurrentHealth() { return currentHealth; }
    public float getCurrentStamina() { return currentStamina; }
	public int getHealCharges() { return healCharges; }
}
package battle;

import processing.core.PApplet;

/**
 * Represents the main character.
 * Handles State Logic (Brain) and Inputs.
 * Delegates Physics (Body) to MovementController.
 */
public class Player {
	// --- Dimensions ---
    public static final float HITBOX_W = 60.0f;       // Player/Standard Width
    public static final float HITBOX_H_NORMAL = 130.0f; // Standard Height
    public static final float HITBOX_H_ROLL = 110.0f;   // Ducking/Rolling Height
    
    // --- Speeds ---
    public static final float SPEED_NORMAL = 8.0f;
    public static final float SPEED_SPRINT = 14.0f;
    public static final float SPEED_ROLL = 18.0f; 

    // --- Forces ---
    public static final float GRAVITY = 0.75f;
    public static final float GRAVITY_FLOAT = 0.008f;
    public static final float GRAVITY_ATTACK = 0.2f;
    public static final float JUMP_FORCE = -24.0f;
	public static final float JUMP_FORCE_D_ATTACK = -11.5f;
    public static final float JUMP_CUTOFF_RATE = 0.12f; // For variable jump height
    
    // --- Timings (Frames) ---
    public static final int DURATION_ROLL = 16;
	public static final int HIT_ANIM_DURATION = 5;
	public static final int DURATION_DEATH = 120;

    private PApplet p;
	private MovementController movement;
    private PlayerAnimator animator;
    private CombatManager combat;
	private PlayerProperty property;
	private PlayerHUD hud;
	

    // Define the mutually exclusive states
    public enum PlayerState {
        NORMAL, ROLL, RUN, AIR, FLOAT, ATTACK, HEAL, DEAD
    }
    private PlayerState currentState = PlayerState.NORMAL;
	
	private int healTimer = 0;
	private int hitTimer = 0;
	private int deadTimer = 0;

    // Input Flags
    private boolean movingLeft = false;
    private boolean movingRight = false;
	private boolean canFloat = false;
	
	private boolean isUpHeld = false;
    private boolean isDownHeld = false;
    private boolean isSprintHeld = false;
    private boolean isJumpHeld = false;
    private boolean isRollHeld = false;
	private boolean isAttackHeld = false;

    public Player(PApplet p, float startX, float startY) {
        this.p = p;
        this.animator = new PlayerAnimator(p);
        this.combat = new CombatManager(p);
		this.movement = new MovementController(startX, startY, HITBOX_W, HITBOX_H_NORMAL);
		this.property = new PlayerProperty();
		this.hud = new PlayerHUD(p);
    }

    /**
     * Updated physics engine to handle states.
     * Logic remains in Player, Math is in Controller.
     */
    public void update(float groundY, float mapWidth) {
		updateProperty();
		
		// --- MOVEMENT EXECUTION ---
        switch (currentState) {
			case DEAD:
                if (deadTimer > 0) {
                    deadTimer--;
                }
                // Optional: Still apply gravity so the player falls to ground if died in air
                movement.moveY(GRAVITY);
				break;
				
			case HEAL:
				healTimer--;
                if (healTimer <= 0) {
                    // Timer done: Apply Heal
                    property.executeHeal();
                    currentState = null; // Return to gameplay state
                }
				break;
				
            case ATTACK:
				// optional: gravityy when attacking
				movement.moveY(GRAVITY_ATTACK);
                // Exit Condition: Attack timer done
                if (!combat.isActive()) currentState = null;
                break;
                
            case ROLL:
                // Controller handles the math and returns true if roll is done
				// movement.moveY(MovementController.GRAVITY);
                if (!movement.updateRoll(SPEED_ROLL, HITBOX_H_NORMAL)) currentState = null;
                break;
                
            case RUN:
                movement.moveX(SPEED_SPRINT, movingLeft, movingRight);
                movement.moveY(GRAVITY);
                break;
                
            case NORMAL:
                movement.moveX(SPEED_NORMAL, movingLeft, movingRight);
                movement.moveY(GRAVITY);
                break;
				
			case FLOAT:
                movement.moveX(SPEED_NORMAL, movingLeft, movingRight);
                movement.moveY(GRAVITY_FLOAT);
                break;
                
            case AIR:
                movement.moveX(isSprintHeld ? SPEED_SPRINT : SPEED_NORMAL, movingLeft, movingRight);
                movement.moveY(GRAVITY);
                break;
        }
        
        // Execute collision check
        movement.checkBoundaries(groundY, mapWidth);
		
		// STATE TRANSITIONS
        updateState();
        
        // Update Combat System
        combat.update();
    }
	
	/**
	* Checks if the target intersects with ANY active hitboxes 
	* @param tx Target X (Player X)
	* @param ty Target Y (Player Y)
	* @param tw Target Width
	* @param th Target Height
	* @return The AttackData that hit the player, or null if safe.
	*/
	public AttackData checkCollision(float tx, float ty, float tw, float th) {
		// Delegate the check to the CombatManager, which holds all hitboxes
		AttackData data = combat.checkCollision(tx, ty, tw, th);
		
		if(data != null) 
		{
			property.addHealCharge();
			if(combat.getAttackNum() == 3) 
			{	
				movement.jump(JUMP_FORCE_D_ATTACK);
				property.triggerInvincibility(PlayerProperty.IFRAME_ON_D_ATTACK);
			}
		}
		return data;
	}


	public void hit(AttackData data) {
		if(data == null) return;
		
		if (currentState == PlayerState.DEAD) return;
        
		if (currentState == PlayerState.HEAL) 
		{
			currentState = null; // Force exit healing state
			updateState();
		}

		// 交给 property 处理扣血和无敌判断
		if (property.takeDamage(data.damage)) hitTimer = HIT_ANIM_DURATION;
    }
	
	private boolean isLockedState()
	{
		return currentState == PlayerState.ROLL || currentState == PlayerState.ATTACK 
			|| currentState == PlayerState.HEAL || currentState == PlayerState.DEAD;
	}
	
	private void updateProperty()
	{
		if (hitTimer > 0) {
            hitTimer--;
        }
		
		float spRegen = 0f;

        switch (currentState) {
            case NORMAL:
                spRegen = PlayerProperty.SP_REGEN_NORMAL;
                break;
            case FLOAT:
                spRegen = PlayerProperty.SP_REGEN_FLOAT;
                break;
            default:
                spRegen = 0f;
                break;
        }
        
        property.update(spRegen);
		
		if (currentState != PlayerState.DEAD && property.isDead()) {
			currentState = PlayerState.DEAD;
            deadTimer = DURATION_DEATH;
        }
	}
	
	private void updateState()
	{
		// Check Logic based on Controller's result
        if (movement.isOnGround()) {
            // Landed logic
            if (!isLockedState()) {
                if (isSprintHeld) currentState = PlayerState.RUN;
                else currentState = PlayerState.NORMAL;
            }
        } else {
            // Air logic
            if (!isLockedState()) {
                    // Start floating check
                    if (movement.getVy() > 0 && isJumpHeld && canFloat) {
						if (currentState == PlayerState.AIR) movement.cutJump(JUMP_CUTOFF_RATE);
                        currentState = PlayerState.FLOAT;
                    } else {
                        currentState = PlayerState.AIR;
                    }
            }
		}
	}

    private void startAttack() {
        if (!isLockedState()) {
			if (property.hasSP(PlayerProperty.COST_ATTACK)) {
				property.consumeSP(PlayerProperty.COST_ATTACK);
				
				AttackData chosenAttack = AttackList.NORMAL;
				if (isUpHeld) chosenAttack = AttackList.UP;
				else if (isDownHeld && (currentState == PlayerState.AIR || currentState == PlayerState.FLOAT)) chosenAttack = AttackList.DOWN;

				// Get position from Controller to spawn hitbox
				combat.startAttack(movement.getX(), movement.getY(), movement.getW(), movement.getH(), movement.getFacing(), chosenAttack);
				currentState = PlayerState.ATTACK;

				// Optional: Reset vertical velocity
				movement.clearVY(); 
			}
		}
    }

    private void startJump() {
        if (currentState == PlayerState.NORMAL || currentState == PlayerState.RUN) {
			if (property.hasSP(PlayerProperty.COST_JUMP)) {
				property.consumeSP(PlayerProperty.COST_JUMP);
				
				movement.jump(JUMP_FORCE); // Delegate force application
				currentState = PlayerState.AIR;
				canFloat = false;
			}
        }
    }

    private void startRoll() {
        if (!isLockedState()) {
			if (property.hasSP(PlayerProperty.COST_ROLL)) {
                property.consumeSP(PlayerProperty.COST_ROLL);
				
				currentState = PlayerState.ROLL;
				movement.startRoll(DURATION_ROLL, HITBOX_H_ROLL, HITBOX_H_NORMAL); // Delegate Hitbox/Timer setup

				property.triggerInvincibility(PlayerProperty.IFRAME_ON_ROLL);
			}
        }
    }
	
	private void startHeal() {
		if (!isLockedState()) {   
			if (property.canHeal()) {
				currentState = PlayerState.HEAL;
				healTimer = PlayerProperty.HEAL_DURATION;
				property.clearHealCharge();
				movement.clearVY(); // Immediately stop momentum
			}
		}
    }
    
    // --- Input Handling (Unchanged logic, just calling methods) ---

    public void handleKeyPressed(int key, int keyCode) {
        if (key == 'a' || key == 'A') movingLeft = true;
        if (key == 'd' || key == 'D') movingRight = true;
        if (key == 'w' || key == 'W') isUpHeld = true;
        if (key == 's' || key == 'S') isDownHeld = true;
        
        if ((key == 'l' || key == 'L') && !isRollHeld){
            isRollHeld = true;
            startRoll();
        }
        
        if ((key == 'k' || key == 'K') && !isJumpHeld){
            isJumpHeld = true;
            startJump();
        }
        
        if (keyCode == PApplet.SHIFT) isSprintHeld = true;
        
        if ((key == 'j' || key == 'J') && !isAttackHeld)
		{
			isAttackHeld = true;
			startAttack();
		}
		
		if (key == 'i' || key == 'I') startHeal();
    }

    public void handleKeyReleased(int key, int keyCode) {
        if (key == 'a' || key == 'A') movingLeft = false;
        if (key == 'd' || key == 'D') movingRight = false;
        if (key == 'w' || key == 'W') isUpHeld = false;
        if (key == 's' || key == 'S') isDownHeld = false;
        if (key == 'l' || key == 'L') isRollHeld = false;
		if (key == 'j' || key == 'J') isAttackHeld = false;
        
        if (key == 'k' || key == 'K') {
            isJumpHeld = false;
            canFloat = true;
            if(movement.getVy() < 0) movement.cutJump(JUMP_CUTOFF_RATE); // Delegate physics change
        }
        
        if (keyCode == PApplet.SHIFT) isSprintHeld = false;
    }

	public void display() {
        // Render
        animator.render(
			movement.getX(), movement.getY(), 
			movement.getW(), movement.getH(), 
			movement.getFacing(), currentState, 
			combat.getAttackNum(), movingLeft ^ movingRight,
			hitTimer > 0
		);
		combat.display();
		hud.displayHUD(property);
		
		// Debug
//		hud.displayDebug(property, currentState);
//		
//        p.pushStyle();
//        p.noFill();
//        p.stroke(255, 0, 0);
//        p.rect(movement.getX(), movement.getY(), movement.getW(), movement.getH());
//        p.popStyle();
    }
	
	public boolean isGameOver() {
        return currentState == PlayerState.DEAD && deadTimer <= 0;
    }
	
	public float getX() {return movement.getX();}
	public float getY() {return movement.getY();}
	public float getW() {return movement.getW();}
	public float getH() {return movement.getH();}
}
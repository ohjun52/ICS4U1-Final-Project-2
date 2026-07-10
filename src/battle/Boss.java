package battle;

import processing.core.PApplet;

public class Boss {

    // ==========================================
    // 1. Static Configuration
    // ==========================================
    
    public static final float HITBOX_W = 180;
    public static final float HITBOX_H_NORMAL = 200;
    
    // --- Speed / Physics Constants ---
    public static final float SPEED_CHARGE = 18.0f;       
    public static final float SPEED_RUN = 12.0f;           // [Smash] Run speed towards player
    public static final float JUMP_FORCE_SMASH = -20.0f;  // [Smash] Jump force (negative is up)
    public static final float GRAVITY = 0.6f;      // Normal gravity
    public static final float GRAVITY_SMASH = 1.0f;       // [Smash] Falling gravity (falls faster)
    
    // --- Timing Constants (Frames) ---
    // These are used directly in the start methods below
    public static final int TIME_COOLDOWN_IDLE = 60;   
    public static final int TIME_PREPARE_CHARGE = 90;      
    public static final int TIME_RECOVERY_CHARGE = 30;     
    public static final int TIME_RECOVER_SMASH = 134;      // [Smash] Recovery time after landing
	
	public static final int DURATION_DEATH = 120;
   
    // ==========================================
    // 2. Components
    // ==========================================
    
    private PApplet p;
	private BossHUD hud;
    private MovementController movement;
    private BossProperty property;
    private CombatManager combat;
    private BossBehavior behavior;
	private BossAnimator animator;
    
    // State Machine
    public enum BossState {
        IDLE, 
        PREPARING, CHARGING, RECOVERING,                    // Charge Attack States
        PREP_SMASH, JUMP_SMASH, FALL_SMASH, RECOVER_SMASH,  // Smash Attack States
        DEAD
    }
    private BossState currentState = BossState.IDLE;
    
    private int targetFacing = 1; 	
    private int stateTimer = 0;
    private int hitTimer = 0;
	private int deadTimer = 0;
	
    private float targetSmashX = 0;

    // ==========================================
    // 3. Constructor
    // ==========================================
    
    public Boss(PApplet p, float startX, float startY) {
        this.p = p;
        this.movement = new MovementController(startX, startY, HITBOX_W, HITBOX_H_NORMAL);
        this.property = new BossProperty();
        this.combat = new CombatManager(p);
        this.hud = new BossHUD(p);
        this.behavior = new BossBehavior();
        this.animator = new BossAnimator(p);
		
        // Initial state
        startIdle();
    }

    // ==========================================
    // 4. Core Logic Loop
    // ==========================================

    public void update(float playerX, float groundY, float mapWidth) {
		updateProperty();
		
        // Global Timer Tick
        stateTimer--;
		
		if(currentState == BossState.IDLE || 
           currentState == BossState.RECOVERING) {    
			targetFacing = behavior.handleIdleTracking(playerX, movement.getX());
		}
		movement.setFacing(targetFacing);

        // State Machine
        switch (currentState) {
            case IDLE:                
                if (stateTimer <= 0) {
                    // 50% chance to choose attack pattern
                    if (Math.random() < 0.5) {
                        startPreparing(); // Charge Attack
                    } else {
                        startSmashPrep(playerX); // Smash Attack (Needs player pos)
                    }
                }
                break;

            case PREPARING:
                if (stateTimer <= 0) startCharging();
                break;

            case CHARGING:
                boolean hitWall = behavior.handleChargingMovement(movement, SPEED_CHARGE, targetFacing, mapWidth );
                if (hitWall) startRecovering();
                break;

            case RECOVERING:
                if (stateTimer <= 0) startIdle();
                break;

            // --- Smash Logic ---
            case PREP_SMASH:
                // Run to target, jump when arrived
                if (behavior.handleMoveToTarget(movement, targetSmashX, SPEED_RUN)) {
                    startJumpSmash();
                }
                break;
                
            case JUMP_SMASH:
                movement.moveY(GRAVITY); // Rise with normal gravity
                // If vertical velocity becomes positive, we are falling
                if (movement.getVy() > 0) {
                    startFallSmash(); 
                }
                break;
                
            case FALL_SMASH:
                movement.moveY(GRAVITY_SMASH); // Fall fast with heavier gravity
                if (movement.isOnGround()) {					
                    startRecoverSmash(); // Landed
                }
                break;
                
            case RECOVER_SMASH:
                if (stateTimer <= 0) startIdle();
                break;
                
            case DEAD:
                if (deadTimer > 0) {
                    deadTimer--;
                }
                // Optional: Still apply gravity so the player falls to ground if died in air
                movement.moveY(GRAVITY);
				break;
        }
        
        // Physics & Hitbox Updates
        movement.checkBoundaries(groundY, mapWidth);

        combat.update();
		
		// Default Body Damage (Active when not performing specific attacks)
		if(currentState != BossState.DEAD)
			combat.startAttack(movement.getX(), movement.getY(), 
				movement.getW(), movement.getH(), targetFacing, AttackList.BOSS_BODY); 
    }
	
	private void updateProperty()
	{
		if (hitTimer > 0) {
            hitTimer--;
        }
        
        property.update();
		
		if (currentState != BossState.DEAD && property.isDead()) {
			currentState = BossState.DEAD;
            deadTimer = DURATION_DEATH;
			combat.clear();
        }
	}

    // ==========================================
    // 5. Start / Transition Methods
    // ==========================================

    /**
     * Transition to Idle.
     * Uses constant: TIME_COOLDOWN_IDLE
     */
    private void startIdle() {
        currentState = BossState.IDLE;
        stateTimer = TIME_COOLDOWN_IDLE; 
        combat.clear();
    }

    // --- Charge Flow ---

    /**
     * Transition to Charge Preparation.
     * Uses constant: TIME_PREPARE_CHARGE
     */
    private void startPreparing() {
        currentState = BossState.PREPARING;
        stateTimer = TIME_PREPARE_CHARGE;
    }

    /**
     * Start Charging.
     * (No timer, ends on wall collision)
     */
    private void startCharging() {
        currentState = BossState.CHARGING;
        combat.startAttack(
            movement.getX(), movement.getY(), 
            movement.getW(), movement.getH(), 
            targetFacing, 
            AttackList.BOSS_CHARGE
        );
    }

    /**
     * Recovery after Charge.
     * Uses constant: TIME_RECOVERY_CHARGE
     */
    private void startRecovering() {
        currentState = BossState.RECOVERING;
        stateTimer = TIME_RECOVERY_CHARGE;
    }
    
    // --- Smash Flow ---
    
    /**
     * Prepare Smash: Lock player position and run.
     * @param targetX Dynamic value, must be passed in.
     */
    private void startSmashPrep(float targetX) {
        currentState = BossState.PREP_SMASH;
        this.targetSmashX = targetX;
        // Ends when target is reached
    }
    
    /**
     * Start Jump.
     * Uses constant: JUMP_FORCE_SMASH
     */
    private void startJumpSmash() {
        currentState = BossState.JUMP_SMASH;
        movement.jump(JUMP_FORCE_SMASH);
		movement.moveY(GRAVITY);
    }
    
    /**
     * Reached apex, start falling.
     */
    private void startFallSmash() {
        currentState = BossState.FALL_SMASH;
    }
    
    /**
     * Recovery after Smash landing.
     * Uses constant: TIME_RECOVER_SMASH
     */
    private void startRecoverSmash() {
        currentState = BossState.RECOVER_SMASH;
        stateTimer = TIME_RECOVER_SMASH;
		
		// 80% chance to choose smesh attack pattern
		if (Math.random() < 0.7) {
			combat.startAttack(movement.getX(), movement.getY(), movement.getW(), movement.getH(), targetFacing, AttackList.BOSS_SMESH1);
		} else {
			combat.startAttack(movement.getX(), movement.getY(), movement.getW(), movement.getH(), targetFacing, AttackList.BOSS_SMESH2);
		}
    }

    // ==========================================
    // 6. Rendering & Others
    // ==========================================

    public void display() {      
		// debug
//		  hud.displayDebug(property);
//        p.pushMatrix();
//        p.pushStyle();
//
//        if (property.isInvulnerable()) {
//            p.tint(255, 100); 
//        }
//
//        p.fill(100, 100, 255);
//        p.rect(movement.getX(), movement.getY(), movement.getW(), movement.getH());
//
//        p.popStyle();
//        p.popMatrix();
		
		animator.render(
			movement.getX(), movement.getY(), 
			movement.getW(), movement.getH(), 
			movement.getFacing(), currentState, 
			hitTimer > 0
		);
        combat.display();
        hud.display(property);
		
    }
    
    public AttackData checkCollision(float tx, float ty, float tw, float th) {
        return combat.checkCollision(tx, ty, tw, th);
    }
    
    public void hit(AttackData data) {
        if(data == null) return;
        if (currentState == BossState.DEAD) return;
        if (property.takeDamage(data)) hitTimer = property.getInvulTimer();
    }
	
	public boolean isGameOver() {
        return currentState == BossState.DEAD && deadTimer <= 0;
    }

    public float getX() {return movement.getX();}
    public float getY() {return movement.getY();}
    public float getW() {return movement.getW();}
    public float getH() {return movement.getH();}
}
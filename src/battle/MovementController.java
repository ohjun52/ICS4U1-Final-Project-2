package battle;

/**
 * Pure Component: Handles physics execution.
 * Contains NO hardcoded gameplay constants (Speed, Gravity, etc. must be passed in).
 */
public class MovementController {

    // --- State Data ---
    private float x, y;
    private float w, h; 
    private float vy;   
    private int facing = 1; // 1 = Right, -1 = Left
    
    // Internal counters
    private int rollTimer = 0;
    private boolean isGrounded = false;

    /**
     * Constructor now requires Dimensions (W/H) to be passed in.
     */
    public MovementController(float startX, float startY, float w, float h) {
        this.x = startX;
        this.y = startY;
        this.w = w;
        this.h = h;
    }

    // --- Generic Movement ---

    public void moveX(float speed, boolean left, boolean right) {
        if (left) {
            x -= speed;
            facing = -1;
        }
        if (right) {
            x += speed;
            facing = 1;
        }
    }

    public void moveY(float gravityForce) {
        vy += gravityForce;
        y += vy;
    }

    // --- Actions (Parameterized) ---

    /**
     * Start Jumping.
     * @param jumpForce The negative vertical force (e.g. Boss.JUMP_FORCE)
     */
    public void jump(float jumpForce) {
        vy = jumpForce;
    }

    /**
     * Cut Jump (Variable jump height).
     * @param cutOffRate The multiplier to reduce velocity (e.g. Boss.JUMP_CUTOFF_RATE)
     */
    public void cutJump(float cutOffRate) {
		vy *= cutOffRate;
    }

    /**
     * Initiates a roll/dodge.
     * @param durationFrames How long the roll lasts (e.g. Boss.DURATION_ROLL)
     * @param rollHeight The reduced hitbox height (e.g. Boss.HITBOX_H_ROLL)
     * @param normalHeight The normal hitbox height (to calculate offset)
     */
    public void startRoll(int durationFrames, float rollHeight, float normalHeight) {
        this.rollTimer = durationFrames;
        this.h = rollHeight;
        // Align feet: Move Y down by the difference in height
        this.y += (normalHeight - rollHeight); 
    }

    /**
     * Updates roll state.
     * @param rollSpeed The speed at which to roll (e.g. Boss.SPEED_ROLL)
     * @param normalHeight The height to restore to after rolling
     * @return true if still rolling, false if finished
     */
    public boolean updateRoll(float rollSpeed, float normalHeight) {
        // Locked movement in facing direction
        x += facing * rollSpeed;
        
        rollTimer--;
        
        if (rollTimer <= 0) {
            // End Roll: Restore Hitbox
            y -= (normalHeight - this.h); // Move Y up to align feet
            this.h = normalHeight;
            return false; 
        }
        return true;
    }

    public void checkBoundaries(float groundY, float mapWidth) {
        if (x < 0) x = 0;
        if (x + w > mapWidth) x = mapWidth - w;
        if (y < 0) y = 0;

        if (y + h >= groundY) {
            y = groundY - h;
            clearVY();
            isGrounded = true;
        } else {
            isGrounded = false;
        }
    }
	
	public void setFacing(int val) 
	{
		if(val == 1 || val == -1)
			facing = val;
	}

    public void clearVY() { vy = 0; }

    // --- Getters ---
    public float getX() { return x; }
    public float getY() { return y; }
    public float getW() { return w; }
    public float getH() { return h; }
    public int getFacing() { return facing; }
    public float getVy() { return vy; }
    public boolean isOnGround() { return isGrounded; }
    public boolean isRolling() { return rollTimer > 0; }
}
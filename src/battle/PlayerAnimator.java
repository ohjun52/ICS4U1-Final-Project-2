package battle;

import processing.core.PApplet;
import processing.core.PImage;
import battle.Player.PlayerState;

public class PlayerAnimator {

    private PApplet p;
	
	// --- IDLE Constants ---
	// Adjust this if the sprite offset
	private static final float OFFSET_Y_IDLE = 10f;
	private static final float OFFSET_X_IDLE = 6f;
	
	// Scale Factor
    private static final float SCALE_IDLE = 3.8f;

    // IMPORTANT: Set this to the width/height of a SINGLE frame in your image.
    private static final int FRAME_W_IDLE = 240; 
    private static final int FRAME_H_IDLE = 128; 
	private static final int FRAME_NUM_IDLE = 12; 
	
	// Animation Speed (Frames per switch, based on 60FPS)
    private static final int ANIM_SPEED_IDLE = 6; 
	
	// --- WALK Constants ---
	// Adjust this if the walking sprite floats or sinks
	private static final float OFFSET_Y_WALK = 10f; 
	private static final float OFFSET_X_WALK = 0f;
	private static final float SCALE_WALK = 3.8f;
	private static final int FRAME_W_WALK = 240; 
	private static final int FRAME_H_WALK = 128; 
	private static final int FRAME_NUM_WALK = 8; 
	private static final int ANIM_SPEED_WALK = 6;
	
	// --- RUN Constants ---
	// Adjust this if the running sprite floats or sinks
	private static final float OFFSET_Y_RUN = 10f; 
	private static final float OFFSET_X_RUN = 0f;
	private static final float SCALE_RUN = 3.8f;
	private static final int FRAME_W_RUN = 240; 
	private static final int FRAME_H_RUN = 128; 
	private static final int FRAME_NUM_RUN = 8;
	private static final int ANIM_SPEED_RUN = 3;
		
	// --- JUMP Constants ---
	// Adjust vertical offset for jumping
	private static final float OFFSET_Y_JUMP = 10f;
	private static final float OFFSET_X_JUMP = 0f;
	private static final float SCALE_JUMP = 3.8f;
	private static final int FRAME_W_JUMP = 240;
	private static final int FRAME_H_JUMP = 128;
	private static final int FRAME_NUM_JUMP = 4; 
	private static final int ANIM_SPEED_JUMP = 5;
	
	// --- FLOAT Constants ---
	// Adjust vertical offset for jumping
	private static final float OFFSET_Y_FLOAT = 10f;
	private static final float OFFSET_X_FLOAT = 0f;
	private static final float SCALE_FLOAT = 3.8f;
	private static final int FRAME_W_FLOAT = 240;
	private static final int FRAME_H_FLOAT = 128;
	private static final int FRAME_NUM_FLOAT = 3; 
	private static final int ANIM_SPEED_FLOAT = 12;

	// --- ROLL Constants ---
	// Rolling usually requires a lower offset to align with ground
	private static final float OFFSET_Y_ROLL = 8f; 
	private static final float OFFSET_X_ROLL = 0f;
	private static final float SCALE_ROLL = 3.8f;
	private static final int FRAME_W_ROLL = 240;
	private static final int FRAME_H_ROLL = 128;
	private static final int FRAME_NUM_ROLL = 4; 
	private static final int ANIM_SPEED_ROLL = 4;
	
	// --- ATTACK Constants ---
	// Adjust this if the walking sprite floats or sinks
	private static final float OFFSET_Y_ATTACK = 10f; 
	private static final float OFFSET_X_ATTACK = 0f;
	private static final float SCALE_ATTACK = 3.5f;
	private static final int FRAME_W_ATTACK = 240; 
	private static final int FRAME_H_ATTACK = 128; 
	private static final int FRAME_NUM_ATTACK = 5; 
	private static final int ANIM_SPEED_ATTACK = 3;
	
	// --- UP ATTACK Constants ---
	private static final float OFFSET_Y_U_ATTACK = 10f; 
	private static final float OFFSET_X_U_ATTACK = 0f;
	private static final float SCALE_U_ATTACK = 3.5f;
	private static final int FRAME_W_U_ATTACK = 240; // Check your sprite sheet width
	private static final int FRAME_H_U_ATTACK = 128; // Check your sprite sheet height
	private static final int FRAME_NUM_U_ATTACK = 4; // Check number of frames
	private static final int ANIM_SPEED_U_ATTACK = 3;

	// --- DOWN ATTACK Constants ---
	private static final float OFFSET_Y_D_ATTACK = 10f; 
	private static final float OFFSET_X_D_ATTACK = 0f;
	private static final float SCALE_D_ATTACK = 3.5f;
	private static final int FRAME_W_D_ATTACK = 240; 
	private static final int FRAME_H_D_ATTACK = 128; 
	private static final int FRAME_NUM_D_ATTACK = 4; 
	private static final int ANIM_SPEED_D_ATTACK = 3;
	
	// --- HEAL Constants ---
	// Adjust this if the walking sprite floats or sinks
	private static final float OFFSET_Y_HEAL = 10f; 
	private static final float OFFSET_X_HEAL = 6f;
	private static final float SCALE_HEAL = 3.8f;
	private static final int FRAME_W_HEAL = 240; 
	private static final int FRAME_H_HEAL = 128; 
	private static final int FRAME_NUM_HEAL = 12; 
	private static final int ANIM_SPEED_HEAL = 3;
	
	// --- HIT ---
    // Adjust offsets to align the hit sprite with the ground/hitbox
    private static final float OFFSET_Y_HIT = 10f; 
    private static final float OFFSET_X_HIT = 6f;
    private static final float SCALE_HIT = 3.8f;
    private static final int FRAME_W_HIT = 240; 
    private static final int FRAME_H_HIT = 128;
    private static final int FRAME_NUM_HIT = 1;
    private static final int ANIM_SPEED_HIT = 5;
	
	// --- [NEW] DEATH Constants ---
    // Adjust offsets to ensure the dead body lays on the ground correctly
    private static final float OFFSET_Y_DEATH = 10f; 
    private static final float OFFSET_X_DEATH = 0f;
    private static final float SCALE_DEATH = 3.8f;
    private static final int FRAME_W_DEATH = 240;
    private static final int FRAME_H_DEATH = 128;
    private static final int FRAME_NUM_DEATH = 10;
    private static final int ANIM_SPEED_DEATH = 12;

    // --- Animation Frames Storage ---
    private PImage[] idleSprites;
    private PImage[] walkSprites;
	private PImage[] runSprites;
	private PImage[] jumpSprites;
	private PImage[] rollSprites;
	private PImage[] floatSprites;
	private PImage[] attackSprites;
	private PImage[] uAttackSprites;
	private PImage[] dAttackSprites;
	private PImage[] healSprites;
	private PImage[] hitSprites;
	private PImage[] deathSprites;

    // --- Animation State ---
    private int animFrameIndex = 0;
    private int animTimer = 0;
	private PImage[] currentAnimRef = null;
    

    public PlayerAnimator(PApplet p) {
        this.p = p;
        loadAssets();
    }

    private void loadAssets() {
        PImage idleSheet = p.loadImage("player_image/Sprite Sheet/1 - Idle.png");
        idleSprites = extractFrames(idleSheet, FRAME_NUM_IDLE, FRAME_W_IDLE, FRAME_H_IDLE, SCALE_IDLE);
        
        PImage walkSheet = p.loadImage("player_image/Sprite Sheet/2 - Run.png");
        walkSprites = extractFrames(walkSheet, FRAME_NUM_WALK, FRAME_W_WALK, FRAME_H_WALK, SCALE_WALK);
		
        PImage runSheet = p.loadImage("player_image/Sprite Sheet/2 - Run.png"); 
        runSprites = extractFrames(runSheet, FRAME_NUM_RUN, FRAME_W_RUN, FRAME_H_RUN, SCALE_RUN);
		
        PImage jumpSheet = p.loadImage("player_image/Sprite Sheet/3 - Jump.png");
        jumpSprites = extractFrames(jumpSheet, FRAME_NUM_JUMP, FRAME_W_JUMP, FRAME_H_JUMP, SCALE_JUMP);

        PImage rollSheet = p.loadImage("player_image/Sprite Sheet/6 - dash.png");
        rollSprites = extractFrames(rollSheet, FRAME_NUM_ROLL, FRAME_W_ROLL, FRAME_H_ROLL, SCALE_ROLL);

        PImage floatSheet = p.loadImage("player_image/Sprite Sheet/5 - fall.png");
        floatSprites = extractFrames(floatSheet, FRAME_NUM_FLOAT, FRAME_W_FLOAT, FRAME_H_FLOAT, SCALE_FLOAT);
		
        PImage attackSheet = p.loadImage("player_image/Sprite Sheet/11 - attack 3.png");
        attackSprites = extractFrames(attackSheet, FRAME_NUM_ATTACK, FRAME_W_ATTACK, FRAME_H_ATTACK, SCALE_ATTACK);
		
		PImage uAttackSheet = p.loadImage("player_image/Sprite Sheet/7 - jump-up-attack.png");
		uAttackSprites = extractFrames(uAttackSheet, FRAME_NUM_U_ATTACK, FRAME_W_U_ATTACK, FRAME_H_U_ATTACK, SCALE_U_ATTACK);
		
		PImage dAttackSheet = p.loadImage("player_image/Sprite Sheet/8 - jump-down-attack.png");
		dAttackSprites = extractFrames(dAttackSheet, FRAME_NUM_D_ATTACK, FRAME_W_D_ATTACK, FRAME_H_D_ATTACK, SCALE_D_ATTACK);
		
		PImage healSheet = p.loadImage("player_image/Sprite Sheet/1 - Idle.png");
		healSprites = extractFrames(healSheet, FRAME_NUM_HEAL, FRAME_W_HEAL, FRAME_H_HEAL, SCALE_HEAL);
		
		PImage hitSheet = p.loadImage("player_image/Sprite Sheet/14 - hit.png");
        hitSprites = extractFrames(hitSheet, FRAME_NUM_HIT, FRAME_W_HIT, FRAME_H_HIT, SCALE_HIT);
		
		PImage deathSheet = p.loadImage("player_image/Sprite Sheet/15 - Death.png");
        deathSprites = extractFrames(deathSheet, FRAME_NUM_DEATH, FRAME_W_DEATH, FRAME_H_DEATH, SCALE_DEATH);
    }

    /**
     * Slices a horizontal sprite strip into individual frames.
     * @param strip The source image containing the animation strip.
     * @param count The number of frames to extract.
     * @return An array of PImage frames.
     */
    private PImage[] extractFrames(PImage strip, int count, int frameW, int frameH, float scale) {
        if (strip == null) return new PImage[0]; // Safety check

        PImage[] frames = new PImage[count];
        for (int i = 0; i < count; i++) {
            // Calculate X position for the current frame
            int srcX = i * frameW;
            // Y is always 0 since it's a single strip
            int srcY = 0; 
            
            // Get original frame
            PImage tempFrame = strip.get(srcX, srcY, frameW, frameH);
            
            // Resize immediately
            tempFrame.resize((int)(frameW * scale), (int)(frameH * scale));
            frames[i] = tempFrame;
        }
        return frames;
    }

    public void render(float x, float y, float w, float h, int facing, PlayerState state, int attackNum, boolean isMoving, boolean isHit) {
        p.pushStyle();
        p.imageMode(PApplet.CENTER);

        float centerX = x + w / 2;
        float centerY = y + h / 2;

        p.pushMatrix();
        p.translate(centerX, centerY);
        p.scale(facing, 1); 
		

        // --- Animation State Machine ---
		if (state == PlayerState.DEAD) {

             playAnimation(deathSprites, ANIM_SPEED_DEATH, OFFSET_X_DEATH, OFFSET_Y_DEATH);
        }
		else if (isHit) {
             playAnimation(hitSprites, ANIM_SPEED_HIT, OFFSET_X_HIT, OFFSET_Y_HIT);
        }
		else if (state == PlayerState.HEAL) {
			p.tint(50, 255, 150);
			playAnimation(healSprites, ANIM_SPEED_HEAL, OFFSET_X_HEAL, OFFSET_Y_HEAL);
			p.noTint();
		}
		else if (state ==  PlayerState.ATTACK){
			if(attackNum == 1) playAnimation(attackSprites, ANIM_SPEED_ATTACK, OFFSET_X_ATTACK, OFFSET_Y_ATTACK);
			if(attackNum == 2) playAnimation(uAttackSprites, ANIM_SPEED_U_ATTACK, OFFSET_X_U_ATTACK, OFFSET_Y_U_ATTACK);
			if(attackNum == 3) playAnimation(dAttackSprites, ANIM_SPEED_D_ATTACK, OFFSET_X_D_ATTACK, OFFSET_Y_D_ATTACK);
		}
		else if (state == PlayerState.ROLL) {
            playAnimation(rollSprites, ANIM_SPEED_ROLL, OFFSET_X_ROLL, OFFSET_Y_ROLL);
        }
		else if (state == PlayerState.FLOAT){
			playAnimation(floatSprites, ANIM_SPEED_FLOAT, OFFSET_X_FLOAT, OFFSET_Y_FLOAT);
		}
        else if (state == PlayerState.AIR) {
            playAnimation(jumpSprites, ANIM_SPEED_JUMP, OFFSET_X_JUMP, OFFSET_Y_JUMP);
        }
        else if (state == PlayerState.RUN  && isMoving) {
             playAnimation(runSprites, ANIM_SPEED_RUN, OFFSET_X_RUN, OFFSET_Y_RUN);
        }
        else if (state == PlayerState.NORMAL && isMoving) {
            playAnimation(walkSprites, ANIM_SPEED_WALK, OFFSET_X_WALK, OFFSET_Y_WALK);
        }
        else {
            playAnimation(idleSprites, ANIM_SPEED_IDLE, OFFSET_X_IDLE, OFFSET_Y_IDLE);
        }

        p.popMatrix();
        p.popStyle();
    }

    /**
     * Plays the animation from the provided array.
     */
    private void playAnimation(PImage[] frames, int speed, float offsetX, float offsetY) {
		if (frames == null || frames.length == 0) return;
		
		if (frames != currentAnimRef) {
            animFrameIndex = 0;
            animTimer = 0;
            currentAnimRef = frames; // update Anim
        }

        // Reset index if it goes out of bounds (safety for switching anims)
        if (animFrameIndex >= frames.length) animFrameIndex = 0;

        // Draw current frame
        p.image(frames[animFrameIndex], offsetX, offsetY);

        // Update Timer
        animTimer++;
        if (animTimer >= speed) {
            animTimer = 0;
            animFrameIndex++;
            if (animFrameIndex >= frames.length) {
                if (currentAnimRef == deathSprites) animFrameIndex = frames.length - 1;
				else animFrameIndex = 0;
            }
        }
    }
	
}
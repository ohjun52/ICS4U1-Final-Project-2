package battle;

import processing.core.PApplet;
import processing.core.PImage;
import battle.Boss.BossState;

public class BossAnimator {

    private PApplet p;

    // ==========================================
    // 1. Animation Constants (CONFIG HERE)
    // ==========================================
    // IMPORTANT: Adjust FRAME_W/H to the size of a SINGLE frame in your sprite sheet.
    
    // --- IDLE ---
    private static final float OFFSET_Y_IDLE = -80f;
    private static final float OFFSET_X_IDLE = 0f;
    private static final float SCALE_IDLE = 6f; // Boss might be larger
    private static final int FRAME_W_IDLE = 90;  // Example width
    private static final int FRAME_H_IDLE = 64;  // Example height
    private static final int FRAME_NUM_IDLE = 8;  
    private static final int ANIM_SPEED_IDLE = 8; 

    // --- RUN / MOVE (Used for PREP_SMASH) ---
    private static final float OFFSET_Y_RUN = -80f;
    private static final float OFFSET_X_RUN = 0f;
    private static final float SCALE_RUN = 6f;
    private static final int FRAME_W_RUN = 90;
    private static final int FRAME_H_RUN = 64;
    private static final int FRAME_NUM_RUN = 10;
    private static final int ANIM_SPEED_RUN = 4;

    // --- CHARGE (Used for CHARGING) ---
    private static final float OFFSET_Y_CHARGE = -80f;
    private static final float OFFSET_X_CHARGE = 0f;
    private static final float SCALE_CHARGE = 6.0f;
    private static final int FRAME_W_CHARGE = 90;
    private static final int FRAME_H_CHARGE = 64;
    private static final int FRAME_NUM_CHARGE = 10;
    private static final int ANIM_SPEED_CHARGE = 2;

    // --- JUMP (Used for JUMP_SMASH) ---
    private static final float OFFSET_Y_JUMP = -80f;
    private static final float OFFSET_X_JUMP = 0f;
    private static final float SCALE_JUMP = 6.0f;
    private static final int FRAME_W_JUMP = 90;
    private static final int FRAME_H_JUMP = 64;
    private static final int FRAME_NUM_JUMP = 8;
    private static final int ANIM_SPEED_JUMP = 4;

    // --- FALL (Used for FALL_SMASH) ---
    private static final float OFFSET_Y_FALL = -80f;
    private static final float OFFSET_X_FALL = 0f;
    private static final float SCALE_FALL = 6.0f;
    private static final int FRAME_W_FALL = 90;
    private static final int FRAME_H_FALL = 64;
    private static final int FRAME_NUM_FALL = 8;
    private static final int ANIM_SPEED_FALL = 4;

    // --- SMASH / ATTACK (Used for RECOVER_SMASH) ---
    private static final float OFFSET_Y_SMASH = -80f;
    private static final float OFFSET_X_SMASH = 0f;
    private static final float SCALE_SMASH = 6.0f;
    private static final int FRAME_W_SMASH = 90;
    private static final int FRAME_H_SMASH = 64;
    private static final int FRAME_NUM_SMASH = 11;
    private static final int ANIM_SPEED_SMASH = 3;

    // --- HIT ---
    private static final float OFFSET_Y_HIT = -80f;
    private static final float OFFSET_X_HIT = 0f;
    private static final float SCALE_HIT = 6.0f;
    private static final int FRAME_W_HIT = 90;
    private static final int FRAME_H_HIT = 64;
    private static final int FRAME_NUM_HIT = 4; 
    private static final int ANIM_SPEED_HIT = 3;

    // --- DEATH ---
    private static final float OFFSET_Y_DEATH = -80f;
    private static final float OFFSET_X_DEATH = 0f;
    private static final float SCALE_DEATH = 6.0f;
    private static final int FRAME_W_DEATH = 90;
    private static final int FRAME_H_DEATH = 64;
    private static final int FRAME_NUM_DEATH = 12; 
    private static final int ANIM_SPEED_DEATH = 10;

    // ==========================================
    // 2. Storage
    // ==========================================
    
    private PImage[] idleSprites;
    private PImage[] runSprites;
    private PImage[] chargeSprites;
    private PImage[] jumpSprites;
    private PImage[] fallSprites;
    private PImage[] smashSprites;
    private PImage[] hitSprites;
    private PImage[] deathSprites;

    // --- Animation State ---
    private int animFrameIndex = 0;
    private int animTimer = 0;
    private PImage[] currentAnimRef = null;

    // ==========================================
    // 3. Constructor & Loading
    // ==========================================

    public BossAnimator(PApplet p) {
        this.p = p;
        loadAssets();
    }

    private void loadAssets() {
        // TODO: Replace these file paths with your actual Boss assets
        
        PImage idleSheet = p.loadImage("boss_image/Golem_1_idle.png");
        idleSprites = extractFrames(idleSheet, FRAME_NUM_IDLE, FRAME_W_IDLE, FRAME_H_IDLE, SCALE_IDLE);

        PImage runSheet = p.loadImage("boss_image/Golem_1_walk.png");
        runSprites = extractFrames(runSheet, FRAME_NUM_RUN, FRAME_W_RUN, FRAME_H_RUN, SCALE_RUN);

        // If you don't have a specific charge anim, reuse Run or Attack
        PImage chargeSheet = p.loadImage("boss_image/Golem_1_walk.png"); 
        chargeSprites = extractFrames(chargeSheet, FRAME_NUM_CHARGE, FRAME_W_CHARGE, FRAME_H_CHARGE, SCALE_CHARGE);

        PImage jumpSheet = p.loadImage("boss_image/Golem_1_idle.png");
        jumpSprites = extractFrames(jumpSheet, FRAME_NUM_JUMP, FRAME_W_JUMP, FRAME_H_JUMP, SCALE_JUMP);

        PImage fallSheet = p.loadImage("boss_image/Golem_1_idle.png");
        fallSprites = extractFrames(fallSheet, FRAME_NUM_FALL, FRAME_W_FALL, FRAME_H_FALL, SCALE_FALL);

        PImage smashSheet = p.loadImage("boss_image/Golem_1_attack.png");
        smashSprites = extractFrames(smashSheet, FRAME_NUM_SMASH, FRAME_W_SMASH, FRAME_H_SMASH, SCALE_SMASH);

        PImage hitSheet = p.loadImage("boss_image/Golem_1_hurt.png");
        hitSprites = extractFrames(hitSheet, FRAME_NUM_HIT, FRAME_W_HIT, FRAME_H_HIT, SCALE_HIT);

        PImage deathSheet = p.loadImage("boss_image/Golem_1_die.png");
        deathSprites = extractFrames(deathSheet, FRAME_NUM_DEATH, FRAME_W_DEATH, FRAME_H_DEATH, SCALE_DEATH);
    }

    /**
     * Helper to slice sprite sheets (Same logic as PlayerAnimator)
     */
    private PImage[] extractFrames(PImage strip, int count, int frameW, int frameH, float scale) {
        if (strip == null) return new PImage[0]; 

        PImage[] frames = new PImage[count];
        for (int i = 0; i < count; i++) {
            int srcX = i * frameW;
            int srcY = 0; 
            PImage tempFrame = strip.get(srcX, srcY, frameW, frameH);
            tempFrame.resize((int)(frameW * scale), (int)(frameH * scale));
            frames[i] = tempFrame;
        }
        return frames;
    }

    // ==========================================
    // 4. Render / Update
    // ==========================================

    public void render(float x, float y, float w, float h, int facing, BossState state, boolean isHit) {
        p.pushStyle();
        p.imageMode(PApplet.CENTER);

        // Center calculation
        float centerX = x + w / 2;
        float centerY = y + h / 2;

        p.pushMatrix();
        p.translate(centerX, centerY);
        p.scale(facing, 1); // Flip based on facing direction (1 or -1)

        // --- Priority 1: Death ---
        if (state == BossState.DEAD) {
            playAnimation(deathSprites, ANIM_SPEED_DEATH, OFFSET_X_DEATH, OFFSET_Y_DEATH);
        }
        // --- Priority 2: Hit Stun ---
        else if (isHit) {
            playAnimation(hitSprites, ANIM_SPEED_HIT, OFFSET_X_HIT, OFFSET_Y_HIT);
        }
        // --- Priority 3: State Machine Actions ---
        else {
            switch (state) {
                // Charge Attack Flow
                case PREPARING:
                    // Usually an idle growl or windup. Reuse Idle or specific windup anim.
                    playAnimation(idleSprites, ANIM_SPEED_IDLE, OFFSET_X_IDLE, OFFSET_Y_IDLE);
                    break;
					
                case CHARGING:
                    playAnimation(chargeSprites, ANIM_SPEED_CHARGE, OFFSET_X_CHARGE, OFFSET_Y_CHARGE);
                    break;
					
                case RECOVERING:
                    // Stunned after hitting wall. Reuse Hit or Idle.
                    playAnimation(idleSprites, ANIM_SPEED_IDLE, OFFSET_X_IDLE, OFFSET_Y_IDLE);
                    break;

                // Smash Attack Flow
                case PREP_SMASH:
                    // Running towards player
                    playAnimation(runSprites, ANIM_SPEED_RUN, OFFSET_X_RUN, OFFSET_Y_RUN);
                    break;
					
                case JUMP_SMASH:
                    playAnimation(jumpSprites, ANIM_SPEED_JUMP, OFFSET_X_JUMP, OFFSET_Y_JUMP);
                    break;
					
                case FALL_SMASH:
                    playAnimation(fallSprites, ANIM_SPEED_FALL, OFFSET_X_FALL, OFFSET_Y_FALL);
                    break;
					
                case RECOVER_SMASH:
                    // The actual slam impact
                    playAnimation(smashSprites, ANIM_SPEED_SMASH, OFFSET_X_SMASH, OFFSET_Y_SMASH);
                    break;

                // Default
                case IDLE:
                    playAnimation(idleSprites, ANIM_SPEED_IDLE, OFFSET_X_IDLE, OFFSET_Y_IDLE);
                    break;
            }
        }

        p.popMatrix();
        p.popStyle();
    }

    /**
     * Logic to play animation frames (Same logic as PlayerAnimator)
     */
    private void playAnimation(PImage[] frames, int speed, float offsetX, float offsetY) {
        if (frames == null || frames.length == 0) return;
        
        // Detect animation switch
        if (frames != currentAnimRef) {
            animFrameIndex = 0;
            animTimer = 0;
            currentAnimRef = frames; 
        }

        // Loop protection
        if (animFrameIndex >= frames.length) animFrameIndex = 0;

        // Draw
        p.image(frames[animFrameIndex], offsetX, offsetY);

        // Update Frame
        animTimer++;
        if (animTimer >= speed) {
            animTimer = 0;
            animFrameIndex++;
            
            // Loop Handling
            if (animFrameIndex >= frames.length) {
                // Optional: For Dead state, you might want to stop at the last frame
                // instead of looping. Example:
                if (currentAnimRef == deathSprites) animFrameIndex = frames.length - 1;
				else animFrameIndex = 0;
            }
        }
    }
}
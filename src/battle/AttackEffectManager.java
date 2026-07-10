package battle;

import processing.core.PApplet;
import processing.core.PImage;
import java.util.HashMap;

public class AttackEffectManager {

    private PApplet p;
    
    // Store loaded frames: Key = Attack ID, Value = Frame Array
    private HashMap<Integer, PImage[]> effectSprites;
    
    // Store config for rendering: Key = Attack ID
    private HashMap<Integer, EffectConfig> effectConfigs;

    // --- Inner Class: Configuration Container ---
    private class EffectConfig {
        int frameW, frameH;      // Width/Height of a single frame
        int frames;              // Total frame count
        int speed;               // Animation speed (frames per switch)
        float scale;             // Scale factor
        float offsetX, offsetY;  // Position offset

        EffectConfig(int fw, int fh, int frames, int speed, float scale, float ox, float oy) {
            this.frameW = fw;
            this.frameH = fh;
            this.frames = frames;
            this.speed = speed;
            this.scale = scale;
            this.offsetX = ox;
            this.offsetY = oy;
        }
    }

    public AttackEffectManager(PApplet p) {
        this.p = p;
        this.effectSprites = new HashMap<>();
        this.effectConfigs = new HashMap<>();
        
        // Load and Parse everything from AttackList directly
        loadAssets();
    }

    // ==========================================
    // 1. Resource Loading & Parsing
    // ==========================================
    private void loadAssets() {
        // Iterate through the data array defined in AttackList.
        // Expected Structure:
        // [0] ID, [1] Path, [2] W, [3] H, [4] Frames, [5] Speed, [6] Scale, [7] OffX, [8] OffY
        
        for (String[] entry : AttackList.EFFECT_DATA) { // Ensure AttackList has this array name
            try {
                // 1. Basic Validation
                if (entry.length < 9) {
                    System.out.println("Warning: Effect data incomplete for ID " + entry[0]);
                    continue;
                }
                
                int id = Integer.parseInt(entry[0]);
                String path = entry[1];

                // Skip if no path provided (no effect for this attack)
                if (path == null || path.isEmpty()) continue;

                // 2. Parse Configuration Parameters
                int fW = Integer.parseInt(entry[2]);
                int fH = Integer.parseInt(entry[3]);
                int framesCount = Integer.parseInt(entry[4]);
                int speed = Integer.parseInt(entry[5]);
                float scale = Float.parseFloat(entry[6]);
                float offX = Float.parseFloat(entry[7]);
                float offY = Float.parseFloat(entry[8]);

                // Create and store config object
                EffectConfig conf = new EffectConfig(fW, fH, framesCount, speed, scale, offX, offY);
                effectConfigs.put(id, conf);

                // 3. Load Image & Slice Frames
                PImage sheet = p.loadImage(path);
                if (sheet != null) {
                    PImage[] frames = extractFrames(sheet, conf);
                    effectSprites.put(id, frames);
                } else {
                    System.out.println("Error: Failed to load effect image at " + path);
                }

            } catch (NumberFormatException e) {
                System.out.println("Error parsing numeric data in AttackList for effect: " + entry[1]);
            } catch (Exception e) {
                System.out.println("Unknown error loading effect: " + e.getMessage());
            }
        }
    }

    /**
     * Helper to slice a sprite sheet into individual frames based on config.
     */
    private PImage[] extractFrames(PImage strip, EffectConfig conf) {
        PImage[] frames = new PImage[conf.frames];
        
        for (int i = 0; i < conf.frames; i++) {
            int srcX = i * conf.frameW;
            
            // Boundary check to prevent crashing if config doesn't match image size
            if (srcX + conf.frameW > strip.width) {
                System.out.println("Warning: Sprite sheet too small for defined frames.");
                break; 
            }
            
            PImage img = strip.get(srcX, 0, conf.frameW, conf.frameH);
            
            // Resize immediately to save performance during render
            if (conf.scale != 1.0f) {
                img.resize((int)(conf.frameW * conf.scale), (int)(conf.frameH * conf.scale));
            }
            
            frames[i] = img;
        }
        return frames;
    }

    // ==========================================
    // 2. Rendering
    // ==========================================
    
    /**
     * Renders the effect at the specified position.
     * @param id The attack ID (matches AttackData.num)
     * @param x Hitbox X
     * @param y Hitbox Y
     * @param w Hitbox Width
     * @param h Hitbox Height
     * @param currentTimer Remaining time of the attack
     * @param maxDuration Total duration of the attack
     * @param facing Direction (1 or -1)
     */
    public void render(int id, float x, float y, float w, float h, int currentTimer, int maxDuration, int facing) {
        // Check if we have assets for this ID
        if (!effectSprites.containsKey(id) || !effectConfigs.containsKey(id)) return;
        
        PImage[] frames = effectSprites.get(id);
        EffectConfig conf = effectConfigs.get(id);
        
        if (frames == null || frames.length == 0) return;

        // Calculate animation frame index
        // timeElapsed = how long the attack has been active
        int timeElapsed = maxDuration - currentTimer;
        
        // Calculate index: (elapsed / speed) % total_frames
        int frameIndex = (timeElapsed / conf.speed) % conf.frames; 

        // --- Draw ---
        p.pushStyle();
        p.imageMode(PApplet.CENTER);
        p.pushMatrix();
        
        // Calculate center position
        float centerX = x + w / 2;
        float centerY = y + h / 2;
        
        // Flip offset X based on facing direction
        float finalOffX = (facing == 1) ? conf.offsetX : -conf.offsetX;

        // Apply transformations
        p.translate(centerX + finalOffX, centerY + conf.offsetY);
        p.scale(facing, 1); 
        
        // Render current frame
        if (frameIndex < frames.length && frames[frameIndex] != null) {
            p.image(frames[frameIndex], 0, 0);
        }
        
        p.popMatrix();
        p.popStyle();
    }
}
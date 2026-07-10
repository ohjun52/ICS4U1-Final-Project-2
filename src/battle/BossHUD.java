package battle;

import processing.core.PApplet;

public class BossHUD {

    private PApplet p;

    // ==========================================
    // CONFIGURATION (Static Constants)
    // ==========================================
    
    // Bar Dimensions
    private static final float BAR_WIDTH = 800f;  // Width of the health bar
    private static final float BAR_HEIGHT = 20f;  // Height of the health bar
    
    // Positioning (Top margin)
    private static final float MARGIN_TOP = 1000f;  // Distance from the top of the screen
    
    // Colors (R, G, B)
    private static final int COLOR_BG = 50;       // Dark gray for background
    private static final int COLOR_FILL = 0xFFC82020; // Red for health (Hex format ARGB)
    private static final int COLOR_BORDER = 0;  // White border
    
    public BossHUD(PApplet p) {
        this.p = p;
    }

    /**
     * Draws the Boss Health Bar centered at the top of the screen.
     * @param boss The BossProperty object containing HP data.
     */
    public void display(BossProperty boss) {
        if (boss == null || boss.isDead()) return; // Don't draw if dead or null

        p.pushStyle();
        p.pushMatrix();
        
        // IMPORTANT: Reset matrix to draw on "screen space" (HUD layer), 
        // ignoring any camera/translation applied to the game world.
        p.resetMatrix(); 

        // 1. Calculate Positioning (Always Centered)
        float x = (p.width - BAR_WIDTH) / 2;
        float y = MARGIN_TOP;

        // 2. Draw Background (Empty Bar)
        p.noStroke();
        p.fill(COLOR_BG);
        p.rect(x, y, BAR_WIDTH, BAR_HEIGHT);

        // 3. Draw Foreground (Current HP)
        // Calculate width based on HP percentage
        float hpPercent = PApplet.constrain(boss.getHp() / BossProperty.MAX_HP, 0, 1);
        float currentBarWidth = BAR_WIDTH * hpPercent;

        p.fill(COLOR_FILL);
        p.rect(x, y, currentBarWidth, BAR_HEIGHT);

        // 4. Draw Border (Optional, for better visibility)
        p.stroke(COLOR_BORDER);
        p.strokeWeight(2);
        p.noFill();
        p.rect(x, y, BAR_WIDTH, BAR_HEIGHT);

        p.popMatrix();
        p.popStyle();
    }

    /**
     * Displays exact HP numeric values in the bottom-right corner for debugging.
     * @param boss The BossProperty object.
     */
    public void displayDebug(BossProperty boss) {
        if (boss == null) return;

        p.pushStyle();
        p.pushMatrix();
        p.resetMatrix(); // Ensure it draws on screen space

        p.fill(255); // White text
        p.textSize(16);
        p.textAlign(PApplet.RIGHT, PApplet.BOTTOM);

        // Format: "HP: 500 / 1000"
        String debugText = String.format("BOSS HP: %.0f / %.0f", boss.getHp(), BossProperty.MAX_HP);
        
        // Draw at bottom right with small padding
        p.text(debugText, p.width - 10, p.height - 10);

        p.popMatrix();
        p.popStyle();
    }
}
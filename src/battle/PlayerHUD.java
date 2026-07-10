package battle;

import processing.core.PApplet;

/**
 * Handles the Heads-Up Display (UI) for the player.
 */
public class PlayerHUD {

    private PApplet p;

    // --- Layout Config (Bars) ---
    public static final float HUD_X = 20f;
    public static final float HUD_Y = 20f;
    public static final float BAR_WIDTH = 450f;
    public static final float BAR_HEIGHT = 20f;
    public static final float BAR_SPACING = 10f;

    // --- Color Config ---
    public static final int[] COLOR_BG = {50, 50, 50};
    
    // 1. HP (Red)
    public static final int[] COLOR_HP = {220, 40, 40};       
    
    // 2. MP (Blue)
    public static final int[] COLOR_MP = {40, 100, 240};  
    public static final int[] COLOR_MP_FULL = {100, 200, 255}; 
    
    // 3. SP (Green)
    public static final int[] COLOR_SP = {40, 220, 100}; 

    public PlayerHUD(PApplet p) {
        this.p = p;
    }

    /**
     * Method 1: Renders the visual bars (HP, MP, SP).
     */
    public void displayHUD(PlayerProperty props) {
        p.pushStyle();
        p.pushMatrix();
        p.resetMatrix(); 

        p.noStroke();
        float currentY = HUD_Y;

        // 1. HP Bar (Red)
        drawBar(currentY, props.getCurrentHealth(), PlayerProperty.MAX_HP, COLOR_HP);
        currentY += BAR_HEIGHT + BAR_SPACING;

        // 2. MP Bar (Blue) - Uses Heal Charges logic
        int[] mpColor = props.canHeal() ? COLOR_MP_FULL : COLOR_MP;
        drawBar(currentY, props.getHealCharges(), PlayerProperty.MAX_HEAL_CHARGES, mpColor);
        currentY += BAR_HEIGHT + BAR_SPACING;

        // 3. SP Bar (Green) - Uses Stamina logic
        drawBar(currentY, props.getCurrentStamina(), PlayerProperty.MAX_SP, COLOR_SP);

        p.popMatrix();
        p.popStyle();
    }

    /**
     * Method 2: Renders debug text in top-right corner.
     */
    public void displayDebug(PlayerProperty props, Player.PlayerState state) {
        p.pushStyle();
        p.pushMatrix();
        p.resetMatrix();

        float debugX = p.width - 20;
        float debugY = 20;
        float lineHeight = 15;

        p.fill(255);
        p.textSize(12);
        p.textAlign(PApplet.RIGHT, PApplet.TOP);

        // Line 1: State
        p.text("STATE: " + state.toString(), debugX, debugY);
        
        // Line 2: HP
        debugY += lineHeight;
        p.text("HP: " + (int)props.getCurrentHealth() + " / " + (int)PlayerProperty.MAX_HP, debugX, debugY);

        // Line 3: MP (Charge)
        debugY += lineHeight;
        String mpText = "MP: " + props.getHealCharges(); // Display as count (e.g., MP: 3)
        if (props.canHeal()) mpText += " [MAX]";
        p.text(mpText, debugX, debugY);

        // Line 4: SP (Stamina)
        debugY += lineHeight;
        p.text("SP: " + (int)props.getCurrentStamina() + " / " + (int)PlayerProperty.MAX_SP, debugX, debugY);

        p.popMatrix();
        p.popStyle();
    }

    // Helper for drawing bars
    private void drawBar(float y, float current, float max, int[] color) {
        p.fill(COLOR_BG[0], COLOR_BG[1], COLOR_BG[2]);
        p.rect(HUD_X, y, BAR_WIDTH, BAR_HEIGHT); 

        if (max > 0) {
            float ratio = current / max;
            if (ratio < 0) ratio = 0;
            if (ratio > 1) ratio = 1;

            p.fill(color[0], color[1], color[2]);
            p.rect(HUD_X, y, BAR_WIDTH * ratio, BAR_HEIGHT);
        }
    }
}
package battle;

/**
 * Handles the continuous logic updates for Boss states.
 * This class focuses on "How to act" during a state, not "When to switch" states.
 */
public class BossBehavior {

    // ==========================================
    // Logic Handlers (Per-frame updates)
    // ==========================================

    /**
     * Calculates the facing direction based on player position.
     * @return 1 (Right) or -1 (Left)
     */
    public int handleIdleTracking(float playerX, float selfX) {
        if (playerX > selfX) {
            return 1;
        } else {
            return -1;
        }
    }

    /**
     * Executes the charging movement logic.
     * Moves the boss and checks for wall collisions.
     * @return true if a wall was hit, false otherwise.
     */
    public boolean handleChargingMovement(MovementController movement, float speed, int facing, float mapWidth) {
        // 1. Calculate movement direction
        boolean moveLeft = (facing == -1);
        boolean moveRight = (facing == 1);
        
        // 2. Apply movement
        movement.moveX(speed, moveLeft, moveRight);
        
        // 3. Check for wall collision
        if (moveLeft && movement.getX() <= 0) return true;
        if (moveRight && (movement.getX() + movement.getW() >= mapWidth)) return true;
        
        return false;
    }

    /**
     * Moves the Boss towards a specific target X coordinate.
     * @param targetX The destination X coordinate.
     * @param speed The movement speed.
     * @return true if arrived at target (within margin of error), false if still moving.
     */
    public boolean handleMoveToTarget(MovementController movement, float targetX, float speed) {
        float bossLeft = movement.getX();
        float bossRight = movement.getX() + movement.getW();
        
        // 1. 判定：如果目标点在碰撞箱范围内，视为到达
        //    (targetX >= 左边缘 且 targetX <= 右边缘)
        if (targetX >= bossLeft && targetX <= bossRight) {
            return true;
        }

        // 2. 移动方向判断
        // 如果目标在 Boss 右边缘的右边 -> 向右移
        boolean right = targetX > bossRight;
        // 如果目标在 Boss 左边缘的左边 -> 向左移
        boolean left = targetX < bossLeft;
        
        movement.moveX(speed, left, right);
        return false;
    }
}
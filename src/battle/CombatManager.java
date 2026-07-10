package battle;

import processing.core.PApplet;
import java.util.ArrayList;
import java.util.Iterator;

public class CombatManager {
    
    private PApplet p;
	private AttackEffectManager effectManager;
	
	private ArrayList<ActiveAttack> activeAttacks;
	
	private class ActiveAttack {
        AttackData data; // 引用原始配置数据
        float hx, hy;    // 当前位置
        float vx, vy;    // 当前速度
        int timer;       // 剩余持续时间

        ActiveAttack(AttackData data, float startX, float startY, float vx, float vy) {
            this.data = data;
            this.hx = startX;
            this.hy = startY;
            this.vx = vx;
            this.vy = vy;
            this.timer = data.duration;
        }

        void update() {
            hx += vx;
            hy += vy;
            timer--;
        }
    }

    public CombatManager(PApplet p) {
        this.p = p;
		this.effectManager = new AttackEffectManager(p);
		this.activeAttacks = new ArrayList<>();
    }

    /**
     * Triggers an attack using specific AttackData.
     * Calculates initial position and sets velocity based on facing direction.
     */
    public void startAttack(float x, float y, float w, float h, int facing, AttackData data)	{
        // --- 1. Calculate Initial Position (Start Point) ---
        
        // Calculate Y: Player Center + OffsetY
        // (Centering logic: py + ph/2 - attackH/2 + specificOffset)
        float startY = (y + h / 2) - (data.h / 2) + data.offsetY;

        // Calculate X based on facing direction
		float startX;
        if (facing == 1) startX = x + w + data.offsetX;
        else startX = x - data.w - data.offsetX;
        
        // --- 2. Calculate Velocity (Movement) ---
        float vx = (facing == 1) ? data.vx : -data.vx;
        float vy = data.vy; 
		
		activeAttacks.add(new ActiveAttack(data, startX, startY, vx, vy));
    }

    public void update() {
        Iterator<ActiveAttack> it = activeAttacks.iterator();
        while (it.hasNext()) {
            ActiveAttack atk = it.next();
            atk.update();
            
            // 移除超时的攻击
            if (atk.timer <= 0) {
                it.remove();
            }
        }
    }

    public void display() {
		// debug	
//        p.pushStyle();
//        p.noFill();
//        p.stroke(255, 100, 0); // 橙红色
//        p.strokeWeight(3);
//        
//        for (ActiveAttack atk : activeAttacks) {
//            p.rect(atk.hx, atk.hy, atk.data.w, atk.data.h);
//        }
//        p.popStyle();
		
		for (ActiveAttack atk : activeAttacks) {
			// 计算当前朝向：如果 vx > 0 则为 1，否则为 -1
			int facing = (atk.vx >= 0) ? 1 : -1;

			effectManager.render(
				atk.data.num,
				atk.hx, atk.hy,
				atk.data.w, atk.data.h,
				atk.timer,
				atk.data.duration,
				facing
			);
		}
    }
	
	/**
     * Modified Collision Check
     * Checks ALL active hitboxes and returns the one with the HIGHEST damage.
     */
    public AttackData checkCollision(float tx, float ty, float tw, float th) {
        AttackData bestHit = null;

        for (ActiveAttack atk : activeAttacks) {
            // Check intersection
            if (rectCollision(tx, ty, tw, th, atk.hx, atk.hy, atk.data.w, atk.data.h)) {
                
                // Logic: If we haven't found a hit yet, OR this hit deals more damage than the previous best
                if (bestHit == null || atk.data.damage > bestHit.damage) {
                    bestHit = atk.data;
                }
            }
        }
        
        return bestHit; // Returns null if no collision, or the highest damage attack found
    }
	
	// AABB 矩形碰撞辅助方法
    private boolean rectCollision(float x1, float y1, float w1, float h1, float x2, float y2, float w2, float h2) {
        return (x1 < x2 + w2 && x1 + w1 > x2 && y1 < y2 + h2 && y1 + h1 > y2);
    }
    
    /**
     * 强制清空所有攻击（例如 Boss 撞墙晕眩时消除判定框）
     */
    public void clear() {
        activeAttacks.clear();
    }

    /**
     * 是否有任何攻击正在进行
     */
    public boolean isActive() {
        return !activeAttacks.isEmpty();
    }
	
	/**
     * 获取第一个活跃攻击的编号 (AttackData.num)
     * 常用于判断当前正在播放什么攻击动画或音效
     * @return 攻击编号，如果没有活跃攻击则返回 0
     */
    public int getAttackNum() {
        if (!activeAttacks.isEmpty()) {
            return activeAttacks.get(0).data.num;
        }
        return 0;
    }
}
package io.github.aimony.soulsword;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

/**
 * 灵魂剑特效任务
 * 持续检查持有灵魂剑的玩家并播放特效
 *
 * @author Aimony
 * @since 2026-02-16
 */
public class SoulSwordEffectTask extends BukkitRunnable {

    @Override
    public void run() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            ItemStack item = player.getInventory().getItemInMainHand();
            
            if (SoulSwordUtil.isSoulSword(item)) {
                int souls = SoulSwordUtil.getKillCount(item);
                if (souls > 0) {
                    playEffects(player, souls);
                }
            }
        }
    }

    private void playEffects(Player player, int souls) {
        Location loc = player.getLocation().add(0, 1, 0);
        
        // 根据灵魂数量调整粒子数量和范围
        int count = Math.min(10, 1 + (souls / 10));
        double offset = Math.min(0.5, 0.1 + (souls * 0.01));
        
        player.getWorld().spawnParticle(
                Particle.SOUL_FIRE_FLAME, 
                loc, 
                count, 
                offset, 
                offset, 
                offset, 
                0.01
        );
        
        // 灵魂越多，偶尔播放特殊粒子
        if (souls >= 50 && Math.random() < 0.1) {
            player.getWorld().spawnParticle(
                    Particle.SOUL,
                    loc,
                    2,
                    0.5,
                    0.5,
                    0.5,
                    0.05
            );
        }
    }
}

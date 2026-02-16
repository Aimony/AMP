package io.github.aimony.soulsword;

import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Random;

/**
 * 灵魂剑交互监听器
 * 处理吸血和主动技能
 *
 * @author Aimony
 * @since 2026-02-16
 */
public class SoulSwordListener implements Listener {

    private final Random random = new Random();

    @EventHandler
    public void onEntityDamage(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player)) {
            return;
        }

        Player player = (Player) event.getDamager();
        ItemStack weapon = player.getInventory().getItemInMainHand();

        if (!SoulSwordUtil.isSoulSword(weapon)) {
            return;
        }

        // 吸血逻辑
        // 10% 概率触发吸血
        if (random.nextDouble() < 0.1) {
            int souls = SoulSwordUtil.getKillCount(weapon);
            // 回复量: 1 + (灵魂数 * 0.05), 最大 5 点
            double healAmount = Math.min(5.0, 1.0 + (souls * 0.05));
            
            double originalHealth = player.getHealth();
            double maxHealth = player.getAttribute(org.bukkit.attribute.Attribute.GENERIC_MAX_HEALTH).getValue();
            
            if (originalHealth < maxHealth) {
                player.setHealth(Math.min(maxHealth, originalHealth + healAmount));
                
                // 特效
                player.getWorld().spawnParticle(Particle.HEART, player.getLocation().add(0, 2, 0), 3, 0.5, 0.5, 0.5);
                player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_BURP, 0.5f, 1.0f);
            }
        }
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getHand() != org.bukkit.inventory.EquipmentSlot.HAND) {
            return;
        }

        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack weapon = player.getInventory().getItemInMainHand();

        if (!SoulSwordUtil.isSoulSword(weapon)) {
            return;
        }

        // 主动技能: 灵魂释放
        int cost = 10;
        if (SoulSwordUtil.consumeSouls(weapon, cost)) {
            // 释放成功
            player.getWorld().spawnParticle(Particle.SOUL, player.getLocation(), 50, 2, 2, 2, 0.1);
            player.getWorld().playSound(player.getLocation(), Sound.ENTITY_WARDEN_SONIC_BOOM, 1.0f, 1.0f);
            
            // AOE 伤害
            double damage = 10.0 + (SoulSwordUtil.getKillCount(weapon) * 0.2); // 基础10 + 20%灵魂数
            for (Entity entity : player.getNearbyEntities(5, 5, 5)) {
                if (entity instanceof LivingEntity) {
                    ((LivingEntity) entity).damage(damage, player);
                }
            }
            
            player.sendMessage("§b§l⚡ 灵魂释放！");
        } else {
            // 灵魂不足
            player.sendActionBar(net.kyori.adventure.text.Component.text("§c灵魂不足！需要 " + cost + " 个灵魂"));
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0f, 0.5f);
        }
    }
}

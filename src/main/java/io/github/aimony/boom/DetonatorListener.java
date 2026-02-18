package io.github.aimony.boom;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 远程引爆器交互监听器
 * 处理引爆器物品的右键标记和左键引爆逻辑
 *
 * @author Aimony
 * @since 2026-02-16
 */
public class DetonatorListener implements Listener {

    /**
     * 标记数据：存储每个玩家标记的爆炸位置
     * key = 玩家 UUID, value = 标记位置信息
     */
    private static final Map<UUID, MarkedTarget> markedTargets = new HashMap<>();

    /**
     * 标记目标信息
     */
    private static class MarkedTarget {
        final Location location;
        final String targetName; // 方块名或玩家名
        final UUID targetPlayerUuid; // 如果标记的是玩家，则存储其 UUID
        final boolean destroyBlocks; // 是否破坏方块
        ArmorStand marker; // 标记点全息文字

        MarkedTarget(Location location, String targetName, UUID targetPlayerUuid, boolean destroyBlocks) {
            this.location = location;
            this.targetName = targetName;
            this.targetPlayerUuid = targetPlayerUuid;
            this.destroyBlocks = destroyBlocks;
        }
    }

    /**
     * 处理右键点击方块 —— 标记方块为爆炸点
     */
    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();

        // 只处理主手
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }

        // 检查手持物品是否为引爆器
        if (!DetonatorItem.isDetonator(player.getInventory().getItemInMainHand())) {
            return;
        }

        // 右键交互 —— 标记方块
        if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            event.setCancelled(true);
            Block block = event.getClickedBlock();
            if (block != null) {
                // 检查引爆器类型和潜行动作
                ItemStack item = player.getInventory().getItemInMainHand();
                boolean itemDestroyBlocks = DetonatorItem.shouldDestroyBlocks(item);
                boolean destroyBlocks = player.isSneaking() ? !itemDestroyBlocks : itemDestroyBlocks;
                markTarget(player, block.getLocation().add(0.5, 0.5, 0.5),
                        block.getType().name(), null, destroyBlocks);
            }
        }
        // 右键空气 —— 标记视线前方（raycast）
        else if (event.getAction() == Action.RIGHT_CLICK_AIR) {
            event.setCancelled(true);
            // 尝试通过射线追踪找到方块
            Block targetBlock = player.getTargetBlockExact(100);
            if (targetBlock != null) {
                // 检查引爆器类型和潜行动作
                ItemStack item = player.getInventory().getItemInMainHand();
                boolean itemDestroyBlocks = DetonatorItem.shouldDestroyBlocks(item);
                boolean destroyBlocks = player.isSneaking() ? !itemDestroyBlocks : itemDestroyBlocks;
                markTarget(player, targetBlock.getLocation().add(0.5, 0.5, 0.5),
                        targetBlock.getType().name(), null, destroyBlocks);
            } else {
                player.sendMessage(Component.text("§c未找到目标！请看向一个方块或玩家。"));
            }
        }
        // 左键 —— 引爆
        else if (event.getAction() == Action.LEFT_CLICK_AIR || event.getAction() == Action.LEFT_CLICK_BLOCK) {
            event.setCancelled(true);
            detonateTarget(player);
        }
    }

    /**
     * 处理右键点击实体 —— 标记玩家为爆炸点
     */
    @EventHandler
    public void onPlayerInteractEntity(PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();

        // 只处理主手
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }

        // 检查手持物品是否为引爆器
        if (!DetonatorItem.isDetonator(player.getInventory().getItemInMainHand())) {
            return;
        }

        event.setCancelled(true);

        Entity target = event.getRightClicked();
        if (target instanceof Player) {
            Player targetPlayer = (Player) target;
            // 检查引爆器类型和潜行动作
            ItemStack item = player.getInventory().getItemInMainHand();
            boolean itemDestroyBlocks = DetonatorItem.shouldDestroyBlocks(item);
            boolean destroyBlocks = player.isSneaking() ? !itemDestroyBlocks : itemDestroyBlocks;
            markTarget(player, targetPlayer.getLocation(),
                    targetPlayer.getName(), targetPlayer.getUniqueId(), destroyBlocks);
        } else {
            // 非玩家实体也允许标记
            ItemStack item = player.getInventory().getItemInMainHand();
            boolean itemDestroyBlocks = DetonatorItem.shouldDestroyBlocks(item);
            boolean destroyBlocks = player.isSneaking() ? !itemDestroyBlocks : itemDestroyBlocks;
            markTarget(player, target.getLocation(), target.getName(), null, destroyBlocks);
        }
    }

    /**
     * 标记目标
     * @param destroyBlocks 是否破坏方块
     */
    private void markTarget(Player player, Location location, String targetName, UUID targetPlayerUuid, boolean destroyBlocks) {
        // 清除旧标记
        clearMarker(player.getUniqueId());

        MarkedTarget target = new MarkedTarget(location.clone(), targetName, targetPlayerUuid, destroyBlocks);

        // 生成标记全息文字
        Location hologramLoc = location.clone().add(0, 2.0, 0);
        target.marker = location.getWorld().spawn(hologramLoc, ArmorStand.class, stand -> {
            stand.setVisible(false);
            stand.setGravity(false);
            stand.setMarker(true);
            stand.setSmall(false);
            stand.setCustomNameVisible(true);
            stand.customName(Component.text("☢ 标记爆炸点 ☢")
                    .color(NamedTextColor.RED)
                    .decoration(TextDecoration.BOLD, true));
            stand.setInvulnerable(true);
        });

        markedTargets.put(player.getUniqueId(), target);

        // 播放标记音效
        player.getWorld().playSound(location, Sound.BLOCK_NOTE_BLOCK_BELL, 1.0f, 1.5f);

        // 粒子效果标记
        player.getWorld().spawnParticle(Particle.VILLAGER_ANGRY, location.clone().add(0, 1, 0),
                5, 0.3, 0.3, 0.3, 0);

        // 发送反馈
        String displayName = targetPlayerUuid != null ? "玩家 " + targetName : "方块 " + targetName;
        String modeText = destroyBlocks ? "§c[破坏方块模式]" : "§7[不破坏方块]";
        player.sendMessage(Component.text("☢ ")
                .color(NamedTextColor.RED)
                .append(Component.text("已标记目标：")
                        .color(NamedTextColor.GOLD))
                .append(Component.text(displayName)
                        .color(NamedTextColor.YELLOW)
                        .decoration(TextDecoration.BOLD, true))
                .append(Component.text(" " + modeText + " §e— 左键引爆！")
                        .color(NamedTextColor.RED)));
    }

    /**
     * 引爆标记的目标
     */
    private void detonateTarget(Player player) {
        MarkedTarget target = markedTargets.get(player.getUniqueId());

        if (target == null) {
            player.sendMessage(Component.text("§c还没有标记任何目标！请先右键标记。"));
            return;
        }

        Location explosionLoc;

        // 如果标记的是玩家，使用该玩家的实时位置
        if (target.targetPlayerUuid != null) {
            Player targetPlayer = player.getServer().getPlayer(target.targetPlayerUuid);
            if (targetPlayer != null && targetPlayer.isOnline()) {
                explosionLoc = targetPlayer.getLocation();
            } else {
                player.sendMessage(Component.text("§c目标玩家已离线！标记已清除。"));
                clearMarker(player.getUniqueId());
                return;
            }
        } else {
            explosionLoc = target.location;
        }

        // 清除标记
        clearMarker(player.getUniqueId());

        // 执行爆炸（根据标记类型决定是否破坏方块）
        boolean destroyBlocks = target.destroyBlocks;
        ExplosionHandler.explodeAt(explosionLoc, player, destroyBlocks);

        // 额外效果
        explosionLoc.getWorld().spawnParticle(Particle.EXPLOSION_HUGE, explosionLoc, 3, 0.5, 0.5, 0.5, 0);
        explosionLoc.getWorld().spawnParticle(Particle.FLAME, explosionLoc, 80, 3, 3, 3, 0.15);
        explosionLoc.getWorld().spawnParticle(Particle.SMOKE_LARGE, explosionLoc, 40, 2, 2, 2, 0.1);

        // 发送反馈
        player.sendMessage(Component.text("💥 ")
                .color(NamedTextColor.RED)
                .decoration(TextDecoration.BOLD, true)
                .append(Component.text("引爆成功！目标: ")
                        .color(NamedTextColor.GOLD)
                        .decoration(TextDecoration.BOLD, false))
                .append(Component.text(target.targetName)
                        .color(NamedTextColor.YELLOW)
                        .decoration(TextDecoration.BOLD, true)));
    }

    /**
     * 清除标记的全息文字
     */
    private void clearMarker(UUID playerUuid) {
        MarkedTarget target = markedTargets.remove(playerUuid);
        if (target != null && target.marker != null && !target.marker.isDead()) {
            target.marker.remove();
        }
    }

    /**
     * 玩家退出时清理标记
     */
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        clearMarker(event.getPlayer().getUniqueId());
    }
}

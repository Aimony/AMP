package io.github.aimony.listeners;

import io.github.aimony.utils.SoulSwordUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;

/**
 * 击杀事件监听器
 * 处理灵魂剑的击杀计数逻辑
 *
 * @author Aimony
 * @since 2026-02-16
 */
public class KillListener implements Listener {

    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        // 检查击杀者是否为玩家
        if (!(event.getEntity().getKiller() instanceof Player)) {
            return;
        }

        Player killer = event.getEntity().getKiller();
        ItemStack weapon = killer.getInventory().getItemInMainHand();

        // 检查武器是否为灵魂剑
        if (!SoulSwordUtil.isSoulSword(weapon)) {
            return;
        }

        // 增加击杀计数
        SoulSwordUtil.incrementKillCount(weapon);
        int newCount = SoulSwordUtil.getKillCount(weapon);

        // 发送消息通知玩家
        killer.sendMessage(Component.text("💀 ")
                .color(NamedTextColor.DARK_RED)
                .append(Component.text("灵魂吞噬者吞噬了 ")
                        .color(NamedTextColor.RED))
                .append(Component.text(event.getEntity().getName())
                        .color(NamedTextColor.YELLOW))
                .append(Component.text(" 的灵魂！当前计数: ")
                        .color(NamedTextColor.RED))
                .append(Component.text(String.valueOf(newCount))
                        .color(NamedTextColor.GOLD)));
    }
}

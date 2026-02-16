package io.github.aimony.commands;

import io.github.aimony.utils.SoulSwordUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/**
 * 灵魂剑给予命令
 * 处理 /st give 命令
 *
 * @author Aimony
 * @since 2026-02-16
 */
public class SoulGiveCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        // 检查是否为玩家
        if (!(sender instanceof Player)) {
            sender.sendMessage(Component.text("此命令只能由玩家执行！")
                    .color(NamedTextColor.RED));
            return true;
        }

        Player player = (Player) sender;

        // 检查子命令
        if (args.length == 0 || !args[0].equalsIgnoreCase("give")) {
            player.sendMessage(Component.text("用法: /st give")
                    .color(NamedTextColor.YELLOW));
            return true;
        }

        // 创建并给予灵魂剑
        ItemStack soulSword = SoulSwordUtil.createSoulSword();
        player.getInventory().addItem(soulSword);

        player.sendMessage(Component.text("你获得了 ")
                .color(NamedTextColor.GREEN)
                .append(Component.text("灵魂吞噬者")
                        .color(NamedTextColor.DARK_RED))
                .append(Component.text("！")
                        .color(NamedTextColor.GREEN)));

        return true;
    }
}

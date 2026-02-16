package io.github.aimony;

import org.bukkit.GameMode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * /boom 命令执行器
 * 处理玩家的自爆命令请求
 *
 * @author Aimony
 * @since 2026-02-16
 */
public class BoomCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        // 检查是否为玩家
        if (!(sender instanceof Player)) {
            sender.sendMessage("§c此命令只能由玩家执行！");
            return true;
        }

        Player player = (Player) sender;

        // 检查玩家是否在生存模式
        if (player.getGameMode() != GameMode.SURVIVAL) {
            player.sendMessage("§c你必须在生存模式下才能使用此命令！");
            return true;
        }

        // 检查是否有 "block" 参数
        boolean destroyBlocks = false;
        if (args.length > 0 && args[0].equalsIgnoreCase("block")) {
            destroyBlocks = true;
        }

        // 执行爆炸逻辑
        ExplosionHandler.explode(player, destroyBlocks);
        
        return true;
    }
}

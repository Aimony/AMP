package io.github.aimony.bag;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * /bag 命令执行器
 * 打开指定玩家的背包进行操作
 *
 * 用法：/bag <玩家名>
 *
 * @author Aimony
 * @since 2026-02-18
 */
public class BagCommand implements CommandExecutor, TabCompleter {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        // 检查参数
        if (args.length != 1) {
            sender.sendMessage("§c用法：/bag <玩家名>");
            sender.sendMessage("§7或者：///bag <玩家名>");
            return true;
        }

        String targetName = args[0];
        Player targetPlayer = Bukkit.getPlayer(targetName);

        // 检查目标玩家是否在线
        if (targetPlayer == null) {
            sender.sendMessage("§c玩家 " + targetName + " 不在线！");
            return true;
        }

        // 检查发送者是否为玩家
        if (!(sender instanceof Player)) {
            sender.sendMessage("§c只有玩家才能使用此命令！");
            return true;
        }

        Player executor = (Player) sender;

        // 打开目标玩家的背包
        // 注意：Paper/Bukkit API 中，openInventory 需要 Inventory 对象
        // 我们使用 player.getInventory() 来获取目标玩家的物品栏
        executor.openInventory(targetPlayer.getInventory());

        // 提示消息
        executor.sendMessage("§a[Bag] 已打开 " + targetPlayer.getName() + " 的背包");
        
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            // 第一个参数补全：在线玩家名（排除自己）
            String prefix = args[0].toLowerCase();
            return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(name -> name.toLowerCase().startsWith(prefix))
                    .collect(Collectors.toList());
        }
        return new ArrayList<>();
    }
}

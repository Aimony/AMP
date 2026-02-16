package io.github.aimony.fakemsg;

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
 * /fakemsg 命令执行器
 * 伪装成指定玩家发送消息
 *
 * 用法: /fakemsg <玩家名> <消息内容>
 *
 * @author Aimony
 * @since 2026-02-16
 */
public class FakeMsgCommand implements CommandExecutor, TabCompleter {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length < 2) {
            sender.sendMessage("§c用法: /fakemsg <玩家名> <消息内容>");
            sender.sendMessage("§7或者: ///fakemsg <玩家名> <消息内容>");
            return true;
        }

        String targetName = args[0];

        // 拼接消息内容（从第二个参数开始）
        StringBuilder messageBuilder = new StringBuilder();
        for (int i = 1; i < args.length; i++) {
            if (i > 1) {
                messageBuilder.append(" ");
            }
            messageBuilder.append(args[i]);
        }
        String message = messageBuilder.toString();

        // 构造伪装消息，格式与 Minecraft 默认聊天格式一致
        String fakeMessage = "<" + targetName + "> " + message;

        // 向所有玩家和控制台广播消息
        Bukkit.broadcastMessage(fakeMessage);

        // 仅向发送者提示（如果发送者是玩家）
        if (sender instanceof Player) {
            sender.sendMessage("§a[FakeMsg] 已伪装 " + targetName + " 发送消息: " + message);
        }

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            // 第一个参数补全：在线玩家名
            String prefix = args[0].toLowerCase();
            return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(name -> name.toLowerCase().startsWith(prefix))
                    .collect(Collectors.toList());
        }
        return new ArrayList<>();
    }
}

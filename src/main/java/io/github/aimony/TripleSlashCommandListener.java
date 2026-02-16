package io.github.aimony;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

/**
 * 三重斜杠命令监听器
 * 将 /// 开头的聊天消息作为命令解析
 *
 * @author Aimony
 * @since 2026-02-16
 */
public class TripleSlashCommandListener implements Listener {

    @EventHandler
    public void onPlayerChat(AsyncPlayerChatEvent event) {
        String message = event.getMessage();

        // 检查是否以 /// 开头
        if (!message.startsWith("///")) {
            return;
        }

        event.setCancelled(true);

        Player player = event.getPlayer();
        String commandString = message.substring(3).trim();

        if (commandString.isEmpty()) {
            player.sendMessage("§c请指定要执行的命令！");
            return;
        }

        String[] parts = commandString.split("\\s+", 2);
        String commandName = parts[0];
        String argsString = parts.length > 1 ? parts[1] : "";

        switch (commandName.toLowerCase()) {
            case "boom":
                handleBoomCommand(player, argsString);
                break;
            case "st":
                handleSoulTrackerCommand(player, argsString);
                break;
            case "fakemsg":
            case "fm":
                handleFakeMsgCommand(player, argsString);
                break;
            default:
                player.sendMessage("§c未知的命令: " + commandName);
                player.sendMessage("§6可用的 /// 命令: ///boom, ///st, ///fakemsg");
                break;
        }
    }

    private void handleBoomCommand(Player player, String argsString) {
        if (!player.hasPermission("aplugin.boom")) {
            player.sendMessage("§c你没有权限使用此命令！");
            return;
        }

        // 直接使用 Bukkit 执行原始命令
        if (argsString.trim().equalsIgnoreCase("block")) {
            player.performCommand("boom block");
        } else {
            player.performCommand("boom");
        }
    }

    private void handleSoulTrackerCommand(Player player, String argsString) {
        if (!player.hasPermission("aplugin.soultracker")) {
            player.sendMessage("§c你没有权限使用此命令！");
            return;
        }

        // 检查子命令
        if (argsString.trim().equalsIgnoreCase("give")) {
            player.performCommand("st give");
        } else {
            player.sendMessage("§e用法: ///st give");
        }
    }

    private void handleFakeMsgCommand(Player player, String argsString) {
        if (!player.hasPermission("aplugin.fakemsg")) {
            player.sendMessage("§c你没有权限使用此命令！");
            return;
        }

        if (argsString.trim().isEmpty()) {
            player.sendMessage("§c用法: ///fakemsg <玩家名> <消息内容>");
            return;
        }

        // 委托给 /fakemsg 命令处理
        player.performCommand("fakemsg " + argsString);
    }
}


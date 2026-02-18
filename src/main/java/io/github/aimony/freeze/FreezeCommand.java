package io.github.aimony.freeze;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * /freeze 命令执行器
 * 用于管理员冻结玩家（禁止移动）
 *
 * 用法：/freeze <玩家名> [秒数]
 *
 * @author Aimony
 * @since 2026-02-18
 */
public class FreezeCommand implements CommandExecutor, TabCompleter, Listener {
    
    // 存储被冻结的玩家
    private static final Set<String> frozenPlayers = new HashSet<>();
    
    // 存储定时解冻任务
    private static final Map<String, Integer> freezeTaskIds = new HashMap<>();
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("aplugin.freeze")) {
            sender.sendMessage("§c你没有权限使用此命令！");
            return true;
        }
        
        if (args.length < 1) {
            sender.sendMessage("§c用法：/freeze <玩家名> [秒数]");
            sender.sendMessage("§7或者：///freeze <玩家名> [秒数]");
            sender.sendMessage("§7示例：/freeze Steve 30（冻结 30 秒）");
            return true;
        }
        
        String targetName = args[0];
        Player targetPlayer = Bukkit.getPlayer(targetName);
        
        if (targetPlayer == null) {
            sender.sendMessage("§c未找到玩家：" + targetName);
            return true;
        }
        
        String playerUuid = targetPlayer.getUniqueId().toString();
        
        // 检查是否指定了冻结时间
        int durationSeconds = 0; // 0 表示永久冻结
        if (args.length >= 2) {
            try {
                durationSeconds = Integer.parseInt(args[1]);
                if (durationSeconds <= 0) {
                    sender.sendMessage("§c冻结时间必须大于 0 秒！");
                    return true;
                }
            } catch (NumberFormatException e) {
                sender.sendMessage("§c无效的秒数格式：" + args[1]);
                return true;
            }
        }
        
        if (frozenPlayers.contains(playerUuid)) {
            // 已经冻结，先取消之前的定时任务
            cancelFreezeTask(playerUuid);
            // 然后解冻
            frozenPlayers.remove(playerUuid);
            sender.sendMessage("§a已解除对玩家 " + targetPlayer.getName() + " 的冻结");
            targetPlayer.sendMessage("§a[Freeze] 你已被解除冻结，现在可以自由移动了");
        } else {
            // 否则冻结
            frozenPlayers.add(playerUuid);
            
            if (durationSeconds > 0) {
                // 设置了定时解冻
                sender.sendMessage("§a已冻结玩家 " + targetPlayer.getName() + "，" + durationSeconds + " 秒后自动解冻");
                targetPlayer.sendMessage("§c[Freeze] 你已被管理员冻结，无法移动！");
                targetPlayer.sendMessage("§e将在 " + durationSeconds + " 秒后自动解冻");
                
                // 创建定时任务
                scheduleAutoUnfreeze(playerUuid, durationSeconds);
            } else {
                // 永久冻结
                sender.sendMessage("§a已冻结玩家 " + targetPlayer.getName());
                targetPlayer.sendMessage("§c[Freeze] 你已被管理员冻结，无法移动！");
            }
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
        } else if (args.length == 2) {
            // 第二个参数补全：常用时间选项
            String prefix = args[1];
            List<String> options = new ArrayList<>();
            options.add("10");
            options.add("30");
            options.add("60");
            options.add("120");
            options.add("300");
            return options.stream()
                    .filter(opt -> opt.startsWith(prefix))
                    .collect(Collectors.toList());
        }
        return new ArrayList<>();
    }
    
    /**
     * 安排自动解冻任务
     */
    private void scheduleAutoUnfreeze(String playerUuid, int delaySeconds) {
        // 取消之前的任务（如果有）
        cancelFreezeTask(playerUuid);
        
        // 创建新的定时任务
        BukkitRunnable task = new BukkitRunnable() {
            @Override
            public void run() {
                unfreezePlayer(playerUuid);
            }
        };
        
        // 延迟执行（20 ticks = 1 秒）
        int delayTicks = delaySeconds * 20;
        task.runTaskLater(io.github.aimony.APlugin.getInstance(), delayTicks);
        
        // 保存任务 ID
        freezeTaskIds.put(playerUuid, task.getTaskId());
    }
    
    /**
     * 取消解冻任务
     */
    private void cancelFreezeTask(String playerUuid) {
        Integer taskId = freezeTaskIds.remove(playerUuid);
        if (taskId != null) {
            Bukkit.getScheduler().cancelTask(taskId);
        }
    }
    
    /**
     * 解冻指定玩家
     */
    private void unfreezePlayer(String playerUuid) {
        frozenPlayers.remove(playerUuid);
        freezeTaskIds.remove(playerUuid);
        
        // 获取玩家对象（可能已经离线）
        Player player = Bukkit.getPlayer(Bukkit.getOfflinePlayer(java.util.UUID.fromString(playerUuid)).getUniqueId());
        if (player != null && player.isOnline()) {
            player.sendMessage("§a[Freeze] 你的冻结时间已结束，现在可以自由移动了");
        }
    }
    
    /**
     * 监听玩家移动事件，阻止被冻结玩家移动
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        String playerUuid = player.getUniqueId().toString();
        
        if (frozenPlayers.contains(playerUuid)) {
            // 检查玩家是否真的移动了位置（不仅仅是视角转动）
            if (event.getFrom().getBlockX() != event.getTo().getBlockX() ||
                event.getFrom().getBlockY() != event.getTo().getBlockY() ||
                event.getFrom().getBlockZ() != event.getTo().getBlockZ()) {
                
                // 取消移动，将玩家传送回原位置
                event.setCancelled(true);
                player.teleport(event.getFrom());
                
                // 每 5 秒提醒一次（避免频繁刷屏）
                long currentTime = System.currentTimeMillis();
                if (!player.hasMetadata("freeze_warn_time")) {
                    player.setMetadata("freeze_warn_time", new org.bukkit.metadata.FixedMetadataValue(
                        io.github.aimony.APlugin.getInstance(), currentTime));
                } else {
                    long lastWarnTime = player.getMetadata("freeze_warn_time").get(0).asLong();
                    if (currentTime - lastWarnTime > 5000) {
                        player.sendMessage("§c[Freeze] 你当前被冻结，无法移动！");
                        player.setMetadata("freeze_warn_time", new org.bukkit.metadata.FixedMetadataValue(
                            io.github.aimony.APlugin.getInstance(), currentTime));
                    }
                }
            }
        }
    }
    
    /**
     * 监听玩家离开事件，清理被冻结玩家的记录
     */
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        String playerUuid = player.getUniqueId().toString();
        
        // 玩家离开时自动解冻并取消定时任务
        if (frozenPlayers.contains(playerUuid)) {
            cancelFreezeTask(playerUuid);
            frozenPlayers.remove(playerUuid);
            player.removeMetadata("freeze_warn_time", io.github.aimony.APlugin.getInstance());
        }
    }
    
    /**
     * 检查玩家是否被冻结
     */
    public static boolean isFrozen(Player player) {
        return frozenPlayers.contains(player.getUniqueId().toString());
    }
}

package io.github.aimony.boom;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.GameMode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/**
 * /boom 命令执行器
 * 处理玩家的自爆命令请求
 *
 * 用法:
 *   /boom              - 立即自爆（不破坏方块）
 *   /boom block        - 立即自爆（破坏方块）
 *   /boom block <数量> - 立即自爆并向周围丢出指定数量已点燃的TNT
 *   /boom timer N      - 定时炸弹模式（N 秒后爆炸）
 *   /boom give         - 获取远程引爆器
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

        // 没有参数 —— 立即自爆
        if (args.length == 0) {
            requireSurvival(player);
            ExplosionHandler.explode(player, false);
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "block":
                handleBlock(player, args);
                break;

            case "timer":
                handleTimer(player, args);
                break;

            case "give":
                handleGive(player, args);
                break;

            default:
                sendUsage(player);
                break;
        }

        return true;
    }

    /**
     * 处理 block 子命令，可选附带 TNT 数量
     */
    private void handleBlock(Player player, String[] args) {
        requireSurvival(player);

        int tntCount = 0;
        if (args.length >= 2) {
            try {
                tntCount = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                player.sendMessage(Component.text("§c无效的TNT数量: " + args[1]));
                return;
            }
            if (tntCount < 1 || tntCount > 50) {
                player.sendMessage(Component.text("§cTNT数量必须在 1 到 50 之间！"));
                return;
            }
        }

        ExplosionHandler.explode(player, true, tntCount);
    }

    /**
     * 处理定时炸弹子命令
     */
    private void handleTimer(Player player, String[] args) {
        if (args.length < 2) {
            player.sendMessage(Component.text("§c用法: /boom timer <秒数>"));
            player.sendMessage(Component.text("§7示例: /boom timer 10"));
            return;
        }

        int seconds;
        try {
            seconds = Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            player.sendMessage(Component.text("§c无效的秒数: " + args[1]));
            return;
        }

        if (seconds < 1 || seconds > 300) {
            player.sendMessage(Component.text("§c秒数必须在 1 到 300 之间！"));
            return;
        }

        BoomTimerTask.start(player, seconds);
    }

    /**
     * 处理给予引爆器子命令
     */
    private void handleGive(Player player, String[] args) {
        // 检查是否有 block 参数
        boolean destroyBlocks = false;
        if (args.length >= 2 && args[1].equalsIgnoreCase("block")) {
            destroyBlocks = true;
        }

        ItemStack detonator = DetonatorItem.createDetonator(destroyBlocks);
        player.getInventory().addItem(detonator);

        String modeText = destroyBlocks ? "§c[破坏方块模式]" : "§7[不破坏方块]";
        player.sendMessage(Component.text("☢ ")
                .color(NamedTextColor.RED)
                .append(Component.text("你获得了 ")
                        .color(NamedTextColor.GREEN))
                .append(Component.text("远程引爆器")
                        .color(NamedTextColor.RED))
                .append(Component.text("！")
                        .color(NamedTextColor.GREEN)));
        player.sendMessage(Component.text("§6▶ 右键 §7标记目标  §c▶ 左键 §7引爆  " + modeText));
        player.sendMessage(Component.text("§8提示：潜行 + 右键 = 切换破坏/不破坏模式"));
    }

    /**
     * 检查玩家是否在生存模式（仅自爆需要）
     */
    private void requireSurvival(Player player) {
        if (player.getGameMode() != GameMode.SURVIVAL) {
            player.sendMessage("§c你必须在生存模式下才能使用此命令！");
        }
    }

    /**
     * 发送用法帮助
     */
    private void sendUsage(Player player) {
        player.sendMessage(Component.text("§6=== Boom 命令用法 ===")
                .color(NamedTextColor.GOLD));
        player.sendMessage(Component.text("§e/boom §7- 立即自爆"));
        player.sendMessage(Component.text("§e/boom block [数量] §7- 自爆并破坏方块，可附带 TNT 弹幕"));
        player.sendMessage(Component.text("§e/boom timer <秒数> §7- 变成定时炸弹"));
        player.sendMessage(Component.text("§e/boom give §7- 获取远程引爆器（不破坏方块）"));
        player.sendMessage(Component.text("§e/boom give block §7- 获取远程引爆器（破坏方块）"));
    }
}

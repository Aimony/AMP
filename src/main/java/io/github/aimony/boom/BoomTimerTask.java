package io.github.aimony.boom;

import io.github.aimony.APlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 定时炸弹任务
 * 玩家变成一颗行走的定时炸弹，头上出现倒计时，归零时爆炸
 *
 * @author Aimony
 * @since 2026-02-16
 */
public class BoomTimerTask extends BukkitRunnable {

    /** 记录正在进行定时炸弹的玩家，防止重复触发 */
    private static final Map<UUID, BoomTimerTask> activeTasks = new HashMap<>();

    private final Player player;
    private final int totalSeconds;
    private int remainingSeconds;
    private ArmorStand hologram;
    private boolean cancelled = false;

    public BoomTimerTask(Player player, int seconds) {
        this.player = player;
        this.totalSeconds = seconds;
        this.remainingSeconds = seconds;
    }

    /**
     * 启动定时炸弹
     *
     * @param player  触发的玩家
     * @param seconds 倒计时秒数
     * @return 是否成功启动
     */
    public static boolean start(Player player, int seconds) {
        if (activeTasks.containsKey(player.getUniqueId())) {
            player.sendMessage(Component.text("§c你已经是一颗定时炸弹了！无法重复激活。"));
            return false;
        }

        BoomTimerTask task = new BoomTimerTask(player, seconds);
        activeTasks.put(player.getUniqueId(), task);

        // 在主线程生成 ArmorStand 全息文字
        task.spawnHologram();

        // 每秒执行一次（20 ticks = 1 秒）
        task.runTaskTimer(APlugin.getInstance(), 20L, 20L);

        // 广播提示
        player.getWorld().getPlayers().forEach(p -> {
            if (p.getLocation().distance(player.getLocation()) <= 50) {
                p.sendMessage(Component.text("⏰ ")
                        .color(NamedTextColor.RED)
                        .decoration(TextDecoration.BOLD, true)
                        .append(Component.text(player.getName())
                                .color(NamedTextColor.YELLOW)
                                .decoration(TextDecoration.BOLD, false))
                        .append(Component.text(" 变成了一颗定时炸弹！将在 ")
                                .color(NamedTextColor.RED)
                                .decoration(TextDecoration.BOLD, false))
                        .append(Component.text(seconds + " 秒")
                                .color(NamedTextColor.GOLD)
                                .decoration(TextDecoration.BOLD, true))
                        .append(Component.text(" 后爆炸！")
                                .color(NamedTextColor.RED)
                                .decoration(TextDecoration.BOLD, false)));
            }
        });

        // 播放激活音效
        player.getWorld().playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 2.0f);

        return true;
    }

    /**
     * 检查玩家是否已经是定时炸弹
     */
    public static boolean isTimerBomb(Player player) {
        return activeTasks.containsKey(player.getUniqueId());
    }

    /**
     * 生成头顶全息文字
     */
    private void spawnHologram() {
        Location loc = player.getLocation().add(0, 2.5, 0);
        hologram = player.getWorld().spawn(loc, ArmorStand.class, stand -> {
            stand.setVisible(false);
            stand.setGravity(false);
            stand.setMarker(true);
            stand.setSmall(false);
            stand.setCustomNameVisible(true);
            stand.customName(buildCountdownText(remainingSeconds));
            stand.setInvulnerable(true);
        });
    }

    /**
     * 构建倒计时文本
     */
    private Component buildCountdownText(int seconds) {
        NamedTextColor color;
        if (seconds > totalSeconds * 0.6) {
            color = NamedTextColor.GREEN;
        } else if (seconds > totalSeconds * 0.3) {
            color = NamedTextColor.YELLOW;
        } else {
            color = NamedTextColor.RED;
        }

        return Component.text("💣 ")
                .color(NamedTextColor.DARK_RED)
                .append(Component.text("定时炸弹 ")
                        .color(NamedTextColor.RED)
                        .decoration(TextDecoration.BOLD, true))
                .append(Component.text("[" + seconds + "s]")
                        .color(color)
                        .decoration(TextDecoration.BOLD, true));
    }

    @Override
    public void run() {
        // 玩家已离线或死亡，取消任务
        if (!player.isOnline() || player.isDead()) {
            cleanup();
            return;
        }

        remainingSeconds--;

        if (remainingSeconds <= 0) {
            // 倒计时归零，爆炸！
            explode();
            cleanup();
            return;
        }

        // 更新全息文字位置和内容
        if (hologram != null && !hologram.isDead()) {
            Location newLoc = player.getLocation().add(0, 2.5, 0);
            hologram.teleport(newLoc);
            hologram.customName(buildCountdownText(remainingSeconds));
        }

        // 倒计时音效（越近归零频率越高）
        if (remainingSeconds <= 5) {
            player.getWorld().playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_HAT, 1.5f, 2.0f);
            // 最后 5 秒添加粒子效果
            player.getWorld().spawnParticle(Particle.SMOKE_NORMAL, player.getLocation().add(0, 1, 0),
                    10, 0.3, 0.5, 0.3, 0.02);
        } else if (remainingSeconds <= 10) {
            player.getWorld().playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_HAT, 1.0f, 1.5f);
        }

        // 玩家发光效果（最后3秒）
        if (remainingSeconds <= 3) {
            player.setGlowing(true);
            // 每秒闪烁的火焰粒子
            player.getWorld().spawnParticle(Particle.FLAME, player.getLocation().add(0, 1, 0),
                    20, 0.5, 0.8, 0.5, 0.05);
        }
    }

    /**
     * 执行爆炸
     */
    private void explode() {
        // 播放爆炸前的最终音效
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_FIREWORK_ROCKET_BLAST, 2.0f, 0.5f);

        // 委托给 ExplosionHandler 执行爆炸
        ExplosionHandler.explode(player, false);

        // 额外的爆炸粒子效果（比普通 boom 更壮观）
        Location loc = player.getLocation();
        player.getWorld().spawnParticle(Particle.EXPLOSION_HUGE, loc, 5, 1, 1, 1, 0);
        player.getWorld().spawnParticle(Particle.FLAME, loc, 100, 3, 3, 3, 0.2);
        player.getWorld().spawnParticle(Particle.SMOKE_LARGE, loc, 50, 2, 2, 2, 0.1);
    }

    /**
     * 清理资源
     */
    private void cleanup() {
        if (cancelled) return;
        cancelled = true;

        // 移除全息文字
        if (hologram != null && !hologram.isDead()) {
            hologram.remove();
        }

        // 取消发光
        if (player.isOnline()) {
            player.setGlowing(false);
        }

        // 从活跃任务列表移除
        activeTasks.remove(player.getUniqueId());

        // 取消 BukkitRunnable
        try {
            cancel();
        } catch (IllegalStateException ignored) {
            // 任务可能已经被取消
        }
    }
}

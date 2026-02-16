package io.github.aimony.boom;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.util.Vector;

import java.util.concurrent.ThreadLocalRandom;

/**
 * 爆炸逻辑处理器
 * 处理以玩家为中心的爆炸效果和伤害计算
 *
 * @author Aimony
 * @since 2026-02-16
 */
public class ExplosionHandler {

    private static final double EXPLOSION_RADIUS = 10.0;
    private static final double MAX_DAMAGE = 15.0;
    private static final double MIN_DAMAGE = 5.0;

    /**
     * 执行以玩家为中心的爆炸
     *
     * @param player 触发爆炸的玩家
     * @param destroyBlocks 是否破坏方块
     */
    public static void explode(Player player, boolean destroyBlocks) {
        explode(player, destroyBlocks, 0);
    }

    /**
     * 执行以玩家为中心的爆炸（可附带 TNT 弹幕）
     *
     * @param player        触发爆炸的玩家
     * @param destroyBlocks 是否破坏方块
     * @param tntCount      向周围丢出的已点燃 TNT 数量（0 = 不丢出）
     */
    public static void explode(Player player, boolean destroyBlocks, int tntCount) {
        Location location = player.getLocation();
        World world = player.getWorld();

        // 播放爆炸音效和粒子效果
        world.playSound(location, Sound.ENTITY_GENERIC_EXPLODE, 4.0f, 1.0f);
        world.spawnParticle(Particle.EXPLOSION_HUGE, location, 3, 0.5, 0.5, 0.5, 0);
        world.spawnParticle(Particle.FLAME, location, 50, 2, 2, 2, 0.1);

        // 如果需要破坏方块，使用 createExplosion 方法
        if (destroyBlocks) {
            // 创建类似TNT的爆炸效果（power 4.0 类似TNT）
            world.createExplosion(location, 4.0f, false, true);
            
            // 广播不同的消息
            String tntMsg = tntCount > 0 ? " 并丢出了 " + tntCount + " 个TNT！" : "";
            world.getPlayers().forEach(p -> {
                double distance = p.getLocation().distance(location);
                if (distance <= EXPLOSION_RADIUS) {
                    p.sendMessage("§c💥 " + player.getName() + " §c引爆了自己并炸毁了周围的方块！" + tntMsg);
                }
            });
        } else {
            // 不破坏方块的爆炸
            world.getPlayers().forEach(p -> {
                double distance = p.getLocation().distance(location);
                if (distance <= EXPLOSION_RADIUS) {
                    p.sendMessage("§e⚠ " + player.getName() + " §e引爆了自己！");
                }
            });
        }

        // 对范围内的所有玩家造成伤害
        for (Entity entity : world.getNearbyEntities(location, EXPLOSION_RADIUS, EXPLOSION_RADIUS, EXPLOSION_RADIUS)) {
            if (entity instanceof Player) {
                Player target = (Player) entity;
                
                // 计算距离
                double distance = target.getLocation().distance(location);
                
                if (distance <= EXPLOSION_RADIUS) {
                    if (target.equals(player)) {
                        // 触发者直接死亡
                        target.setHealth(0.0);
                    } else {
                        // 其他玩家根据距离受到不同程度的伤害
                        double damage = calculateDamage(distance);
                        double newHealth = Math.max(0, target.getHealth() - damage);
                        target.setHealth(newHealth);
                        
                        // 发送受伤提示
                        target.sendMessage(String.format("§c你受到了 %.1f 点爆炸伤害！", damage));
                    }
                }
            }
        }

        // 丢出已点燃的 TNT
        if (tntCount > 0) {
            launchTNT(location, world, tntCount);
        }
    }

    /**
     * 在指定位置执行爆炸（远程引爆）
     * 不杀死引爆者，只对范围内实体造成距离衰减伤害
     *
     * @param location      爆炸中心位置
     * @param detonator     引爆者（不会被爆炸杀死）
     * @param destroyBlocks 是否破坏方块
     */
    public static void explodeAt(Location location, Player detonator, boolean destroyBlocks) {
        World world = location.getWorld();

        // 播放爆炸音效和粒子效果
        world.playSound(location, Sound.ENTITY_GENERIC_EXPLODE, 4.0f, 1.0f);
        world.spawnParticle(Particle.EXPLOSION_HUGE, location, 3, 0.5, 0.5, 0.5, 0);
        world.spawnParticle(Particle.FLAME, location, 50, 2, 2, 2, 0.1);

        if (destroyBlocks) {
            world.createExplosion(location, 4.0f, false, true);
        }

        // 广播消息
        world.getPlayers().forEach(p -> {
            double dist = p.getLocation().distance(location);
            if (dist <= EXPLOSION_RADIUS) {
                p.sendMessage("§c💥 " + detonator.getName() + " §c远程引爆了一个目标！");
            }
        });

        // 对范围内的实体造成伤害
        for (Entity entity : world.getNearbyEntities(location, EXPLOSION_RADIUS, EXPLOSION_RADIUS, EXPLOSION_RADIUS)) {
            if (entity instanceof Player) {
                Player target = (Player) entity;
                double distance = target.getLocation().distance(location);

                if (distance <= EXPLOSION_RADIUS) {
                    double damage = calculateDamage(distance);
                    double newHealth = Math.max(0, target.getHealth() - damage);
                    target.setHealth(newHealth);
                    target.sendMessage(String.format("§c你受到了 %.1f 点远程爆炸伤害！", damage));
                }
            }
        }
    }

    /**
     * 根据距离计算伤害值
     * 距离越近伤害越高，呈线性递减
     *
     * @param distance 与爆炸中心的距离
     * @return 伤害值
     */
    private static double calculateDamage(double distance) {
        if (distance >= EXPLOSION_RADIUS) {
            return 0.0;
        }
        
        // 线性插值：距离0时最大伤害，距离EXPLOSION_RADIUS时最小伤害
        double ratio = 1.0 - (distance / EXPLOSION_RADIUS);
        return MIN_DAMAGE + (MAX_DAMAGE - MIN_DAMAGE) * ratio;
    }

    /**
     * 向周围随机方向丢出已点燃的 TNT
     *
     * @param center   爆炸中心位置
     * @param world    所在世界
     * @param count    TNT 数量
     */
    private static void launchTNT(Location center, World world, int count) {
        ThreadLocalRandom random = ThreadLocalRandom.current();

        // 生成点略高于爆炸中心，让 TNT 有飞出的视觉效果
        Location spawnLoc = center.clone().add(0, 1.5, 0);

        for (int i = 0; i < count; i++) {
            TNTPrimed tnt = world.spawn(spawnLoc, TNTPrimed.class);

            // 随机水平角度（0 ~ 2π）
            double angle = random.nextDouble() * 2 * Math.PI;
            // 随机水平速度强度
            double horizontalSpeed = 0.5 + random.nextDouble() * 1.5;
            // 随机向上速度
            double verticalSpeed = 0.3 + random.nextDouble() * 0.8;

            Vector velocity = new Vector(
                    Math.cos(angle) * horizontalSpeed,
                    verticalSpeed,
                    Math.sin(angle) * horizontalSpeed
            );
            tnt.setVelocity(velocity);

            // 随机引信时间：40~80 ticks（2~4秒），制造错落有致的爆炸效果
            tnt.setFuseTicks(40 + random.nextInt(41));
        }

        // 播放发射音效
        world.playSound(center, Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, 2.0f, 0.8f);
    }
}

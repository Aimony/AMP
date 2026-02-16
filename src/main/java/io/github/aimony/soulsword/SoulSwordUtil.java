package io.github.aimony.soulsword;

import io.github.aimony.APlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;

/**
 * 灵魂剑工具类
 * 用于创建和管理灵魂吞噬者剑
 *
 * @author Aimony
 * @since 2026-02-16
 */
public class SoulSwordUtil {

    private static NamespacedKey killCountKey;

    /**
     * 初始化 NamespacedKey
     */
    public static void init(APlugin plugin) {
        killCountKey = new NamespacedKey(plugin, "kill_count");
    }

    /**
     * 获取击杀计数的 NamespacedKey
     */
    public static NamespacedKey getKillCountKey() {
        return killCountKey;
    }

    /**
     * 创建一把新的灵魂剑
     */
    public static ItemStack createSoulSword() {
        ItemStack sword = new ItemStack(Material.DIAMOND_SWORD);
        ItemMeta meta = sword.getItemMeta();

        // 设置物品名称
        meta.displayName(Component.text("灵魂吞噬者")
                .color(NamedTextColor.DARK_RED)
                .decoration(TextDecoration.ITALIC, false)
                .decoration(TextDecoration.BOLD, true));

        // 初始化击杀计数为 0
        meta.getPersistentDataContainer().set(
                killCountKey,
                PersistentDataType.INTEGER,
                0
        );

        // 设置 Lore
        updateLore(meta, 0);
        
        // 初始化攻击伤害
        updateAttackDamage(meta, 0);

        sword.setItemMeta(meta);
        return sword;
    }

    /**
     * 检查物品是否为灵魂剑
     */
    public static boolean isSoulSword(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return false;
        }

        ItemMeta meta = item.getItemMeta();
        return meta.getPersistentDataContainer().has(
                killCountKey,
                PersistentDataType.INTEGER
        );
    }

    /**
     * 获取击杀计数
     */
    public static int getKillCount(ItemStack item) {
        if (!isSoulSword(item)) {
            return 0;
        }

        ItemMeta meta = item.getItemMeta();
        Integer count = meta.getPersistentDataContainer().get(
                killCountKey,
                PersistentDataType.INTEGER
        );

        return count != null ? count : 0;
    }

    /**
     * 更新物品的攻击伤害属性
     */
    private static void updateAttackDamage(ItemMeta meta, int killCount) {
        // 基础伤害 (钻石剑默认为 7)
        double baseDamage = 7.0;
        double bonusDamage = killCount * 1.0; // 1 灵魂 = 1 攻击力
        double amount = baseDamage + bonusDamage;
        
        // 清除旧的属性修饰符
        meta.removeAttributeModifier(org.bukkit.attribute.Attribute.GENERIC_ATTACK_DAMAGE);
        
        // 添加新的属性修饰符
        org.bukkit.attribute.AttributeModifier modifier = new org.bukkit.attribute.AttributeModifier(
                java.util.UUID.randomUUID(),
                "generic.attackDamage",
                amount,
                org.bukkit.attribute.AttributeModifier.Operation.ADD_NUMBER,
                org.bukkit.inventory.EquipmentSlot.HAND
        );
        meta.addAttributeModifier(org.bukkit.attribute.Attribute.GENERIC_ATTACK_DAMAGE, modifier);
    }

    /**
     * 增加击杀计数并更新属性
     */
    public static void incrementKillCount(ItemStack item) {
        if (!isSoulSword(item)) {
            return;
        }

        ItemMeta meta = item.getItemMeta();
        int currentCount = getKillCount(item);
        int newCount = currentCount + 1;

        setKillCount(item, meta, newCount);
    }
    
    /**
     * 消耗灵魂
     * @return 如果成功消耗返回 true，否则返回 false
     */
    public static boolean consumeSouls(ItemStack item, int amount) {
        if (!isSoulSword(item)) {
            return false;
        }
        
        int currentCount = getKillCount(item);
        if (currentCount < amount) {
            return false;
        }
        
        ItemMeta meta = item.getItemMeta();
        setKillCount(item, meta, currentCount - amount);
        return true;
    }

    private static void setKillCount(ItemStack item, ItemMeta meta, int count) {
        // 更新 NBT
        meta.getPersistentDataContainer().set(
                killCountKey,
                PersistentDataType.INTEGER,
                count
        );

        // 更新 属性
        updateAttackDamage(meta, count);

        // 更新 Lore
        updateLore(meta, count);

        item.setItemMeta(meta);
    }

    /**
     * 更新物品的 Lore
     */
    private static void updateLore(ItemMeta meta, int count) {
        List<Component> lore = new ArrayList<>();

        // 添加击杀计数
        lore.add(Component.text("§c💀 已吞噬灵魂: " + count)
                .decoration(TextDecoration.ITALIC, false));
        
        // 显示当前攻击力增益
        lore.add(Component.text("§4⚔ 攻击力加成: +" + count)
                .decoration(TextDecoration.ITALIC, false));

        // 添加额外描述
        lore.add(Component.empty());
        lore.add(Component.text("被动: 攻击时概率吸取生命")
                .color(NamedTextColor.RED)
                .decoration(TextDecoration.ITALIC, false));
        lore.add(Component.text("主动: 右键释放灵魂冲击波 (消耗10灵魂)")
                .color(NamedTextColor.GOLD)
                .decoration(TextDecoration.ITALIC, false));

        meta.lore(lore);
    }
}

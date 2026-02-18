package io.github.aimony.boom;

import io.github.aimony.APlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;

/**
 * 远程引爆器物品工具类
 * 用于创建和识别引爆器物品
 *
 * @author Aimony
 * @since 2026-02-16
 */
public class DetonatorItem {

    private static NamespacedKey detonatorKey;
    private static NamespacedKey destroyBlocksKey;

    /**
     * 初始化 NamespacedKey
     */
    public static void init(APlugin plugin) {
        detonatorKey = new NamespacedKey(plugin, "detonator");
        destroyBlocksKey = new NamespacedKey(plugin, "destroy_blocks");
    }

    /**
     * 获取引爆器的 NamespacedKey
     */
    public static NamespacedKey getDetonatorKey() {
        return detonatorKey;
    }

    /**
     * 获取是否破坏方块的 NamespacedKey
     */
    public static NamespacedKey getDestroyBlocksKey() {
        return destroyBlocksKey;
    }

    /**
     * 创建引爆器物品
     * @param destroyBlocks 是否破坏方块
     */
    public static ItemStack createDetonator(boolean destroyBlocks) {
        ItemStack item = new ItemStack(Material.BLAZE_ROD);
        ItemMeta meta = item.getItemMeta();

        // 设置名称
        String modePrefix = destroyBlocks ? "§c" : "§7";
        String modeSuffix = destroyBlocks ? " [破坏]" : "";
        meta.displayName(Component.text(modePrefix + "☢ 远程引爆器" + modeSuffix)
                .color(NamedTextColor.RED)
                .decoration(TextDecoration.ITALIC, false)
                .decoration(TextDecoration.BOLD, true));

        // 附魔光效（纯装饰）
        meta.addEnchant(Enchantment.LUCK, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        // 标记此物品为引爆器
        meta.getPersistentDataContainer().set(
                detonatorKey,
                PersistentDataType.BYTE,
                (byte) 1
        );

        // 存储是否破坏方块的标志
        meta.getPersistentDataContainer().set(
                destroyBlocksKey,
                PersistentDataType.BOOLEAN,
                destroyBlocks
        );

        // 设置 Lore 说明
        List<Component> lore = new ArrayList<>();
        lore.add(Component.empty());
        lore.add(Component.text("§6▶ 右键点击")
                .decoration(TextDecoration.ITALIC, false)
                .append(Component.text(" §7标记目标方块/玩家")
                        .decoration(TextDecoration.ITALIC, false)));
        lore.add(Component.text("§c▶ 左键点击")
                .decoration(TextDecoration.ITALIC, false)
                .append(Component.text(" §7引爆已标记的目标")
                        .decoration(TextDecoration.ITALIC, false)));
        lore.add(Component.empty());
        lore.add(Component.text("§8\"毁灭，就在弹指之间。\"")
                .decoration(TextDecoration.ITALIC, true));

        meta.lore(lore);

        item.setItemMeta(meta);
        return item;
    }

    /**
     * 检查物品是否为引爆器
     */
    public static boolean isDetonator(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return false;
        }

        ItemMeta meta = item.getItemMeta();
        return meta.getPersistentDataContainer().has(
                detonatorKey,
                PersistentDataType.BYTE
        );
    }

    /**
     * 检查引爆器是否应该破坏方块
     */
    public static boolean shouldDestroyBlocks(ItemStack item) {
        if (!isDetonator(item)) {
            return false;
        }

        ItemMeta meta = item.getItemMeta();
        Boolean destroyBlocks = meta.getPersistentDataContainer().get(
                destroyBlocksKey,
                PersistentDataType.BOOLEAN
        );
        return destroyBlocks != null && destroyBlocks;
    }
}

package io.github.aimony;

import org.bukkit.plugin.java.JavaPlugin;

/**
 * Boom 插件主类
 * 允许玩家在生存模式下使用 /boom 命令触发自爆效果
 *
 * @author Aimony
 * @since 2026-02-16
 */
public class BoomPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        // 注册 /boom 命令
        getCommand("boom").setExecutor(new BoomCommand());
        
        getLogger().info("BoomPlugin 已启用！玩家可以使用 /boom 命令进行自爆。");
    }

    @Override
    public void onDisable() {
        getLogger().info("BoomPlugin 已禁用。");
    }
}

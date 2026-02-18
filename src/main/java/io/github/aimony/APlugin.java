package io.github.aimony;

import io.github.aimony.bag.BagCommand;
import io.github.aimony.boom.BoomCommand;
import io.github.aimony.boom.DetonatorItem;
import io.github.aimony.boom.DetonatorListener;
import io.github.aimony.fakemsg.FakeMsgCommand;
import io.github.aimony.freeze.FreezeCommand;
import io.github.aimony.soulsword.KillListener;
import io.github.aimony.soulsword.SoulGiveCommand;
import io.github.aimony.soulsword.SoulSwordEffectTask;
import io.github.aimony.soulsword.SoulSwordListener;
import io.github.aimony.soulsword.SoulSwordUtil;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * APlugin 主类
 * 整合多个功能模块的 Bukkit 插件
 *
 * @author Aimony
 * @since 2026-02-16
 */
public class APlugin extends JavaPlugin {

    private static APlugin instance;

    public static APlugin getInstance() {
        return instance;
    }

    @Override
    public void onEnable() {
        instance = this;

        // 初始化灵魂剑工具类
        SoulSwordUtil.init(this);

        // 初始化引爆器物品
        DetonatorItem.init(this);

        // 注册 /boom 命令
        getCommand("boom").setExecutor(new BoomCommand());

        // 注册 /st 命令
        getCommand("st").setExecutor(new SoulGiveCommand());

        // 注册 /fakemsg 命令
        FakeMsgCommand fakeMsgCommand = new FakeMsgCommand();
        getCommand("fakemsg").setExecutor(fakeMsgCommand);
        getCommand("fakemsg").setTabCompleter(fakeMsgCommand);

        // 注册 /freeze 命令
        FreezeCommand freezeCommand = new FreezeCommand();
        getCommand("freeze").setExecutor(freezeCommand);
        getCommand("freeze").setTabCompleter(freezeCommand);
        getServer().getPluginManager().registerEvents(freezeCommand, this);

        // 注册 /bag 命令
        BagCommand bagCommand = new BagCommand();
        getCommand("bag").setExecutor(bagCommand);
        getCommand("bag").setTabCompleter(bagCommand);

        // 注册击杀监听器
        getServer().getPluginManager().registerEvents(new KillListener(), this);
        
        // 注册灵魂剑吸血与技能监听器
        getServer().getPluginManager().registerEvents(new SoulSwordListener(), this);
        
        // 启动灵魂剑特效任务 (每 2 tick 运行一次，更加流畅)
        new SoulSwordEffectTask().runTaskTimer(this, 0L, 2L);

        // 注册三重斜杠命令监听器
        getServer().getPluginManager().registerEvents(new TripleSlashCommandListener(), this);

        // 注册引爆器交互监听器
        getServer().getPluginManager().registerEvents(new DetonatorListener(), this);

        getLogger().info("APlugin 已启用！");
        getLogger().info(" - /boom 或 ///boom 自爆命令");
        getLogger().info(" - /boom timer <秒数> 或 ///boom timer <秒数> 定时炸弹");
        getLogger().info(" - /boom give 或 ///boom give 获取远程引爆器");
        getLogger().info(" - /st give 或 ///st give 获取灵魂吞噬者剑");
        getLogger().info(" - /fakemsg 或 ///fakemsg 伪装消息命令");
        getLogger().info(" - /freeze [秒数] 或 ///freeze [秒数] 冻结/解冻玩家");
        getLogger().info(" - /bag <玩家名> 或 ///bag <玩家名> 打开玩家背包");
    }

    @Override
    public void onDisable() {
        getLogger().info("APlugin 已禁用。");
    }
}


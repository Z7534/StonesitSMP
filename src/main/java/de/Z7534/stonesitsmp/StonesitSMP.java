package de.Z7534.stonesitsmp;

import de.Z7534.stonesitsmp.command.CrawlCommand;
import de.Z7534.stonesitsmp.command.PoseCommand;
import de.Z7534.stonesitsmp.command.SitCommand;
import de.Z7534.stonesitsmp.command.SpinCommand;
import de.Z7534.stonesitsmp.command.StoneSitReloadCommand;
import de.Z7534.stonesitsmp.config.StoneSitConfig;
import de.Z7534.stonesitsmp.hook.StoneSitPlaceholderExpansion;
import de.Z7534.stonesitsmp.hook.WorldGuardHook;
import de.Z7534.stonesitsmp.listener.CrawlListener;
import de.Z7534.stonesitsmp.listener.SitListener;
import de.Z7534.stonesitsmp.manager.CrawlManager;
import de.Z7534.stonesitsmp.manager.SitManager;
import de.Z7534.stonesitsmp.model.PoseType;
import de.Z7534.stonesitsmp.model.StopReason;
import de.Z7534.stonesitsmp.util.EnvironmentUtil;
import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.java.JavaPlugin;

public final class StonesitSMP extends JavaPlugin {

    private StoneSitConfig config;
    private WorldGuardHook worldGuardHook;
    private SitManager sitManager;
    private CrawlManager crawlManager;
    private EnvironmentUtil environmentUtil;
    private SitListener sitListener;
    private CrawlListener crawlListener;
    private StoneSitPlaceholderExpansion stonesitExpansion;
    private StoneSitPlaceholderExpansion gsitExpansion;

    @Override
    public void onLoad() {
        try {
            WorldGuardHook.registerSitFlag();
        } catch (Throwable ignored) {
        }
    }

    @Override
    public void onEnable() {
        this.config = new StoneSitConfig(this);
        this.config.load();

        this.worldGuardHook = new WorldGuardHook();
        this.environmentUtil = new EnvironmentUtil(this, config, worldGuardHook);
        this.sitManager = new SitManager(this, config, environmentUtil);
        this.crawlManager = new CrawlManager(this, config, sitManager, environmentUtil);
        this.sitManager.setCrawlManager(crawlManager);

        this.sitListener = new SitListener(this, config, sitManager, environmentUtil);
        Bukkit.getPluginManager().registerEvents(sitListener, this);
        this.crawlListener = new CrawlListener(config, crawlManager);
        Bukkit.getPluginManager().registerEvents(crawlListener, this);

        SitCommand sitExecutor = new SitCommand(config, sitManager, environmentUtil);
        PluginCommand sitCmd = getCommand("sit");
        if (sitCmd != null) {
            sitCmd.setExecutor(sitExecutor);
            sitCmd.setTabCompleter(sitExecutor);
        }

        PoseCommand layExecutor = new PoseCommand(
                config, sitManager, environmentUtil, PoseType.LAY,
                "stonesit.lay", "stonesit.pose.*", "GSit.Lay", "GSit.Pose.*"
        );
        PluginCommand layCmd = getCommand("lay");
        if (layCmd != null) {
            layCmd.setExecutor(layExecutor);
            layCmd.setTabCompleter(layExecutor);
        }

        PoseCommand legsUpExecutor = new PoseCommand(
                config, sitManager, environmentUtil, PoseType.LEGS_UP,
                "stonesit.legsup", "stonesit.pose.*", "GSit.LegsUp", "GSit.Pose.*"
        );
        PluginCommand legsUpCmd = getCommand("legsup");
        if (legsUpCmd != null) {
            legsUpCmd.setExecutor(legsUpExecutor);
            legsUpCmd.setTabCompleter(legsUpExecutor);
        }

        SpinCommand spinExecutor = new SpinCommand(config, sitManager, environmentUtil);
        PluginCommand spinCmd = getCommand("spin");
        if (spinCmd != null) {
            spinCmd.setExecutor(spinExecutor);
            spinCmd.setTabCompleter(spinExecutor);
        }

        CrawlCommand crawlExecutor = new CrawlCommand(config, crawlManager, environmentUtil);
        PluginCommand crawlCmd = getCommand("crawl");
        if (crawlCmd != null) {
            crawlCmd.setExecutor(crawlExecutor);
            crawlCmd.setTabCompleter(crawlExecutor);
        }

        StoneSitReloadCommand reloadExecutor = new StoneSitReloadCommand(config);
        PluginCommand reloadCmd = getCommand("stonesitreload");
        if (reloadCmd != null) {
            reloadCmd.setExecutor(reloadExecutor);
            reloadCmd.setTabCompleter(reloadExecutor);
        }

        if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            try {
                this.stonesitExpansion = new StoneSitPlaceholderExpansion(sitManager, crawlManager, "stonesit");
                this.stonesitExpansion.register();
                this.gsitExpansion = new StoneSitPlaceholderExpansion(sitManager, crawlManager, "gsit");
                this.gsitExpansion.register();
            } catch (Throwable ignored) {
            }
        }

        new de.Z7534.stonesitsmp.util.GitHubUpdateChecker(this, "Z7534", "StonesitSMP", "stonesit.admin").start();

        getLogger().info("StonesitSMP v" + getDescription().getVersion() + " (Folia 26.2) wurde aktiviert.");
    }

    @Override
    public void onDisable() {
        if (sitListener != null) {
            HandlerList.unregisterAll(sitListener);
            sitListener = null;
        }
        if (crawlListener != null) {
            HandlerList.unregisterAll(crawlListener);
            crawlListener = null;
        }
        if (crawlManager != null) {
            crawlManager.stopAllCrawls();
        }
        if (sitManager != null) {
            sitManager.removeAllSeats();
            sitManager.removeAllPoses();
            sitManager.removeAllPlayerSitStacks();
        }
        if (stonesitExpansion != null) {
            try {
                stonesitExpansion.unregister();
            } catch (Throwable ignored) {
            }
            stonesitExpansion = null;
        }
        if (gsitExpansion != null) {
            try {
                gsitExpansion.unregister();
            } catch (Throwable ignored) {
            }
            gsitExpansion = null;
        }
        getLogger().info("StonesitSMP wurde deaktiviert.");
    }

    public void reload() {
        if (crawlManager != null) {
            crawlManager.stopAllCrawls();
        }
        if (sitManager != null) {
            sitManager.removeAllSeats();
            sitManager.removeAllPoses();
            sitManager.removeAllPlayerSitStacks();
        }
        if (config != null) {
            config.load();
        }
    }

    public void stopAllForPlayer(Player player) {
        if (crawlManager != null && player != null) {
            crawlManager.stopCrawl(player);
        }
        if (sitManager != null && player != null) {
            sitManager.stopAllForPlayer(player, StopReason.PLUGIN);
        }
    }

    public CrawlManager getCrawlManager() {
        return crawlManager;
    }

    public StoneSitConfig getSitConfig() {
        return config;
    }

    public SitManager getSitManager() {
        return sitManager;
    }

    public WorldGuardHook getWorldGuardHook() {
        return worldGuardHook;
    }
}

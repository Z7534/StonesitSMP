package de.Z7534.stonesitsmp;

import de.Z7534.stonesitsmp.command.PoseCommand;
import de.Z7534.stonesitsmp.command.SitCommand;
import de.Z7534.stonesitsmp.command.SpinCommand;
import de.Z7534.stonesitsmp.command.StoneSitReloadCommand;
import de.Z7534.stonesitsmp.config.StoneSitConfig;
import de.Z7534.stonesitsmp.hook.StoneSitPlaceholderExpansion;
import de.Z7534.stonesitsmp.hook.WorldGuardHook;
import de.Z7534.stonesitsmp.listener.SitListener;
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
    private EnvironmentUtil environmentUtil;
    private SitListener sitListener;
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

        this.sitListener = new SitListener(this, config, sitManager, environmentUtil);
        Bukkit.getPluginManager().registerEvents(sitListener, this);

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

        StoneSitReloadCommand reloadExecutor = new StoneSitReloadCommand(config);
        PluginCommand reloadCmd = getCommand("stonesitreload");
        if (reloadCmd != null) {
            reloadCmd.setExecutor(reloadExecutor);
            reloadCmd.setTabCompleter(reloadExecutor);
        }

        if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            try {
                this.stonesitExpansion = new StoneSitPlaceholderExpansion(sitManager, "stonesit");
                this.stonesitExpansion.register();
                this.gsitExpansion = new StoneSitPlaceholderExpansion(sitManager, "gsit");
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
        if (sitManager != null && player != null) {
            sitManager.stopAllForPlayer(player, StopReason.PLUGIN);
        }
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

package de.Z7534.stonesitsmp.manager;

import de.Z7534.stonesitsmp.StonesitSMP;
import de.Z7534.stonesitsmp.config.StoneSitConfig;
import de.Z7534.stonesitsmp.model.StopReason;
import de.Z7534.stonesitsmp.util.EnvironmentUtil;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Folia-26.2-native Verwaltung fuer /crawl (Kriechen) ueber EntityScheduler
 * und clientseitige Fake-Barrier-Bloecke.
 */
public final class CrawlManager {

    private static final BlockData BARRIER_DATA = Material.BARRIER.createBlockData();

    private final StonesitSMP plugin;
    private final StoneSitConfig config;
    private final SitManager sitManager;
    private final EnvironmentUtil environmentUtil;

    private final Map<UUID, CrawlSession> activeCrawls = new ConcurrentHashMap<>();

    public CrawlManager(StonesitSMP plugin, StoneSitConfig config, SitManager sitManager, EnvironmentUtil environmentUtil) {
        this.plugin = plugin;
        this.config = config;
        this.sitManager = sitManager;
        this.environmentUtil = environmentUtil;
    }

    public boolean isCrawling(Player player) {
        return player != null && activeCrawls.containsKey(player.getUniqueId());
    }

    public boolean startCrawl(Player player) {
        if (player == null || !player.isValid() || !player.isOnline()) {
            return false;
        }
        if (isCrawling(player)) {
            return true;
        }

        sitManager.stopAllForPlayer(player, StopReason.SWITCH);

        CrawlSession session = new CrawlSession();
        activeCrawls.put(player.getUniqueId(), session);

        player.setSwimming(true);
        applyBarrierAbove(player, player.getLocation(), session);

        if (config.isCustomMessage()) {
            config.sendActionBar(player, "action-crawl-info");
        }

        if (plugin.isEnabled()) {
            session.syncTask = player.getScheduler().runAtFixedRate(plugin, task -> {
                if (!activeCrawls.containsKey(player.getUniqueId()) || !player.isOnline()) {
                    task.cancel();
                    return;
                }
                updateCrawlPosition(player, player.getLocation());
            }, () -> activeCrawls.remove(player.getUniqueId()), 5L, 5L);
        }

        return true;
    }

    public boolean stopCrawl(Player player) {
        if (player == null) {
            return false;
        }
        CrawlSession session = activeCrawls.remove(player.getUniqueId());
        if (session == null) {
            return false;
        }

        if (session.syncTask != null) {
            session.syncTask.cancel();
            session.syncTask = null;
        }

        restoreBarrier(player, session.barrierLocation);
        session.barrierLocation = null;

        if (player.isOnline() && player.isValid()) {
            player.setSwimming(false);
        }
        return true;
    }

    public void updateCrawlPosition(Player player, Location to) {
        if (player == null || to == null) {
            return;
        }
        CrawlSession session = activeCrawls.get(player.getUniqueId());
        if (session == null) {
            return;
        }

        if (!canContinueCrawling(player, to)) {
            stopCrawl(player);
            return;
        }

        if (!player.isSwimming()) {
            player.setSwimming(true);
        }

        applyBarrierAbove(player, to, session);
    }

    public void refreshBarrierIfMatches(Player player, Location clickedBlockLoc) {
        if (player == null || clickedBlockLoc == null) {
            return;
        }
        CrawlSession session = activeCrawls.get(player.getUniqueId());
        if (session == null || session.barrierLocation == null) {
            return;
        }
        if (sameBlock(session.barrierLocation, clickedBlockLoc) && plugin.isEnabled()) {
            Location resendLoc = session.barrierLocation.clone();
            player.getScheduler().run(plugin, task -> {
                if (isCrawling(player) && player.isOnline()) {
                    player.sendBlockChange(resendLoc, BARRIER_DATA);
                }
            }, null);
        }
    }

    public void stopAllCrawls() {
        for (UUID uuid : new ArrayList<>(activeCrawls.keySet())) {
            CrawlSession session = activeCrawls.remove(uuid);
            if (session == null) continue;
            if (session.syncTask != null) {
                session.syncTask.cancel();
                session.syncTask = null;
            }
            Player player = Bukkit.getPlayer(uuid);
            if (player != null && player.isOnline()) {
                Location barrierLoc = session.barrierLocation;
                session.barrierLocation = null;
                if (plugin.isEnabled()) {
                    player.getScheduler().run(plugin, task -> {
                        restoreBarrier(player, barrierLoc);
                        if (player.isValid()) {
                            player.setSwimming(false);
                        }
                    }, null);
                } else {
                    try {
                        restoreBarrier(player, barrierLoc);
                        player.setSwimming(false);
                    } catch (Throwable ignored) {
                    }
                }
            }
        }
        activeCrawls.clear();
    }

    private boolean canContinueCrawling(Player player, Location loc) {
        if (!player.isOnline() || !player.isValid() || player.isDead()) {
            return false;
        }
        if (player.isFlying() || player.isGliding() || player.isInWater() || player.getVehicle() != null
                || player.isSleeping() || player.getGameMode() == GameMode.SPECTATOR) {
            return false;
        }
        if (!environmentUtil.isEntityInAllowedWorld(player)) {
            return false;
        }
        return environmentUtil.canUseInLocation(loc, player);
    }

    private void applyBarrierAbove(Player player, Location loc, CrawlSession session) {
        World world = loc.getWorld();
        if (world == null) {
            return;
        }

        Block above = loc.getBlock().getRelative(BlockFace.UP);
        Location newAboveLoc = above.getLocation();

        if (session.barrierLocation != null && !sameBlock(session.barrierLocation, newAboveLoc)) {
            restoreBarrier(player, session.barrierLocation);
            session.barrierLocation = null;
        }

        if (above.isPassable()) {
            if (session.barrierLocation == null || !sameBlock(session.barrierLocation, newAboveLoc)) {
                session.barrierLocation = newAboveLoc;
            }
            player.sendBlockChange(newAboveLoc, BARRIER_DATA);
        } else if (session.barrierLocation != null) {
            restoreBarrier(player, session.barrierLocation);
            session.barrierLocation = null;
        }
    }

    private void restoreBarrier(Player player, Location barrierLoc) {
        if (player == null || !player.isOnline() || barrierLoc == null || barrierLoc.getWorld() == null) {
            return;
        }
        Location locCopy = barrierLoc.clone();
        if (Bukkit.isOwnedByCurrentRegion(locCopy)) {
            if (!locCopy.getWorld().equals(player.getWorld())) {
                return;
            }
            if (!locCopy.getWorld().isChunkLoaded(locCopy.getBlockX() >> 4, locCopy.getBlockZ() >> 4)) {
                return;
            }
            player.sendBlockChange(locCopy, locCopy.getBlock().getBlockData());
        } else if (plugin.isEnabled()) {
            Bukkit.getRegionScheduler().execute(plugin, locCopy, () -> {
                if (!player.isOnline()) {
                    return;
                }
                if (!locCopy.getWorld().isChunkLoaded(locCopy.getBlockX() >> 4, locCopy.getBlockZ() >> 4)) {
                    return;
                }
                BlockData realData = locCopy.getBlock().getBlockData();
                player.getScheduler().run(plugin, task -> {
                    if (player.isOnline() && locCopy.getWorld().equals(player.getWorld())) {
                        player.sendBlockChange(locCopy, realData);
                    }
                }, null);
            });
        }
    }

    private static boolean sameBlock(Location a, Location b) {
        if (a == null || b == null || a.getWorld() == null || b.getWorld() == null) {
            return false;
        }
        return a.getWorld().equals(b.getWorld())
                && a.getBlockX() == b.getBlockX()
                && a.getBlockY() == b.getBlockY()
                && a.getBlockZ() == b.getBlockZ();
    }

    private static final class CrawlSession {
        volatile Location barrierLocation;
        volatile ScheduledTask syncTask;
    }
}

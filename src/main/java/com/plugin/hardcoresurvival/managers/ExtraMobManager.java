package com.plugin.hardcoresurvival.managers;

import com.plugin.hardcoresurvival.HardcoreSurvival;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class ExtraMobManager {

    private final HardcoreSurvival plugin;
    private final Random random;
    private final Map<World, BukkitTask> skyMobTasks;

    public ExtraMobManager(HardcoreSurvival plugin) {
        this.plugin = plugin;
        this.random = new Random();
        this.skyMobTasks = new HashMap<>();
    }

    public void startExtraMobNight(World world) {
        startSkyMobSpawning(world);
    }

    public void endExtraMobNight(World world) {
        stopSpawning(world);
    }

    private void startSkyMobSpawning(World world) {
        if (skyMobTasks.containsKey(world)) {
            return;
        }

        int skySpawnInterval = plugin.getConfig().getInt("nights.extra_mob_night.sky_mob_interval_ticks", 300);

        BukkitTask task = new BukkitRunnable() {
            @Override
            public void run() {
                if (!plugin.getNightManager().isExtraMobNight(world)) {
                    this.cancel();
                    skyMobTasks.remove(world);
                    return;
                }

                for (Player player : world.getPlayers()) {
                    if (player.getGameMode() == GameMode.CREATIVE || player.getGameMode() == GameMode.SPECTATOR) {
                        continue;
                    }

                    if (random.nextInt(100) < plugin.getConfig().getInt("nights.extra_mob_night.sky_mob_chance", 50)) {
                        spawnSkyMob(player);
                    }
                }
            }
        }.runTaskTimer(plugin, 100L, skySpawnInterval);

        skyMobTasks.put(world, task);
    }

    private void spawnSkyMob(Player player) {
        Location playerLoc = player.getLocation();
        int skyHeight = plugin.getConfig().getInt("nights.extra_mob_night.sky_spawn_height", 35);

        double offsetX = (random.nextDouble() - 0.5) * 20;
        double offsetZ = (random.nextDouble() - 0.5) * 20;

        Location spawnLoc = playerLoc.clone().add(offsetX, skyHeight, offsetZ);

        EntityType[] mobTypes = {EntityType.ZOMBIE, EntityType.SKELETON, EntityType.SPIDER, EntityType.CREEPER};
        EntityType chosenType = mobTypes[random.nextInt(mobTypes.length)];

        Entity mob = player.getWorld().spawnEntity(spawnLoc, chosenType);
        mob.setFallDistance(0);

        if (mob instanceof LivingEntity) {
            ((LivingEntity) mob).addPotionEffect(new PotionEffect(PotionEffectType.SLOW_FALLING, 100, 0));
        }

        player.getWorld().playSound(spawnLoc, Sound.ENTITY_PHANTOM_AMBIENT, 0.5f, 0.8f);
    }

    private void stopSpawning(World world) {
        if (skyMobTasks.containsKey(world)) {
            skyMobTasks.get(world).cancel();
            skyMobTasks.remove(world);
        }
    }

    public void shutdown() {
        for (BukkitTask task : skyMobTasks.values()) {
            task.cancel();
        }
        skyMobTasks.clear();
    }
}

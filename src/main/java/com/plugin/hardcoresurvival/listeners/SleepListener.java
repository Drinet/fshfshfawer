package com.plugin.hardcoresurvival.listeners;

import com.plugin.hardcoresurvival.HardcoreSurvival;
import com.plugin.hardcoresurvival.managers.NightManager;
import org.bukkit.ChatColor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerBedEnterEvent;

public class SleepListener implements Listener {

    private final HardcoreSurvival plugin;

    public SleepListener(HardcoreSurvival plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerSleep(PlayerBedEnterEvent event) {
        if (event.isCancelled()) {
            return;
        }

        NightManager.SpecialNightType nightType = plugin.getNightManager().getActiveSpecialNight(event.getPlayer().getWorld());

        if (nightType == NightManager.SpecialNightType.EXTRA_MOB) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(ChatColor.RED + "You cannot sleep during Extra Mob Night!");
        } else if (nightType == NightManager.SpecialNightType.BLOOD_MOON) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(ChatColor.DARK_RED + "The Blood Moon prevents you from sleeping!");
        }
    }
}

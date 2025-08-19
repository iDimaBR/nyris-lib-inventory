package com.github.idimabr;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class MenuTask {

    private static final Map<UUID, Menu> menus = new HashMap<>();
    private static boolean started = false;

    public static void register(Player player, Menu menu) {
        menus.put(player.getUniqueId(), menu);
        startTask(NyrisInventory.plugin);
    }

    public static void unregister(Player player) {
        menus.remove(player.getUniqueId());
    }

    private static void startTask(Plugin plugin) {
        if (started) return;
        started = true;

        new BukkitRunnable() {
            @Override
            public void run() {
                for (Map.Entry<UUID, Menu> entry : new HashMap<>(menus).entrySet()) {
                    Player player = Bukkit.getPlayer(entry.getKey());
                    if (player == null || !player.isOnline()) {
                        menus.remove(entry.getKey());
                        continue;
                    }

                    Menu menu = entry.getValue();
                    if (player.getOpenInventory().getTopInventory() != menu.inventory) {
                        menus.remove(entry.getKey());
                        continue;
                    }

                    menu.update(player);
                }
            }
        }.runTaskTimer(plugin, 20L, 20L);
    }
}

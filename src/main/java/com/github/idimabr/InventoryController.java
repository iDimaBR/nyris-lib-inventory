package com.github.idimabr;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Classe centralizada para gerenciar menus e tasks.
 */
public class InventoryController implements Listener {

    private final Map<Class<? extends Menu>, Menu> registeredMenus = new ConcurrentHashMap<>();

    public void register(Menu menu) {
        if (registeredMenus.containsKey(menu.getClass())) return;
        registeredMenus.put(menu.getClass(), menu);
    }

    public void unregister(Menu menu) {
        registeredMenus.remove(menu.getClass());
    }

    public <T extends Menu> void open(Player player, Class<T> menuClass) {
        Menu menu = registeredMenus.get(menuClass);
        if (menu == null) {
            throw new IllegalArgumentException("Menu não registrado: " + menuClass.getSimpleName());
        }
        menu.open(player);
        MenuTask.register(player, menu);
    }

    @EventHandler
    public void handleClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        Menu menu = Menu.getOpenMenu(player);
        if (menu == null) return;

        event.setCancelled(true);
        menu.handleClick(event);
    }

    @EventHandler
    public void handleClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player)) return;

        Menu menu = Menu.getOpenMenu(player);
        if (menu == null) return;

        menu.handleClose(event);
        Menu.closeMenu(player);
        MenuTask.unregister((Player) event.getPlayer());
    }
}

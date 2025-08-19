package com.github.idimabr;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public abstract class Menu {

    private static final Map<UUID, Menu> openMenus = new HashMap<>();

    protected final InventoryController controller;
    protected Inventory inventory;

    public Menu(InventoryController controller) {
        this.controller = controller;
        controller.register(this);
    }

    public abstract String getTitle(Player player);

    public abstract int getSize();

    public abstract void render(Player player);

    public void open(Player player) {
        this.inventory = Bukkit.createInventory(null, getSize(), getTitle(player));
        render(player);
        player.openInventory(inventory);
        openMenus.put(player.getUniqueId(), this);
    }

    public abstract void update(Player player);

    public void handleClick(InventoryClickEvent event) {}

    public void handleClose(InventoryCloseEvent event) {}

    public static Menu getOpenMenu(Player player) {
        return openMenus.get(player.getUniqueId());
    }

    public static void closeMenu(Player player) {
        openMenus.remove(player.getUniqueId());
    }
}

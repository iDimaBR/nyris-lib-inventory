package com.github.idimabr;

import org.bukkit.entity.Player;

public class MenuUtils {

    private final InventoryController controller;

    public MenuUtils(InventoryController controller) {
        this.controller = controller;
    }

    public <T extends Menu> void open(Player player, Class<T> clazz) {
        controller.open(player, clazz);
    }
}

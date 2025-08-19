package com.github.idimabr;

import org.bukkit.inventory.ItemStack;
import java.util.function.Consumer;

public record MenuItem(ItemStack item, Consumer<ClickContext> action) {

    public static class ClickContext {
        private final org.bukkit.entity.Player player;
        private final MenuItem menuItem;
        private final LayoutMenu menu;
        private final int slot;

        public ClickContext(org.bukkit.entity.Player player, MenuItem menuItem, LayoutMenu menu, int slot) {
            this.player = player;
            this.menuItem = menuItem;
            this.menu = menu;
            this.slot = slot;
        }

        public org.bukkit.entity.Player player() {
            return player;
        }

        public MenuItem menuItem() {
            return menuItem;
        }

        public LayoutMenu menu() {
            return menu;
        }

        public int slot() {
            return slot;
        }

        /** Permite alterar o item diretamente no inventário e no menu */
        public void setItem(ItemStack newItem) {
            menu.setItem(slot, new MenuItem(newItem, menuItem.action()));
            player.getOpenInventory().getTopInventory().setItem(slot, newItem);
        }
    }
}

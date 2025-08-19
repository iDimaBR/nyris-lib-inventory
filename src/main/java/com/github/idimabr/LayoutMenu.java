package com.github.idimabr;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;

public abstract class LayoutMenu extends Menu {

    public final String[] layout;
    private final Map<Character, List<MenuItem>> itemMap = new HashMap<>();

    public LayoutMenu(InventoryController controller, String... layout) {
        super(controller);
        this.layout = layout;
    }

    protected void setItems(char c, List<MenuItem> items) {
        itemMap.put(c, items);
    }

    public List<MenuItem> getItems(char placeholder) {
        return this.itemMap.getOrDefault(placeholder, Collections.emptyList());
    }

    public List<MenuItem> getAllOpenItems(char placeholder) {
        return getItems(placeholder);
    }

    public void setItem(int slot, MenuItem item) {
        if (slot < 0 || slot >= inventory.getSize()) {
            throw new IndexOutOfBoundsException("Slot " + slot + " is out of bounds for inventory size " + inventory.getSize());
        }
        inventory.setItem(slot, item.item());

        char placeholder = item.item().getType().name().charAt(0);
        itemMap.computeIfAbsent(placeholder, k -> new ArrayList<>()).add(item);
    }

    public void updateItem(int slot, ItemStack newItem) {
        inventory.setItem(slot, newItem);

        for (List<MenuItem> list : itemMap.values()) {
            for (int i = 0; i < list.size(); i++) {
                MenuItem mi = list.get(i);
                if (inventory.getItem(slot) != null && mi.item().isSimilar(inventory.getItem(slot))) {
                    list.set(i, new MenuItem(newItem, mi.action()));
                    return;
                }
            }
        }
    }

    public record ClickContext(Player player, MenuItem item, LayoutMenu menu, int slot) {
        public void setItem(ItemStack newItem) {
            menu.updateItem(slot, newItem);
        }
    }

    @Override
    public void render(Player player) {
        int slot = 0;
        for (String row : layout) {
            for (char c : row.toCharArray()) {
                if (itemMap.containsKey(c)) {
                    List<MenuItem> items = itemMap.get(c);
                    if (slot < inventory.getSize() && !items.isEmpty()) {
                        inventory.setItem(slot, items.get(0).item());
                        // "rota circular": move o item para o fim da lista
                        items.add(items.remove(0));
                    }
                }
                slot++;
            }
        }
    }

    @Override
    public void handleClick(org.bukkit.event.inventory.InventoryClickEvent event) {
        int slot = event.getSlot();
        if (slot < 0 || slot >= inventory.getSize()) return;

        ItemStack clicked = inventory.getItem(slot);
        if (clicked == null) return;

        for (List<MenuItem> list : itemMap.values()) {
            for (MenuItem menuItem : list) {
                if (menuItem.item().isSimilar(clicked)) {
                    menuItem.action().accept(new MenuItem.ClickContext((Player) event.getWhoClicked(), menuItem, this, slot));
                    return;
                }
            }
        }
    }
}

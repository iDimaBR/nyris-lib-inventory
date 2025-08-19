package com.github.idimabr.examples;

import com.github.idimabr.InventoryController;
import com.github.idimabr.LayoutMenu;
import com.github.idimabr.MenuItem;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class TimerInventory extends LayoutMenu {

    private int pageA = 0;
    private int pageP = 0;

    private final List<MenuItem> swords = new ArrayList<>();
    private final List<MenuItem> potions = new ArrayList<>();

    public TimerInventory(InventoryController controller) {
        super(controller,
                "OOOOOOOOO",
                "OAAAAAAAO",  // LETRA A = espadas
                "O       O",
                "OPPPPPPPO",  // LETRA P = poções
                "O  N   M O",
                "OOOOOOOOO"
        );

        // Adiciona uma espada de madeira como exemplo
        swords.add(new MenuItem(new ItemStack(Material.WOODEN_SWORD),
                ctx -> ctx.player().sendMessage("§7Você clicou na §6Espada de Madeira")));

        // Adiciona uma poção como exemplo
        potions.add(new MenuItem(new ItemStack(Material.LINGERING_POTION), ctx -> {
            ctx.player().sendMessage("§7Você clicou!");
            ItemStack updated = ctx.menuItem().item().clone();
            updated.setAmount(updated.getAmount() + 1);
            final ItemMeta meta = updated.getItemMeta();
            meta.setDisplayName("§9Oi");
            updated.setItemMeta(meta);
            ctx.setItem(updated);
        }));
    }

    @Override
    public String getTitle(Player player) {
        return "§bTimer menu";
    }

    @Override
    public int getSize() {
        return 9 * 6;
    }

    @Override
    public void render(Player player) {
        renderPage('A', swords, pageA);
        renderPage('P', potions, pageP);

        super.render(player);

        // Seta os botões de navegação com segurança
        if (inventory.getSize() > 46) inventory.setItem(46, new ItemStack(Material.ARROW));
        if (inventory.getSize() > 52) inventory.setItem(52, new ItemStack(Material.ARROW));
    }

    @Override
    public void update(Player player) {
        render(player);
    }

    private void renderPage(char slotChar, List<MenuItem> items, int page) {
        int from = page * 7;
        int to = Math.min(from + 7, items.size());
        List<MenuItem> pageItems = from < to ? new ArrayList<>(items.subList(from, to)) : new ArrayList<>();

        int itemIndex = 0;
        int slot = 0;

        for (String row : layout) {
            for (char c : row.toCharArray()) {
                if (c == slotChar) {
                    if (itemIndex < pageItems.size()) {
                        inventory.setItem(slot, pageItems.get(itemIndex++).item());
                    } else {
                        inventory.setItem(slot, null); // limpa o slot se não tiver item
                    }
                }
                slot++;
            }
        }
    }


    @Override
    public void handleClick(InventoryClickEvent event) {
        super.handleClick(event);

        Player player = (Player) event.getWhoClicked();
        int slot = event.getSlot();

        // Navegação
        if (slot == 46) { // Voltar página
            if (pageA > 0) pageA--;
            if (pageP > 0) pageP--;
            open(player);
            return;
        } else if (slot == 52) { // Próxima página
            if ((pageA + 1) * 7 < swords.size()) pageA++;
            if ((pageP + 1) * 7 < potions.size()) pageP++;
            open(player);
            return;
        }

        // Verifica se clicou em algum item da página
        handleItemClick('A', swords, pageA, slot, player);
        handleItemClick('P', potions, pageP, slot, player);
    }

    private void handleItemClick(char slotChar, List<MenuItem> items, int page, int clickedSlot, Player player) {
        int from = page * 7;
        int to = Math.min(from + 7, items.size());
        List<MenuItem> pageItems = from < to ? items.subList(from, to) : new ArrayList<>();

        int itemIndex = 0;
        int slot = 0;

        for (String row : layout) {
            for (char c : row.toCharArray()) {
                if (c == slotChar) {
                    if (slot == clickedSlot && itemIndex < pageItems.size()) {
                        MenuItem item = pageItems.get(itemIndex);
                        // Executa a ação do MenuItem
                        item.action().accept(new MenuItem.ClickContext(player, item, this, slot));
                        return; // para não executar múltiplas ações
                    }
                    itemIndex++;
                }
                slot++;
            }
        }
    }
}

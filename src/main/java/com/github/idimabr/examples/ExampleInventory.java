package com.github.idimabr.examples;

import com.github.idimabr.InventoryController;
import com.github.idimabr.LayoutMenu;
import com.github.idimabr.MenuItem;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class ExampleInventory extends LayoutMenu {

    private int pageA = 0;
    private int pageP = 0;

    private final List<MenuItem> swords = new ArrayList<>();
    private final List<MenuItem> potions = new ArrayList<>();

    public ExampleInventory(InventoryController controller) {
        super(controller,
                "OOOOOOOOO",
                "OAAAAAAAO",  // LETRA A = espadas
                "O       O",
                "OPPPPPPPO",  // LETRA P = poções
                "O  N   M O",
                "OOOOOOOOO"
        );

        // popular lista de espadas com ação
        swords.add(new MenuItem(new ItemStack(Material.WOODEN_SWORD), ctx -> ctx.player().sendMessage("§7Você clicou na §6Espada de Madeira")));
        swords.add(new MenuItem(new ItemStack(Material.STONE_SWORD), ctx -> ctx.player().sendMessage("§7Você clicou na §7Espada de Pedra")));
        swords.add(new MenuItem(new ItemStack(Material.IRON_SWORD), ctx -> ctx.player().sendMessage("§7Você clicou na §fEspada de Ferro")));
        swords.add(new MenuItem(new ItemStack(Material.DIAMOND_SWORD), ctx -> ctx.player().sendMessage("§7Você clicou na §bEspada de Diamante")));
        swords.add(new MenuItem(new ItemStack(Material.GOLDEN_SWORD), ctx -> ctx.player().sendMessage("§7Você clicou na §eEspada de Ouro")));
        swords.add(new MenuItem(new ItemStack(Material.NETHERITE_SWORD), ctx -> ctx.player().sendMessage("§7Você clicou na §8Espada de Netherite")));

        potions.add(new MenuItem(new ItemStack(Material.POTION), ctx -> ctx.player().sendMessage("§dVocê clicou em uma Poção normal")));
        potions.add(new MenuItem(new ItemStack(Material.SPLASH_POTION), ctx -> ctx.player().sendMessage("§dVocê clicou em uma Poção arremessável")));
        potions.add(new MenuItem(new ItemStack(Material.LINGERING_POTION), ctx -> ctx.player().sendMessage("§dVocê clicou em uma Poção prolongada")));
    }

    @Override
    public String getTitle(Player player) {
        return "§bMenu Dual List";
    }

    @Override
    public int getSize() {
        return 9 * 6;
    }

    @Override
    public void render(Player player) {
        int fromA = pageA * 7;
        int toA = Math.min(swords.size(), fromA + 7);
        setItems('A', new ArrayList<>(swords.subList(fromA, toA)));

        int fromP = pageP * 7;
        int toP = Math.min(potions.size(), fromP + 7);
        setItems('P', new ArrayList<>(potions.subList(fromP, toP)));

        super.render(player);

        inventory.setItem(46, new ItemStack(Material.ARROW));
        inventory.setItem(52, new ItemStack(Material.ARROW));
    }

    @Override
    public void update(Player player) {

    }

    @Override
    public void handleClick(InventoryClickEvent event) {
        super.handleClick(event); // agora funciona para os itens
        System.out.println("teste");

        Player player = (Player) event.getWhoClicked();
        int slot = event.getSlot();

        System.out.println("slot: " + slot);

        if (slot == 46) {
            if (pageA > 0) pageA--;
            if (pageP > 0) pageP--;
            open(player);
        } else if (slot == 52) {
            if ((pageA + 1) * 7 < swords.size()) pageA++;
            if ((pageP + 1) * 7 < potions.size()) pageP++;
            open(player);
        }
    }
}

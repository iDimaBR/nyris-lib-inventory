package com.github.idimabr;

import com.github.idimabr.examples.ExampleInventory;
import com.github.idimabr.examples.TimerInventory;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChatEvent;
import org.bukkit.plugin.java.JavaPlugin;

public final class NyrisInventory extends JavaPlugin implements Listener {

    public static NyrisInventory plugin;
    private InventoryController controller;


    @Override
    public void onEnable() {
        plugin = this;
        this.controller = new InventoryController();
        Bukkit.getPluginManager().registerEvents(controller, this);
        Bukkit.getPluginManager().registerEvents(this, this);

        new ExampleInventory(controller);
        new TimerInventory(controller);
    }

    @Override
    public void onDisable() {
    }

    @EventHandler
    public void onJoin(PlayerChatEvent e){
        final Player player = e.getPlayer();
        final String message = e.getMessage();
        if(message.equalsIgnoreCase("a"))
            controller.open(player, ExampleInventory.class);

        if(message.equalsIgnoreCase("b"))
            controller.open(player, TimerInventory.class);
    }
}

package me.injata.arneo;

import me.injata.arneo.itemstuff.CustomItems;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.Locale;

public class Information implements CommandExecutor, Listener {
    private Main main;


    public Information(Main main) {
        this.main = main;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String name;
        if (command.getName().equalsIgnoreCase("information")) {
            if (args.length == 0) {
                return false;
            }
            name = "information " + args[0].toLowerCase(Locale.ROOT);
        } else {
            name = "information " + command.getName().toLowerCase(Locale.ROOT);
        }

        if (main.getCustomContents().nameExists(name)) {
            ItemStack[] contents = main.getCustomContents().getContents(name);

            Inventory inventory = Bukkit.createInventory(null, contents.length, "§b" + command.getName().toLowerCase(Locale.ROOT));
            inventory.setContents(contents);
            Bukkit.getPlayer(sender.getName()).openInventory(inventory);
            return true;
        }
        sender.sendMessage("§cThis information has not been set up.");
        sender.sendMessage("§clet an admin know if you think it should be.");
        return true;


    }



    @EventHandler
    public void cancelInfo(InventoryClickEvent e) {
        if (e.getInventory() == null) {
            return;
        }

        if (!main.getCustomContents().nameExists("information " + e.getView().getTitle().replace("§b", "").toLowerCase(Locale.ROOT))) {
            return;
        }


        e.setCancelled(true);


        if (e.getCurrentItem() == null) {
            return;
        }

        if (e.getCurrentItem().getItemMeta() == null) {
            return;
        }

        if (e.getCurrentItem().getItemMeta().getLore() == null) {
            return;
        }

        if (e.getCurrentItem().getItemMeta().getLore().get(0).contains("link: ")) {
            TextComponent component = new TextComponent("§b" + e.getCurrentItem().getItemMeta().getLore().get(0));
            component.setClickEvent(new net.md_5.bungee.api.chat.ClickEvent(ClickEvent.Action.OPEN_URL, e.getCurrentItem().getItemMeta().getLore().get(0).replace("link: ", "")));
            Bukkit.getPlayer(e.getWhoClicked().getUniqueId()).spigot().sendMessage(component);
            e.getWhoClicked().closeInventory();
            return;
        }


    }
}

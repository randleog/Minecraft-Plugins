package me.injata.arneo.itemstuff;

import me.injata.arneo.Main;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;

public class CustomContents implements Listener, CommandExecutor {

    private Main main;

    private HashMap<String, ItemStack[]> kits;


    public CustomContents(Main main) {
        this.main = main;
        kits = new HashMap<>();
    }


    @EventHandler
    public void saveContents(InventoryCloseEvent e) {





        if (!e.getView().getTitle().contains("saveContents: ")) {
            return;
        }
        String name =e.getView().getTitle().replace("saveContents: ", "");

        ItemStack[] contents = e.getInventory().getContents();
        applyInfoInsert(contents);
        kits.put(name, e.getInventory().getContents());

    }
    public void applyInfoInsert(ItemStack[] contents) {
        for (int i = 0; i < contents.length; i++) {
            ItemStack ogItem = contents[i];
            if (ogItem!=null){
                if (ogItem.getItemMeta()!=null) {
                    if (ogItem.getItemMeta().getLore()!=null) {
                        if (ogItem.getItemMeta().getLore().get(0).contains("[levelinfo]")) {
                            int level = Integer.parseInt(ogItem.getItemMeta().getDisplayName().split(" ")[1]);
                            contents[i] = CustomItems.getNamedItem(ogItem.getType(),ogItem.getItemMeta().getDisplayName(), main.getExperience().getLevelPerks(level-1, level).split("\n"));
                        }
                    }
                }
            }
        }
    }
    public boolean nameExists(String name) {
        return kits.containsKey(name);
    }

    public ItemStack[] getContents(String name) {

        return kits.get(name);
    }

    public void applyQuests(String name) {
        ItemStack[] items = kits.get(name);


        for (int i = 0; i < items.length; i++) {
            if (CustomItems.itemLoreLength(items[i]) > 0) {
               if (items[i].getItemMeta().getLore().get(items[i].getItemMeta().getLore().size()-1).contains("Quest Requirement:")) {


               }
            }


        }



    }

    public void save() {

        for (Map.Entry<String, ItemStack[]> entry : kits.entrySet()) {
            main.getConfig().set("contents." + entry.getKey(), entry.getValue());
        }
        main.saveConfig();


    }
    public void restore() {

        if (!main.getConfig().contains("contents")) {
            return;
        }

        main.getConfig().getConfigurationSection("contents").getKeys(false).forEach(key -> {


            kits.put(key, ((List<ItemStack>) main.getConfig().get("contents." + key)).toArray(new ItemStack[0]));
        });

        main.getConfig().set("contents", null);

    }


    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.isOp()) {
            return false;
        }

        if (!(args.length > 0)) {
            return false;
        }

        switch(args[0]) {
            case ("list"):
                sender.sendMessage("----------------------");
                sender.sendMessage("custom contents: ");
                for (String name : kits.keySet()) {
                    sender.sendMessage(name);
                }
                sender.sendMessage("----------------------");
                return true;
            case ("delete"):
                if (!(args.length > 1)) {
                    return false;
                }
                if (!kits.containsKey(args[1])) {
                    sender.sendMessage("content doesnt exist");
                    return true;
                }
                kits.remove(args[1]);


                return true;
            case ("create"):
                if (!(args.length > 1)) {
                    return false;
                }
                ItemStack chest = new ItemStack(Material.CHEST);
                ItemMeta meta = chest.getItemMeta();
                meta.setDisplayName("saveContents: " + args[1]);
                chest.setItemMeta(meta);
                Bukkit.getPlayer(sender.getName()).getInventory().addItem(chest);

                return true;
            case ("piggybank"):
                if (!(args.length > 1)) {
                    return false;
                }
                Bukkit.getPlayer(sender.getName()).openInventory(main.getPiggyBank().getPiggyBank(Bukkit.getPlayer(args[1])));

                return true;
            case ("open"):
                if (!(args.length > 1)) {
                    return false;
                }
                if (!kits.containsKey(args[1])) {
                    sender.sendMessage("content doesnt exist");
                    return true;
                }
                ItemStack[] contents = kits.get(args[1]);


                Inventory inventory = Bukkit.createInventory(null, contents.length);
                inventory.setContents(contents);
                Bukkit.getPlayer(sender.getName()).openInventory(inventory);




                return true;
        }

        return false;
    }
}

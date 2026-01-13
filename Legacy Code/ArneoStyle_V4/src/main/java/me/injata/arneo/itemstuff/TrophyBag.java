package me.injata.arneo.itemstuff;

import me.injata.arneo.Main;
import me.injata.arneo.itemstuff.CustomItems;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.*;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;

public class TrophyBag implements Listener, CommandExecutor {


    private HashMap<UUID, ItemStack[]> trophyBags;
    private HashMap<UUID, Integer> pageIndex;
    private static final int BIGGIEST_VISUAL_SIZE = 27;
    private static final int BIGGIEST_LOGICAL_SIZE = 900;

    private static final int UPGRADE_PRICE = 50;
    private Main main;


    public TrophyBag(Main main) {
        this.main = main;

        trophyBags = new HashMap<>();
        pageIndex = new HashMap<>();

    }


    @EventHandler
    public void cancelBagEvent(InventoryCloseEvent e) {
        if (!e.getView().getTitle().equalsIgnoreCase("§f§lTrophy Bag")) {
            return;
        }
        Player player = Bukkit.getPlayer(e.getPlayer().getUniqueId());
        ItemStack[] currentContents = e.getInventory().getContents();
        saveTrophyBag(currentContents, player);
    }

    @EventHandler
    public void cancelAccessoryBag(InventoryClickEvent e) {

        if (!e.getView().getTitle().equalsIgnoreCase("§f§lTrophy Bag")) {
            return;
        }

        Player player = Bukkit.getPlayer(e.getWhoClicked().getUniqueId());
        ItemStack[] currentContents = e.getInventory().getContents();
        saveTrophyBag(currentContents, player);
        player.playSound(e.getWhoClicked().getLocation(), Sound.BLOCK_WOODEN_BUTTON_CLICK_ON, 30, 1);
        if (e.getCurrentItem() == null) {
            return;
        }

        if (e.getCurrentItem().getItemMeta() == null) {
            Bukkit.dispatchCommand(e.getWhoClicked(), "trophy");
            return;
        }


        if (e.getCurrentItem().getItemMeta().getLore() == null) {
            e.setCancelled(true);
            Bukkit.dispatchCommand(e.getWhoClicked(), "trophy");
            return;
        }
        if (e.getCurrentItem().getItemMeta().getLore().size() < 1) {
            e.setCancelled(true);
            Bukkit.dispatchCommand(e.getWhoClicked(), "trophy");
            return;
        }
        if (!e.getCurrentItem().getItemMeta().getDisplayName().contains("Trophy")) {
            e.setCancelled(true);
        }


        if (e.getCurrentItem().getItemMeta().getDisplayName().equals(main.getCustomItems().getCustomItem("scrolldown").getItemMeta().getDisplayName())) {

            pageIndex.put(e.getWhoClicked().getUniqueId(), pageIndex.getOrDefault(e.getWhoClicked().getUniqueId(), 0) + 1);

            // e.getWhoClicked().closeInventory();
        }
        if (e.getCurrentItem().getItemMeta().getDisplayName().equals(main.getCustomItems().getCustomItem("scrollup").getItemMeta().getDisplayName())) {
            pageIndex.put(e.getWhoClicked().getUniqueId(), pageIndex.getOrDefault(e.getWhoClicked().getUniqueId(), 0) - 1);

            //    e.getWhoClicked().closeInventory();
        }
        if (e.getCurrentItem().getItemMeta().getDisplayName().contains("Upgrade bag")) {
            if (main.getEconomy().getBalance(Bukkit.getOfflinePlayer(player.getUniqueId())) >= getUpgradePrice(player)) {
                main.takePlayerMoney(player.getName(),getUpgradePrice(player));


                upgradeBag(player);
                player.sendMessage("§bTrophy bag upgraded");
                //    e.getWhoClicked().closeInventory();
            }

            pageIndex.put(e.getWhoClicked().getUniqueId()
                    , Math.max(Math.min(pageIndex.getOrDefault(e.getWhoClicked().getUniqueId(), 0), trophyBags.get(e.getWhoClicked().getUniqueId()).length / 9 - 3), 0));

        }

        if (!e.getCurrentItem().getItemMeta().getDisplayName().contains("Trophy")) {
            Bukkit.dispatchCommand(e.getWhoClicked(), "trophy");
        }

    }

    private void upgradeBag(Player player) {
        ItemStack[] logicalTrophies = trophyBags.get(player.getUniqueId());

        ItemStack[] newLogicalTrophies = new ItemStack[logicalTrophies.length + 9];
        System.arraycopy(logicalTrophies, 0, newLogicalTrophies, 0, logicalTrophies.length);
        trophyBags.put(player.getUniqueId(), newLogicalTrophies);
    }


    private void saveTrophyBag(ItemStack[] contents, Player player) {
        //  player.sendMessage("saving");
        int playerIndex = pageIndex.getOrDefault(player.getUniqueId(), 0);

        int startSlot = Math.max(playerIndex * 9, 0);


        ItemStack[] logicalTrophies = trophyBags.get(player.getUniqueId());

        if (contents.length + startSlot <= logicalTrophies.length) {
            System.arraycopy(contents, 0, logicalTrophies, startSlot, contents.length);
        } else {
            logicalTrophies = new ItemStack[logicalTrophies.length + 9];
            System.arraycopy(contents, 0, logicalTrophies, startSlot, contents.length);
        }


        trophyBags.put(player.getUniqueId(), logicalTrophies);
    }



    @EventHandler
    public void setData(PlayerJoinEvent e) {

        //  firework.

        if (!trophyBags.containsKey(e.getPlayer().getUniqueId())) {
            trophyBags.put(e.getPlayer().getUniqueId(), new ItemStack[9]);
        }


    }


    public void save() {
        for (Map.Entry<UUID, ItemStack[]> entry : trophyBags.entrySet()) {

            main.getConfig().set("trophybags." + entry.getKey(), entry.getValue());

        }


        main.saveConfig();
    }

    public void restore() {
        if (main.getConfig().contains("trophybags")) {
            main.getConfig().getConfigurationSection("trophybags").getKeys(false).forEach(key -> {
                @SuppressWarnings("unckeced")
                ItemStack[] content = ((List<ItemStack>) main.getConfig().get("trophybags." + key)).toArray(new ItemStack[0]);


                trophyBags.put(UUID.fromString(key), content);
            });
            main.getConfig().set("trophybags", null);
        }


    }

    private int getUpgradePrice(Player player) {
        return (int) (UPGRADE_PRICE * (trophyBags.get(player.getUniqueId()).length * 1.0 / 9));
    }

    public void openPlayerBag(Player player) {
        int size = Math.min(trophyBags.get(player.getUniqueId()).length, BIGGIEST_VISUAL_SIZE);
        int playerIndex = pageIndex.getOrDefault(player.getUniqueId(), 0);
        ItemStack[] trophies = trophyBags.get(player.getUniqueId());
        Inventory inventory = Bukkit.createInventory(null, size, "§f§lTrophy Bag");
        int startSlot = Math.max(playerIndex * 9, 0);
        //   if (startSlot > trophies.length) {
        //       startSlot = startSlot-9;
        // }


        for (int i = 0; i < size; i++) {
            inventory.setItem(i, trophies[i + startSlot]);
        }

        int playerIndexMax = Math.max(trophies.length / 9 - 3, 0);
        ItemStack background = main.getCustomItems().getCustomItem("background");
        ItemMeta itemMeta = background.getItemMeta();
        LinkedList<String> newLore = new LinkedList<>();

        if (trophies.length + 9 < BIGGIEST_LOGICAL_SIZE) {
            newLore.add("§7" + trophies.length + " -> " + (trophies.length + 9));


            itemMeta.setDisplayName("§6Upgrade bag: $" + getUpgradePrice(player));
        } else {
            newLore.add("§7Maximum slot upgrade");


        }
        itemMeta.setLore(newLore);
        background.setItemMeta(itemMeta);
        for (int i = 8; i < size; i += 9) {

            inventory.setItem(i, background.clone());

        }

        if (trophies.length > BIGGIEST_VISUAL_SIZE && !(playerIndexMax == playerIndex)) {
            LinkedList<String> downLore = new LinkedList<>();
            downLore.add("§7index: " + playerIndex + " / " + playerIndexMax);

            inventory.setItem(BIGGIEST_VISUAL_SIZE - 1, CustomItems.setItemLore(main.getCustomItems().getCustomItem("scrolldown"), downLore));
        } else {
            if (size > 9) {
                inventory.setItem(size - 1, main.getCustomItems().getCustomItem("background"));
            }
        }
        if (playerIndex > 0) {
            LinkedList<String> uplore = new LinkedList<>();

            uplore.add("§7index: " + playerIndex + " / " + playerIndexMax);

            inventory.setItem(8, CustomItems.setItemLore(main.getCustomItems().getCustomItem("scrollup"), uplore));

        } else {
            if (size > 19) {
                inventory.setItem(8, main.getCustomItems().getCustomItem("background"));
            }

        }
        player.openInventory(inventory);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length > 1) {
            if (args[0].equalsIgnoreCase("takeslot")) {
                UUID uuid = (Bukkit.getOfflinePlayer(args[1]).getUniqueId());
                if (trophyBags.containsKey(uuid)) {
                    if (trophyBags.get(uuid).length > 9) {
                        int lengthBefore = trophyBags.get(uuid).length;
                        trophyBags.put(uuid, Arrays.copyOf(trophyBags.get(uuid), trophyBags.get(uuid).length - 9));
                        sender.sendMessage(lengthBefore + " -> " + trophyBags.get(uuid).length);
                    }
                }
            }
        }
        Player player = Bukkit.getPlayer(sender.getName());
        pageIndex.put(player.getUniqueId()
                , Math.max(Math.min(pageIndex.getOrDefault(player.getUniqueId(), 0), trophyBags.get(player.getUniqueId()).length / 9 - 3), 0));
        openPlayerBag(Bukkit.getPlayer(sender.getName()));

        return true;
    }
}

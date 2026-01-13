package me.injata.arneo.itemstuff;

import me.injata.arneo.Main;
import me.injata.arneo.itemstuff.CustomItems;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class PiggyBank implements Listener {


    HashMap<UUID, Inventory> piggyBanks;
    private Main main;

    private HashMap<UUID, Integer> gold;


    public PiggyBank(Main main) {
        this.main = main;
        piggyBanks = new HashMap<>();
        gold = new HashMap<>();
    }

    public int getLevelFromSlot(int slot) {


        return ((slot) / 2);
    }

    @EventHandler
    public void openEnderchest(InventoryOpenEvent e) {
        if (e.getInventory().getType() == InventoryType.ENDER_CHEST) {
            for (int i = 9; i < 27; i++) {
                ItemStack item = main.getCustomItems().getCustomItem("background");

                e.getInventory().setItem(i, item);
            }
        }
    }

    @EventHandler
    public void cancelEnderchest(InventoryClickEvent e) {


        if (!(e.getInventory().getType() == InventoryType.ENDER_CHEST)) {
            return;
        }

        if (e.getCurrentItem() == null) {
            return;
        }
        if (e.getCurrentItem() == null) {
            return;
        }
        if (e.getCurrentItem().getItemMeta() == null) {
            return;
        }

        if (e.getCurrentItem().getItemMeta().getDisplayName().equals("§6Gold Bar")
                || e.getCurrentItem().getItemMeta().getDisplayName().equals("§6Penny")
                || e.getCurrentItem().getItemMeta().getDisplayName().equals("§6Stack of Gold")) {
            e.getWhoClicked().sendMessage("§ccant put gold in enderchest. must use piggybank");
            e.setCancelled(true);
        }


    }

    @EventHandler
    public void cancelPiggyBank(InventoryClickEvent e) {

        if (!e.getView().getTitle().equalsIgnoreCase("§dPiggy Bank")) {
            return;
        }

        //save items
        ItemStack[] contents = e.getInventory().getContents();
        int slots = getSlotNum(Bukkit.getPlayer(e.getWhoClicked().getUniqueId()));
        for (int i = 0; i < slots; i++) {
            piggyBanks.get(e.getWhoClicked().getUniqueId()).setItem(i, contents[i]);
        }

        if (e.getCurrentItem() == null) {
            return;
        }

        if (e.getCurrentItem().getItemMeta() == null) {
            return;
        }
        if (e.getCurrentItem().getItemMeta().getDisplayName() == null) {
            return;
        }
        if (e.getCurrentItem().getItemMeta().getDisplayName().equalsIgnoreCase("§dPiggy Bank")) {
            e.getWhoClicked().sendMessage("§cyou cant put that in there!");
            e.setCancelled(true);
        }

    }


    public Inventory getPiggyBank(Player player) {
        return piggyBanks.get(player.getUniqueId());
    }

    public Integer getSavedGold(Player player) {
        return gold.getOrDefault(player.getUniqueId(), 0);
    }


    @EventHandler
    public void closePiggy(InventoryCloseEvent e) {


        if (!e.getView().getTitle().equalsIgnoreCase("§dPiggy Bank")) {
            return;
        }
        //save items
        ItemStack[] contents = e.getInventory().getContents();
        int slots = getSlotNum(Bukkit.getPlayer(e.getPlayer().getUniqueId()));
        for (int i = 0; i < slots; i++) {
            piggyBanks.get(e.getPlayer().getUniqueId()).setItem(i, contents[i]);
        }

        gold.put(e.getPlayer().getUniqueId(), getTotalGold(Bukkit.getPlayer(e.getPlayer().getUniqueId())));

        main.applySidebar(Bukkit.getPlayer(e.getPlayer().getUniqueId()));

    }

    public Integer getTotalGold(Player player) {
        int slots = getSlotNum(player);
        ItemStack[] contents = piggyBanks.getOrDefault(player.getUniqueId(), Bukkit.createInventory(null,9)).getContents();
        double total = 0;

        for (int i = 0; i < slots; i++) {
            if (!(contents[i] == null)) {
                if (contents[i].getType() == Material.GOLD_NUGGET) {
                    total += contents[i].getAmount() / 10.0;
                } else if (contents[i].getType() == Material.GOLD_INGOT) {
                    total += contents[i].getAmount();
                }
            }
        }

        return (int) total;

    }

    @EventHandler
    public void setData(PlayerJoinEvent e) {

        //  firework.


        if (!piggyBanks.containsKey(e.getPlayer().getUniqueId())) {
            piggyBanks.put(e.getPlayer().getUniqueId(), Bukkit.createInventory(null, 54, "§dPiggy Bank"));
        }

        gold.put(e.getPlayer().getUniqueId(), getTotalGold(e.getPlayer()));


    }

    public int getSlotNum(Player player) {
        int buff = 0;
        if (main.getAccessoryBag().playerHasAccessory(player, CustomItems.CustomItem.piggybankaccessory.getItemName())) {
            buff++;
        }


        return Math.min(player.getLevel() * 2 + 1 + buff, 54);
    }

    public int getupSlotNum(Player player) {


        return Math.min(Math.max((((getSlotNum(player)) / 9) + 1) * 9, 18), 54);
    }


    public ItemStack[] getInventory(Player player) {
        ItemStack[] items = piggyBanks.get(player.getUniqueId()).getContents();

        ItemStack[] newItems = new ItemStack[getupSlotNum(player)];
        int slots = getSlotNum(player);
        for (int i = 0; i < newItems.length; i++) {
            newItems[i] = items[i];
        }
        for (int i = slots; i < newItems.length; i++) {
            newItems[i] = main.getCustomItems().getNamedItem(main.getCustomItems().getCustomItem("background"), "§clocked", "§r§eunlocked at level " + getLevelFromSlot(i + 1));
        }
        return newItems;
    }

    @EventHandler
    public void piggyBank(PlayerInteractEvent e) {

        if (!e.getPlayer().getItemInHand().getType().equals(Material.PLAYER_HEAD)) {
            return;
        }
        if (!main.isRightClick(e)) {
            return;
        }
        if (e.getPlayer().getItemInHand().getItemMeta() == null) {
            return;
        }
        if (!e.getPlayer().getItemInHand().getItemMeta().getDisplayName().equals("§dPiggy Bank")) {
            return;
        }

        if (!main.isSafe(e.getPlayer())) {
            e.getPlayer().sendMessage("§cmust be in a safezone to open piggy bank");
            return;
        }

        Inventory inventory = Bukkit.createInventory(null, getupSlotNum(e.getPlayer()), "§dPiggy Bank");
        inventory.setContents(getInventory(e.getPlayer()));

        e.getPlayer().playSound(e.getPlayer().getLocation(), Sound.ENTITY_CHICKEN_EGG, 10, 1);
        e.getPlayer().openInventory(inventory);


    }

    public void save() {
        for (Map.Entry<UUID, Inventory> entry : piggyBanks.entrySet()) {

            main.getConfig().set("piggybanks." + entry.getKey(), entry.getValue().getContents());

        }
        main.saveConfig();
    }

    public void restore() {
        if (main.getConfig().contains("piggybanks")) {
            main.getConfig().getConfigurationSection("piggybanks").getKeys(false).forEach(key -> {
                @SuppressWarnings("unckeced")
                ItemStack[] content = ((List<ItemStack>) main.getConfig().get("piggybanks." + key)).toArray(new ItemStack[0]);
                Inventory inventory = Bukkit.createInventory(null, 54, "§dPiggy Bank");
                inventory.setContents(content);
                piggyBanks.put(UUID.fromString(key), inventory);
            });
            main.getConfig().set("piggybanks", null);
        }
    }
}

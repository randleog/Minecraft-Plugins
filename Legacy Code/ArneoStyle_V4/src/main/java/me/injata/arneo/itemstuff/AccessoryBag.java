package me.injata.arneo.itemstuff;

import me.injata.arneo.Main;


import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.inventory.*;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.*;

public class AccessoryBag implements Listener {


    private HashMap<UUID, Inventory> accessorybags;

    private HashMap<UUID, AccessoryProfile> accessoryProfiles;


    private Main main;


    public AccessoryBag(Main main) {
        this.main = main;

        accessorybags = new HashMap<>();
        accessoryProfiles = new HashMap<>();


    }


    @EventHandler
    public void cancelAccessoryBag(InventoryClickEvent e) {

        if (!e.getView().getTitle().equalsIgnoreCase("§cAccessory Bag")) {
            return;
        }

        if (e.getCurrentItem() == null) {
            return;
        }

        if (e.getCurrentItem().getItemMeta() == null) {
            return;
        }


        if (e.getCurrentItem().getItemMeta().getLore() == null) {
            e.setCancelled(true);
            return;
        }
        if (e.getCurrentItem().getItemMeta().getLore().size() < 1) {
            e.setCancelled(true);
            return;
        }
        if (!e.getCurrentItem().getItemMeta().getLore().get(0).contains("Accessory")) {
            e.setCancelled(true);
            return;
        }

        if (e.getCurrentItem().getItemMeta().getLore().get(e.getCurrentItem().getItemMeta().getLore().size() - 1).contains("Level Req: ")) {
            List<String> lore = e.getCurrentItem().getItemMeta().getLore();
            int level = Integer.parseInt(lore.get(lore.size() - 1).replace("§5§lLevel Req: ", ""));
            if (Bukkit.getPlayer(e.getWhoClicked().getUniqueId()).getLevel() < level) {
                e.getWhoClicked().sendMessage("§cLevel is too low to equip this accessory.");
                e.setCancelled(true);
                return;
            }
        }
       // String name = e.getCurrentItem().getItemMeta().getDisplayName();
     //  e.setCurrentItem(main.getCustomItems().getCustomItemFromDisplay(name));

        if (main.isSafe( Bukkit.getPlayer(e.getWhoClicked().getUniqueId()))) {
            Bukkit.getPlayer(e.getWhoClicked().getUniqueId()).playSound(e.getWhoClicked().getLocation(), Sound.BLOCK_WOODEN_BUTTON_CLICK_ON, 30, 1);
        } else {
            Bukkit.getPlayer(e.getWhoClicked().getUniqueId()).playSound(e.getWhoClicked().getLocation(), Sound.ENTITY_VILLAGER_NO, 30, 1);
            e.getWhoClicked().sendMessage("§ccan only swap in a safezone");
        }
      //  slotTimings(e);


    }


    @EventHandler
    public void foodEvent(FoodLevelChangeEvent e) {

        if (main.getDuelHandler().isPlayerInDuel(e.getEntity().getUniqueId())) {
            return;
        }
        if (e.getFoodLevel() > Bukkit.getPlayer(e.getEntity().getName()).getFoodLevel()) {
            if (playerHasAccessory(Bukkit.getPlayer(e.getEntity().getName()), CustomItems.CustomItem.cakebracelet.getItemName())) {
                e.setFoodLevel((e.getFoodLevel() - Bukkit.getPlayer(e.getEntity().getName()).getFoodLevel()) * 2 + Bukkit.getPlayer(e.getEntity().getName()).getFoodLevel());
            }
        }
    }


    public Inventory getAccessoryBag(Player player) {
        return accessorybags.get(player.getUniqueId());
    }

    public boolean playerHasAccessory(Player player, String accessoryName) {

        if (!accessoryProfiles.containsKey(player.getUniqueId())) {
            return false;
        }

        return accessoryProfiles.get(player.getUniqueId()).hasAccessory(accessoryName);

    }


    @EventHandler
    public void closeAccessory(InventoryCloseEvent e) {


        if (!e.getView().getTitle().equalsIgnoreCase("§cAccessory Bag")) {
            return;
        }
        main.modifiers(Bukkit.getPlayer(e.getPlayer().getUniqueId()));
        //save items
        ItemStack[] contents = e.getInventory().getContents();
        int slots = getSlotNum(Bukkit.getPlayer(e.getPlayer().getUniqueId()));
        for (int i = 0; i < slots; i++) {
            accessorybags.get(e.getPlayer().getUniqueId()).setItem(i, contents[i]);
        }

        accessoryProfiles.put(e.getPlayer().getUniqueId()
                , new AccessoryProfile(e.getPlayer().getUniqueId(), accessorybags.get(e.getPlayer().getUniqueId()).getContents(), System.currentTimeMillis()));
        if (main.isDoingParkour(e.getPlayer().getName())) {
            return;
        }

        applyVisionTotem(Bukkit.getPlayer(e.getPlayer().getUniqueId()));


    }

    @EventHandler
    public void setData(PlayerJoinEvent e) {

        //  firework.

        if (!accessorybags.containsKey(e.getPlayer().getUniqueId())) {
            accessorybags.put(e.getPlayer().getUniqueId(), Bukkit.createInventory(null, 9, "§cAccessory Bag"));
        }

        accessoryProfiles.put(e.getPlayer().getUniqueId(), new AccessoryProfile(e.getPlayer().getUniqueId(), accessorybags.get(e.getPlayer().getUniqueId()).getContents(), System.currentTimeMillis()));


    }

    public int getSlotNum(Player player) {


        return Math.min((int) (player.getLevel() * 0.5) + 1, 9);
    }

    public int getLevelFromSlot(int slot) {


        return ((slot - 1) * 2);
    }


    public ItemStack[] getInventory(Player player) {
        ItemStack[] items = accessorybags.get(player.getUniqueId()).getContents();

        ItemStack[] newItems = new ItemStack[9];
        int slots = getSlotNum(player);
        System.arraycopy(items, 0, newItems, 0, newItems.length);
        for (int i = slots; i < newItems.length; i++) {
            newItems[i] = main.getCustomItems().getNamedItem(main.getCustomItems().getCustomItem("background"), "§clocked", "§r§eunlocked at level " + getLevelFromSlot(i + 1));
        }
        return newItems;
    }

    public AccessoryProfile getAccessoryProfile(UUID uuid) {
        return accessoryProfiles.get(uuid);
    }

    @EventHandler
    public void openBag(PlayerInteractEvent e) {
        if (e.getPlayer().getInventory().getItemInMainHand() == null) {
            return;
        }

        if (!e.getPlayer().getInventory().getItemInMainHand().getType().equals(Material.PLAYER_HEAD)) {
            return;
        }

        if (!main.isRightClick(e)) {
            return;
        }

        if (e.getPlayer().getInventory().getItemInMainHand().getItemMeta() == null) {
            return;
        }

        if (!e.getPlayer().getInventory().getItemInMainHand().getItemMeta().getDisplayName().equals("§cAccessory Bag")) {
            return;
        }


        Inventory inventory = Bukkit.createInventory(null, 9, "§cAccessory Bag");
        inventory.setContents(getInventory(e.getPlayer()));


        e.getPlayer().openInventory(inventory);
        e.getPlayer().playSound(e.getPlayer().getLocation(), Sound.ENTITY_HORSE_ARMOR, 1, 1);


    }

    public void applyVisionTotem(Player player) {

        if (!accessoryProfiles.containsKey(player.getUniqueId())) {

            return;
        }

        if (!accessoryProfiles.get(player.getUniqueId()).hasAccessory(main.getCustomItems().getCustomItem("visiontotem").getItemMeta().getDisplayName())) {

            if (player.hasPotionEffect(PotionEffectType.NIGHT_VISION)) {
                player.removePotionEffect(PotionEffectType.NIGHT_VISION);
            }
            return;
        }

        player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, Integer.MAX_VALUE, 0, false, false));

    }

    public void save() {
        for (Map.Entry<UUID, Inventory> entry : accessorybags.entrySet()) {

            main.getConfig().set("accessorybags." + entry.getKey(), entry.getValue().getContents());

        }


        main.saveConfig();
    }

    public void restore() {
        if (main.getConfig().contains("accessorybags")) {
            main.getConfig().getConfigurationSection("accessorybags").getKeys(false).forEach(key -> {
                @SuppressWarnings("unckeced")
                ItemStack[] content = ((List<ItemStack>) main.getConfig().get("accessorybags." + key)).toArray(new ItemStack[0]);
                Inventory inventory = Bukkit.createInventory(null, 9, "§cAccessory Bag");
                inventory.setContents(content);
                accessorybags.put(UUID.fromString(key), inventory);
            });
            main.getConfig().set("accessorybags", null);
        }


    }
}

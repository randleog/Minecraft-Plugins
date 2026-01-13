package me.injata.arneo.npcstuff;

import me.injata.arneo.itemstuff.AccessoryProfile;
import me.injata.arneo.itemstuff.CustomItems;
import me.injata.arneo.Enchant;
import me.injata.arneo.Main;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

public class Blacksmith implements Listener, CommandExecutor {

    private Main main;

    public Blacksmith(Main main) {
        this.main = main;
    }

    private HashMap<String, String> trades = new HashMap<>();


    @EventHandler
    public void closeBlacksmith(InventoryCloseEvent e) {
        if (e.getInventory() == null) {
            return;
        }

        if (!e.getView().getTitle().equalsIgnoreCase("Blacksmith")) {

            return;
        }

        Player player = Bukkit.getPlayer(e.getPlayer().getUniqueId());
        if (e.getInventory().getItem(21) != null) {

            main.getCustomItems().givePlayerItem(player, e.getInventory().getItem(21));
        }
        if (e.getInventory().getItem(23) != null) {
            main.getCustomItems().givePlayerItem(player, e.getInventory().getItem(23));

        }


    }


    private void tradeBlacksmith(ItemStack item1, ItemStack item2, InventoryClickEvent e, String key, int left, int right) {
        CustomItems customItems = main.getCustomItems();

        key = key.replace("null", "_");

        String result = trades.get(key);
        boolean keeplore = false;
        LinkedList<String> lore = new LinkedList<>();
        int amountleft = 1;
        if (result.contains("[amountleft]")) {
            amountleft = Integer.parseInt(result.split("\\[amountleft]")[1]);

            result = result.replace("[amountleft]" + amountleft + "[amountleft]", "");

            if (item1.getAmount() < amountleft) {
                return;
            }
        }
        int amountright = 1;
        if (result.contains("[amountright]")) {
            amountright = Integer.parseInt(result.split("\\[amountright]")[1]);

            result = result.replace("[amountright]" + amountright + "[amountright]", "");
            if (item2.getAmount() < amountright) {
                return;
            }


        }

        int amountout = 1;
        if (result.contains("[amountout]")) {
            amountout = Integer.parseInt(result.split("\\[amountout]")[1]);

            result = result.replace("[amountout]" + amountout + "[amountout]", "");



        }
        if (result.contains("[price]")) {
            int price = Integer.parseInt(result.split("\\[price]")[1]);

            result = result.replace("[price]" + price + "[price]", "");
            if (main.getEconomy().getBalance(Bukkit.getOfflinePlayer(e.getWhoClicked().getUniqueId())) >= price) {

                main.takePlayerMoney(e.getWhoClicked().getName(), price);
            } else {
                return;
            }

        }
        if (result.contains("[keeplorefirst]")) {

            result = result.replace("[keeplorefirst]", "");
            keeplore = true;

            if (item1.getItemMeta().getLore() != null) {
                lore.addAll(item1.getItemMeta().getLore());
            }
        } else if (result.contains("[keeploresecond]")) {

            result = result.replace("[keeploresecond]", "");
            keeplore = true;
            if (item2.getItemMeta().getLore() != null) {
                lore.addAll(item2.getItemMeta().getLore());
            }

        }

        boolean keepitemright = false;
        if (result.contains("[keepitemright]")) {
            result = result.replace("[keepitemright]", "");
            keepitemright = true;

        }

        boolean keepitemleft = false;
        if (result.contains("[keepitemleft]")) {
            result = result.replace("[keepitemleft]", "");
            keepitemleft = true;

        }
        ItemStack item = customItems.getCustomItem(result);
        item.setAmount(amountout);


        e.getInventory().setItem(40, new ItemStack(Material.AIR));

        if (keeplore) {


            ItemMeta itemMeta = item.getItemMeta();
            itemMeta.setLore(lore);
            item.setItemMeta(itemMeta);
        }


        Player player = Bukkit.getPlayer(e.getWhoClicked().getUniqueId());
        customItems.givePlayerItem(player, item);

        ItemStack slot1 = e.getInventory().getItem(21);


        if (!keepitemleft) {
            if (slot1 != null) {
                if (slot1.getAmount() > amountleft) {
                    slot1.setAmount(e.getInventory().getItem(left).getAmount() - amountleft);
                } else {
                    e.getInventory().setItem(left, new ItemStack(Material.AIR));
                }
            }
        }

        if (!keepitemright) {
            ItemStack slot2 = e.getInventory().getItem(right);
            if (slot2 != null) {
                if (slot2.getAmount() > amountright) {
                    slot2.setAmount(slot2.getAmount() - amountright);
                } else {
                    e.getInventory().setItem(right, new ItemStack(Material.AIR));
                }
            }
        }


    }

    @EventHandler
    public void cancelRecpies(InventoryClickEvent e) {

        if (!e.getView().getTitle().equalsIgnoreCase("§cBlacksmith Recipes")) {
            return;
        }
        e.setCancelled(true);
        Player player = Bukkit.getPlayer(e.getWhoClicked().getUniqueId());


        if (e.getCurrentItem() == null) {
            return;
        }

        if (e.getCurrentItem().getItemMeta() == null) {
            return;
        }


        if (e.getCurrentItem().getItemMeta().getDisplayName().equals(main.getCustomItems().getCustomItem("scrolldown").getItemMeta().getDisplayName())) {

            index.put(e.getWhoClicked().getUniqueId(), index.getOrDefault(e.getWhoClicked().getUniqueId(), 0) + 1);

            // e.getWhoClicked().closeInventory();
        }
        if (e.getCurrentItem().getItemMeta().getDisplayName().equals(main.getCustomItems().getCustomItem("scrollup").getItemMeta().getDisplayName())) {
            index.put(e.getWhoClicked().getUniqueId(), index.getOrDefault(e.getWhoClicked().getUniqueId(), 0) - 1);

            //    e.getWhoClicked().closeInventory();
        }

        openRecipes(player);


    }

    @EventHandler
    public void blacksmithGUI(InventoryClickEvent e) {


        if (e.getClickedInventory() == null) {
            return;
        }
        //  if (e.getClickedInventory().get)

        if (!e.getView().getTitle().equalsIgnoreCase("Blacksmith")) {

            return;
        }

        if (!main.testGUIClick(e.getWhoClicked().getUniqueId())) {
            e.setCancelled(true);
            return;
        }
        if (e.getSlot() == 40) {
            e.setCancelled(true);
            CustomItems customItems = main.getCustomItems();
            ItemStack[] contents = e.getInventory().getContents();
            ItemStack item1 = CustomItems.getNamedItem(Material.STONE, "_");
            ItemStack item2 = CustomItems.getNamedItem(Material.STONE, "_");
            if (contents[21] != null) {
                item1 = contents[21].clone();

            }
            if (contents[23] != null) {

                item2 = contents[23].clone();
            }
            String key1 = customItems.getCustomItemStringFromDisplay(item1.getItemMeta().getDisplayName()) + "," + customItems.getCustomItemStringFromDisplay((item2.getItemMeta().getDisplayName()));
            String key2 = customItems.getCustomItemStringFromDisplay(item2.getItemMeta().getDisplayName()) + "," + customItems.getCustomItemStringFromDisplay((item1.getItemMeta().getDisplayName()));
            key1 = key1.replace("null", "_");
            key2 = key2.replace("null", "_");

            if (trades.containsKey(key1)) {
                tradeBlacksmith(item1, item2, e, key1, 21, 23);

                return;
            } else if (trades.containsKey(key2)) {
                tradeBlacksmith(item2, item1, e, key2, 23, 21);


                return;
            }

            if (e.getInventory().getItem(40) == null) {

                return;
            }

            int price = 0;
            if (e.getInventory().getItem(40) != null) {
                price = getPrice(e.getInventory().getItem(40));
            }
            if (price > 0) {
                if (main.getEconomy().getBalance(Bukkit.getOfflinePlayer(e.getWhoClicked().getUniqueId())) >= price) {
                    main.takePlayerMoney(e.getWhoClicked().getName(), price);
                    e.getWhoClicked().getInventory().addItem(CustomItems.cutLore(e.getInventory().getItem(40), 2));


                    if (e.getInventory().getItem(21).getAmount() > 1) {

                        item1.setAmount(item1.getAmount() - 1);
                        e.getWhoClicked().getInventory().addItem(item1);
                    }
                    if (e.getInventory().getItem(23).getAmount() > 1) {

                        item1.setAmount(item1.getAmount() - 1);
                        e.getWhoClicked().getInventory().addItem(item1);
                    }
                    e.getInventory().setItem(21, null);
                    e.getInventory().setItem(23, null);
                    e.getWhoClicked().getInventory();

                } else {
                    e.getWhoClicked().sendMessage("§cNot enough money!");
                }

            }
        }

        if (!e.getClickedInventory().equals(e.getWhoClicked().getInventory())) {
            if (!((e.getSlot() == 40 || e.getSlot() == 21 || e.getSlot() == 23))) {
                e.setCancelled(true);

            }
            if (e.getSlot() == 8) {
                openRecipes(Bukkit.getPlayer(e.getWhoClicked().getUniqueId()));
            }
        }

        e.getInventory().setItem(40, null);
        new BukkitRunnable() {

            @Override
            public void run() {
                updateBlacksmith(e);
            }
        }.runTaskLater(main, (int) (Math.random() * 6) + 2);

    }

    HashMap<UUID, Integer> index = new HashMap<>();

    public void openRecipes(Player player) {
        ItemStack[] recipies = getRecipeList();
        int size = 45;
        int playerIndex = index.getOrDefault(player.getUniqueId(), 0);

        int playerIndexMax = Math.max(recipies.length / 9 - 5, 0);
        playerIndex = Math.min(playerIndexMax, playerIndex);


        Inventory inventory = Bukkit.createInventory(null, size, "§cBlacksmith Recipes");
        int startSlot = Math.max(playerIndex * 9, 0);


        for (int i = 0; i < size; i++) {
            inventory.setItem(i, recipies[i + startSlot]);
        }


        ItemStack background = main.getCustomItems().getCustomItem("background");


        for (int i = 8; i < size; i += 9) {

            inventory.setItem(i, background.clone());

        }

        if (!(playerIndexMax == playerIndex)) {
            LinkedList<String> downLore = new LinkedList<>();
            downLore.add("§7index: " + playerIndex + " / " + playerIndexMax);

            inventory.setItem(size - 1, CustomItems.setItemLore(main.getCustomItems().getCustomItem("scrolldown"), downLore));
        } else {
            inventory.setItem(size - 1, main.getCustomItems().getCustomItem("background"));
        }
        if (playerIndex > 0) {
            LinkedList<String> uplore = new LinkedList<>();

            uplore.add("§7index: " + playerIndex + " / " + playerIndexMax);

            inventory.setItem(8, CustomItems.setItemLore(main.getCustomItems().getCustomItem("scrollup"), uplore));

        } else {

            inventory.setItem(8, main.getCustomItems().getCustomItem("background"));


        }
        player.openInventory(inventory);
    }

    private ItemStack[] getRecipeList() {
        if (recipelist ==null) {
            saveRecipeList();
        }
        return recipelist;
    }

    private ItemStack[] recipelist;

    private void saveRecipeList() {
        ItemStack[] contents = new ItemStack[Math.max((trades.keySet().size() + 1) * 9, 45)];
        ItemStack book = CustomItems.getNamedItem(Material.BOOK, "§5Mystical book");
        ItemStack any = main.getCustomItems().getCustomItem("anyitem");
        ItemStack anvil = main.getCustomItems().getCustomItem("equals");
        ItemStack plus = main.getCustomItems().getCustomItem("plus");
        ItemStack anyEnchant = CustomItems.getNamedItem(any, "§AAny Item", "§7Mystical upgrade");
        contents[0] = any;
        contents[1] = plus;
        contents[2] = book;
        contents[3] = anvil;
        contents[4] = anyEnchant;

        if (contents.length < 15) {
            recipelist = contents;
            return;
        }

        CustomItems customItems = main.getCustomItems();
        int i = 9;
        for (String string : trades.keySet()) {
            String[] items = string.split(",");
            String result = trades.get(string);

            ItemStack item1 = customItems.getCustomItem(items[0]);
            ItemStack item2 = customItems.getCustomItem(items[1]);

            boolean keeplore = false;
            LinkedList<String> lore = new LinkedList<>();
            int price = 0;
            if (result.contains("[price]")) {
                price = Integer.parseInt(result.split("\\[price]")[1]);

                result = result.replace("[price]" + price + "[price]", "");

                keeplore = true;
                lore.addAll(getAddPrice(price));

            }
            if (result.contains("[keeplorefirst]")) {

                result = result.replace("[keeplorefirst]", "");
                keeplore = true;

                if (item1.getItemMeta().getLore() != null) {
                    lore.addAll(item1.getItemMeta().getLore());
                }
                CustomItems.addLore(item1,"§7[Item lore kept]");
            } else if (result.contains("[keeploresecond]")) {

                result = result.replace("[keeploresecond]", "");
                keeplore = true;
                if (item2.getItemMeta().getLore() != null) {
                    lore.addAll(item2.getItemMeta().getLore());
                }
                CustomItems.addLore(item2,"§7[Item lore kept]");
            }
            int amountleft = 1;
            if (result.contains("[amountleft]")) {
                amountleft = Integer.parseInt(result.split("\\[amountleft]")[1]);

                result = result.replace("[amountleft]" + amountleft + "[amountleft]", "");


            }
            int amountright = 1;
            if (result.contains("[amountright]")) {
                amountright = Integer.parseInt(result.split("\\[amountright]")[1]);

                result = result.replace("[amountright]" + amountright + "[amountright]", "");


            }
            int amountout = 1;
            if (result.contains("[amountout]")) {
                amountout = Integer.parseInt(result.split("\\[amountout]")[1]);

                result = result.replace("[amountout]" + amountout + "[amountout]", "");


            }

            boolean keepitemright = false;
            if (result.contains("[keepitemright]")) {
                result = result.replace("[keepitemright]", "");
                keepitemright = true;

            }

            boolean keepitemleft = false;
            if (result.contains("[keepitemleft]")) {
                result = result.replace("[keepitemleft]", "");
                keepitemleft = true;

            }

            if (keepitemleft) {
                CustomItems.addLore(item1, "§7[Not taken away]");
            }
            if (keepitemright) {
                CustomItems.addLore(item2, "§7[Not taken away]");
            }
            if (item1 !=null) {
                item1.setAmount(amountleft);
            }
            if (item2 !=null) {
                item2.setAmount(amountright);
            }

            ItemStack item = customItems.getCustomItem(result);
            item.setAmount(amountout);
            if (keeplore) {


                ItemMeta itemMeta = item.getItemMeta();
                itemMeta.setLore(lore);
                item.setItemMeta(itemMeta);
            }

            contents[i] = item1;
            contents[i + 1] = plus.clone();
            contents[i + 2] = item2;
            contents[i + 3] = anvil;
            contents[i + 4] = item;
            i += 9;
        }

        recipelist = contents;


    }

    public int getPrice(ItemStack item) {
        if (item.getItemMeta().getLore() != null) {
            if (item.getItemMeta().getLore().get(0).contains("Upgrade")) {
                return (Integer.parseInt(item.getItemMeta().getLore().get(1).replace("§6$", "")));
            }
        }
        return -1;
    }

    public void getUpgrade(InventoryClickEvent e, ItemStack item1, ItemStack item2) {


        if (AccessoryProfile.convertRomanFull(item1.getItemMeta().getDisplayName()) < 1
                || AccessoryProfile.convertRomanFull(item2.getItemMeta().getDisplayName()) < 1) {

            if (e.getCursor() == null) {
                return;
            }
            if (e.getCursor().getItemMeta() == null) {
                return;
            }

            if (AccessoryProfile.convertRomanFull(item1.getItemMeta().getDisplayName()) >= 1 && AccessoryProfile.convertRomanFull(e.getCursor().getItemMeta().getDisplayName()) >= 1 && e.getSlot() == 23) {
                item2 = e.getCursor();
            } else if (AccessoryProfile.convertRomanFull(item2.getItemMeta().getDisplayName()) >= 1 && AccessoryProfile.convertRomanFull(e.getCursor().getItemMeta().getDisplayName()) >= 1 && e.getSlot() == 21) {

                item1 = e.getCursor();
            } else {
                return;
            }
        }
        if (!item1.getItemMeta().getDisplayName().equals(item2.getItemMeta().getDisplayName())) {
            return;
        }

        if (!AccessoryProfile.isLegalUpgrade(AccessoryProfile.convertRomanFull(item1.getItemMeta().getDisplayName()) + 1)) {
            return;
        }
        ItemStack newItem = main.getCustomItems().getCustomItemFromDisplay(AccessoryProfile.getNextRoman(item1.getItemMeta().getDisplayName()));

        addPrice(newItem, getUpgradePrice(AccessoryProfile.getNextRoman(item1.getItemMeta().getDisplayName())));
        e.getInventory().setItem(40, newItem);

    }

    public void addPrice(ItemStack item, int amount) {


        CustomItems.setItemLore(item, getAddPrice(amount));

    }

    public List<String> getAddPrice(int amount) {

        List<String> lore = new LinkedList<>();
        lore.add("§aPurchase Upgrade:");
        lore.add("§6$" + amount);
        return lore;

    }

    public void updateBlacksmith(InventoryClickEvent e) {
        e.getInventory().setItem(40, CustomItems.getNamedItem(Material.BARRIER, "§cOutput"));
        ItemStack[] contents = e.getInventory().getContents();

        ItemStack item1 = contents[21];
        ItemStack item2 = contents[23];

        if (item1 == null) {
            item1 = CustomItems.getNamedItem(Material.STONE, "_");
        }

        if (item2 == null) {
            item2 = CustomItems.getNamedItem(Material.STONE, "_");
        }


        CustomItems customItems = main.getCustomItems();
        String key1 = customItems.getCustomItemStringFromDisplay(item1.getItemMeta().getDisplayName()) + "," + customItems.getCustomItemStringFromDisplay((item2.getItemMeta().getDisplayName()));
        String key2 = customItems.getCustomItemStringFromDisplay(item2.getItemMeta().getDisplayName()) + "," + customItems.getCustomItemStringFromDisplay((item1.getItemMeta().getDisplayName()));
        key1 = key1.replace("null", "_");
        key2 = key2.replace("null", "_");
        // e.getWhoClicked().sendMessage(key1);
        boolean has = false;
        boolean isKey2 = false;
        String result = "";
        if (trades.containsKey(key1)) {
            has = true;
            result = trades.get(key1);

        } else if (trades.containsKey(key2)) {
            result = trades.get(key2);
            has = true;
            isKey2 = true;

        }
        if (has) {
            boolean hasPrice = false;

            int price = 0;
            if (result.contains("[price]")) {
                price = Integer.parseInt(result.split("\\[price]")[1]);
                hasPrice = true;
                result = result.replace("[price]" + price + "[price]", "");


            }
            int amountleft = 1;
            if (result.contains("[amountleft]")) {
                amountleft = Integer.parseInt(result.split("\\[amountleft]")[1]);

                result = result.replace("[amountleft]" + amountleft + "[amountleft]", "");


            }
            int amountright = 1;
            if (result.contains("[amountright]")) {
                amountright = Integer.parseInt(result.split("\\[amountright]")[1]);

                result = result.replace("[amountright]" + amountright + "[amountright]", "");


            }
            int amountout = 1;
            if (result.contains("[amountout]")) {
                amountout = Integer.parseInt(result.split("\\[amountout]")[1]);

                result = result.replace("[amountout]" + amountout + "[amountout]", "");



            }
            result = result.replace("[keeplorefirst]", "");
            result = result.replace("[keeploresecond]", "");
            result = result.replace("[keepitemright]", "");
            result = result.replace("[keepitemleft]", "");
            ItemStack item = customItems.getCustomItem(result);
            item.setAmount(amountout);
            if (price > 0) {
                addPrice(item, price);
            }
            if (!isKey2) {
                if (item1.getAmount() < amountleft) {
                    return;
                }
                if (item2.getAmount() < amountright) {
                    return;
                }
            } else {
                if (item2.getAmount() < amountleft) {
                    return;
                }
                if (item1.getAmount() < amountright) {
                    return;
                }
            }


            e.getInventory().setItem(40, item);
            return;
        }

        if (!CustomItems.isItemLegit(item2)) {
            return;
        }
        if (AccessoryProfile.convertRomanFull(item2.getItemMeta().getDisplayName()) == -1) {

            if (item2.getType() == Material.ENCHANTED_BOOK) {

                if (item2.getItemMeta().getEnchants().size() > 0) {
                    ItemStack newItem = item1.clone();


                    ItemMeta itemMeta = newItem.getItemMeta();

                    for (Enchantment ench : Enchantment.values()) {
                        if (itemMeta.getEnchantLevel(ench) > 0) {
                            itemMeta.addEnchant(ench, itemMeta.getEnchantLevel(ench), true);
                        }

                    }

                    newItem.setItemMeta(itemMeta);

                    addPrice(newItem, 1);


                    e.getInventory().setItem(40, newItem);


                }
            }

            if (item2.getItemMeta().getLore() == null) {
                return;
            }


            if (item2.getType() == Material.BOOK && item2.getItemMeta().getLore().get(0).equals("§7Mystical Blacksmith Upgrade")) {

                ItemStack newItem = item1.clone();

                LinkedList<String> newLore = new LinkedList<>(item2.getItemMeta().getLore());
                newLore.remove(0);

                ArrayList<String> existing = new ArrayList<>();
                ArrayList<String> item1Lore = new ArrayList<>();

                if (!(item1.getItemMeta().getLore() == null)) {
                    item1Lore.addAll(item1.getItemMeta().getLore());

                }

                for (int i = 0; i < newLore.size(); i++) {
                    for (int j = 0; j < item1Lore.size(); j++) {
                        if (newLore.get(i).split(" ")[0].equals(item1Lore.get(j).split(" ")[0])) {
                            existing.add(newLore.get(i).split(" ")[0]);


                            if (Integer.parseInt(newLore.get(i).split(" ")[newLore.get(i).split(" ").length - 1]) < Integer.parseInt(item1Lore.get(j).split(" ")[item1Lore.get(j).split(" ").length - 1])) {
                                newLore.set(i, newLore.get(i).split(" ")[0] + " " + item1Lore.get(j).split(" ")[item1Lore.get(j).split(" ").length - 1]);
                            }

                        }

                    }
                }

                //add enchants which the new one doesnt have to upgrade/replce
                for (int i = 0; i < item1Lore.size(); i++) {
                    if (!existing.contains(item1Lore.get(i).split(" ")[0])) {
                        if (newLore.size() > 0) {
                            if (!(item1.getItemMeta().getLore().get(i).contains("§8"))) {
                                newLore.add(item1.getItemMeta().getLore().get(i));
                            }
                        }
                    }

                }


                //add the enchant info
                LinkedList<String> newLore2 = new LinkedList<>();

                for (int i = 0; i < newLore.size(); i++) {
                    if (!(newLore.get(i).contains("§8"))) {
                        newLore2.add(newLore.get(i));
                        newLore2.add(getEnchInfo(newLore.get(i)));
                    }


                }


                CustomItems.replaceItemLore(newItem, newLore2);
                addPrice(newItem, 50);


                e.getInventory().setItem(40, newItem);


            }

            if (item2.getItemMeta().getLore().get(0).equals("§7Blacksmith nametag")) {
                ItemStack newItem = item1.clone();
                addPrice(newItem, 1);

                ItemMeta itemMeta = newItem.getItemMeta();
                itemMeta.setDisplayName(item2.getItemMeta().getDisplayName());
                newItem.setItemMeta(itemMeta);


                e.getInventory().setItem(40, newItem);
            }
        } else {
            getUpgrade(e, item1, item2);
        }


    }

    public String getEnchInfo(String line) {

        int level = Integer.parseInt(line.split(" ")[line.split(" ").length - 1]);


        if (line.contains("Sharpness")) {


            return "§8(+" + Enchant.SHARPNESS_VALUE * level + " Damage)";
        }


        return "§8()";
    }

    public int getUpgradePrice(String item) {

        int tier = AccessoryProfile.convertRomanFull((item));

        return (int) (Math.pow(tier, 2) * 5);

    }

    public ItemStack[] getBlankInventory(int size) {
        if (size % 9 != 0) {
            size = size + (9 - size & 9);
        }
        ItemStack[] contents = new ItemStack[size];

        for (int i = 0; i < size; i++) {
            contents[i] = main.getCustomItems().getCustomItem("background");
        }


        return contents;
    }

    public void openBlackSmith(Player player) {
        Inventory inventory = Bukkit.createInventory(null, 54, "Blacksmith");
        inventory.setContents(getBlankInventory(54));
        inventory.setItem(8, CustomItems.getNamedItem(Material.BOOK, "§aRecipe List"));
        inventory.setItem(21, null);
        inventory.setItem(23, null);

        inventory.setItem(40, CustomItems.getNamedItem(Material.BARRIER, "§cOutput"));
        inventory.setItem(49, CustomItems.getNamedItem(Material.ANVIL, "§a§lRefresh"));
        player.openInventory(inventory);
    }


    public void save() {
        int i = 0;
        for (String string : trades.keySet()) {


            main.getConfig().set("blacksmithtrades" + "." + i, string + " " + trades.get(string));
            i++;
        }

        main.saveConfig();
    }

    public void restore() {
        if (main.getConfig().contains("blacksmithtrades")) {

            main.getConfig().getConfigurationSection("blacksmithtrades").getKeys(false).forEach(key -> {
                String[] data = main.getConfig().get("blacksmithtrades." + key).toString().split(" ");


                trades.put(data[0], data[1]);


            });

        }

        main.getConfig().set("blacksmithtrades", null);
        saveRecipeList();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {

        if (!cmd.getName().equalsIgnoreCase("blacksmith")) {
            return false;
        }
        if (!sender.isOp()) {
            return true;
        }
        if (args.length == 1) {
            if (args[0].equalsIgnoreCase("list")) {
                for (String string : trades.keySet()) {
                    sender.sendMessage(string + " = " + trades.get(string));
                }
                return true;
            }

            return false;
        }

        if (args.length < 2) {

            return false;
        }


        if (args[0].equalsIgnoreCase("add")) {
            trades.put(args[1].split("=")[0], args[1].split("=")[1]);
            saveRecipeList();
            return true;
        } else if (args[0].equalsIgnoreCase("remove")) {
            trades.remove(args[1].split("=")[0]);
            saveRecipeList();
            return true;
        }


        return true;


    }
}

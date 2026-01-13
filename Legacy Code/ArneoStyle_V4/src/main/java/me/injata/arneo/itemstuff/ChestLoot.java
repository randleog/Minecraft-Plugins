package me.injata.arneo.itemstuff;

import me.injata.arneo.Main;
import me.injata.arneo.timerewards.RewardProfile;
import me.injata.arneo.timerewards.TimedReward;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.lang.invoke.CallSite;
import java.util.*;

import static org.bukkit.Bukkit.getServer;

public class ChestLoot implements Listener, CommandExecutor {


    private TimedReward timedReward;

    private Main main;

    private static final String CHEST_NAMES = "loot";


    public ChestLoot(Main main) {
        this.main = main;
        timedReward = new TimedReward(main);


    }

    private void lootAllChests(CommandSender commandSender, String[] strings, float bonus) {
        Player player = Bukkit.getPlayer(commandSender.getName());
        World world = player.getWorld();

        HashMap<String, Integer> tiers = new HashMap<>();

        HashMap<String, String> commandbased = main.getBlockCommands().getAllCommands();
        for (String string : commandbased.keySet()) {
            String name = commandbased.get(string);
            if (name.contains("lootchest")) {
                name = name.split("!")[6].split("=")[2];

                name = name.replace("lootchest", "");

                tiers.put(name, tiers.getOrDefault(name, 0) + 1);
            }
        }

        commandSender.sendMessage("§cplease do not do this too often as it is laggy");

        for (int x = -255; x < 36; x++) {
            for (int y = 35; y < 103; y++) {
                for (int z = -123; z < 125; z++) {
                    Block block = world.getBlockAt(x, y, z);
                    if (block.getType() == Material.CHEST) {
                        Chest chest = (Chest) block.getState();
                        String customname = chest.getCustomName();
                        if (customname != null) {
                            tiers.put(customname, tiers.getOrDefault(customname, 0) + 1);
                        }

                    }
                }
            }
        }

        for (String string : tiers.keySet()) {


            String name = string;
            name = name.replace("loot", "");
            name = name.replace(" ", "");
            name = name.replace("tier", "");
            name = name.replace("Tier", "");

            Integer amount = tiers.get(string);

            if (main.getCustomContents().getContents("chest_" + name) != null) {
                commandSender.sendMessage("§c- " + amount + " '" + name + "' loot chests");
                for (int i = 0; i < amount; i++) {
                    Inventory contents = getRandomFromCustomContents(string, bonus);
                    playerLootChest(contents, player, true);
                }

            } else {
                commandSender.sendMessage("§c-" + amount + " '" + name + "' (no loot because type not yet configured)");

            }
        }
    }

    @Override
    public boolean onCommand(CommandSender commandSender, Command command, String s, String[] strings) {
        if (!s.equalsIgnoreCase("lootchest")) {
            return false;
        }
        if (!commandSender.isOp()) {
            return true;
        }

        if (strings.length < 2) {
            if (!strings[0].equalsIgnoreCase("all")) {
                return true;
            }
            lootAllChests(commandSender, strings, 1f);
            return true;
        } else {
            if (strings[0].equalsIgnoreCase("all")) {
                lootAllChests(commandSender, strings, Float.parseFloat(strings[1]));
                return true;
            }
        }

        String playerName = strings[0];
        if (getServer().getPlayer(playerName) == null) {
            commandSender.sendMessage("§cplayer is offline");
            return true;

        }
        Player player = Bukkit.getPlayer(playerName);
        double bonus = getBonus(player);

        //have rarer loot later, effecting bonus


        String poscode = "";
        if (strings.length > 4) {

            poscode = "lootat" + strings[3] + "," + strings[4] + "," + strings[5];
        }


        Inventory contents = getRandomFromCustomContents(strings[1], bonus);
        if (contents == null) {
            player.sendMessage("§cUnknown loot type");
            return true;
        }

        if (poscode.length() > 0) {
            int maxTime = getTierTime(strings[1]);
            if (!timedReward.giveReward(player.getUniqueId(), poscode, maxTime, "to open this again")) {
                return true;
            }
        }


        playerLootChest(contents, player, main.getAccessoryBag().playerHasAccessory(player, main.getCustomItems().getCustomItem("yoinktotem").getItemMeta().getDisplayName()));


        return true;
    }

    private void playerLootChest(Inventory contents, Player player, boolean yoinkTotem) {

        if (yoinkTotem) {
            player.playSound(player.getLocation(), Sound.ENTITY_HORSE_ARMOR, 1, 1);
            if (player.getInventory().firstEmpty() == -1) {
                for (int i = 0; i < contents.getContents().length; i++) {
                    if (contents.getContents()[i] != null) {
                        player.getWorld().dropItem(player.getLocation(), contents.getContents()[i]);
                    }
                }

            } else {
                for (int i = 0; i < contents.getContents().length; i++) {
                    if (contents.getContents()[i] != null) {
                        player.getInventory().addItem(contents.getContents()[i]);
                    }
                }
            }

        } else {

            player.openInventory(contents);


        }
    }

    private double getBonus(Player player) {
        double bonus = main.getRanks().getPlayerRank(player.getUniqueId()).getGoldBonus();
        int bonusTier = (main.getAccessoryBag().getAccessoryProfile(player.getUniqueId()).getTier(CustomItems.CustomItem.braceletofgreed.getItemName()));
        if (bonusTier <= 6) {
            bonus = bonus * (1 + (0.025 * bonusTier));
        } else {
            bonus = bonus * (1 + (0.025 * 6 + (0.05 * bonusTier - 6)));
        }
        return bonus;
    }


    @EventHandler
    public void clickChest(PlayerInteractEvent e) {
        if (e.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        if (e.getClickedBlock().getType() != Material.CHEST) {
            return;
        }


        Block clicked = (Block) e.getClickedBlock();

        Chest chest = (Chest) clicked.getState();

        if (chest.getCustomName() == null) {
            return;
        }
        String type = chest.getCustomName();

        if (!type.contains(CHEST_NAMES)) {
            return;
        }


        String poscode = (clicked.getLocation().getBlockX() + 1) + "," + clicked.getLocation().getBlockY() + "," + clicked.getLocation().getBlockZ();
        if (clicked.getLocation().add(1, 0, 0).getBlock().getType() == Material.CHEST) {
            poscode = clicked.getLocation().getBlockX() + "," + clicked.getLocation().getBlockY() + "," + clicked.getLocation().getBlockZ();
        } else if (clicked.getLocation().add(0, 0, 1).getBlock().getType() == Material.CHEST) {
            poscode = clicked.getLocation().getBlockX() + "," + clicked.getLocation().getBlockY() + "," + (clicked.getLocation().getBlockZ() + 1);
        }

        e.setCancelled(true);
        openLootChest(chest.getCustomName(), e.getPlayer(), poscode);

    }


    public int getTierTime(String name) {
        System.out.println(name);
        name = name.replace("loot", "");
        name = name.replace(" ", "");
        name = name.replace("tier", "");
        name = name.replace("Tier", "");

        ItemStack[] itemValues = main.getCustomContents().getContents("chest_" + name);
        ItemStack metaitem = itemValues[itemValues.length - 1];


        return Integer.parseInt(metaitem.getItemMeta().getLore().get(2));
    }

    public void openLootChest(String name, Player player, String posCode) {

        String type = name.replace(CHEST_NAMES, "").replace("tier", "").replace("Tier", "");


        int maxTime = getTierTime(name);


        if (timedReward.giveReward(player.getUniqueId(), type + posCode, maxTime, "to open this again")) {


            double bonus = getBonus(player);

            //have rarer loot later, effecting bonus

            Inventory loot = getRandomFromCustomContents(name, bonus);
            playerLootChest(loot, player, main.getAccessoryBag().playerHasAccessory(player, main.getCustomItems().getCustomItem("yoinktotem").getItemMeta().getDisplayName()));

        } else {
            player.openInventory(getEmptyLoot());
        }

    }

    public Inventory getRandomFromCustomContents(String name, double bonus) {
        name = name.replace("loot", "");
        name = name.replace(" ", "");
        name = name.replace("tier", "");
        name = name.replace("Tier", "");
        ItemStack[] itemValues = main.getCustomContents().getContents("chest_" + name);
        ItemStack metaitem = itemValues[itemValues.length - 1];
        int size = Integer.parseInt(metaitem.getItemMeta().getLore().get(0).split(" ")[0].replace("§7", ""));
        String displayName = metaitem.getItemMeta().getLore().get(1);
        String type = "normal";
        int cutAmount = 1;
        if (metaitem.getItemMeta().getLore().size() > 3) {
            type = metaitem.getItemMeta().getLore().get(3);
            if (type.equalsIgnoreCase("slotspecific")) {
                cutAmount = 2;
            }
        }


        Inventory inventory = Bukkit.createInventory(null, size, displayName);
        ItemStack[] itemStacks = new ItemStack[size];

        for (int i = 0; i < itemValues.length - 1; i++) {
            if (itemValues[i] != null) {
                List<String> lore = itemValues[i].getItemMeta().getLore();
                double probability = Double.parseDouble(lore.get(lore.size() - cutAmount).split(" ")[0]);
                if (Math.random() * 100 < probability * bonus) {
                int position = (int) (Math.random() * size);
                if (type.equalsIgnoreCase("slotspecific")) {
                    position = Integer.parseInt(lore.get(lore.size() - 1).split(" ")[0]);
                }

                    itemStacks[position] = CustomItems.truncateLore(itemValues[i].clone(), cutAmount);
                }
            }

            //CustomItems.truncateLore()
        }
        float conditionalBonus = 1f;
        if (name.matches(Main.IS_INT_REGEX)) {
            conditionalBonus = conditionalBonus * Math.max(Integer.parseInt(name) / 2 - 1, 0) + 1;
        }
        applyConditionalLoot(itemStacks, conditionalBonus);

        inventory.setContents(itemStacks);
        return inventory;
    }


    private void applyConditionalLoot(ItemStack[] itemStacks, float conditionalBonus) {


        //christmas or new years
        String currentEvent = main.getCurrentEvent();
        ItemStack[] loot;
        switch (currentEvent) {
            case "§fNew Years":
                loot = main.getCustomContents().getContents("chest_extra_newyears");


                break;
            case "§fChristmas":
                loot = main.getCustomContents().getContents("chest_extra_christmas");

                break;
            case "§4Valentines Day":
                loot = main.getCustomContents().getContents("chest_extra_valentinesday");

                break;
            case "§cHalloween":
                loot = main.getCustomContents().getContents("chest_extra_halloween");

                break;
            default:
                return;
        }
        applySpecificLoot(itemStacks, loot, conditionalBonus);

    }

    private void applySpecificLoot(ItemStack[] itemStacks, ItemStack[] loot, float conditionalBonus) {
        for (int i = 0; i < loot.length - 1; i++) {
            if (loot[i] != null) {
                List<String> lore = loot[i].getItemMeta().getLore();
                double probability = Double.parseDouble(lore.get(lore.size() - 1).split(" ")[0]);
                if (Math.random() * 100 < probability * conditionalBonus) {
                    itemStacks[(int) (Math.random() * itemStacks.length)] = CustomItems.truncateLore(loot[i].clone(), 1);
                }
            }

            //CustomItems.truncateLore()
        }
    }


    public Inventory getEmptyLoot() {


        return Bukkit.createInventory(null, 27);

    }


    public void save() {
        for (Map.Entry<UUID, RewardProfile> uuid : timedReward.getRewardMap().entrySet()) {
            String entry = "";
            int amount = 0;
            for (Map.Entry<String, Long> locations : uuid.getValue().getRewardMap().entrySet()) {

                if (!(System.currentTimeMillis() - locations.getValue() > 6L * 30 * 24 * 60 * 60 * 1000)) {
                    entry = entry + locations.getKey() + "&" + locations.getValue() + "!";
                    amount++;

                }
            }
            main.getConfig().set("chestloottimes." + uuid.toString(), entry);


        }

        main.saveConfig();


    }


    public void restore() {


        if (main.getConfig().contains("chestloottimes")) {
            main.getConfig().getConfigurationSection("chestloottimes").getKeys(false).forEach(key -> {

                RewardProfile profile = new RewardProfile(UUID.fromString(key));
                String entry = main.getConfig().get("chestloottimes." + key).toString();
                for (String string : entry.split("!")) {
                    profile.forcePutReward(string.split("&")[0],Long.parseLong(string.split("&")[1]));
                }

                timedReward.getRewardMap().put(UUID.fromString(key), profile);
            });


        }


        main.getConfig().set("chestloottimes", null);


    }


}

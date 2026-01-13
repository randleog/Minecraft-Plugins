package me.injata.arneo.admin;


import me.injata.arneo.Main;
import me.injata.arneo.Ranks;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.KeybindComponent;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;


import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static org.bukkit.Bukkit.getServer;

public class AdminHandler implements CommandExecutor, Listener {

    private Main main;
    private HashMap<UUID, String> bans;

    public AdminHandler(Main main) {
        this.main = main;
        bans = new HashMap<>();
    }





    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!(sender.isOp() || main.getRanks().getPlayerRank(Bukkit.getPlayer(sender.getName()).getUniqueId()).isAdmin())) {
            return true;
        }
        if (args.length < 1) {
            return false;
        }

        if (Bukkit.getOfflinePlayer(args[0]) == null) {
            sender.sendMessage("that player hasnt been on the server");
            return true;
        }


        Bukkit.getPlayer(sender.getName()).openInventory(getAdminGUI(args[0], main.getRanks().getPlayerRank(Bukkit.getPlayer(sender.getName()).getUniqueId())));


        return true;
    }

    @EventHandler
    public void adminJoin(PlayerJoinEvent e) {
        if (!(e.getPlayer().isOp() || main.getRanks().getPlayerRank(e.getPlayer().getUniqueId()).isAdmin())) {
            return;
        }
        e.getPlayer().spigot().sendMessage(ChatMessageType.ACTION_BAR, new ComponentBuilder("test: ").color(net.md_5.bungee.api.ChatColor.YELLOW).append(new KeybindComponent("key.swapOffhand")).append(" is your offhand key").create());
        e.getPlayer().sendMessage(ChatMessageType.ACTION_BAR, new ComponentBuilder("test: ").color(net.md_5.bungee.api.ChatColor.YELLOW).append(new KeybindComponent("key.swapOffhand")).append(" is your offhand key").create());
        e.getPlayer().sendMessage("-----------------------------------");
        e.getPlayer().sendMessage("Reports against players online:");
        for (Player player : Bukkit.getServer().getOnlinePlayers()) {
            HashMap<UUID, String[]> hashReports = main.getReportHandler().getReports(player.getName());
            if (hashReports != null) {
                for (Map.Entry<UUID, String[]> report : hashReports.entrySet()) {
                    e.getPlayer().sendMessage(report.getValue()[0] + " | " + report.getValue()[1] + " | " + report.getValue()[2] +  " | " + report.getValue()[3]);

                }
            }
        }
        e.getPlayer().sendMessage("-----------------------------------");

    }

    public Inventory getAdminGUI(String player, Ranks.Rank rank) {

        Inventory inventory = Bukkit.createInventory(null, 36, player + " Admin GUI");
        ItemStack[] contents = new ItemStack[36];


        HashMap<UUID, String[]> hashReports = main.getReportHandler().getReports(player);
        if (hashReports != null) {
            List<String> reports = new LinkedList<>();
            for (Map.Entry<UUID, String[]> report : hashReports.entrySet()) {
                reports.add(report.getValue()[0] + " | " + report.getValue()[1] + " | " + report.getValue()[2] +  " | " + report.getValue()[3]);
            }
            contents[1] = getNamedItem(Material.NAME_TAG, "wipe reports", reports);
        }

        if (bans.containsKey(Bukkit.getOfflinePlayer(player).getUniqueId())) {

            contents[7] = getNamedItem(Material.BARRIER, "30 day ban", bans.get(Bukkit.getOfflinePlayer(player).getUniqueId()));
        } else {
            contents[7] = getNamedItem(Material.BARRIER, "30 day ban");
        }

        if (rank == Ranks.Rank.admin || rank == Ranks.Rank.owner) {
            contents[2] = getNamedItem(Material.NAME_TAG, "piggybank");
            contents[3] = getNamedItem(Material.ENDER_CHEST, "enderchest");
            contents[3] = getNamedItem(Material.CHEST, "accessory bag");
            contents[5] = getNamedItem(Material.MUSIC_DISC_CAT, "cosmetics");
            contents[19] = getNamedItem(Material.CHEST, "inventory");

            contents[9] = getNamedItem(Material.BARRIER, "banip");
            contents[10] = getNamedItem(Material.BARRIER, "perm ban");
            contents[14] = getNamedItem(Material.SPRUCE_STAIRS, "wipe parkour");
            contents[11] = getNamedItem(Material.BARRIER, "unban");

            contents[21] = getNamedItem(Material.GOLD_INGOT, "reset balance", "$" + main.getEconomy().getBalance(player));
            contents[23] = getNamedItem(Material.GOLD_INGOT, "give $100");
            contents[25] = getNamedItem(Material.GOLD_INGOT, "take $100");

            if (main.getClanHandler().getVault(player) != null) {


                contents[28] = getNamedItem(Material.TRAPPED_CHEST, "clan vault", main.getClanHandler().getPlayersFromSameClan(player));
            }

        }

        contents[12] = getNamedItem(Material.BIRCH_SIGN, "mute");

        contents[16] = getNamedItem(Material.IRON_BARS, "jail");
        contents[17] = getNamedItem(Material.IRON_BARS, "unjail");



        if (!(getServer().getPlayer(player) == null)) {


            List<String> sameIp = new LinkedList<>();
            for (Player onlinePlayer : Bukkit.getServer().getOnlinePlayers()) {
                if (onlinePlayer.getAddress().getAddress().equals(Bukkit.getPlayer(player).getAddress().getAddress())) {
                    sameIp.add(onlinePlayer.getName());
                }
            }
            contents[30] = getNamedItem(Material.REDSTONE_TORCH, "same IP", sameIp);
        }
        contents[32] = getNamedItem(Material.RED_BED, "tp player to spawn");
        contents[34] = getNamedItem(Material.ENDER_PEARL, "tp player to you");
        inventory.setContents(contents);

        return inventory;
    }

    public ItemStack getNamedItem(Material material, String name, List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);


        meta.setLore(lore);

        item.setItemMeta(meta);

        return item;
    }

    public ItemStack getNamedItem(Material material, String name, String... lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);

        List<String> itemLore = new LinkedList<>();
        Collections.addAll(itemLore, lore);
        meta.setLore(itemLore);

        item.setItemMeta(meta);

        return item;
    }


    @EventHandler
    public void clickEvent(InventoryClickEvent e) {

        if (e.getClickedInventory() == null) {
            return;
        }

        if (e.getCurrentItem() == null) {
            return;
        }


        if (!e.getView().getTitle().contains("Admin GUI")) {
            return;
        }

        e.setCancelled(true);
        String playerName = e.getView().getTitle().replace(" Admin GUI", "");
        switch (e.getCurrentItem().getItemMeta().getDisplayName()) {
            case "enderchest":
                e.getWhoClicked().openInventory(Bukkit.getPlayer(playerName).getEnderChest());

                break;
            case "piggybank":
                Bukkit.getPlayer(e.getWhoClicked().getName()).openInventory(main.getPiggyBank().getPiggyBank(Bukkit.getPlayer(playerName)));
                break;
            case "accessory bag":
                Bukkit.getPlayer(e.getWhoClicked().getName()).openInventory(main.getAccessoryBag().getAccessoryBag(Bukkit.getPlayer(playerName)));
                break;
            case "cosmetics":
                main.getCosmetics().openPlayerCosmetics(Bukkit.getPlayer(e.getWhoClicked().getUniqueId()), Bukkit.getPlayer(playerName).getUniqueId());

                break;
            case "30 day ban":
                Bukkit.dispatchCommand(main.getServer().getConsoleSender(), "tempban " + playerName + " 30d");

                DateTimeFormatter dtfDate = DateTimeFormatter.ofPattern("uuuu/MM/dd");
                LocalDate localDate = LocalDate.now();
                bans.put(Bukkit.getOfflinePlayer(playerName).getUniqueId(), dtfDate.format(localDate));
                break;
            case "perm ban":
                Bukkit.dispatchCommand(main.getServer().getConsoleSender(), "ban " + playerName);
                break;
            case "banip":
                Bukkit.dispatchCommand(main.getServer().getConsoleSender(), "banip " + playerName);
                break;
            case "unban":
                Bukkit.dispatchCommand(main.getServer().getConsoleSender(), "unban " + playerName);
                break;
            case "mute":
                Bukkit.dispatchCommand(main.getServer().getConsoleSender(), "mute " + playerName);
                break;
            case "wipe parkour":
                main.wipeParkour(playerName);
                break;
            case "jail":
                Bukkit.dispatchCommand(main.getServer().getConsoleSender(), "jail " + playerName + " cell1");
                break;
            case "unjail":
                Bukkit.dispatchCommand(main.getServer().getConsoleSender(), "jail " + playerName);
                break;
            case "inventory":
                Bukkit.getPlayer(e.getWhoClicked().getUniqueId()).openInventory(Bukkit.getPlayer(playerName).getInventory());

                break;
            case "reset balance":
                main.getEconomy().resetBalance(playerName);

                break;
            case "give $100":
                main.givePlayerMoney(playerName, 100);

                break;
            case "take $100":
                main.takePlayerMoney(playerName, 100);

                break;
            case "tp player to spawn":
                Bukkit.dispatchCommand(main.getServer().getConsoleSender(), "spawn " + playerName);
                break;
            case "tp player to you":
                Location location = e.getWhoClicked().getLocation();
                Bukkit.getPlayer(playerName).teleport(location);

                break;
            case "clan vault":
                if (main.getClanHandler().getVault(playerName) != null) {


                    e.getWhoClicked().openInventory(main.getClanHandler().getVault(playerName));
                } else {
                    e.getWhoClicked().sendMessage("that player is not in a clan");
                }
                break;
            case "wipe reports":
                main.getReportHandler().clearReports(playerName);
                break;
        }

    }

    public void save() {
        for (Map.Entry<UUID, String> entry : bans.entrySet()) {

            main.getConfig().set("bans." + entry.getKey(), entry.getValue());

        }

        main.saveConfig();
    }

    public void restore() {

        if (main.getConfig().contains("bans")) {
            main.getConfig().getConfigurationSection("bans").getKeys(false).forEach(key -> {

                String ban = main.getConfig().get("bans." + key).toString();

                bans.put(UUID.fromString(key), ban);
            });

        }


        main.getConfig().set("bans", null);


    }


}

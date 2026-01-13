package me.injata.arneo.clans;


import me.injata.arneo.*;
import me.injata.arneo.itemstuff.CustomItems;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;


import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;


import java.util.HashMap;


import org.bukkit.DyeColor;
import org.bukkit.Material;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

import org.bukkit.event.player.PlayerJoinEvent;

import org.bukkit.inventory.meta.BannerMeta;

import org.bukkit.inventory.meta.SkullMeta;


import java.util.*;

import static org.bukkit.Bukkit.*;

//todo: clan chat
public class ClanHandler implements CommandExecutor, Listener {


    private HashMap<UUID, PlayerClanProfile> players;
    private HashMap<String, ClanProfile> clans;
    private HashMap<String, String> invites; //player, clanname

    private List<ClanProfile> top10Clans;

    HashMap<String, Inventory> vaults;


    private Main main;

    public ClanHandler(Main main) {
        top10Clans = new LinkedList<>();
        this.main = main;
        vaults = new HashMap<>();
        players = new HashMap<>();
        clans = new HashMap<>();
        invites = new HashMap<>();

    }


    public String getPlayerClan(UUID player) {
        if (!players.containsKey(player)) {
            return null;
        }
        return players.get(player).getClan();
    }



    @EventHandler
    public void joinResetData(PlayerJoinEvent e) {
        Bukkit.getScheduler().scheduleSyncDelayedTask(main, () -> {
            if (!e.getPlayer().getDisplayName().toLowerCase(Locale.ROOT).contains(e.getPlayer().getName().toLowerCase(Locale.ROOT))) {
                Bukkit.dispatchCommand(getConsoleSender(), "nametagedit player " + e.getPlayer().getName() + " prefix "
                        + main.getCosmetics().getPlayerNameColor(e.getPlayer())+e.getPlayer().getDisplayName().replace("~","") + " &7(");
                Bukkit.dispatchCommand(getConsoleSender(), "nametagedit player " + e.getPlayer().getName() + " suffix &7)");

            } else {
                Bukkit.dispatchCommand(getConsoleSender(), "nametagedit player " + e.getPlayer().getName() + " clear");
                Bukkit.dispatchCommand(getConsoleSender(), "nametagedit player " + e.getPlayer().getName() + " prefix " + main.getCosmetics().getPlayerNameColor(e.getPlayer()));
            }
            if (players.containsKey(e.getPlayer().getUniqueId())) {
                PlayerClanProfile profile = players.get(e.getPlayer().getUniqueId());
                players.put(e.getPlayer().getUniqueId(), new PlayerClanProfile(e.getPlayer().getUniqueId(), e.getPlayer().getName(), profile.getClan(), profile.getContributions()));
                e.getPlayer().setPlayerListName(getPlayerNameClan(e.getPlayer().getName()));
            } else {
                e.getPlayer().setPlayerListName(getPlayerNameNoClan(e.getPlayer().getName()));
            }

        }, 40L);





    }

    public List<ClanProfile> getTop10Clans() {
        return top10Clans;
    }

    public void setPlayerTabName(String name) {
        if ((getServer().getPlayer(name) == null)) {
            return;
        }

        if (players.containsKey(Bukkit.getPlayer(name).getUniqueId())) {
            Bukkit.getPlayer(name).setPlayerListName(getPlayerNameClan(name));
        } else {
            Bukkit.getPlayer(name).setPlayerListName(getPlayerNameNoClan(name));
        }


    }

    public String getPlayerChatName(String player) {
        if ((getServer().getPlayer(player) == null)) {
            return player;
        }
        return main.getCosmetics().getPlayerNameColor(Bukkit.getPlayer(player))+ Bukkit.getPlayer(player).getDisplayName().replace("~","");
    }

    public String getPlayerNameClan(String name) {
        return "§c" + players.get(Bukkit.getPlayer(name).getUniqueId()).getClan().toUpperCase(Locale.ROOT)
                + " " + Experience.getLevelText(Bukkit.getPlayer(name).getLevel())
                + " " + main.getCosmetics().getPlayerNameColor(Bukkit.getPlayer(name)) + Bukkit.getPlayer(name).getDisplayName().replace("~","");
    }

    public String getPlayerNameNoClan(String name) {
        return Experience.getLevelText(Bukkit.getPlayer(name).getLevel()) + " "
                + main.getCosmetics().getPlayerNameColor(Bukkit.getPlayer(name))
                + Bukkit.getPlayer(name).getDisplayName().replace("~","");
    }

    public int getMaxPlayer(ClanProfile clan) {
        return 5;
    }


    public ItemStack[] getPlayerClanContents(String clan) {


        List<String> playeruuids= clans.get(clan).getPlayers();




        int listSize = ((int) (playeruuids.size() / 9) + 1) * 9;


        ItemStack[] contents = new ItemStack[listSize];


        for (int i = 0; i < playeruuids.size(); i++) {

            ItemStack item = new ItemStack(Material.PLAYER_HEAD);
            SkullMeta sm = (SkullMeta) item.getItemMeta();
            sm.setOwningPlayer(Bukkit.getOfflinePlayer(UUID.fromString(playeruuids.get(i))));
            sm.setDisplayName("§r§f" + Bukkit.getOfflinePlayer(UUID.fromString(playeruuids.get(i))).getName());
            item.setItemMeta(sm);
            contents[i] = item;

        }


        return contents;
    }


    public ItemStack[] getPlayerContents() {


        Player[] players = new Player[getServer().getOnlinePlayers().size()];

        int pos = 0;
        for (Player player : getServer().getOnlinePlayers()) {

            players[pos] = player;

            pos++;
        }


        int listSize = ((int) (players.length / 9) + 1) * 9;


        ItemStack[] contents = new ItemStack[listSize];


        for (int i = 0; i < players.length; i++) {
            ItemStack item = new ItemStack(Material.SKELETON_SKULL, 1, (short) 3);
            SkullMeta sm = (SkullMeta) item.getItemMeta();
            sm.setOwner(players[i].getName());
            sm.setDisplayName("§r§f" + players[i].getName());
            item.setItemMeta(sm);
            contents[i] = item;

        }


        return contents;
    }

    private void join(CommandSender commandSender) {
        String name = commandSender.getName().toLowerCase(Locale.ROOT);

        if (!invites.containsKey(name)) {
            commandSender.sendMessage("§cno current invite");
            return;
        }

        if (clans.get(invites.get(name)).getPlayers().size() > getMaxPlayer(clans.get(invites.get(name)))) {
            commandSender.sendMessage("§cthat clan is now full");
            return;
        }
        if (players.containsKey(Bukkit.getPlayer(name).getUniqueId())) {
            commandSender.sendMessage("§cyou are in a clan");
            return;
        }


        players.put(Bukkit.getPlayer(name).getUniqueId()
                , new PlayerClanProfile(Bukkit.getPlayer(name).getUniqueId()
                        , name, invites.get(name), 0));


        clans.get(invites.get(name)).addPlayer(Bukkit.getPlayer(name).getUniqueId());
        invites.remove(name);
        setPlayerTabName(commandSender.getName());
        commandSender.sendMessage("§csuccessfully joined the clan");


        for (String line : clans.get(players.get(Bukkit.getPlayer(name).getUniqueId()).getClan()).getPlayers()) {

            if (!(getServer().getPlayer(UUID.fromString(line)) == null)) {
                Bukkit.getPlayer(UUID.fromString(line)).sendMessage(main.getCosmetics().getPlayerNameColor(Bukkit.getPlayer(name)) + name + " §r§cjoined the clan");
            }

        }
    }

    private void leave(CommandSender commandSender) {
        String name = commandSender.getName().toLowerCase(Locale.ROOT);
        if (!players.containsKey(Bukkit.getPlayer(name).getUniqueId())) {
            commandSender.sendMessage("§cnot in a clan");
            return;
        }

        if (clans.get(players.get(Bukkit.getPlayer(name).getUniqueId()).getClan()).getOwner().equals(Bukkit.getPlayer(name).getUniqueId())) {
            disband(commandSender);
            return;
        }
        for (String line : clans.get(players.get(Bukkit.getPlayer(name).getUniqueId()).getClan()).getPlayers()) {

            if (!(getServer().getPlayer(UUID.fromString(line)) == null)) {
                Bukkit.getPlayer(UUID.fromString(line)).sendMessage(main.getCosmetics().getPlayerNameColor(Bukkit.getPlayer(name)) + name + " §r§cleft the clan");
            }

        }
        clans.get(players.get(Bukkit.getPlayer(name).getUniqueId()).getClan()).removePlayer(Bukkit.getPlayer(name).getUniqueId());
        players.remove(Bukkit.getPlayer(name).getUniqueId());
        commandSender.sendMessage("§cleft clan");
        setPlayerTabName(commandSender.getName());
    }

    private void disband(CommandSender commandSender) {
        String name = commandSender.getName().toLowerCase(Locale.ROOT);
        if (!players.containsKey(Bukkit.getPlayer(name).getUniqueId())) {
            commandSender.sendMessage("§cnot in a clan");
            return;
        }

        if (!clans.get(players.get(Bukkit.getPlayer(name).getUniqueId()).getClan()).getOwner().equals(Bukkit.getPlayer(name).getUniqueId())) {
            return;
        }

        if (!getTopPlayer(players.get(Bukkit.getPlayer(commandSender.getName()).getUniqueId()).getClan()).equals(Bukkit.getPlayer(commandSender.getName()).getUniqueId())) {

            commandSender.sendMessage("§cyou were not the top member, therefore your power has been transitioned to "
                    + Bukkit.getOfflinePlayer(getTopPlayer(players.get(Bukkit.getPlayer(commandSender.getName()).getUniqueId()).getClan())).getName());

            clans.get(players.get(Bukkit.getPlayer(commandSender.getName()).getUniqueId()).getClan()).setOwner(getTopPlayer(players.get(Bukkit.getPlayer(commandSender.getName()).getUniqueId()).getClan()));
            leave(commandSender);
            return;
        }
        String clanName = players.get(Bukkit.getPlayer(name).getUniqueId()).getClan();
        for (String line : clans.get(players.get(Bukkit.getPlayer(name).getUniqueId()).getClan()).getPlayers()) {
            players.remove(UUID.fromString(line));
            if (!(getServer().getPlayer(UUID.fromString(line)) == null)) {
                Bukkit.getPlayer(UUID.fromString(line)).sendMessage("§cclan disbanded");
                Bukkit.getPlayer((UUID.fromString(line))).setPlayerListName(getPlayerNameNoClan(Bukkit.getPlayer((UUID.fromString(line))).getName()));
            }
            players.remove(UUID.fromString(line));
        }
        clans.remove(clanName);
        vaults.remove(clanName);

        for (int i = 0; i < top10Clans.size(); i++) {
            if (top10Clans.get(i).getOwner().equals(Bukkit.getPlayer(commandSender.getName()).getUniqueId())) {
                top10Clans.remove(i);
            }
        }

        return;
    }

    public void bannerClan(String clanName, String color) {
        ItemStack banner = new ItemStack(Material.BLACK_BANNER, 1);
        BannerMeta m = (BannerMeta) banner.getItemMeta(); //Create the BannerMeta of the banner. A BannerMeta is contains the same features as a normal ItemMeta, but it also has custom functions for Banners.

        m.setDisplayName("X");

        if (color.equals("red")) {
            m.setBaseColor(DyeColor.RED);  //Set the base color(background color) to white, just like in the Pokéball example.
        } else if (color.equals("white")) {
            m.setBaseColor(DyeColor.WHITE);  //Set the base color(background color) to white, just like in the Pokéball example.
        } else if (color.equals("blue")) {
            m.setBaseColor(DyeColor.BLUE);  //Set the base color(background color) to white, just like in the Pokéball example.
        }

        banner.setItemMeta(m);
        for (String line : clans.get(clanName).getPlayers()) {
            if (!(getServer().getPlayer(UUID.fromString(line)) == null)) {
                Player player = Bukkit.getPlayer(UUID.fromString(line));

                //save helmet if necesary
                if (player.getInventory().getHelmet() != null) {
                    if (!(player.getInventory().getHelmet().getItemMeta() == null)) {
                        if (!(player.getInventory().getHelmet().getItemMeta().getDisplayName() == null)) {
                            if (!player.getInventory().getHelmet().getItemMeta().getDisplayName().equals("X")) {
                                player.getInventory().addItem(player.getInventory().getHelmet());
                            }
                        }
                    }
                }


                player.getEquipment().setHelmet(banner);

            }
        }
    }

    private void banner(CommandSender commandSender, String color) {
        String name = commandSender.getName().toLowerCase(Locale.ROOT);
        if (!players.containsKey(Bukkit.getPlayer(name).getUniqueId())) {
            commandSender.sendMessage("§cnot in a clan");
            return;
        }

        if (!clans.get(players.get(Bukkit.getPlayer(name).getUniqueId()).getClan()).getOwner().equals(Bukkit.getPlayer(name).getUniqueId())) {
            commandSender.sendMessage("§cyou are not the owner of your clan");
            return;
        }

        bannerClan(players.get(Bukkit.getPlayer(name).getUniqueId()).getClan(), color);

    }

    private void list(CommandSender commandSender) {
        String name = commandSender.getName().toLowerCase(Locale.ROOT);
        if (!players.containsKey(Bukkit.getPlayer(name).getUniqueId())) {
            commandSender.sendMessage("§cnot in a clan");
            return;
        }
        commandSender.sendMessage("§6----------------------------------");
        commandSender.sendMessage("§cPlayers in §6" + players.get(Bukkit.getPlayer(name).getUniqueId()).getClan() + "§c:");
        for (String line : clans.get(players.get(Bukkit.getPlayer(name).getUniqueId()).getClan()).getPlayers()) {
            if (!(getServer().getPlayer(UUID.fromString(line)) == null)) {
                commandSender.sendMessage(main.getCosmetics().getPlayerNameColor(Bukkit.getPlayer(UUID.fromString(line))) + Bukkit.getPlayer(UUID.fromString(line)).getName() + "§r§a - online");
            } else {
                commandSender.sendMessage("§e" + players.get((UUID.fromString(line))).getPlayerName() + " - offline");
            }

        }
        commandSender.sendMessage("§6----------------------------------");
    }

    private boolean createClan(CommandSender commandSender, String clanName) {
        String name = commandSender.getName().toLowerCase(Locale.ROOT);
        clanName = ChatHandler.chatFilter(clanName);

        if (Bukkit.getPlayer(commandSender.getName()).getLevel() < 5) {
            commandSender.sendMessage("§cmust be xp level 5 or higher");
            return false;
        }

        if (clans.containsKey(clanName)) {
            commandSender.sendMessage("§ca clan with that name exists");
            return false;
        }

        if (!(clanName.matches("^[a-zA-Z0-9]*$")||clanName.matches("^[ぁ-んァ-ン]*$"))) {
            commandSender.sendMessage("§cname must be alphanumeric");
            return false;
        }
        if (!(main.getEconomy().getBalance(name) > 1000)) {
            commandSender.sendMessage("§cyou dont have enough money");
            return false;
        }
        if (clanName.length() > 5) {
            commandSender.sendMessage("§cclan name cannot be longer than 5 letters");
            return false;
        }
        if (players.containsKey(Bukkit.getPlayer(commandSender.getName()).getUniqueId())) {
            commandSender.sendMessage("§cyou cannot already be in a clan");
            return false;
        }

        main.takePlayerMoney(name, 1000);
        ClanProfile clanProfile = new ClanProfile(clanName, Bukkit.getPlayer(name).getUniqueId(), 0);
        clans.put(clanName, clanProfile);
        players.put(Bukkit.getPlayer(name).getUniqueId(), new PlayerClanProfile(Bukkit.getPlayer(name).getUniqueId(), name, clanName, 0));
        setPlayerTabName(commandSender.getName());
        vaults.put(clanName, Bukkit.createInventory(null, 9, clanName.toUpperCase(Locale.ROOT) + " Vault"));
        Bukkit.getPlayer(name).closeInventory();
        Bukkit.getPlayer(name).playSound(   Bukkit.getPlayer(name).getLocation(), Sound.BLOCK_ANVIL_USE, 30, 1);
        return true;
    }

    private void openVault(CommandSender commandSender) {
        String name = commandSender.getName().toLowerCase(Locale.ROOT);
        if (!players.containsKey(Bukkit.getPlayer(name).getUniqueId())) {
            commandSender.sendMessage("§cnot in a clan");
            return;
        }

        if (!main.isSafe(Bukkit.getPlayer(commandSender.getName()))) {
            commandSender.sendMessage("§cmust be in a safezone to use this command");
            return;
        }
        Bukkit.getPlayer(name).playSound(   Bukkit.getPlayer(name).getLocation(), Sound.BLOCK_CHEST_OPEN, 30, 5);
        Bukkit.getPlayer(name).openInventory(vaults.get(players.get(Bukkit.getPlayer(name).getUniqueId()).getClan()));
    }

    public Inventory getVault(String player) {

        if (!players.containsKey(Bukkit.getOfflinePlayer(player).getUniqueId())) {
            return null;

        }

        return vaults.get(players.get(Bukkit.getOfflinePlayer(player).getUniqueId()).getClan());
    }

    public List<String> getPlayersFromSameClan(String player) {

        if (!players.containsKey(Bukkit.getOfflinePlayer(player).getUniqueId())) {
            return null;

        }
        return clans.get(players.get(Bukkit.getOfflinePlayer(player).getUniqueId()).getClan()).getPlayers();


    }

    public List<String> getPlayersFromClan(String player) {

        if (player == null) {
            return new LinkedList<>();
        }
        if (!clans.containsKey(player)) {
            return new LinkedList<>();
        }

        return clans.get(player).getPlayers();


    }

    private void chat(CommandSender commandSender, String[] strings) {

        String name = commandSender.getName();
        if (!players.containsKey(Bukkit.getPlayer(name).getUniqueId())) {
            commandSender.sendMessage("§cnot in a clan");
            return;
        }


        String fullMessage = "§6[Clan Chat] " + getPlayerChatName(name) + "§r§7:";
        for (int i = 1; i < strings.length; i++) {
            fullMessage = fullMessage + " " + strings[i];
        }

        for (String line : clans.get(players.get(Bukkit.getPlayer(name).getUniqueId()).getClan()).getPlayers()) {
            if (!(getServer().getPlayer(UUID.fromString(line)) == null)) {
                Bukkit.getPlayer(UUID.fromString(line)).sendMessage(fullMessage);
                Bukkit.getPlayer(name).playSound(   Bukkit.getPlayer(name).getLocation(), Sound.ENTITY_CHICKEN_EGG, 30, 1);
            }

        }

    }


    private void invitePlayer(CommandSender commandSender, String player) {
        String name = commandSender.getName().toLowerCase(Locale.ROOT);
        player = player.toLowerCase(Locale.ROOT).substring(2);
        if (!players.containsKey(Bukkit.getPlayer(name).getUniqueId())) {
            commandSender.sendMessage("§cyou are not in a clan");
            return;
        }
        if (!clans.get(players.get(Bukkit.getPlayer(name).getUniqueId()).getClan()).getOwner().equals(Bukkit.getPlayer(name).getUniqueId())) {
            commandSender.sendMessage("§cyou are not the owner of your clan");
            return;
        }
        if (getServer().getPlayer(player) == null) {
            commandSender.sendMessage("§cthat player is not online");
            return;

        }

        if (player.equals(name)) {
            commandSender.sendMessage("§ccannot invite yourself");
            return;
        }

        if (clans.get(players.get(Bukkit.getPlayer(name).getUniqueId()).getClan()).getPlayers().size()
                > getMaxPlayer(clans.get(players.get(Bukkit.getPlayer(name).getUniqueId()).getClan()))) {
            commandSender.sendMessage("§cclan is full");
            return;
        }



        TextComponent message = new TextComponent("§c§lClan Invite: §r§6you have been invited to join " + players.get(Bukkit.getPlayer(name).getUniqueId()).getClan() + ". Click to accept");
        message.setClickEvent(new net.md_5.bungee.api.chat.ClickEvent(net.md_5.bungee.api.chat.ClickEvent.Action.RUN_COMMAND, "/clan join"));
        message.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder("join clan").create()));
        Bukkit.getPlayer(player).playSound( Bukkit.getPlayer(player).getLocation(), Sound.ENTITY_ARROW_HIT, 30, 20);
        Bukkit.getPlayer(player).spigot().sendMessage(message);
        invites.put(player, players.get(Bukkit.getPlayer(name).getUniqueId()).getClan());
        commandSender.sendMessage("§cinvited " + getPlayerChatName(player) + "§r§c to the clan");

    }


    public UUID getTopPlayer(String clan) {
        List<String> clanPlayers = clans.get(clan).getPlayers();
        ArrayList<PlayerClanProfile> playerClanProfiles = new ArrayList<>();
        for (String uuid : clanPlayers) {
            playerClanProfiles.add(players.get(UUID.fromString(uuid)));
        }
        Collections.sort(playerClanProfiles);

        return playerClanProfiles.get(0).getUuid();
    }

    public ArrayList<PlayerClanProfile> getTopPlayers(String clan) {
        List<String> clanPlayers = clans.get(clan).getPlayers();
        ArrayList<PlayerClanProfile> playerClanProfiles = new ArrayList<>();
        for (String uuid : clanPlayers) {
            playerClanProfiles.add(players.get(UUID.fromString(uuid)));
        }
        Collections.sort(playerClanProfiles);

        return playerClanProfiles;
    }


    private void kickPlayer(CommandSender commandSender, String player) {
        player = player.toLowerCase(Locale.ROOT).substring(2);
        if (!players.containsKey(Bukkit.getPlayer(commandSender.getName()).getUniqueId())) {
            commandSender.sendMessage("§cnot in a clan");
            return;
        }


        if (player.toLowerCase(Locale.ROOT).equals(Bukkit.getOfflinePlayer(clans.get(players.get(Bukkit.getPlayer(commandSender.getName()).getUniqueId()).getClan()).getOwner()).getName().toLowerCase(Locale.ROOT))) {
            commandSender.sendMessage("§ccant kick the owner "
                    + (Bukkit.getOfflinePlayer(clans.get(players.get(Bukkit.getPlayer(commandSender.getName()).getUniqueId()).getClan()).getOwner()).getName()));
            return;

        }

        if (commandSender.getName().toLowerCase(Locale.ROOT).equals(player)) {
            commandSender.sendMessage("§ccant kick yourself");
            return;

        }
        if (!clans.get(players.get(Bukkit.getPlayer(commandSender.getName()).getUniqueId()).getClan()).getPlayers().contains(Bukkit.getOfflinePlayer(player).getUniqueId().toString())) {
            commandSender.sendMessage("§cnot in your clan");
            return;

        }

        if (!clans.get(players.get(Bukkit.getPlayer(commandSender.getName()).getUniqueId()).getClan()).getOwner().equals(Bukkit.getPlayer(commandSender.getName()).getUniqueId())) {
            badCommandResponse(commandSender);
            return;

        }

        if (Bukkit.getPlayer(getTopPlayer(players.get(Bukkit.getPlayer(commandSender.getName()).getUniqueId()).getClan())).getName().equalsIgnoreCase(player)) {
            commandSender.sendMessage("§ccannot kick them (top xp member)");
            return;

        }

        clans.get(players.get(Bukkit.getOfflinePlayer(commandSender.getName()).getUniqueId()).getClan()).removePlayer(Bukkit.getOfflinePlayer(player).getUniqueId());
        players.remove(Bukkit.getOfflinePlayer(player).getUniqueId());
        if ((getServer().getPlayer(player) != null)) {
            Bukkit.getPlayer(player).sendMessage("§cYou have been kicked from the clan");
            Bukkit.getPlayer(player).setPlayerListName(getPlayerNameNoClan(Bukkit.getPlayer(player).getName()));
        }

        for (String line : clans.get(players.get(Bukkit.getPlayer(commandSender.getName()).getUniqueId()).getClan()).getPlayers()) {
            if (!(getServer().getPlayer(UUID.fromString(line)) == null)) {
                Bukkit.getPlayer("§r§c" + player + " has been kicked");
            }

        }

        commandSender.sendMessage("§csuccessfully kicked");





    }

    public void openGUI(CommandSender commandSender) {


        Player player = Bukkit.getPlayer(commandSender.getName());

        Inventory inventory = Bukkit.createInventory(null, 36, "clan gui");
        ItemStack[] contents = new ItemStack[27];

        contents = getGenericClanContents(commandSender, contents);

        if (players.containsKey(Bukkit.getPlayer(commandSender.getName()).getUniqueId())) {
            contents = getInClanContents(commandSender, contents);
            if (clans.get(players.get(Bukkit.getPlayer(commandSender.getName()).getUniqueId()).getClan()).getOwner().equals(Bukkit.getPlayer(commandSender.getName()).getUniqueId())) {
                contents = getOwnerClanContents(commandSender, contents);
                contents = getTopPlayerClanContents(commandSender, contents);
            } else if (getTopPlayer(players.get(Bukkit.getPlayer(commandSender.getName()).getUniqueId()).getClan()).equals(Bukkit.getPlayer(commandSender.getName()).getUniqueId())) {
                contents = getTopPlayerClanContents(commandSender, contents);

            }
        }

        inventory.setContents(contents);
        player.openInventory(inventory);


    }

    public ItemStack[] getGenericClanContents(CommandSender sender, ItemStack[] contents) {

        List<String> topClans = new LinkedList<>();
        int pos = 1;

        for (ClanProfile top : top10Clans) {
            String clanName = players.get(top.getOwner()).getClan();
            topClans.add("§r§f#" + pos + " §r§6|§r§c" + clanName.toUpperCase(Locale.ROOT) + "§r§6| " + top.getXp() + "xp, " + top.getPlayers().size()
                    + " members, owner: " + Bukkit.getOfflinePlayer(top.getOwner()).getName());
            pos++;
        }


        contents[10] = main.getCustomItems().getNamedItem(Material.BIRCH_SIGN, "§6Clan leaderboard", topClans);

        contents[11] = main.getCustomItems().getNamedItem(Material.ANVIL, "§6Create clan", "Cost: $1000", "player level 5 or higher");

        if (invites.containsKey(sender.getName().toLowerCase(Locale.ROOT))) {
            contents[12] = main.getCustomItems().getNamedItem(Material.PAPER, "§6Accept Invite", "invite from " + invites.get(sender.getName().toLowerCase(Locale.ROOT)));
        } else {
            contents[12] = main.getCustomItems().getNamedItem(Material.PAPER, "§6Accept Invite", "no invitations");
        }

        return contents;

    }

    public ItemStack[] getInClanContents(CommandSender sender, ItemStack[] contents) {



        contents[13] = main.getCustomItems().getNamedItem(Material.BARRIER, "§6leave");
        List<String> topPlayers = new LinkedList<>();
        topPlayers.add(players.get(Bukkit.getPlayer(sender.getName()).getUniqueId()).getClan() + " total clan xp:" + clans.get(players.get(Bukkit.getPlayer(sender.getName()).getUniqueId()).getClan()).getXp());
        int pos = 1;
        for (PlayerClanProfile topPlayer : getTopPlayers(players.get(Bukkit.getPlayer(sender.getName()).getUniqueId()).getClan())) {

            if (!(getServer().getPlayer(topPlayer.getUuid()) == null)) {
                topPlayers.add("§r§f#" + pos + " " + main.getCosmetics().getPlayerNameColor(Bukkit.getPlayer(topPlayer.getUuid())) + topPlayer.getPlayerName() + "§r§f, " + topPlayer.getContributions() + " clan xp " + "§r§a- online");
            } else {
                topPlayers.add("§r§f#" + pos + " " + topPlayer.getPlayerName() + ", " + topPlayer.getContributions() + " clan xp " + "§r§e- offline");
            }
            pos++;
        }

        contents[14] = main.getCustomItems().getNamedItem(Material.BIRCH_SIGN, "§6Player list", topPlayers);

        contents[15] = main.getCustomItems().getNamedItem(Material.CHEST, "§6clan vault");
        contents[16] = main.getCustomItems().getNamedItem(Material.CHEST, "§6clan chat", "use /clan chat (message)");
        contents[17] = main.getCustomItems().getNamedItem(Material.CHEST, "§6clan home", "*coming soon");

        return contents;
    }

    @EventHandler
    public void kickPlayer(InventoryClickEvent e) {
        if (e.getClickedInventory() == null) {
            return;
        }

        if (!e.getView().getTitle().equals("kick player")) {
            return;
        }
        if (e.getCurrentItem() == null) {
            return;
        }

        if (e.getCurrentItem().getItemMeta() == null) {
            return;
        }

        e.setCancelled(true);

        String playerName = e.getCurrentItem().getItemMeta().getDisplayName().replace("§r§f", "");
        Bukkit.dispatchCommand(e.getWhoClicked(), "clan kick " + playerName);
        //    e.getWhoClicked().closeInventory();


    }

    @EventHandler
    public void invitePlayer(InventoryClickEvent e) {
        if (e.getClickedInventory() == null) {
            return;
        }

        if (!e.getView().getTitle().equals("invite player")) {
            return;
        }
        if (e.getCurrentItem() == null) {
            return;
        }

        if (e.getCurrentItem().getItemMeta() == null) {
            return;
        }

        e.setCancelled(true);

        String playerName = e.getCurrentItem().getItemMeta().getDisplayName().replace("§r§f", "");
        Bukkit.dispatchCommand(e.getWhoClicked(), "clan invite " + playerName);
        //    e.getWhoClicked().closeInventory();


    }

    @EventHandler
    public void clickEvent(InventoryClickEvent e) {

        if (e.getClickedInventory() == null) {
            return;
        }

        if (!e.getView().getTitle().equals("clan gui")) {
            return;
        }
        if (e.getCurrentItem() == null) {
            return;
        }

        if (e.getCurrentItem().getItemMeta() == null) {
            return;
        }

        e.setCancelled(true);

        switch (e.getCurrentItem().getItemMeta().getDisplayName()) {
            case "§6clan vault":
                Bukkit.dispatchCommand(e.getWhoClicked(), "clan vault");
                break;
            case "§6Create clan":
                openCreateGUI(e.getWhoClicked().getName(),"");

                break;
            case "§6clan home":
                Bukkit.dispatchCommand(e.getWhoClicked(), "clan home");
                e.getWhoClicked().closeInventory();
                break;
            case "§6kick player":
                Bukkit.dispatchCommand(e.getWhoClicked(), "clan kickplayers");
                break;
            case "§6leave":
                Bukkit.dispatchCommand(e.getWhoClicked(), "clan leave");
                e.getWhoClicked().closeInventory();
                break;
            case "§6Accept Invite":
                Bukkit.dispatchCommand(e.getWhoClicked(), "clan join");
                e.getWhoClicked().closeInventory();

                break;
            case "§6Invite Player":
                Bukkit.dispatchCommand(e.getWhoClicked(), "clan inviteplayers");
                break;

                //  e.getWhoClicked().closeInventory();

            case "§6Activate Red Banner":
                Bukkit.dispatchCommand(e.getWhoClicked(), "clan banner red");
                e.getWhoClicked().closeInventory();
                break;
            case "§6Activate White Banner":
                Bukkit.dispatchCommand(e.getWhoClicked(), "clan banner white");
                e.getWhoClicked().closeInventory();
                break;
            case "§6Activate Blue Banner":
                Bukkit.dispatchCommand(e.getWhoClicked(), "clan banner blue");
                e.getWhoClicked().closeInventory();
                break;
            case "§6Disband clan":
                Bukkit.dispatchCommand(e.getWhoClicked(), "clan disband");
                e.getWhoClicked().closeInventory();
                break;
        }
        //    e.getWhoClicked().closeInventory();


    }


    public ItemStack[] getTopPlayerClanContents(CommandSender sender, ItemStack[] contents) {

        contents[19] = CustomItems.getNamedItem(Material.EMERALD_BLOCK, "§6Invite Player", "use /clan invite (player name)");


        ItemStack bannerRed = CustomItems.getNamedItem(Material.RED_BANNER, "§6Activate Red Banner", "give everyone in your clan a red banner");


        contents[20] = bannerRed;

        ItemStack bannerBlue = CustomItems.getNamedItem(Material.BLUE_BANNER, "§6Activate Blue Banner", "give everyone in your clan a blue banner");


        contents[21] = bannerBlue;

        ItemStack bannerWhite = CustomItems.getNamedItem(Material.WHITE_BANNER, "§6Activate White Banner", "give everyone in your clan a white banner");


        contents[22] = bannerWhite;


        return contents;
    }

    public ItemStack[] getOwnerClanContents(CommandSender sender, ItemStack[] contents) {


        if (getTopPlayer(players.get(Bukkit.getPlayer(sender.getName()).getUniqueId()).getClan()).equals(Bukkit.getPlayer(sender.getName()).getUniqueId())) {
            contents[13] = CustomItems.getNamedItem(Material.BLACK_BANNER, "§6Disband clan");
        } else {
            contents[13] = CustomItems.getNamedItem(Material.BLACK_BANNER, "§6Disband clan", "you are not the top player!", "ownership will be passed to " + Bukkit.getOfflinePlayer(getTopPlayer(players.get(Bukkit.getPlayer(sender.getName()).getUniqueId()).getClan())).getName());
        }

        contents[23] = CustomItems.getNamedItem(Material.RED_BED, "§6set clan home", "*coming soon");

        contents[24] = CustomItems.getNamedItem(Material.BARRIER, "§6kick player", "/clan kick (playername)");
        return contents;
    }



    public void openInvite(CommandSender sender) {
        String name = sender.getName().toLowerCase(Locale.ROOT);
        if (!players.containsKey(Bukkit.getPlayer(name).getUniqueId())) {
            sender.sendMessage("§cnot in a clan");
            return;
        }


        ItemStack[] contents = getPlayerContents();
        Inventory inventory = Bukkit.createInventory(null, 9, "invite player");
        inventory.setContents(contents);
        //   e.getWhoClicked().closeInventory();
        Bukkit.getPlayer(sender.getName()).openInventory(inventory);
    }


    public void openKicks(CommandSender sender) {
        String name = sender.getName().toLowerCase(Locale.ROOT);
        if (!players.containsKey(Bukkit.getPlayer(name).getUniqueId())) {
            sender.sendMessage("§cnot in a clan");
            return;
        }


        ItemStack[] contents = getPlayerClanContents(players.get(Bukkit.getPlayer(sender.getName()).getUniqueId()).getClan());



        Inventory inventory = Bukkit.createInventory(null, 9, "kick player");
        inventory.setContents(contents);
        //   e.getWhoClicked().closeInventory();
        Bukkit.getPlayer(sender.getName()).openInventory(inventory);


    }

    public void openCreateGUI(String name, String currentName) {




        Inventory inventory =Bukkit.createInventory(null, 54, "§fclan name: " + currentName);



        inventory.setContents(main.getCustomContents().getContents("alphabet"));

        Bukkit.getPlayer(name).openInventory(inventory);


    }


    @EventHandler
    public void setName(InventoryClickEvent e) {



        if (e.getClickedInventory() == null) {
            return;
        }

        if (!e.getView().getTitle().contains("§fclan name: ")) {
            return;
        }
        e.setCancelled(true);
        if (e.getCurrentItem() == null) {
            return;
        }

        if (e.getCurrentItem().getItemMeta() == null) {
            return;
        }

        String name = e.getView().getTitle().replace("§fclan name: ","");
        if (name.length() >5) {
            name = name.substring(0,5);
        }

        if (e.getCurrentItem().getItemMeta().getDisplayName().equals("§fEnter")) {
            Bukkit.dispatchCommand(Bukkit.getPlayer(e.getWhoClicked().getName()), "clan create " + name);
        } else if (e.getCurrentItem().getItemMeta().getDisplayName().equals("§fDelete")) {
            if (e.getView().getTitle().equals("§fclan name: ")) {
                openCreateGUI(e.getWhoClicked().getName(), "");
            } else {
                openCreateGUI(e.getWhoClicked().getName(),     name.substring(0,name.length()-1));
            }

        } else {
            name = name + e.getCurrentItem().getItemMeta().getDisplayName();
            if (name.length() >5) {
                name = name.substring(0,5);
            }

            openCreateGUI(e.getWhoClicked().getName(), name);
        }
    }





    @Override
    public boolean onCommand(CommandSender commandSender, Command command, String s, String[] strings) {
        if (!s.equalsIgnoreCase("clan")) {
            return false;
        }
        if (!(strings.length > 0)) {
            openGUI(commandSender);

            return true;
        }
        strings[0] = strings[0].toLowerCase(Locale.ROOT);

        //commands with 1 inputs
        switch (strings[0]) {
            case "join":

                join(commandSender);
                return true;


            case "leave":
                leave(commandSender);
                return true;

            case "disband":
                disband(commandSender);
                return true;


            case "list":
                list(commandSender);

                return true;
            case "vault":
                openVault(commandSender);
                return true;
            case "inviteplayers":


                openInvite(commandSender);

                return true;
            case "kickplayers":


                openKicks(commandSender);

                return true;

            case "creategui":
                openCreateGUI(commandSender.getName(), "");

                return true;


        }

        if (!(strings.length > 1)) {
            badCommandResponse(commandSender);
            return true;
        }
        strings[1] = strings[1].toLowerCase(Locale.ROOT);
        //commands with 2 inputs

        switch (strings[0]) {
            case "create":
                createClan(commandSender, strings[1]);
                return true;

            case "invite":
                invitePlayer(commandSender, strings[1]);


                return true;

            case "kick":
                kickPlayer(commandSender, strings[1]);


                return true;
            case "banner":
                banner(commandSender, strings[1]);


                return true;
            case "chat":

                chat(commandSender, strings);


                return true;


        }


        badCommandResponse(commandSender);
        return true;
    }
    public void giveClanXp(Player player, double amount, Player victim) {
        if (main.getAccessoryBag().playerHasAccessory(player, CustomItems.CustomItem.clantotem.getItemName())) {
            amount = amount*2;
        }
        if (!players.containsKey(player.getUniqueId())) {
            return;
        }
        if (!players.containsKey(victim.getUniqueId())) {
            return;
        }
        if (players.get(player.getUniqueId()).getClan().equals(players.get(victim.getUniqueId()).getClan())) {
            player.sendMessage("§6+" + 0 + " clan experience (member of own clan)");

            return;
        }
        players.get(player.getUniqueId()).giveContributions(amount);
        player.sendMessage("§6+" + amount + " clan experience");

        clans.get(players.get(player.getUniqueId()).getClan()).giveXp(amount);

        updateTop(players.get(player.getUniqueId()).getClan());

    }

    public void giveClanXp(Player player, double amount) {
        if (!players.containsKey(player.getUniqueId())) {
            return;
        }
        players.get(player.getUniqueId()).giveContributions(amount);
        player.sendMessage("§6+" + amount + " clan experience");

        clans.get(players.get(player.getUniqueId()).getClan()).giveXp(amount);

        updateTop(players.get(player.getUniqueId()).getClan());

    }

    public void removeClanTop(ClanProfile clanProfile) {
        ArrayList<ClanProfile> delete = new ArrayList<>();
        for (ClanProfile clanProfile1 : top10Clans) {
            if (clanProfile1.getOwner().equals(clanProfile.getOwner())) {
                delete.add(clanProfile1);
            }
        }
        for (ClanProfile clanProfile1 : delete) {
            top10Clans.remove(clanProfile1);
        }
    }

    public void updateTop(String clanName) {
        ClanProfile clanProfile = clans.get(clanName);

        if (top10Clans.size() < 10) {
            removeClanTop(clanProfile);

            top10Clans.add(clanProfile);
            Collections.sort(top10Clans);

        } else {
            if (clanProfile.getXp() > top10Clans.get(9).getXp()) {
                removeClanTop(clanProfile);
                top10Clans.add(clanProfile);
                Collections.sort(top10Clans);

            }
        }

    }

    private void badCommandResponse(CommandSender commandSender) {
        commandSender.sendMessage("§coptions:");
        commandSender.sendMessage("§c/clan create <name> - costs $1000");
        commandSender.sendMessage("§c/clan leave");
        commandSender.sendMessage("§c/clan disband");
        commandSender.sendMessage("§c/clan invite");
        commandSender.sendMessage("§c/clan join");
        commandSender.sendMessage("§c/clan chat (message)");
        commandSender.sendMessage("§c/clan vault - shared storage");
        commandSender.sendMessage("§c/clan banner (color)");
        commandSender.sendMessage("§c/clan list - lists the players in your clan");
    }


    public void save() {

        for (Map.Entry<String, ClanProfile> entry : clans.entrySet()) {

            main.getConfig().set("clans." + entry.getKey(), entry.getValue().toString());

        }
        for (Map.Entry<UUID, PlayerClanProfile> entry : players.entrySet()) {
            main.getConfig().set("clanPlayers." + entry.getKey(), entry.getValue().toString());
        }

        for (Map.Entry<String, Inventory> entry : vaults.entrySet()) {
            main.getConfig().set("clanVaults." + entry.getKey(), entry.getValue().getContents());
        }


        for (ClanProfile clanProfile : top10Clans) {
            main.getConfig().set("top10Clans." + players.get(clanProfile.getOwner()).getClan(), clanProfile.getXp());
        }

        main.saveConfig();


    }


    public void restore() {


        if (main.getConfig().contains("clans")) {
            main.getConfig().getConfigurationSection("clans").getKeys(false).forEach(key -> {

                LinkedList<String> players = new LinkedList<String>(Arrays.asList(main.getConfig().get("clans." + key).toString().split(" ")[2].split("\\s*,\\s*")));
                int xp = Integer.parseInt((main.getConfig().get("clans." + key).toString().split(" ")[3]));

                clans.put(key, new ClanProfile(key, UUID.fromString(main.getConfig().get("clans." + key).toString().split(" ")[1])
                        , players, xp));
            });


            main.getConfig().getConfigurationSection("clanPlayers").getKeys(false).forEach(key -> {

                players.put(UUID.fromString(key), new PlayerClanProfile(UUID.fromString(key)
                        , main.getConfig().get("clanPlayers." + key).toString().split(" ")[1]
                        , main.getConfig().get("clanPlayers." + key).toString().split(" ")[2]
                        , Double.parseDouble(main.getConfig().get("clanPlayers." + key).toString().split(" ")[3])));

            });
            main.getConfig().getConfigurationSection("clanVaults").getKeys(false).forEach(key -> {
                @SuppressWarnings("unckeced")
                ItemStack[] content = ((List<ItemStack>) main.getConfig().get("clanVaults." + key)).toArray(new ItemStack[0]);
                Inventory inventory = Bukkit.createInventory(null, content.length);
                inventory.setContents(content);
                vaults.put(key, inventory);
            });


        }

        if (main.getConfig().contains("top10Clans")) {
            main.getConfig().getConfigurationSection("top10Clans").getKeys(false).forEach(key -> {


                top10Clans.add(clans.get(key));
            });
        }

        main.getConfig().set("clans", null);
        main.getConfig().set("clanPlayers", null);
        main.getConfig().set("clanVaults", null);
        main.getConfig().set("top10Clans", null);
    }

}

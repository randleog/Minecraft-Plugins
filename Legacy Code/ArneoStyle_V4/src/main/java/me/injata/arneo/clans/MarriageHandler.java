package me.injata.arneo.clans;


import com.destroystokyo.paper.ParticleBuilder;
import me.injata.arneo.Experience;
import me.injata.arneo.Main;
import me.injata.arneo.itemstuff.CustomItems;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.RayTraceResult;

import java.util.*;

import static org.bukkit.Bukkit.getServer;

//todo: clan chat
public class MarriageHandler implements CommandExecutor, Listener {


    private HashMap<UUID, PlayerClanProfile> players;
    private HashMap<String, MarriageProfile> clans;
    private HashMap<String, String> invites; //player, clanname

    private List<MarriageProfile> top10Clans;

    HashMap<String, Inventory> vaults;


    private static int price = 100;
    private static int levelReq = 2;

    private Main main;

    public MarriageHandler(Main main) {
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
        if (players.containsKey(e.getPlayer().getUniqueId())) {
            PlayerClanProfile profile = players.get(e.getPlayer().getUniqueId());
            players.put(e.getPlayer().getUniqueId(), new PlayerClanProfile(e.getPlayer().getUniqueId(), e.getPlayer().getName(), profile.getClan(), profile.getContributions()));

        }


    }

    public List<String> getPlayersFromClan(String player) {
        if (!clans.containsKey(player)) {
            return new LinkedList<>();
        }

        return clans.get(player).getPlayers();


    }

    private HashMap<String, String> playerAffairs = new HashMap<>();

    @EventHandler
    public void onSneak(PlayerToggleSneakEvent e) {

        Player p = e.getPlayer();

        if (!p.isOp()) {
            return;
        }

        if (!p.isSneaking()) {

            Bukkit.getScheduler().runTask(main, () -> {
                RayTraceResult res = p.getWorld().rayTrace(p.getEyeLocation(), p.getEyeLocation().getDirection()
                        , 1D, FluidCollisionMode.ALWAYS, true, 1, entity -> !entity.equals((Entity) p));


                if (res == null) {
                    return;
                }
                if (res.getHitEntity() == null) {
                    return;
                }
                if (!(res.getHitEntity() instanceof Player)) {
                    return;
                }

                if (clans.get(players.get(Bukkit.getPlayer(res.getHitEntity().getName()).getUniqueId())
                        .getClan()).getPlayers().contains(Bukkit.getPlayer(p.getName()).getUniqueId().toString())) {
                    iterateAffair(p);
                    iterateAffair(Bukkit.getPlayer(res.getHitEntity().getName()));


                }

            });
        }

    }

    private void iterateAffair(Player p) {
        if (p.hasPotionEffect(PotionEffectType.SLOW)) {
            return;
        }
        Long currentTime = System.currentTimeMillis();
        String[] currentAffair = playerAffairs.getOrDefault(p.getName(), "0," + currentTime).split(",");
        int currentclose = Integer.parseInt(currentAffair[0]);
        currentclose = Math.max(currentclose - (int) ((currentTime - Long.parseLong(currentAffair[1])) / 500), 0);
        currentclose++;
        boolean finished = false;
        if (currentclose >= 100) {
            currentclose = 0;
            finished = true;
        }
        playerAffairs.put(p.getName(), currentclose + "," + currentTime);

        if (finished) {
            p.sendMessage("§d♡" + 100 + "%");
            new BukkitRunnable() {

                int iterations = 0;

                @Override
                public void run() {

                    Bukkit.getPlayer(p.getUniqueId()).playSound(Bukkit.getPlayer(p.getUniqueId()).getLocation(), Sound.BLOCK_NOTE_BLOCK_CHIME, 30, 20);
                    p.sendMessage("§d♡ !!!! ♡");
                    if (iterations == 0) {
                        p.addPotionEffect(new PotionEffect(PotionEffectType.CONFUSION, 160, 1));
                        p.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, 1000, 2));

                        // Particle.DustTransition dustTransition = new Particle.DustTransition(Color.fromRGB(255, 0, 0), Color.fromRGB(255, 255, 255), 1.0F);
                        //  p.spawnParticle(Particle.DUST_COLOR_TRANSITION, p.getLocation(), 50, dustTransition);


                    }

                    if (iterations % 20 == 0) {
                        p.setVelocity(p.getLocation().getDirection().multiply(-0.3f));
                        Bukkit.getPlayer(p.getUniqueId()).playSound(Bukkit.getPlayer(p.getUniqueId()).getLocation(), Sound.ENTITY_FIREWORK_ROCKET_LARGE_BLAST, 30, 20);
                        ItemStack itemCrackData = new ItemStack(Material.WHITE_WOOL);
                        p.spawnParticle(Particle.ITEM_CRACK, p.getLocation().add(0, 1, 0), 10, itemCrackData);
                        spawnParticle(p.getLocation().add(0, 1, 0), Particle.HEART);

                        // main.givePlayerXp(p, 0.1);

                    }

                    if (iterations == 60) {
                        cancel();

                    }
                    iterations++;
                }


            }.runTaskTimer(main, 0, 2);


        } else if (currentclose % 5 == 0) {
            Bukkit.getPlayer(p.getUniqueId()).playSound(Bukkit.getPlayer(p.getUniqueId()).getLocation(), Sound.BLOCK_NOTE_BLOCK_CHIME, 30, 20);
            p.sendMessage("§d♡" + currentclose + "%");

            Particle.DustTransition dustTransition = new Particle.DustTransition(Color.fromRGB(255, 255, 255), Color.fromRGB(255, 255, 255), 2.0F);
            p.spawnParticle(Particle.DUST_COLOR_TRANSITION, p.getLocation().add(0, 1.7, 0), 10, dustTransition);


        }
    }


    public String getPlayerNameClan(String name) {
        return "§c" + players.get(Bukkit.getPlayer(name).getUniqueId()).getClan().toUpperCase(Locale.ROOT) + " " + Experience.getLevelText(Bukkit.getPlayer(name).getLevel()) + " " + main.getCosmetics().getPlayerNameColor(Bukkit.getPlayer(name)) + name;
    }

    public String getPlayerNameNoClan(String name) {
        return Experience.getLevelText(Bukkit.getPlayer(name).getLevel()) + " " + main.getCosmetics().getPlayerNameColor(Bukkit.getPlayer(name)) + name;
    }

    public int getMaxPlayer(MarriageProfile clan) {
        return 2;
    }


    public ItemStack[] getPlayerClanContents(String clan) {


        List<String> playeruuids = clans.get(clan).getPlayers();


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
            commandSender.sendMessage("§dNo current invite");
            return;
        }


        if (players.containsKey(Bukkit.getPlayer(invites.get(name)).getUniqueId())) {
            commandSender.sendMessage("§dThey have joined another marriage");
            return;
        }
        if (players.containsKey(Bukkit.getPlayer(name).getUniqueId())) {
            commandSender.sendMessage("§dYou are in a marriage");
            return;
        }
        String clanName = name + "!" + invites.get(name);


        MarriageProfile clanProfile = new MarriageProfile(clanName, Bukkit.getPlayer(invites.get(name)).getUniqueId(), 0);
        clans.put(clanName, clanProfile);
        players.put(Bukkit.getPlayer(name).getUniqueId(), new PlayerClanProfile(Bukkit.getPlayer(name).getUniqueId(), name, clanName, 0));
        players.put(Bukkit.getPlayer(invites.get(name)).getUniqueId(), new PlayerClanProfile(Bukkit.getPlayer(invites.get(name)).getUniqueId(), invites.get(name), clanName, 0));

        vaults.put(clanName, Bukkit.createInventory(null, 9, clanName.toUpperCase(Locale.ROOT) + " Vault"));

        clans.get(clanName).addPlayer(Bukkit.getPlayer(name).getUniqueId());
        invites.remove(name);

        commandSender.sendMessage("§dSuccessfully joined the marriage");

        main.getEconomy().resetAccountBalance(getStringClanName(clanName));


        for (String line : clans.get(clanName).getPlayers()) {

            if (!(getServer().getPlayer(UUID.fromString(line)) == null)) {
                Bukkit.getPlayer(UUID.fromString(line)).sendMessage(main.getCosmetics().getPlayerNameColor(Bukkit.getPlayer(name)) + name + " §r§cJoined the marriage");
            }

        }
    }

    public String getStringClanName(String clanName) {
        return "♡"+clanName.replace("!"," ")+"♡";
    }

    private void leave(CommandSender commandSender) {
        String name = commandSender.getName().toLowerCase(Locale.ROOT);
        if (!players.containsKey(Bukkit.getPlayer(name).getUniqueId())) {
            commandSender.sendMessage("§dNot in a marriage");
            return;
        }

        if (clans.get(players.get(Bukkit.getPlayer(name).getUniqueId()).getClan()).getOwner().equals(Bukkit.getPlayer(name).getUniqueId())) {
            disband(commandSender);
            return;
        }
        for (String line : clans.get(players.get(Bukkit.getPlayer(name).getUniqueId()).getClan()).getPlayers()) {

            if (!(getServer().getPlayer(UUID.fromString(line)) == null)) {
                Bukkit.getPlayer(UUID.fromString(line)).sendMessage(main.getCosmetics().getPlayerNameColor(Bukkit.getPlayer(name)) + name + " §r§cLeft the marriage");
            }

        }
        clans.get(players.get(Bukkit.getPlayer(name).getUniqueId()).getClan()).removePlayer(Bukkit.getPlayer(name).getUniqueId());
        players.remove(Bukkit.getPlayer(name).getUniqueId());
        commandSender.sendMessage("§dLeft marriage");

    }

    private void disband(CommandSender commandSender) {
        String name = commandSender.getName().toLowerCase(Locale.ROOT);
        if (!players.containsKey(Bukkit.getPlayer(name).getUniqueId())) {
            commandSender.sendMessage("§dNot in a marriage");
            return;
        }

        if (!clans.get(players.get(Bukkit.getPlayer(name).getUniqueId()).getClan()).getOwner().equals(Bukkit.getPlayer(name).getUniqueId())) {
            return;
        }


        String clanName = players.get(Bukkit.getPlayer(name).getUniqueId()).getClan();
        for (String line : clans.get(players.get(Bukkit.getPlayer(name).getUniqueId()).getClan()).getPlayers()) {
            players.remove(UUID.fromString(line));
            if (!(getServer().getPlayer(UUID.fromString(line)) == null)) {
                Bukkit.getPlayer(UUID.fromString(line)).sendMessage("§cMarriage ended");

            }
            players.remove(UUID.fromString(line));
        }
        clans.remove(clanName);
        vaults.remove(clanName);
        main.getEconomy().removeAccount(getStringClanName(clanName));

        for (int i = 0; i < top10Clans.size(); i++) {
            if (top10Clans.get(i).getOwner().equals(Bukkit.getPlayer(commandSender.getName()).getUniqueId())) {
                top10Clans.remove(i);
            }
        }

        return;
    }


    private void list(CommandSender commandSender) {
        String name = commandSender.getName().toLowerCase(Locale.ROOT);
        if (!players.containsKey(Bukkit.getPlayer(name).getUniqueId())) {
            commandSender.sendMessage("§cNot in a marriage");
            return;
        }
        commandSender.sendMessage("§6----------------------------------");
        commandSender.sendMessage("§bPlayers in " + players.get(Bukkit.getPlayer(name).getUniqueId()).getClan() + "§b:");
        for (String line : clans.get(players.get(Bukkit.getPlayer(name).getUniqueId()).getClan()).getPlayers()) {
            if (!(getServer().getPlayer(UUID.fromString(line)) == null)) {
                commandSender.sendMessage(main.getCosmetics().getPlayerNameColor(Bukkit.getPlayer(UUID.fromString(line))) + Bukkit.getPlayer(UUID.fromString(line)).getName() + "§r§a - online");
            } else {
                commandSender.sendMessage("§e" + players.get((UUID.fromString(line))).getPlayerName() + " - offline");
            }

        }
        commandSender.sendMessage("§6----------------------------------");
    }


    private void openVault(CommandSender commandSender) {
        String name = commandSender.getName().toLowerCase(Locale.ROOT);
        if (!players.containsKey(Bukkit.getPlayer(name).getUniqueId())) {
            commandSender.sendMessage("§cnot in a marriage");
            return;
        }

        if (!main.isSafe(Bukkit.getPlayer(commandSender.getName()))) {
            commandSender.sendMessage("§cmust be in a safezone to use this command");
            return;
        }
        Bukkit.getPlayer(name).playSound(Bukkit.getPlayer(name).getLocation(), Sound.BLOCK_CHEST_OPEN, 30, 5);
        Bukkit.getPlayer(name).openInventory(vaults.get(players.get(Bukkit.getPlayer(name).getUniqueId()).getClan()));
    }

    public Inventory getVault(String player) {

        if (!players.containsKey(Bukkit.getOfflinePlayer(player).getUniqueId())) {
            return null;

        }

        return vaults.get(players.get(Bukkit.getOfflinePlayer(player).getUniqueId()).getClan());
    }

    public List<String> getPlayersInClan(String player) {
        if (player == null) {
            return new LinkedList<>();
        }
        if (!players.containsKey(Bukkit.getOfflinePlayer(player).getUniqueId())) {
            return null;

        }
        return clans.get(players.get(Bukkit.getOfflinePlayer(player).getUniqueId()).getClan()).getPlayers();


    }

    private void spawnParticle(Location location, Particle particle) {
        ParticleBuilder builder = new ParticleBuilder(particle);
        //    builder.color(Color.AQUA);
        // builder.receivers(100);

        builder.location(location);
        builder.spawn();
    }

    private void chat(CommandSender commandSender, String[] strings) {

        String name = commandSender.getName();
        if (!players.containsKey(Bukkit.getPlayer(name).getUniqueId())) {
            commandSender.sendMessage("§cnot in a marriage");
            return;
        }


        String fullMessage = "§6[Marriage Chat] " + main.getCosmetics().getPlayerNameColor(Bukkit.getPlayer(name)) + name + "§r§7:";
        for (int i = 1; i < strings.length; i++) {
            fullMessage = fullMessage + " " + strings[i];
        }

        for (String line : clans.get(players.get(Bukkit.getPlayer(name).getUniqueId()).getClan()).getPlayers()) {
            if (!(getServer().getPlayer(UUID.fromString(line)) == null)) {
                Bukkit.getPlayer(UUID.fromString(line)).sendMessage(fullMessage);
                Bukkit.getPlayer(name).playSound(Bukkit.getPlayer(name).getLocation(), Sound.ENTITY_CHICKEN_EGG, 30, 1);
            }

        }

    }


    private void invitePlayer(Player sender, String player) {

        String name = sender.getName().toLowerCase(Locale.ROOT);
        player = player.replace("§f", "");
        player = player.toLowerCase(Locale.ROOT);
        if (invites.containsKey(player)) {
            sender.sendMessage("§bplayer already has a recent proposal");
        }

        if (players.containsKey(Bukkit.getPlayer(name).getUniqueId())) {
            sender.sendMessage("§byou are already in a marriage");
            return;
        }


        if (getServer().getPlayer(player) == null) {
            sender.sendMessage("§bthat player is not online");
            return;

        }


        if (player.equals(name)) {
            sender.sendMessage("§bcannot invite yourself");
            return;
        }


        TextComponent message = new TextComponent("§dMarriage Propopsal by "
                + main.getCosmetics().getPlayerNameColor(Bukkit.getPlayer(sender.getName()))
                + Bukkit.getPlayer(sender.getName()).getDisplayName().replace("~", "") + " §r§dClick to accept");

        message.setClickEvent(new net.md_5.bungee.api.chat.ClickEvent(net.md_5.bungee.api.chat.ClickEvent.Action.RUN_COMMAND, "/marry accept"));
        message.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder("join marriage").create()));
        Bukkit.getPlayer(player).playSound(Bukkit.getPlayer(player).getLocation(), Sound.ENTITY_ARROW_HIT, 30, 20);
        Bukkit.getPlayer(player).spigot().sendMessage(message);
        invites.put(player, sender.getName());
        sender.sendMessage("§dProposed to " + main.getCosmetics().getPlayerNameColor(Bukkit.getPlayer(player))
                + Bukkit.getPlayer(player).getDisplayName().replace("~", "") + "§r§d to the marriage");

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


    public void openGUI(String playerName) {


        Player player = Bukkit.getPlayer(playerName);

        Inventory inventory = Bukkit.createInventory(null, 36, "marriage gui");
        ItemStack[] contents = new ItemStack[27];

        contents = getGenericClanContents(player, contents);

        if (players.containsKey(player.getUniqueId())) {
            contents = getInClanContents(player, contents);

        }

        inventory.setContents(contents);
        player.openInventory(inventory);


    }

    public ItemStack[] getGenericClanContents(CommandSender sender, ItemStack[] contents) {

        List<String> topClans = new LinkedList<>();
        int pos = 1;

        for (MarriageProfile top : top10Clans) {
            String clanName = players.get(top.getOwner()).getClan();
            topClans.add("§r§7#" + pos + " §r§c" + getStringClanName(clanName) + top.getXp() + "xp, " + top.getPlayers().size()
                    + " members, owner: " + Bukkit.getOfflinePlayer(top.getOwner()).getName());
            pos++;
        }


        contents[10] = CustomItems.getNamedItem(Material.BIRCH_SIGN, "§b§lMarriage leaderboard", topClans);



        if (invites.containsKey(sender.getName().toLowerCase(Locale.ROOT))) {
            contents[12] = CustomItems.getNamedItem(Material.PAPER, "§bAccept Invite", "Invite from " + invites.get(sender.getName().toLowerCase(Locale.ROOT)));
        } else {
            contents[12] = CustomItems.getNamedItem(Material.PAPER, "§bAccept Invite", "No invitations");
        }

        return contents;

    }

    public ItemStack[] getInClanContents(Player sender, ItemStack[] contents) {

        String balance = main.getEconomy().getBalanceAccount(getStringClanName(players.get(sender.getUniqueId()).getClan()))+"";
        contents[11] = CustomItems.getNamedItem(main.getCustomItems().getCustomItem("piggybank"), "§6Deposit $10"
                , balance);

        contents[20] = CustomItems.getNamedItem(main.getCustomItems().getCustomItem("piggybank"), "§6Withdraw $10"
                , balance);


        contents[13] = CustomItems.getNamedItem(Material.BARRIER, "§6Leave");
        List<String> topPlayers = new LinkedList<>();
        topPlayers.add("§7" +getStringClanName(players.get(sender.getUniqueId()).getClan()) + " total xp:"
                + clans.get(players.get(sender.getUniqueId()).getClan()).getXp());
        int pos = 1;
        for (PlayerClanProfile topPlayer : getTopPlayers(players.get(sender.getUniqueId()).getClan())) {

            if (!(getServer().getPlayer(topPlayer.getUuid()) == null)) {
                topPlayers.add("§r§f#" + pos + " " + main.getCosmetics().getPlayerNameColor(Bukkit.getPlayer(topPlayer.getUuid())) + topPlayer.getPlayerName() + "§r§f, " + topPlayer.getContributions() + " clan xp " + "§r§a- online");
            } else {
                topPlayers.add("§r§f#" + pos + " " + topPlayer.getPlayerName() + ", " + topPlayer.getContributions() + " marriage xp " + "§r§e- offline");
            }
            pos++;
        }

        contents[14] = CustomItems.getNamedItem(Material.BIRCH_SIGN, "§6Player list", topPlayers);

        contents[15] = CustomItems.getNamedItem(Material.CHEST, "§6marriage vault");

        return contents;
    }


    @EventHandler
    public void propose(PlayerInteractEntityEvent e) {
        if (!(e.getRightClicked() instanceof Player victim)) {
            return;
        }
        if (e.getHand() == EquipmentSlot.OFF_HAND) {
            return;
        }
        if (e.getPlayer().getInventory().getItemInMainHand().getItemMeta() == null) {
            return;
        }


        if (main.getCustomItems().getCustomItem("weddingring").getItemMeta().getDisplayName().equals(e.getPlayer().getInventory().getItemInMainHand().getItemMeta().getDisplayName())
                || main.getCustomItems().getCustomItem("rosegoldweddingring").getItemMeta().getDisplayName().equals(e.getPlayer().getInventory().getItemInMainHand().getItemMeta().getDisplayName())) {

            invitePlayer(e.getPlayer(), victim.getName());
        }
        //  victim.addPassenger(e.getPlayer());//getpassengers//feed people food
    }


    @EventHandler
    public void clickEvent(InventoryClickEvent e) {

        if (e.getClickedInventory() == null) {
            return;
        }

        if (!e.getView().getTitle().equals("marriage gui")) {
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
            case "§6marriage vault":
                Bukkit.dispatchCommand(e.getWhoClicked(), "marry vault");
                break;

            case "§6leave":
                Bukkit.dispatchCommand(e.getWhoClicked(), "marry end");
                e.getWhoClicked().closeInventory();
                break;
            case "§6Deposit $10":
                if (main.getEconomy().getBalance(e.getWhoClicked().getUniqueId()) >= 10) {
                    main.getEconomy().giveAccountMoney(getStringClanName(players.get(e.getWhoClicked().getUniqueId()).getClan()), 10);
                    main.takePlayerMoney(e.getWhoClicked().getName(), 10);
                    openGUI(e.getWhoClicked().getName());
                }

                break;
            case "§6Withdraw $10":
                if (main.getEconomy().getBalanceAccount(getStringClanName(players.get(e.getWhoClicked().getUniqueId()).getClan())) >= 10) {
                    main.getEconomy().takeAccountMoney(getStringClanName(players.get(e.getWhoClicked().getUniqueId()).getClan()), 10);
                    main.givePlayerMoney(e.getWhoClicked().getName(), 10);
                    openGUI(e.getWhoClicked().getName());
                }
                break;
            case "§6Accept Proposal":
                Bukkit.dispatchCommand(e.getWhoClicked(), "marry join");
                e.getWhoClicked().closeInventory();

                break;
        }
        //    e.getWhoClicked().closeInventory();


    }


    @Override
    public boolean onCommand(CommandSender commandSender, Command command, String s, String[] strings) {
        if (!s.equalsIgnoreCase("marry")) {
            return false;
        }
        if (!(strings.length > 0)) {
            openGUI(commandSender.getName());

            return true;
        }
        strings[0] = strings[0].toLowerCase(Locale.ROOT);

        //commands with 1 inputs
        switch (strings[0]) {
            case "accept":

                join(commandSender);
                return true;


            case "leave":
                leave(commandSender);
                return true;

            case "end":
                disband(commandSender);
                return true;


            case "list":
                list(commandSender);

                return true;
            case "vault":
                openVault(commandSender);
                return true;


        }

        if (!(strings.length > 1)) {
            badCommandResponse(commandSender);
            return true;
        }
        strings[1] = strings[1].toLowerCase(Locale.ROOT);
        //commands with 2 inputs

        switch (strings[0]) {

            case "chat":

                chat(commandSender, strings);


                return true;


        }


        badCommandResponse(commandSender);
        return true;
    }

    public void giveClanXp(Player player, double amount, Player victim) {
        if (main.getAccessoryBag().playerHasAccessory(player, CustomItems.CustomItem.clantotem.getItemName())) {
            amount = amount * 2;
        }
        if (!players.containsKey(player.getUniqueId())) {
            return;
        }
        if (!players.containsKey(victim.getUniqueId())) {
            return;
        }
        if (players.get(player.getUniqueId()).getClan().equals(players.get(victim.getUniqueId()).getClan())) {
            player.sendMessage("§6+" + 0 + " marriage experience (member of own marriage)");

            return;
        }
        players.get(player.getUniqueId()).giveContributions(amount);
        player.sendMessage("§6+" + amount + " marriage experience");

        clans.get(players.get(player.getUniqueId()).getClan()).giveXp(amount);

        updateTop(players.get(player.getUniqueId()).getClan());

    }

    public void giveClanXp(Player player, double amount) {
        if (!players.containsKey(player.getUniqueId())) {
            return;
        }
        players.get(player.getUniqueId()).giveContributions(amount);
        player.sendMessage("§6+" + amount + " marriage experience");

        clans.get(players.get(player.getUniqueId()).getClan()).giveXp(amount);

        updateTop(players.get(player.getUniqueId()).getClan());

    }

    public void removeClanTop(MarriageProfile clanProfile) {
        ArrayList<MarriageProfile> delete = new ArrayList<>();
        for (MarriageProfile clanProfile1 : top10Clans) {
            if (clanProfile1.getOwner().equals(clanProfile.getOwner())) {
                delete.add(clanProfile1);
            }
        }
        for (MarriageProfile clanProfile1 : delete) {
            top10Clans.remove(clanProfile1);
        }
    }

    public void updateTop(String clanName) {
        MarriageProfile clanProfile = clans.get(clanName);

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
        commandSender.sendMessage("§d♡ /marry leave");
        commandSender.sendMessage("§d♡ /marry end");
        commandSender.sendMessage("§d♡ /marry accept");
        commandSender.sendMessage("§d♡ /marry chat (message)");
        commandSender.sendMessage("§d♡ /marry vault - shared storage");
    }


    public void save() {

        for (Map.Entry<String, MarriageProfile> entry : clans.entrySet()) {

            main.getConfig().set("marriages." + entry.getKey(), entry.getValue().toString());

        }
        for (Map.Entry<UUID, PlayerClanProfile> entry : players.entrySet()) {
            main.getConfig().set("marriagesPlayers." + entry.getKey(), entry.getValue().toString());
        }

        for (Map.Entry<String, Inventory> entry : vaults.entrySet()) {
            main.getConfig().set("marriagesVaults." + entry.getKey(), entry.getValue().getContents());
        }


        for (MarriageProfile clanProfile : top10Clans) {
            main.getConfig().set("top10marriages." + players.get(clanProfile.getOwner()).getClan(), clanProfile.getXp());
        }

        main.saveConfig();


    }


    public void restore() {


        if (main.getConfig().contains("marriages")) {
            main.getConfig().getConfigurationSection("marriages").getKeys(false).forEach(key -> {

                LinkedList<String> players = new LinkedList<String>(Arrays.asList(main.getConfig().get("marriages." + key).toString().split(" ")[2].split("\\s*,\\s*")));
                int xp = Integer.parseInt((main.getConfig().get("marriages." + key).toString().split(" ")[3]));

                clans.put(key, new MarriageProfile(key, UUID.fromString(main.getConfig().get("marriages." + key).toString().split(" ")[1])
                        , players, xp));
            });


            main.getConfig().getConfigurationSection("marriagesPlayers").getKeys(false).forEach(key -> {

                players.put(UUID.fromString(key), new PlayerClanProfile(UUID.fromString(key)
                        , main.getConfig().get("marriagesPlayers." + key).toString().split(" ")[1]
                        , main.getConfig().get("marriagesPlayers." + key).toString().split(" ")[2]
                        , Double.parseDouble(main.getConfig().get("marriagesPlayers." + key).toString().split(" ")[3])));

            });
            main.getConfig().getConfigurationSection("marriagesVaults").getKeys(false).forEach(key -> {
                @SuppressWarnings("unckeced")
                ItemStack[] content = ((List<ItemStack>) main.getConfig().get("marriagesVaults." + key)).toArray(new ItemStack[0]);
                Inventory inventory = Bukkit.createInventory(null, content.length);
                inventory.setContents(content);
                vaults.put(key, inventory);
            });


        }

        if (main.getConfig().contains("top10marriages")) {
            main.getConfig().getConfigurationSection("top10marriages").getKeys(false).forEach(key -> {


                top10Clans.add(clans.get(key));
            });
        }

        main.getConfig().set("marriages", null);
        main.getConfig().set("marriagesPlayers", null);
        main.getConfig().set("marriagesVaults", null);
        main.getConfig().set("top10marriages", null);
    }

}

package me.injata.arneo.duels;



import me.injata.arneo.Main;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

import static org.bukkit.Bukkit.getServer;


//when someone accepts, they are teleported to the arena. when all intended people accept, the duel starts.
//if 30 seconds pass, everyone is teleported back and their inventories restored.


//remember all the possible exploits: prevent dropping items and commands
//elo system?

//remember to make this compatible with n players so it can be plugged into with the clanHandler and have a clan war (two sides) and clan ffa (one clan free for all)


//all duels start at $0 but the host can put a wager on it until the duel starts and anyone else watching can also while watching. the winner of the duel gets the whole pot.

//for clan wars either the top contributer or owner may accept or start a duel.
//if not in a clan, the default is a 1 vs all members of the clan you fight

//the functionality of clan vs clan or clan ffa will be using a clanhandler based friendlyfire toggle. clans.enableFriendlyfire(); and then from combattag, setCancelled(true) when main.getClanhander().isFriendlyFire();
//the winners vs loosers can be then based on getting the list of players from the clan

//player leaves clan: cancel the duel

//also clan war will automatically use the clan banner functionality.

//boss bar that shows total health of the enemy team

//later will add compatabillity with tournaments. this is not clans, this is everyone on the server can join from chat link

//smuggling items in by clicking it while in inventory?

//account for players leaving the game smuggling items out?

//prevent kill money, killstreaks, bounties

// (later the betters can also win back by gambling this way, betting on the winner. 10% of the profits go to the winner and the rest go to the respective betters. betters only gain if the losers was bet anythingthere will not be any. this could also be partly determined by elo?)
public class DuelHandler implements Listener, CommandExecutor {


    private HashMap<UUID, DuelRequest> requests;


    private HashMap<UUID, EloProfile> elo;

    private HashMap<String, ArrayList<EloKitProfile>> top10s;


    public static enum DuelType {

        ClanWar(),//creates a duel with two teams of equal size (all online members of the smaller clan, top members matching playercount in the vs clan)
        ClanFFA(),//creates a duel with all currently online members of your own clan that accept
        Normal();//creates a duel between two players
    }


    private Main main;
    private HashMap<String, ItemStack[]> kits;

    public DuelHandler(Main main) {
        top10s = new HashMap<>();
        this.main = main;
        kits = new HashMap<>();
        requests = new HashMap<>();

        elo = new HashMap<>();
    }


    public void iterateElo(UUID loser, UUID winner, String kit) {
        int loserElo = elo.get(loser).getEloKit(kit);
        int winnerElo = elo.get(winner).getEloKit(kit);

        int diff = 0;



        if (loserElo > winnerElo) {
            diff = (int) Math.min(16 + 0.04 * (loserElo - winnerElo), 30);


        } else if (winnerElo > loserElo) {
            diff = (int) Math.max(16.0 - 0.04 * (winnerElo - loserElo), 2);


        } else {
            diff = 16;

        }
        TextComponent message = new TextComponent("§c§l" + kit + " Rating: §r§a" + Bukkit.getPlayer(winner).getName() + " +" + diff
                + " (" + (winnerElo + diff) + ")§c " + Bukkit.getPlayer(loser).getName() + " -" + diff + " (" + (loserElo - diff) + ")");

        // message.setClickEvent(new net.md_5.bungee.api.chat.ClickEvent(net.md_5.bungee.api.chat.ClickEvent.Action.RUN_COMMAND, "/duel accept"));
        message.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder("details").create()));

        Bukkit.getPlayer(winner).spigot().sendMessage(message);
        Bukkit.getPlayer(loser).spigot().sendMessage(message);
        loserElo = loserElo - diff;
        winnerElo = winnerElo + diff;


        elo.get(loser).setEloKit(kit, loserElo);
        elo.get(winner).setEloKit(kit, winnerElo);
        addLeaderboardTime(kit, loser);
        addLeaderboardTime(kit, winner);
        editLeaderboard();
    }


    private void editLeaderboard() {


        int j = 0;
        for (String string : top10s.keySet()) {

            if (getPageFromKit(string) != -1) {
                if (!main.getHolograms().hologramExists("duels_"+ string)) {
                    j++;
                    main.getHolograms().createHologram("duels_"+string, "world_old",-109-j*4, 72, 128, 180, 0);
                }
                StringBuilder text = new StringBuilder("§c§l" + string + " leaderboard");
                for (int i = 0; i < top10s.get(string).size(); i++) {
                    text.append("\n").append("§r§a#").append(i + 1).append(" ").append(Bukkit.getOfflinePlayer(top10s.get(string).get(i).getUuid()).getName()).append(", §r§5").append(top10s.get(string).get(i).getElo());



                }
                main.getHolograms().setHologramText("duels_" +string, text.toString());
            }
        }
    }

    public int getPageFromKit(String kit) {
        switch (kit) {
            case "rod":
                return 0;
            case "combo":
                return 1;
            case "archer":
                return 2;
            case "simple":
                return 3;
            default:
                return -1;
        }
    }




    public void addLeaderboardTime(String kit, UUID uuid) {
        if (!top10s.containsKey(kit)) {
            top10s.put(kit, new ArrayList<>());
        }

        ArrayList<EloKitProfile> removal = new ArrayList<>();
        for (EloKitProfile eloKitProfile : top10s.get(kit)) {
            if (eloKitProfile.getUuid().equals(uuid)) {
                removal.add(eloKitProfile);
            }
        }

        for (EloKitProfile remove : removal) {
            top10s.get(kit).remove(remove);
        }


        if (top10s.get(kit).size() < 11) {
            top10s.get(kit).add(elo.get(uuid).getEloKitProfile(kit));
        } else if (top10s.get(kit).get(top10s.get(kit).size() - 1).getElo() < elo.get(uuid).getEloKit(kit)) {
            top10s.get(kit).add(elo.get(uuid).getEloKitProfile(kit));
        }

        ArrayList<EloKitProfile> kits = top10s.get(kit);
        Collections.sort(kits);

        if (kits.size() > 10) {
            kits.remove(10);
        }
        top10s.put(kit, kits);


    }


    public void createkit(String playerName, String kitname) {
        Player player = Bukkit.getPlayer(playerName);

        kits.put(kitname, player.getInventory().getContents());

    }

    private boolean duelOngoing = false;

    private DuelEvent duelEvent = null;

    public boolean isDuelHappening() {
        return duelOngoing;
    }

    public ArrayList<Location> getNormalLocations(DuelRequest request) {

        World world = Bukkit.getPlayer(request.getHost()).getWorld();
        ArrayList<Location> locations = new ArrayList<>();
        locations.add(new Location(world, -82, 65, 144));
        locations.add(new Location(world, -153, 65, 144));
        for (int i = 0; i < request.getMembers().size() - 2; i++) {
            locations.add(new Location(world, -153, 65, 144));
        }
        return locations;
    }

    public void removeRequest(DuelRequest duelRequest) {
        for (UUID uuid : duelRequest.getMembers()) {
            requests.remove(uuid);

        }

    }

    public void startDuel(DuelRequest duelRequest) {

        boolean cancel = false;
        if (duelRequest.getDuelType().equals(DuelType.Normal)) {
            ArrayList<Location> locations = getNormalLocations(duelRequest);

            for (UUID uuid : duelRequest.getMembers()) {
                if (getServer().getPlayer(uuid) == null) {
                    cancel = true;
                }
            }

            for (UUID uuid : duelRequest.getMembers()) {
                requests.remove(uuid);
                if (!cancel) {
                    Bukkit.getPlayer(uuid).closeInventory();
                    Bukkit.getPlayer(uuid).teleport(locations.get(0));


                }
                locations.remove(0);
            }


        } else if (duelRequest.getDuelType().equals(DuelType.ClanWar)) {
            //
        }
        if (cancel) {
            Bukkit.broadcastMessage("§4§lDuel cancelled: §r§cplayer disonnected");
            return;
        }
        duelEvent = duelRequest.getEvent();
        duelOngoing = true;

        for (UUID uuid : duelEvent.getPlayers()) {
            Bukkit.getPlayer(uuid).playSound(Bukkit.getPlayer(uuid).getLocation(), Sound.BLOCK_NOTE_BLOCK_CHIME, 30, 1);
            Bukkit.getPlayer(uuid).getInventory().setContents(kits.get(duelEvent.getKit()));
            main.getCosmetics().hats(Bukkit.getPlayer(uuid));
            main.modifiers(Bukkit.getPlayer(uuid));
            Bukkit.getPlayer(uuid).setHealth(Bukkit.getPlayer(uuid).getMaxHealth());
        }


    }

    @EventHandler
    public void playerLeave(PlayerQuitEvent e) {
        if (duelOngoing) {
            if (duelEvent.playerIsIn(e.getPlayer().getUniqueId())) {
                duelEvent.kickPlayer(e.getPlayer().getUniqueId());
                if (duelEvent.isOver()) {
                    duelOngoing = false;
                    duelEvent.finish(main);
                    System.out.println("ended");
                }
            }
        }
    }

    @EventHandler
    public void preCommand(PlayerCommandPreprocessEvent e) {


        if (!duelOngoing) {
            return;
        }

        if (!duelEvent.playerIsIn(e.getPlayer().getUniqueId())) {
            return;
        }

        if (duelEvent.playerIsIn(e.getPlayer().getUniqueId())) {
            if (!e.getPlayer().isOp()) {
                e.setCancelled(true);
            }

            e.getPlayer().sendMessage("§cyou can't use commands while in a duel");
        }

    }

    @EventHandler
    public void deathEvent(PlayerDeathEvent e) {


        if (!duelOngoing) {
            return;
        }
        if (!duelEvent.playerIsIn(e.getEntity().getUniqueId())) {
            return;
        }
        System.out.println("ended?");


        new BukkitRunnable() {

            @Override
            public void run() {
                e.getEntity().getPlayer().spigot().respawn();
                e.getEntity().getPlayer().teleport(new Location(e.getEntity().getPlayer().getWorld(), -119, 71, 125));
                duelEvent.kickPlayer(e.getEntity().getUniqueId());
                if (duelEvent.isOver()) {
                    duelOngoing = false;
                    duelEvent.finish(main);


                }

            }
        }.runTaskLater(main, (2));

    }

    @EventHandler
    public void join(PlayerJoinEvent e) {
        if (!elo.containsKey(e.getPlayer().getUniqueId())) {
            elo.put(e.getPlayer().getUniqueId(), new EloProfile(e.getPlayer().getUniqueId()));
        }
        editLeaderboard();
    }

    public boolean isPlayerInDuel(UUID player) {

        if (duelOngoing) {
            if (duelEvent.playerIsIn(player)) {
                return true;
            }
        }

        return false;
    }

    private static final String IS_INT_REGEX = "^-?\\d+$";


    public DuelEvent getDuelEvent() {
        return duelEvent;
    }

    public ItemStack applyLeaderboard(ItemStack item, String kit, Player player) {
        ItemMeta itemMeta = item.getItemMeta();
        List<String> lore = new LinkedList<>();
        int eloNum = 0;
        if (elo.get(player.getUniqueId()).hasCompleted(kit)) {
            eloNum = elo.get(player.getUniqueId()).getEloKit(kit);
            lore.add("§r§5your rating: " + eloNum);
        } else {
            lore.add("§r§5your rating: N/A");
        }

        int pos = 0;
        if (top10s.containsKey(kit)) {
            for (EloKitProfile eloKitProfile : top10s.get(kit)) {
                pos++;
                lore.add("§r§a#" + pos + " " + Bukkit.getOfflinePlayer(eloKitProfile.getUuid()).getName() + ", §r§5" + eloKitProfile.getElo());
            }
        } else {
            lore.add("§r§aNo leaderboard yet");
        }
        itemMeta.setLore(lore);
        item.setItemMeta(itemMeta);
        return item;
    }

    public ItemStack getNamedItem(Material material, String name) {
        ItemStack itemStack = new ItemStack(material);
        ItemMeta meta = itemStack.getItemMeta();
        meta.setDisplayName(name);

        itemStack.setItemMeta(meta);
        return itemStack;
    }

    public void openDuelMenu(Player player, String duler) {
        Inventory inventory = Bukkit.createInventory(null, 27, "§6Duel " + duler);

        ItemStack[] contents = new ItemStack[27];
        contents[10] = applyLeaderboard(getNamedItem(Material.FISHING_ROD, "§6Rod kit"), "rod", player);
        contents[12] = applyLeaderboard(getNamedItem(Material.GOLDEN_APPLE, "§5Combo kit"), "combo", player);
        contents[14] = applyLeaderboard(getNamedItem(Material.BOW, "§aArcher kit"), "archer", player);
        contents[16] = applyLeaderboard(getNamedItem(Material.WOODEN_SWORD, "§5Simple kit"), "simple", player);

        inventory.setContents(contents);
        player.openInventory(inventory);
    }


    @EventHandler
    public void duelGui(InventoryClickEvent e) {
        if (e.getClickedInventory() == null) {
            return;
        }

        if (!e.getView().getTitle().contains("§6Duel ")) {
            return;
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
        System.out.println("duelCancel");
        e.setCancelled(true);

        switch (e.getCurrentItem().getItemMeta().getDisplayName()) {
            case "§6Rod kit":
                Bukkit.dispatchCommand(e.getWhoClicked(), "duel " + e.getView().getTitle().replace("§6Duel ", "") + " rod");
                break;
            case "§5Combo kit":
                Bukkit.dispatchCommand(e.getWhoClicked(), "duel " + e.getView().getTitle().replace("§6Duel ", "") + " combo");
                break;
            case "§aArcher kit":
                Bukkit.dispatchCommand(e.getWhoClicked(), "duel " + e.getView().getTitle().replace("§6Duel ", "") + " archer");
                break;
            case "§5Simple kit":
                Bukkit.dispatchCommand(e.getWhoClicked(), "duel " + e.getView().getTitle().replace("§6Duel ", "") + " simple");
                break;
        }
    }


    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!main.isSafe(Bukkit.getPlayer(sender.getName()))) {
            sender.sendMessage("§cmust be in a safezone to duel someone");
            return true;
        }


        if (command.getName().equalsIgnoreCase("duel")) {
            if (args.length == 0) {
                return false;
            }

            if ((args.length == 1)) {
                if (args[0].equals("accept")) {
                    if (!requests.containsKey(Bukkit.getPlayer(sender.getName()).getUniqueId())) {
                        sender.sendMessage("§6no duel request");
                        return true;
                    }

                    if (isDuelHappening()) {
                        sender.sendMessage("§6duel already occuring");
                        return true;
                    }
                    requests.get(Bukkit.getPlayer(sender.getName()).getUniqueId()).accept(Bukkit.getPlayer(sender.getName()).getUniqueId());
                    Bukkit.getPlayer(requests.get(Bukkit.getPlayer(sender.getName()).getUniqueId()).getHost()).sendMessage("§6accepted duel");
                    sender.sendMessage("§6accepted duel");

                    return true;
                } else {

                    if ((getServer().getPlayer(args[0]) == null)) {
                        sender.sendMessage("§6player is offline");
                        return true;
                    }

                    if (sender.getName().equalsIgnoreCase(args[0])) {
                        sender.sendMessage("§6cant duel yourself");
                        return true;
                    }

                    openDuelMenu(Bukkit.getPlayer(sender.getName()), args[0]);

                }

                return false;
            }

            if (args[0].equals("bet")) {
                //bet amount player
                if (args.length < 3) {
                    return false;
                }
                if ((getServer().getPlayer(args[2]) == null)) {
                    sender.sendMessage("§6player is offline");
                    return true;
                }


                if (!(args[1].matches(IS_INT_REGEX))) {
                    sender.sendMessage("§6not an integer");
                    return true;
                }
                if (!(main.getEconomy().getBalance(sender.getName()) > Integer.parseInt(args[1]))) {
                    sender.sendMessage("§6you dont have enough money");
                    return true;
                }
                if (!duelOngoing) {

                    if (!requests.containsKey(Bukkit.getPlayer(args[2]).getUniqueId())) {
                        sender.sendMessage("§6player is not going to participate in any duel");
                        return true;
                    }
                    main.takePlayerMoney(sender.getName(), Integer.parseInt(args[1]));
                    requests.get(Bukkit.getPlayer(args[2]).getUniqueId()).addPrize(Integer.parseInt(args[1]));
                    Bukkit.broadcastMessage("§6" + sender.getName() + " +$" + args[1] + " to reward. total: " + requests.get(Bukkit.getPlayer(args[2]).getUniqueId()).getPrizePool());

                } else {
                    duelEvent.addPrize(Integer.parseInt(args[1]));
                    main.takePlayerMoney(sender.getName(), Integer.parseInt(args[1]));
                    Bukkit.broadcastMessage("§6" + sender.getName() + " +$" + args[1] + " to reward. total: " + duelEvent.getPrizePool());

                }

                return true;

            }


            if (args.length == 2) {
                if ((getServer().getPlayer(args[0]) == null)) {
                    sender.sendMessage("§6player is offline");
                    return true;
                }

                if (sender.getName().equalsIgnoreCase(args[0])) {
                    sender.sendMessage("§6cant duel yourself");
                    return true;
                }

                if (!(kits.containsKey(args[1]))) {
                    sender.sendMessage("§6kit doesnt exist");
                    return true;
                }

                if ((requests.containsKey(Bukkit.getPlayer(args[0]).getUniqueId()))) {
                    sender.sendMessage("§6player already has an outgoing invite.");
                    return true;
                }
                if (isDuelHappening()) {
                    sender.sendMessage("§6duel already occuring");
                    return true;
                }


                //chat component for invite
                TextComponent message = new TextComponent("§c§lDuel: §r§6" + sender.getName() + " invited you to a " + args[1] + " duel. Click to accept");
                message.setClickEvent(new net.md_5.bungee.api.chat.ClickEvent(net.md_5.bungee.api.chat.ClickEvent.Action.RUN_COMMAND, "/duel accept"));
                message.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder("accept duel").create()));
                Bukkit.getPlayer(args[0]).playSound(Bukkit.getPlayer(args[0]).getLocation(), Sound.BLOCK_NOTE_BLOCK_CHIME, 30, 20);
                Bukkit.getPlayer(args[0]).spigot().sendMessage(message);


                Bukkit.getPlayer(sender.getName()).sendMessage("§6invited player " + args[0] + " to a " + args[1] + " duel. will start in 10 seconds");
                DuelRequest duelRequest = new DuelRequest(Bukkit.getPlayer(sender.getName()).getUniqueId(), Bukkit.getPlayer(args[0]).getUniqueId(), args[1], this);
                requests.put(Bukkit.getPlayer(sender.getName()).getUniqueId(), duelRequest);
                requests.put(Bukkit.getPlayer(args[0]).getUniqueId(), duelRequest);


                new BukkitRunnable() {

                    int seconds = 0;

                    @Override
                    public void run() {
                        if (getServer().getPlayer(args[0]) == null || getServer().getPlayer(sender.getName()) == null) {
                            Bukkit.getPlayer(args[0]).sendMessage("§6request cancelled");
                            Bukkit.getPlayer(sender.getName()).sendMessage("§6request cancelled");
                            removeRequest(duelRequest);
                            cancel();
                            return;
                        }

                        if (main.isInCombat(getServer().getPlayer(args[0])) || main.isInCombat(getServer().getPlayer(sender.getName()))) {
                            Bukkit.getPlayer(args[0]).sendMessage("§6request cancelled");
                            Bukkit.getPlayer(sender.getName()).sendMessage("§6request cancelled");
                            removeRequest(duelRequest);
                            cancel();
                            return;
                        }
                        seconds++;

                        if (seconds >= 5) {
                            if (requests.get(Bukkit.getPlayer(sender.getName()).getUniqueId()).hasEveryoneAccepted()) {
                                Bukkit.getPlayer(args[0]).playSound(Bukkit.getPlayer(args[0]).getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 30, 5);
                                Bukkit.getPlayer(sender.getName()).playSound(Bukkit.getPlayer(sender.getName()).getLocation(), Sound.BLOCK_NOTE_BLOCK_FLUTE, 30, 5);

                                Bukkit.getPlayer(args[0]).sendTitle("§6" + (10 - seconds), "");
                                Bukkit.getPlayer(sender.getName()).sendTitle("§6" + (10 - seconds), "");


                            }
                            Bukkit.getPlayer(args[0]).sendMessage("§6" + (10 - seconds));
                            Bukkit.getPlayer(sender.getName()).sendMessage("§6" + (10 - seconds));

                        }
                        if (seconds >= 10) {
                            if (requests.get(Bukkit.getPlayer(sender.getName()).getUniqueId()).hasEveryoneAccepted()) {
                                startDuel(requests.get(Bukkit.getPlayer(sender.getName()).getUniqueId()));
                                Bukkit.broadcastMessage("§6" + sender.getName() + " is going to duel " + args[0]);
                                cancel();
                                return;


                            } else {
                                if (requests.containsKey(Bukkit.getPlayer(sender.getName()).getUniqueId())) {
                                    if (requests.get(Bukkit.getPlayer(sender.getName()).getUniqueId()).equals(duelRequest)) {
                                        Bukkit.getPlayer(sender.getName()).sendMessage("§6request expired");

                                    }
                                }
                                if (requests.containsKey(Bukkit.getPlayer(args[0]).getUniqueId())) {
                                    if (requests.get(Bukkit.getPlayer(args[0]).getUniqueId()).equals(duelRequest)) {
                                        Bukkit.getPlayer(args[0]).sendMessage("§6request expired");

                                    }
                                }
                                removeRequest(duelRequest);
                                cancel();
                                return;
                            }

                        }


                    }
                }.runTaskTimer(main, 0, 20);
                return true;
            } else if (args.length > 3) {
                //code for clan wars


            } else {

                sender.sendMessage("§6invalid format. /duel (duel type) (kit name) (player...)");
                return true;
            }

        } else if (command.getName().equalsIgnoreCase("duels")) {
            if (!sender.isOp()) {
                return false;
            }

            if (!(args.length > 0)) {
                return false;
            }

            switch (args[0]) {
                case ("savekit"):
                    if (!(args.length > 1)) {
                        return false;
                    }
                    createkit(sender.getName(), args[1]);
                    return true;


                case ("kits"):
                    sender.sendMessage("--------------------------");
                    sender.sendMessage("kits:");
                    for (String kitname : kits.keySet()) {
                        sender.sendMessage(kitname);
                    }
                    sender.sendMessage("--------------------------");


                    return true;
                case ("delkit"):
                    if (!(args.length > 1)) {
                        return false;
                    }

                    if (!kits.containsKey(args[1])) {
                        sender.sendMessage("kit doesnt exist");
                        return true;
                    }
                    kits.remove(args[1]);


                    return true;
                case ("loadkit"):
                    if (!(args.length > 1)) {
                        return false;
                    }

                    if (!kits.containsKey(args[1])) {
                        sender.sendMessage("kit doesnt exist");
                        return true;
                    }

                    Bukkit.getPlayer(sender.getName()).getInventory().setContents(kits.get(args[1]));


                    return true;
            }

            return true;


        }

        return false;
    }


    public void save() {

        for (Map.Entry<String, ItemStack[]> entry : kits.entrySet()) {
            main.getConfig().set("kits." + entry.getKey(), entry.getValue());
        }

        for (Map.Entry<UUID, EloProfile> entry : elo.entrySet()) {
            main.getConfig().set("elo." + entry.getKey(), entry.getValue().toString());
        }
        for (Map.Entry<String, ArrayList<EloKitProfile>> leaderboardEntry : top10s.entrySet()) {

            for (int i = 0; i < leaderboardEntry.getValue().size(); i++) {
                main.getConfig().set("ratingtop_" + leaderboardEntry.getKey() + "." + i, leaderboardEntry.getValue().get(i).toString());

            }
        }

        main.saveConfig();


    }

    public void restore() {

        if (main.getConfig().contains("kits")) {


            main.getConfig().getConfigurationSection("kits").getKeys(false).forEach(key -> {


                kits.put(key, ((List<ItemStack>) main.getConfig().get("kits." + key)).toArray(new ItemStack[0]));
            });

            main.getConfig().set("kits", null);
        }
        if (main.getConfig().contains("elo")) {


            main.getConfig().getConfigurationSection("elo").getKeys(false).forEach(key -> {
                EloProfile eloProfile = new EloProfile(UUID.fromString(key));
                String[] data = ((main.getConfig().get("elo." + key)).toString().split(" "));


                for (String datum : data) {
                    if (data.length >1) {
                        eloProfile.setEloKit(datum.split(":")[0], Integer.parseInt(datum.split(":")[1]));
                    }
                }

                elo.put(UUID.fromString(key), eloProfile);
            });


            main.getConfig().set("elo", null);

        }


        for (String kitVal : kits.keySet()) {
            String kit = "ratingtop_" + kitVal;
            if (main.getConfig().contains(kit)) {
                ArrayList<EloKitProfile> profiles = new ArrayList<>();


                main.getConfig().getConfigurationSection(kit).getKeys(false).forEach(key -> {
                    EloKitProfile eloProfile = new EloKitProfile(UUID.fromString(main.getConfig().get(kit + "." + key).toString().split(" ")[0]));
                    eloProfile.setElo(Integer.parseInt(main.getConfig().get(kit + "." + key).toString().split(" ")[1]));

                    profiles.add(eloProfile);
                });

                top10s.put(kitVal, profiles);


            }
            main.getConfig().set(kit, null);
        }


    }
}

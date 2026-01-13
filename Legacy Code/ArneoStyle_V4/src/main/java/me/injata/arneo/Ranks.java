package me.injata.arneo;


import com.destroystokyo.paper.profile.ProfileProperty;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.checkerframework.checker.units.qual.A;

import java.util.*;

import static org.bukkit.Bukkit.*;

public class Ranks implements Listener, CommandExecutor {

    private HashMap<UUID, Boolean> fakeLeavers;
    private HashMap<UUID, Boolean> anonymous;
    private HashMap<UUID, Boolean> overrideHide;
    private HashMap<UUID, Boolean> hiders;

    public static String getJoinMessage(String player) {


        return "§a+ §7" + player;
    }
    public static String getLeaveMessage(String player) {

        return "§c- §7" + player;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onJoin(PlayerJoinEvent e) {
       // e.getPlayer().setDisplayName("test");

        if (fakeLeavers.getOrDefault(e.getPlayer().getUniqueId(), false)) {
            fakeLeavers.put(e.getPlayer().getUniqueId(),false);
            e.getPlayer().performCommand("anonymous");
         //   Bukkit.getOnlinePlayers().forEach(online -> online.hidePlayer(e.getPlayer()));
        }
        for (UUID uuid: fakeLeavers.keySet()) {
            if (Bukkit.getPlayer(uuid) !=null) {
                if (fakeLeavers.getOrDefault(uuid,false)) {
                    e.getPlayer().hidePlayer(Bukkit.getPlayer(uuid));
                }

            }
        }

    }

    Map <UUID,String> listNames = new HashMap<>();

    public boolean isFakeLeaver(UUID uuid) {
        return fakeLeavers.getOrDefault(uuid, false);
    }
    public boolean isAnonymous(UUID uuid) {
        return anonymous.getOrDefault(uuid, false);
    }


    public void fakeLeave(Player player) {
        UUID uuid = Bukkit.getPlayer(player.getName()).getUniqueId();
        if (!fakeLeavers.getOrDefault(uuid,false)) {
            Bukkit.dispatchCommand(main.getServer().getConsoleSender(), "vanish " + player.getName());
            if (!anonymous.getOrDefault(uuid,false)) {
                player.performCommand("anonymous");
            }
            Bukkit.dispatchCommand(main.getServer().getConsoleSender(), "gamemode 3 " + player.getName());
            Bukkit.getOnlinePlayers().forEach(online -> online.hidePlayer(player));
            listNames.put(uuid,player.getPlayerListName());
            player.setPlayerListName(null);
            Bukkit.broadcastMessage(getLeaveMessage(player.getDisplayName()));
            Bukkit.getOnlinePlayers().forEach(online -> {
                    if (users.getOrDefault(online.getUniqueId(),Rank.normal).canFakeLeave()) {
                        online.sendMessage("§c^ (Fake Leave)");
            }}

                    );


        }
        fakeLeavers.put(Bukkit.getPlayer(player.getName()).getUniqueId(), true);

        player.sendMessage("§bnow hidden");

    }

    public void fakeJoin(Player player) {
        UUID uuid = Bukkit.getPlayer(player.getName()).getUniqueId();
        if (fakeLeavers.getOrDefault(uuid,false)) {
            Bukkit.dispatchCommand(main.getServer().getConsoleSender(), "vanish " + player.getName());
            Bukkit.getOnlinePlayers().forEach(online -> online.showPlayer(player));

            if (!anonymous.getOrDefault(uuid,false)) {
                player.performCommand("anonymous");
            }


            player.setPlayerListName(listNames.get(uuid));
            Bukkit.dispatchCommand(main.getServer().getConsoleSender(), "gamemode 2 " + player.getName());
            Bukkit.broadcastMessage(getJoinMessage(player.getDisplayName()));
            Bukkit.getOnlinePlayers().forEach(online -> {
                if (users.getOrDefault(online.getUniqueId(),Rank.normal).canFakeLeave()) {
                    online.sendMessage("§c^ (Fake join)");
                }
            });
        }
        fakeLeavers.put(Bukkit.getPlayer(player.getName()).getUniqueId(), false);


        player.sendMessage("§cnow visible");

    }

    private Map<UUID,Rank> fakeranks = new HashMap<>();

    public Rank getFakerank(UUID uuid) {

        return fakeranks.getOrDefault(uuid,null);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        UUID uuid = Bukkit.getPlayer(sender.getName()).getUniqueId();
        String commandS = command.getName().toLowerCase();
        switch (commandS) {
            case "hiderank","hr" -> {
                hiders.put(Bukkit.getPlayer(sender.getName()).getUniqueId(), !hiders.getOrDefault(Bukkit.getPlayer(sender.getName()).getUniqueId(), false));
                if (hiders.get(Bukkit.getPlayer(sender.getName()).getUniqueId())) {
                    sender.sendMessage("§bRank hidden");
                } else {
                    sender.sendMessage("§bRank revealed");
                }
                return true;
            }

            case "fakeleave" -> {
                if(users.get(uuid).canFakeLeave()) {
                    if (fakeLeavers.getOrDefault(uuid,false)) {
                        fakeJoin(Bukkit.getPlayer(sender.getName()));
                    } else {
                        fakeLeave(Bukkit.getPlayer(sender.getName()));
                    }
                    return true;
                } else {
                    return false;
                }
            }
            case "fakejoin" -> {
                if(users.get(uuid).canFakeLeave()) {
                    fakeJoin(Bukkit.getPlayer(sender.getName()));
                    return true;
                } else {
                    return false;
                }
            }

            case "anonymous" ,"a"-> {

                if(users.get(uuid).canAnonymous()) {
                    anonymous.put(uuid, !anonymous.getOrDefault(Bukkit.getPlayer(sender.getName()).getUniqueId(),false));
                    if (anonymous.get(uuid)) {
                        sender.sendMessage("§bname hidden in chat");



                        overrideHide.put(uuid, false);


                    } else {

                        if (overrideHide.containsKey(uuid)) {
                            overrideHide.remove(uuid);

                        }
                        sender.sendMessage("§bname revealed in chat");


                    }
                    return true;
                } else {
                    return false;
                }
            }
            case "fakerank" -> {

                if (sender.isOp() || getPlayerRank(uuid).canFakeRank()) {
                    Rank rank = Rank.valueOf(args[0].toLowerCase());
                    fakeranks.put(uuid,rank);
                    sender.sendMessage("§byou now have fake rank " + rank.getDisplay());
                }

            }
             case "setrank" -> {


                 if (!(sender.isOp() || getPlayerRank(Bukkit.getPlayer(sender.getName()).getUniqueId()).getAdminPower() > 1)) {
                     return false;
                 }


                 if (!(args.length > 1)) {
                     return false;


                 }

                 if ( !sender.isOp() && getPlayerRank(Bukkit.getOfflinePlayer(args[0]).getUniqueId()).getAdminPower() <= getPlayerRank(Bukkit.getPlayer(sender.getName()).getUniqueId()).getAdminPower() ) {
                     sender.sendMessage("§byou cant set anyone to that rank.");
                     return true;
                 }


                 Rank rank = Rank.valueOf(args[1]);

                 if (!sender.isOp() && rank.isAdmin()) {
                     sender.sendMessage("§byou cant set anyone to that rank.");
                     return true;
                 }
                 setUserRank(Bukkit.getOfflinePlayer(args[0]).getUniqueId(), rank);

                 sender.sendMessage("§bset their rank to " + rank.getDisplay().replace("]", "").replace("[", ""));
                 return true;
             }
        }

        return false;
    }


    public boolean isFakeLeft(UUID uuid) {
        return fakeLeavers.getOrDefault(uuid,false);
    }

    public boolean isRankHiden(UUID uuid) {
        if (overrideHide.containsKey(uuid)) {
            return false;
        }
        return hiders.getOrDefault(uuid, false);
    }

    interface RankProperty {//todo: gold bonuses, xp bonuses
        String getDisplay();
        public double getXpBonus();
        public double getGoldBonus();
        public boolean isAdmin();
        public default boolean canFakeRank() {return false;}
        public default boolean canFakeLeave() {
            return false;
        }
        public int getAdminPower();
        public boolean canColorChat();
        public default boolean canAnonymous() {
            return false;
        };
        public ArrayList<String> getEquivalentRanks();
    }

    public enum Rank implements RankProperty {
        vip {
            public String getDisplay() {
                return "§6[§aVIP§6]";
            }
            public String toString() {
                return "vip";
            }
            public double getXpBonus() {
                return 1;
            }
            public double getGoldBonus() {
                return 1;
            }
            public boolean isAdmin() {
                return false;
            }
            public int getAdminPower() {
                return 0;
            }
            public boolean canColorChat() {
                return true;
            }

            public ArrayList<String> getEquivalentRanks() {
                ArrayList<String> list = new ArrayList<>();
                list.add("normal");
                return list;
            }
        },
        og {
            public String getDisplay() {
                return "§6[§7OG§6]";
            }
            public String toString() {
                return "og";
            }
            public double getXpBonus() {
                return 1;
            }
            public double getGoldBonus() {
                return 1;
            }
            public boolean isAdmin() {
                return false;
            }
            public int getAdminPower() {
                return 0;
            }
            public boolean canColorChat() {
                return true;
            }

            public ArrayList<String> getEquivalentRanks() {
                ArrayList<String> list = new ArrayList<>();
                list.add("normal");
                list.add("vip");
                return list;
            }
        },
        helper {
            public String getDisplay() {
                return "§e[Helper]";
            }
            public String toString() {
                return "helper";
            }
            public double getXpBonus() {
                return 1;
            }
            public double getGoldBonus() {
                return 1;
            }
            public boolean isAdmin() {
                return false;
            }
            public int getAdminPower() {
                return 0;
            }
            public boolean canColorChat() {
                return true;
            }
            public ArrayList<String> getEquivalentRanks() {
                ArrayList<String> list = new ArrayList<>();
                list.add("normal");
                list.add("vip");
                return list;
            }
        },
        mod {
           public String getDisplay() {
               return "§2[Mod]";
           }
            public String toString() {
                return "mod";
            }
            public double getXpBonus() {
                return 1;
            }
            public double getGoldBonus() {
                return 1;
            }
            public boolean isAdmin() {
                return true;
            }
            public boolean canFakeLeave() {
                return true;
            }
            public int getAdminPower() {
                return 1;
            }
            public boolean canColorChat() {
                return true;
            }
            public ArrayList<String> getEquivalentRanks() {
                ArrayList<String> list = new ArrayList<>();
                list.add("normal");
                list.add("vip");
                list.add("og");
                list.add("helper");
                return list;
            }
        },
        admin{
            public String getDisplay() {
                return "§c[Admin]";
            }
            public String toString() {
                return "admin";
            }
            public double getXpBonus() {
                return 1;
            }
            public boolean canFakeRank () {
                return true;
            }
            public boolean canFakeLeave() {
                return true;
            }
            public double getGoldBonus() {
                return 1;
            }
            public boolean isAdmin() {
                return true;
            }
            public int getAdminPower() {
                return 2;
            }
            public boolean canColorChat() {
                return true;
            }
            public boolean canAnonymous() {
                return true;
            }
            public ArrayList<String> getEquivalentRanks() {
                ArrayList<String> list = new ArrayList<>();
                list.add("normal");
                list.add("vip");
                list.add("og");
                list.add("helper");
                list.add("mod");
                list.add("youtuber");
                return list;
            }

        },
        owner{
            public String getDisplay() {
                return
                        "§c[Owner]";
            }

            public boolean canFakeRank () {
                return true;
            }
            public boolean canFakeLeave() {
                return true;
            }
            public String toString() {
                return "owner";
            }
            public double getXpBonus() {
                return 1;
            }
            public double getGoldBonus() {
                return 1;
            }
            public boolean isAdmin() {
                return true;
            }
            public int getAdminPower() {
                return 3;
            }
            public boolean canColorChat() {
                return true;
            }
            public boolean canAnonymous() {
                return true;
            }
            public ArrayList<String> getEquivalentRanks() {
                ArrayList<String> list = new ArrayList<>();
                list.add("normal");
                list.add("vip");
                list.add("og");
                list.add("helper");
                list.add("mod");
                list.add("admin");
                list.add("youtuber");
                return list;
            }

        },
        youtuber{
            public String getDisplay() {
                return "§c[§fYoutube§c]";
            }
            public String toString() {
                return "youtuber";
            }
            public double getXpBonus() {
                return 1;
            }
            public double getGoldBonus() {
                return 1.05;
            }
            public boolean isAdmin() {

                return false;
            }
            public int getAdminPower() {
                return 0;
            }
            public boolean canColorChat() {

                return true;
            }
            public ArrayList<String> getEquivalentRanks() {
                ArrayList<String> list = new ArrayList<>();
                list.add("normal");
                list.add("vip");
                list.add("og");
                return list;
            }
        },
        normal{
            public String getDisplay() {
                return "";
            }
            public String toString() {
                return "normal";
            }
            public double getXpBonus() {
                return 1;
            }
            public double getGoldBonus() {
                return 1;
            }
            public boolean isAdmin() {
                return false;
            }
            public int getAdminPower() {
                return 0;
            }
            public boolean canColorChat() {
                return false;
            }
            public ArrayList<String> getEquivalentRanks() {
                ArrayList<String> list = new ArrayList<>();

                return list;
            }
        },
    }
    public String getPlayerDisplay(UUID uuid) {
        return users.getOrDefault(uuid, Rank.normal).getDisplay();
    }

    private HashMap<UUID, Rank> users;

    private Main main;

    public Ranks(Main main) {
        this.main = main;
        users = new HashMap<>();
        hiders = new HashMap<>();
        anonymous = new HashMap<>();
        overrideHide = new HashMap<>();
        fakeLeavers = new HashMap<>();
    }

    public Rank getPlayerRank(UUID uuid) {
        return users.getOrDefault(uuid, Rank.normal);
    }

    public void setUserRank(UUID uuid, Rank rank) {
        if (getServer().getPlayer(uuid) !=null) {
            Bukkit.getPlayer(uuid).sendMessage("--------------------------");
            Bukkit.getPlayer(uuid).sendMessage("§bNew rank: " +rank.getDisplay().replace ("]","").replace("[",""));
            if (rank.getGoldBonus() !=1) {
                Bukkit.getPlayer(uuid).sendMessage("§bGold bonus 1x -> " + rank.getGoldBonus());
            }
            if (rank.getXpBonus() !=1) {
                Bukkit.getPlayer(uuid).sendMessage("§bXp Bonus 1x -> " + rank.getGoldBonus());
            }
            if (rank.isAdmin()) {
                Bukkit.getPlayer(uuid).sendMessage("+ /player (playername)");
            }
            if (rank.getDisplay().length() > 0) {
                Bukkit.getPlayer(uuid).sendMessage("+ /hiderank - toggle visibility of rank in chat");
            }
            if (rank.getAdminPower() > 1) {
                Bukkit.getPlayer(uuid).sendMessage("+ /setrank (rank)");
            }
            if (rank.canColorChat()) {
                Bukkit.getPlayer(uuid).sendMessage("can now use color codes in chat (&(number))");
            }
            Bukkit.getPlayer(uuid).sendMessage("--------------------------");
        }

        users.put(uuid, rank);
    }

    @EventHandler
    public void setData(PlayerJoinEvent e) {
        if (!users.containsKey(e.getPlayer().getUniqueId())) {
            setUserRank(e.getPlayer().getUniqueId(), Rank.normal);
        }
    }

    public void save() {
        for (Map.Entry<UUID, Rank> entry : users.entrySet()) {

            main.getConfig().set("ranks." + entry.getKey(), entry.getValue().toString());

        }
        for (Map.Entry<UUID, Boolean> entry : hiders.entrySet()) {

            main.getConfig().set("hiderank." + entry.getKey(), entry.getValue().toString());

        }
        main.saveConfig();
    }

    public void restore() {
        if (main.getConfig().contains("ranks")) {
            main.getConfig().getConfigurationSection("ranks").getKeys(false).forEach(key -> {

                users.put(UUID.fromString(key),Rank.valueOf(main.getConfig().get("ranks." + key).toString()));
            });
        }
        if (main.getConfig().contains("hiderank")) {
            main.getConfig().getConfigurationSection("hiderank").getKeys(false).forEach(key -> {

                hiders.put(UUID.fromString(key),Boolean.parseBoolean(main.getConfig().get("hiderank." + key).toString()));
            });
        }

        main.getConfig().set("hiderank", null);
        main.getConfig().set("ranks", null);

    }


}

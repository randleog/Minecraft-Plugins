package me.injata.leaderboards;


import org.bukkit.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.*;
import org.bukkit.plugin.java.JavaPlugin;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;


public class Main extends JavaPlugin implements Listener, CommandExecutor {

    private ConsoleCommandSender console;

    private String[] dependencies = new String[]{"Injatas_Ranks"};

    private Simple_Keymap_Saver keymap;

    me.injata.holograms.Main hologramManager;




    @Override
    public void onEnable() {



        System.out.println(getPluginTitle() + " has started");

        checkDependencies();

        console = Bukkit.getServer().getConsoleSender();

        keymap = new Simple_Keymap_Saver(this);

        keymap.restoreData();



        getServer().getPluginManager().registerEvents(this, this);

        this.getCommand("leaderboard").setExecutor(this);

        //  keymap.addLeaderboardCategory("kills");
        keymap.addLeaderboardCategory("playtime");


        //    keymap.addLeaderboardKey("kills","top10",false,true,10);
        keymap.addLeaderboardKey("playtime","top10",false,true,10);
        keymap.addLeaderboardKey("playtime","JoinGame",false,true,10);
        keymap.setLeaderboardOrdering("playtime","top10",-1);
        keymap.setLeaderboardOrdering("playtime","JoinGame",-1);


        if (getServer().getPluginManager().getPlugin("Injatas_Holograms")!= null) {
            hologramManager = (me.injata.holograms.Main) getServer().getPluginManager().getPlugin("Injatas_Holograms");
            for (String category : keymap.getleaderboardcategories()) {
                for (Map.Entry<String, LeaderboardSettingProfile> s : keymap.getLeaderboardNames(category).entrySet()) {
                    hologramManager.setTextPoolEntry(category+"_"+s.getKey(), keymap.getLeaderboardHologramText(category,s.getKey()));
                }
            }
           // for (String s : keymap.) {
          //      leaderboardManager.addCategoryKey("parkour",s.getKey(),true,true, 10);
          //  }

        }








        //  this.getCommand("hub").setExecutor(this);


    }



    public me.injata.holograms.Main getHologramManager() {
        return hologramManager;
    }



    public int getLeaderboardPosition(UUID player, String category, String key) {

        if (!keymap.doesCategoryExist(category)) {
            return -1;
        }
        if (keymap.getLeaderboard(category, key) == null) {
            return -1;
        }

        return keymap.getLeaderboard(category, key).getLeaderboardIndex(player);
    }


    public List<LeaderboardEntry> getLeaderboard(String category, String key) {
        return keymap.getLeaderboard(category, key).getLeaderboardEntries();
    }

    public double getEntryAtIndex(String category, String key, int index) {
        if (!keymap.getLeaderboardNames(category).containsKey(key)) {
            return -1;
        }
        List<LeaderboardEntry> list = keymap.getLeaderboard(category, key).getLeaderboardEntries();


        return list.get(Math.min(list.size() - 1, index)).getEntry();
    }

    public void wipeLeaderboard(String category, String key) {
        keymap.wipeLeaderboard(category, key);
    }

    private Map<String, Boolean> dependencyMap = new HashMap<>();

    private void checkDependencies() {

        for (String s : dependencies) {
            boolean result = Bukkit.getPluginManager().getPlugin(s) != null;
            dependencyMap.put(s, result);
            if (result) {
                // dependencyMap.put(s,Bukkit.getPluginManager().getPlugin(s) != null);
            } else {
                System.out.println(getPluginTitle() + " is missing dependency: " + s + " - this plugin may not function fully");
            }
        }

        if (Bukkit.getPluginManager().getPlugin("PluginName") != null) {
            // Plugin is enabled
        } else {
            // Plugin is not enabled
        }
    }

    public void addCategory(String name) {
        keymap.addLeaderboardCategory(name);
    }

    public void addCategoryKey(String category, String key, boolean announceleaderboardchanges, boolean only1PlayerPerRecord, int leaderboardSize) {
        keymap.addLeaderboardKey(category, key, announceleaderboardchanges, only1PlayerPerRecord, leaderboardSize);
    }


    private boolean checkUserPermissionUUID(UUID user, String value, String[] args) {
        if (dependencyMap.get("Injatas_Ranks")) {
            return false; ///TODO: need to access Injatas ranks as a depencency, when i code that plugin
        }
        return false;
    }

    private boolean checkUserPermission(String name, String value, String[] args) {

        return true;
    }


    interface STRINGVALUE {
        public String toString();


    }



    @EventHandler(priority = EventPriority.HIGH)

    private void onLogin(PlayerLoginEvent event) {
        keymap.addLeaderboardEntry("playtime","JoinGame",event.getPlayer().getStatistic(Statistic.LEAVE_GAME)+1.0, System.currentTimeMillis(), event.getPlayer().getUniqueId());

    }


    @EventHandler(priority = EventPriority.HIGH)

    private void onLeave(PlayerQuitEvent event) {
        keymap.addLeaderboardEntry("playtime","top10",event.getPlayer().getStatistic(Statistic.PLAY_ONE_MINUTE)+0.0, System.currentTimeMillis(), event.getPlayer().getUniqueId());

    }


    public String getPluginTitle() {
        return this.getPluginMeta().getName() + " by " + this.getPluginMeta().getAuthors().get(0);
    }


    public static String formatDate(long date) {

        DateFormat formatter = new SimpleDateFormat("dd.MM.yyyy");
        formatter.setTimeZone(TimeZone.getTimeZone("UTC"));
        return formatter.format(new Date(date));

    }

    public static String formatDateTime(long date) {

        DateFormat formatter = new SimpleDateFormat("dd.MM.yyyy HH:mm");
        formatter.setTimeZone(TimeZone.getTimeZone("UTC"));
        return formatter.format(new Date(date));

    }

    public ConsoleCommandSender getConsole() {
        return console;
    }

    // will change based on my custom nickname plugin? future dependency
    public String getPlayerName(UUID uuid) {
        if (Bukkit.getPlayer(uuid) != null) {
            return Bukkit.getPlayer(uuid).getDisplayName();
        }
        return Bukkit.getOfflinePlayer(uuid).getName();
    }

    //-1 for descending, 1 for ascending
    public void setLeaderboardOrdering(String category, String leaderboard,int order) {
        keymap.setLeaderboardOrdering(category, leaderboard,order);
    }
    public void forceSortLeaderboard(String category, String leaderboard) {
        keymap.forceSortLeaderboard(category, leaderboard);
    }


    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String
            label, String[] args) {

        switch (label.toLowerCase()) {
            case "leaderboard" -> {


                if (args.length == 0) {

                    sender.sendMessage("§a-=-=-= Help =-=-=-");
                    sender.sendMessage("§ausage:");
                    sender.sendMessage("§a/leaderboard (category) (name) - display the leaderboard");
                    sender.sendMessage("§a/leaderboard list (category) - shows list of all leaderboards in a category");
                    sender.sendMessage("§a/leaderboard list - shows list of all categories");
                    sender.sendMessage("§a-=-=-=-=-=-=-");
                    return true;

                } else {

                    switch (args[0].toLowerCase()) {
                        case "list" -> {
                            if (args.length == 1) {
                                sender.sendMessage("§a-=-=-= List of categories =-=-=-");
                                for (String s : keymap.getleaderboardcategories()) {
                                    sender.sendMessage("§a" + s);
                                }
                                sender.sendMessage("§a-=-=-=-=-=-=-");
                            } else {
                                if (!keymap.getleaderboardcategories().contains(args[1])) {
                                    sender.sendMessage("§aThis leaderboard category does not exist.");
                                    return true;
                                }
                                sender.sendMessage("§a-=-=-= List of " + args[1] + " leaderboards =-=-=-");
                                for (String s : keymap.getLeaderboardNames(args[1]).keySet()) {
                                    sender.sendMessage("§a" + s);
                                }
                                sender.sendMessage("§a-=-=-=-=-=-=-");
                            }
                        }
                        case "wipe" -> {
                            if (!sender.isOp()) {
                                sender.sendMessage("§ayou do not have this permission");
                                return true;
                            }
                            if (args.length == 1) {
                                sender.sendMessage("§amust specify the category, or category & leaderboard name");
                                return true;
                            }
                            if (args.length == 2) {
                                if (!keymap.getleaderboardcategories().contains(args[1])) {
                                    sender.sendMessage("§aThis leaderboard category does not exist.");
                                    return true;
                                }
                                sender.sendMessage("§a-=-=-= wiping " + args[1] + " leaderboards =-=-=-");
                                for (String s : keymap.getLeaderboardNames(args[1]).keySet()) {
                                    sender.sendMessage("§a" + s);
                                    keymap.wipeLeaderboard(args[1], s);
                                }
                                sender.sendMessage("§a-=-=-=-=-=-=-");

                            } else if (args.length == 3) {
                                keymap.wipeLeaderboard(args[1], args[2]);
                            }
                            return true;
                        }
                        default -> {
                            if (!keymap.getleaderboardcategories().contains(args[0])) {
                                sender.sendMessage("§aThis leaderboard category does not exist.");
                                return true;
                            }
                            if (args.length == 1) {
                                sender.sendMessage("§a-=-=-=-=-=-=-");
                                sender.sendMessage("§ausage: /leaderboard (category) (name) - missing leaderboard name.");
                                sender.sendMessage("§ato find a list of leaderboard names, use this:");
                                sender.sendMessage("§a/leaderboard list (category) - shows list of all leaderboards in a category");
                                sender.sendMessage("§a-=-=-=-=-=-=-");
                            } else {
                                LeaderboardSettingProfile lsp = keymap.getLeaderboard(args[0], args[1]);
                                if (lsp == null) {
                                    sender.sendMessage("§aThis leaderboard does not exist.");
                                    return true;
                                }
                                int i = 1;
                                for (LeaderboardEntry l : lsp.getLeaderboardEntries()) {
                                    sender.sendMessage("§a#" + i + " - " + l.getDisplayData(this));
                                    i++;
                                }

                            }
                        }
                    }
                }

            }
        }

        return true;
    }

    public void putLeaderboardEntry(String category, String key, UUID player, double value, long date) {
        keymap.addLeaderboardEntry(category, key, value, date, player);
        //dependency: leaderboards
    }



    @Override
    public void onDisable() {


        System.out.println("stopping " + getPluginTitle());

        keymap.saveData();


    }

}

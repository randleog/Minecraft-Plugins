package me.injata.parkour;


import me.injata.leaderboards.LeaderboardEntry;
import me.injata.parkour.parkour.ClickEvent;
import me.injata.parkour.parkour.Parkour;


import me.injata.parkour.parkour.ParkourCurrent;
import org.bukkit.*;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;


//todo: duels plugin//gun duels + support n players, integrate with clan for war mode / clan ffa





//clan level 1 = 4 players max, clan level 2 = 5 players,3=6, 4=7, 5=10 players
//level 1= 4 slots vault, level 2 = 9 slots, level 3 slots = 13, level 4 = 18, level 5 = 27 level 6 = 36, level 7 = 45


//clan wars
//clan cosmetics color for clan level, perhaps clans can buy home, particle effect?


//to enchant, must have number of kills using item
//accesory bag: command accessed inventory where you can put abillity modifiers (and medals)//this bag will contain the ability to hide, air assasinate, strength chain etc
//reforge

//accessories that increase player health, perhaps leveling up increases player health slightly too


//list of plugins this is essentially in one: duels, custom items, assassins abillities, parkour, clans, chestloot, cosmetics, randomtp
//the ParticleEffect class is not made by me
public class Main extends JavaPlugin implements Listener, CommandExecutor {


    private static final int INTERACT_COOLDOWN = 200;

    private static final String DENY_MESSAGE = "§cWait before doing this";


    public static final String IS_INT_REGEX = "^-?\\d+$";

    private String currentEvent = "";
    private ConsoleCommandSender console;

    private Parkour parkour;

    private Calendar calendar;

    public me.injata.leaderboards.Main leaderboardManager = null;

    public me.injata.recording.Main recordingManager = null;


    @Override
    public void onEnable() {


        // this.saveDefaultConfig(); //config.yml

        System.out.println("sidebar by injata has started");

        console = getServer().getConsoleSender();



        //   wipeData();

        calendar = Calendar.getInstance();

        parkour = new Parkour(this);
        parkour.restoreData();

        if (getServer().getPluginManager().getPlugin("Injatas_Leaderboards")!= null) {
            leaderboardManager = (me.injata.leaderboards.Main) getServer().getPluginManager().getPlugin("Injatas_Leaderboards");
            leaderboardManager.addCategory("parkour");
            for (Map.Entry<String, String> s : parkour.getParkours().entrySet()) {
                leaderboardManager.addCategoryKey("parkour",s.getKey(),true,true, 10);
                leaderboardManager.setLeaderboardOrdering("parkour",s.getKey(),1);
            }

        }


        if (getServer().getPluginManager().getPlugin("Injatas_Recording")!= null) {
            recordingManager = (me.injata.recording.Main) getServer().getPluginManager().getPlugin("Injatas_Recording");
        }










        getServer().getPluginManager().registerEvents(parkour, this);

        getServer().getPluginManager().registerEvents(new ClickEvent(this), this);

        this.getCommand("parkour").setExecutor(parkour);

        this.getCommand("trophy").setExecutor(parkour);


    }


    public me.injata.recording.Main getRecordingManager() {
        return recordingManager;
    }

    public String getPlayerName(UUID player) {
        return Bukkit.getOfflinePlayer(player).getName();

    }

    interface STRINGVALUE {
        public String toString();


    }



    public me.injata.leaderboards.Main getLeaderboardManager() {
        return leaderboardManager;
    }

    /// deprecated
    public double getLeaderboardPoints(UUID player) {
        if (leaderboardManager == null) {
            return -1;
        }
        //goes through each leaderboard in a given category and gives the total points for the player, based on their best times on those maps.
        // the player with the #1 completion on every map will have a score of 1
        //the player with the #10 completion on every map will have a score of 9*(the number of maps)
        //if you arent even on the leaderboard for a certain map, at minimum its +10 points and at most 100 points= Math.min(Math.max(10,(your_time/10th_leaderboard_time)*10),100)

        int points = 0;
        for (String s : parkour.getParkours().keySet()) {
            int index = leaderboardManager.getLeaderboardPosition(player,"parkour", s);
            if (index >-1) {
                points = points + index-1 ;
            } else {
                double playerTime = parkour.getPlayerTime(player,s);
                if (parkour.getPlayerTime(player,s) > -1) {
                    double lowestLeaderboardComparison = leaderboardManager.getEntryAtIndex("parkour",s,10);
                    if (lowestLeaderboardComparison > -1) {
                        points = points + Math.max((int)(11*(playerTime/lowestLeaderboardComparison)),100);
                    }
                } else {
                    points = points + 200;
                }
            }
        }

        return points;
    }



    public ConsoleCommandSender getConsole() {
        return console;
    }




    public void givePlayerXp(Player player, int xp) {
        //dependency: playerlevels
    }

    public void modifiers(Player player) {
        //todo
    }

    public void applySidebar(Player player) {
        //sidebar dependency
    }

    public boolean isInCombat(Player player) {
        //dependency: Combat
        return false;
    }



    public Parkour getParkour() {
        return parkour;
    }

    public Calendar getCalendar() {
        return calendar;
    }

    private String dateFormatted = "";

    public String getDateFormatted() {
        if (dateFormatted.length() == 0) {
            dateFormatted = new SimpleDateFormat("dd/MM/yyyy  HH:mm").format(calendar.getTime());
        }
        return dateFormatted;
    }


    public void putLeaderboardEntry(String key, UUID player, double value) {
        if (leaderboardManager !=null) {
            leaderboardManager.putLeaderboardEntry("parkour", key, player, value, System.currentTimeMillis());
        }
        //dependency: leaderboards
    }






    public boolean isDoingParkour(String player) {
        return parkour.isPlayerDoingParkour(player);
    }



    public String formatSeconds(Long seconds) {
        int day = (int) TimeUnit.SECONDS.toDays(seconds);
        long hours = TimeUnit.SECONDS.toHours(seconds) - (day * 24L);
        long minute = TimeUnit.SECONDS.toMinutes(seconds) - (TimeUnit.SECONDS.toHours(seconds) * 60);
        long second = TimeUnit.SECONDS.toSeconds(seconds) - (TimeUnit.SECONDS.toMinutes(seconds) * 60);


        if (day > 0) {

            return day + " days, " + hours + " hours";
        }

        if (hours > 0) {
            return hours + " hours, " + minute + " minutes";
        }

        if (minute > 0) {
            return minute + " minutes, " + second + " seconds";
        }

        return second + " seconds";

    }

    public String getItemText(ItemStack item) {

        String lore = "";

        if (item.getItemMeta() == null) {
            return item.getType().toString();
        }
        lore = lore + item.getItemMeta().getDisplayName() + "\n";
        if (item.getItemMeta().getLore() == null) {
            return lore;
        }
        int i = 0;

        for (String s : item.getItemMeta().getLore()) {
            if (i > 0) {
                lore = lore + "\n";
            }
            i++;
            lore = lore + "§r" + s;

        }

        return lore;


    }

    public void givePlayerMoney(String name, double amount) {

    }

    public String formatHours(long seconds) {
        int day = (int) TimeUnit.SECONDS.toDays(seconds);
        long hours = TimeUnit.SECONDS.toHours(seconds) - (day * 24L);
        long minute = TimeUnit.SECONDS.toMinutes(seconds) - (TimeUnit.SECONDS.toHours(seconds) * 60);
        long second = TimeUnit.SECONDS.toSeconds(seconds) - (TimeUnit.SECONDS.toMinutes(seconds) * 60);


        if (hours > 0) {
            return String.format("%.2f", ((hours + day * 24) + (minute / 60.0))) + "h";
        }

        if (minute > 0) {
            return String.format("%.2f", (minute + (second / 60.0))) + "m";
        }

        return second + "s";

    }


    @Override
    public void onDisable() {

        parkour.saveData();

        System.out.println("stopping Injatas parkour");



    }

}

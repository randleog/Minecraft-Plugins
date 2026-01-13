package me.injata.parkour.parkour;


import it.unimi.dsi.fastutil.Hash;
import me.injata.parkour.Main;
import me.injata.parkour.timerewards.TimedReward;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.*;


import java.util.*;


//todo:


public class Parkour implements Listener, CommandExecutor {

    private static final String IS_INT_REGEX = "^-?\\d+$";

    private HashMap<UUID, ParkourProfile> profiles;

    private HashMap<String, ParkourCurrent> parkourTimes;

    private HashMap<String, ParkourInfo> parkourNames;
    private HashMap<String, String> parkourLocations;


    private TimedReward timedReward;


    private Main main; //for saving config

    private static final int PARKOUR_COUNT = 6;


    public Parkour(Main main) {
        this.main = main;
        timedReward = new TimedReward(main);
        parkourTimes = new HashMap<>();
        profiles = new HashMap<>();
        parkourNames = new HashMap<>();
        parkourLocations = new HashMap<>();


    }


    public void wipePlayer(String player) {
        UUID playeruuid = Bukkit.getOfflinePlayer(player).getUniqueId();

        parkourTimes.remove(player);
        profiles.remove(playeruuid);


    }

    public HashMap<String, String> getParkours() {
        return parkourLocations;
    }


    @EventHandler
    public void joinResetData(PlayerJoinEvent e) {
        parkourTimes.remove(e.getPlayer().getName());


        if (!profiles.containsKey(e.getPlayer().getUniqueId())) {

            profiles.put(e.getPlayer().getUniqueId(), new ParkourProfile(e.getPlayer().getName(), e.getPlayer().getUniqueId()));
        } else {
            if (!profiles.get(e.getPlayer().getUniqueId()).getName().equals(e.getPlayer().getDisplayName())) {
                profiles.get(e.getPlayer().getUniqueId()).setName(e.getPlayer().getDisplayName());
            }
        }

        main.modifiers(e.getPlayer());
    }

    public boolean isPlayerDoingParkour(String player) {

        return parkourTimes.containsKey(player);


    }

    public double getPlayerTime(UUID player, String name) {
        if (!profiles.containsKey(player)) {
            return -1;
        }
        if (!profiles.get(player).hasAttempted(name)) {
            return -1;
        }
        return profiles.get(player).getParkour(name).getTime();
    }


    private void reward(Player player, String parkour) {
        timedReward.giveReward(player, parkour, 60 * 60 * 22, parkourNames.get(parkourLocations.get(parkour)).getMoney());
    }

    private ParkourInfo getParkourName(int x, int y, int z, String world) {
        return parkourNames.getOrDefault(x + "_" + y + "_" + z + "_" + world, null);

    }

    private String getParkourLocation(String name) {
        return parkourLocations.getOrDefault(name, null);

    }


    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String
            label, String[] args) {


        switch (label.toLowerCase()) {
            case "parkour" -> {
                if (args.length > 0) {

                    switch (args[0].toLowerCase()) {
                        case "player" -> {

                            if (args.length > 1) {
                                ParkourProfile profile = profiles.get(Bukkit.getOfflinePlayer(args[1]).getUniqueId());

                                sender.sendMessage("§a-=-= " + args[1] + "'s Parkour Profile =-=-");
                                sender.sendMessage("§aParkour rating: " + main.getLeaderboardPoints(Bukkit.getOfflinePlayer(args[1]).getUniqueId()) + " §o(lower is better)");
                                for (String string : profile.getParkourList()) {
                                    sender.sendMessage("§a" + string);
                                }

                            }

                            return true;


                        }

                        case "set" -> {
                            if (sender.isOp()) {
                                if (args.length > 1) {
                                    String location = Bukkit.getPlayer(sender.getName()).getLocation().getBlockX()
                                            + "_" + Bukkit.getPlayer(sender.getName()).getLocation().getBlockY()
                                            + "_" + Bukkit.getPlayer(sender.getName()).getLocation().getBlockZ() +
                                            "_" + Bukkit.getPlayer(sender.getName()).getWorld().getName();
                                    parkourNames.put(location, new ParkourInfo(args[1], 0, 0, location));
                                    parkourLocations.put(args[1], location);
                                    main.leaderboardManager.addCategoryKey("parkour", args[1], true, true, 10);
                                }

                                return true;

                            } else {
                                return false;
                            }

                        }
                        case "remove" -> {
                            if (sender.isOp()) {
                                if (args.length > 1) {
                                    String location = getParkourLocation(args[1]);
                                    if (location.equals("-1")) {
                                        sender.sendMessage("§ano such parkour exists");
                                        return true;
                                    }
                                    parkourNames.remove(location);
                                    parkourLocations.remove(args[1]);
                                    int wipedRecords = 0;
                                    for (Map.Entry<UUID, ParkourProfile> profile : profiles.entrySet()) {
                                        wipedRecords++;
                                        profile.getValue().removeParkour(args[1]);
                                    }
                                    sender.sendMessage("§aremoved the parkour " + args[1] + " along with " + wipedRecords + " player times");
                                }

                                return true;

                            } else {
                                return false;
                            }

                        }
                        case "list" -> {
                            if (sender.isOp()) {

                                for (String string : parkourNames.keySet()) {
                                    sender.sendMessage("§a" + parkourNames.get(string).getName() + " at: " + string.replace("_", " "));
                                }

                                return true;

                            } else {
                                return false;
                            }

                        }
                        case "leaderboard" -> {


                            if (args.length > 1) {
                                Bukkit.dispatchCommand(sender, "leaderboard parkour " + args[1]);
                            } else {
                                sender.sendMessage("§ausage: /parkour leaderboard (name) or /leaderboard parkour (name)");
                            }

                            return true;


                        }
                        default -> {
                            if (sender instanceof Player) {
                                if (!profiles.containsKey(((Player) sender).getUniqueId())) {
                                    sender.sendMessage("§aNo existing data.");
                                } else {

                                    if (profiles.get(((Player) sender).getUniqueId()).hasAttempted(args[0])) {
                                        sender.sendMessage("§aBest time: " + profiles.get(((Player) sender).getUniqueId()).getParkour(args[0]).getTime() + " s.");
                                    } else {
                                        sender.sendMessage("§aNo time on record");
                                    }
                                }

                                return true;
                            }
                        }
                    }


                }


            }
        }


        sender.sendMessage("§aoptions:");
        sender.sendMessage("§a/parkour <parkour name> -> your best time for that map");
        sender.sendMessage("§a/parkour <player name> -> view a different players times");

        if (sender.isOp()) {
            sender.sendMessage("§a/parkour set <name> <money reward> <xp reward>");
            sender.sendMessage("§a/parkour remove <name>");
            sender.sendMessage("§a/parkour list");
        }
        return true;

    }


    public Block getPlate(Player player) {


        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                int x = i - 1;
                int y = j - 1;
                if (player.getLocation().add(x, 0, y).getBlock().getType().equals(Material.LIGHT_WEIGHTED_PRESSURE_PLATE)) {
                    return player.getLocation().add(x, 0, y).getBlock();
                } else if (player.getLocation().add(x, 0, y).getBlock().getType().equals(Material.HEAVY_WEIGHTED_PRESSURE_PLATE)) {
                    return player.getLocation().add(x, 0, y).getBlock();
                }
            }
        }
        return player.getLocation().add(0, 0, 0).getBlock();
    }


    private HashMap<UUID, String> playerLocations = new HashMap<>();

    @EventHandler
    public void Checkpoint(PlayerInteractEvent e) {


        if (main.isInCombat(e.getPlayer())) {
            return;
        }
        if (!e.getAction().equals(Action.PHYSICAL)) {
            return;
        }
        if (e.getPlayer().isFlying()) {
            return;
        }

        Block material = getPlate(e.getPlayer());
        int x = material.getLocation().getBlockX();
        int y = material.getLocation().getBlockY();
        int z = material.getLocation().getBlockZ();


        if (material.getType().equals(Material.LIGHT_WEIGHTED_PRESSURE_PLATE)) {
            e.setCancelled(true);
            String playerPosition = e.getPlayer().getLocation().getX() + "_"+ e.getPlayer().getLocation().getZ() + "_"+ e.getPlayer().getLocation().getY() ;
            if ((playerLocations.getOrDefault(e.getPlayer().getUniqueId(),"").equals(playerPosition))){

                return;
            }
            playerLocations.put(e.getPlayer().getUniqueId(),playerPosition);
            String parkourName = getParkourName(x, y, z, e.getPlayer().getWorld().getName()).getName();
            if (parkourName.equals("-1")) {
                return;
            }


            if (parkourTimes.containsKey(e.getPlayer().getName())) {
             //   e.getPlayer().sendMessage("§aParkour reset");
            //    if (Math.random()>0.5) {
                    e.getPlayer().playSound(e.getPlayer().getLocation(), Sound.BLOCK_BAMBOO_HIT, 1.0F, 0.3F);
          //      }
                e.getPlayer().spigot().sendMessage(ChatMessageType.ACTION_BAR, TextComponent.fromLegacyText("Parkour Reset"));
            } else {
                for (Map.Entry<String, ParkourCurrent> s : parkourTimes.entrySet()) {
                    if (Bukkit.getOnlinePlayers().contains(Bukkit.getPlayer(s.getKey()))) {
                        Player otherplayer = Bukkit.getPlayer(s.getKey());
                        e.getPlayer().hidePlayer(otherplayer);
                        otherplayer.hidePlayer(e.getPlayer());
                    }
                }

                e.getPlayer().sendMessage("§aParkour started");
            }


            ParkourCurrent current = new ParkourCurrent(System.currentTimeMillis(), parkourName);
            if (main.getRecordingManager() != null) {
                main.getRecordingManager().startRecording("Parkour_" + e.getPlayer().getUniqueId().toString(), e.getPlayer());
            }
            parkourTimes.put(e.getPlayer().getName(), current);


        } else if (material.getType().equals(Material.HEAVY_WEIGHTED_PRESSURE_PLATE)) {

            if (parkourTimes.containsKey(e.getPlayer().getName())) {
                double newTime = (((double) (System.currentTimeMillis() - parkourTimes.get(e.getPlayer().getName()).getTime())) / 1000);
                String parkourName = parkourTimes.get(e.getPlayer().getName()).getName();
                saveTime(e.getPlayer(), new ParkourTime(e.getPlayer().getName(), e.getPlayer().getUniqueId(), newTime, parkourName));

                handleRecordingSave(parkourName,newTime,e.getPlayer());
                e.getPlayer().sendMessage("§aParkour completed: " + newTime + " s");


                reward(e.getPlayer(), parkourName);
                cancelParkour(e.getPlayer(), true);
            } else {
                e.getPlayer().sendMessage("§aYou didn't start the parkour");


            }


        }


    }

    public void handleRecordingSave(String parkourName, double newTime, Player player) {
        int leaderboardPos = -1;
        if (main.getLeaderboardManager() !=null) {
            leaderboardPos=main.getLeaderboardManager().getLeaderboardPosition(player.getUniqueId(),"parkour",parkourName);
        }

        if (main.getRecordingManager() !=null) {
            main.getRecordingManager().endRecording("Parkour_"+player.getUniqueId().toString());
            boolean canSaveReplayFinal = true;
            if (leaderboardPos==-1) {
                canSaveReplayFinal=isNewBestTime(parkourName,newTime,player);
            } else {
                canSaveReplayFinal= leaderboardPos==1;
            }

            if (canSaveReplayFinal) {
                main.getRecordingManager().copyRecording("Parkour_"+player.getUniqueId().toString(), "ParkourRecord_"+parkourName);
            }
        }
    }

    public boolean isNewBestTime(String parkour, double newTime, Player player) {
        System.out.println("using slow method to find player ranking. should instead download plugin Injatas_Leaderboards");
        boolean isBestTime = false;

        for (Map.Entry<UUID, ParkourProfile> s :  profiles.entrySet()) {
            if (s.getValue().hasAttempted(parkour)) {
                if (s.getValue().getParkour(parkour).getTime() < newTime) {
                    if (!s.getValue().getUuid().equals(player.getUniqueId())) {
                        isBestTime = false;
                    }
                }
            }
        }
        return isBestTime;
    }

    @EventHandler
    public void detectFly(PlayerToggleFlightEvent e) {
        if (parkourTimes.containsKey(e.getPlayer().getName())) {
            e.getPlayer().sendMessage("§aYou cannot fly while doing the parkour.");
            cancelParkour(e.getPlayer(), false);
        }
    }

    public void cancelParkour(Player player, boolean succeed) {

        if (main.getRecordingManager() != null && !succeed) {
            main.getRecordingManager().cancelRecording("Parkour_" + player.getUniqueId().toString());
        }

        for (Map.Entry<String, ParkourCurrent> s : parkourTimes.entrySet()) {
            if (Bukkit.getOnlinePlayers().contains(Bukkit.getPlayer(s.getKey()))) {
                Player otherplayer = Bukkit.getPlayer(s.getKey());
                player.showPlayer(otherplayer);
                otherplayer.showPlayer(player);
            }
        }


        Bukkit.dispatchCommand(main.getServer().getConsoleSender(), "warp parkourstart_" + parkourTimes.get(player.getName()).getName() + " " + player.getName());


        parkourTimes.remove(player.getName());
        main.applySidebar(player);
        main.modifiers(player);


    }


    @EventHandler
    public void detectTeleport(PlayerTeleportEvent e) {
        if (parkourTimes.containsKey(e.getPlayer().getName())) {
            e.getPlayer().sendMessage("§aYou cannot teleport while doing the parkour.");
            cancelParkour(e.getPlayer(), false);
        }

    }


    private void saveTime(Player player, ParkourTime parkourTime) {

        if (profiles.get(player.getUniqueId()).getParkour(parkourTime.getParkour()) == null) {
            profiles.get(player.getUniqueId()).setParkour(parkourTime);
        }

        if (profiles.get(player.getUniqueId()).getParkour(parkourTime.getParkour()).getTime() >= parkourTime.getTime()) {
            player.sendMessage("§aNew best time! " + parkourTime.getTime() + " s");
            profiles.get(player.getUniqueId()).setParkour(parkourTime);

        }
        main.putLeaderboardEntry(parkourTime.getParkour(), player.getUniqueId(), parkourTime.getTime());
        main.putLeaderboardEntry("weekly_" + parkourTime.getParkour(), player.getUniqueId(), parkourTime.getTime());

    }


    private static String seperator = ":";

    public void saveData() {


        for (Map.Entry<UUID, ParkourProfile> time : profiles.entrySet()) {


            main.getConfig().set("parkourPlayerTimes." + time.getKey(), time.getValue().toString());
        }

        for (Map.Entry<String, ParkourInfo> map : parkourNames.entrySet()) {


            main.getConfig().set("parkours." + map.getKey(), map.getValue().getName() + seperator + map.getValue().getMoney() + seperator + map.getValue().getXp());
        }

        main.saveConfig();


    }


    public void restoreData() {
        System.out.println("loading data for Injata's plugin:");
        if (main.getConfig().contains("parkourPlayerTimes")) {

            main.getConfig().getConfigurationSection("parkourPlayerTimes").getKeys(false).forEach(key -> {

                String[] data = main.getConfig().get("parkourPlayerTimes." + key).toString().split(seperator);
                String[] parkours = new String[]{};
                if (data.length > 2) {
                    parkours = data[2].split(",");
                }
                String name = data[1];

                UUID uuid = UUID.fromString(data[0]);

                ParkourProfile profile = new ParkourProfile(name, uuid);

                for (int i = 0; i < parkours.length; i++) {
                    String[] parkourInfo = parkours[i].split(" ");
                    double time = Double.parseDouble(parkourInfo[1]);
                    String parkour = parkourInfo[2];
                    profile.setParkour(new ParkourTime(name, uuid, time, parkour));
                }


                profiles.put(UUID.fromString(key), profile);
            });
        }

        if (main.getConfig().contains("parkours")) {

            main.getConfig().getConfigurationSection("parkours").getKeys(false).forEach(key -> {
                String[] output = main.getConfig().get("parkours." + key).toString().split(seperator);
                String name = output[0];
                int money = Integer.parseInt(output[1]);
                int xp = Integer.parseInt(output[2]);
                String location = key;

                parkourNames.put(location, new ParkourInfo(name, money, xp, location));
                parkourLocations.put(name, location);
            });
        }


        main.getConfig().set("parkourPlayerTimes", null);
        main.getConfig().set("parkours", null);

    }


}




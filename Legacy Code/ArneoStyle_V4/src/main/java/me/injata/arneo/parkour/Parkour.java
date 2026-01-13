package me.injata.arneo.parkour;


import io.papermc.paper.math.Rotations;
import me.injata.arneo.*;
import me.injata.arneo.timerewards.TimedReward;
import net.kyori.adventure.text.Component;
import org.bukkit.*;
import org.bukkit.Color;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.*;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;


import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

public class Parkour implements Listener, CommandExecutor {

    private static final String IS_INT_REGEX = "^-?\\d+$";

    private HashMap<UUID, ParkourProfile> profiles;

    private HashMap<String, ArrayList<ParkourTime>> top10s;

    private HashMap<String, ArrayList<ParkourTime>> top10sweekly;

    private HashMap<String, ArrayList<ParkourTime>> lasttop10sweekly;
    private HashMap<String, ParkourCurrent> parkourTimes;
    private HashMap<String, ArrayList<Float[]>> savedReplays = new HashMap<>();
    private HashMap<UUID, ArrayList<Float[]>> replays = new HashMap<>();

    public ArrayList<Float[]> getParkourRecording(String parkour) {
        if (savedReplays.containsKey(parkour)) {
            return savedReplays.get(parkour);
        }
        return new ArrayList<>();


    }

    private TimedReward timedReward;


    private Main main; //for saving config

    private static final int PARKOUR_COUNT = 6;


    public Parkour(Main main) {
        this.main = main;
        timedReward = new TimedReward(main);
        parkourTimes = new HashMap<>();
        profiles = new HashMap<>();
        top10s = new HashMap<>();
        top10sweekly = new HashMap<>();
        lasttop10sweekly = new HashMap<>();


    }

    public int getLeaderboardPos(UUID player, int parkour) {


        if (top10s.containsKey(parkour + "")) {
            ArrayList<ParkourTime> currentBoard = top10s.get(parkour + "");
            for (int j = 0; j < currentBoard.size(); j++) {
                if (currentBoard.get(j).getUuid().equals(player)) {
                    return j + 1;
                }
            }
        }

        return 0;
    }

    public double getLeaderboardPoints(UUID player) {
        double total = 0;
        for (int i = 1; i <= PARKOUR_COUNT; i++) {
            if (top10s.containsKey(i + "")) {
                ArrayList<ParkourTime> currentBoard = top10s.get(i + "");
                boolean exists = false;


                for (int j = 0; j < currentBoard.size(); j++) {
                    if (currentBoard.get(j).getUuid().equals(player)) {
                        total = total + (9 - j) / 9.0;
                        exists = true;

                    }
                }
                if (!exists) {
                    if (profiles.containsKey(player)) {
                        if (profiles.get(player).hasAttempted(i + "")) {
                            int last = currentBoard.size();
                            double lastPoints = (9 - (last - 1) / 9.0);

                            double factor = profiles.get(player).getParkour(i + "").getTime() / currentBoard.get(last - 1).getTime();
                            total = total + lastPoints / factor;
                        }
                    }
                }

            }
        }
        total = ((total) / PARKOUR_COUNT) * 100;
        return total;
    }

    public double getPlayerBest(UUID player, int parkour) {
        if (profiles.containsKey(player)) {
            if (profiles.get(player).hasAttempted(parkour + "")) {
                return profiles.get(player).getParkour(parkour + "").getTime();
            }
        }
        return -1;
    }

    public String getSidebarLine(UUID player, int parkour) {
        String output = parkour + ": ";
        double best = getPlayerBest(player, parkour);
        if (best > 0) {
            output = output + "§a" + String.format("%.2f", best);
        } else {
            output = output + "§cN/A";
        }

        int pos = getLeaderboardPos(player, parkour);
        if (pos > 0) {
            output = output + " (#" + pos + ")";
        }

        return output;
    }

    public void wipePlayer(String player) {
        UUID playeruuid = Bukkit.getOfflinePlayer(player).getUniqueId();

        parkourTimes.remove(player);
        profiles.remove(playeruuid);
        for (String key : top10s.keySet()) {
            for (int i = 0; i < top10s.get(key).size(); i++) {
                if (top10s.get(key).get(i).getName().equalsIgnoreCase(player)) {
                    top10s.get(key).remove(i);
                }
            }
        }
        for (String key : top10sweekly.keySet()) {
            for (int i = 0; i < top10sweekly.get(key).size(); i++) {
                if (top10sweekly.get(key).get(i).getName().equalsIgnoreCase(player)) {
                    top10sweekly.get(key).remove(i);
                }
            }
        }
        editLeaderboard();
    }


    @EventHandler
    public void joinResetData(PlayerJoinEvent e) {
        parkourTimes.remove(e.getPlayer().getName());
        editLeaderboard();

        for (int i = 1; i < PARKOUR_COUNT + 1; i++) {
            ArrayList<ParkourTime> timesremove = new ArrayList<>();
            if (lasttop10sweekly.get(i + "") != null) {
                if (lasttop10sweekly.get(i + "").size() > 0) {
                    for (int j = 0; j < lasttop10sweekly.get(i + "").size(); j++) {

                        if (lasttop10sweekly.get(i + "").get(j) != null) {
                            System.out.println("testing parkour  " + i + lasttop10sweekly.get(i + "").get(j).getName());
                            if (lasttop10sweekly.get(i + "").get(j).getUuid().equals(e.getPlayer().getUniqueId())) {
                                timesremove.add(lasttop10sweekly.get(i + "").get(j));
                                System.out.println("testing parkour  " + i + lasttop10sweekly.get(i + "").get(j).getName());
                                leaderboardReward(e.getPlayer(), lasttop10sweekly.get(i + "").get(j), j, true);
                            }
                        }
                    }
                } else {
                    System.out.println("size of last week parkour " + i + " is 0?");
                }

            }
            for (ParkourTime time : timesremove) {
                lasttop10sweekly.get(i + "").remove(time);
            }
        }


        if (!profiles.containsKey(e.getPlayer().getUniqueId())) {

            profiles.put(e.getPlayer().getUniqueId(), new ParkourProfile(e.getPlayer().getName(), e.getPlayer().getUniqueId()));
        } else {
            if (!profiles.get(e.getPlayer().getUniqueId()).getName().equals(e.getPlayer().getName())) {
                profiles.get(e.getPlayer().getUniqueId()).setName(e.getPlayer().getName());
            }
        }

        main.modifiers(e.getPlayer());
    }

    public boolean isPlayerDoingParkour(String player) {

        return parkourTimes.containsKey(player);


    }


    private void reward(Player player, String parkour) {
        timedReward.giveReward(player, parkour, 60 * 60 * 22, Integer.parseInt(parkour) * 5);
    }

    private String getParkourName(int x, int y, int z) {

        if ((x == -119 && y == 98 && z == 91)) {
            return "1";
        } else if (x == -33 && y == 74 && z == 66) {
            return "2";

        } else if (x == -177 && y == 84 && z == -64) {

            return "3";
        } else if (x == -14 && y == 92 && z == -142) {

            return "4";
        } else if (x == -102 && y == 54 && z == -20) {

            return "5";
        } else if (x == 83 && y == 87 && z == 70) {

            return "6";

        } else {
            return "0";
        }

    }

    private ArrayList<Entity> removeEntites = new ArrayList<>();

    public void onDisable() {
        for (Entity entity : removeEntites) {
            entity.remove();
        }
    }

    private void startReplay(String parkour, World world) {
        if (!savedReplays.containsKey(parkour)) {
            return;
        }
        ArrayList<Float[]> replay = new ArrayList<>();
        replay.addAll(savedReplays.get(parkour));

        ArmorStand armorStand = (ArmorStand) world.spawnEntity(world.getBlockAt(0, 0, 0).getLocation(), EntityType.ARMOR_STAND);
        //   explosion1.setVisible(false);

        ItemStack item = new ItemStack(Material.PLAYER_HEAD,1);
        SkullMeta meta = (SkullMeta)item.getItemMeta();
        meta.setOwningPlayer(Bukkit.getOfflinePlayer(top10s.get(parkour).get(0).getUuid()));
        item.setItemMeta(meta);

        armorStand.setCanMove(false);
        armorStand.setArms(true);

        armorStand.setInvulnerable(true);
        armorStand.setGravity(false);
        armorStand.setItem(EquipmentSlot.HEAD,item);
        removeEntites.add(armorStand);
        armorStand.setBasePlate(false);
        new BukkitRunnable() {

            int iterations = 0;


            @Override
            public void run() {
                Float[] frame = replay.get(iterations);
                armorStand.teleport(new Location(world, frame[0], frame[1], frame[2]));

                armorStand.setRotation(frame[4], frame[3]);
                armorStand.setHeadRotations(Rotations.ofDegrees(frame[3],0,0));

                iterations++;

                if (iterations >= replay.size()) {
                    cancel();
                    armorStand.remove();
                    removeEntites.remove(armorStand);
                }

                if (iterations > 20 * 300) {

                    cancel();
                    armorStand.remove();
                    removeEntites.remove(armorStand);
                }
            }

        }.runTaskTimer(main, 0, 1);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String
            label, String[] args) {


        if (label.equalsIgnoreCase("parkour")) {
            if (args.length > 0) {
                if (args[0].equals("restart")) {
                    if (sender.isOp()) {
                        editLeaderboard();

                        return true;

                    } else {
                        return false;
                    }

                } else if (args[0].equals("reset")) {
                    if (sender.isOp()) {
                        if (args.length > 1) {
                            profiles.put(Bukkit.getPlayer(args[1]).getUniqueId(), new ParkourProfile(sender.getName(), Bukkit.getPlayer(args[1]).getUniqueId()));
                            return true;
                        }
                        parkourTimes = new HashMap<>();
                        profiles = new HashMap<>();
                        top10s = new HashMap<>();
                        main.getConfig().set("parkour", null);
                        for (int i = 0; i < 10; i++) {
                            main.getConfig().set("top10_" + i, null);
                        }
                        main.saveConfig();

                        return true;

                    } else {
                        return false;
                    }
                } else if (args[0].equals("edit")) {
                    if (sender.isOp()) {

                        if (args.length > 2) {

                            if (!top10s.containsKey(args[1])) {
                                sender.sendMessage("unknown parkour");
                                return false;
                            }
                            if (!(args[2].matches(IS_INT_REGEX))) {
                                sender.sendMessage("non int value");
                                return false;
                            }
                            if (!(top10s.get(args[1]).size() > (Integer.parseInt(args[2])))) {
                                sender.sendMessage("position not in bounds");
                                return false;
                            }
                            top10s.get(args[1]).remove((Integer.parseInt(args[2])));
                            editLeaderboard();
                            return true;
                        }


                    }
                    return false;
                } else if (args[0].equals("leaderboard")) {

                    if (args.length > 1) {
                        if (top10s.containsKey(args[1])) {

                            sender.sendMessage("§aAll time Leaderboard for " + args[1]);
                            for (int i = 0; i < top10s.get(args[1]).size(); i++) {
                                sender.sendMessage(getLeaderboardLine(args[1], i, false));
                            }
                            sender.sendMessage("");
                            sender.sendMessage("§aWeekly Leaderboard for " + args[1]);
                            for (int i = 0; i < top10sweekly.get(args[1]).size(); i++) {
                                sender.sendMessage(getLeaderboardLine(args[1], i, true));
                            }
                            return true;
                        } else {
                            sender.sendMessage("§ainvalid parkour name");
                        }
                    } else {
                        sender.sendMessage("§a/parkour leaderboard <parkour num>");
                    }
                } else if (args[0].equals("nexthologram")) {
                    if (args.length > 1) {
                        if (sender.isOp()) {
                            weekly[Integer.parseInt(args[1]) - 1] = !weekly[Integer.parseInt(args[1]) - 1];

                            updateSingleLeaderbaord(Integer.parseInt(args[1]));

                            return true;

                        } else {
                            return false;
                        }
                    }
                } else if (args[0].equals("recording")) {
              //      if (sender instanceof Player) {
                        if (args.length > 1) {
                            if (sender.isOp()) {
                                startReplay(args[1], Bukkit.getWorld("world_old"));
                                return true;

                            } else {
                                return false;
                            }
                        }
              //     }
                } else {
                    if (sender instanceof Player) {
                        if (!profiles.containsKey(((Player) sender).getUniqueId())) {
                            profiles.put(((Player) sender).getUniqueId(), new ParkourProfile((sender).getName(), ((Player) sender).getUniqueId()));
                        }

                        if (profiles.get(((Player) sender).getUniqueId()).hasAttempted(args[0])) {
                            sender.sendMessage("§aBest time: " + profiles.get(((Player) sender).getUniqueId()).getParkour(args[0]).getTime() + " s.");
                        } else {
                            sender.sendMessage("§aNo time on record");
                        }

                        return true;
                    }
                }

            } else {
                sender.sendMessage("§aoptions:");
                sender.sendMessage("§a/parkour <parkour num>");
                sender.sendMessage("§a/parkour leaderboard <parkour num>");
                return true;

            }


        }

        return false;

    }


    public String getLeaderboardLine(String parkour, int line,
                                     boolean weekly) {
        int count = top10s.get(parkour).size();
        if (weekly) {
            count = top10sweekly.get(parkour).size();
        }

        if (count > line) {
            if (weekly) {
                return "§a#" + (line + 1) + " " + top10sweekly.get(parkour).get(line).getName() + " " + top10sweekly.get(parkour).get(line).getTime();
            } else {
                return "§a#" + (line + 1) + " " + top10s.get(parkour).get(line).getName() + " " + top10s.get(parkour).get(line).getTime();
            }

        } else {
            return "";
        }
    }


    private Boolean[] weekly = new Boolean[PARKOUR_COUNT];

    private void createHolograms() {
        createHologram("world_old", 1, -120.5, 72.5, 98.1, 0, 0);
        createHologram("world_old", 2, -53.5, 69.5, 99.9, -180, 0);
        createHologram("world_old", 3, -170.1, 70.5, -65.1, 90, 0);
        createHologram("world_old", 4, -190.1, 69.5, -130, 90, 0);

        createHologram("world_old", 5, -106, 37.5, 8.9, -180, 0);
        createHologram("world_old", 6, 37.1, 6.5, -88, -90, 0);
        for (int i = 0; i < PARKOUR_COUNT; i++) {
            weekly[i] = false;
        }

    }

    private void createHologram(String world, int num, double x, double y,
                                double z, float rotation1, float rotation2) {
   //     double offsetX = x - (int) x;
   //     double offsetY = y - (int) y;
  ///      double offsetZ = z - (int) z;
//        Block headBlock = Bukkit.getWorld(world).getBlockAt((int) x, (int) y, (int) z);
 //       org.bukkit.entity.TextDisplay display = (org.bukkit.entity.TextDisplay) Bukkit.getWorld(world).spawnEntity(headBlock.getLocation().add(offsetX, offsetY, offsetZ), EntityType.TEXT_DISPLAY);
//        display.setRotation(rotation1, rotation2);
  //      display.setBrightness(new Display.Brightness(15,15));
   //     display.setShadowed(true);
      //  display.setBackgroundColor(Color.fromARGB(0));
      //  display.text(Component.text("§a-"));
      //  holograms.put("parkour" + num, display);


        if (!main.getHolograms().hologramExists("parkour" + num)) {
            main.getHolograms().createHologram("parkour" + num, "world_old", x, y, z, rotation1,  rotation2);
        }


    }

    private void editLeaderboard() {

        if (week != getWeek()) {
            week = getWeek();
            lasttop10sweekly = new HashMap<>();
            for (String string : top10sweekly.keySet()) {
                lasttop10sweekly.put(string, top10sweekly.get(string));
            }

            top10sweekly = new HashMap<>();
            for (int i = 0; i < PARKOUR_COUNT; i++) {
                top10sweekly.put(i + "", new ArrayList<>());
            }
        }

        if (!main.getHolograms().hologramExists("parkour1")) {
            createHolograms();

        }


        for (int j = 1; j < PARKOUR_COUNT + 1; j++) {
            updateSingleLeaderbaord(j);


        }


    }

    private void updateSingleLeaderbaord(int j) {

        if (!main.getHolograms().hologramExists("parkour1")) {
            return;

        }


        String currentVal = j + "";
        String current = "";
        String nextLeaderboard = "";

        if (weekly[j - 1]) {
            current = "weekly";
            nextLeaderboard = "all time";
        } else {

            current = "all time";
            nextLeaderboard = "weekly";
        }
        StringBuilder text = new StringBuilder("§aParkour " + j + ": " + current);
        for (int i = 0; i < 11; i++) {
            if (i < (weekly[j - 1] ? top10sweekly.get(currentVal).size() : top10s.get(currentVal).size())) {
                text.append("\n").append(getLeaderboardLine(currentVal, i, weekly[j - 1]));

            } else {

                if (i == 10) {
                    text.append("\n").append("§a(click) show ").append(nextLeaderboard);

                } else {
                    text.append("\n").append("§a-");

                }
            }
        }


        main.getHolograms().setHologramText("parkour" + j, text.toString());



        //  Hologram.getCachedHologram("parkour").getPage(val - 1).getLine(i + 1).setText(getLeaderboardLine(currentVal, i));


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
        main.modifiers(e.getPlayer());
        Block material = getPlate(e.getPlayer());
        int x = material.getLocation().getBlockX();
        int y = material.getLocation().getBlockY();
        int z = material.getLocation().getBlockZ();


        if (material.getType().equals(Material.LIGHT_WEIGHTED_PRESSURE_PLATE)) {
            if (parkourTimes.containsKey(e.getPlayer().getName())) {
                e.getPlayer().sendMessage("§aParkour reset");
            } else {

                e.getPlayer().sendMessage("§aParkour started");
            }
            ParkourCurrent current = new ParkourCurrent(System.currentTimeMillis(), getParkourName(x, y, z));
            parkourTimes.put(e.getPlayer().getName(), current);
            replays.put(e.getPlayer().getUniqueId(), new ArrayList<>());
            new BukkitRunnable() {

                int iterations = 0;


                @Override
                public void run() {
                //    System.out.println("parkour going");
                    if (!replays.containsKey(e.getPlayer().getUniqueId())) {
                        cancel();
                        return;
                    }
                    if ((parkourTimes.get(e.getPlayer().getName()) == null)) {
                        cancel();
                        return;
                    }
                    if (parkourTimes.get(e.getPlayer().getName()) != current) {
                        cancel();
                    }
                    iterations++;
                    ArrayList<Float[]> replay = replays.get(e.getPlayer().getUniqueId());
                    Location location = e.getPlayer().getLocation();
                    replay.add(new Float[]{(float) location.getX(), (float) location.getY(), (float) location.getZ(), location.getPitch(), location.getYaw()});
                    replays.put(e.getPlayer().getUniqueId(), replay);

                    if (iterations > 20 * 300) {

                        cancel();
                    }
                }

            }.runTaskTimer(main, 0, 1);


        } else if (material.getType().equals(Material.HEAVY_WEIGHTED_PRESSURE_PLATE)) {

            if (parkourTimes.containsKey(e.getPlayer().getName())) {
                double newTime = (((double) (System.currentTimeMillis() - parkourTimes.get(e.getPlayer().getName()).getTime())) / 1000);
                if (!profiles.containsKey(e.getPlayer().getUniqueId())) {
                    profiles.put(e.getPlayer().getUniqueId(), new ParkourProfile(e.getPlayer().getName(), e.getPlayer().getUniqueId()));
                }
                saveTime(e.getPlayer(), new ParkourTime(e.getPlayer().getName(), e.getPlayer().getUniqueId(), newTime, getParkourName(x, y, z)));
                if (profiles.get(e.getPlayer().getUniqueId()).hasAttempted(getParkourName(x, y, z))) {


                    e.getPlayer().sendMessage("§aParkour completed: " + newTime + " s");

                } else {


                    e.getPlayer().sendMessage("§aNew best time! " + newTime + " s");
                }

                reward(e.getPlayer(), getParkourName(x, y, z));
                cancelParkour(e.getPlayer());
            } else {
                e.getPlayer().sendMessage("§aYou didn't start the parkour");

                if (e.getPlayer().hasPotionEffect(PotionEffectType.INVISIBILITY)) {

                    e.getPlayer().removePotionEffect(PotionEffectType.INVISIBILITY);
                }
            }


        }
        main.applySidebar(e.getPlayer());

    }

    @EventHandler
    public void detectFly(PlayerToggleFlightEvent e) {
        if (parkourTimes.containsKey(e.getPlayer().getName())) {
            e.getPlayer().sendMessage("§aYou cannot fly while doing the parkour.");
            cancelParkour(e.getPlayer());
        }
    }

    public void cancelParkour(Player player) {
        parkourTimes.remove(player.getName());
        main.applySidebar(player);
        main.modifiers(player);
    }


    @EventHandler
    public void detectTeleport(PlayerTeleportEvent e) {
        if (parkourTimes.containsKey(e.getPlayer().getName())) {
            e.getPlayer().sendMessage("§aYou cannot teleport while doing the parkour.");
            cancelParkour(e.getPlayer());
        }

    }

    public int getPlayerPosition(ParkourTime parkourTime, boolean weekly) {
        UUID uuid = parkourTime.getUuid();


        if (weekly) {
            for (int i = 0; i < 10; i++) {
                if (top10sweekly.get(parkourTime.getParkour()).size() > i) {
                    if (top10sweekly.get(parkourTime.getParkour()).get(i).getUuid().equals(uuid)) {
                        return i;
                    }
                }
            }
        } else {
            for (int i = 0; i < 10; i++) {
                if (top10s.get(parkourTime.getParkour()).size() > i) {
                    if (top10s.get(parkourTime.getParkour()).get(i).getUuid().equals(uuid)) {
                        return i;
                    }
                }
            }
        }

        return 10;

    }

    private void saveTime(Player player, ParkourTime parkourTime) {
        UUID uuid = parkourTime.getUuid();
        if (profiles.get(player.getUniqueId()).getParkour(parkourTime.getParkour()) != null) {

            if (profiles.get(player.getUniqueId()).getParkour(parkourTime.getParkour()).getTime() > parkourTime.getTime()) {
                player.sendMessage("§aNew best time! " + parkourTime.getTime() + " s");
                profiles.get(uuid).setParkour(parkourTime);
            }
        } else {
            player.sendMessage("§aNew best time! " + parkourTime.getTime() + " s");
            profiles.get(uuid).setParkour(parkourTime);
        }


        if (!top10sweekly.containsKey(parkourTime.getParkour())) {
            top10sweekly.put(parkourTime.getParkour(), new ArrayList<>());
        }

        if (!top10s.containsKey(parkourTime.getParkour())) {
            top10s.put(parkourTime.getParkour(), new ArrayList<>());
        }

        int posBeforeAllTime = getPlayerPosition(parkourTime, false);
        int posBeforeWeekly = getPlayerPosition(parkourTime, true);
        boolean hasUpdatedALlTime = false;
        boolean alltimexists = false;
        for (int i = 0; i < 10; i++) {
            if (top10s.get(parkourTime.getParkour()).size() > i) {
                if (top10s.get(parkourTime.getParkour()).get(i).getUuid().equals(uuid)) {
                    alltimexists = true;
                    if (top10s.get(parkourTime.getParkour()).get(i).getTime() > parkourTime.getTime()) {
                        hasUpdatedALlTime = true;
                        top10s.get(parkourTime.getParkour()).remove(i);

                    }
                }
            }
        }

        boolean weeklyexists = false;
        boolean hasUpdatedWeekly = false;
        for (int i = 0; i < 10; i++) {
            if (top10sweekly.get(parkourTime.getParkour()).size() > i) {
                if (top10sweekly.get(parkourTime.getParkour()).get(i).getUuid().equals(uuid)) {
                    weeklyexists = true;
                    if (top10sweekly.get(parkourTime.getParkour()).get(i).getTime() > parkourTime.getTime()) {
                        hasUpdatedWeekly = true;
                        top10sweekly.get(parkourTime.getParkour()).remove(i);
                    }
                }
            }
        }

        if (!alltimexists || hasUpdatedALlTime) {
            top10s.get(parkourTime.getParkour()).add(parkourTime);
        }
        if (!weeklyexists || hasUpdatedWeekly) {
            top10sweekly.get(parkourTime.getParkour()).add(parkourTime);
        }

        Collections.sort(top10sweekly.get(parkourTime.getParkour()));
        Collections.sort(top10s.get(parkourTime.getParkour()));

        if (top10s.get(parkourTime.getParkour()).size() > 10) {
            for (int i = 10; i < top10s.get(parkourTime.getParkour()).size(); i++) {
                top10s.get(parkourTime.getParkour()).remove(i);
            }
        }
        if (top10sweekly.get(parkourTime.getParkour()).size() > 10) {
            for (int i = 10; i < top10sweekly.get(parkourTime.getParkour()).size(); i++) {
                top10sweekly.get(parkourTime.getParkour()).remove(i);
            }
        }

        for (int i = 0; i < 10; i++) {
            if (top10s.get(parkourTime.getParkour()).size() > i) {
                if (top10s.get(parkourTime.getParkour()).get(i).getUuid().equals(uuid)) {
                    if (hasUpdatedALlTime || !alltimexists) {
                        Bukkit.broadcastMessage(main.getCosmetics().getPlayerNameColor(Bukkit.getPlayer(player.getName())) + player.getName() + "§r§a§l completed parkour " + parkourTime.getParkour() + " in " + parkourTime.getTime() + "s, now all time #" + (i + 1));
                        if (i == 0) {
                            savedReplays.put(parkourTime.getParkour(), replays.get(player.getUniqueId()));
                            replays.remove(player.getUniqueId());
                        }
                        if (i != posBeforeAllTime) {
                            leaderboardReward(player, parkourTime, i, false);

                        }

                    }
                }
            }
        }

        for (int i = 0; i < 10; i++) {
            if (top10sweekly.get(parkourTime.getParkour()).size() > i) {
                if (top10sweekly.get(parkourTime.getParkour()).get(i).getUuid().equals(uuid)) {
                    if (hasUpdatedWeekly || !weeklyexists) {
                        Bukkit.broadcastMessage(main.getCosmetics().getPlayerNameColor(Bukkit.getPlayer(player.getName())) + player.getName() + "§r§a completed parkour " + parkourTime.getParkour() + " in " + parkourTime.getTime() + "s, now weekly #" + (i + 1));
                        player.sendMessage("§aWait until the end of the week to get your medal, if your position is maintained.");
                    }
                }
            }
        }
        editLeaderboard();


    }


    private void leaderboardReward(Player player, ParkourTime parkourTime,
                                   int i, boolean isWeekly) {
        String insertWeekly = "All Time ";
        if (isWeekly) {
            insertWeekly = "Weekly ";

        }
        if ((i + 1) == 1) {

            main.givePlayerXp(player, 5);
            ItemStack item = new ItemStack(Material.DIAMOND);
            ItemMeta itemMeta = item.getItemMeta();
            itemMeta.setDisplayName("§r§6" + insertWeekly + "#1 Trophy");


            List<String> lore = new ArrayList<>();
            lore.add("§7Parkour " + parkourTime.getParkour());
            lore.add("§7Time: " + parkourTime.getTime());
            lore.add("§7Date: " + getDate());
            lore.add("§7Player: " + player.getName());
            itemMeta.setLore(lore);
            item.setItemMeta(itemMeta);
            timedReward.giveReward(player, "parkourLeaderboard" + insertWeekly + parkourTime.getParkour(), 1, item);
            player.sendMessage("§aYou have been given a first place award. Click it to claim");


        } else if ((i + 1) == 2) {

            main.givePlayerXp(player, 3);
            ItemStack item = new ItemStack(Material.IRON_INGOT);
            ItemMeta itemMeta = item.getItemMeta();
            itemMeta.setDisplayName("§r§7" + insertWeekly + "#2 Trophy");


            List<String> lore = new ArrayList<>();
            lore.add("§7Parkour " + parkourTime.getParkour());
            lore.add("§7Time: " + parkourTime.getTime());
            lore.add("§7Date: " + getDate());
            lore.add("§7Player: " + player.getName());
            itemMeta.setLore(lore);
            item.setItemMeta(itemMeta);
            timedReward.giveReward(player, "parkourLeaderboard" + insertWeekly + parkourTime.getParkour(), 1, item);
            player.sendMessage("§aYou have been given a second place award. Click it to claim");

        } else if ((i + 1) == 3) {

            main.givePlayerXp(player, 2);
            ItemStack item = new ItemStack(Material.BRICK);
            ItemMeta itemMeta = item.getItemMeta();
            itemMeta.setDisplayName("§r§8" + insertWeekly + "#3 Trophy");


            List<String> lore = new ArrayList<>();
            lore.add("§7Parkour " + parkourTime.getParkour());
            lore.add("§7Time: " + parkourTime.getTime());
            lore.add("§7Date: " + getDate());
            lore.add("§7Player: " + player.getName());
            itemMeta.setLore(lore);
            item.setItemMeta(itemMeta);
            timedReward.giveReward(player, "parkourLeaderboard" + insertWeekly + parkourTime.getParkour(), 1, item);
            player.sendMessage("§aYou have been given a third place award. Click it to claim");

        } else if ((i + 1) < 11) {

            main.givePlayerXp(player, 1);

        }
    }



    private int getWeek() {
        return main.getCalendar().get(Calendar.WEEK_OF_YEAR);
    }

    public static String getDate() {

        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy");
        Date resultdate = new Date(System.currentTimeMillis());

        return sdf.format(resultdate);

    }


    public void saveData() {


        if (profiles.size() > 0) { //if there is somethign to save

            for (Map.Entry<UUID, ParkourProfile> time : profiles.entrySet()) {


                main.getConfig().set("parkour." + time.getKey(), time.getValue().toString());
            }


            for (Map.Entry<String, ArrayList<ParkourTime>> time : top10s.entrySet()) {
                for (int i = 0; i < time.getValue().size(); i++) {
                    main.getConfig().set("top10_" + time.getKey() + "." + i, time.getValue().get(i).toString());
                }
            }

            for (Map.Entry<String, ArrayList<ParkourTime>> time : top10sweekly.entrySet()) {
                for (int i = 0; i < time.getValue().size(); i++) {
                    main.getConfig().set("top10weekly_" + time.getKey() + "." + i, time.getValue().get(i).toString());
                }
            }
            for (Map.Entry<String, ArrayList<ParkourTime>> time : lasttop10sweekly.entrySet()) {
                for (int i = 0; i < time.getValue().size(); i++) {
                    main.getConfig().set("lasttop10weekly_" + time.getKey() + "." + i, time.getValue().get(i).toString());
                }
            }

            for (int i = 0; i < 10; i++) {
                if (savedReplays.containsKey(i + "")) {
                    ArrayList<Float[]> saved = savedReplays.get(i + "");
                    for (int j = 0; j < saved.size(); j++) {
                        main.getConfig().set("parkourreplay" + i + "_." + j, saved.get(j)[0] + " "+ saved.get(j)[1] + " "+ saved.get(j)[2] + " "+ saved.get(j)[3] + " "+ saved.get(j)[4] + " ");
                    }
                }
            }

            main.getConfig().set("parkourweek_", week);
            main.saveConfig();
        }

    }


    private int week = 0;

    public void restoreData() {
        System.out.println("loading data for Injata's plugin:");
        if (main.getConfig().contains("parkour")) {

            main.getConfig().getConfigurationSection("parkour").getKeys(false).forEach(key -> {
                System.out.println(main.getConfig().get("parkour." + key).toString());
                String[] data = main.getConfig().get("parkour." + key).toString().split(":");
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
        if (main.getConfig().get("parkourweek_") != null) {
            week = Integer.parseInt(main.getConfig().get("parkourweek_").toString());
        }


        //replays
        for (int i = 0; i < 10; i++) {
            if (main.getConfig().contains("parkourreplay" + i + "_")) {

                int finalI = i;
                ArrayList<Float[]> saved = new ArrayList<>();
                main.getConfig().getConfigurationSection("parkourreplay" + i + "_").getKeys(false).forEach(key -> {
                   // System.out.println(main.getConfig().get("parkourreplay" + finalI + "_." + key).toString());
                    String[] data = main.getConfig().get("parkourreplay" + finalI + "_." + key).toString().split(" ");




                    saved.add(new Float[]{Float.parseFloat(data[0]), Float.parseFloat(data[1])
                            , Float.parseFloat(data[2]), Float.parseFloat(data[3])
                            , Float.parseFloat(data[4])});



                });
                System.out.println("resotred parkour "  + finalI + " recording");
                savedReplays.put(finalI + "", saved);
            }
            main.getConfig().set("parkourreplay" + i + "_", null);
        }


        for (int i = 0; i < 10; i++) {
            saveTop10(i + "");
        }
        main.getConfig().set("parkour", null);
        for (int i = 0; i < 10; i++) {
            main.getConfig().set("top10_" + i, null);
        }
        main.getConfig().set("parkourweek_", null);
        for (int i = 0; i < 10; i++) {
            main.getConfig().set("top10weekly_" + i, null);
        }

        for (int i = 0; i < 10; i++) {
            main.getConfig().set("lasttop10weekly_" + i, null);
        }
    }

    private void saveTop10(String parkourName) {
        String fullName = "top10_" + parkourName;
        if (main.getConfig().contains(fullName)) {
            ArrayList<ParkourTime> top = new ArrayList<>();
            main.getConfig().getConfigurationSection(fullName).getKeys(false).forEach(key -> {
                System.out.println(main.getConfig().get(fullName + "." + key).toString());

                String[] data = main.getConfig().get(fullName + "." + key).toString().split(" ");

                double time = Double.parseDouble(data[1]);
                String parkour = data[2];
                UUID uuid = UUID.fromString(data[0]);
                String name = data[3];

                ParkourTime parkourTime = new ParkourTime(name, uuid, time, parkour);
                top.add(parkourTime);


            });
            top10s.put(parkourName, top);
        } else {
            top10s.put(parkourName, new ArrayList<>());
        }

        String fullName2 = "top10weekly_" + parkourName;
        if (main.getConfig().contains(fullName2)) {
            ArrayList<ParkourTime> top = new ArrayList<>();
            main.getConfig().getConfigurationSection(fullName2).getKeys(false).forEach(key -> {
                System.out.println(main.getConfig().get(fullName2 + "." + key).toString());

                String[] data = main.getConfig().get(fullName2 + "." + key).toString().split(" ");

                double time = Double.parseDouble(data[1]);
                String parkour = data[2];
                UUID uuid = UUID.fromString(data[0]);
                String name = data[3];

                ParkourTime parkourTime = new ParkourTime(name, uuid, time, parkour);
                top.add(parkourTime);


            });
            top10sweekly.put(parkourName, top);
        } else {
            top10sweekly.put(parkourName, new ArrayList<>());
        }

        String fullName3 = "lasttop10weekly_" + parkourName;
        if (main.getConfig().contains(fullName3)) {
            ArrayList<ParkourTime> top = new ArrayList<>();
            main.getConfig().getConfigurationSection(fullName3).getKeys(false).forEach(key -> {
                System.out.println(main.getConfig().get(fullName3 + "." + key).toString());

                String[] data = main.getConfig().get(fullName3 + "." + key).toString().split(" ");

                double time = Double.parseDouble(data[1]);
                String parkour = data[2];
                UUID uuid = UUID.fromString(data[0]);
                String name = data[3];

                ParkourTime parkourTime = new ParkourTime(name, uuid, time, parkour);
                top.add(parkourTime);


            });
            lasttop10sweekly.put(parkourName, top);
        } else {
            lasttop10sweekly.put(parkourName, new ArrayList<>());
        }

        //    String fullName4 = "parkourrecordings_" + parkourName;
        //  if (main.getConfig().contains(fullName4)) {
        //      ArrayList<ParkourTime> top = new ArrayList<>();
        //      main.getConfig().getConfigurationSection(fullName4).getKeys(false).forEach(key -> {


        //         String[] data = main.getConfig().get(fullName4 + "." + key).toString().split(" ");

        //          double time = Double.parseDouble(data[1]);
        //          String parkour = data[2];
        ////          UUID uuid = UUID.fromString(data[0]);
        //           String name = data[3];
//
        //          ParkourTime parkourTime = new ParkourTime(name, uuid, time, parkour);
        //          top.add(parkourTime);


        //       });
        //        lasttop10sweekly.put(parkourName, top);
        //    } else {
        //         lasttop10sweekly.put(parkourName, new ArrayList<>());
        //     }
    }
}




package me.injata.arneo.admin;

import io.papermc.paper.math.Rotations;
import me.injata.arneo.Main;
import org.bukkit.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.*;

public class Recording implements Listener, CommandExecutor {

    private static final int MAX_RECORD_SIZE = 500;
    private Main main;

    public Recording(Main main) {
        this.main = main;
    }


    private void help(CommandSender sender) {
        sender.sendMessage("§c/recording play (name) (player) - player first hand experience");
        sender.sendMessage("§c/recording play (name) - armor stand emulates movement");
        sender.sendMessage("§c/recording help - this info");
        sender.sendMessage("§c/recording list - all recordings");
        sender.sendMessage("§c/recording remove (recording)");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!label.equalsIgnoreCase("recording")) {
            return false;
        }

        if (!sender.isOp()) {
            sender.sendMessage("§cMust be at least admin to use this feature");
            return true;
        }


        if (args.length < 2) {
            if (args.length == 1) {
                if (args[0].equalsIgnoreCase("list")) {
                    sender.sendMessage("§cRecordings:");
                    for (String key : savedReplays.keySet()) {
                        sender.sendMessage("§c" + key);
                    }
                    sender.sendMessage("§c--------------------------");
                    return true;
                }
            }
            help(sender);
            return true;
        }
        if (args.length == 2) {
            if (args[0].equalsIgnoreCase("play")) {
                startReplay(args[1], Bukkit.getWorld("world_old"));
                return true;
            } else if (args[0].equalsIgnoreCase("remove")) {
                savedReplays.remove(args[1]);
                return true;
            }
            help(sender);
            return true;
        }

        if (args[0].equalsIgnoreCase("play")) {

            replayPlayer(args[1], Bukkit.getWorld("world_old"), Bukkit.getPlayer(args[2]));
            return true;
        }

        help(sender);
        return true;
    }

    @EventHandler
    public void clickRecord(PlayerInteractEvent e) {
        if (e.getPlayer().getInventory().getItemInMainHand().getItemMeta() == null) {
            return;
        }
        if (!e.getPlayer().getInventory().getItemInMainHand().getItemMeta().getDisplayName().equals(main.getCustomItems().getCustomItem("startrecord").getItemMeta().getDisplayName())) {
            return;
        }
        if (e.getPlayer().getInventory().getItemInMainHand().getItemMeta().getLore() == null) {
            return;
        }
        record(e.getPlayer().getInventory().getItemInMainHand().getItemMeta().getLore().get(0).replace("§7", ""), e.getPlayer());

    }

    @EventHandler
    public void endRecord(PlayerInteractEvent e) {
        if (e.getPlayer().getInventory().getItemInMainHand().getItemMeta() == null) {
            return;
        }
        if (!e.getPlayer().getInventory().getItemInMainHand().getItemMeta().getDisplayName().equals(main.getCustomItems().getCustomItem("endrecord").getItemMeta().getDisplayName())) {
            return;
        }
        if (e.getPlayer().getInventory().getItemInMainHand().getItemMeta().getLore() == null) {
            return;
        }
        currentlyRecording.remove(e.getPlayer().getInventory().getItemInMainHand().getItemMeta().getLore().get(0).replace("§7", ""));
        e.getPlayer().sendMessage("recording ended");
    }

    @EventHandler
    public void cancelRecord(PlayerInteractEvent e) {
        if (e.getPlayer().getInventory().getItemInMainHand().getItemMeta() == null) {
            return;
        }
        if (!e.getPlayer().getInventory().getItemInMainHand().getItemMeta().getDisplayName().equals(main.getCustomItems().getCustomItem("cancelrecord").getItemMeta().getDisplayName())) {
            return;
        }
        if (e.getPlayer().getInventory().getItemInMainHand().getItemMeta().getLore() == null) {
            return;
        }
        String value = e.getPlayer().getInventory().getItemInMainHand().getItemMeta().getLore().get(0).replace("§7", "");
        savedReplays.remove(value);
        currentlyRecording.remove(value);
        e.getPlayer().sendMessage("recording cancelled");
    }

    private HashMap<String, Boolean> currentlyRecording = new HashMap<>();

    private void record(String recording, Player player) {
        if (currentlyRecording.containsKey(recording)) {
            player.sendMessage("already recording");
            return;
        }
        player.sendMessage("recording started");
        if (savedReplays.containsKey(recording)) {
            player.sendMessage("(overwriting original recording)");
        }
        savedReplays.put(recording, new ArrayList<>());
        currentlyRecording.put(recording, true);
        new BukkitRunnable() {

            int iterations = 0;


            @Override
            public void run() {
                //    System.out.println("parkour going");
                if (!savedReplays.containsKey(recording)) {
                    cancel();
                    return;
                }
                if (!currentlyRecording.containsKey(recording)) {
                    cancel();
                    return;
                }
                iterations++;
                ArrayList<Float[]> replay = savedReplays.get(recording);
                Location location = player.getLocation();
                replay.add(new Float[]{(float) location.getX(), (float) location.getY(), (float) location.getZ(), location.getPitch(), location.getYaw(), player.isSneaking() ? 1f : 0f});
                savedReplays.put(recording, replay);

                if (iterations > 20 * MAX_RECORD_SIZE) {
                    player.sendMessage("recording ended");
                    cancel();
                }
            }

        }.runTaskTimer(main, 0, 1);
    }

    private HashMap<String, ArrayList<Float[]>> savedReplays = new HashMap<>();

    private ArrayList<Entity> removeEntites = new ArrayList<>();

    public void onDisable() {
        for (Entity entity : removeEntites) {
            entity.remove();
        }
    }

    private void replayPlayer(String parkour, World world, Player player) {
        ArrayList<Float[]> replay = new ArrayList<>();
        if (!savedReplays.containsKey(parkour)) {
            ArrayList<Float[]> parkourRecording = main.getParkour().getParkourRecording(parkour.replace("parkour_", ""));
            if (parkourRecording.size() == 0) {
                return;
            }
            replay.addAll(parkourRecording);
        } else {
            replay.addAll(savedReplays.get(parkour));
        }


        new BukkitRunnable() {

            int iterations = 0;


            @Override
            public void run() {
                Float[] frame = replay.get(iterations);


                // player..setDirection(c);


                player.teleport(new Location(world, frame[0], frame[1], frame[2], frame[4], frame[3]));
                player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 10000, 1, true, false));

                if (replay.size() > iterations + 1) {
                    float xvel = replay.get(iterations + 1)[0] - frame[0];
                    float yvel = replay.get(iterations + 1)[1] - frame[1];
                    float zvel = replay.get(iterations + 1)[2] - frame[2];
                    player.setVelocity(new Vector(xvel, yvel, zvel));

                }
                iterations++;

                if (iterations >= replay.size()) {
                    cancel();

                }

                if (iterations > 20 * MAX_RECORD_SIZE) {
                    cancel();

                }
            }

        }.runTaskTimer(main, 0, 1);
    }

    private void startReplay(String parkour, World world) {
        ArrayList<Float[]> replay = new ArrayList<>();
        if (!savedReplays.containsKey(parkour)) {
            ArrayList<Float[]> parkourRecording = main.getParkour().getParkourRecording(parkour.replace("parkour_", ""));
            if (parkourRecording.size() == 0) {
                return;
            }
            replay.addAll(parkourRecording);
        } else {
            replay.addAll(savedReplays.get(parkour));
        }

        ArmorStand armorStand = (ArmorStand) world.spawnEntity(world.getBlockAt(0, 0, 0).getLocation(), EntityType.ARMOR_STAND);
        //   explosion1.setVisible(false);

        ItemStack item = new ItemStack(Material.PLAYER_HEAD, 1);
        SkullMeta meta = (SkullMeta) item.getItemMeta();

        item.setItemMeta(meta);

        armorStand.setCanMove(false);
        armorStand.setArms(true);

        armorStand.setInvulnerable(true);
        armorStand.setGravity(false);
        armorStand.setItem(EquipmentSlot.HEAD, item);
        removeEntites.add(armorStand);
        armorStand.setBasePlate(false);
        new BukkitRunnable() {

            int iterations = 0;


            @Override
            public void run() {
                Float[] frame = replay.get(iterations);
                armorStand.teleport(new Location(world, frame[0], frame[1], frame[2]));

                armorStand.setRotation(frame[4], frame[3]);
                armorStand.setHeadRotations(Rotations.ofDegrees(frame[3], 0, 0));

                if (frame.length > 5) {
                    if (frame[5] == 1f) {
                        armorStand.setBodyRotations(Rotations.ofDegrees(30f, 0, 0));
                    } else {
                        armorStand.setBodyRotations(Rotations.ofDegrees(0f, 0, 0));
                    }
                }

                iterations++;

                if (iterations >= replay.size()) {
                    cancel();
                    armorStand.remove();
                    removeEntites.remove(armorStand);
                }

                if (iterations > 20 * MAX_RECORD_SIZE) {

                    cancel();
                    armorStand.remove();
                    removeEntites.remove(armorStand);
                }
            }

        }.runTaskTimer(main, 0, 1);
    }

    public void saveData() {


        String names = "";
        for (String key : savedReplays.keySet()) {

            ArrayList<Float[]> saved = savedReplays.get(key);
            for (int j = 0; j < saved.size(); j++) {
                String output = "";
                for (int i = 0; i < saved.get(j).length; i++) {
                    output = output + saved.get(j)[i] + " ";
                }
                main.getConfig().set("recording_" + key + "_." + j, output);

            }
            names = names + key + " ";

        }
        main.getConfig().set("recordingnames_", names);

        main.saveConfig();


    }


    public void restoreData() {


        if (main.getConfig().contains("recordingnames_")) {
            String[] names = main.getConfig().get("recordingnames_").toString().split(" ");


            for (int i = 0; i < names.length; i++) {
                if (main.getConfig().contains("recording_" + names[i] + "_")) {

                    int finalI = i;
                    ArrayList<Float[]> saved = new ArrayList<>();

                    main.getConfig().getConfigurationSection("recording_" + names[i] + "_").getKeys(false).forEach(key -> {
                        // System.out.println(main.getConfig().get("parkourreplay" + finalI + "_." + key).toString());
                        String[] data = main.getConfig().get("recording_" + names[finalI] + "_." + key).toString().split(" ");

                        boolean hasShift = false;
                        if (data.length > 5) {
                            if (data[5].equals("1") || data[5].equals("1.0") || data[5].equals("0") || data[5].equals("0.0")) {
                                saved.add(new Float[]{Float.parseFloat(data[0]), Float.parseFloat(data[1])
                                        , Float.parseFloat(data[2]), Float.parseFloat(data[3])
                                        , Float.parseFloat(data[4]), Float.parseFloat(data[5])});
                                hasShift = true;
                            }
                        }
                        if (!hasShift) {
                            saved.add(new Float[]{Float.parseFloat(data[0]), Float.parseFloat(data[1])
                                    , Float.parseFloat(data[2]), Float.parseFloat(data[3])
                                    , Float.parseFloat(data[4])});
                        }


                    });

                    savedReplays.put(names[finalI], saved);
                }
            }
        }


    }


}

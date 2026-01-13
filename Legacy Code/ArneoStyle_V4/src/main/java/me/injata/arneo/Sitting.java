package me.injata.arneo;


import com.sk89q.worldedit.world.block.BlockType;

import io.papermc.paper.event.player.PlayerDeepSleepEvent;
import it.unimi.dsi.fastutil.Hash;

import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.*;
import org.bukkit.block.Bed;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.player.PlayerBedLeaveEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.event.vehicle.VehicleExitEvent;
import org.bukkit.scheduler.BukkitRunnable;

import java.lang.reflect.InvocationTargetException;
import java.util.*;

import static org.bukkit.Bukkit.getServer;

public class Sitting implements Listener, CommandExecutor {

    private Main main;
    private static final Long EXPIRE_TIME = 15L;


    private static final int SNEAK_RADIUS = 3;
    private HashMap<String, String> requests = new HashMap<>();
    private ArrayList<Entity> minecarts = new ArrayList<>();
    private HashMap<String, String> sittingLocations = new HashMap<>();

    private HashMap<String, Boolean> playersSitting = new HashMap<>();
    private HashMap<String, Material> playersLaying = new HashMap<>();
    private HashMap<Location, Material> layingblocks = new HashMap<>();


    public Sitting(Main main) {

        this.main = main;


    }
    // public  void layPlayer(Player p) {
    //     Bukkit.dispatchCommand(main.getConsole(),"disguiseplayer " + p.getName() + " Player " + p.getName()
    //             + " setCustomNameVisible true setSleeping true setCustomName \""+main.getCosmetics().getPlayerNameColor(p) + p.getDisplayName().replace("~","") + "§7 (" + p.getName() + ")\"");
    // }

    // public  void unDisguise(Player p) {
    //    Bukkit.dispatchCommand(main.getConsole(),"disguiseplayer " + p.getName() + " Player " + p.getName()
    //            + " setCustomNameVisible true setSleeping false setCustomName \""+main.getCosmetics().getPlayerNameColor(p) + p.getDisplayName().replace("~","") + "§7 (" + p.getName() + ")\"");
    //    // Without api : dispatch the command '/undisplayer <player>'
    //}


    //  public void blockBreakEffect(Player player, org.bukkit.util.Vector vector, int step, int randId) {
    //      PacketContainer container = new PacketContainer(PacketType.Play.Server.BLOCK_CHANGE);
    //      container.getBlockPositionModifier().write(0, new BlockPosition(vector));
//
    //      container.getIntegers()
    //              .write(0, randId)
    //              .write(1, step);
    //     execute(player, container);
    // }
    // void execute(Player receiver, PacketContainer container) {
//
    //         ProtocolLibrary.getProtocolManager().sendServerPacket(receiver, container);
//
    // }
    @EventHandler
    public void cancelSleep(PlayerDeepSleepEvent e) {


        e.setCancelled(true);
    }

    private void playerLay(Player player, Location location) {
        if (!main.isSafe(player)) {
            return;
        }

        if (playersSitting.containsKey(player.getUniqueId().toString())) {
            return;
        }
        if (!playersLaying.containsKey(player.getUniqueId().toString())) {
            double xint = location.getBlockX();
            double yint = location.getBlockY();
            double zint = location.getBlockZ();
            String key = xint + "_" + yint + "_" + zint;
            String key2 = xint + "_" + yint + "_" + (zint + 1);
            if (sittingLocations.containsKey(key) || sittingLocations.containsKey(key2)) {
                player.sendMessage("§aThere is already a player lying there");
                return;
            }
            if (!(player.getLocation().add(0,-1,0).getBlock().getType() == Material.RED_WOOL
                    ||player.getLocation().add(0,-1,0).getBlock().getType() == Material.GREEN_WOOL
                    ||player.getLocation().add(0,-1,0).getBlock().getType() == Material.BROWN_WOOL
                    || player.getLocation().getBlock().getType() == Material.RED_CARPET
                    || player.getLocation().getBlock().getType() == Material.GREEN_CARPET
                    || player.getLocation().getBlock().getType() == Material.BROWN_CARPET)) {
                player.sendMessage("§cMust be standing on wool or carpet");
                return;
            }
            if (!(player.getLocation().add(0,-1,1).getBlock().getType() == Material.RED_WOOL
                    ||player.getLocation().add(0,-1,1).getBlock().getType() == Material.GREEN_WOOL
                    ||player.getLocation().add(0,-1,1).getBlock().getType() == Material.BROWN_WOOL
                    || player.getLocation().add(0,0,1).getBlock().getType() == Material.RED_CARPET
                    || player.getLocation().add(0,-1,1).getBlock().getType() == Material.GREEN_CARPET
                    || player.getLocation().add(0,-1,1).getBlock().getType() == Material.BROWN_CARPET)) {
                player.sendMessage("§cMust be standing on wool or carpet");
                return;
            }
            Location blockLocation = location.getBlock().getLocation();
            Material type = location.getBlock().getType();
            playersLaying.put(player.getUniqueId().toString(), type);
            layingblocks.put(blockLocation, type);
            sittingLocations.put(key, player.getName());
            sittingLocations.put(key2, player.getName());
            Block block = blockLocation.getBlock();
            block.setType(Material.RED_BED);
            BlockData data = block.getBlockData();


            org.bukkit.block.data.type.Bed bedHeadData = (org.bukkit.block.data.type.Bed) data; //bed import is org.bukkit.block.data.type.bed

            bedHeadData.setPart(org.bukkit.block.data.type.Bed.Part.HEAD);

            block.setBlockData(bedHeadData);


            //   PacketPlayOutBed
            player.sleep(location, false);
            Bukkit.getScheduler().scheduleSyncDelayedTask(main, () -> {
                player.sendBlockChange(blockLocation, Bukkit.createBlockData(type));

            }, 3L);


            new BukkitRunnable() {
                @Override
                public void run() {
                    if (!player.isSleeping()) {

                        cancel();
                    } else {
                        List<Entity> entities = player.getNearbyEntities(40, 40, 40);
                        for (Entity entity : entities) {
                            if (entity instanceof Player) {
                                ((Player) entity).sendBlockChange(blockLocation, Bukkit.createBlockData(type));
                            }
                        }
                    }


                }
            }.runTaskTimer(main, 0, 10);
        }
    }

    @EventHandler
    public void playerClickPacket(PlayerInteractEvent e) {
        if (e.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        if (!layingblocks.containsKey(e.getClickedBlock().getLocation())) {
            return;
        }
        e.setCancelled(true);
        Bukkit.getScheduler().scheduleSyncDelayedTask(main, () -> {
            e.getPlayer().sendBlockChange(e.getClickedBlock().getLocation(), Bukkit.createBlockData(layingblocks.get(e.getClickedBlock().getLocation())));
        }, 1L);
    }


    @EventHandler
    public void endLay(PlayerBedLeaveEvent e) {
        e.setSpawnLocation(false);

        Player player = e.getPlayer();
        if (!playersLaying.containsKey(player.getUniqueId().toString())) {
            return;
        }
        e.getBed().getLocation().getBlock().setType(playersLaying.get(player.getUniqueId().toString()));
        playersLaying.remove(player.getUniqueId().toString());
        layingblocks.remove(e.getBed().getLocation().getBlock().getLocation());
        double xint = e.getBed().getLocation().getBlockX();
        double yint = e.getBed().getLocation().getBlockY();
        double zint = e.getBed().getLocation().getBlockZ();
        String key = xint + "_" + yint + "_" + zint;
        String key2 = xint + "_" + yint + "_" + (zint + 1);
        sittingLocations.remove(key);
        sittingLocations.remove(key2);
        e.getBed().getLocation();

    }

    public boolean isDay(World world) {

        long time = world.getTime();
        return time < 12300 || time > 23850;

    }

    public boolean onLay(CommandSender sender, Command command, String label, String[] args) {
        if (!label.equalsIgnoreCase("lay")) {

            //   block1.setBlockData(team.getBedType().createBlockData(data -> ((Bed) data).setPart(Bed.Part.HEAD)), false);

            return true;
        }

        if (args.length < 1) {
            if (getServer().getPlayer(sender.getName()) == null) {
                return true;


            }

            if (isDay(Bukkit.getPlayer(sender.getName()).getWorld())) {
                return true;
            }


            Player player = (Bukkit.getPlayer(sender.getName()));
            if (player.getLocation().add(0, -1, 0).getBlock().getType() == Material.AIR) {
                return true;
            }
            if (player.getLocation().add(0, -1, 0).getBlock().getType() == Material.BARRIER) {
                return true;
            }
            if (player.getLocation().add(0, -1, 0).getBlock().getType() == Material.GLOWSTONE) {
                return true;
            }
            playerLay(player, player.getLocation());
            return true;

        }

        if (getServer().getPlayer(sender.getName()) != null) {
            if (main.getRanks().getPlayerRank(Bukkit.getPlayer(sender.getName()).getUniqueId()).getAdminPower() < 1) {
                sender.sendMessage("§cMust be an admin to use.");
                return true;
            }
        }
        if (args.length == 4) {
            if (getServer().getPlayer(args[0]) == null) {
                return true;
            }
            Player player = (Bukkit.getPlayer(args[0]));
            if (isDay(player.getWorld())) {
                return true;
            }
            double x = Double.parseDouble(args[1]);
            double y = Double.parseDouble(args[2]);
            double z = Double.parseDouble(args[3]);
            int xint = (int) x;
            int yint = (int) y;
            int zint = (int) z;
            double xoffset = x - xint;
            double yoffset = y - yint;
            double zoffset = z - zint;
            playerLay(player, player.getWorld().getBlockAt(xint, yint, zint).getLocation().add(0.5 + xoffset, -1 + yoffset, 0.5 + zoffset));

            return true;
        }

        return true;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!label.equalsIgnoreCase("sit")) {
            onLay(sender, command, label, args);
            return true;
        }

        if (args.length < 1) {
            if (getServer().getPlayer(sender.getName()) != null) {

                Player player = Bukkit.getPlayer(sender.getName());
                if (playersLaying.containsKey(player.getUniqueId().toString())) {
                    return true;
                }
                if (playersSitting.containsKey(player.getUniqueId().toString())) {
                    return true;
                }
                if (main.isSafe(player)) {
                    sitCoordinates(player, player.getLocation().getX(), player.getLocation().getY() - 1f, player.getLocation().getZ());
                }
            }
            return true;
            //    sendHelp(sender);
        }

        if (getServer().getPlayer(sender.getName()) != null) {
            if (args.length == 1) {
                if (getServer().getPlayer(args[0]) != null) {
                    initiateSneak(Bukkit.getPlayer(sender.getName()), Bukkit.getPlayer(args[0]));
                    return true;
                }
            }


        }
        if (args.length == 1) {
            sender.sendMessage("§aPlayer offline");
            return true;
        }
        if (getServer().getPlayer(sender.getName()) != null) {
            if (main.getRanks().getPlayerRank(Bukkit.getPlayer(sender.getName()).getUniqueId()).getAdminPower() < 1) {
                sender.sendMessage("§cMust be an admin to use.");
                return true;
            }

        }
        if (args.length == 2) {
            if (getServer().getPlayer(args[1]) == null || getServer().getPlayer(args[0]) == null) {
                return true;


            }
            Bukkit.getPlayer(args[0]).addPassenger(Bukkit.getPlayer((args[1])));
            return true;
        }
        if (args.length == 3) {
            sendHelp(sender);

            return true;
        }

        if (args.length == 4) {
            if (getServer().getPlayer(args[0]) == null) {
                return true;
            }
            Player player = (Bukkit.getPlayer(args[0]));

            double x = Double.parseDouble(args[1]);
            double y = Double.parseDouble(args[2]);
            double z = Double.parseDouble(args[3]);

            sitCoordinates(player, x + 0.5, y, z + 0.5);

            return true;
        }


        return true;
    }


    private void sitCoordinates(Player player, double x, double y, double z) {
        int xint = (int) x;
        int yint = (int) y;
        int zint = (int) z;
        double xoffset = x - xint;
        double yoffset = y - yint;
        double zoffset = z - zint;
        String key = xint + "_" + yint + "_" + zint;

        if (sittingLocations.containsKey(key)) {
            player.sendMessage("§aThere is already a player sitting there");
            return;
        }


        Entity entity = player.getWorld().spawnEntity(player.getWorld().getBlockAt(xint, yint, zint).getLocation().add(xoffset, -1 + yoffset, zoffset), EntityType.ARMOR_STAND);

        entity.setInvulnerable(true);
        ((ArmorStand) entity).setVisible(false);

        ((ArmorStand) entity).setCanMove(false);
        ((ArmorStand) entity).setGravity(false);
        removeEntites.add(entity);
        entity.addPassenger(player);

        sittingLocations.put(key, player.getName());
        playersSitting.put(player.getUniqueId().toString(), true);


        minecarts.add(entity);
        new BukkitRunnable() {
            @Override
            public void run() {
                if (!entity.getPassengers().contains(player)) {
                    entity.remove();
                    removeEntites.remove(entity);
                    minecarts.remove(entity);
                    sittingLocations.remove(key);
                    playersSitting.remove(player.getUniqueId().toString());
                    cancel();
                } else {
                    entity.setRotation(player.getLocation().getYaw(), player.getLocation().getPitch());
                }


            }
        }.runTaskTimer(main, 0, 10);
    }


    private void sendHelp(CommandSender sender) {
        sender.sendMessage("§a/sit");
        sender.sendMessage("§a/sit (player)");
        sender.sendMessage("§a/lay");

        sender.sendMessage("§aAdmin only:");
        sender.sendMessage("§a/sit (player) (player)");
        sender.sendMessage("§a/sit (player) x y z");
        sender.sendMessage("§a/lay (player) x y z");
    }

    private void initiateSneak(Player player1, Player player2) {
        if (!main.isSafe(player1)) {

            return;
        }


        if (requests.getOrDefault(player1.getUniqueId().toString(), "").equals(player2.getUniqueId().toString())) {

        } else if (requests.getOrDefault(player2.getUniqueId().toString(), "").equals(player1.getUniqueId().toString())) {

            if (player1.getLocation().distance(player2.getLocation()) < SNEAK_RADIUS) {
                player1.addPassenger(player2);
                requests.remove(player2.getUniqueId().toString());
            } else {
                player2.sendMessage("§aToo far away to sit on!");
            }


        } else {

            if (!main.getCosmetics().playerHasCosmetic(player1, main.getCustomItems().getCustomItem("sitonplayer").getItemMeta().getDisplayName())) {
                //player1.sendMessage("§aMust have the 'Sit on Players' Cosmetic to send a request");
                return;
            }

            TextComponent message = new TextComponent(main.getCosmetics().getPlayerNameColor(Bukkit.getPlayer(player1.getName()))
                    + player1.getDisplayName().replace("~", "") + " §r§aSent a request so sit on you. Click to accept");

            message.setClickEvent(new net.md_5.bungee.api.chat.ClickEvent(net.md_5.bungee.api.chat.ClickEvent.Action.RUN_COMMAND, "/sit " + player1.getName()));
            message.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder("Allow to sit on you").create()));
            player2.playSound(player2.getLocation(), Sound.ENTITY_ARROW_HIT, 30, 20);
            player2.spigot().sendMessage(message);
            requests.put(player1.getUniqueId().toString(), player2.getUniqueId().toString());
            player1.sendMessage("§aRequest sent");
            Bukkit.getScheduler().scheduleSyncDelayedTask(main, () -> {
                if (requests.containsKey(player1.getUniqueId().toString())) {
                    player1.sendMessage("§aYour request expired");
                    player2.sendMessage(main.getCosmetics().getPlayerNameColor(Bukkit.getPlayer(player1.getName()))
                            + player1.getDisplayName().replace("~", "") + "§r§a's sitting request expired");
                    requests.remove(player1.getUniqueId().toString());
                }
            }, 20 * EXPIRE_TIME);

        }


    }


    @EventHandler
    public void sitPlayer(PlayerInteractEntityEvent e) {
        if (!(e.getRightClicked() instanceof Player victim)) {
            return;
        }


        if (e.getPlayer().isSneaking()) {
            initiateSneak(e.getPlayer(), victim);
        }
        //  victim.addPassenger(e.getPlayer());//getpassengers//feed people food
    }

    public void save() {
        for (Entity minecart : minecarts) {
            minecart.remove();
        }
        for (Location l : layingblocks.keySet()) {
            l.getBlock().setType(layingblocks.get(l));
        }
    }


    private ArrayList<Entity> removeEntites = new ArrayList<>();

    public void onDisable() {
        for (Entity entity : removeEntites) {
            entity.remove();
        }
    }

}



package me.injata.arneo.admin;

import me.injata.arneo.Main;
import me.injata.arneo.clans.ClanHandler;
import me.injata.arneo.clans.MarriageHandler;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.util.RayTraceResult;

import java.util.*;

import static org.bukkit.Bukkit.getServer;


public class BlockProtection implements Listener, CommandExecutor {

    private Main main;

    public BlockProtection(Main main) {
        this.main = main;
    }

    private HashMap<String, String> blocks = new HashMap<>();

    private String shareClan = "[shareclan]";
    private String admin = "[adminpower]";



    private void sendCommandList(CommandSender sender) {
        sender.sendMessage("§a/Blockprotection List");
        sender.sendMessage("§a/Blockprotection info");
        sender.sendMessage("§a/Blockprotection (location) Unlock");
        sender.sendMessage("§a/Blockprotection (location) add (Player)/" + shareClan + "/" + admin + "(num)");
        sender.sendMessage("§a(where num=1 is mods+, num=2 is admins+, num=3 is owner)");
    }


    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!label.equalsIgnoreCase("blockprotection")) {
            return false;
        }
        if (main.getRanks().getPlayerRank(Bukkit.getPlayer(sender.getName()).getUniqueId()).getAdminPower() < 1) {
            sender.sendMessage("§cMust be an admin to use.");
            return true;
        }
        if (!(args.length > 0)) {

            sendCommandList(sender);

            return true;
        }

        if (!(args.length > 1)) {
            if (args[0].equalsIgnoreCase("list")) {
                String list = "§a";
                for (String s : blocks.keySet()) {
                    list = list + "\n" + s + " " + playerNames2(s) + " " + getBlockAt(s, Bukkit.getPlayer(sender.getName()).getWorld()).getType();
                }
                sender.sendMessage(list);
            } else if (args[0].equalsIgnoreCase("info")) {


                Player p = Bukkit.getPlayer(sender.getName());
                RayTraceResult res = p.getWorld().rayTrace(p.getEyeLocation(), p.getEyeLocation().getDirection()
                        , 3D, FluidCollisionMode.ALWAYS, true, 1, entity -> !entity.equals((Entity) p));

                if (res == null) {
                    sender.sendMessage("§cNo block hit");
                    return true;
                }

                String key;
                Block block = res.getHitBlock();
                if (block != null) {
                    key = getKey(res.getHitBlock().getLocation());
                    if (blocks.containsKey(key)) {
                        sender.sendMessage("§a" + playerNames2(key));
                    } else {
                        sender.sendMessage("§cblock has no protection");
                    }
                } else {
                    sender.sendMessage("§cNo block hit");
                    return true;
                }

                return true;
            }else if (args[0].equalsIgnoreCase("remove")) {


                Player p = Bukkit.getPlayer(sender.getName());
                RayTraceResult res = p.getWorld().rayTrace(p.getEyeLocation(), p.getEyeLocation().getDirection()
                        , 3D, FluidCollisionMode.ALWAYS, true, 1, entity -> !entity.equals((Entity) p));

                if (res == null) {
                    sender.sendMessage("§cNo block hit");
                    return true;
                }

                String key;
                Block block = res.getHitBlock();
                if (block != null) {
                    key = getKey(res.getHitBlock().getLocation());
                    blocks.remove(key);
                    sender.sendMessage("§cblock removed");
                } else {
                    sender.sendMessage("§cNo block hit");
                    return true;
                }

                return true;
            }else {
                sendCommandList(sender);
            }
            return true;
        }

        String key = args[0];
        String action = args[1];

        if (args.length > 2) {
            String player = args[2];

            if (action.equalsIgnoreCase("add")) {
                if (getServer().getPlayer(player) == null) {

                    if (player.equals(shareClan)) {

                        if (blocks.containsKey(key)) {
                            if (hasPlayer(shareClan, key)) {
                                sender.sendMessage("§cClan has access");
                            } else {
                                String current = blocks.get(key);
                                current = current + "_" + shareClan + "";
                                blocks.put(key,current);
                                sender.sendMessage("§cAdded " +shareClan+ " §cto the access list.");
                                sender.sendMessage("§c(" + playerNames2(key) + ")");
                            }
                        } else {

                            sender.sendMessage("§cnot yet an owner of the block");
                        }
                        return true;
                    } else if (player.contains(admin)) {

                        if (blocks.containsKey(key)) {
                            if (hasPlayer(player, key)) {
                                sender.sendMessage("§cthat admin level has access");
                            } else {
                                String current = blocks.get(key);
                                current = current + "_" + player + "";
                                blocks.put(key,current);
                                sender.sendMessage("§cAdded " +player+ " §cto the access list.");
                                sender.sendMessage("§c(" + playerNames2(key) + ")");
                            }
                        } else {

                            sender.sendMessage("§cnot yet an owner of the block");
                        }
                        return true;
                    } else {
                        sender.sendMessage("§cPlayer is offline");
                        return true;
                    }


                }

                commandAddLocation(key,player,sender);
            }
        } else {
            if (key.equalsIgnoreCase("add")) {
                Player p = Bukkit.getPlayer(sender.getName());
                RayTraceResult res = p.getWorld().rayTrace(p.getEyeLocation(), p.getEyeLocation().getDirection()
                        , 3D, FluidCollisionMode.ALWAYS, true, 1, entity -> !entity.equals((Entity) p));

                if (res ==null) {
                    sender.sendMessage("§cNo block hit");
                    return true;
                }

                Block block = res.getHitBlock();

                if (block !=null) {
                    String key2 = getKey(block.getLocation());
                    String player = args[1];
                    if (getServer().getPlayer(player) == null) {

                        if (player.equals(shareClan)) {

                            if (blocks.containsKey(key2)) {
                                if (hasPlayer(shareClan, key2)) {
                                    sender.sendMessage("§cClan has access");
                                } else {
                                    String current = blocks.get(key2);
                                    current = current + "_" + shareClan + "";
                                    blocks.put(key2,current);
                                    sender.sendMessage("§cAdded " +shareClan+ " §cto the access list.");
                                    sender.sendMessage("§c(" + playerNames2(key2) + ")");
                                }
                            } else {

                                sender.sendMessage("§cnot yet an owner of the block");
                            }
                            return true;
                        } else {
                            sender.sendMessage("§cPlayer is offline");
                            return true;
                        }


                    }

                    commandAddLocation(key2,player,sender);
                } else {
                    sender.sendMessage("§cNo block hit");
                }

            }else if (action.equalsIgnoreCase("unlock")) {
                blocks.remove(key);
                sender.sendMessage("§aBlock unlocked");
            }
        }




        return true;
    }

    private HashMap<String, Long> minTimings = new HashMap<>();

    private void commandAddLocation(String key, String player, CommandSender sender) {
        if (blocks.containsKey(key)) {
            if (hasPlayer(Bukkit.getPlayer(player).getUniqueId().toString(), key)) {
                sender.sendMessage("§cAlready has access");
            } else {
                String current = blocks.get(key);
                current = current + "_" + Bukkit.getPlayer(player).getUniqueId() + "";
                blocks.put(key,current);
                sender.sendMessage("§cAdded " + player + " §cto the access list.");
                sender.sendMessage("§c(" + playerNames2(key) + ")");
            }
        } else {
            blocks.put(key,Bukkit.getPlayer(player).getUniqueId().toString());
            sender.sendMessage("§cAdded " + player + " §cto the access list.");
            sender.sendMessage("§c(" + playerNames2(key) + ")");
        }
    }
    private Block isOnBlock(Player player, Material material) {
        Block block = testBlock(player.getLocation().add(0, 0, 0), material);
        if (block !=null) {
            return block;
        }
        block = testBlock(player.getLocation().add(1, 0, 0), material);
        if (block !=null) {
            return block;
        }
        block = testBlock(player.getLocation().add(-1, 0, 0), material);
        if (block !=null) {
            return block;
        }
        block = testBlock(player.getLocation().add(0, 0, 1), material);
        if (block !=null) {
            return block;
        }
        block = testBlock(player.getLocation().add(0, 0, -1), material);
        if (block !=null) {
            return block;
        }
        block = testBlock(player.getLocation().add(1, 0, 1), material);
        if (block !=null) {
            return block;
        }
        block = testBlock(player.getLocation().add(1, 0, -1), material);
        if (block !=null) {
            return block;
        }
        block = testBlock(player.getLocation().add(-1, 0, 1), material);
        if (block !=null) {
            return block;
        }
        block = testBlock(player.getLocation().add(-1, 0, -1), material);
        if (block !=null) {
            return block;
        }

        return null;
    }

    private Block testBlock(Location location, Material material) {
        if (location.getBlock().getType() == material) {
            return location.getBlock();
        }
        return null;
    }



    @EventHandler
    public void onClickBlock(PlayerInteractEvent e) {

        if (e.getAction().equals(Action.PHYSICAL)) {

            Block pressureplate = isOnBlock(e.getPlayer(), Material.OAK_PRESSURE_PLATE);
            if (pressureplate== null) {
                return;
            }
            String key =getKey(pressureplate.getLocation());


            checkAccess(key,e.getPlayer().getUniqueId().toString(), e);
            return;
        }

        if (e.getClickedBlock() == null) {
            return;
        }
        String key = getKey(e.getClickedBlock().getLocation());

        String uuid = e.getPlayer().getUniqueId().toString();
        if (e.getPlayer().getInventory().getItemInMainHand().getItemMeta() ==null) {

            checkAccess(key, uuid, e);
            return;
        }
        if (e.getPlayer().getInventory().getItemInMainHand().getItemMeta().getDisplayName()
                .equals(main.getCustomItems().getCustomItem("blocklocker").getItemMeta().getDisplayName())) {
            if (blocks.containsKey(key)) {
                if (hasPlayer(uuid, key)) {
                    e.getPlayer().sendMessage("§cYou already have access");
                } else {
                    String current = blocks.get(key);
                    current = current + "_" + e.getPlayer().getUniqueId() + "";
                    blocks.put(key,current);
                    e.getPlayer().sendMessage("§cAdded " + e.getPlayer().getName() + " §cto the access list.");
                    e.getPlayer().sendMessage("§c(" + playerNames2(key) + ")");
                }
            } else {
                blocks.put(key,e.getPlayer().getUniqueId().toString());
                e.getPlayer().sendMessage("§cAdded " + e.getPlayer().getName() + " §cto the access list.");
                e.getPlayer().sendMessage("§c(" + playerNames2(key) + ")");
            }
        } else if (e.getPlayer().getInventory().getItemInMainHand().getItemMeta().getDisplayName()
                .equals(main.getCustomItems().getCustomItem("blockunlocker").getItemMeta().getDisplayName())) {
            blocks.remove(key);
            e.getPlayer().sendMessage("§cBlock Unlocked");
        }else {

            checkAccess(key, uuid, e);
        }
    }

    private boolean checkMinTiming(String key, PlayerInteractEvent e) {

        String playerBlock = key+e.getPlayer().getName();
        if (minTimings.containsKey(playerBlock)) {
            if (System.currentTimeMillis() - minTimings.get(playerBlock) < 500) {
                e.setCancelled(true);
                return false;
            }
        }

        minTimings.put(playerBlock, System.currentTimeMillis());
        return true;
    }
    private boolean isDoorType(Material door) {
        if (door == Material.ACACIA_DOOR) {
            return true;
        } else if (door == Material.BIRCH_DOOR) {
            return true;
        } else if (door == Material.IRON_DOOR) {
            return true;
        } else if (door == Material.CRIMSON_DOOR) {
            return true;
        } else if (door == Material.OAK_DOOR) {
            return true;
        } else if (door == Material.JUNGLE_DOOR) {
            return true;
        }else if (door == Material.MANGROVE_DOOR) {
            return true;
        }else if (door == Material.SPRUCE_DOOR) {
            return true;
        }else if (door == Material.WARPED_DOOR) {
            return true;
        }else return door == Material.DARK_OAK_DOOR;
    }

    private  String findBlock(String key, String uuid, PlayerInteractEvent e) {
        if (blocks.containsKey(key)) {
            return key;
        }
        if (isDoorType(e.getClickedBlock().getType())) {


            if (isDoorType(e.getClickedBlock().getLocation().add(0,1,0).getBlock().getType())) {

                String key2 = getKey(e.getClickedBlock().getLocation().add(0,1,0));
                if (blocks.containsKey(key2)) {
                    return key2;
                }
            } else if (isDoorType(e.getClickedBlock().getLocation().add(0,-1,0).getBlock().getType())) {

                String key2 = getKey(e.getClickedBlock().getLocation().add(0,-1,0));
                if (blocks.containsKey(key2)) {
                    return key2;
                }
            }
        }
        return "";
    }

    private void checkAccess(String key, String uuid, PlayerInteractEvent e) {
        key = findBlock(key, uuid, e);

        if (!key.equals("")) {

            if (hasPlayer(uuid, key)) {
                if (main.getCombatTag().isInCombat(e.getPlayer().getName())) {

                    e.setCancelled(true);
                    if (!checkMinTiming(key,e)) {
                        return;
                    }
                    e.getPlayer().sendMessage("§cAccess denied (in combat)");
                } else {
              //      e.getPlayer().sendMessage("§aAccess granted");
                }
            } else {
                e.setCancelled(true);
                if (!checkMinTiming(key,e)) {
                    return;
                }

                e.getPlayer().sendMessage("§cAccess denied (" + playerNames2(key) + " only)");
            }
        }



    }


    public String getBlockOwner(String key) {
        if (blocks.containsKey(key)) {
            return blocks.get(key).split("_")[0];
        } else {
            return "";
        }
    }



    private String playerNames2(String key) {
        String[] normal =  blocks.get(key).split("_");

        String names = "";
        for (String s : normal) {
            String connector = "";
            if (names.length() > 1) {
                connector = ", ";
            }
            if (s.contains("[")) {
                names = names + connector + s;
            } else {
                names = names + connector + Bukkit.getOfflinePlayer(UUID.fromString(s)).getName();
            }
        }
        return names;
    }

    public boolean keyExists(String key) {
        return blocks.containsKey(key);
    }

    public boolean hasPlayer(String uuid, String key) {
        String[] blockPlayers = blocks.get(key).split("_");

        //marriage automatically allows
        MarriageHandler marriageHandler = main.getMarriageHandler();
        if (marriageHandler.getPlayersFromClan(marriageHandler.getPlayerClan(UUID.fromString(blockPlayers[0]))).contains(uuid)) {
            return true;
        }

        for (int i = 0; i < blockPlayers.length; i++) {
            if (blockPlayers[i].equals(uuid)) {
                return true;
            } else if (blockPlayers[i].equals(shareClan)) {
                ClanHandler clanHandler = main.getClanHandler();
                if (clanHandler.getPlayersFromClan(clanHandler.getPlayerClan(UUID.fromString(blockPlayers[0]))).contains(uuid)) {
                    return true;
                }
            }else if (blockPlayers[i].contains(admin)) {
                if (main.getRanks().getPlayerRank(UUID.fromString(uuid)).getAdminPower() >=Integer.parseInt(blockPlayers[i].replace(admin,""))) {
                    return true;
                }

            }
        }
        return false;
    }

    private Block getBlockAt(String key, World world) {
        String[] fragments = key.split("_");
        int x = Integer.parseInt(fragments[0]);
        int y = Integer.parseInt(fragments[1]);
        int z = Integer.parseInt(fragments[2]);
        return world.getBlockAt(x,y,z);
    }

    private String getKey(Location location) {
        return location.getBlockX() +"_"+ location.getBlockY() +"_"+ location.getBlockZ();
    }


    public void save() {
        for (Map.Entry<String, String> entry : blocks.entrySet()) {

            main.getConfig().set("blockprotection." + entry.getKey(), entry.getValue());

        }


        main.saveConfig();
    }

    public void restore() {
        if (main.getConfig().contains("blockprotection")) {
            main.getConfig().getConfigurationSection("blockprotection").getKeys(false).forEach(key -> {
                @SuppressWarnings("unckeced")
                String thing = main.getConfig().get("blockprotection." + key).toString();
                blocks.put(key, thing);
            });
            main.getConfig().set("blockprotection", null);
        }


    }
}

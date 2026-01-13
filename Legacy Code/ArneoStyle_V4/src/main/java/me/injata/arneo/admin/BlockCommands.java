package me.injata.arneo.admin;


import me.injata.arneo.clans.ClanHandler;
import me.injata.arneo.clans.ClanProfile;
import me.injata.arneo.Main;
import org.bukkit.*;
import org.bukkit.block.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class BlockCommands implements Listener, CommandExecutor {

    private Main main;

    public BlockCommands(Main main) {
        this.main = main;
    }

    private HashMap<String, String> blocks = new HashMap<>();


    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!label.equalsIgnoreCase("blockcommand")) {
            return false;
        }
        if (main.getRanks().getPlayerRank(Bukkit.getPlayer(sender.getName()).getUniqueId()).getAdminPower() < 2) {
            sender.sendMessage("§cMust be an admin to use.");
            return true;
        }

        if (!(args.length > 0)) {

            sender.sendMessage("§a/blockcommand List");
            sender.sendMessage("§a/blockcommand remove");
            sender.sendMessage("§a/blockcommand add:" +
                    "\n- split = for spaces, " +
                    "\n- split ! for sections of the sections: " +
                    "\nrank required!xp lvl required!money required!cooldown!message to player!commands" +
                    "\ncommands are formatted true/false for console, then the command." +
                    "\n- the command, console or player, the command etc");
            sender.sendMessage("§a-");
            sender.sendMessage("§a[loc] for position of block clicked, eg setblock=[loc]=air");
            sender.sendMessage("§a[-loc][l#]4_0_-1[l#] for altered position of block clicked, eg setblock=[-loc]#1_69_420#=air");
            sender.sendMessage("§a[bitem] gives the first non air item in the inventory of the clicked block");
            sender.sendMessage("§a[bitem][#amount] gives the amount of the stack");
            sender.sendMessage("§a[bitem][#id] gives id of the item in the stack");
            sender.sendMessage("§a[hand] gives the item held in players hand");
            sender.sendMessage("§a[hand][#amount] gives the amount of item held in players hand");
            sender.sendMessage("§a[hand][#id] gives id of the item in hand");
            sender.sendMessage("§a[randint]#_#[randint] for an integer between # and #, [randfloat] for decimal values");
            sender.sendMessage("§a[clanleaderboard]num[clanleaderboard] allows if the players clan is in the top leaderboard num");
            sender.sendMessage("§a[takeinventoryid]1_grass[takeinventoryid] requres the clicking palyer to have that amount of that item");
            sender.sendMessage("§a[savedoutput]#[savedoutput] for the index of previously saved outputs, eg random range");
            sender.sendMessage("§a[requireboolean]#[requireboolean] for a check using text (>.e, <.e, .e.e .e= equals)");
            sender.sendMessage("§a[adminpower] gets player adminpower");
            sender.sendMessage("§a[delay]#[delay] delay before command activates");

            sender.sendMessage("§anormal!0!0!0.5!message=to=player!true!tp=@p=[-loc]#1_1_1#!false!spawn");
            sender.sendMessage("§a----------------------");

            return true;
        }
        if (args[0].equalsIgnoreCase("list")) {
            String list = "§a";

            for (String s : blocks.keySet()) {
                list = list + "\n" + s + " §c" + playerNames2(s) + " §e" + getBlockAt(s, Bukkit.getPlayer(sender.getName()).getWorld()).getType();
            }
            sender.sendMessage(list);
            return true;
        }
        if (args[0].equalsIgnoreCase("info")) {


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
                sender.sendMessage("§a" + blocks.get(key));
            } else {
                sender.sendMessage("§cNo block hit");
                return true;
            }

            return true;
        }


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

        } else {
            sender.sendMessage("§cNo block hit");
            return true;
        }

        if (args.length > 1) {
            if (args[0].equalsIgnoreCase("add")) {
                String theCommand = args[1];

                commandAddLocation(key, theCommand, sender);


            }
        } else {
            if (args[0].equalsIgnoreCase("remove")) {
                blocks.remove(key);
                sender.sendMessage("§aBlock removed");
            }
        }


        return true;
    }

//    @EventHandler
    //  public void ondestroyBlock(BlockBreakEvent e) {
    //     if (!e.getPlayer().isOp()) {
    //         return;
    //     }
    //     if (blocks.containsKey(getKey(e.getBlock().getLocation()))) {
    //         blocks.remove(getKey(e.getBlock().getLocation()));
    //         e.getPlayer().sendMessage("§aBlock command removed");
    //      }
    //  }

    private Block isOnBlock(Player player, Material material) {
        Block block = testBlock(player.getLocation().add(0, 0, 0), material);
        if (block != null) {
            return block;
        }
        block = testBlock(player.getLocation().add(1, 0, 0), material);
        if (block != null) {
            return block;
        }
        block = testBlock(player.getLocation().add(-1, 0, 0), material);
        if (block != null) {
            return block;
        }
        block = testBlock(player.getLocation().add(0, 0, 1), material);
        if (block != null) {
            return block;
        }
        block = testBlock(player.getLocation().add(0, 0, -1), material);
        if (block != null) {
            return block;
        }
        block = testBlock(player.getLocation().add(1, 0, 1), material);
        if (block != null) {
            return block;
        }
        block = testBlock(player.getLocation().add(1, 0, -1), material);
        if (block != null) {
            return block;
        }
        block = testBlock(player.getLocation().add(-1, 0, 1), material);
        if (block != null) {
            return block;
        }
        block = testBlock(player.getLocation().add(-1, 0, -1), material);
        if (block != null) {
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


    private void commandAddLocation(String key, String command, CommandSender sender) {
        if (blocks.containsKey(key)) {
            sender.sendMessage("§cAlready has a command");
        } else {
            blocks.put(key, command);
        }
    }

    //split _ for spaces, split ! for sections of the thing
    //sections:
    // rank required, xp lvl required, money required, cooldown,message to player, console or player clicking, the command, console or player, the command etc
    @EventHandler
    public void onClickBlock(PlayerInteractEvent e) {


        if (e.getAction().equals(Action.PHYSICAL)) {

            Block pressureplate = isOnBlock(e.getPlayer(), Material.OAK_PRESSURE_PLATE);
            if (pressureplate == null) {
                pressureplate = isOnBlock(e.getPlayer(), Material.WARPED_PRESSURE_PLATE);
                if (pressureplate == null) {
                    return;
                }
            }
            String key = getKey(pressureplate.getLocation());
            if (!blocks.containsKey(key)) {
                return;
            }
            activate(key, e);
            return;
        }
        if (e.getClickedBlock() != null) {
            if (e.getHand() == EquipmentSlot.OFF_HAND) {
                return;
            }

            String key = getKey(e.getClickedBlock().getLocation());
            if (!blocks.containsKey(key)) {
                return;
            }

            activate(key, e);
        }

    }

    public HashMap<String, String> getAllCommands() {
        return blocks;
    }


    private void activate(String key, PlayerInteractEvent e) {


        if (main.getCombatTag().isInCombat(e.getPlayer().getName())) {
            e.getPlayer().sendMessage("§cAccess denied (in combat)");
            e.setCancelled(true);
        } else {

            //blockprotection
            if (main.getBlockProtection().keyExists(key)) {
                if (!main.getBlockProtection().hasPlayer(e.getPlayer().getUniqueId().toString(), key)) {
                    return;
                }
            }


            int x = Integer.parseInt(key.split("_")[0]);
            int y = Integer.parseInt(key.split("_")[1]);
            int z = Integer.parseInt(key.split("_")[2]);
            String value = blocks.get(key);

            String playerBlock = key + e.getPlayer().getUniqueId().toString();


            value = value.replace("&", "§");
            boolean hasPlayer = false;
            if (value.contains("@p")) {
                hasPlayer = true;
                value = value.replace("@p", e.getPlayer().getName());

            }

            boolean hasLocation = false;
            float[] saveOutputs = new float[40];
            int totalSavedOutpus = 0;
            int randintTotal = 0;
            while (value.contains("[randint]") && randintTotal < 20) {
                String fields = value.split("\\[randint]")[1];
                double lower = Integer.parseInt(fields.split("_")[0]);
                double higher = Integer.parseInt(fields.split("_")[1]) + 1;
                int randOutput = (int) ((Math.random() * (higher - lower)) + lower);
                System.out.println(randOutput);
                value = value.replaceFirst("\\[randint]" + fields.split("_")[0] + "_" + fields.split("_")[1] + "\\[randint]", randOutput + "");
                saveOutputs[totalSavedOutpus] = randOutput;
                totalSavedOutpus++;
                randintTotal++;
            }
            randintTotal = 0;
            while (value.contains("[randfloat]") && randintTotal < 20) {
                String fields = value.split("\\[randfloat]")[1];
                float lower = Float.parseFloat(fields.split("_")[0]);
                float higher = Float.parseFloat(fields.split("_")[1]);
                double randOutput = ((Math.random() * (higher - lower)) + lower);
                value = value.replaceFirst("\\[randfloat]" + fields.split("_")[0] + "_" + fields.split("_")[1] + "\\[randfloat]", String.format("%.2f", randOutput));
                saveOutputs[totalSavedOutpus] = (float) randOutput;
                totalSavedOutpus++;
                randintTotal++;
            }

            if (value.contains("[loc]")) {
                hasLocation = true;
                value = value.replace("[loc]", key.replace("_", " "));

            }
            double xAdd = 0;
            double yAdd = 0;
            double zAdd = 0;
            randintTotal = 0;
            while (value.contains("[-loc]") && randintTotal < 20) {
                hasLocation = true;

                String locExtra = value.split("\\[l#]")[1];

                value = value.replace("[l#]" + locExtra + "[l#]", "");

                xAdd = Double.parseDouble(locExtra.split("_")[0]);
                yAdd = Double.parseDouble(locExtra.split("_")[1]);
                zAdd = Double.parseDouble(locExtra.split("_")[2]);

                double tx = x + xAdd;
                double ty = y + yAdd;
                double tz = z + zAdd;

                if ((int) xAdd == xAdd && (int) yAdd == yAdd && (int) zAdd == zAdd) {
                    value = value.replaceFirst("\\[-loc]", (int) tx + " " + (int) ty + " " + (int) tz);
                } else {
                    value = value.replaceFirst("\\[-loc]", tx + " " + ty + " " + tz);
                }
                randintTotal++;


            }


            //hand item
            if (value.contains("[hand][#amount]")) {

                int amount = 0;
                amount = e.getPlayer().getInventory().getItemInMainHand().getAmount();
                value = value.replace("[hand][#amount]", amount + "");

            }
            if (value.contains("[hand][#id]")) {

                value = value.replace("[hand][#id]", e.getPlayer().getInventory().getItemInMainHand().getType().toString().toLowerCase(Locale.ROOT));

            }
            if (value.contains("[hand]")) {//should be after all the specific data specifiers.

                ItemStack item = e.getPlayer().getInventory().getItemInMainHand();
                String name = item.getType().toString().toLowerCase(Locale.ROOT);
                if (item.getItemMeta() != null) {
                    if (item.getItemMeta().hasDisplayName()) {

                        name = main.getCustomItems().getDisplayName(item);
                    }
                }

                value = value.replace("[hand]", name);

            }

            //block item
            boolean blockHasInventory = false;
            Inventory blockInventory;

            ItemStack foundItem = null;//first item found
            BlockState containerState = e.getPlayer().getWorld().getBlockAt(x, y, z).getState();
            if (containerState instanceof Chest || containerState instanceof Hopper) {

                //   e.getPlayer().sendMessage("container");
                blockHasInventory = true;
                blockInventory = ((Container) containerState).getInventory();
                ItemStack[] inv = blockInventory.getStorageContents();
                int pos = 0;
                while (pos < inv.length) {
                    if (inv[pos].getAmount() > 0) {
                        foundItem = inv[pos].clone();
                        pos = inv.length;

                    }
                    pos++;
                }
            }

            if (value.contains("[bitem][#amount]")) {
                if (blockHasInventory && foundItem != null) {


                    value = value.replace("[bitem][#amount]", foundItem.getAmount() + "");
                } else {
                    value = value.replace("[bitem][#amount]", "0");
                }

            }
            if (value.contains("[bitem][#id]")) {
                if (blockHasInventory && foundItem != null) {
                    value = value.replace("[bitem][#id]", foundItem.getType().name().toLowerCase(Locale.ROOT));
                } else {
                    value = value.replace("[bitem][#id]", "air");
                }

            }
            if (value.contains("[bitem]")) {//should be after all the specific data specifiers.
                if (blockHasInventory && foundItem != null) {

                    String name = foundItem.getType().name();

                    if (foundItem.getItemMeta().hasDisplayName()) {

                        name = main.getCustomItems().getDisplayName(foundItem);
                    }

                    value = value.replace("[bitem]", name);
                } else {
                    value = value.replace("[bitem]", "air");
                }

            }


            if (minTimings.containsKey(playerBlock)) {
                if (System.currentTimeMillis() - minTimings.get(playerBlock) < 15) {

                    return;
                }
            }
            minTimings.put(playerBlock, System.currentTimeMillis());


            //inventory item
            boolean takeHand = false;
            String typeTake = "";
            int takeHandAmount = 0;

            if (value.contains("[takeinventoryid]")) {
                takeHand = true;
                String item = value.split("\\[takeinventoryid]")[1];

                takeHandAmount = Integer.parseInt(item.split("=")[0]);
                typeTake = item.split("=")[1];


                if (!e.getPlayer().getInventory().containsAtLeast(new ItemStack(Material.valueOf(typeTake.toUpperCase(Locale.ROOT))), takeHandAmount)) {
                    e.setCancelled(true);
                    e.getPlayer().sendMessage("§cMust have " + takeHandAmount + " " + typeTake);
                    return;
                }

                value = value.replace("[takeinventoryid]" + takeHandAmount + "=" + typeTake + "[takeinventoryid]", "");

            }


            //clans

            ClanHandler clanHandler = main.getClanHandler();
            if (value.contains("[clanleaderboard]")) {
                int num = Integer.parseInt(value.split("\\[clanleaderboard]")[1]);
                value = value.replace("[clanleaderboard]" + num + "[cleanleaderboard]", "");

                List<ClanProfile> clans = clanHandler.getTop10Clans();
                if (clans.size() == 0) {
                    e.setCancelled(true);
                    e.getPlayer().sendMessage("§cyour clan must be in the top " + num);
                    return;
                }
                for (int i = 0; i < Math.min(clans.size(), num + 1); i++) {
                    if (!clans.get(i).getPlayers().contains(e.getPlayer().getUniqueId().toString())) {
                        if (num == 0) {
                            e.getPlayer().sendMessage("§cyou must be in the top #" + num + " clan (" + main.getClanHandler().getPlayerClan(clans.get(0).getOwner()) + ")");
                        } else {
                            e.getPlayer().sendMessage("§cyou must be in a top #" + num + " clan");
                        }
                        e.setCancelled(true);
                        return;
                    }
                }

            }


            boolean shouldStopWhile = false;
            while (value.contains("[savedoutput]") && !shouldStopWhile) {
                if (value.split("\\[savedoutput]").length < 3) {
                    shouldStopWhile = true;
                } else {
                    System.out.println("savedoutput");
                    String position = value.split("\\[savedoutput]")[1];
                    float output = saveOutputs[Integer.parseInt(position)];
                    if ((int) output == output) {
                        value = value.replace("[savedoutput]" + position + "[savedoutput]", (int) output + "");
                    } else {
                        value = value.replace("[savedoutput]" + position + "[savedoutput]", String.format("%.2f", output));
                    }
                }
            }

            Player player = e.getPlayer();
            if (value.contains("[adminpower]")) {
                value = value.replace("[adminpower]", main.getRanks().getPlayerRank(player.getUniqueId()).getAdminPower() + "");
            }
            shouldStopWhile = false;
            while (value.contains("[requireboolean]") && !shouldStopWhile) {
                if (value.split("\\[requireboolean]").length < 3) {
                    shouldStopWhile = true;
                } else {
                    String checkCondition = value.split("\\[requireboolean]")[1];
                    value = value.replace("[requireboolean]" + checkCondition + "[requireboolean]", "");
                    String denyMessage = "failed to meet condition";
                    if (checkCondition.split("\\[hidetext]").length > 2) {
                        denyMessage = checkCondition.split("\\[hidetext]")[1].replace("=", "");
                        checkCondition = checkCondition.replace("[hidetext]" + denyMessage + "[hidetext]", "");
                    }

                    boolean conditionPasses = false;
                    checkCondition = checkCondition.contains(".") ? checkCondition.replaceAll("0*$", "").replaceAll("\\.$", "") : checkCondition;
                    if (checkCondition.contains(">.e")) {
                        String operator = ">\\.e";
                        conditionPasses = Double.parseDouble(checkCondition.split(operator)[0]) >= Double.parseDouble(checkCondition.split(operator)[1]);
                    } else if (checkCondition.contains("<.e")) {
                        String operator = "<\\.e";
                        conditionPasses = Double.parseDouble(checkCondition.split(operator)[0]) <= Double.parseDouble(checkCondition.split(operator)[1]);
                    } else if (checkCondition.contains(".e.e")) {
                        String operator = "\\.e\\.e";
                        conditionPasses = checkCondition.split(operator)[0].equals(checkCondition.split(operator)[1]);
                    }

                    if (!conditionPasses) {
                        e.getPlayer().sendMessage(denyMessage);
                        e.setCancelled(true);
                        return;
                    }


                }
            }

            randintTotal = 0;
            while (value.contains("[hidetext]") && randintTotal < 20) {
                String hide = value.split("\\[hidetext]")[1];
                value = value.replaceFirst("\\[hidetext]" + hide + "\\[hidetext]", "");
                randintTotal++;
            }




            value = value.replace("=", " ");
            String[] sections = value.split("!");
            String rank = sections[0];
            if (sections[0].equals("n")) {
                rank = "normal";
            }
            String xp = sections[1];
            String money = sections[2];
            String cooldown = sections[3];
            String message = sections[4];
            ArrayList<String> commands = new ArrayList<>();
            ArrayList<Boolean> consoles = new ArrayList<>();
            for (int i = 5; i < sections.length; i += 2) {
                commands.add(sections[i + 1]);
                sections[i] = sections[i].replace("0","false");
                sections[i] = sections[i].replace("1","true");
                consoles.add(Boolean.parseBoolean(sections[i]));

            }


            if (player.getExpToLevel() < Integer.parseInt(xp)) {
                player.sendMessage("§cMust be at least level " + xp);
                e.setCancelled(true);
                return;
            }

            if (main.getEconomy().getBalance(Bukkit.getOfflinePlayer(player.getName())) < Float.parseFloat(money)) {
                player.sendMessage("§cMust have at least $" + money);
                e.setCancelled(true);
                return;
            }

            if (!(main.getRanks().getPlayerRank(player.getUniqueId()).getEquivalentRanks().contains(rank.toLowerCase(Locale.ROOT)) || main.getRanks().getPlayerRank(player.getUniqueId()).toString().equalsIgnoreCase(rank))) {
                player.sendMessage("§cMust at least have the rank " + rank + ". you are only " + main.getRanks().getPlayerRank(player.getUniqueId()));
                e.setCancelled(true);
                return;

            }


            if (timinigs.containsKey(playerBlock)) {
                // player.sendMessage((System.currentTimeMillis()- timinigs.get(playerBlock)) + " " + Double.parseDouble(cooldown)*1000);
                if (System.currentTimeMillis() - timinigs.get(playerBlock) < Double.parseDouble(cooldown) * 1000) {
                    if (Double.parseDouble(cooldown) > 1) {
                        player.sendMessage("§cWait " + (timinigs.get(playerBlock) + Double.parseDouble(cooldown) * 1000 - System.currentTimeMillis()) / 1000 + " seconds");
                    }
                    e.setCancelled(true);
                    return;
                }
            }
            timinigs.put(playerBlock, System.currentTimeMillis());


            if (takeHand) {
                e.getPlayer().getInventory().removeItem(new ItemStack(Material.valueOf(typeTake.toUpperCase(Locale.ROOT)), takeHandAmount));
            }


            float moneyAmount = Float.parseFloat(money);
            if (moneyAmount > 0) {
                main.takePlayerMoney(player.getName(), moneyAmount);
            }


            boolean finalHasPlayer = hasPlayer;
            boolean finalHasLocation = hasLocation;

            if (message.length() > 0) {
                player.sendMessage(message);
            }


            int commandx = -127;
            int commandy = 85;
            int commandz = 176;
            AtomicInteger commandBlocksUsed = new AtomicInteger();
            World worldblocks = Bukkit.getWorld("world_old");
            World worldPlayer = e.getPlayer().getWorld();

            while (worldblocks.getBlockAt(commandx, commandy, commandz).getType() != Material.AIR) {
                commandz++;
            }
            for (int i = 0; i < commands.size(); i++) {
                int finalI = i;
                int finalCommandz = commandz;
                double delay = 0;
                if (commands.get(i).split("\\[delay]").length > 2) {
                    String delayValue =commands.get(i).split("\\[delay]")[1];
                    delay = Double.parseDouble(delayValue);
                    commands.set(i,commands.get(i).replace("[delay]" + delayValue + "[delay]", ""));

                }
                if (commands.get(i).split("\\[d]").length > 2) {
                    String delayValue =commands.get(i).split("\\[d]")[1];
                    delay = Double.parseDouble(delayValue);
                    commands.set(i,commands.get(i).replace("[d]" + delayValue + "[d]", ""));

                }
                Bukkit.getScheduler().scheduleSyncDelayedTask(main, () -> {
                    if (consoles.get(finalI)) {
                        if (commands.get(finalI).contains("playsound")) {
                            String[] soundFields = commands.get(finalI).split(" ");
                            if (finalHasPlayer) {
                                player.getWorld().playSound(player.getLocation(), Sound.valueOf(soundFields[1]), 1, 1);
                            }
                        } else if (commands.get(finalI).contains("setvelocity") || commands.get(finalI).contains("sv")) {
                            String[] soundFields = commands.get(finalI).split(" ");
                            if (finalHasPlayer) {
                                player.setVelocity(new Vector(Float.parseFloat(soundFields[1]), Float.parseFloat(soundFields[2]), Float.parseFloat(soundFields[3])));
                            }
                        } else if (finalHasLocation) {
                            commandBlocksUsed.getAndIncrement();

                            Block block = worldblocks.getBlockAt(commandx, commandy, finalCommandz + finalI);

                            block.setType(Material.COMMAND_BLOCK);
                            if (block.getState() instanceof CommandBlock) {
                                CommandBlock state = ((CommandBlock) block.getState());
                                state.setCommand(commands.get(finalI));

                                state.update();
                            }


                            Block block2 = worldblocks.getBlockAt(commandx, commandy + 2, finalCommandz + finalI);
                            block2.setType(Material.COMMAND_BLOCK);
                            if (block2.getState() instanceof CommandBlock) {


                                CommandBlock state = ((CommandBlock) block2.getState());
                                state.setCommand("fill ~ ~ ~ ~ ~-2 ~ air");
                                // block.setBlockData(state.getBlockData());
                                state.update();
                            }


                            Block activation = player.getWorld().getBlockAt(commandx, commandy + 1, finalCommandz + finalI);
                            activation.setType(Material.REDSTONE_BLOCK);
                        } else {
                            Bukkit.dispatchCommand(main.getConsole(), commands.get(finalI));
                        }


                    } else {

                        Bukkit.dispatchCommand(player, commands.get(finalI));
                    }
                }, (int) (delay * 20));
            }


        }


    }

    private HashMap<String, Long> timinigs = new HashMap<>();
    private HashMap<String, Long> minTimings = new HashMap<>();


    private String playerNames2(String key) {

        String[] normal = blocks.get(key).split("_");

        String names = "";
        for (String s : normal) {
            String connector = "";
            if (names.length() > 1) {
                connector = ", ";
            }
            names = names + connector + s;
        }
        return names;
    }


    private Block getBlockAt(String key, World world) {
        String[] fragments = key.split("_");
        int x = Integer.parseInt(fragments[0]);
        int y = Integer.parseInt(fragments[1]);
        int z = Integer.parseInt(fragments[2]);
        return world.getBlockAt(x, y, z);
    }

    private String getKey(Location location) {
        return location.getBlockX() + "_" + location.getBlockY() + "_" + location.getBlockZ();
    }


    public void save() {
        for (Map.Entry<String, String> entry : blocks.entrySet()) {

            main.getConfig().set("blockcommands." + entry.getKey(), entry.getValue());

        }


        main.saveConfig();
    }

    public void restore() {
        if (main.getConfig().contains("blockcommands")) {
            main.getConfig().getConfigurationSection("blockcommands").getKeys(false).forEach(key -> {
                @SuppressWarnings("unckeced")
                String thing = main.getConfig().get("blockcommands." + key).toString();
                blocks.put(key, thing);
            });
            main.getConfig().set("blockcommands", null);
        }


    }

}

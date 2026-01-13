package me.injata.arneo.itemstuff;

import me.injata.arneo.Main;
import org.bukkit.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

import static org.bukkit.Bukkit.*;

public class Cosmetics implements Listener, CommandExecutor {

    private Main main;

    private static final int HIT_REPEATS = 1;

    HashMap<UUID, Inventory> cosmetics;
    HashMap<UUID, Integer> cosmeticSize;

    HashMap<UUID, CosmeticProfile> cosmeticProfiles;


    public Cosmetics(Main main) {
        this.main = main;
        cosmetics = new HashMap<>();
        cosmeticSize = new HashMap<>();
        cosmeticProfiles = new HashMap<>();
        hourKeys = new HashMap<>();
    }

    @EventHandler
    public void cancelNonCosmetic(InventoryClickEvent e) {

        if (!e.getView().getTitle().contains("Cosmetics")) {
            return;
        }
        if (e.getCurrentItem() == null) {
            return;
        }

        if (e.getCurrentItem().getItemMeta() == null) {
            return;
        }
        if (e.getCurrentItem().getItemMeta().getLore() == null) {
            e.setCancelled(true);
            return;
        }
        if (!e.getCurrentItem().getItemMeta().getLore().get(0).contains("cosmetic")) {
            e.getWhoClicked().sendMessage("§cyou can only put cosmetics here!");
            e.setCancelled(true);
        }

    }

    public boolean playerHasCosmetic(Player player, String cosmeticName) {

        if (!cosmeticProfiles.containsKey(player.getUniqueId())) {
            return false;
        }

        return cosmeticProfiles.get(player.getUniqueId()).hasCosmetic(cosmeticName);

    }


    private HashMap<UUID, Long> hourKeys;


    @EventHandler
    public void setData(PlayerJoinEvent e) {

        //  firework.

        if (!cosmetics.containsKey(e.getPlayer().getUniqueId())) {
            Inventory inventory = Bukkit.createInventory(null, 9, e.getPlayer().getName() + " Cosmetics");

            cosmetics.put(e.getPlayer().getUniqueId(), inventory);
            cosmeticSize.put(e.getPlayer().getUniqueId(), 9);

        }
        cosmeticProfiles.put(e.getPlayer().getUniqueId(), new CosmeticProfile(e.getPlayer().getUniqueId(), cosmetics.get(e.getPlayer().getUniqueId()).getContents(), System.currentTimeMillis()));
        idleCosmetics(e.getPlayer());


        Long key = System.currentTimeMillis();
        hourKeys.put(e.getPlayer().getUniqueId(), key);

        new BukkitRunnable() {

            @Override
            public void run() {

                //only give player when online
                if (getServer().getPlayer(e.getPlayer().getName()) == null) {
                    cancel();
                    return;
                }

                //prevent multiple runnables stacking infinitely when player rejoins: only the one from latest login.
                if (!hourKeys.get(e.getPlayer().getUniqueId()).equals(key)) {
                    cancel();
                    return;
                }
                e.getPlayer().getPlayer().sendMessage("§b1 hour online:");
                main.givePlayerXp(e.getPlayer().getPlayer(), 1);

            }
        }.runTaskTimerAsynchronously(main, 20 * 60 * 60, 20 * 60 * 60);
    }


    private void idleCosmetics(Player player) {
        Long originalVal = cosmeticProfiles.get(player.getUniqueId()).getLastUpdate();

        if (playerHasCosmetic(player, main.getCustomItems().getCustomItem("musicparticles").getItemMeta().getDisplayName())) {
            new BukkitRunnable() {

                @Override
                public void run() {

                    if ((getServer().getPlayer(player.getUniqueId()) == null)) {
                        cancel();
                    }
                    if (!(Objects.equals(originalVal, cosmeticProfiles.get(player.getUniqueId()).getLastUpdate()))) {
                        cancel();
                    }
                    if (player.isSneaking()) {
                        return;
                    }


                    if (playerHasCosmetic(player, main.getCustomItems().getCustomItem("musicparticles").getItemMeta().getDisplayName())) {
                        main.spawnParticle(player.getLocation().add(0, 2, 0), Particle.NOTE);

                    } else {
                        cancel();
                    }


                }
            }.runTaskTimerAsynchronously(main, 20, 20);
        } else if (playerHasCosmetic(player, main.getCustomItems().getCustomItem("heartparticles").getItemMeta().getDisplayName())) {
            new BukkitRunnable() {

                @Override
                public void run() {
                    if ((getServer().getPlayer(player.getUniqueId()) == null)) {
                        cancel();
                    }
                    if (!(Objects.equals(originalVal, cosmeticProfiles.get(player.getUniqueId()).getLastUpdate()))) {
                        cancel();
                    }
                    if (player.isSneaking()) {
                        return;
                    }

                    if (playerHasCosmetic(player, main.getCustomItems().getCustomItem("heartparticles").getItemMeta().getDisplayName())) {
                        main.spawnParticle(player.getLocation().add(0, 2, 0), Particle.HEART);


                    } else {
                        cancel();
                    }


                }
            }.runTaskTimerAsynchronously(main, 20, 20);
        }


        final float[] lastX = {0};
        final float[] lastZ = {0};
        if (playerHasCosmetic(player, main.getCustomItems().getCustomItem("romanticboots").getItemMeta().getDisplayName())) {
            new BukkitRunnable() {

                @Override
                public void run() {
                    if ((getServer().getPlayer(player.getUniqueId()) == null)) {
                        cancel();
                    }
                    if (!(Objects.equals(originalVal, cosmeticProfiles.get(player.getUniqueId()).getLastUpdate()))) {
                        cancel();
                    }
                    if (player.isSneaking()) {
                        return;
                    }
                    if (playerHasCosmetic(player, main.getCustomItems().getCustomItem("romanticboots").getItemMeta().getDisplayName())) {
                        if (player.getLocation().add(0, -1, 0).getBlock().getType() == Material.GRASS_BLOCK) {

                            List<Entity> entities = player.getNearbyEntities(40, 40, 40);
                            player.sendBlockChange(player.getLocation().getBlock().getLocation(), Bukkit.createBlockData(Material.POPPY));
                            for (Entity entity : entities) {
                                if (entity instanceof Player) {
                                    ((Player) entity).sendBlockChange(player.getLocation().getBlock().getLocation(), Bukkit.createBlockData(Material.POPPY));
                                }
                            }
                        }


                    } else {
                        cancel();
                    }


                }
            }.runTaskTimer(main, 20, 20);

        } else if (playerHasCosmetic(player, main.getCustomItems().getCustomItem("snowboots").getItemMeta().getDisplayName())) {
            new BukkitRunnable() {

                @Override
                public void run() {
                    if ((getServer().getPlayer(player.getUniqueId()) == null)) {
                        cancel();
                    }
                    if (!(Objects.equals(originalVal, cosmeticProfiles.get(player.getUniqueId()).getLastUpdate()))) {
                        cancel();
                    }
                    if (player.isSneaking()) {
                        return;
                    }

                    if ((float)player.getLocation().getX() ==lastX[0] && ((float)player.getLocation().getZ()) ==lastZ[0]) {
                        lastX[0] = (float)player.getLocation().getX();
                        lastZ[0] = (float)player.getLocation().getZ();
                        return;
                    }
                    lastX[0] = (float)player.getLocation().getX();
                    lastZ[0] = (float)player.getLocation().getZ();

                    if (playerHasCosmetic(player, main.getCustomItems().getCustomItem("snowboots").getItemMeta().getDisplayName())) {
                        for (int i = 0; i < 2; i++) {
                            if (Math.random() > 0.5) {
                                main.spawnParticle(player.getLocation().add(Math.random()*0.6 - 0.3, Math.random() * 0.2, Math.random()*0.6 - 0.3), Color.fromRGB(200, 255, 255), 1);
                            } else {
                                main.spawnParticle(player.getLocation().add(Math.random()*0.6 - 0.3, Math.random() * 0.2, Math.random()*0.6 - 0.3), Color.fromRGB(180, 220, 255), 1);
                            }




                        }


                    } else {
                        cancel();
                    }


                }
            }.runTaskTimer(main, 20, 5);


        } else if (playerHasCosmetic(player, main.getCustomItems().getCustomItem("flameboots").getItemMeta().getDisplayName())) {
            new BukkitRunnable() {

                @Override
                public void run() {
                    if ((getServer().getPlayer(player.getUniqueId()) == null)) {
                        cancel();
                    }
                    if (!(Objects.equals(originalVal, cosmeticProfiles.get(player.getUniqueId()).getLastUpdate()))) {
                        cancel();
                    }
                    if (player.isSneaking()) {
                        return;
                    }

                    if ((float)player.getLocation().getX() ==lastX[0] && ((float)player.getLocation().getZ()) ==lastZ[0]) {
                        lastX[0] = (float)player.getLocation().getX();
                        lastZ[0] = (float)player.getLocation().getZ();
                        return;
                    }
                    lastX[0] = (float)player.getLocation().getX();
                    lastZ[0] = (float)player.getLocation().getZ();

                    if (playerHasCosmetic(player, main.getCustomItems().getCustomItem("flameboots").getItemMeta().getDisplayName())) {
                        for (int i = 0; i < 2; i++) {
                            //main.spawnParticle(player.getLocation().add(Math.random()*0.6 - 0.3, Math.random() * 0.2, Math.random()*0.6 - 0.3), Particle.FLAME);

                            player.getWorld().spawnParticle(Particle.FLAME,player.getLocation().add(Math.random()*0.6 - 0.3, Math.random() * 0.2, Math.random()*0.6 - 0.3), 0
                                    , Math.random()*0.2-0.1 ,Math.random()*0.2-0.1, Math.random()*0.2-0.1, 0.2);



                        }


                    } else {
                        cancel();
                    }


                }
            }.runTaskTimer(main, 20, 5);


        }
        if (playerHasCosmetic(player, main.getCustomItems().getCustomItem("flamecap").getItemMeta().getDisplayName())) {
            new BukkitRunnable() {

                @Override
                public void run() {
                    if ((getServer().getPlayer(player.getUniqueId()) == null)) {
                        cancel();
                    }
                    if (!(Objects.equals(originalVal, cosmeticProfiles.get(player.getUniqueId()).getLastUpdate()))) {
                        cancel();
                    }
                    if (player.isSneaking()) {
                        return;
                    }
                    if ((float)player.getLocation().getX() !=lastX[0] || ((float)player.getLocation().getZ()) !=lastZ[0]) {
                        lastX[0] = (float)player.getLocation().getX();
                        lastZ[0] = (float)player.getLocation().getZ();
                        return;
                    }
                    lastX[0] = (float)player.getLocation().getX();
                    lastZ[0] = (float)player.getLocation().getZ();

                    if (playerHasCosmetic(player, main.getCustomItems().getCustomItem("flamecap").getItemMeta().getDisplayName())) {

                        for (int i = 0; i < 2; i++) {

                            player.getWorld().spawnParticle(Particle.FLAME,player.getLocation().add(Math.random()*3 - 1.5, Math.random() * 2.5, Math.random()*3 - 1.5), 0

                                    , Math.random()*0.2-0.1 ,Math.random()*0.2-0.1, Math.random()*0.2-0.1, 0.3);
                          //  main.spawnParticle(player.getLocation().add(Math.random()*3 - 1.5, Math.random() * 2.5, Math.random()*3 - 1.5), Particle.FLAME);
                        }

                    } else {
                        cancel();
                    }


                }
            }.runTaskTimer(main, 20, 6);


        }
        if (playerHasCosmetic(player, main.getCustomItems().getCustomItem("snowcap").getItemMeta().getDisplayName())) {
            new BukkitRunnable() {

                @Override
                public void run() {
                    if ((getServer().getPlayer(player.getUniqueId()) == null)) {
                        cancel();
                    }
                    if (!(Objects.equals(originalVal, cosmeticProfiles.get(player.getUniqueId()).getLastUpdate()))) {
                        cancel();
                    }
                    if (player.isSneaking()) {
                        return;
                    }

                    if ((float)player.getLocation().getX() !=lastX[0] || ((float)player.getLocation().getZ()) !=lastZ[0]) {
                        lastX[0] = (float)player.getLocation().getX();
                        lastZ[0] = (float)player.getLocation().getZ();
                        return;
                    }
                    lastX[0] = (float)player.getLocation().getX();
                    lastZ[0] = (float)player.getLocation().getZ();

                    if (playerHasCosmetic(player, main.getCustomItems().getCustomItem("snowcap").getItemMeta().getDisplayName())) {

                        for (int i = 0; i < 2; i++) {
                            main.spawnParticle(player.getLocation().add(Math.random()*3 - 1.5, Math.random() * 2.5, Math.random()*3 - 1.5), Color.fromRGB(215, 255, 255), 1);
                        }

                    } else {
                        cancel();
                    }


                }
            }.runTaskTimer(main, 20, 6);


        }
        if (playerHasCosmetic(player, main.getCustomItems().getCustomItem("smokecap").getItemMeta().getDisplayName())) {
            new BukkitRunnable() {

                int position = 0;

                @Override
                public void run() {
                    if ((getServer().getPlayer(player.getUniqueId()) == null)) {
                        cancel();
                    }
                    if (!(Objects.equals(originalVal, cosmeticProfiles.get(player.getUniqueId()).getLastUpdate()))) {
                        cancel();
                    }
                    if (player.isSneaking()) {
                        return;
                    }

                    if ((float)player.getLocation().getX() !=lastX[0] || ((float)player.getLocation().getZ()) !=lastZ[0]) {
                        lastX[0] = (float)player.getLocation().getX();
                        lastZ[0] = (float)player.getLocation().getZ();
                        return;
                    }
                    lastX[0] = (float)player.getLocation().getX();
                    lastZ[0] = (float)player.getLocation().getZ();

                    if (playerHasCosmetic(player, main.getCustomItems().getCustomItem("smokecap").getItemMeta().getDisplayName())) {

                        for (int i = 0; i < 2; i++) {
                            double height = position/7.5;

                            if (height > 2.666666666) {
                                height = 2.666666666-(height-2.666666666);
                            }
                            main.spawnParticle(player.getLocation().add(Math.sin(position/3.0), height, Math.cos(position/3.0)), Color.fromRGB(0, 0, 0), 1);
                            position++;
                            if (position > 40) {
                                position = 0;
                            }
                        }

                    } else {
                        cancel();
                    }


                }
            }.runTaskTimer(main, 20, 3);


        }
        if (playerHasCosmetic(player, "§a§lRain§6§lbow §c§ldye §5§larmour")) {
            new BukkitRunnable() {

                @Override
                public void run() {
                    if ((getServer().getPlayer(player.getUniqueId()) == null)) {
                        cancel();
                    }
                    if (!(Objects.equals(originalVal, cosmeticProfiles.get(player.getUniqueId()).getLastUpdate()))) {
                        cancel();
                    }
                    if (player.isSneaking()) {
                        return;
                    }
                    if (playerHasCosmetic(player, "§a§lRain§6§lbow §c§ldye §5§larmour")) {

                        if (player.getEquipment().getHelmet() != null) {
                            if (player.getEquipment().getHelmet().getType() == Material.LEATHER_HELMET) {
                                LeatherArmorMeta dyedHelmet = (LeatherArmorMeta) player.getInventory().getHelmet().getItemMeta();

                                if (dyedHelmet.getColor() != null) {
                                    dyedHelmet.setColor(tickColor(dyedHelmet.getColor()));

                                } else {
                                    dyedHelmet.setColor(Color.RED);
                                }


                                player.getInventory().getHelmet().setItemMeta(dyedHelmet);


                            }
                        }

                        if (player.getEquipment().getChestplate() != null) {
                            if (player.getEquipment().getChestplate().getType() == Material.LEATHER_CHESTPLATE) {
                                LeatherArmorMeta dyedHelmet = (LeatherArmorMeta) player.getInventory().getChestplate().getItemMeta();

                                if (dyedHelmet.getColor() != null) {
                                    dyedHelmet.setColor(tickColor(dyedHelmet.getColor()));

                                } else {
                                    dyedHelmet.setColor(Color.RED);
                                }


                                player.getInventory().getChestplate().setItemMeta(dyedHelmet);
                            }
                        }


                        if (player.getEquipment().getLeggings() != null) {
                            if (player.getEquipment().getLeggings().getType() == Material.LEATHER_LEGGINGS) {
                                LeatherArmorMeta dyedHelmet = (LeatherArmorMeta) player.getInventory().getLeggings().getItemMeta();

                                if (dyedHelmet.getColor() != null) {
                                    dyedHelmet.setColor(tickColor(dyedHelmet.getColor()));

                                } else {
                                    dyedHelmet.setColor(Color.RED);
                                }


                                player.getInventory().getLeggings().setItemMeta(dyedHelmet);
                            }
                        }
                        if (player.getEquipment().getBoots() != null) {
                            if (player.getEquipment().getBoots().getType() == Material.LEATHER_BOOTS) {
                                LeatherArmorMeta dyedHelmet = (LeatherArmorMeta) player.getInventory().getBoots().getItemMeta();

                                if (dyedHelmet.getColor() != null) {
                                    dyedHelmet.setColor(tickColor(dyedHelmet.getColor()));

                                } else {
                                    dyedHelmet.setColor(Color.RED);
                                }


                                player.getInventory().getBoots().setItemMeta(dyedHelmet);
                            }
                        }


                    } else {
                        cancel();
                    }


                }
            }.runTaskTimerAsynchronously(main, 20, 20);
        }

        if (playerHasCosmetic(player, "§a§lRain§6§lbow §c§lhat")) {
            new BukkitRunnable() {

                @Override
                public void run() {
                    if ((getServer().getPlayer(player.getUniqueId()) == null)) {
                        cancel();
                    }
                    if (!(Objects.equals(originalVal, cosmeticProfiles.get(player.getUniqueId()).getLastUpdate()))) {
                        cancel();
                    }
                    if (player.isSneaking()) {
                        return;
                    }
                    if (playerHasCosmetic(player, "§a§lRain§6§lbow §c§lhat")) {
                        if (player.getInventory().getHelmet() != null) {
                            if (!(player.getInventory().getHelmet().getItemMeta() == null)) {
                                if (!(player.getInventory().getHelmet().getItemMeta().getDisplayName() == null)) {
                                    if (!player.getInventory().getHelmet().getItemMeta().getDisplayName().equals("X")) {
                                        player.getInventory().addItem(player.getInventory().getHelmet());
                                    }
                                }
                            }
                        }

                        ItemStack glass = new ItemStack(Material.GRAY_STAINED_GLASS_PANE, 1, (short) ((int) (Math.random() * 15)));

                        ItemMeta meta = glass.getItemMeta();
                        meta.setDisplayName("X");

                        glass.setItemMeta(meta);


                        player.getInventory().setHelmet(glass);

                    } else {
                        cancel();
                    }


                }
            }.runTaskTimerAsynchronously(main, 20, 20);
        }

    }


    public Color tickColor(Color color) {

        if (color == null) {
            return Color.RED;
        }
        if (color.equals(Color.RED)) {
            return Color.ORANGE;
        } else if (color.equals(Color.ORANGE)) {
            return Color.YELLOW;
        } else if (color.equals(Color.YELLOW)) {
            return Color.LIME;
        } else if (color.equals(Color.LIME)) {
            return Color.GREEN;
        } else if (color.equals(Color.GREEN)) {
            return Color.TEAL;
        } else if (color.equals(Color.TEAL)) {
            return Color.AQUA;
        } else if (color.equals(Color.AQUA)) {
            return Color.BLUE;
        } else if (color.equals(Color.BLUE)) {
            return Color.PURPLE;
        } else if (color.equals(Color.PURPLE)) {
            return Color.FUCHSIA;
        } else if (color.equals(Color.FUCHSIA)) {
            return Color.MAROON;
        } else if (color.equals(Color.MAROON)) {
            return Color.RED;
        }

        return Color.RED;
    }

    public String getDeathMessage(Player killer) {


        if (playerHasCosmetic(killer, CustomItems.CustomItem.lkillmessage.getItemName())) {
            return "§6took the §cL §6to ";
        } else if (playerHasCosmetic(killer, CustomItems.CustomItem.assassinatedkillmessage.getItemName())) {
            return "§6was §cassassinated §6by ";
        }


        return "§6has been killed by ";

    }

    public void openPlayerCosmetics(Player admin, UUID player) {
        admin.openInventory(cosmetics.get(player));
    }

    @Override
    public boolean onCommand(CommandSender commandSender, Command command, String s, String[] strings) {

        if (!s.equalsIgnoreCase("cosmetics")) {
            return false;
        }

        Player player = Bukkit.getPlayer(commandSender.getName());
        if (!main.isSafe(Bukkit.getPlayer(commandSender.getName()))) {
            commandSender.sendMessage("§cmust be in a safezone to use this command");
            return true;
        }

        if (strings.length > 0) {
            if (player.isOp()) {
                if (getServer().getPlayer(strings[0]) == null) {
                    commandSender.sendMessage("that player is offline");
                    return false;

                } else {
                    if (!cosmetics.containsKey(Bukkit.getPlayer(strings[0]).getUniqueId())) {
                        return false;

                    }

                    player.openInventory(cosmetics.get(Bukkit.getPlayer(strings[0]).getUniqueId()));
                    return true;
                }
            } else {
                return false;
            }
        }

        if (!cosmetics.containsKey(player.getUniqueId())) {
            return false;

        }

        player.openInventory(cosmetics.get(player.getUniqueId()));
        return true;


    }

    @EventHandler
    public void closeCosmetics(InventoryCloseEvent e) {
        main.modifiers(Bukkit.getPlayer(e.getPlayer().getUniqueId()));
        if (!e.getView().getTitle().contains("Cosmetics")) {

            return;
        }


        cosmeticProfiles.put(e.getPlayer().getUniqueId()
                , new CosmeticProfile(e.getPlayer().getUniqueId(), cosmetics.get(e.getPlayer().getUniqueId()).getContents(), System.currentTimeMillis()));

        if (!(getServer().getPlayer(e.getPlayer().getUniqueId()) == null)) {
            idleCosmetics(Bukkit.getPlayer(e.getPlayer().getUniqueId()));
            hats(Bukkit.getPlayer(e.getView().getTitle().replace(" Cosmetics", "")));
        }

        main.getClanHandler().setPlayerTabName(e.getPlayer().getName());
    }

    @EventHandler
    public void clickHelmet(InventoryClickEvent e) {

        InventoryType type = e.getInventory().getType();


        if (type == InventoryType.CRAFTING) {
            if (e.getSlot() == 39) {
                hats(Bukkit.getPlayer(e.getWhoClicked().getUniqueId()));

            }


        }
    }


    public void hats(Player player) {
        ItemStack giveback = (player.getInventory().getHelmet());

        boolean shouldGive = false;

        if (playerHasCosmetic(player, "§a§lRain§6§lbow §c§lhat")) {


        } else if (playerHasCosmetic(player, "§3Ice hat")) {
            shouldGive = true;
            ItemStack glass = new ItemStack(Material.ICE);

            ItemMeta meta = glass.getItemMeta();
            meta.setDisplayName("X");

            glass.setItemMeta(meta);
            player.getInventory().setHelmet(glass);
        } else if (playerHasCosmetic(player, "§fGlass hat")) {
            shouldGive = true;
            ItemStack glass = new ItemStack(Material.GLASS);

            ItemMeta meta = glass.getItemMeta();
            meta.setDisplayName("X");

            glass.setItemMeta(meta);
            player.getInventory().setHelmet(glass);
        } else if (playerHasCosmetic(player, CustomItems.CustomItem.sealanternhat.getItemName())) {
            shouldGive = true;
            ItemStack glass = new ItemStack(Material.SEA_LANTERN);

            ItemMeta meta = glass.getItemMeta();
            meta.setDisplayName("X");

            glass.setItemMeta(meta);
            player.getInventory().setHelmet(glass);
        } else if (playerHasCosmetic(player, main.getCustomItems().getCustomItem("goldhelmet").getItemMeta().getDisplayName())) {
            shouldGive = true;
            ItemStack glass = main.getCustomItems().getCustomItem("goldhelmet");

            ItemMeta meta = glass.getItemMeta();
            meta.setDisplayName("X");

            glass.setItemMeta(meta);
            player.getInventory().setHelmet(glass);

        }

        if (giveback != null) {
            if (giveback.getItemMeta() != null) {
                if (giveback.getItemMeta().getDisplayName() != null) {

                    if (giveback.getItemMeta().getDisplayName().equals("X")) {
                        shouldGive = false;
                    }
                }
            }
        } else {
            shouldGive = false;
        }

        if (shouldGive) {
            player.getInventory().addItem(giveback);

        }
    }

    public void deathCosmetics(Player whoHit, Player victim) {

        if (playerHasCosmetic(whoHit, "§c§lLightning kill effect")) {
            victim.getWorld().strikeLightningEffect(victim.getLocation());
        } else if (playerHasCosmetic(whoHit, "§4§lExplosion kill effect")) {
            main.spawnParticle(victim.getLocation(), Particle.EXPLOSION_LARGE);

        } else if (playerHasCosmetic(whoHit, "§6§lFirework kill effect")) {
            main.launchFirework(whoHit.getWorld(), victim.getLocation(), 1, FireworkEffect.Type.BALL_LARGE, true);

        }
    }

    private int hitNum = 5;

    @EventHandler
    public void onHit(EntityDamageByEntityEvent e) {


        if (!(e.getDamager() instanceof Player)) {
            return;
        }
        if (!(e.getEntity() instanceof Player)) {
            return;
        }
        Player victim = (Player) e.getEntity();
        Player whoHit = (Player) e.getDamager();

        if (playerHasCosmetic(whoHit, CustomItems.CustomItem.rainbowhiteffect.getItemName())) {


            double color = Math.random();

            if (color < 0.2) {

                main.spawnBlockCrack(Material.GOLD_BLOCK, victim.getLocation().add(0, 1, 0), victim.getWorld(), 1);

            } else if (color < 0.4) {

                main.spawnBlockCrack(Material.REDSTONE_BLOCK, victim.getLocation().add(0, 1, 0), victim.getWorld(), 1);
            } else if (color < 0.6) {
                main.spawnBlockCrack(Material.LAPIS_BLOCK, victim.getLocation().add(0, 1, 0), victim.getWorld(), 1);

            } else if (color < 0.8) {
                main.spawnBlockCrack(Material.EMERALD_BLOCK, victim.getLocation().add(0, 1, 0), victim.getWorld(), 1);

            } else {
                main.spawnBlockCrack(Material.DIAMOND_BLOCK, victim.getLocation().add(0, 1, 0), victim.getWorld(), 1);

            }


            return;

        }

        if (playerHasCosmetic(whoHit, CustomItems.CustomItem.goldhiteffect.getItemName())) {
            main.spawnBlockCrack(Material.GOLD_BLOCK, victim.getLocation().add(0, 1, 0), victim.getWorld(), 1);
            return;

        }

        if (playerHasCosmetic(whoHit, CustomItems.CustomItem.bloodhiteffect.getItemName())) {
            main.spawnBlockCrack(Material.REDSTONE_BLOCK, victim.getLocation().add(0, 1, 0), victim.getWorld(), 1);


            return;

        }

        if (playerHasCosmetic(whoHit, CustomItems.CustomItem.hearthiteffect.getItemName())) {

            hitEffect(Particle.HEART, victim.getLocation().add(0, 1, 0), victim.getWorld(), 15);
            return;

        }

        if (playerHasCosmetic(whoHit, CustomItems.CustomItem.musichiteffect.getItemName())) {


            hitEffect(Particle.NOTE, victim.getLocation().add(0, 1, 0), victim.getWorld(), 15);

            return;

        }

        if (playerHasCosmetic(whoHit, CustomItems.CustomItem.flamehiteffect.getItemName())) {


            hitEffect(Particle.FLAME, victim.getLocation().add(0, 1, 0), victim.getWorld(), 3);


            return;

        }
        if (playerHasCosmetic(whoHit, CustomItems.CustomItem.driphiteffect.getItemName())) {


            hitEffect(Particle.WATER_SPLASH, victim.getLocation().add(0, 1, 0), victim.getWorld(), 3);


            return;

        }


    }

    public String getPlayerNameColor(Player player) {
        if (playerHasCosmetic(player, "§6gold name in chat")) {
            return "§6";
        } else if (playerHasCosmetic(player, "§5purple name in chat")) {
            return "§5";
        } else if (playerHasCosmetic(player, "§eyellow name in chat")) {
            return "§e";
        } else if (playerHasCosmetic(player, "§4red name in chat")) {
            return "§4";
        } else if (playerHasCosmetic(player, "§cred name in chat")) {
            return "§c";
        } else if (playerHasCosmetic(player, "§bblue name in chat")) {
            return "§b";
        } else if (playerHasCosmetic(player, "§2green name in chat")) {
            return "§2";
        } else if (playerHasCosmetic(player, "§5§kscrambled §r§fname in chat")) {
            return "§5§k";
        } else if (playerHasCosmetic(player, "§alime name in chat")) {
            return "§a";
        } else if (playerHasCosmetic(player, "§fwhite name in chat")) {
            return "§f";
        } else {
            return "§7";
        }
    }


    @EventHandler
    public void onTeleport(PlayerTeleportEvent e) {
        e.getPlayer().removePotionEffect(PotionEffectType.INVISIBILITY);
        smokeEffect(e.getPlayer());
    }


    public void smokeEffect(Player player) {

        if (player.hasPotionEffect(PotionEffectType.INVISIBILITY)) {
            return;
        }
        float offsetX = 0.1f;
        float offsetY = 1f;
        int data = 0;
        float offsetZ = 0.1f;
        int count = 5;

        if (playerHasCosmetic(player, "§fWhite smoke")) {


            for (int i = 0; i < count; i++) {
                main.spawnParticle(player.getLocation().add(0, Math.random() * 2, 0), Particle.CLOUD);

            }
        } else if (playerHasCosmetic(player, "§5Enchanted smoke")) {
            for (int i = 0; i < count; i++) {
                main.spawnParticle(player.getLocation().add(0, Math.random() * 2, 0), Particle.ENCHANTMENT_TABLE);

            }

        } else if (playerHasCosmetic(player, CustomItems.CustomItem.bubblesmoke.getItemName())) {

            for (int i = 0; i < count; i++) {
                main.spawnParticle(player.getLocation().add(0, Math.random() * 2, 0), Particle.WATER_BUBBLE);
            }

        } else if (playerHasCosmetic(player, CustomItems.CustomItem.goldsmoke.getItemName())) {

            offsetX = 1f;
            offsetY = 0.7f;
            offsetZ = 0f;
            for (int i = 0; i < 25; i++) {
                main.spawnParticle(player.getLocation().add(Math.random() - 0.5, Math.random() * 2, Math.random() - 0.5), Color.fromRGB((int) (offsetX * 255), (int) (offsetY * 255), (int) (offsetZ * 255)), 1);


            }
        } else if (playerHasCosmetic(player, CustomItems.CustomItem.rainbowsmoke.getItemName())) {


            for (int i = 0; i < 25; i++) {
                double color = Math.random();
                if (color < 0.15) {
                    offsetX = 1f;
                    offsetY = 0.7f;
                    offsetZ = 0f;
                } else if (color < 0.3) {
                    offsetX = 1f;
                    offsetY = 0f;
                    offsetZ = 0f;
                } else if (color < 0.45) {
                    offsetX = 0.001f;
                    offsetY = 1f;
                    offsetZ = 1f;
                } else if (color < 0.6) {
                    offsetX = 1f;
                    offsetY = 0f;
                    offsetZ = 1f;
                } else if (color < 0.75) {
                    offsetX = 0.001f;
                    offsetY = 0f;
                    offsetZ = 1f;
                } else if (color < 0.9) {
                    offsetX = 0.001f;
                    offsetY = 1f;
                    offsetZ = 0f;
                } else {
                    offsetX = 1f;
                    offsetY = 1f;
                    offsetZ = 1f;
                }
                main.spawnParticle(player.getLocation().add(Math.random() - 0.5, Math.random() * 2, Math.random() - 0.5), Color.fromRGB((int) (offsetX * 255), (int) (offsetY * 255), (int) (offsetZ * 255)), 1);


            }
        } else {
            for (int i = 0; i < count; i++) {
                main.spawnParticle(player.getLocation().add(0, Math.random() * 2, 0), Particle.SMOKE_LARGE, 1);
            }

        }


    }

    private void hitEffect(Particle effect, Location location, World world, int speed) {
        for (int i = 0; i < HIT_REPEATS; i++) {
            double randomX = ((Math.random() - 0.5));
            double randomY = ((Math.random() - 0.5) * 0.5);
            double randomZ = ((Math.random() - 0.5));
            main.spawnParticle(location.add(randomX, randomY, randomZ), effect, 1);
        }
    }

    public void save() {
        for (Map.Entry<UUID, Inventory> entry : cosmetics.entrySet()) {

            main.getConfig().set("cosmetics." + entry.getKey(), entry.getValue().getContents());

        }
        for (Map.Entry<UUID, Integer> entry : cosmeticSize.entrySet()) {
            main.getConfig().set("cosmeticSize." + entry.getKey(), entry.getValue());
        }
        main.saveConfig();


    }


    public void restore() {


        if (main.getConfig().contains("cosmetics")) {
            main.getConfig().getConfigurationSection("cosmeticSize").getKeys(false).forEach(key -> {

                cosmeticSize.put(UUID.fromString(key), Integer.parseInt(main.getConfig().get("cosmeticSize." + key).toString()));
            });


            main.getConfig().getConfigurationSection("cosmetics").getKeys(false).forEach(key -> {
                @SuppressWarnings("unckeced")
                ItemStack[] content = ((List<ItemStack>) main.getConfig().get("cosmetics." + key)).toArray(new ItemStack[0]);
                Inventory inventory = Bukkit.createInventory(null, 9, Bukkit.getOfflinePlayer(UUID.fromString(key)).getName() + " Cosmetics");
                inventory.setContents(content);
                cosmetics.put(UUID.fromString(key), inventory);
            });

        }


        main.getConfig().set("cosmetics", null);
        main.getConfig().set("cosmeticSize", null);

    }

}

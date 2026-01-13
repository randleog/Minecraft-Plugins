package me.injata.arneo.combat;


import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.protection.flags.Flags;
import com.sk89q.worldguard.protection.regions.RegionContainer;
import com.sk89q.worldguard.protection.regions.RegionQuery;

import me.injata.arneo.*;
import me.injata.arneo.itemstuff.CustomItems;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.*;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

import static org.bukkit.Bukkit.getServer;

public class CombatTag implements Listener {

    private static final int PVP_TIME_OUT = 20000;

    private HashMap<String, PlayerTag> tags;
    private HashMap<String, Integer> killstreaks;
    private ConsoleCommandSender console;

    private HashMap<UUID, PlayerRepeatKillProfile> repeatKills;

    private Main main;

    private HashMap<UUID, Integer> deaths;
    private HashMap<UUID, Integer> kills;




    private int day;
    public CombatTag(Main main) {
        console = Bukkit.getServer().getConsoleSender();
        tags = new HashMap<>();
        killstreaks = new HashMap<>();
        this.main = main;
        topKillers = new ArrayList<>();
        repeatKills = new HashMap<>();
        deaths = new HashMap<>();
        kills = new HashMap<>();


        day =  Calendar.getInstance().get(Calendar.DAY_OF_YEAR);


    }


    @EventHandler
    public void preCommand(PlayerCommandPreprocessEvent e) {

        if (isInCombat(e.getPlayer().getName())) {
            if (!e.getPlayer().isOp()) {
                e.setCancelled(true);
            }

            e.getPlayer().sendMessage("§cyou can't use commands while in combat");
        }

    }




    public String getAttacker(String player) {
        if (!tags.containsKey(player)) {
            return "-1";
        }
        return tags.get(player).getName();
    }


    public boolean isSafe(Player player) {


        RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
        RegionQuery query = container.createQuery();
        WorldGuardPlugin wg = (WorldGuardPlugin) getServer().getPluginManager().getPlugin("WorldGuard");
        com.sk89q.worldedit.util.Location loc = BukkitAdapter.adapt(player.getLocation());

        return !query.testState(loc, wg.wrapPlayer(player), Flags.PVP);
    }

    public void adrenaline(Player player) {
        //cancel if in duel
        if (main.getDuelHandler().isPlayerInDuel(player.getUniqueId())) {
            return;
        }

        if (isInCombat(player.getName())) {
            return;
        }
        float boost = 1.5f;
        if (player.getLevel() >= 1) {
            boost = 1.6f;
        }
        int duration = 3;

        player.setWalkSpeed(player.getWalkSpeed() * boost);
        new BukkitRunnable() {

            @Override
            public void run() {
                main.modifiers(player);


            }
        }.runTaskLater(main, 20 * duration);

    }





    //reach

    @EventHandler
    public void onHit(EntityDamageByEntityEvent e) {

        Player whoHit;

        boolean snowball = false;


        if (e.getCause() == EntityDamageEvent.DamageCause.PROJECTILE) {
            if (e.getDamager() instanceof Snowball) {
                if (((Snowball) e.getDamager()).getShooter() instanceof Player) {
                    if (((Player) ((Arrow) e.getDamager()).getShooter()).getUniqueId().equals(e.getEntity().getUniqueId())) {
                        e.setCancelled(true);
                    }
                    whoHit = (Player) ((Snowball) e.getDamager()).getShooter();
                    e.setDamage(6);
                    snowball = true;

                } else {
                    return;
                }
            } else if (e.getDamager() instanceof Arrow) {
                if (((Arrow) e.getDamager()).getShooter() instanceof Player) { //causes error?
                    if (((Player) ((Arrow) e.getDamager()).getShooter()).getUniqueId().equals(e.getEntity().getUniqueId())) {
                        e.setCancelled(true);
                    }
                    whoHit = (Player) ((Arrow) e.getDamager()).getShooter();
                } else {
                    return;
                }
            } else {
                return;
            }
        } else if (e.getDamager() instanceof Player) {
            whoHit = (Player) e.getDamager();
        } else {
            return;
        }

        if (!(e.getDamager() instanceof Player || e.getCause() == EntityDamageEvent.DamageCause.PROJECTILE)) {
            return;
        }


        Long timeAtHit = System.currentTimeMillis();


        double x = whoHit.getLocation().getX() - e.getEntity().getLocation().getX();
        double y = whoHit.getLocation().getY() - e.getEntity().getLocation().getY();
        double z = whoHit.getLocation().getZ() - e.getEntity().getLocation().getZ();

        //account for the height of player
        if (y > 1.8 || y < -1.8) {
            y = Math.abs(y) - 1.8;
        } else {
            y = 0;
        }

        double range = Math.sqrt(x * x + z * z + y * y) - 0.6;

        //range check
        if (range > 4 && !(e.getCause() == EntityDamageEvent.DamageCause.PROJECTILE)) {
            whoHit.sendMessage("sus? range: " + (range));
            e.setCancelled(true);
            return;
        }
        if (range > 30 && e.getCause() == EntityDamageEvent.DamageCause.PROJECTILE) {
            whoHit.sendMessage("§ahit the shot from " + (range) + " blocks!");
        }




        //reset modifiers (adrenaline cancelled)
        main.modifiers(whoHit);



        if (isSafe(whoHit)) {
            e.setCancelled(true);
            return;
        }
        double statDamage = CustomItems.getStat(whoHit.getInventory().getItemInMainHand(), "damage");
        if (statDamage > -1) {
            e.setDamage(statDamage);
        }


        if (e.getEntity() instanceof Player) {



            Player victim = (Player) e.getEntity();



            if (snowball) {
                victim.setNoDamageTicks(10);
            }

            if (main.getDuelHandler().isPlayerInDuel(victim.getUniqueId())) {
                return;
            }


            //combat tagging
            if (!(e.getDamage() > 0)) {
                return;
            }
            if ((victim.getName().equals(whoHit.getName()))) {
                return;
            }
            if (main.getCustomItems().checkItemName(main.getCustomItems().getCustomItem("shield"), victim.getItemInHand())) {
                if (victim.isBlocking()) {
                    e.setCancelled(true);
                    victim.getItemInHand().setDurability((short)(victim.getItemInHand().getDurability()-1));
                }
            }
            if (main.getCustomItems().checkItemName(main.getCustomItems().getCustomItem("shield"), whoHit.getItemInHand())) {

                    e.setCancelled(true);


            }

            e.setDamage(e.getDamage()+checkEnchnat(whoHit.getItemInHand(), "Sharpness")* Enchant.SHARPNESS_VALUE);
            adrenaline(victim);


            new BukkitRunnable() {

                @Override
                public void run() {
                    if (!(tags.containsKey(victim.getName()))) {
                        return;
                    }
                    if (!(timeAtHit == tags.get(victim.getName()).getTime())) {
                        return;
                    }

                    victim.sendMessage("§cyou are no-longer in combat");

                }
            }.runTaskLater(main, 20 * 20);

            if (tags.containsKey(victim.getName())) {
                if (!tags.get(victim.getName()).getName().equals(whoHit.getName())) {
                    tags.put(victim.getName(), new PlayerTag(whoHit.getName(), timeAtHit));
                    victim.sendMessage("§cyou have been combat tagged for " + PVP_TIME_OUT / 1000 + " seconds. do not log out");


                } else {
                    if (System.currentTimeMillis() - tags.get(victim.getName()).getTime() > 20000) {
                        victim.sendMessage("§cyou have been combat tagged for " + PVP_TIME_OUT / 1000 + " seconds. do not log out");
                    }
                    tags.put(victim.getName(), new PlayerTag(whoHit.getName(), timeAtHit));

                }
                return;
            }


            tags.put(victim.getName(), new PlayerTag(whoHit.getName(), timeAtHit));
            victim.sendMessage("§cyou have been combat tagged for " + PVP_TIME_OUT / 1000 + " seconds. do not log out");


        }


    }

    public int checkEnchnat(ItemStack item, String enchant) {
        if (item == null) {
            return 0;
        } else if (item.getItemMeta() == null) {

            return 0;
        }else if (item.getItemMeta().getLore() == null) {

            return 0;
        }else {

            for (int i = 0; i < item.getItemMeta().getLore().size(); i++) {
                String line = item.getItemMeta().getLore().get(i);
                if (line.contains(enchant) && line.split(" ")[line.split(" ").length-1].matches(Main.IS_INT_REGEX)) {
                    return Integer.parseInt(line.split(" ")[line.split(" ").length-1]);
                }

            }

        }
        return 0;



    }




    @EventHandler
    public void joinResetData(PlayerJoinEvent e) {

        updateTopKillers(e.getPlayer().getName());


    }

    @EventHandler
    public void onDisconnect(PlayerQuitEvent e) {
        if (isInCombat(e.getPlayer().getName())) {


            main.takePlayerMoney(e.getPlayer().getName(), 5);

            main.givePlayerMoneySilent(tags.get(e.getPlayer().getName()).getName(), 10);
            Bukkit.getPlayer(tags.get(e.getPlayer().getName()).getName()).sendMessage("§cThe player combat logged. here is $10");
            tags.remove(e.getPlayer().getName());
            killstreaks.put(e.getPlayer().getName(), 0);
            disperseGold(e.getPlayer());
        }
    }

    public boolean isInCombat(String name) {
        if (tags.containsKey(name)) {
            return System.currentTimeMillis() - tags.get(name).getTime() <= PVP_TIME_OUT;
        } else {
            return false;
        }
    }

    private void updateTopKillers(String name) {


        Player player = Bukkit.getPlayer(name);
        UUID uuid = player.getUniqueId();

        for (int i = 0; i < topKillers.size(); i++) {
            if (topKillers.get(i).getUuid().equals(uuid)) {
                topKillers.remove(i);
                i = i - 1;
            }
        }
        topKillers.add(new KillerProfile(uuid, player.getName(), player.getStatistic(Statistic.PLAYER_KILLS)));
        Collections.sort(topKillers);

        if (topKillers.size() > 10) {
            topKillers = new ArrayList<KillerProfile>(topKillers.subList(0, 10));
        }





        editLeaderboard();


    }

    private void editLeaderboard() {
        if (!main.getHolograms().hologramExists("kills")) {
            main.getHolograms().createHologram("kills", "world_old", -100, 66, 99.5, 90, 0);
        }
        StringBuilder text = new StringBuilder("§c§lKills");
        for (int i = 0; i < topKillers.size(); i++) {
            if (topKillers.get(i).getKills() >= 1) {
                text.append("\n").append(ChatColor.AQUA).append("#").append(i + 1).append(" ").append(topKillers.get(i).getName()).append(": ").append(topKillers.get(i).getKills());
            }
      //      Hologram.getCachedHologram("kills").getPage(0).getLine(i + 1).setText(ChatColor.AQUA + "#" + (i + 1) + " " + topKillers.get(i).getName() + ": " + topKillers.get(i).getKills());


        }
        main.getHolograms().setHologramText("kills", text.toString());


       // Hologram.getCachedHologram("kills").save();





    }



    private ArrayList<KillerProfile> topKillers;

    public void disperseGold(Player player) {
        int totalIngots = 0;
        int totalNuggets = 0;
        for (int i = 0; i < player.getInventory().getContents().length; i++) {
            ItemStack item = player.getInventory().getContents()[i];
            if (item != null) {
                if (item.getItemMeta().getDisplayName() !=null) {
                    if (item.getItemMeta().getDisplayName().equals("§6Stack of Gold")) {
                        totalNuggets += item.getAmount()*5;
                        player.getInventory().setItem(i, new ItemStack(Material.AIR));
                    }
                }
                if (item.getType() == Material.GOLD_INGOT) {
                    totalIngots += item.getAmount();
                    player.getInventory().setItem(i, new ItemStack(Material.AIR));
                }
                if (item.getType() == Material.GOLD_NUGGET) {
                    totalNuggets += item.getAmount();
                    player.getInventory().setItem(i, new ItemStack(Material.AIR));
                }
            }

        }


        for (int i = 0; i < totalIngots / 64; i++) {
            ItemStack item = main.getCustomItems().getCustomItem("goldbar");
            item.setAmount(64);
            player.getWorld().dropItem(player.getLocation(), item);
        }
        if (totalIngots % 64 > 0) {
            ItemStack item = main.getCustomItems().getCustomItem("goldbar");
            item.setAmount(totalIngots % 64);
            player.getWorld().dropItem(player.getLocation(), item);
        }

        for (int i = 0; i < totalNuggets / 64; i++) {
            ItemStack item = main.getCustomItems().getCustomItem("penny");
            item.setAmount(64);
            player.getWorld().dropItem(player.getLocation(), item);
        }
        if (totalNuggets % 64 > 0) {
            ItemStack item = main.getCustomItems().getCustomItem("penny");
            item.setAmount(totalNuggets % 64);
            player.getWorld().dropItem(player.getLocation(), item);
        }

        if (totalIngots >0 || totalNuggets > 0){
            player.sendMessage("§6all gold dropped");
        }
    }


    public void handleKillstreaksReward(String victim, String killer) {
        if (killstreaks.containsKey(victim)) {
            if (killstreaks.get(victim) >= 5) {
                Bukkit.getPlayer(tags.get(victim).getName()).sendMessage("§cyou stopped their killstreak! +$" + killstreaks.get(victim) / 5);
                main.givePlayerMoneySilent(tags.get(victim).getName(), killstreaks.get(victim) / 5f);
                ItemStack item = new ItemStack(Material.PLAYER_HEAD, 1, (short) 3);
                SkullMeta sm = (SkullMeta) item.getItemMeta();
                sm.setOwner(victim);
                sm.setDisplayName("§c§l" + victim + "'s Head");
                List<String> lore = new LinkedList<>();
                lore.add(killstreaks.get(victim) + " killstreak");
                sm.setLore(lore);

                item.setItemMeta(sm);
                Bukkit.getPlayer(killer).getInventory().addItem(item);
            }
        }
        if (killstreaks.containsKey(tags.get(victim).getName())) {
            killstreaks.put(tags.get(victim).getName(), killstreaks.get(tags.get(victim).getName()) + 1);
            if (killstreaks.get(tags.get(victim).getName()) % 5 == 0) {
                Bukkit.broadcastMessage(main.getCosmetics().getPlayerNameColor(Bukkit.getPlayer(tags.get(victim).getName())) + tags.get(victim).getName() + "§r§c§l has a killstreak of " + killstreaks.get(tags.get(victim).getName()) + "!");

                main.givePlayerXp(Bukkit.getPlayer(tags.get(victim).getName()), 1, Bukkit.getPlayer(victim));


                main.givePlayerMoney(tags.get(victim).getName(), 5);

            }
        } else {
            killstreaks.put(tags.get(victim).getName(), 1);
        }
    }

    public void handleBountyReward(String victim, String killer) {
        if (main.getPlayerBounty(victim) > 0) {
            main.givePlayerMoneySilent(tags.get(victim).getName(), main.getPlayerBounty(victim));

            ItemStack item = new ItemStack(Material.PLAYER_HEAD, 1, (short) 3);
            SkullMeta sm = (SkullMeta) item.getItemMeta();
            sm.setOwner(victim);
            sm.setDisplayName("§c§l" + victim + "'s Head");
            List<String> lore = new LinkedList<>();
            lore.add(main.getPlayerBounty(victim) + " bounty");
            sm.setLore(lore);
            item.setItemMeta(sm);
            Bukkit.getPlayer(killer).getInventory().addItem(item);

            Bukkit.broadcastMessage(main.getCosmetics().getPlayerNameColor(Bukkit.getPlayer(tags.get(victim).getName())) + tags.get(victim).getName()
                    + " §r§c§lclaimed the bounty of " + main.getPlayerBounty(victim) + " on §r" + main.getCosmetics().getPlayerNameColor(Bukkit.getPlayer(victim)) + victim);

            main.clearBounty(victim);
        }
    }

    public void bladeOfGreedReward(String victim) {
        if (Bukkit.getPlayer(tags.get(victim).getName()).getItemInHand() != null) {

            if (Bukkit.getPlayer(tags.get(victim).getName()).getItemInHand().getItemMeta() != null) {

                if (Bukkit.getPlayer(tags.get(victim).getName()).getItemInHand().getItemMeta().getDisplayName() != null) {
                    if (Bukkit.getPlayer(tags.get(victim).getName()).getItemInHand().getItemMeta().getDisplayName().equals(CustomItems.CustomItem.bladeofgreed.getItemName())) {
                        main.givePlayerMoneySilent(tags.get(victim).getName(), 5);
                        Bukkit.getPlayer(tags.get(victim).getName()).sendMessage("§5blade of greed! $5 bonus");
                    }
                }


                List<String> lore = Bukkit.getPlayer(tags.get(victim).getName()).getItemInHand().getItemMeta().getLore();

                if (lore == null) {
                    lore = new LinkedList<>();
                }
                if (lore.size() < 1) {
                    lore.add("kills: 0");
                }

                for (int i = 0; i < lore.size(); i++) {
                    if (lore.get(i).contains("kills: ")) {
                        lore.set(i, "kills: " + (Integer.parseInt(lore.get(i).replace("kills: ", "")) + 1));
                    }
                }
                ItemMeta meta = Bukkit.getPlayer(tags.get(victim).getName()).getItemInHand().getItemMeta();
                meta.setLore(lore);

                Bukkit.getPlayer(tags.get(victim).getName()).getItemInHand().setItemMeta(meta);
            }
        }
    }

    public void rewardKill(String victim) {

        main.givePlayerXp(Bukkit.getPlayer(tags.get(victim).getName()), 1, Bukkit.getPlayer(victim));

        boolean broke = false;


        if (main.getEconomy().getBalance(Bukkit.getPlayer(victim)) < 5) {
            Bukkit.getPlayer(tags.get(victim).getName()).sendMessage("§cyou killed a player who is broke. +$8.5");
            main.givePlayerMoneySilent(tags.get(victim).getName(), 8.5f);
            broke = true;
        } else if (main.getEconomy().getBalance(Bukkit.getPlayer(victim)) < 500) {
            Bukkit.getPlayer(tags.get(victim).getName()).sendMessage("§cyou killed a player. +$10");
            main.givePlayerMoneySilent(tags.get(victim).getName(), 10);
        } else {
            Bukkit.getPlayer(tags.get(victim).getName()).sendMessage("§cyou killed a player who is rich. +$15");
            main.givePlayerMoneySilent(tags.get(victim).getName(), 15);
        }


        if (!broke) {
            bladeOfGreedReward(victim);
        }

        handleBountyReward(victim, tags.get(victim).getName());


        handleKillstreaksReward(victim, tags.get(victim).getName());


    }


    public void handleBoosting(String name) {

        int totalKills = 0;
        if (repeatKills.containsKey(Bukkit.getPlayer(tags.get(name).getName()).getUniqueId())) {
            repeatKills.get(Bukkit.getPlayer(tags.get(name).getName()).getUniqueId()).addVictim(Bukkit.getPlayer(name).getUniqueId());

            totalKills = repeatKills.get(Bukkit.getPlayer(tags.get(name).getName()).getUniqueId()).getKills();
        } else {
            repeatKills.put(Bukkit.getPlayer(tags.get(name).getName()).getUniqueId(), new PlayerRepeatKillProfile(Bukkit.getPlayer(tags.get(name).getName()).getUniqueId(), Bukkit.getPlayer(name).getUniqueId(), System.currentTimeMillis()));
        }


        if (repeatKills.containsKey(Bukkit.getPlayer(name).getUniqueId())) {
            if (repeatKills.get(Bukkit.getPlayer(name).getUniqueId()).getVictim().equals(Bukkit.getPlayer(tags.get(name).getName()).getUniqueId())) {
                repeatKills.get(Bukkit.getPlayer(name).getUniqueId()).updateTime();
                totalKills += repeatKills.get(Bukkit.getPlayer(name).getUniqueId()).getKills();
            }
        }

        boolean sameIP = false;
        if (Bukkit.getPlayer(name).getAddress().getAddress().equals(Bukkit.getPlayer(tags.get(name).getName()).getAddress().getAddress())) {
            totalKills += 3;
            sameIP = true;
        }

        if (totalKills > 5) {
            System.out.println("boosting? k=" + tags.get(name).getName() + " v=" + name);
            String message = "§4§l(No Boosting) §r§cWait 2 minutes to get rewards for killing this person again";
            if (sameIP) {
                message = message + " §r§f+(Same IP)";
            }
            Bukkit.getPlayer(tags.get(name).getName()).sendMessage(message);
        } else {
            rewardKill(name);
        }
    }

    public int getKillStreak(Player player) {
        if (killstreaks.containsKey(player.getName())) {
            return killstreaks.get(player.getName());
        }
        return 0;
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        if (main.isDeathNoteKill(e.getEntity().getPlayer().getName().toLowerCase(Locale.ROOT))) {
            return;
        }

        if (day != Calendar.getInstance().get(Calendar.DAY_OF_YEAR)) {
            day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR);
            deaths = new HashMap<>();
            kills = new HashMap<>();

            editLeaderboard();
        }


        deaths.put(e.getEntity().getPlayer().getUniqueId(), deaths.getOrDefault(e.getEntity().getPlayer().getUniqueId(), 1) + 1);
        System.out.println(deaths.get(e.getEntity().getPlayer().getUniqueId()));
        String name = e.getEntity().getPlayer().getName();


        if (!main.getDuelHandler().isPlayerInDuel(e.getEntity().getPlayer().getUniqueId())) {
            float withdrawAmount;

            if (main.getEconomy().getBalance(Bukkit.getPlayer(name)) < 5) {
                withdrawAmount = main.getEconomy().getBalance(Bukkit.getPlayer(name));
                e.getEntity().getPlayer().sendMessage("§cyou died. -$" +  String.format("%.2f",main.getEconomy().getBalance(Bukkit.getPlayer(name))));
            } else if (main.getEconomy().getBalance(Bukkit.getPlayer(name)) < 500) {
                withdrawAmount = 5;
                e.getEntity().getPlayer().sendMessage("§cyou died. -$5");
            } else {
                e.getEntity().getPlayer().sendMessage("§cyou died. -$7.5 (rich penalty)");
                withdrawAmount = 7.5f;
            }
            main.takePlayerMoneySilent(name, withdrawAmount);


            disperseGold(e.getEntity().getPlayer());
        }



        TextComponent deathMessage = new TextComponent(getDeathMessage(e, e.getEntity()));
        TextComponent weaponText = new TextComponent("");
        if (!tags.containsKey(name)) {
            return;
        }
        Player attacker = Bukkit.getPlayer(tags.get(name).getName());
        if (attacker !=null) {
            if (attacker.getInventory().getItemInMainHand().getItemMeta()!=null) {
                ItemStack weapon = Bukkit.getPlayer(tags.get(name).getName()).getInventory().getItemInMainHand();
                weaponText = new TextComponent(" §6using " + Bukkit.getPlayer(tags.get(name).getName()).getInventory().getItemInMainHand().getItemMeta().getDisplayName());
                weaponText.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder(main.getItemText(weapon)).create()));

            }



        }
        Bukkit.broadcast(deathMessage, weaponText);


        if (!tags.containsKey(e.getEntity().getPlayer().getName())) {
            return;
        }

        if (!(System.currentTimeMillis() - tags.get(name).getTime() < PVP_TIME_OUT)) {
            return;
        }

        if (getServer().getPlayer(tags.get(name).getName()) == null) {
            return;
        }

        kills.put(Bukkit.getPlayer(tags.get(name).getName()).getUniqueId(), kills.getOrDefault(Bukkit.getPlayer(tags.get(name).getName()).getUniqueId(), 1) + 1);
        main.deathCosmetics(Bukkit.getPlayer(tags.get(name).getName()), e.getEntity());



        if (main.getDuelHandler().isPlayerInDuel(Bukkit.getPlayer(name).getUniqueId())) {
            return;
        }
        Bukkit.getPlayer(tags.get(name).getName()).addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 4, 1));

        handleBoosting(name);

        if (main.getAccessoryBag().playerHasAccessory(Bukkit.getPlayer(tags.get(name).getName()), CustomItems.CustomItem.vampriregem.getItemName())) {
            Bukkit.getPlayer(tags.get(name).getName()).setHealth(Math.min(Bukkit.getPlayer(tags.get(name).getName()).getHealth()+2,Bukkit.getPlayer(tags.get(name).getName()).getMaxHealth()));
        }


        if (killstreaks.containsKey(e.getEntity().getPlayer().getName())) {
            if (killstreaks.get(e.getEntity().getPlayer().getName()) > 4) {
                Bukkit.broadcastMessage(main.getCosmetics().getPlayerNameColor(Bukkit.getPlayer(e.getEntity().getPlayer().getName())) + e.getEntity().getPlayer().getName() + " §r§c§llost their " + killstreaks.get(e.getEntity().getPlayer().getName()) + "§r§c§l killstreak");
            }
        }
        killstreaks.put(e.getEntity().getPlayer().getName(), 0);


        updateTopKillers(tags.get(name).getName());

        main.applySidebar(Bukkit.getPlayer(e.getEntity().getName()));

        main.applySidebar( Bukkit.getPlayer(tags.get(name).getName()));

        tags.remove(e.getEntity().getName());


    }

    public int getDeaths(Player player) {
        return deaths.getOrDefault(player.getUniqueId(), 1);

    }
    public int getKills(Player player) {

        return kills.getOrDefault(player.getUniqueId(), 1);

    }




    public String getDeathMessage(PlayerDeathEvent e, Player victim) {
        String message = main.getCosmetics().getPlayerNameColor(Bukkit.getPlayer(victim.getName())) + victim.getDisplayName() + " §6died.";
        String name = victim.getName();


        if (!tags.containsKey(e.getEntity().getPlayer().getName())) {
            return message;
        }

        if (!(System.currentTimeMillis() - tags.get(name).getTime() < PVP_TIME_OUT)) {
            return message;
        }

        if (getServer().getPlayer(tags.get(name).getName()) == null) {
            return message;
        }

        message = main.getCosmetics().getPlayerNameColor(Bukkit.getPlayer(victim.getName())) + name
                + " §r§c" + main.getDeathMessage(Bukkit.getPlayer(tags.get(name).getName())) + "§r§c"
                + main.getCosmetics().getPlayerNameColor(Bukkit.getPlayer(tags.get(name).getName())) + tags.get(name).getName();

        return message;
    }


    public void save() {

        if (topKillers.size() > 0) { //if there is somethign to save

            for (int i = 0; i < topKillers.size(); i++) {


                main.getConfig().set("topKillers" + "." + i, topKillers.get(i).getUuid() + " " + topKillers.get(i).getName() + " " + topKillers.get(i).getKills());
            }

        }


        main.saveConfig();
    }


    public void restore() {
        if (main.getConfig().contains("topKillers")) {

            main.getConfig().getConfigurationSection("topKillers").getKeys(false).forEach(key -> {
                String[] data = main.getConfig().get("topKillers." + key).toString().split(" ");

                String name = data[1];
                String kills = data[2];
                UUID uuid = UUID.fromString(data[0]);

                KillerProfile killerProfile = new KillerProfile(uuid, name, Integer.parseInt(kills));

                topKillers.add(killerProfile);

            });
        }


        main.getConfig().set("topKillers", null);


    }


}

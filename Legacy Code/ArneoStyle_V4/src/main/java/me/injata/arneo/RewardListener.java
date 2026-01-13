package me.injata.arneo;

import me.injata.arneo.Main;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;


import java.sql.Time;
import java.util.ArrayList;
import java.util.List;


public class RewardListener implements Listener {


    private ConsoleCommandSender console;
    private Main main;

    public RewardListener(Main main) {
        console = Bukkit.getServer().getConsoleSender();
        this.main = main;

    }

    @EventHandler
    public void claimReward(PlayerInteractEvent e) {
        if (!(e.getAction().equals(Action.RIGHT_CLICK_BLOCK) || e.getAction().equals(Action.RIGHT_CLICK_AIR))) {
            return;
        }


        //  if (e.getPlayer().getItemInHand().getType().equals(Material.GOLD_NUGGET)) {
        //     sellGoldNugget(e.getPlayer());
        //      return;
        //   }

        //  if (e.getPlayer().getItemInHand().getType().equals(Material.GOLD_INGOT)) {
        //        sellGold(e.getPlayer());
        //       return;
        //    }
        if (e.getPlayer().getItemInHand().getItemMeta() == null) {
            return;
        }

        if (e.getPlayer().getInventory().getItemInMainHand().getItemMeta().getDisplayName().contains("Trophy") ||
                e.getPlayer().getInventory().getItemInMainHand().getItemMeta().getDisplayName().contains("Medal")) {
            if (e.getPlayer().getInventory().getItemInMainHand().getItemMeta().getDisplayName().contains("#3")) {
                rewardBronze(e.getPlayer());
                return;
            }

            if (e.getPlayer().getInventory().getItemInMainHand().getItemMeta().getDisplayName().contains("#2")) {
                rewardSilver(e.getPlayer());
                return;
            }

            if (e.getPlayer().getInventory().getItemInMainHand().getItemMeta().getDisplayName().contains("#1")) {

                rewardStar(e.getPlayer());
                return;
            }

        }



        if (e.getPlayer().getItemInHand().getItemMeta().getDisplayName().equals(main.getCustomItems().getCustomItem("sackofgold").getItemMeta().getDisplayName())) {

            if (e.getPlayer().getItemInHand().getAmount() == 1) {


                e.getPlayer().setItemInHand(null);
            } else {
                e.getPlayer().getItemInHand().setAmount(e.getPlayer().getItemInHand().getAmount() - 1);
            }
            e.getPlayer().playSound(e.getPlayer().getLocation(), Sound.ENTITY_HORSE_ARMOR, 1, 1);
            if (Math.random() > 0.9) {
                ItemStack pennies = main.getCustomItems().getCustomItem("goldbar").clone();
                e.getPlayer().sendMessage("§6+1 Gold Bar");

                e.getPlayer().getInventory().addItem(pennies);
            }
            ItemStack pennies = main.getCustomItems().getCustomItem("penny").clone();
            int amount = ((int) (Math.random() * 10)) + 2;
            pennies.setAmount(amount);
            e.getPlayer().getInventory().addItem(pennies);

            e.getPlayer().sendMessage("§6+" + amount + " Pennies");

            return;
        } else if (e.getPlayer().getItemInHand().getItemMeta().getDisplayName().equals(main.getCustomItems().getCustomItem("stackofgold").getItemMeta().getDisplayName())) {

            if (e.getPlayer().getItemInHand().getAmount() == 1) {


                e.getPlayer().setItemInHand(null);
            } else {
                e.getPlayer().getItemInHand().setAmount(e.getPlayer().getItemInHand().getAmount() - 1);
            }
            e.getPlayer().playSound(e.getPlayer().getLocation(), Sound.ENTITY_HORSE_ARMOR, 1, 1);

            ItemStack goldbars = main.getCustomItems().getCustomItem("goldbar").clone();
            int amount = (int) (Math.random() * 4) + 2;
            goldbars.setAmount(amount);
            e.getPlayer().getInventory().addItem(goldbars);

            e.getPlayer().sendMessage("§6+" + amount + " Gold Bars");

            return;
        } else if (e.getPlayer().getItemInHand().getItemMeta().getDisplayName().equals(main.getCustomItems().getCustomItem("xploot1").getItemMeta().getDisplayName())) {


            if (e.getPlayer().getItemInHand().getAmount() == 1) {


                e.getPlayer().setItemInHand(null);
            } else {
                e.getPlayer().getItemInHand().setAmount(e.getPlayer().getItemInHand().getAmount() - 1);
            }
            main.givePlayerXp(e.getPlayer(), 0.1);


            return;
        } else if (e.getPlayer().getItemInHand().getItemMeta().getDisplayName().equals(main.getCustomItems().getCustomItem("xploot2").getItemMeta().getDisplayName())) {


            if (e.getPlayer().getItemInHand().getAmount() == 1) {


                e.getPlayer().setItemInHand(null);
            } else {
                e.getPlayer().getItemInHand().setAmount(e.getPlayer().getItemInHand().getAmount() - 1);
            }
            main.givePlayerXp(e.getPlayer(), 1);


            return;
        } else if (e.getPlayer().getItemInHand().getItemMeta().getDisplayName().equals(main.getCustomItems().getCustomItem("xploot3").getItemMeta().getDisplayName())) {


            if (e.getPlayer().getItemInHand().getAmount() == 1) {


                e.getPlayer().setItemInHand(null);
            } else {
                e.getPlayer().getItemInHand().setAmount(e.getPlayer().getItemInHand().getAmount() - 1);
            }
            main.givePlayerXp(e.getPlayer(), 3);


            return;
        }
        if (e.getPlayer().getItemInHand().getItemMeta().getLore() == null) {
            return;
        }

        if (e.getPlayer().getItemInHand().getItemMeta().getLore().get(0).contains("cosmetic")) {
            Bukkit.dispatchCommand(e.getPlayer(), "cosmetics");
            e.setCancelled(true);
        }


    }

    private void sellGold(Player player) {
        if (!main.isSafe(player)) {
            player.sendMessage("§cMust be in a safezone to sell gold");
            return;
        }
        int num = player.getItemInHand().getAmount();
        player.getInventory().setItemInHand(new ItemStack(Material.AIR));
        main.givePlayerMoney(player.getName(), num);

    }

    private void sellGoldNugget(Player player) {
        if (!main.isSafe(player)) {
            player.sendMessage("§cMust be in a safezone to sell gold");
            return;
        }
        int num = player.getItemInHand().getAmount();
        player.getInventory().setItemInHand(new ItemStack(Material.AIR));
        main.givePlayerMoney(player.getName(), ((float) num / 10f));

    }

    private void rewardBronze(Player player) {

        Inventory gui = Bukkit.createInventory(player, 27, "Medal Options");

        ItemStack claimReward = new ItemStack(Material.BRICK);
        ItemStack showOff = new ItemStack(Material.SPRUCE_SIGN);

        ItemMeta claimMeta = claimReward.getItemMeta();
        claimMeta.setDisplayName(ChatColor.RESET + "" + ChatColor.AQUA + "Claim Reward");

        ItemMeta showOffMeta = claimReward.getItemMeta();
        showOffMeta.setDisplayName(ChatColor.RESET + "" + ChatColor.RED + "Show Off");

        claimReward.setItemMeta(claimMeta);
        showOff.setItemMeta(showOffMeta);

        if (player.getItemInHand().getItemMeta().getLore().size() < 1) {
            if (player.getItemInHand().getItemMeta().getLore().contains("Claimed")) {
                claimReward = new ItemStack(Material.BARRIER);


                claimMeta = claimReward.getItemMeta();
                claimMeta.setDisplayName(ChatColor.RESET + "" + ChatColor.AQUA + "Claim Reward");
                List<String> lore = claimMeta.getLore();
                lore.add("Claimed");
                claimMeta.setLore(lore);
                claimReward.setItemMeta(claimMeta);
            }
        }


        gui.setItem(10, showOff);
        gui.setItem(13, claimReward);
        gui.setItem(4, main.getCustomItems().getCustomItem("trophybag"));

        player.openInventory(gui);
    }


    private void rewardSilver(Player player) {
        Inventory gui = Bukkit.createInventory(player, 27, "Medal Options");

        ItemStack claimReward = new ItemStack(Material.IRON_INGOT);
        ItemStack showOff = new ItemStack(Material.ACACIA_SIGN);

        ItemMeta claimMeta = claimReward.getItemMeta();
        claimMeta.setDisplayName(ChatColor.RESET + "" + ChatColor.AQUA + "Claim Reward");

        ItemMeta showOffMeta = claimReward.getItemMeta();
        showOffMeta.setDisplayName(ChatColor.RESET + "" + ChatColor.RED + "Show Off");

        claimReward.setItemMeta(claimMeta);
        showOff.setItemMeta(showOffMeta);

        if (player.getItemInHand().getItemMeta().getLore().size() < 1) {
            if (player.getItemInHand().getItemMeta().getLore().contains("Claimed")) {
                claimReward = new ItemStack(Material.BARRIER);


                claimMeta = claimReward.getItemMeta();
                claimMeta.setDisplayName(ChatColor.RESET + "" + ChatColor.AQUA + "Claim Reward");
                List<String> lore = claimMeta.getLore();
                lore.add("Claimed");
                claimMeta.setLore(lore);
                claimReward.setItemMeta(claimMeta);
            }
        }


        gui.setItem(10, showOff);
        gui.setItem(13, claimReward);

        gui.setItem(4, main.getCustomItems().getCustomItem("trophybag"));
        player.openInventory(gui);
    }


    private void rewardStar(Player player) {
        Inventory gui = Bukkit.createInventory(player, 27, "Medal Options");


        ItemStack leaderboard = new ItemStack(Material.NAME_TAG);
        List<String> lore = new ArrayList<>();
        boolean weekly = player.getInventory().getItemInMainHand().getItemMeta().getDisplayName().contains("weekly");
        if (player.getItemInHand().getItemMeta().getLore().get(0).contains("Parkour")) {

            ItemMeta leaderboardItemMeta = leaderboard.getItemMeta();
            leaderboardItemMeta.setDisplayName(ChatColor.RESET + "" + ChatColor.AQUA + "Current Leaderboard");

            for (int i = 0; i < 10; i++) {
                lore.add(main.getParkourLeaderboardLine(player.getItemInHand().getItemMeta().getLore().get(0).replace("Parkour ", "").replace("§7", ""), i, weekly));
            }

            leaderboardItemMeta.setLore(lore);
            leaderboard.setItemMeta(leaderboardItemMeta);
        }

        ItemStack claimReward = new ItemStack(Material.DIAMOND);
        ItemMeta claimMeta = claimReward.getItemMeta();
        claimMeta.setDisplayName(ChatColor.RESET + "" + ChatColor.AQUA + "Claim Reward");
        claimReward.setItemMeta(claimMeta);

        ItemStack showOff = new ItemStack(Material.SPRUCE_SIGN);
        ItemMeta showOffMeta = claimReward.getItemMeta();
        showOffMeta.setDisplayName(ChatColor.RESET + "" + ChatColor.RED + "Show Off");
        showOff.setItemMeta(showOffMeta);

        if (player.getItemInHand().getItemMeta().getLore().size() < 1) {
            if (player.getItemInHand().getItemMeta().getLore().contains("Claimed")) {
                claimReward = new ItemStack(Material.BARRIER);


                claimMeta = claimReward.getItemMeta();
                claimMeta.setDisplayName(ChatColor.RESET + "" + ChatColor.AQUA + "Claim Reward");
                List<String> curlore = claimMeta.getLore();
                curlore.add("Claimed");
                claimMeta.setLore(lore);
                claimReward.setItemMeta(claimMeta);
            }
        }


        gui.setItem(10, showOff);
        gui.setItem(4, main.getCustomItems().getCustomItem("trophybag"));
        gui.setItem(13, claimReward);
        gui.setItem(16, leaderboard);
        player.openInventory(gui);
    }


}

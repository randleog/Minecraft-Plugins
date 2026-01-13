package me.injata.arneo;


import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.Statistic;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.UUID;

import static org.bukkit.Bukkit.getServer;

public class Playtime implements Listener, CommandExecutor {

    private HashMap<UUID, Long> playtime = new HashMap<>();
    private HashMap<UUID, Long> loginTime = new HashMap<>();


    private HashMap<UUID, Float> balances = new HashMap<>();
    private Main main;

    public Playtime(Main main) {
        this.main = main;
        topPlaytime = new ArrayList<>();


    }


    @EventHandler
    public void joinResetData(PlayerJoinEvent e) {
        loginTime.put(e.getPlayer().getUniqueId(), System.currentTimeMillis());
        if (!playtime.containsKey(e.getPlayer().getUniqueId())) {
            playtime.put(e.getPlayer().getUniqueId(), 0L);
        }
        balances.put(e.getPlayer().getUniqueId(), (float)main.getEconomy().getBalance(Bukkit.getOfflinePlayer(e.getPlayer().getUniqueId())));
        updateTopPlaytime(e.getPlayer().getName());

    }



    public long getPlaytimeSeconds(UUID player) {
        return (System.currentTimeMillis() / 1000 - loginTime.getOrDefault(player, System.currentTimeMillis()) / 1000 + playtime.getOrDefault(player, 0L));
    }

    @EventHandler
    public void onDisconnect(PlayerQuitEvent e) {
        UUID uuid = e.getPlayer().getUniqueId();
        playtime.put(uuid, getPlaytimeSeconds(uuid));
        balances.put(e.getPlayer().getUniqueId(), (float)main.getEconomy().getBalance(Bukkit.getOfflinePlayer(e.getPlayer().getUniqueId())));
        updateTopPlaytime(e.getPlayer().getName());

    }


    private void updateTopPlaytime(String name) {


        Player player = Bukkit.getPlayer(name);
        UUID uuid = player.getUniqueId();

        for (int i = 0; i < topPlaytime.size(); i++) {
            if (topPlaytime.get(i).getUuid().equals(uuid)) {
                topPlaytime.remove(i);
                i = i - 1;
            }
        }
        topPlaytime.add(new PlaytimeProfile(uuid, player.getName(), (int) getPlaytimeSeconds(uuid)));
        Collections.sort(topPlaytime);

        while (topPlaytime.size() > 10) {
            topPlaytime.remove(10);


        }

        editLeaderboard();


    }

    private void editLeaderboard() {


        if (!main.getHolograms().hologramExists("playtime")) {
            main.getHolograms().createHologram("playtime", "world_old", -123.9, 90, 91, -90, 0);
        }
        StringBuilder text = new StringBuilder("§a§lPlaytime Leaderboard");
        for (int i = 0; i < topPlaytime.size(); i++) {
            text.append("\n").append(ChatColor.AQUA).append("#").append(i + 1).append(" ").append(topPlaytime.get(i).getName()).append(": ").append(main.formatHours((long) topPlaytime.get(i).getTime()));
        }
        main.getHolograms().setHologramText("playtime", text.toString());




    }
    private ArrayList<PlaytimeProfile> topPlaytime;




    public void save() {

        if (topPlaytime.size() > 0) { //if there is somethign to save

            for (int i = 0; i < topPlaytime.size(); i++) {


                main.getConfig().set("playtime" + "." + i, topPlaytime.get(i).getUuid() + " " + topPlaytime.get(i).getName() + " " + topPlaytime.get(i).getTime());
            }

            main.saveConfig();
        }

        int i = 0;
        for (UUID uuid : playtime.keySet()) {


            main.getConfig().set("playerplaytime" + "." + i, uuid.toString() + " " + playtime.get(uuid));
            i++;
        }




        main.saveConfig();
    }

    public void restore() {
        if (main.getConfig().contains("playtime")) {

            main.getConfig().getConfigurationSection("playtime").getKeys(false).forEach(key -> {
                String[] data = main.getConfig().get("playtime." + key).toString().split(" ");

                String name = data[1];
                String kills = data[2];
                UUID uuid = UUID.fromString(data[0]);

                PlaytimeProfile killerProfile = new PlaytimeProfile(uuid, name, Integer.parseInt(kills));

                topPlaytime.add(killerProfile);


            });
            Collections.sort(topPlaytime);
        }

        if (main.getConfig().contains("playerplaytime")) {

            main.getConfig().getConfigurationSection("playerplaytime").getKeys(false).forEach(key -> {
                String[] data = main.getConfig().get("playerplaytime." + key).toString().split(" ");

                String time = data[1];

                UUID uuid = UUID.fromString(data[0]);
                playtime.put(uuid, (Long.parseLong(time)));


            });

        }

        main.getConfig().set("playtime", null);

        main.getConfig().set("playerplaytime", null);





    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {

        if (!cmd.getName().equalsIgnoreCase("playtime")) {
            return false;
        }
        if (args.length < 1) {
            return false;
        }

        sender.sendMessage("§aTotal playtime: " + (main.formatSeconds((((getPlaytimeSeconds(Bukkit.getOfflinePlayer(args[0]).getUniqueId())))))));

        return true;


    }
}

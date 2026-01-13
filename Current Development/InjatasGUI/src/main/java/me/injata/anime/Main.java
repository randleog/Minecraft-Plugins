package me.injata.anime;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.bukkit.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.*;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;


import java.util.*;


public class Main extends JavaPlugin implements Listener, CommandExecutor {

    private ConsoleCommandSender console;

    private String[] dependencies = new String[]{"Injatas_Ranks"};

    private Simple_Keymap_Saver keymap;

    private HashMap<UUID,AnimeProfile> userProfiles;


    @Override
    public void onEnable() {
        userProfiles = new HashMap<>();

        System.out.println(getPluginTitle() + " has started");

        checkDependencies();

        console = Bukkit.getServer().getConsoleSender();

        keymap = new Simple_Keymap_Saver(this);

        keymap.addCategory("anilistname");
        keymap.addCategory("waifu");
        keymap.addCategory("husbando");
        keymap.restoreData();


        getServer().getPluginManager().registerEvents(this, this);

        this.getCommand("anime").setExecutor(this);

      //  this.getCommand("hub").setExecutor(this);




    }

    private Map<String, Boolean> dependencyMap= new HashMap<>();

    private void checkDependencies() {

        for (String s : dependencies) {
            boolean result = Bukkit.getPluginManager().getPlugin(s) != null;
            dependencyMap.put(s,result);
            if (result) {
               // dependencyMap.put(s,Bukkit.getPluginManager().getPlugin(s) != null);
            } else {
                System.out.println(getPluginTitle()+ " is missing dependency: " + s + " - this plugin may not function fully");
            }
        }

        if (Bukkit.getPluginManager().getPlugin("PluginName") != null) {
            // Plugin is enabled
        } else {
            // Plugin is not enabled
        }
    }


    private boolean checkUserPermissionUUID(UUID user, String value, String[] args) {
        if (dependencyMap.get("Injatas_Ranks")) {
            return false; ///TODO: need to access Injatas ranks as a depencency, when i code that plugin
        }
        return false;
    }





    public String getPluginTitle() {
        return this.getPluginMeta().getName() + " by " + this.getPluginMeta().getAuthors().get(0);
    }






    public ConsoleCommandSender getConsole() {
        return console;
    }

    public void sendHelp(CommandSender sender) {
        sender.sendMessage("/anime player");
        sender.sendMessage("/anime player list");
        sender.sendMessage("/anime profile");
        sender.sendMessage("/anime profile list");
        sender.sendMessage("/anime anilist setname (name)");
        sender.sendMessage("/anime anilist load");


        sender.sendMessage("/anime husbando ");
        sender.sendMessage("/anime husbando set (character)");
        sender.sendMessage("/anime waifu");
        sender.sendMessage("/anime waifu set (character)");
        sender.sendMessage("todo:");
        sender.sendMessage("/anime profile favoritecharacters");
        sender.sendMessage("/anime profile favoriteanime");
    }


    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String
            label, String[] args) {


        UUID userId = Bukkit.getPlayer(sender.getName()).getUniqueId();
        switch (label.toLowerCase()) {
            case "anime" -> {
                if (args.length ==0) {
                    sendHelp(sender);
                    return true;
                }
                switch (args[0].toLowerCase()) {
                    case "profile" -> {
                        //give the user a gui (or chat) summary of their anime information
                        sender.sendMessage("anilist name: " + keymap.getValue("anilistname",userId.toString()));
                        if (!userProfiles.containsKey(userId)) {
                            sender.sendMessage("profile not loaded");
                            return true;
                        }
                        AnimeProfile profile = userProfiles.get(userId);
                        if (args.length >1) {
                            switch (args[1].toLowerCase()) {
                                 case "list" -> {

                                     sender.sendMessage("name: " + profile.getDisplayString());
                                 }
                            }

                        } else {
                            sender.sendMessage(profile.getTitleCard());
                            sender.sendMessage("waifu: " + keymap.getValue("waifu",userId.toString()));
                            sender.sendMessage("husbando: " + keymap.getValue("husbando",userId.toString()));
                        }




                        return true;

                    }
                    case "player" -> {
                        if (!(args.length >1)) {
                            sender.sendMessage("specify player name");
                            return true;
                        }
                        UUID playerUUID = Bukkit.getOfflinePlayer(args[1]).getUniqueId();
                        if (!userProfiles.containsKey(playerUUID)) {
                            sender.sendMessage("player does not have a loaded account");
                            return true;
                        }


                        AnimeProfile profile = userProfiles.get(playerUUID);
                        if (args.length >2) {
                            if (args[2].equalsIgnoreCase("list")) {


                                sender.sendMessage("name: " + profile.getDisplayString());

                            }
                        } else {
                            sender.sendMessage(profile.getTitleCard());
                            sender.sendMessage("waifu: " + keymap.getValue("waifu",playerUUID.toString()));
                            sender.sendMessage("husbando: " + keymap.getValue("husbando",playerUUID.toString()));
                        }


                        return true;

                    }

                    case "husbando" -> {
                        if (args.length==1) {
                            sender.sendMessage(keymap.getValue("husbando",userId.toString()));
                            return true;
                        }
                        if (args[1].equalsIgnoreCase("set")) {
                            if (args.length >2) {
                                String name = "";
                                for (int i = 2; i< args.length; i++) {
                                    name = name + " " + args[i];
                                }
                                if (!name.isEmpty()) {
                                    name = name.substring(1);
                                }
                                keymap.addValue("husbando",userId.toString(),name);
                                sender.sendMessage("set your husbando to " + name);
                                return true;
                            }
                        }

                    }
                    case "waifu" -> {
                        if (args.length==1) {
                            sender.sendMessage(keymap.getValue("waifu",userId.toString()));
                            return true;
                        }
                        if (args[1].equalsIgnoreCase("set")) {
                            if (args.length >2) {
                                String name = "";
                                for (int i = 2; i< args.length; i++) {
                                    name = name + " " + args[i];
                                }
                                if (!name.isEmpty()) {
                                    name = name.substring(1);
                                }
                                keymap.addValue("waifu",userId.toString(),name);
                                sender.sendMessage("set your waifu to " + name);
                                return true;
                            }
                        }

                    }
                    case "anilist" -> {
                        if (args.length < 2) {
                            sendHelp(sender);
                            return true;
                        }
                        if (args[1].equalsIgnoreCase("load") && args.length==2) {
                            if (!userProfiles.containsKey(userId) || (userProfiles.containsKey(userId) && System.currentTimeMillis() - userProfiles.get(userId).loadTime > 300000)) {
                                if (!keymap.getValue("anilistname", userId.toString()).isEmpty()) {

                                  //  BukkitRunnable bukkitRunnable = new BukkitRunnable() {
                                    Thread thread = new Thread(new Runnable() {
                                        @Override
                                        public void run() {
                                            userProfiles.put(userId,AnilistQueryManager.getAnimeProfile(keymap.getValue("anilistname",userId.toString())));

                                            sender.sendMessage("profile loaded");
                                        }
                                    });
                                    thread.start();

                                    sender.sendMessage("loading");
                                    return true;
                                } else {

                                }

                            } else {
                                sender.sendMessage("wait 5 minutes before loading your profile again");
                                return true;
                            }
                            keymap.addValue("anilistname",userId.toString(),args[2]);
                            return true;
                        }
                        if (args[1].equalsIgnoreCase("setname") && args.length==3) {
                            keymap.addValue("anilistname",userId.toString(),args[2]);
                            return true;
                        }
                        sendHelp(sender);
                        return true;
                    }
                }
                sendHelp(sender);
                return true;
            }
        }
        sendHelp(sender);
        return true;
    }







    @Override
    public void onDisable() {



        System.out.println("stopping " + getPluginTitle());


        keymap.saveData();


    }

}

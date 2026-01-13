package me.injata.anime;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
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

    private HashMap<String,AnimeCharacter> characterList;


    @Override
    public void onEnable() {
        userProfiles = new HashMap<>();
        characterList = new HashMap<>();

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

    public void sendMessage(CommandSender sender, String message) {
        sender.sendMessage(message);

    }

    public void sendMessage(CommandSender sender, String message, String hover) {

        TextComponent name = new TextComponent("§a"+message);

        name.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder(hover).create())  );

        sender.spigot().sendMessage(name);
       // sender.sendMessage(name);

    }


    public void sendMessage(Player player, String message) {
        player.sendMessage(message);
    }

    public void sendHelp(CommandSender sender) {
        sendMessage(sender,"/anime player");
        sendMessage(sender,"/anime player list");
        sendMessage(sender,"/anime profile");
        sendMessage(sender,"/anime profile list");
        sendMessage(sender,"/anime anilist setname (name)");
        sendMessage(sender,"/anime anilist load");


        sendMessage(sender,"/anime husbando ");
        sendMessage(sender,"/anime husbando set (character)");
        sendMessage(sender,"/anime waifu");
        sendMessage(sender,"/anime waifu set (character)");

        sendMessage(sender,"/anime character list");
        sendMessage(sender,"/anime character (name)");
        sendMessage(sender,"/anime character blocks (name)");
    }
    private void loadWaifu(String waifu, CommandSender sender) {
        if (waifu.isEmpty()) {
            return;
        }
        if (characterList.containsKey(waifu)) {
            return;
        }
        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {

                characterList.put(waifu,AnilistQueryManager.queryAnimeCharacter(waifu));

                sender.sendMessage("character " + waifu + "loaded? -> " +((characterList.get(waifu)==null) ? "failed" : "success"));
            }
        });
        thread.start();
    }
    private void loadPlayerWaifus(UUID player, CommandSender sender) {
        loadWaifu(keymap.getValue("waifu",player.toString()), sender);
        loadWaifu(keymap.getValue("husbando",player.toString()), sender);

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
                        sendMessage(sender,"anilist name: " + keymap.getValue("anilistname",userId.toString()));
                        sendMessage(sender,"waifu: " + keymap.getValue("waifu",userId.toString()));
                        sendMessage(sender,"husbando: " + keymap.getValue("husbando",userId.toString()));
                        if (!userProfiles.containsKey(userId)) {
                            sendMessage(sender,"profile not loaded");
                            return true;
                        }
                        AnimeProfile profile = userProfiles.get(userId);
                        if (args.length >1) {
                            switch (args[1].toLowerCase()) {
                                 case "list" -> {

                                     sendMessage(sender,"name: " + profile.getDisplayString());
                                 }
                            }

                        } else {
                            sendMessage(sender,profile.getTitleCard());

                        }




                        return true;

                    }
                    case "player" -> {
                        if (!(args.length >1)) {
                            sendMessage(sender,"specify player name");
                            return true;
                        }
                        UUID playerUUID = Bukkit.getOfflinePlayer(args[1]).getUniqueId();
                        if (!userProfiles.containsKey(playerUUID)) {
                            sendMessage(sender,"player does not have a loaded account");
                            return true;
                        }


                        AnimeProfile profile = userProfiles.get(playerUUID);
                        if (args.length >2) {
                            if (args[2].equalsIgnoreCase("list")) {


                                sendMessage(sender,"name: " + profile.getDisplayString());

                            }
                        } else {
                            sendMessage(sender,profile.getTitleCard());
                            sendMessage(sender,"waifu: " + keymap.getValue("waifu",playerUUID.toString()));
                            sendMessage(sender,"husbando: " + keymap.getValue("husbando",playerUUID.toString()));
                        }


                        return true;

                    }


                    ///  remember to add searching CAHRACTER by id eg 168421
                // it should also collect the waifu name
                    //remember to check for duplicate names, and hence give them names on the back end like rima_2
                    case "character" -> {
                        if (args.length==1) {
                            sendMessage(sender,"usage: /anime character list or /anime character (name)");
                            return true;
                        }
                        if (args[1].equalsIgnoreCase("list")) {
                            sendMessage(sender, "=-=-= Saved anime characters: =-=-=");
                            for (Map.Entry<String, AnimeCharacter> a : characterList.entrySet()) {
                                //in the future, i should make the anime characters name have hover text with fuller descriptons...
                                ///  also i should in general be using item gui invetntory system, made with a sepertate plugin. if that dependency exists, use gui instead
                                if (a != null) {
                                    sendMessage(sender, a.getValue().getDisplayFull(false, 0, false)
                                            , a.getValue().getChatImage());

                                }

                            }
                            return true;
                        } else if (args[1].equalsIgnoreCase("blocks")) {
                            if (args.length==2) {
                                sendMessage(sender,"usage: /anime character blocks (name)");
                                return true;
                            }
                            AnimeCharacter a = getAnimeCharacterFromArgs(args,2);
                            a.displayBlockPacketWaifu(Bukkit.getPlayer(sender.getName()));
                        } else {
                            String name = "";
                            for (int i = 1; i< args.length; i++) {
                                name = name + " " + args[i];
                            }
                            if (!name.isEmpty()) {
                                name = name.substring(1);
                            }
                            AnimeCharacter a = characterList.get(name);
                            if (a != null) {
                                sendMessage(sender, a.getDisplayFull(false, 100,true),a.getChatImage());
                                return true;
                            } else {
                              //  ""
                            }

                        }
                    }

                    case "husbando" -> {
                        if (args.length==1) {
                            sendMessage(sender,keymap.getValue("husbando",userId.toString()));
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
                                sendMessage(sender,"set your husbando to " + name);
                                return true;
                            }
                        }

                    }
                    case "waifu" -> {
                        if (args.length==1) {
                            sendMessage(sender,keymap.getValue("waifu",userId.toString()));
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
                                sendMessage(sender,"set your waifu to " + name);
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
                            if (!userProfiles.containsKey(userId) || (userProfiles.containsKey(userId) && System.currentTimeMillis() - userProfiles.get(userId).loadTime >  (sender.isOp() ? 5000 : 300000))) {
                                if (!keymap.getValue("anilistname", userId.toString()).isEmpty()) {

                                  //  BukkitRunnable bukkitRunnable = new BukkitRunnable() {
                                    Thread thread = new Thread(new Runnable() {
                                        @Override
                                        public void run() {
                                            userProfiles.put(userId,AnilistQueryManager.getAnimeProfile(keymap.getValue("anilistname",userId.toString())));
                                            loadPlayerWaifus(userId,sender);
                                            sendMessage(sender,"profile loaded");
                                        }
                                    });
                                    thread.start();




                                    sendMessage(sender,"loading");
                                    return true;
                                } else {

                                }

                            } else {
                                sendMessage(sender,"wait "+ (sender.isOp() ? 5000 : 300000)/1000 + " seconds before loading your profile again");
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


    public AnimeCharacter getAnimeCharacterFromArgs(String[] args, int start) {
        String name = "";
        for (int i = start; i< args.length; i++) {
            name = name + " " + args[i];
        }
        if (!name.isEmpty()) {
            name = name.substring(1);
        }
        return characterList.get(name);
    }






    @Override
    public void onDisable() {



        System.out.println("stopping " + getPluginTitle());


        keymap.saveData();


    }

}

package me.injata.ranks;


import org.bukkit.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;


public class Main extends JavaPlugin implements Listener, CommandExecutor {

    private ConsoleCommandSender console;

    private String[] dependencies = new String[]{"Injatas_Ranks"};

    private Simple_Keymap_Saver keymap;

    private Ranks rankManager;

    private ChatHandler chatManager;


    @Override
    public void onEnable() {

        rankManager = new Ranks(this);
        rankManager.restore();

        chatManager = new ChatHandler(this);

        System.out.println(getPluginTitle() + " has started");

        checkDependencies();

        console = Bukkit.getServer().getConsoleSender();

     //   keymap = new Simple_Keymap_Saver(this);

     //   keymap.addCategory("Authority");


        /*
        ATTENTION FUTURE INJATA READING THIS!!!!!!!!!!


        I should code the keymap so that there are multiple different types of rank. EG you can be admin AND youtuber, AND AND assassin rank.
        i need to think of all sorts of ways these ranks might be able to co-exist. they are defined by outside plugins, but by default we have authoritive rank type.

        my combat skills plugin might import the assassin types of rank, so you can be guard or assassin

        parkour plugin might be able to import the different ranks for the users parkour.




         */



        //keymap.addCategory("warp");


     //   keymap.restoreData();
        getServer().getPluginManager().registerEvents(rankManager, this);
        getServer().getPluginManager().registerEvents(chatManager, this);
        getServer().getPluginManager().registerEvents(this, this);

        this.getCommand("rank").setExecutor(rankManager);
        this.getCommand("setrank").setExecutor(rankManager);
        this.getCommand("fakerank").setExecutor(rankManager);
        this.getCommand("fakejoin").setExecutor(rankManager);
        this.getCommand("fakeleave").setExecutor(rankManager);

        this.getCommand("a").setExecutor(rankManager);
        this.getCommand("anonymous").setExecutor(rankManager);
        this.getCommand("hiderank").setExecutor(rankManager);
        this.getCommand("hr").setExecutor(rankManager);

      //  this.getCommand("hub").setExecutor(this);




    }

    public String getPlayerName(UUID player) {
        return Bukkit.getPlayer(player).getDisplayName();
    }

    public Ranks getRanks() {
        return rankManager;
    }




    //need a way to check a single permission string, if a player has access to something specific
    //need a way to check the level of permission a player has in a certain thing. string key, output integer level of power
    //need a way to alter numbers via permission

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


    public boolean checkUserPermissionUUID(UUID user, String... permission) {
        return keymap.checkUserPermission(user, permission[0]);

    }





    interface STRINGVALUE {
        public String toString();


    }



    public String getPluginTitle() {
        return this.getPluginMeta().getName() + " by " + this.getPluginMeta().getAuthors().get(0);
    }

    public ConsoleCommandSender getConsole() {
        return console;
    }


    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String
            label, String[] args) {

        if (sender.isOp()) {

            if (label.equalsIgnoreCase("rank")) {

                if (args.length==0) {
                    return false;
                }
                switch (args[0]) {
                    case "set" -> {
                        if (args.length < 3) {
                            return false;
                        }
                    }
                }
                //set player rank
                //list rank categories
                //
                 //hiderank, showrank, anonymous, fakejoin, fakeleave

                //add rank permission string
                //edit modifier value
                //edit chat parameter



            }
        } else {

            sender.sendMessage("§cYour knowledge of the admin command list is worrying... your name has been noted");
            System.out.println("HEY, OWNER! this guy right here");
        }
     return true;
    }


    @Override
    public void onDisable() {



        System.out.println("stopping " + getPluginTitle());

        rankManager.save();

       // keymap.saveData();


    }

}

package me.injata.arneo;

import com.destroystokyo.paper.ParticleBuilder;


import io.papermc.paper.math.Rotations;
import org.bukkit.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;

import static org.bukkit.Bukkit.getConsoleSender;
import static org.bukkit.Bukkit.getServer;





public class Main extends JavaPlugin implements Listener, CommandExecutor {

    private ConsoleCommandSender console;

    private String[] dependencies = new String[]{"Injatas_Ranks"};

    private Simple_Keymap_Saver keymap;


    @Override
    public void onEnable() {

        System.out.println(getPluginTitle() + " has started");

        checkDependencies();

        console = Bukkit.getServer().getConsoleSender();

        keymap = new Simple_Keymap_Saver(this);

        keymap.addCategory("teleport");
        keymap.addCategory("warp");
        keymap.restoreData();


        getServer().getPluginManager().registerEvents(this, this);

        this.getCommand("checkuserdomain").setExecutor(this);
        this.getCommand("domainteleport").setExecutor(this);
        this.getCommand("domainwarp").setExecutor(this);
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

    private boolean checkUserPermission(String name, String value, String[] args) {
        if (!nameUUID.containsKey(name)) {
            return false;
        } else {
            return checkUserPermissionUUID(nameUUID.get(name), value, args);
        }
    }



    interface STRINGVALUE {
        public String toString();


    }



    private Map<UUID, String> hostNamesUUID = new HashMap<>();
    private Map<String, UUID> nameUUID = new HashMap<>();

    @EventHandler(priority = EventPriority.HIGH) // high because we want to get the string value before a onLogin which might want the info is ran
    private void onLogin(PlayerLoginEvent event) {
        hostNamesUUID.put(event.getPlayer().getUniqueId(), event.getHostname());
        nameUUID.put(event.getPlayer().getName().toUpperCase(),event.getPlayer().getUniqueId());

        String curDomain = event.getHostname().split(":")[0];

        if (!keymap.getValue("warp", curDomain).isEmpty()) {
            new BukkitRunnable() {
                @Override
                public void run() {
                    Bukkit.dispatchCommand(getServer().getConsoleSender(),"warp "
                            + keymap.getValue("warp",curDomain) + " " + event.getPlayer().getName());
                    cancel();
                }
            }.runTaskTimer(this, 10, 1);

        }

        if (!keymap.getValue("teleport", curDomain).isEmpty()) {
            new BukkitRunnable() {
                @Override
                public void run() {
                    Bukkit.dispatchCommand(getServer().getConsoleSender(),"tp "
                            + event.getPlayer().getName() + " " + keymap.getValue("teleport",curDomain).replace("_"," "));
                    cancel();
                }
            }.runTaskTimer(this, 10, 1);

        }

    }

    public String getRecentPlayerDomain(UUID uuid) {
        return hostNamesUUID.get(uuid);
    }

    public String getRecentPlayerDomain(String name) {
        return hostNamesUUID.get(nameUUID.get(name.toUpperCase()));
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

        if (checkUserPermission(sender.getName(), label, args) || sender.isOp()) {

            if (label.equalsIgnoreCase("checkuserdomain")) {
                if (args.length ==0) {
                    sender.sendMessage("§cusage: /checkuserdomain (name) (name) ...");
                } else {
                    for (String s : args) {
                        sender.sendMessage("§cUser " + s + " is " + getRecentPlayerDomain(s));
                    }
                }
            } else if (label.equalsIgnoreCase("domainteleport")) {
                if (args.length ==0) {
                    sender.sendMessage("§cusage: /domainteleport (add/remove/list)");
                    sender.sendMessage("§cEG /domainteleport add (domain) x y z");
                    sender.sendMessage("§c/domainteleport remove (domain)");

                } else {
                    switch (args[0].toLowerCase()) {
                        case "list" ->{
                            sender.sendMessage("§cList of teleport domains:");
                            Map<String, String> tpmap= keymap.getValues("teleport");
                            for (String s : tpmap.keySet() ) {
                                sender.sendMessage("§c" + s + " -> " + tpmap.get(s));
                            }



                        }
                        case "add" ->{
                            if (args.length < 5) {
                                sender.sendMessage("§c/domainteleport add (domain) x y z");
                            } else {
                                keymap.addValue("teleport",args[1], args[2] + "_" + args[3] + "_" + args[4]);
                            }
                        }
                        case "remove" ->{
                            if (args.length < 2) {
                                sender.sendMessage("§c/domainteleport remove (domain)");
                            } else {
                                keymap.removeValue("teleport",args[1]);
                            }
                        }
                    }
                }


            } else if (label.equalsIgnoreCase("domainwarp")) {
                if (args.length ==0) {
                    sender.sendMessage("§cusage: /domainwarp (add/remove/list)");
                    sender.sendMessage("§cEG /domainwarp add (domain) warpname");
                    sender.sendMessage("§c/domainwarp remove (domain)");

                } else {
                    switch (args[0].toLowerCase()) {
                        case "list" ->{
                            sender.sendMessage("§cList of warp domains:");
                            Map<String, String> tpmap= keymap.getValues("warp");
                            for (String s : tpmap.keySet() ) {
                                sender.sendMessage("§c" + s + " -> " + tpmap.get(s));
                            }



                        }
                        case "add" ->{
                            if (args.length < 3) {
                                sender.sendMessage("§c/domainwarp add (domain) (warp)");
                            } else {
                                keymap.addValue("warp",args[1], args[2]);
                            }
                        }
                        case "remove" ->{
                            if (args.length < 2) {
                                sender.sendMessage("§c/domainwarp remove (domain)");
                            } else {
                                keymap.removeValue("warp",args[1]);
                            }
                        }
                    }
                }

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


        keymap.saveData();


    }

}

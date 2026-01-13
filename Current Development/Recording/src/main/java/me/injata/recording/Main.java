package me.injata.recording;


import org.bukkit.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.*;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;


public class Main extends JavaPlugin implements Listener, CommandExecutor {

    private ConsoleCommandSender console;

    private String[] dependencies = new String[]{"Injatas_Ranks"};

    private Simple_Keymap_Saver keymap;

    private Recording recording;


    @Override
    public void onEnable() {

        System.out.println(getPluginTitle() + " has started");

        checkDependencies();

        console = Bukkit.getServer().getConsoleSender();

        keymap = new Simple_Keymap_Saver(this);
        recording = new Recording(this);

        keymap.addCategory("recordings");
        keymap.addCategory("killEntities");
        keymap.addCategory("recordingWorlds");
        keymap.restoreData();

        recording.restoreData();


        getServer().getPluginManager().registerEvents(this, this);

        this.getCommand("recording").setExecutor(recording);

        //  this.getCommand("hub").setExecutor(this);


    }
    public void copyRecording(String old, String newV) {
        recording.copyRecording(old,newV);
    }


    public void setRecordingWorld(String recording, String world) {
        keymap.addValue("recordingWorlds",recording,world);
    }
    public String getRecordingWorld(String recording) {
        return keymap.getValue("recordingWorlds",recording);
    }
    public void startRecording(String name, Player player) {
        recording.record(name, player, false);
    }

    public void cancelRecording(String name) {
        recording.cancelRecording(name);
    }
    public void endRecording(String name) {
        recording.endRecording(name);
    }

    public void setKillEntityList(String list) {
        keymap.addValue("killEntities","list",list);
    }

    private boolean hasLoaded = false;

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        if (!hasLoaded) {
      //      String[] uuidList = keymap.getValue("killEntities", "list").split(",");
         //   for (String s : uuidList) {
           //     Entity entity = Bukkit.getEntity(UUID.fromString(s));
           //     if (entity != null) {
           //         entity.remove();
         //       }
        //    }
        //    setKillEntityList("");

       //     hasLoaded = true;

            for (World world : Bukkit.getWorlds()) {
                for (Entity entity : world.getEntities()) {
                    if (entity instanceof ArmorStand) {
                        ArmorStand stand = (ArmorStand) entity;
                        if (stand.getItem(EquipmentSlot.HEAD).getType()==Material.PLAYER_HEAD) {
                            entity.remove();
                            System.out.println("removed armor stand");
                        }
                    }
                }
            }
        }
    }

    private Map<String, Boolean> dependencyMap = new HashMap<>();

    private void checkDependencies() {

        for (String s : dependencies) {
            boolean result = Bukkit.getPluginManager().getPlugin(s) != null;
            dependencyMap.put(s, result);
            if (result) {
                // dependencyMap.put(s,Bukkit.getPluginManager().getPlugin(s) != null);
            } else {
                getLogger().info(getPluginTitle() + " is missing dependency: " + s + " - this plugin may not function fully");
           //     System.out.println(getPluginTitle() + " is missing dependency: " + s + " - this plugin may not function fully");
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
    public void onDisable() {


        System.out.println("stopping " + getPluginTitle());


        recording.saveData();

        recording.onDisable();

        keymap.saveData();


    }

}

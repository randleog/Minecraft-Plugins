package me.injata.holograms;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;


public class Main extends JavaPlugin implements Listener, CommandExecutor {

    private ConsoleCommandSender console;

    private String[] dependencies = new String[]{"Injatas_Ranks"};

    private Simple_Keymap_Saver keymap;

    private HashMap<String, String> bufferedHologramData = new HashMap<>();

    private Holograms hologramManager;


    @Override
    public void onEnable() {

        hologramManager = new Holograms(this);

        System.out.println(getPluginTitle() + " has started");

        checkDependencies();

        console = Bukkit.getServer().getConsoleSender();

        keymap = new Simple_Keymap_Saver(this);

        keymap.addCategory("textPool");
        keymap.addCategory("hologram");
        keymap.addCategory("associations");
        keymap.addCategory("killHolograms");


        keymap.restoreData();


        getServer().getPluginManager().registerEvents(this, this);

        this.getCommand("hologram").setExecutor(this);
        //  this.getCommand("hub").setExecutor(this);


    }

    //text should already be fully formatted with \n and color coded.
    //additionally, you can use this to update the text on future changes, even if the textpool already exists.
    //changes will propogate to all assocated holograms.
    public void setTextPoolEntry(String key, String text) {
        keymap.addValue("textPool", key, text);
        if (hologramManager.textPoolAssociationExists(key)) {
            for (String s : hologramManager.getAssociatedHolograms(key)) {
                hologramManager.setHologramText(s, text);
            }
        }

    }

    private boolean hasLoaded = false;


    public void setKillHologramList(String list) {
        keymap.addValue("killHolograms", "lastSession", list);
    }

    @EventHandler
    public void joinResetData(PlayerJoinEvent e) {
        if (!hasLoaded) {
            killResetHolograms();
            for (Map.Entry<String, String> s : keymap.getValues("hologram").entrySet()) {
                String[] values = s.getValue().split(",");
                hologramManager.createHologram(s.getKey()
                        , values[0]
                        , Double.parseDouble(values[1])
                        , Double.parseDouble(values[2])
                        , Double.parseDouble(values[3])
                        , Float.parseFloat(values[4])
                        , Float.parseFloat(values[5]));
            }

            for (Map.Entry<String, String> s : keymap.getValues("associations").entrySet()) {
                hologramManager.associateTextPool(s.getKey(), s.getValue());
            }


            hasLoaded = true;
        }
    }

    //this method makes the plugin incompatible with any other textDisplay entities in your world.
    //if i need to make this plugin compatible with other textdisplays,
    // i will need to get the original version of this method (commented out) to work consistently.
    public void killResetHolograms() {
        //    if (!keymap.entryExists("killHolograms","lastSession"))  {
        //         return;
        //  }
        //    String[] removeUUID = keymap.getValue("killHolograms","lastSession").split(",");
        for (World world : Bukkit.getWorlds()) {
            for (Entity entity : world.getEntities()) {
                if (entity instanceof TextDisplay) {
                    entity.remove();
                }
            }
        }
       /* }
        for (String s : removeUUID) {
            Entity e = Bukkit.getEntity(UUID.fromString(s));
            if (e != null) {
                e.remove();
            }
        }


     */
    }

    public String getTextPoolValue(String key) {
        return keymap.getValue("textPool", key);
    }

    public void createHologram(String name, String world, double x, double y, double z, float rotation1, float rotation2) {
        hologramManager.createHologram(name, world, x, y, z, rotation1, rotation2);
        keymap.addValue("hologram", name, world + "," + x + "," + y + "," + z + "," + rotation1 + "," + rotation2);
    }

    public void associateTextPoolHologram(String name, String key) {
        hologramManager.associateTextPool(name, key);

        keymap.addValue("associations", name, key);
        //  hologramManager.setHologramText(name,keymap.getValue("textPool",key));

    }

    private Map<String, Boolean> dependencyMap = new HashMap<>();

    private void checkDependencies() {

        for (String s : dependencies) {
            boolean result = Bukkit.getPluginManager().getPlugin(s) != null;
            dependencyMap.put(s, result);
            if (result) {
                // dependencyMap.put(s,Bukkit.getPluginManager().getPlugin(s) != null);
            } else {
                System.out.println(getPluginTitle() + " is missing dependency: " + s + " - this plugin may not function fully");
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
        return false;
    }


    interface STRINGVALUE {
        public String toString();


    }

    public String getPlayerName(UUID uuid) {
        return Bukkit.getOfflinePlayer(uuid).getName();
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
        if (!sender.isOp()) {
            return true;
        }

        switch (label.toLowerCase()) {
            case "hologram" -> {
                if (args.length < 1) {
                    commandHelp(sender);
                    return true;
                }
                switch (args[0].toLowerCase()) {
                    case "set" -> {
                        if (!sender.isOp()) {
                            sender.sendMessage("§aa bit keen there, aint ya? get the owner to do /op (your name)");
                            return true;
                        }
                        if (args.length < 2) {
                            sender.sendMessage("§ausage: /hologram set (name)");
                            sender.sendMessage("§aor /hologram set (name) (textpoolname)");
                            return true;
                        }
                        Player player = Bukkit.getPlayer(sender.getName());
                        createHologram(args[1], player.getWorld().getName(), player.getX(), player.getY(), player.getZ(), player.getYaw(), player.getPitch());
                        if (args.length > 2) {
                            associateTextPoolHologram(args[1], args[2]);
                        }
                        return true;
                    }
                    case "associatetext" -> {
                        if (!sender.isOp()) {
                            sender.sendMessage("§aa bit keen there, aint ya? get the owner to do /op (your name)");
                            return true;
                        }
                        if (args.length < 3) {
                            sender.sendMessage("§ausage: /hologram associatetext (hologram) (textpool)");

                            return true;
                        }
                        if (!hologramManager.hologramExists(args[1])) {
                            sender.sendMessage("§ano such hologram exists");
                            return true;
                        }
                        if (!keymap.entryExists("textPool", args[2])) {
                            sender.sendMessage("§ano such textPool exists");
                            return true;
                        }

                        associateTextPoolHologram(args[1], args[2]);

                        return true;
                    }
                    case "settext" -> {
                        if (!sender.isOp()) {
                            sender.sendMessage("§aa bit keen there, aint ya? get the owner to do /op (your name)");
                            return true;
                        }
                        if (args.length < 3) {
                            sender.sendMessage("§ausage: /hologram settext (textpoolname) (new text)");

                            return true;
                        }

                        setTextPoolEntry(args[1], args[2].replace("\\n,", "\n").replace("&", "§"));
                        return true;
                    }
                    case "remove" -> {
                        if (!sender.isOp()) {
                            sender.sendMessage("§aa bit keen there, aint ya? get the owner to do /op (your name)");
                            return true;
                        }
                        if (args.length < 2) {
                            sender.sendMessage("§ausage: /hologram remove (hologram name)");

                            return true;
                        }
                        if (!hologramManager.hologramExists(args[1])) {
                            sender.sendMessage("§ano such hologram exists");
                            return true;
                        }
                        hologramManager.removeHologram(args[1]);
                        keymap.removeValue("hologram", args[1]);

                        return true;
                    }
                    case "list" -> {
                        if (!sender.isOp()) {
                            sender.sendMessage("§aa bit keen there, aint ya? get the owner to do /op (your name)");
                            return true;
                        }
                        if (args.length < 2) {
                            sender.sendMessage("§ausage: /hologram list {holograms/textpools}");

                            return true;
                        }

                        if (args[1].equalsIgnoreCase("holograms")) {
                            sender.sendMessage("§a-=-= hologram list: =-=-");
                            for (Map.Entry<String, TextDisplay> s : hologramManager.getHolograms()) {
                                TextDisplay value = s.getValue();
                                sender.sendMessage("§a" + s.getKey() + ", world: " + value.getWorld().getName() + ", at: " + value.getX() + "," + value.getY() + "," + value.getZ() + ", currently using textPool: " + hologramManager.getTextPoolAssociation(s.getKey()));
                            }
                            sender.sendMessage("§a-=-=-=-=-=-=-=-=-");
                        } else {
                            sender.sendMessage("§a-=-= textpool list: =-=-");
                            for (String s : keymap.getValues("textPool").keySet()) {
                                String textValue = keymap.getValue("textPool", s);
                                sender.sendMessage("§a" + s + "='" + textValue.substring(0, Math.min(textValue.length() - 1, 10)) + "'..." + " ->");
                                String hologramList = "";
                                if (hologramManager.textPoolAssociationExists(s)) {
                                    for (String name : hologramManager.getAssociatedHolograms(s)) {
                                        hologramList = hologramList + "," + name;

                                    }

                                    sender.sendMessage("§a- holograms associated: " + hologramList);
                                }
                            }
                            sender.sendMessage("§a-=-=-=-=-=-=-=-=-");
                        }


                        return true;
                    }
                    default -> {
                        commandHelp(sender);
                    }
                }

            }
            default -> {
                sender.sendMessage("");
            }
        }

        //    if (checkUserPermission(sender.getName(), label, args) || sender.isOp()) {
        return true;
    }

    public void commandHelp(CommandSender sender) {
        sender.sendMessage("§ausage:");
        sender.sendMessage("§a/hologram set (name) or /hologram set (name) (textpoolname)");
        sender.sendMessage("§a/hologram list {holograms/textpools}");
        sender.sendMessage("§a/hologram remove (hologram name)");
        sender.sendMessage("§a/hologram settext (textpoolname) (new text)");
        sender.sendMessage("§a/hologram associatetext (hologram) (textpool)");
    }


    @Override
    public void onDisable() {


        System.out.println("stopping " + getPluginTitle());
        hologramManager.onDisable();

        keymap.saveData();


    }

}

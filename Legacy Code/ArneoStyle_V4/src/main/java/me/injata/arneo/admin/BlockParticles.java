package me.injata.arneo.admin;


import me.injata.arneo.Main;
import org.bukkit.*;
import org.bukkit.block.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.RayTraceResult;

import java.util.*;

public class BlockParticles implements Listener, CommandExecutor {

    private Main main;





    private HashMap<String,Color> stringToColor = new HashMap<>();

    private HashMap<String,ChatColor> colorToChat = new HashMap<>();

    private HashMap<String, String> blocks = new HashMap<>();

    private final int MAX_ITERATIONS = 99999999;


    public BlockParticles(Main main) {

        this.main = main;
        initialiseColors();
    }

    private void initialiseColors() {
        stringToColor.put("red", Color.RED);
        stringToColor.put("blue",Color.BLUE);
        stringToColor.put("green",Color.GREEN);
        stringToColor.put("black",Color.BLACK);
        stringToColor.put("orange", Color.ORANGE);
        stringToColor.put("Yellow",Color.YELLOW);
        stringToColor.put("purple", Color.PURPLE);
        stringToColor.put("lime",Color.LIME);
        stringToColor.put("teal", Color.TEAL);
        stringToColor.put("maroon", Color.MAROON);
        stringToColor.put("fuchsia", Color.FUCHSIA);
        stringToColor.put("olive",Color.OLIVE);
        stringToColor.put("gray", Color.GRAY);
        stringToColor.put("grey",Color.GRAY);
        stringToColor.put("white", Color.WHITE);
        stringToColor.put("navy",Color.NAVY);
        stringToColor.put("silver", Color.SILVER);
        stringToColor.put("aqua", Color.AQUA);

        //chatcolor equivalent

        colorToChat.put("red", ChatColor.RED);
        colorToChat.put("blue",ChatColor.BLUE);
        colorToChat.put("green",ChatColor.DARK_GREEN);
        colorToChat.put("black",ChatColor.BLACK);
        colorToChat.put("orange", ChatColor.GOLD);
        colorToChat.put("Yellow",ChatColor.YELLOW);
        colorToChat.put("purple", ChatColor.DARK_PURPLE);
        colorToChat.put("lime",ChatColor.GREEN);
        colorToChat.put("teal", ChatColor.DARK_AQUA);
        colorToChat.put("maroon", ChatColor.DARK_RED);
        colorToChat.put("fuchsia", ChatColor.LIGHT_PURPLE);
        colorToChat.put("olive",ChatColor.DARK_GREEN);
        colorToChat.put("gray", ChatColor.GRAY);
        colorToChat.put("grey",ChatColor.GRAY);
        colorToChat.put("white", ChatColor.WHITE);
        colorToChat.put("navy",ChatColor.DARK_BLUE);
        colorToChat.put("silver", ChatColor.GRAY);
        colorToChat.put("aqua", ChatColor.AQUA);
    }
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!label.equalsIgnoreCase("blockparticle")) {
            return false;
        }
        if (main.getRanks().getPlayerRank(Bukkit.getPlayer(sender.getName()).getUniqueId()).getAdminPower() < 2) {
            sender.sendMessage("§cMust be an admin to use.");
            return true;
        }

        if (!(args.length > 0)) {

            sender.sendMessage("§a/blockparticle shapes (list shape types)");
            sender.sendMessage("§a/blockparticle structures (list structure types)");
            sender.sendMessage("§a/blockparticle colors (list colors)");
            sender.sendMessage("§a/blockparticle List");
            sender.sendMessage("§a/blockparticle remove");
            sender.sendMessage("§a/blockparticle add:" +
                    "\n- split = for spaces, " +
                    "\n- split ! for sections");
            sender.sendMessage("§axoffset=yoffset=zoffset=time=color=size");
            sender.sendMessage("§a[rgb]1_255_0 for specific rgb color");
            sender.sendMessage("§a[shape]firework for specific particle type (instead of color)");
            sender.sendMessage("§a[structure]line_x_y_z for a line to go to xyz");
            sender.sendMessage("§a----------------------");
            sender.sendMessage("§a0=0=0=1=red=5");
            sender.sendMessage("§a0=0=0=1=[rgb]255_25_16=5!0.5=1=-0.1=[shape]FIREWORKS_SPARK=0");
            return true;
        }
        if (args[0].equalsIgnoreCase("list")) {
            String list = "§a";
            for (String s : blocks.keySet()) {
                list = list + "\n" + s + " " + playerNames2(s) + " " + getBlockAt(s, Bukkit.getPlayer(sender.getName()).getWorld()).getType();
            }
            sender.sendMessage(list);
            return true;
        }
        if (args[0].equalsIgnoreCase("shapes")) {
            sendParticleTypes(sender);
            return true;
        }
        if (args[0].equalsIgnoreCase("structures")) {
            sender.sendMessage("§a-linecircle_color_radius");
            sender.sendMessage("§a-fullcircle_color_radius");
            sender.sendMessage("§a-sphere_color_radius");
            sender.sendMessage("§a-hsphere_color_radius");
            sender.sendMessage("§a-line_color_x_y_z (xyz is the other end of the line)");
            sender.sendMessage("§a-firework_color_type(int)");
            return true;
        }
        if (args[0].equalsIgnoreCase("colors")) {
            sender.sendMessage("§a-[rgb]§cr_§ag_§bb §a values 0-255");
            sendColorTypes(sender);
            return true;
        }

        if (args[0].equalsIgnoreCase("info")) {


            Player p = Bukkit.getPlayer(sender.getName());
            RayTraceResult res = p.getWorld().rayTrace(p.getEyeLocation(), p.getEyeLocation().getDirection()
                    , 3D, FluidCollisionMode.ALWAYS, true, 1, entity -> !entity.equals((Entity) p));

            if (res == null) {
                sender.sendMessage("§cNo block hit");
                return true;
            }

            String key;
            Block block = res.getHitBlock();
            if (block != null) {
                key = getKey(res.getHitBlock().getLocation());
                sender.sendMessage("§a" + blocks.get(key));
            } else {
                sender.sendMessage("§cNo block hit");
                return true;
            }

            return true;
        }
        Player p = Bukkit.getPlayer(sender.getName());
        RayTraceResult res = p.getWorld().rayTrace(p.getEyeLocation(), p.getEyeLocation().getDirection()
                , 3D, FluidCollisionMode.ALWAYS, true, 1, entity -> !entity.equals((Entity) p));

        if (res == null) {
            sender.sendMessage("§cNo block hit");
            return true;
        }

        String key;
        Block block = res.getHitBlock();
        if (block != null) {
            key = Bukkit.getPlayer(sender.getName()).getWorld().getName()+"!"+ getKey(res.getHitBlock().getLocation());

        } else {
            sender.sendMessage("§cNo block hit");
            return true;
        }

        if (args.length > 1) {
            if (args[0].equalsIgnoreCase("add")) {
                String theCommand = args[1];

                commandAddLocation(key, theCommand, sender);


            }
        } else {
            if (args[0].equalsIgnoreCase("remove")) {
                blocks.remove(key);
                sender.sendMessage("§aBlock removed");
            }
        }


        return true;
    }




    private void commandAddLocation(String key, String command, CommandSender sender) {
        if (blocks.containsKey(key)) {
            sender.sendMessage("§cAlready has a command");
        } else {
            blocks.put(key, command);
        }
    }




    private String playerNames2(String key) {
        String[] normal = blocks.get(key).split("_");

        String names = "";
        for (String s : normal) {
            String connector = "";
            if (names.length() > 1) {
                connector = ", ";
            }
            names = names + connector + s;
        }
        return names;
    }


    private Block getBlockAt(String key, World world) {
        String[] fragments = key.split("!");
        int x = Integer.parseInt(fragments[1]);
        int y = Integer.parseInt(fragments[2]);
        int z = Integer.parseInt(fragments[3]);
        return world.getBlockAt(x, y, z);
    }

    private String getKey(Location location) {
        return location.getBlockX() + "!" + location.getBlockY() + "!" + location.getBlockZ();
    }


    public void save() {
        for (Map.Entry<String, String> entry : blocks.entrySet()) {

            main.getConfig().set("blockparticles." + entry.getKey(), entry.getValue());

        }


        main.saveConfig();
    }




    private Color getColor (String color) {
        color = color.toLowerCase(Locale.ROOT);
        switch(color) {
            case "red": return Color.RED;
            case "blue": return Color.BLUE;
            case "green": return Color.GREEN;
            case "black": return Color.BLACK;
            case "orange": return Color.ORANGE;
            case "Yellow": return Color.YELLOW;
            case "purple": return Color.PURPLE;
            case "lime": return Color.LIME;
            case "teal": return Color.TEAL;
            case "maroon": return Color.MAROON;
            case "fuchsia": return Color.FUCHSIA;
            case "olive": return Color.OLIVE;
            case "gray":
            case "grey":
                return Color.GRAY;
            case "white": return Color.WHITE;
            case "navy": return Color.NAVY;
            case "silver": return Color.SILVER;
            default: return Color.AQUA;
        }
    }

    private Particle getParticleType(String type) {
        return Particle.valueOf(type);


    }
    private void sendColorTypes(CommandSender player) {


        for (String s : stringToColor.keySet()) {
            player.sendMessage(colorToChat.get(s) + "-" + s);
        }

    }
    private void sendParticleTypes(CommandSender player) {
        Particle[] types = Particle.values();
        for (int i = 0; i < types.length; i++) {
            player.sendMessage("§a-" + types[i].toString());
        }

    }


    public void restore() {
        if (main.getConfig().contains("blockparticles")) {
            main.getConfig().getConfigurationSection("blockparticles").getKeys(false).forEach(key -> {
                @SuppressWarnings("unckeced")
                String thing = main.getConfig().get("blockparticles." + key).toString();
                blocks.put(key, thing);
            });
            main.getConfig().set("blockparticles", null);
        }

        new BukkitRunnable() {




            int iterations = 0;
            @Override
            public void run() {
                for (String s : blocks.keySet()) {
                    int x = Integer.parseInt(s.split("!")[1]);
                    int y = Integer.parseInt(s.split("!")[2]);
                    int z = Integer.parseInt(s.split("!")[3]);


                    String[] particles = blocks.get(s).split("!");//

                   // System.out.println(blocks.get(s));
                    for (int i = 0; i < particles.length; i++) {

                        String[] info = particles[i].split("=");
                        double xoff = Double.parseDouble(info[0]);
                        double yoff = Double.parseDouble(info[1]);
                        double zoff = Double.parseDouble(info[2]);

                        double time = Double.parseDouble(info[3]);
                        String color = info[4];
                        Color rgbColor = null;
                        Particle type = null;
                        boolean differentType = false;
                        String structure = "";
                        boolean isStructure = false;
                        boolean isNormal = true;
                        String[] structureElements = new String[5];

                        if (color.contains("[rgb]")) {
                            color = color.replace("[rgb]", "");
                            String[] colors = color.split("_");
                            rgbColor = Color.fromRGB(Integer.parseInt(colors[0]), Integer.parseInt(colors[1]), Integer.parseInt(colors[2]));
                        }else if (color.contains("[shape]")) {
                            color = color.replace("[shape]", "");
                            rgbColor = null;
                            differentType = true;
                            isNormal = false;
                            type = getParticleType(color);
                        } else if (color.contains("[structure]")) {
                            color = color.replace("[structure]", "");
                            structureElements = color.split("_");
                            structure = structureElements[0];
                            isStructure = true;

                            isNormal = false;
                        } else {
                            rgbColor = getColor(color);
                        }

                        int size = Integer.parseInt(info[5]);

                        if (iterations % (int)(time*10) == 0) {
                            Location location = Bukkit.getWorld(s.split("!")[0]).getBlockAt(x, y, z).getLocation().add(0.5 + xoff, 0.5 + yoff, 0.5 + zoff);
                            if (isNormal) {
                                main.spawnParticle(location, rgbColor, size);
                            } else if (differentType) {

                                main.spawnParticle(location, type);
                            } else if (isStructure) {
                                Color newColor;
                                float radius;

                                switch (structure) {
                                    case "linecircle":
                                        newColor = getColor(structureElements[1]);
                                        radius = Float.parseFloat(structureElements[2]);
                                        main.spawnLineCircle(location, radius, 0, size, newColor);
                                        break;
                                    case "fullcircle":
                                        newColor = getColor(structureElements[1]);
                                        radius = Float.parseFloat(structureElements[2]);
                                        main.spawnFullCircle(location, radius, 0, size, newColor);
                                        break;

                                    case "sphere":
                                        newColor = getColor(structureElements[1]);
                                        radius = Float.parseFloat(structureElements[2]);
                                        main.particleSphere(location, radius, 0, size, newColor);

                                        break;
                                    case "hsphere":
                                        newColor = getColor(structureElements[1]);
                                        radius = Float.parseFloat(structureElements[2]);
                                        main.particleHSphere(location, radius, 0, size, newColor);
                                        break;
                                    case "line":

                                        newColor = getColor(structureElements[1]);
                                        float secondLocX = Float.parseFloat(structureElements[2]);
                                        float secondLocY = Float.parseFloat(structureElements[3]);
                                        float secondLocZ = Float.parseFloat(structureElements[4]);
                                        Location location2 = location.getWorld().getBlockAt((int)secondLocX, (int)secondLocY,(int)secondLocZ).getLocation().add(secondLocX-(int)secondLocX, secondLocY-(int)secondLocY,secondLocZ-(int)secondLocZ);
                                        double rightTriangle = location.distance(location2);
                                        double factor = 1 / rightTriangle;


                                        for (int j = 0; j < rightTriangle; j++) {

                                            double cx = location2.getX() - location.getX();
                                            double cy = location2.getY() - location.getY();
                                            double cz = location2.getZ() - location.getZ();
                                            main.spawnParticle(location.clone().add(cx * (j * factor),cy * (j * factor),cz * (j * factor)),newColor, size);

                                        }
                                        break;
                                    case "firework":
                                        newColor = getColor(structureElements[1]);
                                        radius = Integer.parseInt(structureElements[2]);
                                        FireworkEffect.Type fireworktype;
                                        if (radius == 1) {
                                            fireworktype = FireworkEffect.Type.BURST;
                                        } else if (radius == 2) {
                                            fireworktype = FireworkEffect.Type.BALL;
                                        }else if (radius == 3) {
                                            fireworktype = FireworkEffect.Type.BALL_LARGE;
                                        }else if (radius == 4) {
                                            fireworktype = FireworkEffect.Type.STAR;
                                        }else  {
                                            fireworktype = FireworkEffect.Type.CREEPER;
                                        }
                                        main.launchFirework(location.getWorld(), location, size, fireworktype, true, newColor);
                                        break;
                                    default:
                                        break;
                                }

                            }
                        }
                    }
                }
                iterations++;
                if (iterations > MAX_ITERATIONS) {

                    iterations = 0;
                }

            }

        }.runTaskTimer(main, 0, 2);
    }

}

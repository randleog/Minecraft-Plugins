package me.injata.arneo;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.block.Block;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.TextDisplay;
import org.bukkit.event.Listener;

import java.util.ArrayList;
import java.util.HashMap;

public class Holograms implements Listener {

    private Main main;
    private HashMap<String, TextDisplay> holograms = new HashMap<>();

    public Holograms(Main main) {
        this.main = main;

    }

    public void createHologram(String name, String world, double x, double y,
                                double z, float rotation1, float rotation2) {
        double offsetX = x - (int) x;
        double offsetY = y - (int) y;
        double offsetZ = z - (int) z;
        Block headBlock = Bukkit.getWorld(world).getBlockAt((int) x, (int) y, (int) z);
        org.bukkit.entity.TextDisplay display = (org.bukkit.entity.TextDisplay) Bukkit.getWorld(world).spawnEntity(headBlock.getLocation().add(offsetX, offsetY, offsetZ), EntityType.TEXT_DISPLAY);
        display.setRotation(rotation1, rotation2);
        display.setBrightness(new Display.Brightness(15, 15));
        display.setShadowed(true);
        display.setBackgroundColor(Color.fromARGB(0));


        display.text(Component.text("§a-"));

        holograms.put(name, display);
    }

    public boolean hologramExists(String name) {
        return holograms.containsKey(name);
    }

    public void setHologramText(String name, String text) {
        if (!holograms.containsKey(name)) {
            return;

        }

        holograms.get(name).text(Component.text(text));
    }



    public void onDisable() {
        for (String string : holograms.keySet()) {
            holograms.get(string).remove();
        }
    }

    public void saveData() {


    }


    public void restoreData() {



    }

}

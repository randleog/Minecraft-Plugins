package me.injata.holograms;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.block.Block;
import org.bukkit.entity.Display;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.TextDisplay;
import org.bukkit.event.Listener;

import java.util.*;

public class Holograms implements Listener {

    private Main main;
    private HashMap<String, TextDisplay> holograms = new HashMap<>();

    private HashMap<String, String> textPoolAssosiationsHologram = new HashMap<>();
    private HashMap<String, LinkedList<String>> textPoolAssosiationsTextPool = new HashMap<>();

    public Holograms(Main main) {
        this.main = main;

    }

    public Set<Map.Entry<String, TextDisplay>> getHolograms() {
        return holograms.entrySet();
    }

    public boolean textPoolAssociationExists(String textPool) {
        return textPoolAssosiationsTextPool.containsKey(textPool);
    }

    public void associateTextPool(String hologram, String key) {

        if (!textPoolAssosiationsTextPool.containsKey(key)) {

            textPoolAssosiationsTextPool.put(key, new LinkedList<>());
        }
        if (textPoolAssosiationsHologram.containsKey(hologram)) {
            textPoolAssosiationsTextPool.get(textPoolAssosiationsHologram.get(hologram)).remove(hologram);
        }


        textPoolAssosiationsHologram.put(hologram, key);
        if (!textPoolAssosiationsTextPool.get(key).contains(hologram)) {
            textPoolAssosiationsTextPool.get(key).add(hologram);
        }


        setHologramText(hologram,main.getTextPoolValue(key));
    }

    public String getTextPoolAssociation(String hologram) {
        return textPoolAssosiationsHologram.get(hologram);
    }

    public boolean isHologramAssociatedTextPool(String hologram, String key) {
        return textPoolAssosiationsHologram.get(hologram).equals(key);
    }

    public LinkedList<String> getAssociatedHolograms(String key) {
        return textPoolAssosiationsTextPool.get(key);
    }

    public void createHologram(String name, String world, double x, double y,
                               double z, float rotation1, float rotation2) {
        double offsetX = x - (int) x;
        double offsetY = y - (int) y;
        double offsetZ = z - (int) z;
        Block headBlock = Bukkit.getWorld(world).getBlockAt((int) x, (int) y, (int) z);
        org.bukkit.entity.TextDisplay display;


        if (hologramExists(name)) {
            display = holograms.get(name);
        } else {
            display = (org.bukkit.entity.TextDisplay) Bukkit.getWorld(world).spawnEntity(headBlock.getLocation().add(offsetX, offsetY, offsetZ), EntityType.TEXT_DISPLAY);;
        }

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
        StringBuilder fullText = new StringBuilder();
        String[] lines = text.split("<n>");
        for (String s : lines) {
            fullText.append("\n").append(s);
        }

        holograms.get(name).text(Component.text(fullText.toString()));
    }

    public void removeHologram (String name) {
        if (!hologramExists(name)) {
            return;
        }
        holograms.get(name).remove();

        holograms.remove(name);
        if (!textPoolAssosiationsHologram.containsKey(name)) {
            return;
        }
        textPoolAssosiationsTextPool.get(textPoolAssosiationsHologram.get(name)).remove(name);
        textPoolAssosiationsHologram.remove(name);

    }


    public void onDisable() {
        String removeHologramList="";
        for (Map.Entry<String, TextDisplay> string : holograms.entrySet()) {
            removeHologramList = removeHologramList +"," +string.getValue().getUniqueId().toString();

        }
        if (!removeHologramList.isEmpty()) {
            removeHologramList = removeHologramList.substring(1);
        }

        main.setKillHologramList(removeHologramList);
    }

    public void saveData() {


    }


    public void restoreData() {


    }

}

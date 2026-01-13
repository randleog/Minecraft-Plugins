package me.injata.arneo;

import me.injata.arneo.itemstuff.CustomItems;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Firework;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class EasterEggs implements Listener {

    public static final int total = 14;

    private Main main;

    private HashMap<UUID, EasterEggProfile> easterEggs;

    public EasterEggs(Main main) {

        this.main = main;
        easterEggs = new HashMap<>();


    }

    @EventHandler
    public void playerInteract(PlayerInteractEvent e) {
        if (e.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        if (e.getHand() == EquipmentSlot.OFF_HAND) {
            return;
        }

        Block block = e.getClickedBlock();

        if (block.getType() == Material.PLAYER_HEAD) {

            if (((SkullMeta) ((ItemStack) (block.getDrops().toArray()[0])).getItemMeta()).getOwner() == null) {
                return;
            }
            if (!((SkullMeta) ((ItemStack) (block.getDrops().toArray()[0])).getItemMeta()).getOwner().equalsIgnoreCase("dmanrules")) {
                return;

            }

            if (!(easterEggs.containsKey(e.getPlayer().getUniqueId()))) {
                easterEggs.put(e.getPlayer().getUniqueId(), new EasterEggProfile(e.getPlayer().getUniqueId()));
            }

            if (easterEggs.get(e.getPlayer().getUniqueId()).hasCollected(block.getLocation().getBlockX() + "," + block.getLocation().getBlockY() + "," + block.getLocation().getBlockZ())) {
                e.getPlayer().sendMessage("§dAlready collected! " + easterEggs.get(e.getPlayer().getUniqueId()).getTotal() + "/" + total);
                e.getPlayer().playSound(e.getPlayer().getLocation(), Sound.ENTITY_VILLAGER_NO, 30, 1);

            } else {
                e.getPlayer().playSound(e.getPlayer().getLocation(), Sound.BLOCK_NOTE_BLOCK_CHIME, 30, 1);
                easterEggs.get(e.getPlayer().getUniqueId()).collect(block.getLocation().getBlockX() + "," + block.getLocation().getBlockY() + "," + block.getLocation().getBlockZ());
                e.getPlayer().sendMessage("§dCollected! total: " + easterEggs.get(e.getPlayer().getUniqueId()).getTotal() + "/" + total);
                main.givePlayerXp(e.getPlayer(), 1);
                if (easterEggs.get(e.getPlayer().getUniqueId()).getTotal() == total) {
                    e.getPlayer().sendMessage("§d+Legendary cosmetic");
                    e.getPlayer().getInventory().addItem(CustomItems.getRandomItemFromTable(CustomItems.ItemTable.legendaryCosmetics).getItem());
                } else {
                    if (Math.random() > 0.8) {
                        if (Math.random() > 0.66) {
                            e.getPlayer().sendMessage("§d+Rare cosmetic");
                            e.getPlayer().getInventory().addItem(CustomItems.getRandomItemFromTable(CustomItems.ItemTable.rareCosmetics).getItem());
                        } else {
                            e.getPlayer().sendMessage("§d+Common cosmetic");
                            e.getPlayer().getInventory().addItem(CustomItems.getRandomItemFromTable(CustomItems.ItemTable.commonCosmetics).getItem());
                        }
                    }
                }


                Firework firework = e.getPlayer().getWorld().spawn(e.getPlayer().getLocation(), Firework.class);
                FireworkMeta meta = firework.getFireworkMeta();
                meta.addEffects(FireworkEffect.builder().withColor(Color.BLUE).withColor(Color.AQUA).with(FireworkEffect.Type.BALL_LARGE).withFlicker().build());
                meta.setPower(1);
                firework.setFireworkMeta(meta);
            }


        }

    }


    public void save() {


        for (Map.Entry<UUID, EasterEggProfile> entry : easterEggs.entrySet()) {
            main.getConfig().set("easterEggs." + entry.getKey(), entry.getValue().toString());
        }
        main.saveConfig();

    }

    public void restore() {
        if (main.getConfig().contains("easterEggs")) {

            main.getConfig().getConfigurationSection("easterEggs").getKeys(false).forEach(key -> {
                String[] data = main.getConfig().get("easterEggs." + key).toString().split(":");

                EasterEggProfile easterEggProfile = new EasterEggProfile(UUID.fromString(key));
                for (int i = 0; i < data.length; i++) {
                    if (data[i].length() > 1) {
                        easterEggProfile.collect(data[i]);
                    }
                }

                easterEggs.put(UUID.fromString(key), easterEggProfile);
            });
        }


        main.getConfig().set("easterEggs", null);

    }

}

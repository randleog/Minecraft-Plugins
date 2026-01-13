package me.injata.arneo;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.codehaus.plexus.interpolation.SingleResponseValueSource;

public class GeneralGUI implements Listener {

    private Main main;

    public GeneralGUI(Main main) {
        this.main = main;
    }

    @EventHandler
    public void xp(InventoryClickEvent e) {
        if (e.getWhoClicked().getGameMode() == GameMode.CREATIVE) {
            return;
        }
        if (e.getCurrentItem() == null) {
            return;

        }
        if (e.getCurrentItem().getItemMeta() == null) {
            return;
        }

        if (e.getClickedInventory() == null) {
            return;
        }

        if (e.getCurrentItem().getItemMeta().getDisplayName().equals(main.getCustomItems().getCustomItem("xploot1").getItemMeta().getDisplayName())) {
            int amount = e.getCurrentItem().getAmount();

            for (int i = 0; i < amount; i++) {
                main.givePlayerXp(Bukkit.getPlayer(e.getWhoClicked().getName()), 0.1);
            }
            e.getClickedInventory().setItem(e.getSlot(), new ItemStack(Material.AIR));


            e.setCancelled(true);
        } else if (e.getCurrentItem().getItemMeta().getDisplayName().equals(main.getCustomItems().getCustomItem("xploot2").getItemMeta().getDisplayName())) {
            int amount = e.getCurrentItem().getAmount();

            for (int i = 0; i < amount; i++) {
                main.givePlayerXp(Bukkit.getPlayer(e.getWhoClicked().getName()), 1);
            }
            e.setCancelled(true);
            e.getClickedInventory().setItem(e.getSlot(), new ItemStack(Material.AIR));

        } else if (e.getCurrentItem().getItemMeta().getDisplayName().equals(main.getCustomItems().getCustomItem("xploot3").getItemMeta().getDisplayName())) {
            int amount = e.getCurrentItem().getAmount();

            for (int i = 0; i < amount; i++) {
                main.givePlayerXp(Bukkit.getPlayer(e.getWhoClicked().getName()), 3);
            }

            e.getClickedInventory().setItem(e.getSlot(), new ItemStack(Material.AIR));

            e.setCancelled(true);

        } else if (e.getCurrentItem().getItemMeta().getDisplayName().equals(main.getCustomItems().getCustomItem("stackofgold").getItemMeta().getDisplayName())) {

            int amount = e.getCurrentItem().getAmount();
            int randomamount = 0;
            for (int i = 0; i < amount; i++) {
                randomamount += (int)(Math.random() * 4) + 2;
            }

            while (randomamount > 64) {
                ItemStack stack = main.getCustomItems().getCustomItem("goldbar");
                stack.setAmount(64);
                main.getCustomItems().givePlayerItem(Bukkit.getPlayer(e.getWhoClicked().getUniqueId()), stack);
                randomamount = randomamount-64;
            }

            ItemStack goldbar = main.getCustomItems().getCustomItem("goldbar");
            goldbar.setAmount(randomamount);

            e.getClickedInventory().setItem(e.getSlot(), goldbar);


            e.setCancelled(true);

        }


    }

    @EventHandler
    public void cancelGlass(InventoryClickEvent e) {
        if (e.getWhoClicked().getGameMode() == GameMode.CREATIVE) {
            return;
        }
        if (e.getCurrentItem() == null) {
            return;

        }
        if (e.getCurrentItem().getType() == Material.GRAY_STAINED_GLASS_PANE) {
            e.setCancelled(true);

        }
        if (e.getCurrentItem().getType() == Material.BARRIER) {
            e.setCancelled(true);

        }

    }


    @EventHandler
    public void clickEvent(InventoryClickEvent e) {


        if (e.getCurrentItem() == null) {
            return;
        }
        if (e.getCurrentItem().getItemMeta() != null) {
            if (e.getCurrentItem().getItemMeta().getDisplayName() != null) {


                if (e.getCurrentItem().getItemMeta().getDisplayName().equals("X")) {
                    if (!(e.getWhoClicked().getGameMode().equals(GameMode.CREATIVE))) {
                        e.setCancelled(true);
                        // e.setCurrentItem(null);

                    }
                }

            }
        }
    }
}

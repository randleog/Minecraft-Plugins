package me.injata.arneo.parkour;

import me.injata.arneo.Main;
import me.injata.arneo.itemstuff.CustomItems;
import me.injata.arneo.timerewards.TimedReward;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.*;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;

public class ClickEvent implements Listener {
    private ConsoleCommandSender console;
    private TimedReward timedReward;
    private Main main;

    public ClickEvent(Main main) {
        this.timedReward = new TimedReward(main);
        console = Bukkit.getServer().getConsoleSender();
        this.main = main;
    }


    private ItemStack[] getRewardPool(int money, double moneyChance, double commonChance, double rareChance, double legendaryChance) {

        ItemStack[] contents = new ItemStack[9];

        for (int i = 0; i < 9; i++) {
            ItemStack current = getRandomReward(money, moneyChance, commonChance, rareChance, legendaryChance);
            contents[i] = current;
        }

        return contents;


    }

    private ItemStack getRandomReward(int money, double moneyChance, double commonChance, double rareChance, double legendaryChance) {
        ItemStack randomReward = new ItemStack(Material.FISHING_ROD);


        double total = 1;
        double random = Math.random();


        if (random < moneyChance) {
            randomReward = new ItemStack(Material.GOLD_NUGGET);
            ItemMeta meta = randomReward.getItemMeta();
            meta.setDisplayName("§i§6" + "$" + money);
            randomReward.setItemMeta(meta);
        } else {
            randomReward = main.getCustomItems().getRandomParkourItem(commonChance, rareChance, legendaryChance);

        }

        ItemMeta meta = randomReward.getItemMeta();
        meta.setDisplayName(ChatColor.RESET + "|" + meta.getDisplayName() + ChatColor.RESET + "|");
        randomReward.setItemMeta(meta);
        return randomReward;


    }


    private ItemStack getDisplayItem(CustomItems.ItemTable itemTable) {

        ItemStack item = CustomItems.getRandomItemFromTable(itemTable).getItem();

        return item;


    }

    /* old reward

                    new BukkitRunnable() {
                        double delay = 0;
                        int ticks = 0;
                        boolean done = false;
                        int itemIndex = 0;

                        public void run() {

                            if (done) {
                                return;
                            }
                            ticks++;
                            delay += 1.0 / (20 * 3);
                            if (ticks > delay * 10) {
                                ticks = 0;


                                for (int i = 9; i < 18; i++) {
                                    e.getClickedInventory().setItem(i, contents[(i + itemIndex) % contents.length]);


                                }
                                itemIndex++;

                                if (delay >= 0.5) {
                                    done = true;
                                    new BukkitRunnable() {
                                        public void run() {
                                            ItemStack item = e.getClickedInventory().getItem(13);
                                            if (item.getItemMeta().getDisplayName().contains("$")) {
                                                main.givePlayerMoney(e.getWhoClicked().getName(), Float.parseFloat(item.getItemMeta().getDisplayName().replace("$", "").replace("6", "")));

                                            } else {


                                                ItemMeta meta = item.getItemMeta();
                                                meta.setDisplayName(meta.getDisplayName().replace("|", "").replace(ChatColor.RESET.toString(), ""));
                                                item.setItemMeta(meta);

                                                e.getWhoClicked().getInventory().addItem(item);
                                                e.getWhoClicked().closeInventory();
                                            }
                                            cancel();
                                        }

                                    }.runTaskLater(Main.getPlugin(Main.class), 50);
                                }
                            }
                        }

                    }.runTaskTimer(main, 0, 1);
     */

    @EventHandler
    public void clickEvent(InventoryClickEvent e) {

        if (e.getClickedInventory() == null) {
            return;
        }


        if (e.getCurrentItem() == null) {
            return;
        }


        if (!e.getView().getTitle().equalsIgnoreCase("Medal Options")) {
            return;
        }
        e.setCancelled(true);
        switch (e.getCurrentItem().getType()) {
            case DIAMOND:
                if ((e.getWhoClicked().getItemInHand().getItemMeta().getLore() == null)) {
                    return;
                }
                if (!(e.getWhoClicked().getItemInHand().getItemMeta().getLore().size() > 0)) {
                    return;
                }
                if (!e.getWhoClicked().getItemInHand().getItemMeta().getLore().contains("Claimed")) {

                    ItemMeta newMeta = e.getWhoClicked().getItemInHand().getItemMeta();
                    List<String> lore = newMeta.getLore();
                    lore.add("Claimed");
                    newMeta.setLore(lore);

                    e.getWhoClicked().getItemInHand().setItemMeta(newMeta);

                   // ItemStack[] contents = getRewardPool(15, 0.2, 0.5, 0.8, 1);
                    e.getClickedInventory().setItem(4, new ItemStack(Material.GRAY_STAINED_GLASS_PANE));
                    e.getClickedInventory().setItem(22, new ItemStack(Material.GRAY_STAINED_GLASS_PANE));

                    //old reward went here
                    Bukkit.dispatchCommand(main.getConsole(),"lootchest " + e.getWhoClicked().getName() + " parkour3");

                }

                break;
            case IRON_INGOT:
                if ((e.getWhoClicked().getItemInHand().getItemMeta().getLore() == null)) {
                    return;
                }
                if (!(e.getWhoClicked().getItemInHand().getItemMeta().getLore().size() > 0)) {
                    return;
                }
                if (!e.getWhoClicked().getItemInHand().getItemMeta().getLore().contains("Claimed")) {

                    ItemMeta newMeta = e.getWhoClicked().getItemInHand().getItemMeta();
                    List<String> lore = newMeta.getLore();
                    lore.add("Claimed");
                    newMeta.setLore(lore);

                    e.getWhoClicked().getItemInHand().setItemMeta(newMeta);

                   // ItemStack[] contents = getRewardPool(15, 0.4, 0.7, 0.9, 1);
                    e.getClickedInventory().setItem(4, new ItemStack(Material.GRAY_STAINED_GLASS_PANE));
                    e.getClickedInventory().setItem(22, new ItemStack(Material.GRAY_STAINED_GLASS_PANE));


                    //old reward went here
                    Bukkit.dispatchCommand(main.getConsole(),"lootchest " + e.getWhoClicked().getName() + " parkour2");


                }

                break;
            case BRICK:
                if ((e.getWhoClicked().getItemInHand().getItemMeta().getLore() == null)) {
                    return;
                }
                if (!(e.getWhoClicked().getItemInHand().getItemMeta().getLore().size() > 0)) {
                    return;
                }
                if (!e.getWhoClicked().getItemInHand().getItemMeta().getLore().contains("Claimed")) {

                    ItemMeta newMeta = e.getWhoClicked().getItemInHand().getItemMeta();
                    List<String> lore = newMeta.getLore();
                    lore.add("Claimed");
                    newMeta.setLore(lore);

                    e.getWhoClicked().getItemInHand().setItemMeta(newMeta);

                //    ItemStack[] contents = getRewardPool(15, 0.6, 0.8, 1, 1);
                    e.getClickedInventory().setItem(4, new ItemStack(Material.GRAY_STAINED_GLASS_PANE));
                    e.getClickedInventory().setItem(22, new ItemStack(Material.GRAY_STAINED_GLASS_PANE));

                    //old reward went here
                    Bukkit.dispatchCommand(main.getConsole(),"lootchest " + e.getWhoClicked().getName() + " parkour1");


                }

                break;
            case SPRUCE_SIGN:
                if (timedReward.giveReward(e.getWhoClicked().getUniqueId(), "showOff", 600)) {




                    TextComponent message = new TextComponent("§bHover to see " + main.getCosmetics().getPlayerNameColor(Bukkit.getPlayer(e.getWhoClicked().getName()))
                            + Bukkit.getPlayer(e.getWhoClicked().getName()).getDisplayName().replace("~","") + "§b's Medal");

                    ItemStack trophy = Bukkit.getPlayer(e.getWhoClicked().getName()).getInventory().getItemInMainHand();
                    message.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder(main.getItemText(trophy)).create()));
                    Bukkit.broadcast(message);
                }

                break;
            case CHEST:
                Bukkit.dispatchCommand(e.getWhoClicked(), "trophy");

                break;
        }


    }


}



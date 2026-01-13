package me.injata.arneo.npcstuff;

import me.injata.arneo.Main;
import me.injata.arneo.itemstuff.CustomItems;
import me.injata.arneo.timerewards.TimedReward;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;


//check the lore line 2 for the price in a gui. save the block location of npcs players click to activate shops
public class NPCShop implements Listener, CommandExecutor {

    private Main main;
    private HashMap<String, NPCMessages> npcMessages;

    private TimedReward timedReward;




    public NPCShop(Main main) {
        this.main = main;
        npcMessages = new HashMap<>();
        timedReward = new TimedReward(main);


    }

    @EventHandler
    public void playerJoin(PlayerJoinEvent e) {
        if (!playerExists(e.getPlayer().getUniqueId())) {
            reset(e.getPlayer().getUniqueId());

        }
    }

    public ItemStack[] getBlankInventory(int size) {
        if (size%9!=0) {
            size = size+(9-size&9);
        }
        ItemStack[] contents = new ItemStack[size];

        for (int i = 0; i < size; i++) {
            contents[i]=main.getCustomItems().getCustomItem("background");
        }


        return contents;
    }



    @EventHandler
    public void shopclick(PlayerInteractEntityEvent e) {

        if (!(e.getRightClicked() instanceof Villager)) {
            return;
        }
        if (e.getHand() == EquipmentSlot.OFF_HAND)  {
            e.setCancelled(true);
            return;
        }

        e.setCancelled(true);
        if (e.getRightClicked().getCustomName() == null) {
            return;
        }
        if (!main.testGUIClick(e.getPlayer().getUniqueId())) {
            e.setCancelled(true);
            return;
        }


        if (e.getRightClicked().getCustomName().contains("Merchant")) {
            ItemStack[] contents = main.getCustomContents().getContents(e.getRightClicked().getCustomName());
            Inventory shop = Bukkit.createInventory(null, contents.length, e.getRightClicked().getCustomName());
            shop.setContents(contents);
            e.getPlayer().openInventory(shop);
        } else if (e.getRightClicked().getCustomName().contains("Bank")) {
            ItemStack[] contents = main.getCustomContents().getContents(e.getRightClicked().getCustomName());
            Inventory shop = Bukkit.createInventory(null, contents.length, e.getRightClicked().getCustomName());
            shop.setContents(contents);
            e.getPlayer().openInventory(shop);
        } else if (e.getRightClicked().getCustomName().contains("Blacksmith")) {

            main.getBlacksmith().openBlackSmith(e.getPlayer());

        } else if (main.getCustomContents().nameExists(e.getRightClicked().getCustomName())) {
            ItemStack[] contents = main.getCustomContents().getContents(e.getRightClicked().getCustomName());
            Inventory shop = Bukkit.createInventory(null, contents.length, e.getRightClicked().getCustomName());
            shop.setContents(contents);
            e.getPlayer().openInventory(shop);
        } else if (npcMessages.containsKey(e.getRightClicked().getCustomName())) {

            String[] output = npcMessages.get(e.getRightClicked().getCustomName()).getMessage(e.getPlayer().getUniqueId());
            System.out.println(output);
            String message = output[0];
            String reward = output[1];
            String chapter = output[2];
            String itemRequirement = output[3];
            String levelRequirement = output[4];

            if (!levelRequirement.equals("")) {
                if (e.getPlayer().getLevel() < Integer.parseInt(levelRequirement)) {
                    e.getPlayer().sendMessage(e.getRightClicked().getCustomName() + ": you must be at least level " + levelRequirement + " to talk to me");
                    return;
                }
            }

            if (!itemRequirement.equals("")) {
                if (questItem(e.getPlayer(), itemRequirement.split("_")[0], Integer.parseInt(itemRequirement.split("_")[1]))) {

                } else {
                    e.getPlayer().sendMessage("you need to get me " + itemRequirement.split("_")[1] + " " + itemRequirement.split("_")[0]);
                    return;
                }
            }
            if (!reward.equals("")) {
                String[] items = reward.split("_")[0].split("¬");
                String xp = reward.split("_")[1];
                for (int i = 0; i < items.length; i++) {
                    String item = items[i];
                    if (!item.equals("")) {
                        int amount = Integer.parseInt(item.split("%")[1]);
                        ItemStack giveItem = main.getCustomItems().getCustomItemFromDisplay(item.split("%")[0]);
                        giveItem.setAmount(amount);
                        e.getPlayer().getInventory().addItem(giveItem);
                    }

                }
                if (!xp.equals("")) {
                    double level = Double.parseDouble(xp);
                    if (level > 0) {
                        main.givePlayerXp(e.getPlayer(), Double.parseDouble(xp));
                    }

                }
            }

            if (!chapter.equals("")) {
                String[] chapters = chapter.split("%");
                for (String s : chapters) {
                    String npc = s.split("_")[0];
                    int chapNum = Integer.parseInt(s.split("_")[1]);
                    npcMessages.get(npc).setChapter(e.getPlayer().getUniqueId(), chapNum);
                }
            }

            e.getPlayer().sendMessage(e.getRightClicked().getCustomName() + ": " + message);
            npcMessages.get(e.getRightClicked().getCustomName()).advanceMessage(e.getPlayer().getUniqueId());
        }

    }


    @EventHandler
    public void cancelHit(EntityDamageByEntityEvent e) {
        if (!(e.getDamager() instanceof Player)) {
            return;
        }

        if (!(e.getEntity() instanceof Villager)) {
            return;

        }
        if (e.getEntity().getCustomName() == null) {
            return;
        }
        if (!e.getEntity().getCustomName().contains("Enemy")) {
            e.setCancelled(true);
        }

    }

    public boolean questItem(Player player, String name, int amount) {
        int total = 0;
        ItemStack taken = null;

        for (int i = 0; i < player.getInventory().getContents().length; i++) {
            ItemStack item = player.getInventory().getContents()[i];

            if (item != null) {

                if (main.getCustomItems().checkItemName(name, item)) {
                    taken = item.clone();
                    if (total + item.getAmount() >= amount) {
                        int newAmount = item.getAmount() - (amount - total);
                        if (newAmount <= 0) {
                            player.getInventory().setItem(i, new ItemStack(Material.AIR));
                        } else {
                            item.setAmount(newAmount);
                        }
                        return true;
                    }
                    total += item.getAmount();
                    player.getInventory().setItem(i, new ItemStack(Material.AIR));
                }


            }

        }

        if (total > 0) {
            taken.setAmount(total);

            player.getInventory().addItem(taken);
        }
        return false;
    }


    public int sellItem(InventoryClickEvent e, String name, int amount, int cost, HumanEntity player) {
        int total = 0;

        for (int i = 0; i < player.getInventory().getContents().length; i++) {
            ItemStack item = player.getInventory().getContents()[i];


            if (item != null) {

                if (main.getCustomItems().checkItemName(name, item)) {

                    if (item.getDurability() == e.getCurrentItem().getDurability()) {
                        total += item.getAmount();
                        player.getInventory().setItem(i, new ItemStack(Material.AIR));
                    }

                }


            }

        }
        if (total >= amount) {
            main.givePlayerMoney(player.getName(), cost);
            player.sendMessage("§6sold item");
            total = total - amount;
        } else {
            player.sendMessage("§cyou dont have that item (" + total + "/" + amount + ")");

        }
        //  ItemStack item = main.getCustomItems().getCustomItemFromDisplay(e.getCurrentItem().getItemMeta().getDisplayName());

        while (total >= 64) {
            ItemStack item = main.getCustomItems().getCustomItemFromDisplay(e.getCurrentItem().getItemMeta().getDisplayName());
            item.setAmount(64);
            player.getInventory().addItem(item);
            total -= 64;
        }
        if (total > 0) {
            ItemStack item = main.getCustomItems().getCustomItemFromDisplay(e.getCurrentItem().getItemMeta().getDisplayName());
            item.setAmount(total);
            player.getInventory().addItem(item);
            total = 0;
        }


        return (total);
    }


    public void sellItem(InventoryClickEvent e, List<String> lore) {


        int price = Integer.parseInt(lore.get(1).replace("$", "").replace("§6", "").replace("+", ""));
        sellItem(e, e.getCurrentItem().getItemMeta().getDisplayName(), e.getCurrentItem().getAmount(), price, e.getWhoClicked());


    }

    public void buyItem(InventoryClickEvent e, List<String> lore, int amount) {

        if (lore.get(lore.size()-1).contains("§5§lLevel Req: ")) {
            int level = Integer.parseInt(lore.get(lore.size() - 1).replace("§5§lLevel Req: ", ""));
            if (Bukkit.getPlayer(e.getWhoClicked().getUniqueId()).getLevel() < level) {
                e.getWhoClicked().sendMessage("§cYour level is too low to buy this item.");
                return;
            }
        }

        int price = Integer.parseInt(lore.get(1).replace("$", "").replace("§6", "").replace("+", ""));
        if (main.getEconomy().getBalance(Bukkit.getPlayer(e.getWhoClicked().getUniqueId())) < price) {
            e.getWhoClicked().sendMessage("§cNot enough money!");
            return;
        }
        ItemStack item = main.getCustomItems().getCustomItemFromDisplay(e.getCurrentItem().getItemMeta().getDisplayName());

        if (item == null) {
            item = e.getCurrentItem().clone();
            item = CustomItems.cutLore(item, 2);
        }


        if (item.getItemMeta().getDisplayName() == null) {
            e.getWhoClicked().sendMessage("§6Bought item: " + item.getItemMeta().getDisplayName());
        }
        main.takePlayerMoney(e.getWhoClicked().getName(), price);
        item.setAmount(amount);
        main.getCustomItems().givePlayerItem(Bukkit.getPlayer(e.getWhoClicked().getUniqueId()),item);


    }

    private void sellAll(InventoryClickEvent e) {
        if (e.getCurrentItem().getItemMeta().getDisplayName().equals("§a§lSell All")) {
            ItemStack[] contents = e.getWhoClicked().getInventory().getContents();
            float amount = 0;
            for (int i = 0; i < contents.length; i++) {
                if (contents[i] !=null) {
                    if (contents[i].getItemMeta() !=null) {
                        boolean isItem = false;
                        if (contents[i].getItemMeta().getDisplayName().equals(main.getCustomItems().getCustomItem("goldbar").getItemMeta().getDisplayName())) {
                            amount+=contents[i].getAmount();

                            isItem = true;
                        }else if (contents[i].getItemMeta().getDisplayName().equals(main.getCustomItems().getCustomItem("penny").getItemMeta().getDisplayName())) {

                            amount+=contents[i].getAmount()*0.1;
                            isItem = true;
                        }else if (contents[i].getItemMeta().getDisplayName().equals(main.getCustomItems().getCustomItem("rosegoldbar").getItemMeta().getDisplayName())) {

                            amount+=contents[i].getAmount()*2;
                            isItem = true;
                        }else if (contents[i].getItemMeta().getDisplayName().equals(main.getCustomItems().getCustomItem("goldblock").getItemMeta().getDisplayName())) {

                            amount+=contents[i].getAmount()*60;
                            isItem = true;
                        }
                        if (isItem) {
                            e.getWhoClicked().getInventory().setItem(i, new ItemStack(Material.AIR));
                        }
                    }
                }
            }
            main.givePlayerMoney(e.getWhoClicked().getName(), amount);
        }
    }

    public void bank(InventoryClickEvent e) {
        e.setCancelled(true);
        if (e.getCurrentItem().getItemMeta() ==null) {
            return;
        }
        List<String> lore = e.getCurrentItem().getItemMeta().getLore();
        sellAll(e);
        if (lore == null) {
            return;
        }
        if (lore.size() < 2) {
            return;
        }


        if (lore.get(0).contains("sell")) {

            sellItem(e, lore);

        } else if (lore.get(0).contains("buy")) {
            buyItem(e, lore, e.getCurrentItem().getAmount());
        }


        main.applySidebar(Bukkit.getPlayer(e.getWhoClicked().getUniqueId()));
    }

    public void merchant(InventoryClickEvent e) {
        e.setCancelled(true);
        List<String> lore = e.getCurrentItem().getItemMeta().getLore();

        if (lore == null) {
            return;
        }

        if (lore.size() < 2) {
            return;
        }

        if (lore.get(0).contains("sell")) {

            sellItem(e, lore);

        } else if (lore.get(0).contains("buy")) {
            buyItem(e, lore, e.getCurrentItem().getAmount());
        }

        main.applySidebar(Bukkit.getPlayer(e.getWhoClicked().getUniqueId()));
    }

    @EventHandler
    public void shopClick(InventoryClickEvent e) {

        if (e.getClickedInventory() == null) {
            return;
        }
        if ((e.getView().getTitle().contains("saveContents:"))) {
            return;
        }

        if (e.getView().getTitle().contains(" Merchant")) {
            if (!main.testGUIClick(e.getWhoClicked().getUniqueId())) {
                e.setCancelled(true);
                return;
            }

            merchant(e);
            return;
        }
        if (e.getView().getTitle().contains("Bank Manager")) {
            if (!main.testGUIClick(e.getWhoClicked().getUniqueId())) {
                e.setCancelled(true);
                return;
            }

            bank(e);
            return;
        }


    }

    public boolean playerExists(UUID player) {
        for (Map.Entry<String, NPCMessages> entry : npcMessages.entrySet()) {
            if (entry.getValue().playerExists(player)) {
                return true;
            }
        }
        return false;
    }

    public void reset(UUID player) {
        for (Map.Entry<String, NPCMessages> entry : npcMessages.entrySet()) {
            entry.getValue().resetPlayer(player);
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!command.getName().equalsIgnoreCase("savenpc")) {
            return false;
        }
        if (!sender.isOp()) {
            return true;
        }
        if (args.length < 2) {
            return false;
        }
        if (args[0].equals("reset")) {
            reset(Bukkit.getPlayer(args[1]).getUniqueId());
            return true;
        }

        if (args.length < 4) {
            return false;
        }
        sender.sendMessage("format: message/reward(item%amount_level¬..)/chapter(npc_chapter%..)/itemRequirement_amount/levelRequirement, <level> <name>");
        // Dan: 1_1:howdy there////1;1_2:someone has been stealing my gold!////1;1_3:would you be so kind as to give me 5 gold bars?////1;1_4:it would help me recoup some of my losses.////1;1_5:lol you actually gave me gold? what a fool./_2//&6Gold Bar_5/1;1_6:i wonder who i could scam next////1
        // Alex: 1_0:&7Oi, wtf you doing over here////;1_1:&7Hey there////0;1_2:&7Rachel wont talk to me because she is mad at me////0;1_3:&7But i need to tell her to give my quill back, i need to write some letters////0;1_4:&7could you please ask her for my quill?//Rachel_2//0;1_5:&7Thank you! how was she?///&fQuill_1/0;1_6:&7oh really!? she wants you to kill me?////0;1_7:&7I will pay you 5 gold not to.////0;1_8:&7If you get me a players head, i can sculpt it to look like mine!////0;1_9:&7that way you can fool her with it and get her gold too.////0;&7Oi,:wtf you doing over here/////;0:&7Oi, wtf you doing over here////;1:&7Oi, wtf you doing over here////;1_11:&7did she believe it?////0;1_10:&7fantastic! here is the stuff/&6Gold Bar%5¬&fAlex Head%1_3//&fPlayer Head_1/0
        // Rachel: 1_1:&7im not talking to anyone right now////0;2_1:&7im not talking to anyone... oh?////0;2_2:&7for gods sake, he wont even ask me himself.////0;2_3:&7thats it, get me his head. use the quill to distract him/&fQuill%1_0///0;2_4:&7ah yes, this is certainly his face. ///&fAlex Head_1/0;2_5:&7a bit disfigured, but i dont know how you did it.////0;2_6:&7heres the promised gold!/&6Gold Bar%5_3///0;2_7:&7thank god that guy is dead. now i can live in peace////0

        String ncpname = args[0].replace("&", "§");

        String code = args[1]; //numbers 1.. and default (once the 1.. is over) and whatever else i want, for instance 1.._1.. for future questline

        String message = args[2];
        for (int i = 3; i < args.length; i++) {
            message = message + " " + args[i];
        }

        if (!npcMessages.containsKey(ncpname)) {
            npcMessages.put(ncpname, new NPCMessages(ncpname));
        }

        npcMessages.get(ncpname).addMessage(code, message);


        return true;

    }

    public void save() {

        for (Map.Entry<String, NPCMessages> entry : npcMessages.entrySet()) {


            main.getConfig().set("npcmessages" + "." + entry.getKey(), entry.getValue().toString());
        }

        for (Map.Entry<String, NPCMessages> entry : npcMessages.entrySet()) {


            for (UUID uuid : entry.getValue().getPlayers()) {

                main.getConfig().set("npcprogress" + entry.getValue().getNpcName() + "." + uuid, entry.getValue().getPlayerProgress(uuid));
            }
        }

        main.saveConfig();

    }

    public void restore() {
        if (main.getConfig().contains("npcmessages")) {

            main.getConfig().getConfigurationSection("npcmessages").getKeys(false).forEach(key -> {
                String[] data = main.getConfig().get("npcmessages." + key).toString().split(";");
                NPCMessages npc = new NPCMessages(key);
                for (int i = 0; i < data.length; i++) {
                    npc.addMessage(data[i].split(":")[0], data[i].split(":")[1]);
                }

                npcMessages.put(key, npc);

            });
        }

        for (Map.Entry<String, NPCMessages> entry : npcMessages.entrySet()) {
            String section = "npcprogress" + entry.getValue().getNpcName();
            if (main.getConfig().contains(section)) {
                main.getConfig().getConfigurationSection(section).getKeys(false).forEach(key -> {
                    String[] progress = main.getConfig().get(section + "." + key).toString().split(";");
                    entry.getValue().setProgress(UUID.fromString(key)
                            , Integer.parseInt(progress[0])
                            , Integer.parseInt(progress[1]));

                });

            }
            main.getConfig().set(section, null);
        }


        main.getConfig().set("npcmessages", null);
    }
}


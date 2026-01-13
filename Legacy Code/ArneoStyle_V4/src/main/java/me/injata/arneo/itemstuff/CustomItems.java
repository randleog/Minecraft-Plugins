
package me.injata.arneo.itemstuff;

import me.injata.arneo.Main;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.*;

public class CustomItems implements CommandExecutor, Listener {

    private static final String ATTACK_SPEED = "AttackSpeed";
    private static final String ATTACK_DAMAGE = "AttackDamage";

    private Main main;


    private HashMap<String, String> itemNames = new HashMap<>();
    private HashMap<String, String> itemStrings = new HashMap<>();

    public CustomItems(Main main) {
        this.main = main;
        savedItems = new HashMap<>();
    }


    interface AttributeProperty {
        Attribute getAttribute();


    }

    public enum attributes implements AttributeProperty {
        attackSpeed() {
            public Attribute getAttribute() {
                return Attribute.GENERIC_ATTACK_SPEED;
            }

            public String toString() {
                return ATTACK_SPEED;
            }
        },
        attackDamage() {
            public Attribute getAttribute() {
                return Attribute.GENERIC_ATTACK_DAMAGE;
            }

            public String toString() {
                return ATTACK_DAMAGE;
            }
        };

    }

    private HashMap<String, ItemStack> savedItems;

    private static Random random = new Random();

    public void applyAttribute(ItemMeta meta, attributes attribute, double amount) {

        AttributeModifier modifier = new AttributeModifier(UUID.randomUUID(), "generic.attack_speed", amount, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlot.HAND);
        meta.removeAttributeModifier(attribute.getAttribute());
        meta.addAttributeModifier(attribute.getAttribute(), modifier);
    }

    public void applyAttributePercent(ItemMeta meta, attributes attribute, int amount) {
        AttributeModifier modifier = new AttributeModifier(UUID.randomUUID(), "generic.attack_speed", amount, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlot.HAND);
        meta.removeAttributeModifier(attribute.getAttribute());

        meta.addAttributeModifier(attribute.getAttribute(), modifier);
    }

    private void listoptions(CommandSender sender) {
        sender.sendMessage("§cGivecustom commands:");
        sender.sendMessage("§c- /givecustom help -> (this text)");
        sender.sendMessage("§c- /givecustom list -> lists all available custom items");
        sender.sendMessage("§c- /givecustom info -> gives the custom item name of the held item");
        sender.sendMessage("§c- /givecustom (itemname) (player) -> gives item specified");
        sender.sendMessage("§c- /givecustom save (itemname) -> saves item you are holding");
        sender.sendMessage("§c- /givecustom remove (itemname) -> removes item specified");
        sender.sendMessage("§c- /givecustom open -> gives a chest of all custom items");
        sender.sendMessage("§c- /givecustom stat (stat name) (stat value) -> adds the specified stat to held item lore");
        sender.sendMessage("§c- /givecustom addprice (price) -> for usage in customcontents npc sales");
        sender.sendMessage("§c- /givecustom addsellprice (price) -> for usage in customcontents npc sales");

    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!label.equalsIgnoreCase("givecustom")) {
            return false;
        }

        if (!sender.isOp()) {
            if (main.getRanks().getPlayerRank(Bukkit.getPlayer(sender.getName()).getUniqueId()).getAdminPower() < 2) {
                sender.sendMessage("§cMust be an admin to use.");
                return true;
            }
        }
        if (args.length == 1) {
            if (args[0].equalsIgnoreCase("open")) {
                openInventory(Bukkit.getPlayer(sender.getName()));
                return true;
            } else if (args[0].equalsIgnoreCase("help")) {
                listoptions(sender);
                return true;

            } else if (args[0].equalsIgnoreCase("list")) {
                sender.sendMessage("§c/givecustom item options:");
                customItemListMessage(sender);
                return true;

            } else if (args[0].equalsIgnoreCase("info")) {
                sender.sendMessage("§cItem name = " + getCustomItemStringFromDisplay(Bukkit.getPlayer(sender.getName()).getInventory().getItemInMainHand().getItemMeta().getDisplayName()));
                return true;

            }

            listoptions(sender);
            return true;
        }
        if (!(args.length > 1)) {
            listoptions(sender);
            return true;
        }

        //Bukkit.getPlayer(commandSender.getName())
        if (args[0].equals("save")) {
            Player player = Bukkit.getPlayer(sender.getName());

            if (player.getInventory().getItemInMainHand().getItemMeta() == null) {
                sender.sendMessage("§cItem must be modified");
                return true;
            }
            itemNames.put(args[1], player.getInventory().getItemInMainHand().clone().getItemMeta().getDisplayName());
            itemStrings.put(player.getInventory().getItemInMainHand().clone().getItemMeta().getDisplayName(), args[1]);
            savedItems.put(args[1], player.getInventory().getItemInMainHand().clone());
            return true;
        } else if (args[0].equals("stat")) {
            if (!(args.length > 2)) {
                listoptions(sender);
                return true;
            }

            ItemMeta meta = Bukkit.getPlayer(sender.getName()).getInventory().getItemInMainHand().getItemMeta();
            List<String> lore = new LinkedList<>();
            if (meta.getLore() == null) {
                lore = new LinkedList<>();
                lore.add("§7" + args[1] + ": " + args[2]);
                meta.setLore(lore);
            } else {
                lore = meta.getLore();
                List<String> copy = new LinkedList<>(lore);
                for (String item : copy) {
                    if (item.split(" ")[0].contains(args[1])) {
                        lore.remove(item);

                    }
                }
                if (!args[2].equals("-")) {
                    lore.add("§7" + args[1] + ": " + args[2]);
                }
            }
            meta.setLore(lore);

            switch (args[1]) {
                case ATTACK_SPEED -> applyAttribute(meta, attributes.attackSpeed, Double.parseDouble(args[2].split("/")[0]));
                case ATTACK_DAMAGE -> applyAttribute(meta, attributes.attackDamage, Double.parseDouble(args[2].split("/")[0]));

            }

            Bukkit.getPlayer(sender.getName()).getInventory().getItemInMainHand().setItemMeta(meta);
            return true;

        } else if (args[0].equals("remove")) {
            if (!savedItems.containsKey(args[1])) {
                Bukkit.getPlayer(sender.getName()).sendMessage("§cThat item doesnt exist");
                return true;
            }

            savedItems.remove(args[1]);
            return true;
        } else if (args[0].equals("addprice")) {
            LinkedList<String> price = new LinkedList<>();
            price.add("§bbuy");
            price.add("§6$" + args[1]);
            CustomItems.setItemLore(Bukkit.getPlayer(sender.getName()).getItemInHand(), price);
            return true;

        } else if (args[0].equals("addsellprice")) {
            LinkedList<String> price = new LinkedList<>();
            price.add("§asell");
            price.add("§6+$" + args[1]);
            CustomItems.setItemLore(Bukkit.getPlayer(sender.getName()).getItemInHand(), price);
            return true;

        }

        ItemStack customItem = getCustomItem(args[0]);
        if (customItem == null) {
            customItemListMessage(sender);
            return true;
        }

        Player target = sender.getServer().getPlayerExact(args[1]);
        if (target == null) {
            sender.sendMessage("§cinvalid username");
            return true;

        } else {
            target.getInventory().addItem(customItem);
            return true;
        }


    }

    public static double getStat(ItemStack item, String stat) {
        ItemMeta meta = item.getItemMeta();
        List<String> lore = new LinkedList<>();
        if (meta.getLore() == null) {
            return -1;
        } else {
            lore = meta.getLore();
            List<String> copy = new LinkedList<>(lore);
            for (String element : copy) {
                if (element.contains(" ")) {

                    if (element.split(" ")[0].contains(stat)) {
                        return Double.parseDouble(element.split(" ")[1].split("/")[0]);

                    }
                }
            }
        }
        return -1;
    }


    public ItemStack getRandomParkourItem(double common, double rare, double legendary) {
        double randomItem = Math.random();


        ArrayList<ItemStack> commonItems = new ArrayList<>();
        ArrayList<ItemStack> rareItems = new ArrayList<>();
        ArrayList<ItemStack> legendaryItems = new ArrayList<>();

        legendaryItems.add(CustomItem.explosionkill.getItem().clone());
        legendaryItems.add(CustomItem.fireworkkill.getItem().clone());
        legendaryItems.add(CustomItem.rainbowhat.getItem().clone());


        if (randomItem < common) {
            commonItems.add(CustomItem.whitename.getItem().clone());
            commonItems.add(CustomItem.musicparticles.getItem().clone());
            commonItems.add(CustomItem.assassinatedkillmessage.getItem().clone());
            commonItems.add(CustomItem.glasshat.getItem().clone());
            commonItems.add(CustomItem.heartparticles.getItem().clone());
            commonItems.add(CustomItem.whitesmoke.getItem().clone());

            return commonItems.get(random.nextInt(commonItems.size()));


        } else if (randomItem < rare) {


            rareItems.add(CustomItem.hearthiteffect.getItem().clone());
            rareItems.add(CustomItem.flamehiteffect.getItem().clone());
            rareItems.add(CustomItem.icehat.getItem().clone());
            rareItems.add(CustomItem.lkillmessage.getItem().clone());
            rareItems.add(CustomItem.musichiteffect.getItem().clone());
            rareItems.add(CustomItem.bloodhiteffect.getItem().clone());
            rareItems.add(CustomItem.greenname.getItem().clone());
            rareItems.add(CustomItem.limename.getItem().clone());
            rareItems.add(CustomItem.bluename.getItem().clone());


            return rareItems.get(random.nextInt(rareItems.size()));


        } else {
            legendaryItems.add(CustomItem.explosionkill.getItem().clone());
            legendaryItems.add(CustomItem.fireworkkill.getItem().clone());
            legendaryItems.add(CustomItem.rainbowhat.getItem().clone());
            return legendaryItems.get(random.nextInt(legendaryItems.size()));
        }


    }

    private static String inventoryName = "§eCustom Items";

    @EventHandler
    public void cancelAccessoryBag(InventoryClickEvent e) {

        if (!e.getView().getTitle().equalsIgnoreCase(inventoryName)) {
            return;
        }

        if (e.getCurrentItem() == null) {
            return;
        }
        if (e.getCurrentItem().getItemMeta() == null) {
            return;
        }
        if (e.getCurrentItem().getItemMeta().getDisplayName().equals(main.getCustomItems().getCustomItem("scrolldown").getItemMeta().getDisplayName())) {

            index.put(e.getWhoClicked().getUniqueId(), index.getOrDefault(e.getWhoClicked().getUniqueId(), 0) + 1);
            fixIndex(e.getWhoClicked());
            e.setCancelled(true);
            Bukkit.dispatchCommand(e.getWhoClicked(), "givecustom open");

        }
        if (e.getCurrentItem().getItemMeta().getDisplayName().equals(main.getCustomItems().getCustomItem("scrollup").getItemMeta().getDisplayName())) {
            index.put(e.getWhoClicked().getUniqueId(), index.getOrDefault(e.getWhoClicked().getUniqueId(), 0) - 1);
            fixIndex(e.getWhoClicked());
            e.setCancelled(true);
            Bukkit.dispatchCommand(e.getWhoClicked(), "givecustom open");

        }


    }

    private void fixIndex(HumanEntity entity) {
        ArrayList<ItemStack> all = getAllItems();
        double totalRows = Math.ceil(all.size() / 8.0);
        index.put(entity.getUniqueId()
                , Math.max(Math.min(index.getOrDefault(entity.getUniqueId(), 0), (int) totalRows), 0));
    }

    private HashMap<UUID, Integer> index = new HashMap<>();

    private ArrayList<ItemStack> getAllItems() {
        CustomItem[] list = CustomItem.values();
        Object[] savedlist = savedItems.keySet().toArray();
        ArrayList<ItemStack> all = new ArrayList<>();
        for (CustomItem customItem : list) {
            all.add(customItem.getItem().clone());
        }
        for (Object o : savedlist) {
            all.add(savedItems.get(o.toString()).clone());
        }
        return all;
    }

    public void openInventory(Player player) {
        int size = 45;
        Inventory inventory = Bukkit.createInventory(null, 45, inventoryName);
        // int i = 0;
        int lastmax = 0;
        int cutoff = 0;
        int start = index.getOrDefault(player.getUniqueId(), 0) * 8;
        ArrayList<ItemStack> all = getAllItems();
        int curIndex = 0;
        for (int i = 0; curIndex < all.size() && i + cutoff < size; i++) {
            curIndex = i + start;
            if (curIndex > 0 && curIndex < all.size()) {
                if ((i + 1 + cutoff) % 9 == 0) {
                    cutoff++;
                }

                if (i + cutoff < size) {
                    inventory.setItem(i + cutoff, all.get(curIndex));

                }
            }
        }

        LinkedList<String> downLore = new LinkedList<>();
        double totalRows = Math.ceil(all.size() / 8.0);
        downLore.add("§7index: " + start / 8 + " / " + (int) totalRows);

        inventory.setItem(size - 1, CustomItems.setItemLore(main.getCustomItems().getCustomItem("scrolldown"), downLore));

        LinkedList<String> uplore = new LinkedList<>();

        downLore.add("§7index: " + start / 8 + " / " + (int) totalRows);

        inventory.setItem(8, CustomItems.setItemLore(main.getCustomItems().getCustomItem("scrollup"), uplore));
        player.openInventory(inventory);

    }

    public void customItemListMessage(CommandSender commandSender) {
        commandSender.sendMessage("§e-------------------------------------");

        commandSender.sendMessage("§eCustom item options:");
        for (CustomItem customItem : CustomItem.values()) {
            TextComponent message = new TextComponent("§e" + customItem.toString() + "§a - §r" + customItem.getItemName());
            message.setClickEvent(new net.md_5.bungee.api.chat.ClickEvent(net.md_5.bungee.api.chat.ClickEvent.Action.RUN_COMMAND, "/givecustom " + customItem.toString() + " " + commandSender.getName()));
            message.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder("click to get").create()));
            Bukkit.getPlayer(commandSender.getName()).spigot().sendMessage(message);

        }

        for (Map.Entry<String, ItemStack> entry : savedItems.entrySet()) {
            TextComponent message = new TextComponent("§e" + entry.getKey() + "§a - §r" + entry.getValue().getItemMeta().getDisplayName());
            message.setClickEvent(new net.md_5.bungee.api.chat.ClickEvent(net.md_5.bungee.api.chat.ClickEvent.Action.RUN_COMMAND, "/givecustom " + entry.getKey() + " " + commandSender.getName()));
            message.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder("click to get").create()));
            Bukkit.getPlayer(commandSender.getName()).spigot().sendMessage(message);

        }
        commandSender.sendMessage("§e-------------------------------------");
    }

    interface ItemstackProperty {
        ItemStack getItem();

        String getItemName();
    }

    public enum CustomItem implements ItemstackProperty {
        grapple() {
            public String toString() {

                return "grapple";
            }

            public ItemStack getItem() {
                ItemStack item = new ItemStack(Material.FISHING_ROD);
                ItemMeta itemMeta = item.getItemMeta();

                itemMeta.setDisplayName(getItemName());
                List<String> lore = new ArrayList<>();
                lore.add("allows grappling from ground");
                itemMeta.setLore(lore);

                item.setItemMeta(itemMeta);
                return item;

            }

            public String getItemName() {
                return ChatColor.WHITE + ChatColor.RESET.toString() + "§f§rGrappling Hook";
            }
        },
        grapple2() {
            public String toString() {

                return "grapple2";
            }

            public ItemStack getItem() {
                ItemStack item = new ItemStack(Material.FISHING_ROD);
                ItemMeta itemMeta = item.getItemMeta();

                itemMeta.setDisplayName(getItemName());
                List<String> lore = new ArrayList<>();
                itemMeta.setUnbreakable(true);

                lore.add("greater pull force");
                itemMeta.setLore(lore);

                item.setItemMeta(itemMeta);

                return item;
            }

            public String getItemName() {
                return ChatColor.RESET + "" + ChatColor.DARK_PURPLE + "Grappling Hook";
            }

        },

        shurikan() {
            public String toString() {

                return "shurikan";
            }

            public ItemStack getItem() {
                ItemStack item = new ItemStack(Material.NETHER_STAR);
                ItemMeta itemMeta = item.getItemMeta();

                itemMeta.setDisplayName(getItemName());
                item.setItemMeta(itemMeta);

                return item;
            }

            public String getItemName() {
                return "§f§cShurikan";
            }
        },
        trophy() {
            public String toString() {

                return "trophy";
            }

            public ItemStack getItem() {
                ItemStack item = new ItemStack(Material.DIAMOND);
                ItemMeta itemMeta = item.getItemMeta();

                itemMeta.setDisplayName(getItemName());
                List<String> lore = new ArrayList<>();
                lore.add("lol");
                itemMeta.setLore(lore);

                item.setItemMeta(itemMeta);
                return item;
            }

            public String getItemName() {
                return "Trophy";
            }
        },
        cloakofsecrecy() {
            public String toString() {

                return "cloakofsecrecy";
            }

            public ItemStack getItem() {
                ItemStack item = new ItemStack(Material.LEATHER_CHESTPLATE);
                ItemMeta itemMeta = item.getItemMeta();

                itemMeta.setDisplayName(getItemName());
                List<String> lore = new ArrayList<>();
                itemMeta.setUnbreakable(true);
                lore.add("Wearer can hide faster using sneak");
                itemMeta.setLore(lore);

                item.setItemMeta(itemMeta);

                return item;
            }

            public String getItemName() {
                return ChatColor.RESET + "" + ChatColor.DARK_PURPLE + "Cloak of Secrecy";
            }
        },
        leggingsofsecrecy() {
            public String toString() {

                return "leggingsofsecrecy";
            }

            public ItemStack getItem() {
                ItemStack item = new ItemStack(Material.LEATHER_LEGGINGS);
                ItemMeta itemMeta = item.getItemMeta();

                itemMeta.setDisplayName(getItemName());
                List<String> lore = new ArrayList<>();
                itemMeta.setUnbreakable(true);
                lore.add("Wearer can hide faster using sneak");
                itemMeta.setLore(lore);

                item.setItemMeta(itemMeta);

                return item;
            }

            public String getItemName() {
                return ChatColor.RESET + "" + ChatColor.DARK_PURPLE + "Leggings of Secrecy";
            }
        },
        bootsofgrace() {
            public String toString() {

                return "bootsofgrace";
            }

            public ItemStack getItem() {
                ItemStack item = new ItemStack(Material.LEATHER_BOOTS);
                ItemMeta itemMeta = item.getItemMeta();

                itemMeta.setDisplayName(getItemName());
                List<String> lore = new ArrayList<>();
                itemMeta.setUnbreakable(true);
                lore.add("Wearer will perfectly roll on every attempt");
                itemMeta.setLore(lore);

                item.setItemMeta(itemMeta);
                return item;
            }

            public String getItemName() {
                return ChatColor.RESET + "" + ChatColor.DARK_PURPLE + "Boots of Grace";
            }
        },
        hoodofsight() {
            public String toString() {

                return "hoodofsight";
            }

            public ItemStack getItem() {
                ItemStack item = new ItemStack(Material.LEATHER_HELMET);
                ItemMeta itemMeta = item.getItemMeta();

                itemMeta.setDisplayName(getItemName());
                List<String> lore = new ArrayList<>();
                itemMeta.setUnbreakable(true);
                lore.add("Wearer has improved vision in darkness");
                itemMeta.setLore(lore);

                item.setItemMeta(itemMeta);

                return item;
            }

            public String getItemName() {
                return ChatColor.RESET + "" + ChatColor.DARK_PURPLE + "Hood of Sight";
            }
        },
        bladeofgreed() {
            public String toString() {

                return "bladeofgreed";
            }

            public ItemStack getItem() {
                ItemStack item = new ItemStack(Material.WOODEN_SWORD);
                ItemMeta itemMeta = item.getItemMeta();

                itemMeta.setDisplayName(getItemName());
                List<String> lore = new ArrayList<>();
                itemMeta.setUnbreakable(true);
                lore.add("+$5 per kill");
                itemMeta.setLore(lore);

                item.setItemMeta(itemMeta);
                return item;
            }

            public String getItemName() {
                return ChatColor.RESET + "" + ChatColor.DARK_PURPLE + "Blade of Greed";
            }
        },

        yoinktotem() {
            public String toString() {
                return "yoinktotem";
            }

            public ItemStack getItem() {
                ItemStack item = getNamedItem(Material.FLOWER_POT, getItemName(), "", "collect gold from chest by clicking");
                ItemMeta meta = item.getItemMeta();

                item.setItemMeta(setItemLore(this, meta));

                return item;

            }

            public String getItemName() {
                return "§6Yoink Totem";
            }
        },

        //cosmetics
        explosionkill() {
            public String toString() {
                return "explosionkill";
            }

            public ItemStack getItem() {
                ItemStack item = new ItemStack(Material.TNT);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName(getItemName());

                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§4§lExplosion kill effect";
            }
        },
        rainbowdyearmor() {
            public String toString() {
                return "rainbowdyearmor";
            }

            public ItemStack getItem() {
                ItemStack item = new ItemStack(Material.MUSIC_DISC_5);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName(getItemName());

                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§a§lRain§6§lbow §c§ldye §5§larmour";
            }
        },


        lightningkill() {
            public String toString() {
                return "lightningkill";
            }

            public ItemStack getItem() {
                ItemStack item = new ItemStack(Material.MUSIC_DISC_CHIRP);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName(getItemName());

                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§c§lLightning kill effect";
            }
        },


        rainbowhat() {
            public String toString() {
                return "rainbowhat";
            }

            public ItemStack getItem() {
                ItemStack item = new ItemStack(Material.RED_STAINED_GLASS, 1);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName(getItemName());

                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§a§lRain§6§lbow §c§lhat";
            }
        },

        enchantedsmoke() {
            public String toString() {
                return "enchantedsmoke";
            }

            public ItemStack getItem() {
                ItemStack item = new ItemStack(Material.ENCHANTED_BOOK);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName(getItemName());

                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§5Enchanted smoke";
            }
        },
        bloodhiteffect() {
            public String toString() {
                return "bloodhiteffect";
            }

            public ItemStack getItem() {
                ItemStack item = new ItemStack(Material.MUSIC_DISC_13);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName(getItemName());

                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§c§lBlood hit effect";
            }
        },

        hearthiteffect() {
            public String toString() {
                return "hearthiteffect";
            }

            public ItemStack getItem() {
                ItemStack item = new ItemStack(Material.HEART_OF_THE_SEA);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName(getItemName());

                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§4§lHeart hit effect";
            }
        },

        flamehiteffect() {
            public String toString() {
                return "flamehiteffect";
            }

            public ItemStack getItem() {
                ItemStack item = new ItemStack(Material.FIREWORK_STAR);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName(getItemName());

                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§4§lFlame hit effect";
            }
        },
        icehat() {
            public String toString() {
                return "icehat";
            }

            public ItemStack getItem() {
                ItemStack item = new ItemStack(Material.ICE);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName(getItemName());

                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§3Ice hat";
            }
        },
        whitesmoke() {
            public String toString() {
                return "whitesmoke";
            }

            public ItemStack getItem() {
                ItemStack item = new ItemStack(Material.MUSIC_DISC_5);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName(getItemName());

                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§fWhite smoke";
            }
        },
        lkillmessage() {
            public String toString() {
                return "lkillmessage";
            }

            public ItemStack getItem() {
                ItemStack item = new ItemStack(Material.SPRUCE_SIGN);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName(getItemName());

                item.setItemMeta(setItemLore(this, meta));

                return item;

            }


            public String getItemName() {
                return "§c§lL Kill Message";
            }
        },
        assassinatedkillmessage() {
            public String toString() {
                return "assassinated";
            }

            public ItemStack getItem() {
                ItemStack item = new ItemStack(Material.ACACIA_SIGN);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName(getItemName());

                item.setItemMeta(setItemLore(this, meta));

                return item;

            }


            public String getItemName() {
                return "§c§lAssassinated Kill Message";
            }
        },
        musichiteffect() {
            public String toString() {
                return "musichiteffect";
            }

            public ItemStack getItem() {
                ItemStack item = new ItemStack(Material.NOTE_BLOCK);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName(getItemName());

                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§a§lMusic hit effect";
            }
        },
        musicparticles() {
            public String toString() {
                return "musicparticles";
            }

            public ItemStack getItem() {
                ItemStack item = new ItemStack(Material.NOTE_BLOCK);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName(getItemName());
                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§aMusic particles";
            }
        },

        glasshat() {
            public String toString() {
                return "glasshat";
            }

            public ItemStack getItem() {
                ItemStack item = new ItemStack(Material.GLASS);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName(getItemName());

                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§fGlass hat";
            }
        },

        heartparticles() {
            public String toString() {
                return "heartparticles";
            }

            public ItemStack getItem() {
                ItemStack item = new ItemStack(Material.MUSIC_DISC_FAR);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName(getItemName());

                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§aHeart particles";
            }
        },
        driphiteffect() {
            public String toString() {
                return "driphiteffect";
            }

            public ItemStack getItem() {
                ItemStack item = new ItemStack(Material.WATER_BUCKET);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName(getItemName());

                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§bDrip hit effect";
            }
        },
        sealanternhat() {
            public String toString() {
                return "sealanternhat";
            }

            public ItemStack getItem() {
                ItemStack item = new ItemStack(Material.SEA_LANTERN);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName(getItemName());

                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§bLantern hat";
            }
        },
        goldhiteffect() {
            public String toString() {
                return "goldhiteffect";
            }

            public ItemStack getItem() {
                ItemStack item = new ItemStack(Material.GOLD_BLOCK);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName(getItemName());

                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§6Gold hit effect";
            }
        },
        goldsmoke() {
            public String toString() {
                return "goldsmoke";
            }

            public ItemStack getItem() {
                ItemStack item = new ItemStack(Material.GLOWSTONE_DUST);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName(getItemName());

                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§6Gold smoke";
            }
        },
        rainbowsmoke() {
            public String toString() {
                return "rainbowsmoke";
            }

            public ItemStack getItem() {
                ItemStack item = new ItemStack(Material.REDSTONE);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName(getItemName());

                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§cRain§2bow §bsmoke";
            }
        },
        rainbowhiteffect() {
            public String toString() {
                return "rainbowhiteffect";
            }

            public ItemStack getItem() {
                ItemStack item = new ItemStack(Material.REDSTONE);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName(getItemName());

                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§cRain§2bow §bhit §5effect";
            }
        },

        goldname() {
            public String toString() {
                return "goldname";
            }

            public ItemStack getItem() {
                ItemStack item = new ItemStack(Material.NAME_TAG);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName(getItemName());

                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§6gold name in chat";
            }
        },
        bluename() {
            public String toString() {
                return "bluename";
            }

            public ItemStack getItem() {
                ItemStack item = new ItemStack(Material.NAME_TAG);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName(getItemName());

                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§bblue name in chat";
            }
        },
        scrambledname() {
            public String toString() {
                return "scrambledname";
            }

            public ItemStack getItem() {
                ItemStack item = new ItemStack(Material.NAME_TAG);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName(getItemName());

                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§5§kscrambled §r§fname in chat";
            }
        },
        limename() {
            public String toString() {
                return "limename";
            }

            public ItemStack getItem() {
                ItemStack item = new ItemStack(Material.NAME_TAG);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName(getItemName());

                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§alime name in chat";
            }
        },
        whitename() {
            public String toString() {
                return "whitename";
            }

            public ItemStack getItem() {
                ItemStack item = new ItemStack(Material.NAME_TAG);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName(getItemName());

                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§fwhite name in chat";
            }
        },
        greenname() {
            public String toString() {
                return "greenname";
            }

            public ItemStack getItem() {
                ItemStack item = new ItemStack(Material.NAME_TAG);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName(getItemName());

                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§2green name in chat";
            }
        },
        bubblesmoke() {
            public String toString() {
                return "bubblesmoke";
            }

            public ItemStack getItem() {
                ItemStack item = new ItemStack(Material.WATER_BUCKET);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName(getItemName());

                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§bBubble smoke";
            }
        },
        fireworkkill() {
            public String toString() {
                return "fireworkkill";
            }

            public ItemStack getItem() {
                ItemStack item = new ItemStack(Material.GUNPOWDER);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName(getItemName());

                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§6§lFirework kill effect";
            }
        },

        knightchestplate() {
            public String toString() {
                return "knightchestplate";
            }

            public ItemStack getItem() {
                ItemStack item = new ItemStack(Material.IRON_CHESTPLATE);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName(getItemName());

                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§f§lKnight chestplate";
            }
        },
        knightsword() {
            public String toString() {
                return "knightsword";
            }

            public ItemStack getItem() {
                ItemStack item = new ItemStack(Material.IRON_SWORD);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName(getItemName());

                item.setItemMeta(meta);
                return item;

            }

            public String getItemName() {
                return "§f§lKnight sword";
            }
        },
        knightleggings() {
            public String toString() {
                return "knightleggings";
            }

            public ItemStack getItem() {
                ItemStack item = new ItemStack(Material.IRON_LEGGINGS);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName(getItemName());

                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§f§lKnight leggings";
            }
        },
        knightboots() {
            public String toString() {
                return "knightboots";
            }

            public ItemStack getItem() {
                ItemStack item = new ItemStack(Material.IRON_BOOTS);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName(getItemName());

                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§f§lKnight boots";
            }
        },

        shield() {
            public String toString() {
                return "shield";
            }

            public ItemStack getItem() {
                ItemStack item = new ItemStack(Material.IRON_SWORD);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName(getItemName());

                item.setItemMeta(meta);
                return item;


            }

            public String getItemName() {
                return "§fShield";
            }
        },
        visiontotem() {
            public String toString() {
                return "visiontotem";
            }

            public ItemStack getItem() {

                ItemStack item = getNamedItem(Material.ENDER_EYE, getItemName(), "", "improved vision in darkness");
                ItemMeta meta = item.getItemMeta();


                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§bTotem §3of §2Vision";
            }
        },
        healthgem() {
            public String toString() {
                return "healthgem";
            }

            public ItemStack getItem() {
                ItemStack item = getNamedItem(Material.EMERALD, getItemName(), "", "+0.5 max helath");
                ItemMeta meta = item.getItemMeta();

                item.setItemMeta(setItemLore(this, meta));

                return item;

            }

            public String getItemName() {
                return "§aHealth Gem";
            }
        },
        vampriregem() {
            public String toString() {
                return "vampriregem";
            }

            public ItemStack getItem() {
                ItemStack item = getNamedItem(Material.EMERALD, getItemName(), "", "+1 health on kill");
                ItemMeta meta = item.getItemMeta();


                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§cVampire Gem";
            }
        },
        cakebracelet() {
            public String toString() {
                return "cakebracelet";
            }

            public ItemStack getItem() {
                ItemStack item = getNamedItem(Material.CAKE, getItemName(), "", "food is twice as effective");
                ItemMeta meta = item.getItemMeta();


                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§eCake Bracelet";
            }
        },
        ringofshadows() {
            public String toString() {
                return "ringofshadows";
            }

            public ItemStack getItem() {
                ItemStack item = getNamedItem(new ItemStack(Material.INK_SAC, 1, (short) 8), getItemName(), "", "-50% hide time");
                ItemMeta meta = item.getItemMeta();


                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§5Ring of Shadows";
            }
        },
        braceletofgreed() {
            public String toString() {
                return "braceletofgreed";
            }

            public ItemStack getItem() {
                ItemStack item = getNamedItem(getPlayerSkull("MrSnowDK"), getItemName(), "", "+15% gold from chests");
                ItemMeta meta = item.getItemMeta();


                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§6Bracelet of Greed";
            }
        },
        piggybankaccessory() {
            public String toString() {
                return "piggybankaccessory";
            }

            public ItemStack getItem() {
                ItemStack item = getNamedItem(new ItemStack(Material.INK_SAC, 1, (short) 9), getItemName(), "", "+1 piggy bank slot");
                ItemMeta meta = item.getItemMeta();


                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§pTotem of Pigs";
            }
        },
        necklaceofattachment() {
            public String toString() {
                return "necklaceofattattachment";
            }

            public ItemStack getItem() {
                ItemStack item = getNamedItem(Material.FLINT, getItemName(), "", "can use the grappling-", "hook from higher");
                ItemMeta meta = item.getItemMeta();


                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§eNecklace of Attachment";
            }
        },
        clantotem() {
            public String toString() {
                return "clantotem";
            }

            public ItemStack getItem() {
                ItemStack item = getNamedItem(Material.REDSTONE_TORCH, getItemName(), "", "x2 clan xp");
                ItemMeta meta = item.getItemMeta();


                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§6Clan Totem";
            }
        },
        horseshoe() {
            public String toString() {
                return "horseshoe";
            }

            public ItemStack getItem() {
                ItemStack item = getNamedItem(Material.FLINT_AND_STEEL, getItemName(), "", "+10% cancelled fall-", "damage on roll");
                ItemMeta meta = item.getItemMeta();


                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§7Horse Shoe";
            }
        },
        harpytalons() {
            public String toString() {
                return "harpytalons";
            }

            public ItemStack getItem() {
                ItemStack item = getNamedItem(Material.FLINT_AND_STEEL, getItemName(), "", "-0.5 blocks required height", "for air assasination.");
                ItemMeta meta = item.getItemMeta();


                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§eHarpy Talons";
            }
        },
        hawktalons() {
            public String toString() {
                return "hawktalons";
            }

            public ItemStack getItem() {
                ItemStack item = getNamedItem(Material.FLINT_AND_STEEL, getItemName(), "", "1.5x air assasination damage");
                ItemMeta meta = item.getItemMeta();


                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§cHawk Talons";
            }
        },
        glasstalons() {
            public String toString() {
                return "glasstalons";
            }

            public ItemStack getItem() {
                ItemStack item = getNamedItem(Material.FLINT_AND_STEEL, getItemName(), "", "5x air assasination damage", "-100% normal damage");
                ItemMeta meta = item.getItemMeta();


                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§fGlass Talons";
            }
        },
        feathertotem() {
            public String toString() {
                return "feathertotem";
            }

            public ItemStack getItem() {
                ItemStack item = getNamedItem(Material.FEATHER, getItemName(), "", "0 fall damage when rolling", "-10 hearts");
                ItemMeta meta = item.getItemMeta();


                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§fFeather Totem";
            }
        },
        projectilerollbracelet() {
            public String toString() {
                return "projectilerollbracelet";
            }

            public ItemStack getItem() {
                ItemStack item = getNamedItem(Material.TRIPWIRE_HOOK, getItemName(), "", "move forward when rolling");
                ItemMeta meta = item.getItemMeta();


                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§eProjectile roll bracelet";
            }
        },
        necklaceofblood() {
            public String toString() {
                return "necklaceofblood";
            }

            public ItemStack getItem() {
                ItemStack item = getNamedItem(Material.REDSTONE, getItemName(), "", "speed boost after kill");
                ItemMeta meta = item.getItemMeta();


                item.setItemMeta(setItemLore(this, meta));
                return item;

            }

            public String getItemName() {
                return "§cNecklace of Bloodthirst";
            }
        },
    }

    interface ItemTableProperty {

        public List<String> adjustTableMeta(ItemMeta meta);

    }

    private static HashMap<CustomItem, ItemTable> rarity = new HashMap<>();
    private static HashMap<ItemTable, ArrayList<CustomItem>> itemTableMap = new HashMap<>();

    public static void setTableValues() {

        //rare cosmetics
        rarity.put(CustomItem.hearthiteffect, ItemTable.rareCosmetics);
        rarity.put(CustomItem.flamehiteffect, ItemTable.rareCosmetics);
        rarity.put(CustomItem.icehat, ItemTable.rareCosmetics);
        rarity.put(CustomItem.lkillmessage, ItemTable.rareCosmetics);
        rarity.put(CustomItem.bubblesmoke, ItemTable.rareCosmetics);
        rarity.put(CustomItem.musichiteffect, ItemTable.rareCosmetics);
        rarity.put(CustomItem.driphiteffect, ItemTable.rareCosmetics);
        rarity.put(CustomItem.sealanternhat, ItemTable.rareCosmetics);
        rarity.put(CustomItem.bloodhiteffect, ItemTable.rareCosmetics);
        rarity.put(CustomItem.greenname, ItemTable.rareCosmetics);
        rarity.put(CustomItem.limename, ItemTable.rareCosmetics);
        rarity.put(CustomItem.bluename, ItemTable.rareCosmetics);

        //legendary cosmetics
        rarity.put(CustomItem.explosionkill, ItemTable.legendaryCosmetics);
        rarity.put(CustomItem.rainbowhat, ItemTable.legendaryCosmetics);
        rarity.put(CustomItem.goldsmoke, ItemTable.legendaryCosmetics);
        rarity.put(CustomItem.goldhiteffect, ItemTable.legendaryCosmetics);
        rarity.put(CustomItem.fireworkkill, ItemTable.legendaryCosmetics);
        rarity.put(CustomItem.goldname, ItemTable.legendaryCosmetics);


        rarity.put(CustomItem.knightchestplate, ItemTable.knightarmour);
        rarity.put(CustomItem.knightleggings, ItemTable.knightarmour);
        rarity.put(CustomItem.knightboots, ItemTable.knightarmour);

        //mythical cosmetics
        rarity.put(CustomItem.lightningkill, ItemTable.mythicalCosmetics);
        rarity.put(CustomItem.rainbowdyearmor, ItemTable.mythicalCosmetics);
        rarity.put(CustomItem.enchantedsmoke, ItemTable.mythicalCosmetics);
        rarity.put(CustomItem.rainbowsmoke, ItemTable.mythicalCosmetics);
        rarity.put(CustomItem.rainbowhiteffect, ItemTable.mythicalCosmetics);
        rarity.put(CustomItem.scrambledname, ItemTable.mythicalCosmetics);

        //assassin loot
        rarity.put(CustomItem.hoodofsight, ItemTable.assasinLoot);
        rarity.put(CustomItem.cloakofsecrecy, ItemTable.assasinLoot);
        rarity.put(CustomItem.leggingsofsecrecy, ItemTable.assasinLoot);
        rarity.put(CustomItem.bootsofgrace, ItemTable.assasinLoot);
        rarity.put(CustomItem.bladeofgreed, ItemTable.assasinLoot);
        rarity.put(CustomItem.grapple2, ItemTable.assasinLoot);

        //common cosmetics
        rarity.put(CustomItem.assassinatedkillmessage, ItemTable.commonCosmetics);
        rarity.put(CustomItem.musicparticles, ItemTable.commonCosmetics);
        rarity.put(CustomItem.glasshat, ItemTable.commonCosmetics);
        rarity.put(CustomItem.whitesmoke, ItemTable.commonCosmetics);
        rarity.put(CustomItem.heartparticles, ItemTable.commonCosmetics);
        rarity.put(CustomItem.whitename, ItemTable.commonCosmetics);

        rarity.put(CustomItem.feathertotem, ItemTable.mythicalAccessory);
        rarity.put(CustomItem.glasstalons, ItemTable.mythicalAccessory);

        rarity.put(CustomItem.healthgem, ItemTable.legendaryAccessory);
        rarity.put(CustomItem.clantotem, ItemTable.legendaryAccessory);
        rarity.put(CustomItem.cakebracelet, ItemTable.legendaryAccessory);
        rarity.put(CustomItem.projectilerollbracelet, ItemTable.legendaryAccessory);
        rarity.put(CustomItem.yoinktotem, ItemTable.legendaryAccessory);

        rarity.put(CustomItem.vampriregem, ItemTable.rareAccessory);
        rarity.put(CustomItem.braceletofgreed, ItemTable.rareAccessory);
        rarity.put(CustomItem.necklaceofattachment, ItemTable.rareAccessory);
        rarity.put(CustomItem.horseshoe, ItemTable.rareAccessory);
        rarity.put(CustomItem.hawktalons, ItemTable.rareAccessory);
        rarity.put(CustomItem.harpytalons, ItemTable.rareAccessory);

        rarity.put(CustomItem.visiontotem, ItemTable.commonAccessory);
        rarity.put(CustomItem.ringofshadows, ItemTable.commonAccessory);
        rarity.put(CustomItem.piggybankaccessory, ItemTable.commonAccessory);
        rarity.put(CustomItem.necklaceofblood, ItemTable.commonAccessory);

        for (CustomItem customItem : CustomItem.values()) {
            if (rarity.containsKey(customItem)) {
                if (!(itemTableMap.containsKey(rarity.get(customItem)))) {
                    itemTableMap.put(rarity.get(customItem), new ArrayList<>());
                }
                itemTableMap.get(rarity.get(customItem)).add(customItem);
            }
        }
    }

    public static enum ItemTable implements ItemTableProperty {
        knightarmour() {
            public List<String> adjustTableMeta(ItemMeta meta) {
                List<String> lore = new LinkedList<>();
                lore.add("§f§5-20% walk speed");

                return lore;
            }
        },
        legendaryAccessory() {
            public List<String> adjustTableMeta(ItemMeta meta) {
                List<String> lore = new LinkedList<>();
                lore.add("§r§cAccessory");
                lore.add("§r§6§lLegendary");

                return lore;
            }
        },
        mythicalAccessory() {
            public List<String> adjustTableMeta(ItemMeta meta) {
                List<String> lore = new LinkedList<>();
                lore.add("§r§cAccessory");
                lore.add("§5§kL§b§lMythical§5§kL");

                return lore;
            }
        },
        rareAccessory() {
            public List<String> adjustTableMeta(ItemMeta meta) {
                List<String> lore = new LinkedList<>();
                lore.add("§r§cAccessory");
                lore.add("§5Rare");

                return lore;
            }
        },
        commonAccessory() {
            public List<String> adjustTableMeta(ItemMeta meta) {
                List<String> lore = new LinkedList<>();
                lore.add("§r§cAccessory");
                lore.add("§r§eCommon");

                return lore;
            }
        },
        rareCosmetics() {
            public List<String> adjustTableMeta(ItemMeta meta) {
                List<String> lore = new LinkedList<>();
                lore.add("§7/cosmetics");
                lore.add("§5Rare");

                return lore;
            }
        },
        commonCosmetics() {
            public List<String> adjustTableMeta(ItemMeta meta) {
                List<String> lore = new LinkedList<>();
                lore.add("§7/cosmetics");
                lore.add("§r§eCommon");

                return lore;
            }
        },
        legendaryCosmetics() {
            public List<String> adjustTableMeta(ItemMeta meta) {
                List<String> lore = new LinkedList<>();
                lore.add("§7/cosmetics");
                lore.add("§r§6§lLegendary");

                return lore;
            }
        },
        mythicalCosmetics() {
            public List<String> adjustTableMeta(ItemMeta meta) {
                List<String> lore = new LinkedList<>();
                lore.add("§7/cosmetics");
                lore.add("§5§kL§b§lMythical§5§kL");
                return lore;
            }
        },
        assasinLoot() {
            public List<String> adjustTableMeta(ItemMeta meta) {

                return null;
            }

        }
    }


    public static ItemStack getNamedItem(Material material, String name, List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            meta = Bukkit.getItemFactory().getItemMeta(material);
        }
        meta.setDisplayName(name);


        meta.setLore(lore);

        item.setItemMeta(meta);

        return item;
    }

    public static ItemStack getNamedItem(Material material, String name, String... lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            meta = Bukkit.getItemFactory().getItemMeta(material);
        }
        meta.setDisplayName(name);

        List<String> itemLore = new LinkedList<>();
        Collections.addAll(itemLore, lore);
        meta.setLore(itemLore);

        item.setItemMeta(meta);

        return item;
    }

    public static ItemStack getNamedItem(ItemStack inputItem, String name, String... lore) {

        ItemStack item = inputItem.clone();
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            meta = Bukkit.getItemFactory().getItemMeta(inputItem.getType());
        }
        meta.setDisplayName(name);

        List<String> itemLore = new LinkedList<>();
        Collections.addAll(itemLore, lore);
        meta.setLore(itemLore);

        item.setItemMeta(meta);

        return item;
    }


    public static boolean isItemLegit(ItemStack item) {
        if (item == null) {
            return false;
        }

        if (item.getItemMeta() == null) {
            return false;
        }

        if (item.getItemMeta().getDisplayName() == null) {
            return false;
        }

        return true;
    }

    public static boolean itemHasLore(ItemStack item) {
        if (item == null) {
            return false;
        }

        if (item.getItemMeta() == null) {
            return false;
        }

        if (item.getItemMeta().getLore() == null) {
            return false;
        }

        return true;
    }

    public static int itemLoreLength(ItemStack item) {
        if (item == null) {
            return -1;
        }

        if (item.getItemMeta() == null) {
            return -1;
        }

        if (item.getItemMeta().getLore() == null) {
            return -1;
        }

        return item.getItemMeta().getLore().size();
    }

    public static CustomItem getRandomItemFromTable(ItemTable itemTable) {
        return itemTableMap.get(itemTable).get(random.nextInt(itemTableMap.get(itemTable).size()));
    }


    public static ItemStack getPlayerSkull(String playername) {
        ItemStack item = new ItemStack(Material.PLAYER_HEAD, 1, (short) 3);
        SkullMeta sm = (SkullMeta) item.getItemMeta();
        sm.setOwner(playername);

        item.setItemMeta(sm);

        return item;
    }


    public static ItemMeta setItemLore(CustomItem customItem, ItemMeta itemMeta) {
        List<String> oglore = new LinkedList<>();
        if (itemMeta.getLore() != null) {
            if (itemMeta.getLore().size() > 0) {
                oglore.addAll(itemMeta.getLore());
            }

        }
        List<String> newLore = new LinkedList<>();
        newLore.addAll(rarity.get(customItem).adjustTableMeta(itemMeta));
        newLore.addAll(oglore);
        itemMeta.setLore(newLore);

        return itemMeta;

    }

    public static ItemStack cutLore(ItemStack item, int amount) {

        LinkedList<String> newlore = new LinkedList<>();

        if (item.getItemMeta().getLore() != null) {
            newlore.addAll(item.getItemMeta().getLore());
        }


        for (int i = 0; i < amount; i++) {
            newlore.remove(0);
        }

        ItemMeta itemMeta = item.getItemMeta();

        itemMeta.setLore(newlore);
        item.setItemMeta(itemMeta);

        return item;

    }

    public static ItemStack truncateLore(ItemStack item, int amount) {

        LinkedList<String> newlore = new LinkedList<>();

        if (item.getItemMeta().getLore() != null) {
            newlore.addAll(item.getItemMeta().getLore());
        }
        int size = newlore.size();

        for (int i = size - 1; i >= size - amount; i--) {
            newlore.remove(i);
        }

        ItemMeta itemMeta = item.getItemMeta();

        itemMeta.setLore(newlore);
        item.setItemMeta(itemMeta);

        return item;

    }


    public static ItemStack replaceItemLore(ItemStack item, List<String> newLore) {


        ItemMeta itemMeta = item.getItemMeta();

        itemMeta.setLore(newLore);
        item.setItemMeta(itemMeta);

        return item;

    }

    public static ItemStack setItemLore(ItemStack item, List<String> newLore) {

        if (item.getItemMeta().getLore() != null) {
            newLore.addAll(item.getItemMeta().getLore());
        }

        ItemMeta itemMeta = item.getItemMeta();

        itemMeta.setLore(newLore);
        item.setItemMeta(itemMeta);

        return item;

    }

    public void save() {

        for (Map.Entry<String, ItemStack> entry : savedItems.entrySet()) {
            ItemStack[] contents = new ItemStack[1];
            contents[0] = entry.getValue();
            main.getConfig().set("customItem." + entry.getKey(), contents);
        }

        main.saveConfig();
    }

    public boolean checkItemName(String customItem, ItemStack itemstack) {
        if (itemstack == null) {
            return false;
        }

        if (itemstack.getItemMeta() == null) {
            return false;
        }

        if (itemstack.getItemMeta().getDisplayName() == null) {
            return false;
        }
        return itemstack.getItemMeta().getDisplayName().equals(customItem);
    }

    public String getDisplayName(ItemStack itemStack) {
        return PlainTextComponentSerializer.plainText().serialize(itemStack.displayName());

    }

    public boolean checkItemName(ItemStack customItem, ItemStack itemstack) {
        if (itemstack == null) {
            return false;
        }

        if (itemstack.getItemMeta() == null) {
            return false;
        }

        if (itemstack.getItemMeta().getDisplayName() == null) {
            return false;
        }
        return itemstack.getItemMeta().getDisplayName().equals(customItem.getItemMeta().getDisplayName());
    }

    public void restore() {


        if (!main.getConfig().contains("customItem")) {
            return;
        }

        main.getConfig().getConfigurationSection("customItem").getKeys(false).forEach(key -> {


            savedItems.put(key, ((List<ItemStack>) main.getConfig().get("customItem." + key)).toArray(new ItemStack[0])[0]);
        });

        main.getConfig().set("customItem", null);


        for (CustomItem customItem : CustomItem.values()) {

            itemNames.put(customItem.toString(), customItem.getItem().getItemMeta().getDisplayName());
            itemStrings.put(customItem.getItem().getItemMeta().getDisplayName(), customItem.toString());

        }
        for (String string : savedItems.keySet()) {
            if (savedItems.get(string).getItemMeta() != null) {
                itemNames.put(string, savedItems.get(string).getItemMeta().getDisplayName());
                itemStrings.put(savedItems.get(string).getItemMeta().getDisplayName(), string);
            }
        }

    }


    public ItemStack getCustomItem(String name) {
        if (savedItems.containsKey(name)) {
            return hidePotion(savedItems.get(name).clone());
        }
        //if (item)
        for (CustomItem customItem : CustomItem.values()) {
            if (customItem.toString().equalsIgnoreCase(name)) {
                return hidePotion(customItem.getItem());
            }
        }

        return null;
    }

    public ItemStack getNumberItem(ItemStack item, int amount) {
        item.setAmount(amount);
        return item;
    }


    public ItemStack hidePotion(ItemStack item) {
        if (item.getType() == Material.POTION) {
            PotionMeta potionMeta = (PotionMeta) item.getItemMeta();
            potionMeta.addItemFlags(ItemFlag.HIDE_POTION_EFFECTS);
            item.setItemMeta(potionMeta);
        }
        return item;
    }

    public static void addLore(ItemStack item, String... lore) {
        ItemMeta itemMeta;
        if (item.getItemMeta() == null) {
            itemMeta = Bukkit.getItemFactory().getItemMeta(item.getType());
        } else {
            itemMeta = item.getItemMeta();
        }
        LinkedList<String> newLore = new LinkedList<>();
        if (itemMeta.getLore() != null) {
            newLore.addAll(itemMeta.getLore());
        }
        for (int i = 0; i < lore.length; i++) {
            newLore.add(lore[i]);
        }
        itemMeta.setLore(newLore);
        item.setItemMeta(itemMeta);


    }

    public void givePlayerItem(Player player, ItemStack item) {
        if (player.getInventory().firstEmpty() == -1) {

            player.getWorld().dropItem(player.getLocation(), item);

        } else {


            player.getInventory().addItem(item);


        }
    }

    public String getCustomItemStringFromDisplay(String name) {
        if (itemStrings.containsKey(name)) {
            return itemStrings.get(name);
        }
        //    for (String string : savedItems.keySet()) {
        ////      if (savedItems.get(string).getItemMeta().getDisplayName().equals(name)) {
        //           return string;
        ////       }
        //   }
        // for (CustomItem customItem : CustomItem.values()) {
        //     if (customItem.getItemName().equalsIgnoreCase(name)) {
        //         return customItem.toString();
        //      }
        //   }

        return null;
    }

    public ItemStack getCustomItemFromDisplay(String name) {

        if (itemStrings.containsKey(name)) {
            return savedItems.get(itemStrings.get(name));
        }
        //     for (ItemStack item : savedItems.values()) {
        //        if (item.getItemMeta().getDisplayName().equals(name)) {
        //           return hidePotion(item.clone());
        //       }
        //     }
        //     for (CustomItem customItem : CustomItem.values()) {
        //         if (customItem.getItemName().equalsIgnoreCase(name)) {
        //            return hidePotion(customItem.getItem());
        //        }
        //  }

        return null;
    }

}

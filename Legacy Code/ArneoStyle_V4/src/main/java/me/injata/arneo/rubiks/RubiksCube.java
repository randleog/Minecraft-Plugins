package me.injata.arneo.rubiks;

import me.injata.arneo.Main;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;

public class RubiksCube implements Listener, CommandExecutor {

    private Main main;

    private HashMap<String, RubiksSimulator> cubes;

    public RubiksCube(Main main) {
        this.main = main;
        cubes = new HashMap<>();

    }


    @EventHandler
    public void solve(PlayerInteractEvent e) {

        if (!e.getPlayer().getInventory().getItemInMainHand().getType().equals(Material.PLAYER_HEAD)) {
            return;
        }
        if (!main.isRightClick(e)) {
            return;
        }
        if (e.getPlayer().getInventory().getItemInMainHand().getItemMeta() == null) {
            return;
        }
        if (!e.getPlayer().getInventory().getItemInMainHand().getItemMeta().getDisplayName().equals(main.getCustomItems().getCustomItem("rubikscube").getItemMeta().getDisplayName())) {
            return;
        }
        if (e.getPlayer().getInventory().getItemInMainHand().getItemMeta().getLore() == null) {
            return;
        }


        Location location = e.getPlayer().getLocation();
        e.getPlayer().playSound(location, Sound.BLOCK_WOODEN_BUTTON_CLICK_ON, 30, 1);

        scrambleCube(e.getPlayer().getInventory().getItemInMainHand());

        chatCube(e.getPlayer());
    }


    public void chatCube(Player player) {

        TextComponent cube = new TextComponent(getRubiksChat(player.getItemInHand()));


        TextComponent r = new TextComponent("\n§cRed ");
        r.setClickEvent(new net.md_5.bungee.api.chat.ClickEvent(net.md_5.bungee.api.chat.ClickEvent.Action.RUN_COMMAND, "/rubiks R"));
        r.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder("§cmove red face").create()));

        TextComponent g = new TextComponent("§aGreen ");
        g.setClickEvent(new net.md_5.bungee.api.chat.ClickEvent(net.md_5.bungee.api.chat.ClickEvent.Action.RUN_COMMAND, "/rubiks G"));
        g.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder("§gmove green face").create()));

        TextComponent b = new TextComponent("§bBlue ");
        b.setClickEvent(new net.md_5.bungee.api.chat.ClickEvent(net.md_5.bungee.api.chat.ClickEvent.Action.RUN_COMMAND, "/rubiks B"));
        b.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder("§bmove blue face").create()));

        TextComponent w = new TextComponent("§fWhite ");
        w.setClickEvent(new net.md_5.bungee.api.chat.ClickEvent(net.md_5.bungee.api.chat.ClickEvent.Action.RUN_COMMAND, "/rubiks W"));
        w.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder("§fmove white face").create()));

        TextComponent y = new TextComponent("§eYelow ");
        y.setClickEvent(new net.md_5.bungee.api.chat.ClickEvent(net.md_5.bungee.api.chat.ClickEvent.Action.RUN_COMMAND, "/rubiks Y"));
        y.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder("§emove yellow face").create()));

        TextComponent o = new TextComponent("§6Orange ");
        o.setClickEvent(new net.md_5.bungee.api.chat.ClickEvent(net.md_5.bungee.api.chat.ClickEvent.Action.RUN_COMMAND, "/rubiks O"));
        o.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder("§6move orange face").create()));
        player.spigot().sendMessage(cube, r, g, b, w, y, o);
    }

    public void scrambleCube(ItemStack itemStack) {
        if (!(itemStack.getItemMeta().getLore().get(0).contains("Scrambled") || !cubes.containsKey(itemStack.getItemMeta().getLore().get(0)))) {
            return;
        }

        RubiksSimulator simulator = new RubiksSimulator();
        simulator.scramble(RubiksScrambler.generateScramble());
        String cube = simulator.getCube();
        String[] layers = cube.split("\n");

        String code = "§0" + UUID.randomUUID().toString();
        cubes.put(code, simulator);


        List<String> lore = new LinkedList<>();
        lore.add(code);
        for (int i = 0; i < layers.length; i++) {
            lore.add(layers[i]);

        }

        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
    }


    public void updateCubeLore(ItemStack itemStack) {
        scrambleCube(itemStack);
        String code = itemStack.getItemMeta().getLore().get(0) + "";


        String[] layers = getRubiksChat(itemStack).split("\n");


        List<String> lore = new LinkedList<>();
        lore.add(code);
        lore.addAll(Arrays.asList(layers));

        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length < 1) {
            return false;
        }
        Player player = Bukkit.getPlayer(sender.getName());
        if (player.getInventory().getItemInMainHand() == null) {
            return false;
        }
        if (player.getInventory().getItemInMainHand().getItemMeta() == null) {
            return false;
        }

        if (!player.getInventory().getItemInMainHand().getItemMeta().getDisplayName().equals(main.getCustomItems().getCustomItem("rubikscube").getItemMeta().getDisplayName())) {
            return false;
        }
        if (player.getInventory().getItemInMainHand().getItemMeta().getLore() == null) {
            return false;
        }
        if (player.getInventory().getItemInMainHand().getItemMeta().getLore().size() < 1) {
            return false;
        }
        scrambleCube(player.getItemInHand());
        cubes.get(player.getItemInHand().getItemMeta().getLore().get(0)).move(args[0]);
        updateCubeLore(player.getItemInHand());
        chatCube(player);


        return true;
    }


    public String getRubiksChat(ItemStack item) {
        String code = item.getItemMeta().getLore().get(0);

        RubiksSimulator simulator = cubes.get(code);



        String output = simulator.getCube()
                .replace("1","")
                .replace("2","")
                .replace("3","")
                .replace("4","")
                .replace("5","")
                .replace("6","")
                .replace("7","")
                .replace("8","")
                .replace("9","")
                .replace("0","")
                .replace("Y", "§e■")
                .replace("R", "§c■")
                .replace("B", "§b■")
                .replace("W", "§f■")
                .replace("G", "§a■")
                .replace("O", "§6■")
                .replace(" | ", "")
                .replace("|  ", "")
                .replace("| ", "")
                .replace("|", "");

        return output;

    }
}

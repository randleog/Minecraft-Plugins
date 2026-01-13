package me.injata.arneo.combat;

import me.injata.arneo.Main;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.Server;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.event.Listener;
import org.bukkit.plugin.RegisteredServiceProvider;

import java.util.HashMap;
import java.util.Locale;
import java.util.UUID;

import static org.bukkit.Bukkit.getServer;

public class Bounty implements Listener, CommandExecutor {
    private static final String IS_INT_REGEX = "^-?\\d+$";
    HashMap<String, Integer> bounties;
    private ConsoleCommandSender console;
    private static final int MIN_BOUNTY = 50;
    private Main main;

    public Bounty(Main main) {
        console = Bukkit.getServer().getConsoleSender();
        this.main = main;
        bounties = new HashMap<>();
    }

    public int getPlayerBounty(String player) {

        if (!bounties.containsKey(player)) {
            return 0;
        }
        return bounties.get(player);
    }

    public void clearBounty(String player) {
        bounties.remove(player);
    }


    @Override
    public boolean onCommand(CommandSender commandSender, Command command, String s, String[] strings) {

        if (!s.equalsIgnoreCase("bounty")) {
            return false;
        }
        if (!(strings.length >1)) {
            return false;
        }
        if (!(strings[1].matches(IS_INT_REGEX))) {
            return false;
        }

        if (getServer().getPlayer(strings[0]) ==null) {
            commandSender.sendMessage("§cthat player is not online");
            return true;

        }
        if (Integer.parseInt(strings[1]) < MIN_BOUNTY) {
            commandSender.sendMessage("§cbounty must be at least $" + MIN_BOUNTY);
            return true;
        }

        if (!(main.getEconomy().getBalance(commandSender.getName()) > Integer.parseInt(strings[1]))) {
            commandSender.sendMessage("§cyou dont have enough money");
            return true;
        }

        String name = Bukkit.getPlayer(strings[0]).getName();


        if (!bounties.containsKey(name)) {
            Bukkit.broadcastMessage("§c§l" + commandSender.getName() + " bounty of $" + strings[1] + " on " + name);
            bounties.put(name,Integer.parseInt(strings[1]) );


        } else {
            bounties.put(name,     bounties.get(name) + Integer.parseInt(strings[1]));
            Bukkit.broadcastMessage("§c§l" + commandSender.getName() + " bounty of $" + strings[1] + " on " + name + " (" + bounties.get(name) + ")");

        }
        main.takePlayerMoney(commandSender.getName(), Integer.parseInt(strings[1]));
        main.applySidebar(strings[0]);
        return true;
    }
}

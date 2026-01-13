package me.injata.arneo.admin;

import me.injata.arneo.Main;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static org.bukkit.Bukkit.getServer;

public class ReportHandler implements CommandExecutor {
    private Main main;

    private HashMap<UUID, HashMap<UUID, String[]>> reports;//  report format: reported original name, reporter original name, time or report, report

    public ReportHandler(Main main) {
        reports = new HashMap<>();
        this.main = main;
    }

    public HashMap<UUID, String[]> getReports(String player) {
        return reports.getOrDefault(Bukkit.getOfflinePlayer(player).getUniqueId(), null);
    }

    public void clearReports(String player) {
        reports.remove(Bukkit.getOfflinePlayer(player).getUniqueId());
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (args.length < 2) {
            return false;
        }

        if ((getServer().getPlayer(args[0]) == null)) {
            sender.sendMessage("that player is offline");
            return true;

        }

        if (!reports.containsKey(Bukkit.getPlayer(args[0]).getUniqueId())) {
            reports.put(Bukkit.getPlayer(args[0]).getUniqueId(), new HashMap<>());
        }
        DateTimeFormatter dtfTime = DateTimeFormatter.ofPattern("HH:mm:ss");
        LocalTime localTime = LocalTime.now();

        DateTimeFormatter dtfDate = DateTimeFormatter.ofPattern("uuuu/MM/dd");
        LocalDate localDate = LocalDate.now();

        String[] report = new String[]{args[0], sender.getName(), dtfDate.format(localDate) + " - " + dtfTime.format(localTime), ""};

        for (int i = 1; i < args.length; i++) {
            args[i]=args[i].replace(",","");
            args[i]=args[i].replace(".","");
            args[i]=args[i].replace("!","");
            if (args[i].matches("^[a-zA-Z0-9]*$") ) {
                report[3] = report[3] + " " + args[i];
            }
        }

        reports.get(Bukkit.getPlayer(args[0]).getUniqueId()).put(Bukkit.getPlayer(sender.getName()).getUniqueId(), report);

        for (Player player : Bukkit.getServer().getOnlinePlayers()) {
            if (player.isOp()) {
                player.sendMessage(sender.getName() + " player report against: " + args[0]);
            }
        }


        return true;

    }
}

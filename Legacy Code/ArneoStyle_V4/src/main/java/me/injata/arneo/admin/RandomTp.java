package me.injata.arneo.admin;

import org.bukkit.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Random;

public class RandomTp implements CommandExecutor {


    private Random random = new Random();

    public RandomTp() {

    }


    @Override
    public boolean onCommand(CommandSender commandSender, Command command, String s, String[] strings) {
        if (!commandSender.isOp()) {
            return false;
        }

        if (!(strings.length > 0)) {
            return false;
        }


        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "tp " + strings[0] + " " + getRandomLocationString(Bukkit.getPlayer(strings[0]).getWorld()));


        return true;
    }


    public Location getRandomLocation(Player player) {
        return new Location(player.getWorld(), 0, 0, 0);
    }

    int x1 = -193;
    int z1 = -117;
    int x2 = -15;//the higher number
    int z2 = 47;//the higher number
    int y = 65;


    private boolean checkLocation(Location location) {

        for (int i = 0; i < 50; i++) {
            if (location.getBlock().getType() != Material.AIR) {
                return false;
            }
            location.add(0,1,0);
        }

        return true;
    }

    public String getRandomLocationString(World world) {



        int randX = (int) ((Math.random() * (x2 - x1)) + x1);
        int randZ = (int) ((Math.random() * (z2 - z1)) + z1);
        Location location = world.getBlockAt(randX, y, randZ).getLocation();
        while (!checkLocation(location)) {
            randX = (int) ((Math.random() * (x2 - x1)) + x1);
            randZ = (int) ((Math.random() * (z2 - z1)) + z1);

            location = world.getBlockAt(randX, y, randZ).getLocation();
        }



        return randX + " " + y + " " +  randZ ;
    }
}

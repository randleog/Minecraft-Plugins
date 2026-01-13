package me.injata.arneo.admin;

import me.injata.arneo.Main;
import org.bukkit.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Snowball;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.UUID;

import static org.bukkit.Bukkit.getServer;


public class CopySmaller implements Listener, CommandExecutor {

    private Main main;
    public CopySmaller(Main main) {
        this.main = main;
    }

    private HashMap<UUID, Integer[]> playerPositions = new HashMap<>();

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.isOp()) {
            return true;
        }

        if (!cmd.getName().equalsIgnoreCase("copysmaller")) {
            return false;
        }
        if (args.length < 3) {
            return false;
        }
        float sx = Float.parseFloat(args[0]);
        float sy = Float.parseFloat(args[1]);
        float sz = Float.parseFloat(args[2]);



        if (playerPositions.get(Bukkit.getPlayer(sender.getName()).getUniqueId()) == null) {
            sender.sendMessage("§6no area selected");
            return true;

        }

        Integer[] curpositions = playerPositions.get(Bukkit.getPlayer(sender.getName()).getUniqueId());
        int wx = Math.abs(curpositions[0]-curpositions[3]);
        int wy =  Math.abs(curpositions[1]-curpositions[4]);
        int wz = Math.abs(curpositions[2]-curpositions[5]);
        Location location1 = Bukkit.getPlayer(sender.getName()).getLocation();
        Location location2 = Bukkit.getPlayer(sender.getName()).getWorld().getBlockAt(curpositions[0],curpositions[1],curpositions[2]).getLocation();
        int signX = -(int)Math.signum(curpositions[0]-curpositions[3]);
        int signY = -(int)Math.signum(curpositions[1]-curpositions[4]);
        int signZ = -(int)Math.signum(curpositions[2]-curpositions[5]);
        for (int x = 0; x < (int)(wx*sx); x++ ) {
            for (int y = 0; y < (int)(wy*sy); y++) {
                for (int z = 0; z < (int)(wz*sz); z++) {
                    Material type = location2.clone().add((x/sx)*signX,(y/sy)*signY,(z/sz)*signZ).getBlock().getType();
                    location1.getBlock().getLocation().add(x,y,z).getBlock().setType(type);
                }
            }
        }

        return true;



    }
    public boolean isRightClick(PlayerInteractEvent e) {
        return (e.getAction().equals(Action.RIGHT_CLICK_BLOCK));
    }
    public boolean isLeftClick(PlayerInteractEvent e) {
        return (e.getAction().equals(Action.LEFT_CLICK_BLOCK));
    }
    @EventHandler
    public void copySmallerClicks(PlayerInteractEvent event) {

        if (event.getClickedBlock() == null) {
            return;
        }
        if (event.getPlayer().getInventory().getItemInMainHand().getItemMeta() == null) {

            return;
        }

        if (!event.getPlayer().getInventory().getItemInMainHand().getItemMeta().getDisplayName().equals(main.getCustomItems().getCustomItem("copysmaller").getItemMeta().getDisplayName())) {
            return;
        }
        event.setCancelled(true);
        Integer[] curpositions = playerPositions.getOrDefault(event.getPlayer().getUniqueId(),new Integer[]{0,0,0,0,0,0});
        if (isRightClick(event)) {
            event.getPlayer().sendMessage("§6Second position set");
         curpositions[3] = event.getClickedBlock().getLocation().getBlockX();
            curpositions[4] = event.getClickedBlock().getLocation().getBlockY();
            curpositions[5] = event.getClickedBlock().getLocation().getBlockZ();
        } else if (isLeftClick(event)) {
            event.getPlayer().sendMessage("§6First position set");
            curpositions[0] = event.getClickedBlock().getLocation().getBlockX();
            curpositions[1] = event.getClickedBlock().getLocation().getBlockY();
            curpositions[2] = event.getClickedBlock().getLocation().getBlockZ();
        }
        playerPositions.put(event.getPlayer().getUniqueId(), curpositions);
        event.getPlayer().sendMessage("§6x:" + curpositions[0] + " y:" + curpositions[1] + " z:" + curpositions[2] + " x2:" + curpositions[3] + " y2:" + curpositions[4] + " z2:" + curpositions[5]);
        event.getPlayer().sendMessage("§6" + (Math.abs(curpositions[0]-curpositions[3])+1) + " x " + (Math.abs(curpositions[1]-curpositions[4])+1) + " x " + (Math.abs(curpositions[2]-curpositions[5])+1));
        event.getPlayer().sendMessage("§6(" + (Math.abs(curpositions[0]-curpositions[3])+1) *  (Math.abs(curpositions[1]-curpositions[4])+1)* (Math.abs(curpositions[2]-curpositions[5])+1) + " blocks)");
        event.setCancelled(true);





    }
}

package me.injata.arneo;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;

public class RunningJump implements Listener {

    private HashMap<String, Long> timeouts = new HashMap<>();

    @EventHandler
    public void onClickBlock(PlayerInteractEvent e) {
   //     e.getPlayer().sendMessage("pitch: " + e.getPlayer().getPitch() + " yaw: " + e.getPlayer().getYaw());

        if (e.getAction().equals(Action.RIGHT_CLICK_AIR)) {
            long currentTime = System.currentTimeMillis();
        //    e.getPlayer().sendMessage(e.getPlayer().getPitch() + "  " + (currentTime-timeouts.getOrDefault(e.getPlayer().getUniqueId().toString(), 0L)));
            if (e.getPlayer().getPitch() < -35f) {


                if (currentTime-timeouts.getOrDefault(e.getPlayer().getUniqueId().toString(), 0L) > 4000) {
                    timeouts.put(e.getPlayer().getUniqueId().toString(), currentTime);
                } else {
                    return;
                }
                Vector curVel=e.getPlayer().getVelocity();
                e.getPlayer().setVelocity(new Vector(curVel.getX()*2f, curVel.getY()+0.1, curVel.getZ()*2f));
                e.getPlayer().sendMessage("running jump");
            }
        }

    }


}


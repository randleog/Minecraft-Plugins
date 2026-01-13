package me.injata.arneo.combat;


import me.injata.arneo.Main;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByBlockEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.util.ArrayList;

/**
 * @author Keryn
 * additional: Injata
 */

public final class CrouchBarriers implements Listener {


    private Main main;
    public CrouchBarriers(Main main) {
        this.main = main;
    }

    private ArrayList<Location> barriers = new ArrayList<>();

    @EventHandler
    public void onSneak(PlayerToggleSneakEvent e) {

        Player p = e.getPlayer();


        if (!p.isSneaking()) {
            if (p.getLocation().getBlock().getRelative(BlockFace.SELF).getType() == Material.POLISHED_BLACKSTONE_PRESSURE_PLATE) {



                Location location = p.getLocation().add(0, 1, 0);
                Block b = location.getBlock();

                Bukkit.getScheduler().scheduleSyncDelayedTask(main, () -> {
                            p.setVelocity(p.getLocation().getDirection().multiply(0.4));
                            p.setVelocity(new Vector(p.getVelocity().getX(), 0, p.getVelocity().getZ()));
                }, 3L);

                barriers.add(location);


                b.setType(Material.BARRIER);

                Bukkit.getScheduler().scheduleSyncDelayedTask(main, () -> {

                    b.setType(Material.AIR);
                    barriers.remove(location);

                }, 5L);



            }
        }


    }

    @EventHandler
    public void onDamage(EntityDamageEvent e) {
      if(e.getCause() == EntityDamageEvent.DamageCause.SUFFOCATION) {
          e.setCancelled(true);
      }
    }






    public void onDisable() {
        for (Location barrierLocation : barriers) {
            barrierLocation.getBlock().setType(Material.AIR);
        }

    }
}
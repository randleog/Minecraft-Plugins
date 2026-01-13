package me.injata.arneo.combat;

import me.injata.arneo.Main;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerAnimationEvent;
import org.bukkit.event.player.PlayerAnimationType;
import org.bukkit.*;

import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.type.GlassPane;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;

/**
 * @author Keryn
 * additional: Injata
 */
public class GlassBreaker implements Listener {

    private Main main;

    public GlassBreaker(Main main) {
        this.main = main;
    }

    private ArrayList<Location> glass = new ArrayList<>();

    @EventHandler
    public void onPlayerAnimation(PlayerAnimationEvent e) {

        Player p = e.getPlayer();

        if (!e.getAnimationType().equals(PlayerAnimationType.ARM_SWING)) {

        } else {

            Block b = e.getPlayer().getTargetBlock(null, 4);
            Location loc = b.getLocation();


            if (b.getType() == Material.AIR || !p.getGameMode().equals(GameMode.ADVENTURE)) {
                return;
            }
            if (b.getType().equals(Material.GRAY_STAINED_GLASS_PANE)) {


                b.setType(Material.AIR);
                p.playSound(loc, Sound.BLOCK_GLASS_BREAK, 2, 1);
                p.getWorld().spawnParticle(Particle.ITEM_CRACK, loc, 9, 0.3, 0.5, 0.3, 0.1, new ItemStack(Material.BLACK_STAINED_GLASS));
                glass.add(loc);
                Bukkit.getScheduler().scheduleSyncDelayedTask(main, () -> {

                    //   Bukkit.dispatchCommand(main.getConsole(),"execute in minecraft:world_old run setblock " + loc.getBlockX() + " " + loc.getBlockY() + " " + loc.getBlockZ() + " minecraft:gray_stained_glass_pane");
                    loc.getBlock().setType(Material.GRAY_STAINED_GLASS_PANE);
                    updateGlass(loc);
                    updateGlass(loc.clone().add(1,0,0));
                    updateGlass(loc.clone().add(0,1,0));
                    updateGlass(loc.clone().add(0,0,1));
                    updateGlass(loc.clone().add(-1,0,0));
                    updateGlass(loc.clone().add(0,-1,0));
                    updateGlass(loc.clone().add(0,0,-1));

                    //  b.getState().update();
                    glass.remove(loc);

                }, 300L);

            }

        }

    }
    //north = -z

    private void updateGlass(Location location) {
        if (location.getBlock().getType() != Material.GRAY_STAINED_GLASS_PANE) {
            return;
        }
        GlassPane pane = (GlassPane) location.getBlock().getBlockData();
        if (location.clone().add(0,0,-1).getBlock().getType() !=Material.AIR) {
            pane.setFace(BlockFace.NORTH, true);
        }
        if (location.clone().add(0,0,1).getBlock().getType() !=Material.AIR) {
            pane.setFace(BlockFace.SOUTH, true);
        }
        if (location.clone().add(1,0,0).getBlock().getType() !=Material.AIR) {
            pane.setFace(BlockFace.EAST, true);
        }
        if (location.clone().add(-1,0,0).getBlock().getType() !=Material.AIR) {
            pane.setFace(BlockFace.WEST, true);
        }

        location.getBlock().setBlockData(pane);
        location.getBlock().getState().update();
    }


    public void onDisable() {
        for (Location barrierLocation : glass) {
            Bukkit.dispatchCommand(main.getConsole(), "execute in minecraft:world_old run setblock " + barrierLocation.getBlockX() + " " + barrierLocation.getBlockY() + " " + barrierLocation.getBlockZ() + " minecraft:gray_stained_glass_pane");
        }

    }
}

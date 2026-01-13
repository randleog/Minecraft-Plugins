package me.injata.arneo.combat;

import me.injata.arneo.itemstuff.CustomItems;
import me.injata.arneo.Main;
import me.injata.arneo.timerewards.TimedReward;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Objects;

public class AssasinSkills implements Listener {


    public HashMap<String, Long> hideTimes;

    public HashMap<String, Long> sneakTimes;


    private Main main;

    private TimedReward pickpocket;
    public AssasinSkills(Main main) {
        hideTimes = new HashMap<>();
        sneakTimes = new HashMap<>();
        pickpocket = new TimedReward(main);

        this.main = main;

    }


    public HashMap<String, ItemStack[]> armorsave = new HashMap<String, ItemStack[]>();



    @EventHandler
    public void hide(PlayerToggleSneakEvent e) {

        //cancel hide if in duel
        if (main.getDuelHandler().isPlayerInDuel(e.getPlayer().getUniqueId())) {
            return;
        }

        if (e.isSneaking()) {
            Long time = System.currentTimeMillis();

            sneakTimes.put(e.getPlayer().getName(), time);
            if (main.isInCombat(e.getPlayer())) {
                return;
            }
            hideTimes.put(e.getPlayer().getName(),time);


            double sneakTime = 5;
            if (e.getPlayer().getEquipment().getChestplate() != null) {
                if (e.getPlayer().getEquipment().getChestplate().getItemMeta() != null) {

                        if (e.getPlayer().getEquipment().getChestplate().getItemMeta().getDisplayName().equals(ChatColor.RESET + "" + ChatColor.DARK_PURPLE + "Cloak of Secrecy")) {
                            sneakTime = sneakTime / 2;
                        }

                }
            }
            if (e.getPlayer().getEquipment().getLeggings() != null) {
                if (e.getPlayer().getEquipment().getLeggings().getItemMeta() != null) {

                        if (e.getPlayer().getEquipment().getLeggings().getItemMeta().getDisplayName().equals(ChatColor.RESET + "" + ChatColor.DARK_PURPLE + "Leggings of Secrecy")) {
                            sneakTime = sneakTime / 2;
                        }

                }
            }

            if (main.getAccessoryBag().playerHasAccessory(e.getPlayer(), CustomItems.CustomItem.ringofshadows.getItemName())) {
                sneakTime = sneakTime / 2;
            }

            double finalSneakTime = sneakTime;


            new BukkitRunnable() {

                @Override
                public void run() {
                    if (!Objects.equals(hideTimes.get(e.getPlayer().getName()), time)) {
                        return;
                    }

                    if (main.isInCombat(e.getPlayer())) {
                        if (e.getPlayer().hasPotionEffect(PotionEffectType.INVISIBILITY)) {
                            e.getPlayer().removePotionEffect(PotionEffectType.INVISIBILITY);

                            e.getPlayer().getInventory().setArmorContents(armorsave.get(e.getPlayer().getName()));
                        }
                        return;
                    }
                    Long time = hideTimes.get(e.getPlayer().getName());

                    if (!(time == 0) && System.currentTimeMillis() - sneakTimes.get(e.getPlayer().getName()) > finalSneakTime * 800 && e.getPlayer().isSneaking()) {
                        main.getCosmetics().smokeEffect(e.getPlayer());
                        e.getPlayer().addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 900000, 1));
                        armorsave.put(e.getPlayer().getName(), e.getPlayer().getInventory().getArmorContents());
                        e.getPlayer().getInventory().setArmorContents(getHideArmor());



                    }

                }
            }.runTaskLater(main, (int) (sneakTime * 20));

        } else {

            hideTimes.put(e.getPlayer().getName(), System.currentTimeMillis());
            if (e.getPlayer().hasPotionEffect(PotionEffectType.INVISIBILITY)) {
                e.getPlayer().removePotionEffect(PotionEffectType.INVISIBILITY);
                e.getPlayer().getInventory().setArmorContents(armorsave.get(e.getPlayer().getName()));
            }

        }

    }


   public ItemStack[] getHideArmor() {

        ItemStack[] stack = new ItemStack[4];
        for (int i = 0; i < stack.length; i++) {
           ItemStack item = new ItemStack(Material.AIR);
            stack[i] = item;
        }
        return stack;
    }


   // @EventHandler
   // public void playerInteract(PlayerInteractEvent e) {
     //   if (e.getAction() != Action.RIGHT_CLICK_BLOCK) {
     //       return;
      //  }
      //  Block block = e.getClickedBlock();
        //if (block.getType() == Material.TRIPWIRE_HOOK) {
       //     e.getPlayer().setVelocity(new Vector(0, 1.05, 0));
          //  e.getPlayer().setVelocity(e.getPlayer().getLocation().getDirection().multiply(2).setY(1));

      //  }


    //}

    private boolean isOnBlock(Player player, Material material) {
        if (player.getLocation().add(0, -1, 0).getBlock().getType() == material) {
            return true;
        }
        if (player.getLocation().add(1, -1, 0).getBlock().getType() == material) {
            return true;
        }
        if (player.getLocation().add(-1, -1, 0).getBlock().getType() == material) {
            return true;
        }
        if (player.getLocation().add(0, -1, 1).getBlock().getType() == material) {
            return true;
        }
        if (player.getLocation().add(0, -1, -1).getBlock().getType() == material) {
            return true;
        }

        //diagonal
        if (player.getLocation().add(1, -1, 1).getBlock().getType() == material) {
            return true;
        }
        if (player.getLocation().add(1, -1, -1).getBlock().getType() == material) {
            return true;
        }
        if (player.getLocation().add(-1, -1, 1).getBlock().getType() == material) {
            return true;
        }
        if (player.getLocation().add(-1, -1, -1).getBlock().getType() == material) {
            return true;
        }
        return false;
    }


    public void cancelHide(Player player) {
        hideTimes.put(player.getName(), System.currentTimeMillis());
        if (player.hasPotionEffect(PotionEffectType.INVISIBILITY)) {
            player.removePotionEffect(PotionEffectType.INVISIBILITY);
            player.getInventory().setArmorContents(armorsave.get(player.getName()));
        }
    }


    @EventHandler
    public void arrowhit(ProjectileHitEvent e) {

        if (e.getEntityType() == EntityType.ARROW) {

            Arrow a = (Arrow)e.getEntity();
            a.remove();
        }
    }

    @EventHandler
    public void bow(EntityShootBowEvent e) {
        if (!(e.getEntity() instanceof Player)) {
            return;
        }
        if (main.isSafe((Player) e.getEntity())) {
            e.setCancelled(true);

        }

    }

    @EventHandler
    public void onFallDamage(EntityDamageEvent e) {

        if (!(e.getEntity() instanceof Player)) {
            return;
        }


        cancelHide(((Player) e.getEntity()).getPlayer());

        if (!e.getCause().equals(EntityDamageEvent.DamageCause.FALL)) {
            return;
        }


        Player faller = (Player) e.getEntity();


        if (isOnBlock(faller, Material.HAY_BLOCK)) {
            e.setCancelled(true);
            faller.sendMessage("§6Landed in hay!");
            return;
        } else
        if (isOnBlock(faller, Material.WHITE_WOOL)) {
            e.setDamage(e.getDamage()/2);
            faller.sendMessage("§6Landed on wool! -50% damage");
            return;
        }


        if (main.isDoingParkour(faller.getName())) {
            return;
        }
        if (main.getDuelHandler().isPlayerInDuel(faller.getUniqueId())) {
            return;
        }

        double bonus = 1.0;

        if (main.getAccessoryBag().playerHasAccessory(faller.getPlayer(), CustomItems.CustomItem.horseshoe.getItemName())) {
            bonus = bonus * 0.9;
        }


        if (faller.isSneaking() && sneakTimes.containsKey(faller.getName())) {
            if (main.getAccessoryBag().playerHasAccessory(faller,CustomItems.CustomItem.feathertotem.getItemName())) {
                e.setDamage(0);
                faller.sendMessage("§cRolled. Light as a feather!");
            }else if (main.getCustomItems().checkItemName(CustomItems.CustomItem.bootsofgrace.getItem(), faller.getEquipment().getBoots())) {
                perfectFall(e, bonus, faller);
            } else if (System.currentTimeMillis() - sneakTimes.get(faller.getName()) < 75) {
                perfectFall(e, bonus, faller);
            } else if (System.currentTimeMillis() - sneakTimes.get(faller.getName()) < 10000) {
                int ankletTier = main.getAccessoryBag().getAccessoryProfile(faller.getUniqueId()).getTier("§cRolling Anklet");
                int rand = main.randomRange(5+ankletTier*3,20+ankletTier*4);
                double randomChance = rand/100.0;
                e.setDamage(e.getDamage() - e.getDamage() * randomChance);
                faller.sendMessage("§cRolled. -" + rand + "% fall damage");
            }

            if (main.getAccessoryBag().playerHasAccessory(faller, CustomItems.CustomItem.projectilerollbracelet.getItemName())) {
                faller.setVelocity(faller.getLocation().getDirection().multiply(2));
                faller.setVelocity(new Vector(faller.getVelocity().getX(), 0, faller.getVelocity().getZ()));
            }

        }


    }

    public void perfectFall(EntityDamageEvent e, double bonus, Player faller) {
        double randomChance = (0.5) * (bonus);
        e.setDamage(e.getDamage() * randomChance);
        faller.sendMessage("§cperfect roll! -" + (int) ((1 - randomChance) * 100) + "% fall damage");
    }


    @EventHandler
    public void pickpocket(PlayerInteractEntityEvent e) {
        if (!(e.getRightClicked() instanceof Player)) {
            return;
        }

        Player victim = (Player) e.getRightClicked();

        Player whoHit = e.getPlayer();

        if (e.getPlayer().getInventory().getItemInMainHand().getType() != Material.AIR) {
            return;
        }

        if (!main.isSafe(victim)) {
            if (victim.getLocation().getDirection().angle(whoHit.getLocation().getDirection()) < 0.65 && whoHit.isSneaking()) {
                if (pickpocket.giveReward(victim.getUniqueId(), whoHit.getUniqueId(), "pickpocket", 60 * 60, "to pickpocket this person.")) {

                    if (whoHit.getDisplayName().replace("~","").contains("Kazuma")) {
                        victim.sendMessage("§cスチール! (Kazuma steals your underwear)");
                        whoHit.sendMessage("§cスチール! (+Underwear)");
                        whoHit.getInventory().addItem(main.getCustomItems().getCustomItem("underwear"));

                    } else {
                        victim.sendMessage("§cyou have been pick-pocketed. -$1");
                        whoHit.sendMessage("§ctarget pick-pocketed. +$2.5");
                        if (Math.random() > 0.5) {
                            whoHit.getInventory().addItem(main.getCustomItems().getCustomItem("candy"));
                            whoHit.sendMessage("§c+candy!");
                        }
                        main.takePlayerMoneySilent(victim.getName(), 1);
                        main.givePlayerMoneySilent(whoHit.getName(), 2.5f);
                    }

                }

            }

        }
    }

    @EventHandler
    public void onHit(EntityDamageByEntityEvent e) {


        if (!(e.getEntity() instanceof Player && e.getDamager() instanceof Player)) {
            return;
        }
        //cancel if in duel
        if (main.getDuelHandler().isPlayerInDuel(e.getEntity().getUniqueId())) {
            return;
        }

        Player victim = (Player) e.getEntity();
        Player whoHit = (Player) e.getDamager();

        //airAssasin

        double blockHeight = 2.5;
        if (main.getAccessoryBag().playerHasAccessory(whoHit, CustomItems.CustomItem.harpytalons.getItemName())) {
            blockHeight = 2;
        }


        if (whoHit.getFallDistance() > blockHeight && whoHit.getLocation().add(0, -1, 0).getBlock().getType() == Material.AIR) {
            if (!(whoHit.getPlayer().getLevel() >= 1)) {
                return;
            }
            int damage = 2;
            if (main.getAccessoryBag().playerHasAccessory(whoHit, CustomItems.CustomItem.hawktalons.getItemName())) {
                damage = 3;
            }
            if (main.getAccessoryBag().playerHasAccessory(whoHit, CustomItems.CustomItem.glasstalons.getItemName())) {
                damage = 10;
            }

            e.setDamage(e.getDamage() * damage);
            if (victim.getHealth() <= 0) {
                victim.sendMessage("§cyou have been air assasinated");
                whoHit.sendMessage("§ctarget air assasinated");
            } else {
                victim.sendMessage("§cair assasination");
                whoHit.sendMessage("§cair assasination");
            }

        } else {
            if (main.getAccessoryBag().playerHasAccessory(whoHit, CustomItems.CustomItem.glasstalons.getItemName())) {
                e.setCancelled(true);
            }

            if (victim.getLocation().getDirection().angle(whoHit.getLocation().getDirection()) < 0.65 && whoHit.isSneaking()) {
                if (!(whoHit.getPlayer().getLevel() >= 2)) {
                    return;
                }
                e.setDamage(e.getDamage() * 2);


                    victim.sendMessage("§cyou have been backstabbed");
                    whoHit.sendMessage("§ctarget backstabbed");

            }
        }


    }

}

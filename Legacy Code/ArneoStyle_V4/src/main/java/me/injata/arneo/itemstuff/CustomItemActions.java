package me.injata.arneo.itemstuff;


import com.destroystokyo.paper.ParticleBuilder;
import me.injata.arneo.Main;
import me.injata.arneo.timerewards.TimedReward;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.CommandBlock;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerEditBookEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.Quaternionf;
import org.joml.Vector3f;


import java.util.*;

import static org.bukkit.Bukkit.getServer;

public class CustomItemActions implements Listener {
    private HashMap<String, Long> grappleTimes;


    private Main main;
    private TimedReward meguminTimes = new TimedReward(main);

    public CustomItemActions(Main main) {

        grappleTimes = new HashMap<>();
        this.main = main;

    }

    @EventHandler
    public void customItemClick(PlayerInteractEvent event) {
        if (event.getPlayer().getInventory().getItemInMainHand().getItemMeta() == null) {

            return;
        }
        String name = main.getCustomItems().getCustomItemStringFromDisplay(event.getPlayer().getInventory().getItemInMainHand().getItemMeta().getDisplayName());
        if (name == null) {
            return;
        }
        switch (name) {
            case "crazydiamond" -> crazydiamond(event);
            case "3dmaneuvergear", "hermitpurple" -> maneuverGear(event);
            case "meguminsstaff" -> meguminsStaff(event);
            case "flintlock" -> flintlock(event);
            case "goldcookie" -> goldCookie(event);
            case "goldcheese" -> goldCheese(event);
            case "vodka" -> vodka(event);
            case "water" -> water(event);
            case "goldliquour" -> goldliquour(event);
            case "shurikan" -> shurikan(event);
        }
    }

    public void goldCookie(PlayerInteractEvent e) {

        if (!e.getPlayer().getItemInHand().getType().equals(Material.PLAYER_HEAD)) {
            return;
        }
        if (!isRightClick(e)) {
            return;
        }
        if (e.getPlayer().getItemInHand().getItemMeta() == null) {
            return;
        }
        if (!e.getPlayer().getItemInHand().getItemMeta().getDisplayName().equals(main.getCustomItems().getCustomItem("goldcookie").getItemMeta().getDisplayName())) {
            return;
        }

        if (e.getPlayer().getFoodLevel() <= 20) {
            e.getPlayer().setFoodLevel(20);

            e.getPlayer().playSound(e.getPlayer().getLocation(), Sound.ENTITY_GENERIC_EAT, 10, 1);

            ItemStack stack = e.getPlayer().getInventory().getItemInHand();
            if (stack.getAmount() == 1) {
                e.getPlayer().setItemInHand(new ItemStack(Material.AIR));
            } else {
                stack.setAmount(stack.getAmount() - 1);
                e.getPlayer().setItemInHand(stack);
                e.getPlayer().updateInventory();
            }
        }

    }


    public void goldCheese(PlayerInteractEvent e) {

        if (!e.getPlayer().getItemInHand().getType().equals(Material.PLAYER_HEAD)) {
            return;
        }
        if (!isRightClick(e)) {
            return;
        }
        if (!main.getCustomItems().checkItemName(main.getCustomItems().getCustomItem("goldcheese").getItemMeta().getDisplayName(), e.getPlayer().getItemInHand())) {
            return;
        }

        if (e.getPlayer().getFoodLevel() <= 20) {
            e.getPlayer().setFoodLevel(e.getPlayer().getFoodLevel() + 4);
            e.getPlayer().playSound(e.getPlayer().getLocation(), Sound.ENTITY_GENERIC_EAT, 10, 1);
            ItemStack stack = e.getPlayer().getInventory().getItemInHand();
            if (stack.getAmount() == 1) {
                e.getPlayer().setItemInHand(new ItemStack(Material.AIR));
            } else {
                stack.setAmount(stack.getAmount() - 1);
                e.getPlayer().setItemInHand(stack);
                e.getPlayer().updateInventory();
            }
        }

    }


    public void vodka(PlayerInteractEvent e) {

        if (!e.getPlayer().getItemInHand().getType().equals(Material.POTION)) {
            return;
        }
        if (!isRightClick(e)) {
            return;
        }


        e.getPlayer().addPotionEffect(new PotionEffect(PotionEffectType.CONFUSION, 600, 1));
        e.getPlayer().playSound(e.getPlayer().getLocation(), Sound.ENTITY_GENERIC_DRINK, 10, 1);
        ItemStack stack = e.getPlayer().getInventory().getItemInHand();
        if (stack.getAmount() == 1) {
            e.getPlayer().setItemInHand(new ItemStack(Material.AIR));
        } else {
            stack.setAmount(stack.getAmount() - 1);
            e.getPlayer().setItemInHand(stack);
            e.getPlayer().updateInventory();
        }

        e.setCancelled(true);
    }



    public void water(PlayerInteractEvent e) {

        if (!e.getPlayer().getItemInHand().getType().equals(Material.POTION)) {
            return;
        }
        if (!isRightClick(e)) {
            return;
        }
        if (!main.getCustomItems().checkItemName(main.getCustomItems().getCustomItem("water").getItemMeta().getDisplayName(), e.getPlayer().getItemInHand())) {
            return;
        }


        e.getPlayer().addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, 100, 1));
        e.getPlayer().playSound(e.getPlayer().getLocation(), Sound.ENTITY_GENERIC_DRINK, 10, 1);
        ItemStack stack = e.getPlayer().getInventory().getItemInHand();
        if (stack.getAmount() == 1) {
            e.getPlayer().setItemInHand(new ItemStack(Material.AIR));
        } else {
            stack.setAmount(stack.getAmount() - 1);
            e.getPlayer().setItemInHand(stack);
            e.getPlayer().updateInventory();
        }
        e.setCancelled(true);

    }


    public void goldliquour(PlayerInteractEvent e) {

        if (!e.getPlayer().getItemInHand().getType().equals(Material.POTION)) {
            return;
        }
        if (!isRightClick(e)) {
            return;
        }
        if (e.getPlayer().getItemInHand().getItemMeta() == null) {
            return;
        }



        e.getPlayer().addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, 100, 1));
        e.getPlayer().playSound(e.getPlayer().getLocation(), Sound.ENTITY_GENERIC_DRINK, 10, 1);
        ItemStack stack = e.getPlayer().getInventory().getItemInHand();
        if (stack.getAmount() == 1) {
            e.getPlayer().setItemInHand(new ItemStack(Material.AIR));
        } else {
            stack.setAmount(stack.getAmount() - 1);
            e.getPlayer().setItemInHand(stack);
            e.getPlayer().updateInventory();
        }
        e.setCancelled(true);
        e.getPlayer().sendMessage("§6Gold liquour consumed. now puring gold!");

        new BukkitRunnable() {
            int totaltimes = 0;

            @Override
            public void run() {
                if (Math.random() > 0.3) {
                    ItemStack itemStack = main.getCustomItems().getCustomItem("penny");
                    if (Math.random() > 0.75) {
                        itemStack = main.getCustomItems().getCustomItem("stackofgold");
                    }
                    if (Math.random() > 0.9) {
                        itemStack = main.getCustomItems().getCustomItem("goldbar");
                    }

                    double x = (Math.random() * 2 - 1.5);
                    double z = (Math.random() * 2 - 1.5);

                    x = x + 2 * Math.signum(x);
                    z = z + 2 * Math.signum(z);
                    e.getPlayer().getWorld().dropItem(e.getPlayer().getLocation().add(x, 2, z), itemStack);
                }
                totaltimes++;
                if (totaltimes >= 100) {
                    e.getPlayer().sendMessage("§6Gold liquour effect has worn off");
                    cancel();
                }


            }
        }.runTaskTimer(main, 20 * 3, 20 * 3);


    }

    public boolean isRightClick(PlayerInteractEvent e) {
        return (e.getAction().equals(Action.RIGHT_CLICK_AIR) || e.getAction().equals(Action.RIGHT_CLICK_BLOCK));
    }


    public void shurikan(PlayerInteractEvent e) {

        if (!e.getPlayer().getItemInHand().getType().equals(Material.NETHER_STAR)) {
            return;
        }
        if (!isRightClick(e)) {
            return;
        }
        if (e.getPlayer().getItemInHand().getItemMeta() == null) {
            return;
        }


        Location location = e.getPlayer().getLocation();
        e.getPlayer().playSound(location, Sound.ENTITY_ARROW_SHOOT, 30, 1);


        ItemStack stack = e.getPlayer().getInventory().getItemInHand();
        if (stack.getAmount() == 1) {
            e.getPlayer().setItemInHand(new ItemStack(Material.AIR));
        } else {
            stack.setAmount(stack.getAmount() - 1);
            e.getPlayer().setItemInHand(stack);
            e.getPlayer().updateInventory();
        }
        e.getPlayer().launchProjectile(Snowball.class);


        // shurikan.setShooter(e.getPlayer());
        //  shurikan.setVelocity(e.getPlayer().getLocation().getDirection().multiply(2));


    }


    @EventHandler
    public void deathNote(PlayerEditBookEvent e) {

        if (e.getPlayer().getInventory().getItemInMainHand().getItemMeta().getDisplayName().equals(main.getCustomItems().getCustomItem("deathnote").getItemMeta().getDisplayName())) {

            List<String> pages = e.getNewBookMeta().getPages();
            String page = pages.get(pages.size() - 1);
            if (page.contains("\n")) {
                String fullRequest = page.split("\n")[page.split("\n").length - 1];
                String name = fullRequest;
                int time = 40;
                String cause = "from a heart attack";
                int spaceCount = fullRequest.length() - fullRequest.replace(" ", "").length();
                String[] request = new String[1];
                int factor = 1;
                String factorType = "Seconds";
                boolean no_time_included = false;
                if (spaceCount > 1) {

                    request = fullRequest.split(" ");
                    name = request[0];
                    if (request[1].matches("^\\d+$")) {
                        time = Integer.parseInt(request[1]);
                        factor = getDeathnotetimeFactor(request[2]);
                        factorType = request[2];
                    } else {
                        no_time_included = true;
                    }

                }
                if (spaceCount > 2 || (no_time_included)) {
                    cause = " ";
                    for (int i = 3; i < spaceCount + 1; i++) {
                        cause = cause + " " + request[i];
                    }
                    cause = cause.replace("  ", "");

                }
                if (getServer().getPlayer(name) == null) {
                    e.getPlayer().sendMessage("§cCant kill. You don't know what they look like or their name is fake.");
                } else {
                    if (time * factor > (60 * 60 * 24 * 23)) {
                        time = 40;
                        factor = 1;
                        factorType = "Seconds";
                        e.getPlayer().sendMessage("§cTime exceeds 23 days.");
                    }
                    e.getPlayer().sendMessage("§c" + name + " will die " + cause + " in " + time + " " + factorType + ".");
                    String finalName = name;
                    String finalCause = cause;
                    if (e.getPlayer().isOp()) {
                        deathnoteKills.put(name.toLowerCase(Locale.ROOT), true);
                    }
                    Bukkit.getScheduler().scheduleSyncDelayedTask(main, () -> {
                        deathNoteKillEffects(finalCause, finalName, e.getPlayer().isOp());


                    }, 20L * time * factor);
                }


                //if (e.getPlayer().isOp()) {
                //  e.getPlayer().sendMessage("§c" + name + " will dy by " + cause + " in " + time + " " + factorType);
                //}

            }

        }
    }

    private void deathNoteKillEffects(String finalCause, String finalName, boolean kill) {
        int delay = 20;
        if (getServer().getPlayer(finalName) == null) {
            Bukkit.getServer().broadcastMessage("§c" + finalName + " evaded Kira by logging out.");
        } else {


            if (finalCause.toLowerCase(Locale.ROOT).contains("lightning")) {
                // Bukkit.getPlayer(finalName).getWorld().strikeLightningEffect(Bukkit.getPlayer(finalName).getLocation());
                delay = 0;
            }
            if (finalCause.toLowerCase(Locale.ROOT).contains("heart")) {
                if (kill) {
                    Bukkit.getPlayer(finalName).addPotionEffect(new PotionEffect(PotionEffectType.SLOW, 80, 2));
                    Bukkit.getPlayer(finalName).addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 80, 1));
                }
                Bukkit.getPlayer(finalName).playSound(Bukkit.getPlayer(finalName).getLocation(), Sound.ENTITY_IRON_GOLEM_STEP, 30, 0.5f);
                delay = 30;
            }
            if (kill) {
                Bukkit.getScheduler().scheduleSyncDelayedTask(main, () -> {
                    if (getServer().getPlayer(finalName) == null) {
                        Bukkit.getServer().broadcastMessage("§c" + finalName + " evaded Kira by logging out.");
                    } else {
                        Bukkit.dispatchCommand(main.getConsole(), "kill " + finalName);
                        Bukkit.getServer().broadcastMessage("§c" + main.getCosmetics().getPlayerNameColor(Bukkit.getPlayer(finalName))
                                + Bukkit.getPlayer(finalName).getDisplayName() + "§c died " + finalCause);
                        deathNoteAtKillEffects(finalCause, finalName);
                        Bukkit.getScheduler().scheduleSyncDelayedTask(main, () -> {
                            deathnoteKills.remove(finalName);
                        }, 20L); //remove from system after its done
                    }
                }, delay);
            } else {
                Bukkit.getServer().broadcastMessage("§c" + main.getCosmetics().getPlayerNameColor(Bukkit.getPlayer(finalName))
                        + Bukkit.getPlayer(finalName).getDisplayName() + "§c died " + finalCause);
                Bukkit.getServer().broadcastMessage("§c(disabled becuase the deathnote user was not opped)");
            }
        }
    }

    private void deathNoteAtKillEffects(String finalCause, String finalName) {
        if (finalCause.toLowerCase(Locale.ROOT).contains("lightning")) {
            Bukkit.getPlayer(finalName).getWorld().strikeLightningEffect(Bukkit.getPlayer(finalName).getLocation());
        }
        if (finalCause.toLowerCase(Locale.ROOT).contains("heart")) {
            //
        }
    }

    public HashMap<String, Boolean> deathnoteKills = new HashMap<>();

    public int getDeathnotetimeFactor(String type) {
        return switch (type) {
            case "minutes", "minute" -> 60;
            case "hour", "hours" -> 60 * 60;
            case "day", "days" -> 60 * 60 * 24;
            default -> 1;
        };
    }


    public void crazydiamond(PlayerInteractEvent event) {

        if (!isRightClick(event)) {
            return;
        }
        event.setCancelled(true);
        if (event.getPlayer().getInventory().getItemInOffHand() instanceof Damageable damageable) {
            damageable.setDamage(event.getPlayer().getInventory().getItemInOffHand().getType().getMaxDurability());
            ((Damageable) event.getPlayer().getInventory().getItemInOffHand()).setDamage(event.getPlayer().getInventory().getItemInOffHand().getType().getMaxDurability());

        }

    }


public void maneuverGear(PlayerInteractEvent event) {


    if (event.getPlayer().getInventory().getItemInMainHand().getItemMeta() == null) {

        return;
    }
    String itemname = event.getPlayer().getInventory().getItemInMainHand().getItemMeta().getDisplayName();
    boolean isPurple = itemname.equals(main.getCustomItems().getCustomItem("hermitpurple").getItemMeta().getDisplayName());
    if (!(itemname.equals(main.getCustomItems().getCustomItem("3dmaneuvergear").getItemMeta().getDisplayName())
    ||isPurple)) {
        return;
    }

    if (!isRightClick(event)) {
        return;
    }
    event.setCancelled(true);

    Player p = event.getPlayer();
    RayTraceResult res = p.getWorld().rayTrace(p.getEyeLocation(), p.getEyeLocation().getDirection()
            , 35D, FluidCollisionMode.ALWAYS, true, 1, entity -> !entity.equals((Entity) p));
    if (res == null) {
        p.sendMessage("§cdid not hit anything");
        return;
    }


    Block block = res.getHitBlock();
    Entity hitPlayer = res.getHitEntity();
    Location location;

    if (block != null) {
        location = block.getLocation();
    } else if (hitPlayer != null) {
        location = hitPlayer.getLocation();
    } else {
        p.sendMessage("§cDid not hit anything");
        return;
    }

    main.spawnLineParticle(p.getLocation(), location, isPurple ? Color.PURPLE : Color.GRAY, 2);
    double x = location.getX() - p.getLocation().getX();
    double y = location.getY() - p.getLocation().getY();
    double z = location.getZ() - p.getLocation().getZ();
    grapple(p, x * 1, y * 1-5, z * 1, 8);


}





    public void meguminsStaff(PlayerInteractEvent event) {

        if (event.getPlayer().getInventory().getItemInMainHand().getItemMeta() == null) {

            return;
        }
        if (!event.getPlayer().getInventory().getItemInMainHand().getItemMeta().getDisplayName().equals(main.getCustomItems().getCustomItem("meguminsstaff").getItemMeta().getDisplayName())) {
            return;
        }
        if (!isRightClick(event)) {
            return;
        }
        event.setCancelled(true);
        if (!event.getPlayer().hasPotionEffect(PotionEffectType.SLOW)) {
            event.getPlayer().sendMessage("§cExplosion!");
            startExplosion(event.getPlayer());
        } else {
            event.getPlayer().sendMessage("§cNot enough energy to use Explosion.");
        }
    }

    @EventHandler
    private void interceptExplosionDamage(EntityDamageEvent e) {
        if (e.getCause() == EntityDamageEvent.DamageCause.ENTITY_EXPLOSION || e.getCause() == EntityDamageEvent.DamageCause.BLOCK_EXPLOSION) {
            e.setCancelled(true);
        }
    }

    private void startExplosion(Player p) {
        RayTraceResult res = p.getWorld().rayTrace(p.getEyeLocation(), p.getEyeLocation().getDirection()
                , 100D, FluidCollisionMode.ALWAYS, true, 1, entity -> !entity.equals((Entity) p));
        if (res == null) {
            p.sendMessage("§cdid not hit anything");
            return;
        }


        Block block = res.getHitBlock();
        Entity hitPlayer = res.getHitEntity();
        Location location;

        if (block != null) {
            location = block.getLocation();
        } else if (hitPlayer != null) {
            location = hitPlayer.getLocation();
        } else {
            p.sendMessage("§cDid not hit anything");
            return;
        }


        Location playerLooking = p.getLocation().clone();


        double rightTriangle = p.getLocation().distance(location);
        //    p.getWorld().playSound(location, Sound.ENTITY_GENERIC_EXPLODE, 20, 0.01f);
        p.getWorld().playSound(location, Sound.BLOCK_BEACON_ACTIVATE, 40, 0.1f);
        p.getWorld().playSound(location, Sound.BLOCK_PORTAL_AMBIENT, SoundCategory.BLOCKS, 40, 0.3f);
        p.getWorld().playSound(location, Sound.BLOCK_PORTAL_TRIGGER, SoundCategory.BLOCKS, 40, 0.3f);
        playerLooking = p.getLocation().clone();

        Location finalPlayerLooking = playerLooking;
        p.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, 1000, 2));
        new BukkitRunnable() {

            final int cycleCount = 4;
            final int maxIteractions = 87;
            int iterations = 0;

            final int explosionSecondStage = 60;
            final int explosionThirdStage = 15;
            final int finalStageLength = 4;

            Particle.DustOptions blueDust = new Particle.DustOptions(Color.BLUE, 2);
            Particle.DustOptions aquaDust = new Particle.DustOptions(Color.AQUA, 2);
            Particle.DustOptions orangeDust = new Particle.DustOptions(Color.ORANGE, 2);
            Particle.DustOptions redDust = new Particle.DustOptions(Color.RED, 2);

            @Override
            public void run() {


                Location tempLocation = location.clone();


                //  Bukkit.getPlayer(p.getUniqueId()).playSound(Bukkit.getPlayer(p.getUniqueId()).getLocation(), Sound.BLOCK_NOTE_BLOCK_CHIME, 30, 20);

                if (iterations == 0) {

                    // Particle.DustTransition dustTransition = new Particle.DustTransition(Color.fromRGB(255, 0, 0), Color.fromRGB(255, 255, 255), 1.0F);
                    //  p.spawnParticle(Particle.DUST_COLOR_TRANSITION, p.getLocation(), 50, dustTransition);


                }

                ///  p.getWorld().spawnParticle(Particle.REDSTONE, p.getLocation().getX()+Math.random()*2-1, p.getLocation().getY() + 1+Math.random()*2-1, p.getLocation().getZ()+Math.random()*2-1, 0, 0.001, 1, 0, 1, aquaDust);

                if (iterations % cycleCount == 0) {


                    double factor = 1 / rightTriangle;


                    for (int i = 0; i < rightTriangle; i++) {

                        double x = location.getX() - p.getLocation().getX();
                        double y = location.getY() - p.getLocation().getY();
                        double z = location.getZ() - p.getLocation().getZ();
                        p.getWorld().spawnParticle(Particle.ENCHANTMENT_TABLE, p.getLocation().add(x * (i * factor), y * (i * factor) + 1, z * (i * factor)), 1);

                        if (Math.random() > 0.5) {

                            spawnParticle(p.getLocation().add(x * (i * factor), y * (i * factor) + 1, z * (i * factor)), Color.AQUA, 1);


                        } else {
                            spawnParticle(p.getLocation().add(x * (i * factor), y * (i * factor) + 1, z * (i * factor)), Color.BLUE, 2);


                        }
                    }


                    if (iterations + explosionSecondStage >= maxIteractions) {
                        //   Bukkit.getPlayer(p.getUniqueId()).getWorld().strikeLightningEffect(location);
                        p.getWorld().spawnParticle(Particle.ENCHANTMENT_TABLE, tempLocation.add(0, 1, 0), 30);
                        p.getWorld().spawnParticle(Particle.ENCHANTMENT_TABLE, p.getLocation().add(0, 1, 0), 30);

                        for (int i = 0; i < 15; i++) {
                            spawnParticle(location.clone().add(+Math.random() * 2.2 - 1.1, Math.random() * 30, +Math.random() * 2.2 - 1.1), Color.BLUE, 10);
                            spawnParticle(location.clone().add(+Math.random() * 2.2 - 1.1, Math.random() * 30, +Math.random() * 2.2 - 1.1), Color.AQUA, 8);


                        }


                        //   Bukkit.getPlayer(p.getUniqueId()).getWorld().playSound(location, Sound.ENTITY_GENERIC_EXPLODE, 40, 20);
                        // main.givePlayerXp(p, 0.1);
                    }


                }


                if (iterations + finalStageLength >= maxIteractions) {
                    for (int i = 0; i < 4; i++) {
                        launchFirework(p.getWorld(), tempLocation.clone().add(Math.random() * 10 - 7.5
                                        , Math.random() * 5, Math.random() * 15 - 7.5)
                                , -1, FireworkEffect.Type.BALL_LARGE, false, Color.RED, Color.ORANGE);
                    }
                    p.getWorld().spawnParticle(Particle.ENCHANTMENT_TABLE, tempLocation.add(0, 1, 0), 40);


                } else {
                    if (iterations + explosionThirdStage >= maxIteractions) {
                        launchFirework(p.getWorld(), tempLocation.clone().add(0, Math.random() * 15, 0), -1, FireworkEffect.Type.BALL, true, Color.AQUA, Color.BLUE);

                    }
                }


                if (iterations >= 0 && iterations < maxIteractions - explosionThirdStage && iterations % 15 == 0) {
                    if (iterations == 0) {
                        p.getWorld().playSound(location, Sound.BLOCK_END_PORTAL_FRAME_FILL, 40, 0.4f);
                    }

                    spawnExplosionCircle(location, 9, 30, 20);


                }
                if (iterations == 4 || (iterations >= 4 && iterations < maxIteractions - explosionThirdStage && iterations % 8 == 0)) {
                    if (iterations == 4) {
                        p.getWorld().playSound(location, Sound.BLOCK_END_PORTAL_FRAME_FILL, 40, 0.4f);
                    }
                    spawnExplosionCircle(location, 11, 25, 15);


                }
                if (iterations >= 8 && iterations < maxIteractions - explosionThirdStage && iterations % 8 == 0) {
                    if (iterations == 8) {
                        p.getWorld().playSound(location, Sound.BLOCK_END_PORTAL_FRAME_FILL, 40, 0.4f);
                    }
                    spawnExplosionCircle(location, 7, 20, 12);


                }
                if (iterations % 15 == 0 && iterations + explosionThirdStage < maxIteractions) {
                    p.getWorld().playSound(location, Sound.BLOCK_BEACON_ACTIVATE, 40, 0.1f);
                }

                if (iterations >= 12 && iterations < maxIteractions - explosionThirdStage && iterations % 8 == 0) {
                    if (iterations == 16) {
                        p.getWorld().playSound(location, Sound.BLOCK_END_PORTAL_FRAME_FILL, 40, 0.4f);

                        //  endDragonSound(p);
                    }
                    spawnExplosionCircle(location, 4, 15, 10);


                }

                if (iterations + explosionSecondStage == maxIteractions) {
                    p.getWorld().playSound(location, Sound.BLOCK_ENCHANTMENT_TABLE_USE, 40, 0.2f);

                    endSound(Sound.BLOCK_PORTAL_AMBIENT);
                }
                if (iterations + explosionThirdStage == maxIteractions) {
                    //    p.getWorld().playSound(location, Sound.BLOCK_PORTAL_TRIGGER, 20, 0.2f);
                }


                if (iterations >= maxIteractions) {
                    particleSphere(location, 5, 5, 12);

                    p.getWorld().strikeLightningEffect(tempLocation);
                    p.getWorld().spawnParticle(Particle.EXPLOSION_HUGE, tempLocation.add(0, 1, 0), 0);
                    p.getWorld().spawnParticle(Particle.EXPLOSION_HUGE, tempLocation.add(0, 5, 0), 0);
                    //  p.getWorld().createExplosion(location, 10);
                    p.getWorld().playSound(tempLocation, Sound.ENTITY_GENERIC_EXPLODE, 40, 0.2f);
                    p.getWorld().playSound(tempLocation, Sound.ENTITY_GENERIC_EXPLODE, 40, 1f);
                    //  Bukkit.getPlayer(p.getUniqueId()).getWorld().playSound(location, Sound.ENTITY_DRAGON_FIREBALL_EXPLODE, 40, 20);


                    BlockDisplay explosion1 = (BlockDisplay) p.getWorld().spawnEntity(tempLocation, EntityType.BLOCK_DISPLAY);
                    explosion1.setViewRange(3f);
                    //translation, left rotation, scale, right rotation#
                    explosion1.setBrightness(new Display.Brightness(15, 15));
                    explosion1.setTransformation(new Transformation(new Vector3f(4f, 127.5f, 4f)
                            , new Quaternionf(0f, 0f, 0f, 1f), new Vector3f(-8f, -256f, -8f), new Quaternionf(0f, 0f, 0f, 1f)));
                    explosion1.setBlock(Bukkit.createBlockData(Material.SHROOMLIGHT));

                    BlockDisplay explosion2 = (BlockDisplay) p.getWorld().spawnEntity(tempLocation, EntityType.BLOCK_DISPLAY);
                    explosion2.setViewRange(3f);
                    //translation, left rotation, scale, right rotation#
                    explosion2.setBrightness(new Display.Brightness(15, 15));
                    explosion2.setTransformation(new Transformation(new Vector3f(2.5f, 127.5f, 2.5f), new Quaternionf(0f, 0f, 0f, 1f)
                            , new Vector3f(-5f, -256f, -5f), new Quaternionf(0f, 0f, 0f, 1f)));
                    explosion2.setBlock(Bukkit.createBlockData(Material.OCHRE_FROGLIGHT));
                    removeEntites.add(explosion1);
                    removeEntites.add(explosion2);
                    //execute in minecraft:world_old run

                    new BukkitRunnable() {

                        int iterations = 0;


                        @Override
                        public void run() {
                            explosion1.setTransformation(new Transformation(new Vector3f(2.5f+iterations*0.5f, 127.5f, 2.5f+iterations*0.5f), new Quaternionf(0f, 0f, 0f, 1f)
                                    , new Vector3f(-5f-iterations*1f, -256f, -5f-iterations*1f), new Quaternionf(0f, 0f, 0f, 1f)));

                            explosion2.setTransformation(new Transformation(new Vector3f(2f+iterations*0.5f, 127.5f, 2f+iterations*0.5f)
                                    , new Quaternionf(0f, 0f, 0f, 1f), new Vector3f(-4f-iterations*1f, -256f, -4f-iterations*1f), new Quaternionf(0f, 0f, 0f, 1f)));
                            iterations++;

                            if (iterations >30) {
                                explosion2.remove();
                                explosion1.remove();
                                removeEntites.remove(explosion1);
                                removeEntites.remove(explosion2);
                                cancel();
                            }
                        }

                    }.runTaskTimer(main, 0, 1);


                //    Bukkit.dispatchCommand(main.getConsole(),"execute in minecraft:world_old run data merge entity "
                   //         + explosion1.getUniqueId() + " {start_interpolation:0,interpolation_duration:20,transformation:{left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],translation:[16f,127.5f,16f],scale:[-32f,-256f,-32f]}}");
                  //  Bukkit.dispatchCommand(main.getConsole(),"execute in minecraft:world_old run data merge entity "
                  //          + explosion2.getUniqueId() + " {start_interpolation:0,interpolation_duration:20,transformation:{left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],translation:[-15f,-127.5f,-15f],scale:[30f,256f,30f]}}");



                    cancel();

                }

                iterations++;
            }


        }.runTaskTimer(main, 0, 2);


    }
    private ArrayList<Entity> removeEntites = new ArrayList<>();

    private void runCommand(String command) {

        int commandx = -127;
        int commandy = 85;
        int commandz = 176;

        World worldblocks = Bukkit.getWorld("world_old");

        while (worldblocks.getBlockAt(commandx, commandy, commandz).getType() != Material.AIR) {
            commandz++;
        }
        Block block = worldblocks.getBlockAt(commandx, commandy, commandz);

        block.setType(Material.COMMAND_BLOCK);
        if (block.getState() instanceof CommandBlock) {
            CommandBlock state = ((CommandBlock) block.getState());
            state.setCommand(command);

            state.update();
        }

        Block block2 = worldblocks.getBlockAt(commandx, commandy + 2, commandz);
        block2.setType(Material.COMMAND_BLOCK);
        if (block2.getState() instanceof CommandBlock) {

            CommandBlock state = ((CommandBlock) block2.getState());
            state.setCommand("fill ~ ~ ~ ~ ~-2 ~ air");
            // block.setBlockData(state.getBlockData());
            state.update();
        }


        Block activation = worldblocks.getBlockAt(commandx, commandy + 1, commandz);
        activation.setType(Material.REDSTONE_BLOCK);

    }

    private void spawnParticle(Location location, Color color, int size) {
        ParticleBuilder builder = new ParticleBuilder(Particle.REDSTONE);
        //    builder.color(Color.AQUA);
        builder.color(color, size);
        // builder.receivers(100);
        builder.location(location);
        builder.spawn();
    }


    private void endSound(Sound sound) {

        List<Player> players = new ArrayList<>(Bukkit.getOnlinePlayers());
        for (Player e : players) {


            (e).stopSound(sound);


        }
    }


    private void particleSphere(Location location, float size, int height, int particleSize) {
        for (int i = 0; i < 10 * size * size; i++) {
            Location particleLoc = new Location(location.getWorld(), location.getX(), location.getY() + height, location.getZ());
            particleLoc.setX(location.getX() + Math.cos(i * size) * Math.random() * size);
            particleLoc.setY(location.getY() + Math.sin(Math.random() * 30 * size) * Math.random() * size);
            particleLoc.setZ(location.getZ() + Math.sin(i * size) * Math.random() * size);

            spawnParticle(particleLoc, Color.ORANGE, particleSize);


        }
        for (int i = 0; i < 10 * size * size; i++) {
            Location particleLoc = new Location(location.getWorld(), location.getX(), location.getY() + height, location.getZ());
            particleLoc.setX(location.getX() + Math.cos(i * size) * Math.random() * size);
            particleLoc.setY(location.getY() + Math.sin(Math.random() * 30 * size) * Math.random() * size);
            particleLoc.setZ(location.getZ() + Math.sin(i * size) * Math.random() * size);

            spawnParticle(particleLoc, Color.RED, particleSize);


        }


    }

    private void spawnExplosionCircle(Location location, float size, int height, int particleSize) {
        for (int i = 0; i < 3 * size * size; i++) {
            Location particleLoc = new Location(location.getWorld(), location.getX(), location.getY() + height, location.getZ());
            particleLoc.setX(location.getX() + Math.cos(i * size) * Math.random() * size);
            particleLoc.setZ(location.getZ() + Math.sin(i * size) * Math.random() * size);
            location.getWorld().spawnParticle(Particle.REDSTONE, particleLoc, 1, new Particle.DustOptions(Color.ORANGE, particleSize));
            spawnParticle(particleLoc, Color.ORANGE, particleSize);

        }
        for (int d = 0; d <= 5 * size; d++) {
            Location particleLoc = new Location(location.getWorld(), location.getX(), location.getY() + height, location.getZ());
            particleLoc.setX(location.getX() + Math.cos(d) * size);
            particleLoc.setZ(location.getZ() + Math.sin(d) * size);
            spawnParticle(particleLoc, Color.RED, particleSize);
        }
    }

    private void launchFirework(World world, Location location, int power, FireworkEffect.Type type, boolean silent, Color... color) {
        boolean instant = false;
        if (power == -1) {
            power = 0;
            instant = true;
        }
        Firework firework = world.spawn(location, Firework.class);
        FireworkMeta meta = firework.getFireworkMeta();

        if (color.length > 3) {
            meta.addEffects(FireworkEffect.builder().withColor(color[0]).withColor(color[1]).withColor(color[2]).withColor(color[3]).with(type).withFlicker().build());
        } else if (color.length > 2) {
            meta.addEffects(FireworkEffect.builder().withColor(color[0]).withColor(color[1]).withColor(color[2]).with(type).withFlicker().build());
        } else if (color.length > 1) {
            meta.addEffects(FireworkEffect.builder().withColor(color[0]).withColor(color[1]).with(type).withFlicker().build());
        } else {
            meta.addEffects(FireworkEffect.builder().withColor(color[0]).with(type).withFlicker().build());
        }
        meta.setPower(power);
        firework.setFireworkMeta(meta);
        firework.setSilent(true);
        if (silent) {
            firework.setSilent(true);
        }

        if (instant) {
            firework.detonate();
        }
    }


    private HashMap<UUID, Long> flintlockTimes = new HashMap<>();
    private final int FLINTLOCK_RELOAD = 2000;
    private final int GOLD_FLINTLOCK_RELOAD = 1500;


    public void flintlock(PlayerInteractEvent event) {


        if (event.getPlayer().getInventory().getItemInMainHand().getItemMeta() == null) {

            return;
        }

        if (!event.getPlayer().getInventory().getItemInMainHand().getItemMeta().getDisplayName().equals(main.getCustomItems().getCustomItem("flintlock").getItemMeta().getDisplayName())) {
            return;
        }
        if (!isRightClick(event)) {
            return;
        }
        event.setCancelled(true);

        if (!event.getPlayer().getInventory().containsAtLeast(new ItemStack(Material.GUNPOWDER), 1)) {
            return;

        }


        if (flintlockTimes.containsKey(event.getPlayer().getUniqueId())) {
            if (System.currentTimeMillis() - flintlockTimes.get(event.getPlayer().getUniqueId()) < FLINTLOCK_RELOAD) {
                event.getPlayer().getWorld().playSound(event.getPlayer().getLocation(), Sound.BLOCK_WOODEN_BUTTON_CLICK_ON, 1, 1);
                return;
            } else {
                flintlockTimes.put(event.getPlayer().getUniqueId(), System.currentTimeMillis());
            }
        } else {
            flintlockTimes.put(event.getPlayer().getUniqueId(), System.currentTimeMillis());
        }
        event.getPlayer().getWorld().playSound(event.getPlayer().getLocation(), Sound.ENTITY_FIREWORK_ROCKET_BLAST, 1, 1);
        event.getPlayer().getInventory().removeItem(new ItemStack(Material.GUNPOWDER));
        Snowball snowball = event.getPlayer().launchProjectile(Snowball.class);
        snowball.setVelocity(event.getPlayer().getLocation().getDirection().multiply(4));

    }


    HashMap<UUID, UUID> grappleArrows = new HashMap<>();

    @EventHandler
    public void onGrapple(EntityShootBowEvent e) {
        if (e.getBow().getType() == Material.CROSSBOW && e.getBow().getItemMeta().getDisplayName().equals(main.getCustomItems().getCustomItem("grappleHook").getItemMeta().getDisplayName())) {
            if (e.getEntity() instanceof Player) {
                if (!main.canPlayerInteract((Player) e.getEntity())) {
                    ((Player) e.getEntity()).sendMessage("§cCant grapple here");
                    return;
                }
            }


            grappleArrows.put(e.getProjectile().getUniqueId(), e.getEntity().getUniqueId());
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onGrappleHook(ProjectileHitEvent e) {
        if (!(e.getEntity() instanceof Arrow)) { //Remove to check all projectiles
            return;
        }
        if (grappleArrows.containsKey(e.getEntity().getUniqueId())) {

            if (e.getHitBlock() == null) {
                grappleArrows.remove((e.getEntity().getUniqueId()));
                return;
            }
            if (!(main.scanForMaterial(e.getHitBlock().getLocation(), Material.RED_SANDSTONE_SLAB, 1)
                    || (main.scanForMaterial(e.getHitBlock().getLocation(), Material.ACACIA_SLAB, 1)
                    || (main.scanForMaterial(e.getHitBlock().getLocation(), Material.TARGET, 1))))) {

                grappleArrows.remove((e.getEntity().getUniqueId()));
                return;
            }

            Player player = Bukkit.getPlayer(grappleArrows.get(e.getEntity().getUniqueId()));
            double x = e.getEntity().getLocation().getX() - player.getLocation().getX();
            double y = e.getEntity().getLocation().getY() - player.getLocation().getY();
            double z = e.getEntity().getLocation().getZ() - player.getLocation().getZ();
            grapple(player, x * 1.2, y * 0.8, z * 1.2, 9);

            double rightTriangle = player.getLocation().distance(e.getEntity().getLocation());


            Particle.DustOptions redDust = new Particle.DustOptions(Color.GRAY, 2);
            for (int i = 0; i < rightTriangle; i++) {

                e.getEntity().getWorld().spawnParticle(Particle.REDSTONE, e.getEntity().getLocation().getX() - x * (i / rightTriangle)
                        , e.getEntity().getLocation().getY() - y * (i / rightTriangle) + 1.1
                        , e.getEntity().getLocation().getZ() - z * (i / rightTriangle), 0, 0.001, 1, 0, 1, redDust);
            }
            player.getWorld().playSound(player.getLocation(), Sound.ENTITY_FISHING_BOBBER_RETRIEVE, 1, 1);

            grappleArrows.remove((e.getEntity().getUniqueId()));


        }
    }

    //grapple
    @EventHandler
    public void onPlayerGrapple(PlayerFishEvent event) {
        int power = 8; //lower is better


        if (event.getPlayer().getInventory().getItemInMainHand().getItemMeta() == null) {

            return;
        }

        if (event.getPlayer().getInventory().getItemInMainHand().getItemMeta().getDisplayName().equals(CustomItems.CustomItem.grapple2.getItem().getItemMeta().getDisplayName())) {
            power = 6;
        }


        if (event.getPlayer().getInventory().getItemInMainHand().getItemMeta().getDisplayName().equals(CustomItems.CustomItem.grapple.getItem().getItemMeta().getDisplayName())
                || event.getPlayer().getInventory().getItemInMainHand().getItemMeta().getDisplayName().equals(CustomItems.CustomItem.grapple2.getItem().getItemMeta().getDisplayName())) {

            double x = event.getHook().getLocation().getX() - event.getPlayer().getLocation().getX();
            double y = event.getHook().getLocation().getY() - event.getPlayer().getLocation().getY();
            double z = event.getHook().getLocation().getZ() - event.getPlayer().getLocation().getZ();

            int height = 68;
            if (main.getAccessoryBag().playerHasAccessory(event.getPlayer(), CustomItems.CustomItem.necklaceofattachment.getItemName())) {
                height += 5;
            }

            if (event.getPlayer().getLocation().getY() > height) {
                event.getPlayer().sendMessage("§ccannot Grapple from buildings");
                event.setCancelled(true);
                return;
            }
            if (main.isSafe(event.getPlayer())) {
                event.getPlayer().sendMessage("§ccannot Grapple in safezone");
                event.setCancelled(true);
                return;
            }

            if (!(grappleTimes.containsKey(event.getPlayer().getName()))) {
                event.getPlayer().sendMessage("grappling");
                grapple(event.getPlayer(), x, y, z, power);


            } else {
                if (System.currentTimeMillis() - grappleTimes.get(event.getPlayer().getName()) > 1000) {
                    grapple(event.getPlayer(), x, y, z, power);

                } else {
                    event.setCancelled(true);

                }
            }


        }
    }


    public void grapple(Player player, double x, double y, double z, double power) {
        if ((x > 0.25 || z > 0.25 || x < -0.25 || z < -0.25)) {


            player.setVelocity(new Vector(x / power, y / power + 0.9, z / power));
            grappleTimes.put(player.getName(), System.currentTimeMillis());


        }

    }


    @EventHandler
    public void fish(PlayerFishEvent e) {
        if (e.getCaught() != null) {
            if (e.getCaught() instanceof Item) {
                ((Item) e.getCaught()).setItemStack(getFishingItem(e.getPlayer()));
                e.setExpToDrop(0);
            }
        }
    }

    public ItemStack getFishingItem(Player player) {
        double random = Math.random();
        if (random < 0.25) {
            return main.getCustomItems().getCustomItem("rawfish1");

        } else if (random < 0.5) {
            return main.getCustomItems().getCustomItem("rawfish2");
            //main.givePlayerXp(player, 1);
        } else if (random < 0.7) {
            return main.getCustomItems().getCustomItem("xploot1");
            //main.givePlayerXp(player, 1);
        } else if (random < 0.8) {

            return main.getCustomItems().getNumberItem(main.getCustomItems().getCustomItem("sackofgold"), 1);
        } else if (random < 0.84) {
            return main.getCustomItems().getNumberItem(main.getCustomItems().getCustomItem("penny"), 1);
        } else if (random < 0.87) {
            return main.getCustomItems().getNumberItem(main.getCustomItems().getCustomItem("goldbar"), 1);
        } else if (random < 0.89) {
            return main.getCustomItems().getNumberItem(main.getCustomItems().getCustomItem("stackofgold"), 1);
        } else if (random < 0.90) {
            return main.getCustomItems().getCustomItem("xploot2");
        } else if (random < 0.91) {
            return main.getCustomItems().getCustomItem("xploot3");
        } else if (random < 0.94) {
            return main.getCustomItems().getCustomItem("rose");
        } else if (random < 0.96) {
            return main.getCustomItems().getCustomItem("driphiteffect");
        } else if (random < 0.98) {
            return main.getCustomItems().getCustomItem("bubblesmoke");
        } else if (random < 0.99) {
            return main.getCustomItems().getCustomItem("bluename");
        } else if (random < 0.992) {
            return main.getCustomItems().getCustomItem("rosebunch");
        } else if (random < 0.993) {
            return main.getCustomItems().getCustomItem("preciousgemstone");
        } else if (random < 0.994) {
            return main.getCustomItems().getCustomItem("shellofmystique");
        } else {
            return main.getCustomItems().getNumberItem(main.getCustomItems().getCustomItem("penny"), (int) (Math.random() * 10 + 1));
        }
    }

    public void onDisable() {
        for (Entity entity : removeEntites) {
            entity.remove();
        }
    }

}

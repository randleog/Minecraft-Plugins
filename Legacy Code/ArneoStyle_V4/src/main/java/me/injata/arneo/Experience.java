package me.injata.arneo;

import me.injata.arneo.itemstuff.CustomItems;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Sound;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.meta.FireworkMeta;

import java.util.*;

public class Experience {
    private Main main;
    private HashMap<UUID, Float> xp;

    public Experience(Main main) {
        this.main = main;
        xp = new HashMap<>();
    }

    //for futuer: player.getXp gets the 0.0-1.0 percent of current level


    public ArrayList<Integer> getRequirements() {
        ArrayList<Integer> requirements = new ArrayList<>();

        int total = 10;
        requirements.add(total);

        for (int i = 0; i < 10; i++) {
            total = total + 5;
            requirements.add(total);

        }



        for (int i = 0; i < 10; i++) {
            total = total + 10;
            requirements.add(total);

        }
        for (int i = 0; i < 80; i++) {
            total = total + 20;
            requirements.add(total);

        }
        for (int i = 0; i < 50; i++) {
            total = total + 100;
            requirements.add(total);

        }
        for (int i = 0; i < 50; i++) {
            total = total + 1000;
            requirements.add(total);

        }

        return requirements;
    }

    public double getLevelFromXP(double xp) {





        ArrayList<Integer> requirements = getRequirements();


        int level = 0;
        boolean stop = false;
        while (xp > 0 && !stop) {
            if (xp < requirements.get(level)) {
                stop = true;
            } else {
                xp-=requirements.get(level);
                level++;
            }

        }

        return level + xp/requirements.get(level);


    }

    public double getXPFromLevel(double level) {
        ArrayList<Integer> requirements = getRequirements();
        double total = 0;

        for (int i = 0; i < level; i++) {
            total += requirements.get(i);
        }

     if ((int) level != level) {
         total +=requirements.get(((int)level)+1)*(level-(int)(level));
     }
     return total;

    }

    public static String getLevelColor(int level) {

        if (level < 5) {
            return "§7";
        } else if (level < 10) {
            return  "§6[§f" + level + "§6]";
        }else if (level < 15) {
            return "§6[§6" + level + "§6]";
        }else if (level< 20) {
            return "§6[§b" + level + "§6]";
        }else if (level < 30) {
            return "§6[§2" + level + "§6]";
        }else if (level< 40) {
            return "§6[§c" + level+ "§6]";
        }else if (level < 50) {
            return  "§6[§5" + level + "§6]";
        }else {
            return  "§6[§0" + level + "§6]";
        }
    }


    public static String getLevelText(int level) {

        if (level < 5) {
            return "§6[§7" + level + "§6]";
        } else if (level < 10) {
            return  "§6[§f" + level + "§6]";
        }else if (level < 15) {
            return "§6[§6" + level + "§6]";
        }else if (level< 20) {
            return "§6[§b" + level + "§6]";
        }else if (level < 30) {
            return "§6[§2" + level + "§6]";
        }else if (level< 40) {
            return "§6[§c" + level+ "§6]";
        }else if (level < 50) {
            return  "§6[§5" + level + "§6]";
        }else {
            return  "§6[§0" + level + "§6]";
        }
    }



    public void givePlayerXp(Player player, double amount, Player victim) {
        main.getClanHandler().giveClanXp(player, amount, victim);
        givePlayerXp(player, amount, false);

    }

    public void firework(Player player) {
        Firework firework = player.getWorld().spawn(player.getLocation(), Firework.class);
        FireworkMeta meta = firework.getFireworkMeta();
        meta.addEffects(FireworkEffect.builder().withColor(Color.YELLOW).withColor(Color.ORANGE).with(FireworkEffect.Type.BALL_LARGE).withFlicker().build());
        meta.setPower(1);
        firework.setFireworkMeta(meta);
    }

    public void givePlayerXp(Player player, double amount, boolean clanxp) {
        amount = amount*main.getRanks().getPlayerRank(player.getUniqueId()).getXpBonus();

        if (!xp.containsKey(player.getUniqueId())) {
            xp.put(player.getUniqueId(), (float)getXPFromLevel(player.getLevel()+player.getExp()));
        }

        int levelBefore = player.getLevel();

        xp.put(player.getUniqueId(), xp.get(player.getUniqueId())+(float)amount);


        double newlevel = getLevelFromXP(xp.get(player.getUniqueId()));
        player.setLevel((int)newlevel);
        player.setExp((float)(newlevel-(int)newlevel));
        player.sendMessage("§b+" + amount + " experience (" + String.format("%.2f",player.getExp()*getRequirements().get(player.getLevel()+1)) + "/" + getRequirements().get(player.getLevel()+1) + ")");

        if (clanxp) {
            main.getClanHandler().giveClanXp(player, amount);

        }

        int levelAfter = player.getLevel();
        if (levelBefore != levelAfter) {

            player.sendTitle("§bLevel Up!", ChatHandler.getLevelColor(levelBefore) + levelBefore + "§b" + " -> " + ChatHandler.getLevelColor(levelBefore) + levelAfter);
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 30, 1);
            main.getClanHandler().setPlayerTabName(player.getName());
            firework(player);

            player.sendMessage("§b-------------------------------");
            player.sendMessage("§bLeveled up!");
            player.sendMessage(getLevelPerks(levelBefore,levelAfter));

            if (player.getLevel() % 5 == 0) {

                main.getCustomItems().givePlayerItem(player,main.getChestLoot().getRandomFromCustomContents("parkour3",1f).getItem(4));

            }
            player.sendMessage("§b-------------------------------");
        }

        main.modifiers(player);

    }

    public String getLevelPerks(int levelBefore, int levelAfter) {
        String output= ChatHandler.getLevelColor(levelBefore) + levelBefore + "§b" + " -> " + ChatHandler.getLevelColor(levelBefore) + levelAfter+"\n";
        output = output + "§b+2 piggy bank slots!\n";


        if (levelAfter == 1) {
            output = output + "§bunlocked Air Assassination!\n";
            output = output + "§b+adrenaline upgraded! 1.5x speed -> 1.6x speed\n";

        } else if (levelAfter == 2) {
            output = output + "§bunlocked backstab!\n";


        } else if (levelAfter == 3) {
            output = output + "§b+adrenaline duration increase! 3s -> 4s\n";

        } else if (levelAfter == 4) {


        } else if (levelAfter == 5) {
            output = output + "§b+can now create clans!\n";
            output = output + "§b+0.5 max health\n";

        } else if (levelAfter == 10) {
            output = output + "§b+0.5 max health\n";

        }
        if (levelAfter % 5 == 0) {
            output = output + "§b+cosmetic or gold\n";

        }
        return output;
    }

    public int getExtraLvlHeatlh(int level) {

        int extra = 0;

        if (level >= 5) {
            extra++;
        }
        if (level >= 10) {
            extra++;
        }

        return extra;

    }

    public void save() {
        for (Map.Entry<UUID, Float> entry : xp.entrySet()) {

            main.getConfig().set("xp." + entry.getKey(), entry.getValue());

        }


        main.saveConfig();
    }

    public void restore() {
        if (main.getConfig().contains("xp")) {
            main.getConfig().getConfigurationSection("xp").getKeys(false).forEach(key -> {
                @SuppressWarnings("unckeced")
                float level = Float.parseFloat(main.getConfig().get("xp." + key).toString());

                xp.put(UUID.fromString(key), level);
            });
            main.getConfig().set("xp", null);
        }

    }


}

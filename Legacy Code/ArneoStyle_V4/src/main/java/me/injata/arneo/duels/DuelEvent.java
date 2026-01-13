package me.injata.arneo.duels;

import me.injata.arneo.Main;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;


//remove items floating in the map at start of duel
public class DuelEvent {

    private ArrayList<UUID> players;
    private HashMap<UUID, ItemStack[]> preInventories;
    private HashMap<UUID, ItemStack[]> preArmor;
    private ArrayList<UUID> dead;

    private String kit;

    private int prizePool;


    private DuelHandler.DuelType duelType;

    private DuelHandler handler;

    public DuelEvent(DuelHandler.DuelType duelType, String kit, int prizePool, DuelHandler handler) {
        players = new ArrayList<>();
        this.handler = handler;

        this.kit = kit;
        this.duelType = duelType;
        preInventories = new HashMap<>();
        preArmor = new HashMap<>();
        dead = new ArrayList<>();

        this.prizePool = prizePool;



    }


    public boolean isOver() {
        return players.size() - dead.size() <= 1;
    }

    public void addPrize(int amount) {
        prizePool+=amount;
    }

    public int getPrizePool() {
        return prizePool;
    }

    public void finish(Main main) {
        float amountPer = (prizePool*1f)/(players.size()-dead.size());

        ArrayList<UUID> losers = new ArrayList<>();
        ArrayList<UUID> winners = new ArrayList<>();
        for (UUID uuid : players) {
            if (!dead.contains(uuid)) {
                kickPlayer(uuid);
                Bukkit.getPlayer(uuid).sendTitle("Won", "");
                Bukkit.getPlayer(uuid).getWorld().playSound(   Bukkit.getPlayer(uuid).getLocation(), Sound.BLOCK_NOTE_BLOCK_HARP, 30, 20);
                main.givePlayerMoney(Bukkit.getPlayer(uuid).getName(), amountPer);

                winners.add(uuid);

            } else {
                Bukkit.getPlayer(uuid).sendTitle("Lost", "");
                Bukkit.getPlayer(uuid).getWorld().playSound(   Bukkit.getPlayer(uuid).getLocation(), Sound.ENTITY_VILLAGER_NO, 30, 1);
                losers.add(uuid);
            }
        }

        if (duelType == DuelHandler.DuelType.Normal) {
            handler.iterateElo(losers.get(0), winners.get(0), kit);
        }

    }

    public ArrayList<UUID> getPlayers() {
        return players;
    }

    public ItemStack[] getPreInventory(UUID uuId) {
        return preInventories.get(uuId);
    }
    public ItemStack[] getPreArmor(UUID uuId) {
        return preArmor.get(uuId);
    }

    public ArrayList<UUID> getDead() {
        return dead;
    }
    public boolean playerIsIn(UUID uuid) {
        return (players.contains(uuid) && !dead.contains(uuid));

    }
    public void addPlayer(UUID uuid) {
        if (Bukkit.getPlayer(uuid).hasPotionEffect(PotionEffectType.ABSORPTION)) {
            Bukkit.getPlayer(uuid).removePotionEffect(PotionEffectType.ABSORPTION);
        }
        if (Bukkit.getPlayer(uuid).hasPotionEffect(PotionEffectType.SPEED)) {
            Bukkit.getPlayer(uuid).removePotionEffect(PotionEffectType.SPEED);
        }
        if (Bukkit.getPlayer(uuid).hasPotionEffect(PotionEffectType.REGENERATION)) {
            Bukkit.getPlayer(uuid).removePotionEffect(PotionEffectType.REGENERATION);
        }

        if (Bukkit.getPlayer(uuid).hasPotionEffect(PotionEffectType.DAMAGE_RESISTANCE)) {
            Bukkit.getPlayer(uuid).removePotionEffect(PotionEffectType.DAMAGE_RESISTANCE);
        }
        players.add(uuid);
        preInventories.put(uuid, Bukkit.getPlayer(uuid).getInventory().getContents());
        preArmor.put(uuid, Bukkit.getPlayer(uuid).getInventory().getArmorContents());
        Bukkit.getPlayer(uuid).getInventory().setArmorContents(new ItemStack[4]);

    }

    public String getKit() {
        return kit;
    }


    public void kickPlayer(UUID uuid) {

        if (Bukkit.getPlayer(uuid).hasPotionEffect(PotionEffectType.ABSORPTION)) {
            Bukkit.getPlayer(uuid).removePotionEffect(PotionEffectType.ABSORPTION);
        }
        if (Bukkit.getPlayer(uuid).hasPotionEffect(PotionEffectType.SPEED)) {
            Bukkit.getPlayer(uuid).removePotionEffect(PotionEffectType.SPEED);
        }
        if (Bukkit.getPlayer(uuid).hasPotionEffect(PotionEffectType.REGENERATION)) {
            Bukkit.getPlayer(uuid).removePotionEffect(PotionEffectType.REGENERATION);
        }

        if (Bukkit.getPlayer(uuid).hasPotionEffect(PotionEffectType.DAMAGE_RESISTANCE)) {
            Bukkit.getPlayer(uuid).removePotionEffect(PotionEffectType.DAMAGE_RESISTANCE);
        }
        dead.add(uuid);
        Bukkit.getPlayer(uuid).teleport(new Location(Bukkit.getPlayer(uuid).getWorld(),-119, 71, 125));
        Bukkit.getPlayer(uuid).getInventory().setArmorContents(preArmor.get(uuid));
        Bukkit.getPlayer(uuid).getInventory().setContents(preInventories.get(uuid));
    }



}

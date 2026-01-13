package me.injata.arneo.timerewards;

import me.injata.arneo.Main;
import org.bukkit.Bukkit;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class TimedReward {



    private HashMap<UUID, RewardProfile> rewardMap;
    private Main main;

    public TimedReward(Main main) {
        this.main = main;

        rewardMap = new HashMap<>();
    }

    public String formatSeconds(Long seconds) {
        int day = (int) TimeUnit.SECONDS.toDays(seconds);
        long hours = TimeUnit.SECONDS.toHours(seconds) - (day * 24L);
        long minute = TimeUnit.SECONDS.toMinutes(seconds) - (TimeUnit.SECONDS.toHours(seconds)* 60);
        long second = TimeUnit.SECONDS.toSeconds(seconds) - (TimeUnit.SECONDS.toMinutes(seconds) *60);


        if (day > 0) {

            return day + " days, " + hours + " hours";
        }

        if (hours > 0) {
            return hours + " hours, " + minute + " minutes";
        }

        if (minute > 0) {
            return minute + " minutes, " + second + " seconds";
        }

        return second + " seconds";

    }

    public HashMap<UUID, RewardProfile> getRewardMap() {
        return rewardMap;
    }



    //no reward given and provides end of message string
    public boolean giveReward(UUID uuid, String rewardKey, int maxTime, String message) {
        if (rewardMap.containsKey(uuid)) {
            if (rewardMap.get(uuid).rewardExists(rewardKey)) {
                if (System.currentTimeMillis() - rewardMap.get(uuid).getReward(rewardKey) > maxTime * 1000L) {
                    rewardMap.get(uuid).putReward(rewardKey);

                    return true;
                }

            } else {
                rewardMap.get(uuid).putReward(rewardKey);
                return true;
            }

        } else {
            rewardMap.put(uuid, new RewardProfile(uuid));
            rewardMap.get(uuid).putReward(rewardKey);

            return true;
        }
        Bukkit.getPlayer(uuid).sendMessage("§cwait " + formatSeconds((maxTime* 1000L -(System.currentTimeMillis() - rewardMap.get(uuid).getReward(rewardKey)))/1000) + " " + message);
        return false;
    }
    //no reward given and provides end of message string
    public boolean giveRewardMilli(UUID uuid, String rewardKey, int maxTime, String message) {
        if (rewardMap.containsKey(uuid)) {
            if (rewardMap.get(uuid).rewardExists(rewardKey)) {
                if (System.currentTimeMillis() - rewardMap.get(uuid).getReward(rewardKey) > maxTime) {
                    rewardMap.get(uuid).putReward(rewardKey);

                    return true;
                }

            } else {
                rewardMap.get(uuid).putReward(rewardKey);
                return true;
            }

        } else {
            rewardMap.put(uuid, new RewardProfile(uuid));
            rewardMap.get(uuid).putReward(rewardKey);

            return true;
        }
        Bukkit.getPlayer(uuid).sendMessage(message);
        return false;
    }


    //sends the message to another player
    public boolean giveReward(UUID uuid,UUID messageer, String rewardKey, int maxTime, String message) {
        if (rewardMap.containsKey(uuid)) {
            if (rewardMap.get(uuid).rewardExists(rewardKey)) {
                if (System.currentTimeMillis() - rewardMap.get(uuid).getReward(rewardKey) > maxTime * 1000L) {
                    rewardMap.get(uuid).putReward(rewardKey);

                    return true;
                }

            } else {
                rewardMap.get(uuid).putReward(rewardKey);
                return true;
            }

        } else {
            rewardMap.put(uuid, new RewardProfile(uuid));
            rewardMap.get(uuid).putReward(rewardKey);

            return true;
        }
        Bukkit.getPlayer(messageer).sendMessage("§cwait " + formatSeconds((maxTime* 1000L -(System.currentTimeMillis() - rewardMap.get(uuid).getReward(rewardKey)))/1000) + " " + message);
        return false;
    }


    //gives no reward but provides timer functionality
    public boolean giveReward(UUID uuid, String rewardKey, int maxTime) {
        if (rewardMap.containsKey(uuid)) {
            if (rewardMap.get(uuid).rewardExists(rewardKey)) {
                if (System.currentTimeMillis() - rewardMap.get(uuid).getReward(rewardKey) > maxTime * 1000L) {
                    rewardMap.get(uuid).putReward(rewardKey);

                    return true;
                }

            } else {
                rewardMap.get(uuid).putReward(rewardKey);
                return true;
            }

        } else {
            rewardMap.put(uuid, new RewardProfile(uuid));
            rewardMap.get(uuid).putReward(rewardKey);

            return true;
        }
        Bukkit.getPlayer(uuid).sendMessage("§cwait " + formatSeconds((maxTime* 1000L -(System.currentTimeMillis() - rewardMap.get(uuid).getReward(rewardKey)))/1000) + " to do this again");
        return false;
    }

   //gives reward of money
    public boolean giveReward(Player player, String rewardKey, int maxTime, int money) {
        if (rewardMap.containsKey(player.getUniqueId())) {
            if (rewardMap.get(player.getUniqueId()).rewardExists(rewardKey)) {
                if (System.currentTimeMillis() - rewardMap.get(player.getUniqueId()).getReward(rewardKey) > maxTime * 1000L) {
                    rewardMap.get(player.getUniqueId()).putReward(rewardKey);
                    main.givePlayerMoney(player.getName(), money);

                    return true;
                }

            } else {
                rewardMap.get(player.getUniqueId()).putReward(rewardKey);
                main.givePlayerMoney(player.getName(), money);

                return true;
            }

        } else {
            rewardMap.put(player.getUniqueId(), new RewardProfile(player.getUniqueId()));
            rewardMap.get(player.getUniqueId()).putReward(rewardKey);
            main.givePlayerMoney(player.getName(), money);

            return true;
        }
        player.sendMessage("§cwait " + formatSeconds((maxTime* 1000L -(System.currentTimeMillis() - rewardMap.get(player.getUniqueId()).getReward(rewardKey)))/1000) + "s to claim this reward");
        return false;
    }

    //gives reward of item
    public boolean giveReward(Player player, String rewardKey, int maxTime, ItemStack itemStack) {
        if (rewardMap.containsKey(player.getUniqueId())) {
            if (rewardMap.get(player.getUniqueId()).rewardExists(rewardKey)) {
                if (System.currentTimeMillis() - rewardMap.get(player.getUniqueId()).getReward(rewardKey) > maxTime * 1000L) {
                    rewardMap.get(player.getUniqueId()).putReward(rewardKey);
                    player.getInventory().addItem(itemStack);
                    return true;
                }

            } else {

                rewardMap.get(player.getUniqueId()).putReward(rewardKey);
                player.getInventory().addItem(itemStack);
                return true;
            }

        } else {
            rewardMap.put(player.getUniqueId(), new RewardProfile(player.getUniqueId()));
            rewardMap.get(player.getUniqueId()).putReward(rewardKey);
            player.getInventory().addItem(itemStack);
            return true;
        }
        player.sendMessage("§cwait " + formatSeconds((maxTime* 1000L -(System.currentTimeMillis() - rewardMap.get(player.getUniqueId()).getReward(rewardKey)))/1000) + "s to claim this reward");
        return false;
    }



}

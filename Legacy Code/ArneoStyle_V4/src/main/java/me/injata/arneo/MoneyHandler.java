package me.injata.arneo;

import me.injata.arneo.timerewards.TimedReward;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.*;

public class MoneyHandler implements Listener {

    private Main main;


    private static final int STARTING_CASH = 5000;

    private HashMap<String, Integer> balances = new HashMap<>();

    private TimedReward timedReward;


    public MoneyHandler(Main main) {
        this.main = main;
        timedReward = new TimedReward(main);
    }
    public void removeBalance(String playername) {
        balances.remove(Bukkit.getOfflinePlayer(playername).getUniqueId().toString());
    }
    public void removeAccount(String accountName) {
        accountName= "_account_"+accountName;
        balances.remove(accountName);
    }

    public float getBalance(String playername) {
        return balances.getOrDefault(Bukkit.getOfflinePlayer(playername).getUniqueId().toString(),-1)/100f;
    }

    public float getBalanceAccount(String accountName) {

        accountName= "_account_"+accountName;
        return balances.getOrDefault(accountName,-1)/100f;
    }

    public float getBalance(UUID player) {
        return balances.getOrDefault(player.toString(), -1)/100f;
    }

    public float getBalance(OfflinePlayer player) {
        return balances.getOrDefault(player.getUniqueId().toString(),-1)/100f;
    }


    public void takeMoney(String playerName, float amount) {
        String key = Bukkit.getOfflinePlayer(playerName).getUniqueId().toString();
        balances.put(key, balances.getOrDefault(key,STARTING_CASH)-(int)(amount*100));
    }

    public void takeAccountMoney(String accountName, float amount) {
        accountName= "_account_"+accountName;
        balances.put(accountName, balances.getOrDefault(accountName,STARTING_CASH)-(int)(amount*100));
    }

    public void giveMoney(String playerName, float amount) {
        String key = Bukkit.getOfflinePlayer(playerName).getUniqueId().toString();
        balances.put(key, balances.getOrDefault(key,STARTING_CASH)+(int)(amount*100));
    }

    public void giveAccountMoney(String accountName, float amount) {
        accountName= "_account_"+accountName;
        balances.put(accountName, balances.getOrDefault(accountName,STARTING_CASH)+(int)(amount*100));
    }

    public void resetBalance(String playerName) {
        String key = Bukkit.getOfflinePlayer(playerName).getUniqueId().toString();
        balances.put(key, STARTING_CASH);
    }
    public void resetAccountBalance(String accountName) {
        accountName= "_account_"+accountName;
        balances.put(accountName, STARTING_CASH);
    }

    public void setBalance(String playerName, float amount) {
        String key = Bukkit.getOfflinePlayer(playerName).getUniqueId().toString();
        balances.put(key, (int)(amount*100));
    }
    public void setAccountBalance(String accountName, float amount) {
        accountName= "_account_"+accountName;
        balances.put(accountName, (int)(amount*100));
    }

    public boolean accountExists(String accountName) {
        accountName= "_account_"+accountName;
        return balances.containsKey(accountName);
    }
    public boolean balanceExists(String playerName) {
        String key = Bukkit.getOfflinePlayer(playerName).getUniqueId().toString();
        return balances.containsKey(key);
    }

    @EventHandler
    public void joinSetData(PlayerJoinEvent e) {
        if (!balances.containsKey(e.getPlayer().getUniqueId().toString())) {
            balances.put(e.getPlayer().getUniqueId().toString(), STARTING_CASH);
        }
        updateTopBalance(e.getPlayer().getUniqueId().toString());

        String marriageName = main.getMarriageHandler().getPlayerClan(e.getPlayer().getUniqueId());

        if (marriageName !=null) {
            marriageName = main.getMarriageHandler().getStringClanName(marriageName);
            if (!accountExists(marriageName)) {
                setAccountBalance(marriageName, 0);
            }
            updateTopBalance("_account_"+marriageName);

        }
    }

    @EventHandler
    public void onDisconnect(PlayerQuitEvent e) {

        updateTopBalance(e.getPlayer().getUniqueId().toString());

    }

    private void updateTopBalance(String name) {




        String playername = name;

        boolean isAccount = false;

        if (!name.contains("_account_")){
        //    name = name.replace("_account_","");

            playername = Bukkit.getOfflinePlayer(UUID.fromString(name)).getName();
        }  else{
            isAccount = true;
        }


        for (int i = 0; i < topBalance.size(); i++) {
            if (topBalance.get(i).getUuid().equals(name)) {
                topBalance.remove(i);
                i = i - 1;
            }
        }


        if (isAccount) {
            int amount = (int)(getBalanceAccount(name.replace("_account_",""))*100);
            topBalance.add(new MoneyProfile(name, playername, amount));
        } else {
            int amount = (int)(getBalance(playername)*100);
            topBalance.add(new MoneyProfile(name, playername, amount));
        }

        Collections.sort(topBalance);

        while (topBalance.size() > 10) {
            topBalance.remove(10);


        }

        editLeaderboard();


    }
    private void editLeaderboard() {
        if (Bukkit.getWorld("world_old")==null) {
            return;
        }

        if (!main.getHolograms().hologramExists("balance")) {
            main.getHolograms().createHologram("balance", "world_old", -100, 66, 103.5, 90,  0);
        }
        StringBuilder text2 = new StringBuilder("§a§lMoney");
        for (int i = 0; i < topBalance.size(); i++) {
            text2.append("\n").append(ChatColor.AQUA).append("#").append(i + 1).append(" ").append(topBalance.get(i).getName()
                    .replace("_account_","")).append(": ").append(String.format("%.2f",topBalance.get(i).getTime()/100f));
        }
        main.getHolograms().setHologramText("balance", text2.toString());

    }

    public void save() {

        for (Map.Entry<String, Integer> entry : balances.entrySet()) {

            main.getConfig().set("balances." + entry.getKey(), entry.getValue()+"");

        }


        main.saveConfig();

    }


    private ArrayList<MoneyProfile> topBalance;
    public void restore() {
        topBalance = new ArrayList<>();
        if (main.getConfig().contains("balances")) {
            main.getConfig().getConfigurationSection("balances").getKeys(false).forEach(key -> {
                @SuppressWarnings("unckeced")
                String thing = main.getConfig().get("balances." + key).toString();
                balances.put(key, Integer.parseInt(thing));
                updateTopBalance(key);
            });
            main.getConfig().set("balances", null);
        }


    }



}

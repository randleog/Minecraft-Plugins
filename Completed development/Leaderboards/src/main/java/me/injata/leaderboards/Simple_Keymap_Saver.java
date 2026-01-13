package me.injata.leaderboards;

import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

public class Simple_Keymap_Saver {
    private Main main;


    private Map<String, Map<String, LeaderboardSettingProfile>> leaderboards;


    public Simple_Keymap_Saver(Main main) {
        this.main = main;
        leaderboards = new HashMap<>();

    }


    public Set<String> getleaderboardcategories() {
        return leaderboards.keySet();
    }

    public boolean doesCategoryExist(String name) {
        return leaderboards.containsKey(name);
    }


    public String getLeaderboardHologramText(String category, String leaderboard) {
        return "§a- " + leaderboard.replace("_"," ")+ " -\n" +leaderboards.get(category).get(leaderboard).getLeaderboardText(main);


    }


    public void addLeaderboardCategory(String category) {
        if (!leaderboards.containsKey(category)) {
            leaderboards.put(category, new HashMap<>());
        }

    }


    public void setLeaderboardOrdering(String category, String leaderboard, int order) {
        leaderboards.get(category).get(leaderboard).setOrdering(order);
    }

    public void forceSortLeaderboard(String category, String leaderboard) {
        leaderboards.get(category).get(leaderboard).forceSort();
    }

    public void wipeLeaderboard(String category, String key) {
        leaderboards.get(category).get(key).setLeaderboardEntries(new LinkedList<>());
    }

    public void addLeaderboardKey(String category, String key, boolean announceleaderboardchanges, boolean only1PlayerPerRecord, int leaderboardSize) {

        if (leaderboards.containsKey(category)) {
            if (!leaderboards.get(category).containsKey(key)) {
                leaderboards.get(category).put(key, new LeaderboardSettingProfile());
                leaderboards.get(category).get(key).setAnnounceLeaderboardChanges(announceleaderboardchanges);
                leaderboards.get(category).get(key).setOnly1PlayerPerRecord(only1PlayerPerRecord);
                leaderboards.get(category).get(key).setLeaderboardSize(leaderboardSize);
            } else {
                leaderboards.get(category).get(key).setAnnounceLeaderboardChanges(announceleaderboardchanges);
                leaderboards.get(category).get(key).setOnly1PlayerPerRecord(only1PlayerPerRecord);
                leaderboards.get(category).get(key).setLeaderboardSize(leaderboardSize);
            }
        }

    }

    public void toggleLeaderboardAnnounceLeaderboardChanges(String category, String key, boolean announceLeaderboardChanges) {

        if (leaderboards.containsKey(category)) {
            if (leaderboards.get(category).containsKey(key)) {
                leaderboards.get(category).get(key).setAnnounceLeaderboardChanges(announceLeaderboardChanges);
            }
        }

    }

    public void toggleLeaderboardonly1PlayerPerRecord(String category, String key, boolean only1PlayerPerRecord) {

        if (leaderboards.containsKey(category)) {
            if (leaderboards.get(category).containsKey(key)) {
                leaderboards.get(category).get(key).setOnly1PlayerPerRecord(only1PlayerPerRecord);
            }
        }

    }


    public LeaderboardSettingProfile getLeaderboard(String category, String value) {

        return leaderboards.get(category).get(value);
    }

    public boolean addLeaderboardEntry(String category, String key, double value, long date, UUID player) {

        if (leaderboards.containsKey(category)) { //EG parkour
            if (!leaderboards.get(category).containsKey(key)) {
                leaderboards.get(category).put(key, new LeaderboardSettingProfile());
            }
            leaderboards.get(category).get(key).addEntry(value, date, key, player,category);

            if (main.getHologramManager() !=null) {
                main.getHologramManager().setTextPoolEntry(category + "_" + key, getLeaderboardHologramText(category, key));
            }
            return true;

        }
        return false;
    }


    public Map<String, LeaderboardSettingProfile> getLeaderboardNames(String category) {
        return leaderboards.get(category);
    }


    private String getSafeData(String val) {
        return val.replace(".", "!!!!");

    }

    private String getOriginalData(String val) {
        return val.replace("!!!!", ".");

    }

    public void saveData() {


        for (String category : leaderboards.keySet()) {

            for (String s : leaderboards.get(category).keySet()) {
                LeaderboardSettingProfile lsp = leaderboards.get(category).get(s);
                main.getConfig().set("leaderboardSetting." + category + "." + s, lsp.getConfigData());


                List<LeaderboardEntry> list = leaderboards.get(category).get(s).getLeaderboardEntries();
                for (int i = 0; i < list.size(); i++) {
                    main.getConfig().set("leaderboard." + category + "." + s + "." + i, list.get(i).getConfigData());
                }

            }


        }

        main.saveConfig();

        leaderboards = new HashMap<>();

    }


    //  public void wipeData() {


    //    this.saveConfig();

    //   }


    public void restoreData() {


        if (!main.getConfig().contains("leaderboardSetting")) {
            return;
        }

        main.getConfig().getConfigurationSection("leaderboardSetting").getKeys(false).forEach(category -> {


            main.getConfig().getConfigurationSection("leaderboardSetting." + category).getKeys(false).forEach(key -> {
                LeaderboardSettingProfile lsp = new LeaderboardSettingProfile(main.getConfig().get("leaderboardSetting." + category + "." + key).toString());
                if (!leaderboards.containsKey(category)) {
                    leaderboards.put(category, new HashMap<>());
                }

                leaderboards.get(category).put(key, lsp);
            });
        });
        if (!main.getConfig().contains("leaderboard")) {
            return;
        }
        main.getConfig().getConfigurationSection("leaderboard").getKeys(false).forEach(category -> {
            main.getConfig().getConfigurationSection("leaderboard." + category).getKeys(false).forEach(key -> {
                LinkedList<LeaderboardEntry> entries = new LinkedList<>();
                LeaderboardSettingProfile lsp = leaderboards.get(category).get(key);
                for (int i = 0; i < lsp.getLeaderboardSize(); i++) {
                    if (main.getConfig().contains("leaderboard." + category + "." + key + "." + i)) {
                        entries.add(new LeaderboardEntry(main.getConfig().get("leaderboard." + category + "." + key + "." + i).toString(), key));
                    }
                }

                lsp.setLeaderboardEntries(entries);
                leaderboards.get(category).put(key, lsp);

            });

        });
        main.getConfig().set("leaderboard",null);
        main.getConfig().set("leaderboardSetting", null);
    }

}

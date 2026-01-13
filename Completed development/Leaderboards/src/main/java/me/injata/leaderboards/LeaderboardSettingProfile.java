package me.injata.leaderboards;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.*;

public class LeaderboardSettingProfile {

    private boolean announceLeaderboardChanges;
    private boolean only1PlayerPerRecord;

    private int ordering;


    private int leaderboardSize = 10;

    private List<LeaderboardEntry> leaderboardEntries;


    public LeaderboardSettingProfile() {
        announceLeaderboardChanges = false;
        only1PlayerPerRecord = false;
        ordering = 1;

        leaderboardEntries = new LinkedList<>();

    }



    //only to be used when you assume the data already matches the criteria.
    public void setLeaderboardEntries(LinkedList<LeaderboardEntry> newEntries) {
        this.leaderboardEntries = newEntries;
    }

    public void setOrdering(int ordering) {
        this.ordering = ordering;
        forceSort();
    }

    public LeaderboardSettingProfile(String configData) {
        String[] values = configData.split(",");

        announceLeaderboardChanges = (values[0]).equals("1");
        only1PlayerPerRecord = (values[1]).equals("1");
        leaderboardSize = Integer.parseInt((values[2]));

        leaderboardEntries = new LinkedList<>();

    }

    public String getConfigData() {
        return (isAnnounceLeaderboardChanges() ? "1":"0")
        + "," + (isOnly1PlayerPerRecord() ? "1":"0") + "," +getLeaderboardSize();
    }

    public int getLeaderboardSize() {
        return leaderboardSize;
    }

    public boolean isAnnounceLeaderboardChanges() {
        return announceLeaderboardChanges;
    }
    public boolean isOnly1PlayerPerRecord() {
        return only1PlayerPerRecord;
    }

    public List<LeaderboardEntry> getLeaderboardEntries() {
        return leaderboardEntries;
    }

    public void setAnnounceLeaderboardChanges(boolean value) {
        this.announceLeaderboardChanges = value;
    }

    public void setOnly1PlayerPerRecord(boolean value) {
        this.only1PlayerPerRecord = value;
    }

    public void setLeaderboardSize(int size) {
        this.leaderboardSize = size;
    }

    public String getLeaderboardText(Main main) {
        String output = "";
        int pos = 1;
        for (LeaderboardEntry l : leaderboardEntries) {
            output = output +"§a#"+ pos + ": " +l.getDisplayData(main)+" \n";
            pos++;
        }

        return output;
    }


    public int getLeaderboardIndex(UUID player) {
        for (int i = 0; i < leaderboardEntries.size(); i++) {
            if (leaderboardEntries.get(i).getPlayer().equals(player) ) {
                return i+1;
            }
        }
        return -1;
    }

    public int getLeaderboardIndex(long date, UUID player) {
        for (int i = 0; i < leaderboardEntries.size(); i++) {
            if (leaderboardEntries.get(i).getDate()==date && leaderboardEntries.get(i).getPlayer().equals(player) ) {
                return i+1;
            }
        }
        return -1;
    }

    public void forceSort() {
        leaderboardEntries.sort(new LeaderboardEntryComparator(ordering));
    }

    public void announce(Player player, String category, String leaderboard, int index, double value, LeaderboardEntry.ENTRY_FORMAT format) {
        Bukkit.broadcastMessage("§a[" + (category.charAt(0)+"").toUpperCase()+category.substring(1).toLowerCase() +" Leaderboard update] "
                +player.getDisplayName() + " has achieved " + format.getFormat(value) + " for " + leaderboard + ", now #"+index);
    }

    public boolean addEntry(double entry, long date, String leaderboardName, UUID player, String category) {


        leaderboardEntries.add(new LeaderboardEntry(entry, player, date, leaderboardName));
        leaderboardEntries.sort(new LeaderboardEntryComparator(ordering));
        boolean isNewRecord = true;

        if (only1PlayerPerRecord) {
            ArrayList<LeaderboardEntry> toRemove = new ArrayList<>();
            boolean playerAlreadyFound = false;
            for (int i = 0; i < leaderboardEntries.size(); i++) {
                if (leaderboardEntries.get(i).getPlayer().equals(player)) {
                    if (playerAlreadyFound) {
                        toRemove.add(leaderboardEntries.get(i));
                    }
                    playerAlreadyFound = true;
                }
            }

            for (LeaderboardEntry l : toRemove) {
                leaderboardEntries.remove(l);
                if (l.getDate() == date) {
                    isNewRecord = false;
                }
            }
        }


        while (leaderboardEntries.size() > leaderboardSize) {

            if (leaderboardEntries.getLast().getDate() == date && leaderboardEntries.getLast().getPlayer().equals(player)) {
                leaderboardEntries.removeLast();
                return false;
            } else {
                leaderboardEntries.removeLast();
            }
        }

        if (isNewRecord && announceLeaderboardChanges) {
            Player playerU = Bukkit.getPlayer(player);
            announce(playerU,category, leaderboardName, getLeaderboardIndex(date,player), entry, LeaderboardEntry.ENTRY_FORMAT.S);
        }
        return isNewRecord;
    }
}

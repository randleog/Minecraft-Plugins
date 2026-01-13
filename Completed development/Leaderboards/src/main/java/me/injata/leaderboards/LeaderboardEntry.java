package me.injata.leaderboards;

import org.bukkit.Bukkit;

import java.util.ArrayList;
import java.util.UUID;

public class LeaderboardEntry{

    private double entry;
    private UUID player;
    private long date;
    private String leaderboardName;
    private ENTRY_FORMAT units = ENTRY_FORMAT.normal;

    public LeaderboardEntry(double entry, UUID player, long date, String leaderboardName) {
        this.entry = entry;
        this.player = player;
        this.date = date;
        this.leaderboardName = leaderboardName;

    }



    public LeaderboardEntry(String configData, String leaderboardName) {
        String[] values = configData.split(",");

        this.entry = Double.parseDouble(values[2]);
        this.player = UUID.fromString(values[0]);
        this.date = Long.parseLong(values[1]);
        this.leaderboardName = leaderboardName;

    }

 //   public String getText() {
    //    return main.getPlayerName(player) + ": " + units.getFormat(entry) + " on " + Main.formatDate(date);

  //  }

    public void setUnits(String units)
    {
        try {
            this.units = ENTRY_FORMAT.valueOf(units);
        } catch (IllegalArgumentException e) {
            this.units = ENTRY_FORMAT.normal;
            System.out.println("this type of formatting hasnt been implemented: " + units);
        }
    }

    public String getDisplayData(Main main) {

        return main.getPlayerName(player) + ": " + units.getFormat(entry) + " on " + Main.formatDate(date);
    }
    public String getFullDisplayData(Main main) {

        return main.getPlayerName(player) + ": " + units.getFormat(entry) + " on " + Main.formatDateTime(date);
    }

    public String getConfigData() {
        return getPlayer()+","+getDate()+","+getEntry();
    }


    public double getEntry() {
        return entry;
    }

    public long getDate() {
        return date;
    }

    public String getLeaderboardName() {
        return leaderboardName;
    }

    public UUID getPlayer() {
        return player;
    }


    interface FormatProperty {
        String getFormat(double entry);

    }

    public static enum ENTRY_FORMAT implements FormatProperty {
        TIME {
            @Override
            public String getFormat(double entry) {
                int minutes = (int) (entry/60);
                double seconds = (entry-minutes*60);

                return (minutes>0 ? minutes + "m ":"") + seconds + "s";
            }
        },
        S {
            @Override
            public String getFormat(double entry) {
                return entry + "s";
            }
        },
        normal {
            @Override
            public String getFormat(double entry) {
                return entry+"";
            }
        };
    }



}

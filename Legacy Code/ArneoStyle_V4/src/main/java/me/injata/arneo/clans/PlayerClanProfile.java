package me.injata.arneo.clans;

import java.util.UUID;

public class PlayerClanProfile implements Comparable<PlayerClanProfile>{

    private UUID uuid;
    private String playerName;

    private String clan;

    private double contributions;

    public PlayerClanProfile(UUID uuid, String playerName, String clan, double xp) {
        this.clan = clan;
        this.uuid = uuid;
        this.playerName = playerName;
        this.contributions = xp;

    }

    public double getContributions() {
        return contributions;
    }

    public void giveContributions(double amount) {
        contributions+=amount;
    }
    public UUID getUuid() {
        return uuid;
    }

    public String getPlayerName() {
        return playerName;
    }

    public String getClan() {
        return clan;
    }

    public String toString() {
        return uuid.toString() + " " + playerName + " " + clan + " " + contributions;
    }


    @Override
    public int compareTo(PlayerClanProfile o) {
       return (int)o.getContributions()-(int)this.contributions;
    }
}

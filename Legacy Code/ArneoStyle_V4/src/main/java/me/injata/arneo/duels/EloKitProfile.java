package me.injata.arneo.duels;

import java.util.UUID;

public class EloKitProfile implements Comparable<EloKitProfile> {


    private int elo;

    private UUID uuid;

    public EloKitProfile(UUID uuid) {
        this.uuid = uuid;
        elo = 0;
    }



    public int getElo() {
        return elo;
    }

    public UUID getUuid() {
        return uuid;
    }


    public void setElo(int elo) {
        this.elo = elo;
    }

    public String toString() {
        return uuid.toString() + " " + elo;
    }


    @Override
    public int compareTo(EloKitProfile o) {
        return o.getElo()-getElo();
    }
}

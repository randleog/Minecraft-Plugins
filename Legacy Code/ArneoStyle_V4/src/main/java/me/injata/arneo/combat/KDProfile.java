package me.injata.arneo.combat;

import java.util.UUID;

public class KDProfile implements Comparable<KDProfile>{
    private double kills;
    private UUID uuid;
    private String name;

    public KDProfile(UUID uuid, String name, double kills) {
        this.uuid = uuid;
        this.kills = kills;
        this.name = name;
    }

    public double getKD() {
        return kills;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public UUID getUuid() {
        return uuid;
    }

    public String toString() {
        return uuid + " " + kills;
    }


    @Override
    public int compareTo(KDProfile kdProfile) {
        return (((int)(1000*(kdProfile).getKD()) - (int)(kills*1000)));
    }
}

package me.injata.arneo.combat;

import java.util.UUID;

public class KillerProfile implements Comparable<KillerProfile>{
    private int kills;
    private UUID uuid;
    private String name;

    public KillerProfile(UUID uuid, String name, int kills) {
        this.uuid = uuid;
        this.kills = kills;
        this.name = name;
    }

    public int getKills() {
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
    public int compareTo(KillerProfile o) {
        return (((o).getKills() - kills));
    }
}

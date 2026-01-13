package me.injata.arneo;


import java.util.UUID;

public class PlaytimeProfile implements Comparable<PlaytimeProfile>{
    private int time;
    private UUID uuid;
    private String name;

    public PlaytimeProfile(UUID uuid, String name, int kills) {
        this.uuid = uuid;
        this.time = kills;
        this.name = name;
    }

    public int getTime() {
        return time;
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
        return uuid + " " + time;
    }




    @Override
    public int compareTo(PlaytimeProfile p) {
        return (((p).getTime() -getTime()));
    }
}

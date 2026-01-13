package me.injata.arneo;


import java.util.UUID;

public class MoneyProfile implements Comparable<MoneyProfile>{
    private int time;
    private String id;
    private String name;

    public MoneyProfile(String id, String name, int kills) {
        this.id = id;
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

    public String getUuid() {
        return id;
    }

    public String toString() {
        return id + " " + time;
    }




    @Override
    public int compareTo(MoneyProfile p) {
        return (((p).getTime() -getTime()));
    }
}

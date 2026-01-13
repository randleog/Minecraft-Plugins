package me.injata.parkour.parkour;

import java.util.UUID;

public class ParkourTime implements Comparable {
    private UUID uuid;
    private double time;
    private String parkour;
    private String name;

    public ParkourTime(String name, UUID uuid, double time, String parkour) {
        this.uuid=uuid;
        this.time=time;
        this.parkour = parkour;
        this.name = name;
    }

    public UUID getUuid() {
        return uuid;
    }

    public double getTime() {
        return time;
    }

    public String getName() {
        return name;
    }

    public String getParkour() {
        return parkour;
    }

    public String toString() {
        return uuid + " " + time + " " + parkour + " " + name;
    }


    @Override
    public int compareTo(Object o) {
        return (int)((getTime()-((ParkourTime)(o)).getTime())*1000);
    }
}

package me.injata.arneo.parkour;

import java.util.HashMap;
import java.util.UUID;

public class ParkourProfile {
    private UUID uuid;
    private HashMap<String, ParkourTime> parkours;
    private String name;





    public ParkourProfile(String name, UUID uuid) {
        parkours = new HashMap<>();
        this.uuid=uuid;
        this.name = name;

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

    public boolean hasAttempted(String name) {
        return parkours.containsKey(name);
    }


    public ParkourTime getParkour(String name) {
        return parkours.get(name);
    }


    public ParkourTime setParkour(ParkourTime parkourTime) {
        return parkours.put(parkourTime.getParkour(), parkourTime);
    }

    public String toString() {
        String data = "";
        for (String key : parkours.keySet()) {
            data = data + "," + parkours.get(key).toString();
        }
        if (data.length() > 0) {
            data = data.substring(1);
        }
        return uuid +":"+name+ ":" + data;
    }




}

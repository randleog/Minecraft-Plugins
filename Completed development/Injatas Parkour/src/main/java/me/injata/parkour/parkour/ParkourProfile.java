package me.injata.parkour.parkour;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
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

    public ArrayList<String> getParkourList() {
        ArrayList<String> list = new ArrayList<>();
        for(Map.Entry<String, ParkourTime> s : parkours.entrySet()) {
            list.add(s.getValue().getParkour() + " " + s.getValue().getTime() + "\n");
        }
        return list;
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

    public void removeParkour(String name) {
         parkours.remove(name);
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

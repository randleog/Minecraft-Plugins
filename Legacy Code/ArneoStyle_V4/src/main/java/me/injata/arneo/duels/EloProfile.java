package me.injata.arneo.duels;

import me.injata.arneo.duels.EloKitProfile;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class EloProfile {


    private static final int DEFAULT_ELO_SCORE = 1400;

    private HashMap<String,Integer> elo;

    private UUID uuid;

    public EloProfile(UUID uuid) {
        this.uuid = uuid;
        elo = new HashMap<>();
    }


    public void addKit(String kitname, Integer value) {
        elo.put(kitname, value);
    }

    public int getEloKit(String kit) {
        if (!elo.containsKey(kit)) {
            elo.put(kit,DEFAULT_ELO_SCORE);
        }
        return elo.get(kit);
    }

    public boolean hasCompleted(String kit) {
        return (elo.containsKey(kit));
    }

    public UUID getUuid() {
        return uuid;
    }


    public EloKitProfile getEloKitProfile(String kit) {
        EloKitProfile eloKitProfile = new EloKitProfile(uuid);
        eloKitProfile.setElo(getEloKit(kit));

        return eloKitProfile;
    }

    public void setEloKit(String kit, Integer newElo) {
        elo.put(kit,newElo);
    }

    public String toString() {

        String message = "";
        for (Map.Entry<String, Integer> entry : elo.entrySet()) {
            message = message + entry.getKey() + ":" + entry.getValue() + " ";
        }

        if (message.length() > 0) {


            if (message.charAt(message.length() - 1) == ' ') {
                message = message.substring(0, message.length() - 1);
            }
        }
        return message;
    }


}





package me.injata.arneo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

public class EasterEggProfile {


    private UUID uuid;

    private ArrayList<String> easterEggs;

    public EasterEggProfile(UUID uuid) {
        easterEggs = new ArrayList<>();

        this.uuid = uuid;
    }

    public boolean hasCollected(String egg) {
        return easterEggs.contains(egg);
    }

    public int getTotal() {
        return easterEggs.size();
    }

    public void collect(String egg) {
        easterEggs.add(egg);
    }


    public String toString() {
        String output = "";

        for (String egg : easterEggs) {
            output = output +":"+egg;
        }

     return output;
    }
}

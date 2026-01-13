package me.injata.ranks;

import java.util.HashMap;
import java.util.Map;

public class RankUserProfile {
    private String name;
    private Map<String,Rank> ranks;


    public RankUserProfile() {
        this.ranks = new HashMap<>();

    }

    public void addRank(String category, Rank rank) {
        this.ranks.put(category,rank);
    }

    public boolean checkAuthority(String permission) {

        return true;
    }

    public boolean checkAuthority(String permission, String category) {

        Rank rank = ranks.get(category);
        return true;
    }

    public String getProfileData() {
        String output = "";
        for (Map.Entry<String, Rank> string : ranks.entrySet()) {
            output = output + string.getKey()+"="+string.getValue().getStringData()+",";
        }
        if (output.length() > 0) {
            output=  output.substring(0, output.length()-1);
        }

        return output;
    }

}

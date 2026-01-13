package me.injata.ranks;

import java.util.HashMap;
import java.util.Map;

public class Rank {
    private String name;
    private String type;
    private HashMap<String,Authority> authorities = new HashMap<>();

    private int rankLevel = 0;


  //  private String


    public Rank(String name, String type) {
        this.name = name;
        this.type = type;
    }

    public int getRankLevel() {
        return this.rankLevel;
    }

    public void setRankLevel(int ranklevel) {
        this.rankLevel = ranklevel;
    }

    public boolean checkAuthority(String type) {
        return authorities.containsKey(type);
    }

    public void addAuthority(Authority authority) {
        authorities.put(authority.getName(),authority);
    }


    //assumes whatever plugin knows what it is doing with the input parameters -> it should be known to be a correct  authority.
    public double getAlteredNumber(String type, String requestType, double input) {
        Authority auth = authorities.get(type);
        if (auth == null) {
            return input;
        }
        if (!(auth instanceof AuthorityNumberAlter)) {
            return input;
        }
        return ((AuthorityNumberAlter)auth).getAlteredNumber(requestType,input);
    }

    //assumes whatever plugin knows what it is doing with the input parameters -> it should be known to be a correct  authority.
    public double getAlteredNumber(String requestType, double input) {

        for (Map.Entry<String, Authority> a : authorities.entrySet()) {
            if ((a instanceof AuthorityNumberAlter)) {
                input = ((AuthorityNumberAlter)a).getAlteredNumber(requestType,input);
            }
        }


        return input;
    }

    //assumes whatever plugin knows what it is doing with the input parameters -> it should be known to be a correct  authority.
    public String getAlteredChatRequest(String message, String displayName) {

        String output = displayName+message;
        for (Map.Entry<String, Authority> a : authorities.entrySet()) {
            if ((a instanceof AuthorityChatAlter)) {
                output = ((AuthorityChatAlter)a).getAlteredChat(a.getKey(),message, displayName);
            }
        }


        return output;
    }


    public String getStringData() {
        return "go fuck yourself";
    }


}

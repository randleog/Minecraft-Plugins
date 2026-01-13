package me.injata.arneo.npcstuff;

import org.bukkit.Bukkit;

import java.util.*;

public class NPCMessages {
    private String npcName;



    private HashMap<String, String> messages; //code, message

    private HashMap<UUID, Integer> playerMessage;
    private HashMap<UUID, Integer> playerChapter;
    private static final String IS_INT_REGEX = "^-?\\d+$";
    private int maxChapter;
    private HashMap<Integer, Integer> maxMessages;

    //tommorow, include text <skip (name of npc) chapter num>

    public NPCMessages(String npcName) {
        maxChapter = 0;
        this.npcName = npcName;
        messages = new HashMap<>();

        maxMessages = new HashMap<>();
        playerMessage = new HashMap<>();
        playerChapter = new HashMap<>();
    }

    public void advanceMessage(UUID uuid) {
        int currentMessage = playerMessage.getOrDefault(uuid, 1);
        playerMessage.put(uuid, Math.min(currentMessage+1, maxMessages.get(playerChapter.getOrDefault(uuid, 1))));
    }
    public void advanceChapter(UUID uuid) {
        playerMessage.put(uuid, 1);
        playerChapter.put(uuid, Math.min(playerChapter.getOrDefault(uuid, 1)+1, maxChapter));
    }

    public void setChapter(UUID uuid, int chapter) {
        playerMessage.put(uuid, 1);
        playerChapter.put(uuid, Math.min(chapter, maxChapter));
    }
    public void setProgress(UUID uuid, int chapter, int message) {
        playerMessage.put(uuid, message);
        playerChapter.put(uuid, chapter);
    }
    public Set<UUID> getPlayers() {
        return playerMessage.keySet();

    }

    public boolean playerExists(UUID player) {
        return playerMessage.containsKey(player);
    }

    public String getPlayerProgress(UUID uuid) {
       return playerChapter.get(uuid) + ";" + playerMessage.get(uuid);
    }

    public void resetPlayer(UUID player) {
        playerChapter.put(player, 1);
        playerMessage.put(player,1);
    }
    public void addMessage(String code, String message) {
        if (code.replace("_", "").matches(IS_INT_REGEX) && code.contains("_")) {
            int chapterNum = Integer.parseInt(code.split("_")[0]);
            int messageNum = Integer.parseInt(code.split("_")[1]);
            if (maxChapter < chapterNum) {
                maxChapter = chapterNum;
            }
            if (maxMessages.getOrDefault(chapterNum, 0) <messageNum) {
                maxMessages.put(chapterNum, messageNum);
            }
        }
        messages.put(code,message);
    }

    public String[] getMessage(UUID uuid) {
        String code = playerChapter.get(uuid) + "_" + playerMessage.get(uuid);
        System.out.println( code + ": " + messages.getOrDefault(code, messages.get("0")));

        String message = messages.getOrDefault(code, messages.get("0"));

        message = message.replace("<level>", Bukkit.getPlayer(uuid).getLevel()+ "");
        message = message.replace("<name>", Bukkit.getPlayer(uuid).getName()+ "");
        message = message.replace("&", "§");
        //tag for recieving an item
        //tag for required level
        //tag that makes another villager go to another chapter

        //format: message/reward/chapter/itemRequirement/levelRequirement

        String[] output = message.split("/");

        return output;
    }

    public String getNpcName() {
        return npcName;
    }





    public String toString() {

        String message = "";


        for(Map.Entry<String,String> entry : messages.entrySet()) {
            message = message + entry.getKey() +":" + entry.getValue() + ";";
        }

        message = message.substring(0,message.length()-1);

        return message;

    }

}

package me.injata.arneo.itemstuff;

import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.UUID;

public class AccessoryProfile {


    private HashMap<String, Integer> cosmetics;

    private UUID uuid;

    private Long lastUpdate;

    public static int convertRomanFull(String full) {
        String[] segments = full.split(" ");

        return convertRoman(segments[segments.length-1]);
    }

    public static int convertRoman(String roman) {
        switch(roman) {
            case "I":
                return 1;
            case "II":
                return 2;
            case "III":
                return 3;
            case "IV":
                return 4;
            case "V":
                return 5;
            case "VI":
                return 6;
            case "VII":
                return 7;
            case "VIII":
                return 8;
            case "IX":
                return 9;
            case "X":
                return 10;
            default:
                return -1;
        }
    }

    public static String convertBack(int decimal) {
        switch(decimal) {
            case 1:
                return "I";
            case 2:
                return "II";
            case 3:
                return "III";
            case 4:
                return "IV";
            case 5:
                return "V";
            case 6:
                return "VI";
            case 7:
                return "VII";
            case 8:
                return "VIII";
            case 9:
                return "IX";
            case 10:
                return "X";
            default:
                return "null";
        }
    }

    public static String getNextRoman(String full) {
        int current = convertRomanFull(full);
        current++;
        String[] segments = full.split(" ");
        return full.replace(" " + segments[segments.length-1], "") + " " + convertBack(current);

    }

    public static boolean isLegalUpgrade(int val) {
        return val<10;
    }



    public AccessoryProfile(UUID uuid, ItemStack[] stacks, Long lastUpdate) {

        cosmetics = new HashMap<>();
        this.uuid = uuid;
        this.lastUpdate = lastUpdate;

        for (ItemStack stack : stacks) {
            if (stack != null) {
                if (stack.getItemMeta() != null) {
                    if (stack.getItemMeta().getDisplayName() != null) {
                        if (!(stack.getItemMeta().getDisplayName().contains(" "))) {
                            cosmetics.put(stack.getItemMeta().getDisplayName(), -1);
                        } else {
                            String[] segments = stack.getItemMeta().getDisplayName().split(" ");

                            int tier = convertRoman(segments[segments.length - 1]);
                            if (tier == -1) {
                                cosmetics.put(stack.getItemMeta().getDisplayName(), -1);
                            } else {
                                cosmetics.put((stack.getItemMeta().getDisplayName()+"!?").replace(segments[segments.length - 1]+"!?",""), tier);
                            }

                        }
                    }
                }
            }
        }
    }



    public Long getLastUpdate() {
        return lastUpdate;
    }

    public boolean hasAccessory(String cosmetic) {
        return cosmetics.containsKey(cosmetic);
    }

    public int getTier(String cosmetic) {
        return cosmetics.getOrDefault(cosmetic,0);
    }

    public UUID getUuid() {
        return  uuid;
    }
}

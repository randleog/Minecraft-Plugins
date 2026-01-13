package me.injata.arneo.itemstuff;

import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.UUID;

public class CosmeticProfile {

    private HashMap<String, Boolean> cosmetics;
    private UUID uuid;

    private Long lastUpdate;


    public CosmeticProfile(UUID uuid, ItemStack[] stacks, Long lastUpdate) {
        cosmetics = new HashMap<>();
        this.uuid = uuid;
        this.lastUpdate = lastUpdate;

        for (ItemStack stack : stacks) {
            if (stack != null) {
                if (stack.getItemMeta() != null) {
                    if (stack.getItemMeta().getDisplayName() != null) {
                        cosmetics.put(stack.getItemMeta().getDisplayName(), Boolean.TRUE);
                    }
                }
            }
        }
    }

    public Long getLastUpdate() {
        return lastUpdate;
    }

    public boolean hasCosmetic(String cosmetic) {
        return cosmetics.containsKey(cosmetic);
    }

    public UUID getUuid() {
        return  uuid;
    }
}

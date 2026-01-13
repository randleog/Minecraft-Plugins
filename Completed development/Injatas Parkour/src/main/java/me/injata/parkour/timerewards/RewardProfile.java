package me.injata.parkour.timerewards;

import java.util.HashMap;
import java.util.UUID;

public class RewardProfile {
    private UUID uuid;
    private HashMap<String, Long> rewardMap;

    public HashMap<String, Long> getRewardMap() {
        return rewardMap;
    }




    public RewardProfile(UUID uuid) {
        this.uuid = uuid;
        rewardMap = new HashMap<>();

    }

    public Long forcePutReward(String rewardKey, Long time) {
        return rewardMap.put(rewardKey, time);
    }
    public Long putReward(String rewardKey) {
        return rewardMap.put(rewardKey, System.currentTimeMillis());
    }

    public boolean rewardExists(String rewardKey) {
        return rewardMap.containsKey(rewardKey);
    }
    public Long getReward(String rewardKey) {
        return rewardMap.get(rewardKey);
    }
}

package me.injata.arneo.combat;

import java.util.UUID;

public class PlayerRepeatKillProfile {

    public static final int TIME_WINDOW = 1000*60*2;

    private UUID uuid;
    private UUID victim;
    private Long time;
    private int kills;


    public PlayerRepeatKillProfile(UUID uuid, UUID victim, Long time) {
        kills = 1;
        this.time = time;
        this.victim = victim;
        this.uuid = uuid;
    }

    public int getKills() {
        return kills;
    }

    public Long getTime() {
        return time;
    }

    public UUID getVictim() {
        return victim;
    }

    public void updateTime() {
        if (System.currentTimeMillis()-time > TIME_WINDOW) {

            time = System.currentTimeMillis();
            kills = 1;
        }
    }


    public void addVictim(UUID uuid) {
        if (System.currentTimeMillis()-time > TIME_WINDOW) {

            time = System.currentTimeMillis();
            kills = 1;

        } else  if (uuid.equals(this.victim)) {
            kills += 1;
            time = System.currentTimeMillis();
            return;
        }
        this.victim = uuid;
        time = System.currentTimeMillis();
        kills = 1;
    }
}

package me.injata.arneo;

import net.milkbowl.vault.chat.Chat;

public class ChatGameAnswer {
    private Long time;
    private int money;
    private String host;
    public ChatGameAnswer(Long time, int money, String host) {
        this.time = time;
        this.host = host;
        this.money=money;
    }

    public String getHost() {
        return host;
    }

    public Long getTime() {
        return time;
    }

    public int getMoney() {
        return money;
    }

}

package me.injata.arneo.duels;

import me.injata.arneo.duels.DuelEvent;
import me.injata.arneo.duels.DuelHandler;

import java.util.ArrayList;
import java.util.UUID;

public class DuelRequest {

    private UUID host;
    private UUID invite;
    private boolean accepted;
    private UUID[] invites;
    private ArrayList<UUID> acceptedList;
    private int prizePool = 0;

    private DuelHandler handler;

    private String kitName;

    private DuelHandler.DuelType duelType;

    public DuelRequest(UUID host, UUID invite, String kitName, DuelHandler handler) {
        this.handler = handler;
        this.invite = invite;
        this.host = host;
        accepted = false;
        this.kitName = kitName;
        this.duelType = DuelHandler.DuelType.Normal;
    }

    public DuelRequest(UUID host, DuelHandler.DuelType duelType, String kitName, DuelHandler handler, UUID...invites) {
        this.invites = invites;
        this.handler = handler;
        this.host = host;
        this.kitName = kitName;
        this.acceptedList = new ArrayList<>();
        this.duelType = duelType;
        this.duelType = DuelHandler.DuelType.ClanWar;
    }



    public boolean hasEveryoneAccepted() {
        if (duelType.equals(DuelHandler.DuelType.Normal)) {
            return accepted;
        } else {
            for (UUID invite : invites) {
                if (!acceptedList.contains(invite)) {
                    return false;
                }
            }
            return true;
        }
    }

    public void accept(UUID acceper) {
        if (duelType.equals(DuelHandler.DuelType.Normal)) {
            accepted = true;
        } else {
            acceptedList.add(acceper);
        }

    }



    public DuelHandler.DuelType getDuelType() {
        return duelType;
    }

    public DuelEvent getEvent() {
        DuelEvent duelEvent = new DuelEvent(duelType, kitName, prizePool, handler);
        for (UUID uuid : getMembers()) {
            duelEvent.addPlayer(uuid);
        }
        return duelEvent;
    }

    public void addPrize(int amount) {
        prizePool+=amount;
    }

    public int getPrizePool() {
        return prizePool;
    }


    public ArrayList<UUID> getMembers() {
        if (duelType.equals(DuelHandler.DuelType.Normal)) {
            ArrayList<UUID> members = new ArrayList<>();
            members.add(host);
            members.add(invite);
            return members;
        } else {
            ArrayList<UUID> members = new ArrayList<>();
            members.addAll(acceptedList);
            members.add(host);
            return members;


        }
    }

    public String getKitName() {
        return kitName;
    }


    public UUID getHost() {
        return host;
    }


    public UUID getInvite() {
        return invite;
    }
}

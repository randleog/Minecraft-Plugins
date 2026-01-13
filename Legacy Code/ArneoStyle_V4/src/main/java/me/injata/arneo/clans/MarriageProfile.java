package me.injata.arneo.clans;
import java.util.LinkedList;
import java.util.List;
import java.util.UUID;

public class MarriageProfile implements Comparable<MarriageProfile>{

    private String name;

    private UUID owner;

    private List<String> players;

    private int xp;




    //todo: clan storage, clan house setting (owner only)
    public MarriageProfile(String name, UUID owner, int xp) {
        players = new LinkedList<>();
        players.add(owner.toString());
        this.name = name;
        this.xp = xp;

        this.owner = owner;
    }

    public MarriageProfile(String name, UUID owner, List<String> players, int xp) {
        this.players = players;
        this.name = name;

        this.xp = xp;
        this.owner = owner;
    }

    public int getXp() {
        return xp;
    }

    public void addPlayer(UUID player) {
        players.add(player.toString());

    }

    public void giveXp(double amount) {
        this.xp+=amount;
    }

    public void removePlayer(UUID player) {

        players.remove(player.toString());
    }

    public int getVaultSize() {
        return 9;
    }

    public void setOwner(UUID uuid) {
        this.owner = uuid;
    }




    public List<String> getPlayers() {
        return players;
    }

    public UUID getOwner() {
        return owner;
    }

    public String toString() {
        return name + " " + owner + " " + String.join(",",players) + " " + xp;
    }

    @Override
    public int compareTo(MarriageProfile o) {
        return o.getXp()-xp;
    }
}

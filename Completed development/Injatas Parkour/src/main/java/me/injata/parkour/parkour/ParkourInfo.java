package me.injata.parkour.parkour;

public class ParkourInfo {
    private String name;
    private String world;
    private int[] location;
    private int money;
    private int xp;

    public ParkourInfo(String name, int money, int xp, String location) {
        this.name = name;
        this.xp = xp;
        this.money = money;
        String[] bufferLocation = location.split("_");
        this.location = new int[]{Integer.parseInt(bufferLocation[0]),Integer.parseInt(bufferLocation[1]),Integer.parseInt(bufferLocation[2])};
        this.world = bufferLocation[3];
    }

    public String getWorld() {
        return world;
    }

    public String getName() {
        return name;
    }

    public int getMoney() {
        return money;
    }

    public int getXp() {
        return xp;
    }

    public int[] getLocation() {
        return location;
    }


}

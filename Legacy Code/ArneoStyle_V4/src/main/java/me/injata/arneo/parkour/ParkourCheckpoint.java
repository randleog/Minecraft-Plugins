package me.injata.arneo.parkour;

public class ParkourCheckpoint {
    private String name;
    private int x;
    private int y;
    private int z;

    private Long time;

    public ParkourCheckpoint(String name, int x, int y, int z, Long time) {

        this.name=name;
        this.x=x;
        this.y=y;
        this.z=z;
        this.time=time;
    }

    public Long getTime() {
        return time;
    }


    public int getZ() {
        return z;
    }

    public int getY() {
        return y;
    }

    public int getX() {
        return x;
    }

    public String getName() {
        return name;
    }
}

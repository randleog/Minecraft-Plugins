package me.injata.arneo.parkour;

public class ParkourCurrent {

    private String name;
    private Long time;

    public ParkourCurrent(Long time, String name) {
        this.time = time;
        this.name = name;
    }

    public Long getTime() {
        return time;
    }

    public String getName() {
        return name;
    }
}

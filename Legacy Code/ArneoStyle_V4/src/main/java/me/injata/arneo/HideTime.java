package me.injata.arneo;

public class HideTime {

    int time;
    Long pcTime;

    public HideTime(Long pcTime, int time) {
        this.time = time;
        this.pcTime = pcTime;
    }


    public Long getPcTime() {
        return pcTime;
    }

    public int getTime() {
        return time;
    }
}

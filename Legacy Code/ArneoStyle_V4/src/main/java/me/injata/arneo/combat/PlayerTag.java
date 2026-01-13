package me.injata.arneo.combat;

public class PlayerTag {

    private Long time;
    private String name;




    public PlayerTag(String name, Long time) {

        this.name = name;
        this.time = time;

    }

    public void setTime(Long time) {
        this.time = time;
    }



    public Long getTime() {
        return time;
    }

    public String getName() {
        return name;
    }
}

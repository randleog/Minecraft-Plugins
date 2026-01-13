package me.injata.ranks;

public class Authority {
    private String name;
    private String configSetting;
    private String state;
    private boolean toggle;


    public Authority(String name, String configSetting) {
        this.name = name;
        this.configSetting = configSetting;
    }

    public boolean isOn() {
        return toggle;
    }

    public String getState() {
        return state;
    }


    //in general, the authority should follow its own logic to arrive at a state. however, it can make things easier to override with a state.
    //it is preferable to follow "limited state automation" flows, as a manual configuration may be a state impossible to access otherwise.
    public void setState(String state) {
        this.state = state;
    }

    public void toggle() {
        toggle = !toggle;
    }
    public void setToggle(boolean toggle) {
        this.toggle = toggle;
    }


    public String getName() {
        return name;
    }

    public String getConfigSetting() {
        return configSetting;
    }
}

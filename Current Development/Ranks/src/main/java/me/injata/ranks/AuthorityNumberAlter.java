package me.injata.ranks;

public class AuthorityNumberAlter extends Authority {
    private String action;
    private double alterValue;
    private String acceptableType;

    public AuthorityNumberAlter(String name, String configSetting,String action, double alterValue,String acceptableType) {
        super(name, configSetting);
        this.action = action;
        this.alterValue=alterValue;
        this.acceptableType = acceptableType;
    }


    public double getAlteredNumber(String type, double input) {
        if (!acceptableType.equals(type)) {
            return input;
        }
        switch(action) {
            case "+"-> {
                return input + alterValue;
            }
            case "*"-> {
                return input *alterValue;
            }
        }
        return input*1.0;
    }
}

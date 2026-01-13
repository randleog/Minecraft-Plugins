package me.injata.holograms;

import java.util.HashMap;
import java.util.Map;

public class Simple_Keymap_Saver {
    private Main main;
    private Map<String,Map<String,String>> map;

    public Simple_Keymap_Saver(Main main) {
        this.main = main;
        map = new HashMap<>();
    }


    public boolean entryExists(String category,String key) {
        if (!map.containsKey(category)) {
            return false;
        }
        return map.get(category).containsKey(key);
    }

    public void addCategory(String category) {
        map.put(category, new HashMap<>());
    }


    public void addValue(String category, String key, String value) {
        map.get(category).put(key,value);
    }

    public void removeValue(String category, String key) {
        map.get(category).remove(key);
    }


    public Map<String,String> getValues(String category) {
        return map.get(category);
    }
    public String getValue(String category, String key) {

        return map.get(category).getOrDefault(key,"");
    }

    private String getSafeData(String val) {
        return val.replace(".","!!!!");

    }

    private String getOriginalData(String val) {
        return val.replace("!!!!",".");

    }

    public void saveData() {

            for (String category : map.keySet()) {

                for (String s : map.get(category).keySet()) {
                    main.getConfig().set(category+"." + getSafeData(s), map.get(category).get(s));
                }


            }

            main.saveConfig();
            map  = new HashMap<>();

    }



  //  public void wipeData() {



    //    this.saveConfig();

 //   }


    public void restoreData() {
        for (String category : map.keySet()) {


            if (main.getConfig().contains(category)) {
                main.getConfig().getConfigurationSection(category).getKeys(false).forEach(key -> {
                    addValue(category, getOriginalData(key), main.getConfig().get(category+"." + key).toString());

                });
                main.getConfig().set(category, null);
            }


        }

    }

}

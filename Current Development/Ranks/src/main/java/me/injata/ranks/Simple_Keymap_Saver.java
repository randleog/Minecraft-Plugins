package me.injata.ranks;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Simple_Keymap_Saver {
    private Main main;

    //list of categories, then you search the
    private Map<String,Map<String,String>> map;

    //map of user names, then you search for the category which returns their rank from that category.
    private Map<UUID,RankUserProfile> users;

    public Simple_Keymap_Saver(Main main) {
        this.main = main;
        map = new HashMap<>();
        users = new HashMap<>();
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

    public boolean checkUserPermission(UUID user,String permission) {
        return users.get(user).checkAuthority(permission);
    }
    public boolean checkUserPermission(UUID user,String category,String permission) {
        return users.get(user).checkAuthority(permission,category);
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
            }


        }

    }

}

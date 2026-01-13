package me.injata.ranks;


//import me.clip.placeholderapi.PlaceholderAPI;
import me.injata.ranks.Ranks;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
//import org.alexdev.unlimitednametags.UnlimitedNameTags;
//import org.alexdev.unlimitednametags.config.Settings;
//import org.alexdev.unlimitednametags.packet.PacketNameTag;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.Statistic;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.text.SimpleDateFormat;
import java.util.*;

import static org.bukkit.Bukkit.getServer;

public class ChatHandler implements Listener {

    private Main main;

    public ChatHandler(Main main) {
        this.main = main;


    }


    public static String getLevelColor(int level) {
        level = level / 5;
        return switch (level) {
            case 0 -> "§7";
            case 1 -> "§f";
            case 2 -> "§6";
            case 3 -> "§b";
            case 4, 5 -> "§2";
            case 6, 7 -> "§c";
            case 8, 9 -> "§5";
            default -> "§0";
        };
    }


    @EventHandler(priority = EventPriority.HIGH)
    public void onJoin(PlayerJoinEvent e) {
        e.setJoinMessage("");
        e.getPlayer().setPlayerListName(main.getRanks().getPlayerDisplay(e.getPlayer().getUniqueId())+" "+e.getPlayer().getDisplayName());;
    //    TextComponent name = new TextComponent(level + rank +e.getPlayer().getDisplayName().replace("~",""));



        Bukkit.getScheduler().scheduleSyncDelayedTask(main, () -> {
            Bukkit.getServer().broadcastMessage(Ranks.getJoinMessage(e.getPlayer().getDisplayName()));
         //   new UnlimitedNameTags().get

          //  if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            //    PlaceholderAPI.


         //   }

          //  UnlimitedNameTags unlimitedNameTagPlugin = (UnlimitedNameTags) getServer().getPluginManager().getPlugin("UnlimitedNametags");
           // List<String> name = new LinkedList<>();
          //  List<Settings.Modifier> modifiers = new LinkedList<>();

          //  Settings.LinesGroup l = new Settings.LinesGroup(name, modifiers);
          //  List<Settings.LinesGroup> nameN = new LinkedList<>();
         //   nameN.add(l);
         //   name.add(e.getPlayer().getDisplayName());
        //    PacketNameTag pgt = new PacketNameTag(unlimitedNameTagPlugin, e.getPlayer(), new Settings.NameTag("",nameN, new Settings.Background(false, 0, true, true),1));
        //    unlimitedNameTagPlugin.getNametagManager().getNameTags().put(e.getPlayer().getUniqueId(),pgt);


            //  Bukkit.dispatchCommand(main.getServer().getConsoleSender(),"nametag set name "+ e.getPlayer().getName() + " "+e.getPlayer().getDisplayName());
        }, 40L);




    }
    @EventHandler(priority = EventPriority.HIGH)
    public void onLeave(PlayerQuitEvent e) {
        if (main.getRanks().isFakeLeaver(e.getPlayer().getUniqueId())) {
            e.setQuitMessage("");
        } else {
            e.setQuitMessage(Ranks.getLeaveMessage(e.getPlayer().getDisplayName()));
        }
    }


    public String getHoverText(Player player) {
        String name = main.getRanks().getPlayerRank(player.getUniqueId()).getDisplay() + main.getPlayerName(player.getUniqueId());

        return "§7Name: " + name
                + "\n§7Sent at " + new SimpleDateFormat("HH:mm").format(Calendar.getInstance().getTime())
                + "\n§7Balance: §6"// + String.format("%.2f",main.getEconomy().getBalance(player))
                + "\n§7Level: §b" +  String.format("%.2f",(player.getLevel() + (player.getExp())))
                + "\n§7Kills: §c" + player.getStatistic(Statistic.PLAYER_KILLS)
                + "\n§7Playtime: §e"// + main.formatHours(player.getStatistic(Statistic.PLAY_ONE_MINUTE)/20)
                + "\n§7Daily K/D: §c" //+ String.format("%.2f",((main.getCombatTag().getKills(player)*1.0)/(main.getCombatTag().getDeaths(player)*1.0)))
                + "\n§7Parkour rating: §a" ;//+((int)main.getParkour().getLeaderboardPoints(player.getUniqueId())) + "§7/100";

    }


    public String getAnonymousHoverText() {
        return "§7Name: ???"
                + "\n§7Sent at " + new SimpleDateFormat("HH:mm").format(Calendar.getInstance().getTime())
                + "\n§7The rest is hidden so you"
                + "\n§7cannot trace the messenger.";

    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onChat(AsyncPlayerChatEvent e) {
        String level = "";
        int intlevel =e.getPlayer().getLevel();
        if (intlevel > 99) {
            intlevel = 99;
        }
        //level = Experience.getLevelText(intlevel);
       // if (main.getRanks().isAnonymous(e.getPlayer().getUniqueId())) {
           // level = Experience.getLevelText(-1);
     //   }



        String rank = main.getRanks().getPlayerDisplay(e.getPlayer().getUniqueId());
        if (main.getRanks().isRankHiden(e.getPlayer().getUniqueId())) {
            rank = "";
        }

        level = level + " ";
        e.setMessage(getPingsMessage(e.getMessage()));
        e.setMessage(chatFilter(e.getMessage()).replace(" ", " §7"));





        if (main.getRanks().getPlayerRank(e.getPlayer().getUniqueId()).canColorChat()) {
            e.setMessage(e.getMessage().replace("&","§"));
        }

        if (rank.length() > 0) {
            rank = rank + " ";
        }




        TextComponent name = new TextComponent(level + rank +e.getPlayer().getDisplayName().replace("~",""));
        if (main.getRanks().isFakeLeaver(e.getPlayer().getUniqueId())) {
            if (!main.getRanks().getPlayerRank(e.getPlayer().getUniqueId()).canFakeRank()) {
                e.getPlayer().sendMessage("§cYou cannot send messages while hidden, nerd");
                e.setCancelled(true);
            }
            name = new TextComponent(Ranks.Rank.owner.getDisplay() + " " + "§4????§7");
        } else {

            if (main.getRanks().isAnonymous(e.getPlayer().getUniqueId())) {
                name = new TextComponent("§2[Mod] §cAnonymous§7");
            } else {
                if (main.getRanks().getPlayerRank(e.getPlayer().getUniqueId()).canFakeRank()
                        && main.getRanks().getFakerank(e.getPlayer().getUniqueId()) != null) {
                    name = new TextComponent(level + main.getRanks().getFakerank(e.getPlayer().getUniqueId()).getDisplay() + " " + e.getPlayer().getDisplayName().replace("~", ""));//main.getCosmetics().getPlayerNameColor(e.getPlayer()) + e.getPlayer().getDisplayName().replace("~", ""));
                }
            }
        }



        String hoverText = getHoverText(e.getPlayer());
        if (main.getRanks().isAnonymous(e.getPlayer().getUniqueId())) {
            hoverText = getAnonymousHoverText();
        } else {
           // if (main.getClanHandler().getPlayerClan(e.getPlayer().getUniqueId()) != null) {
          //      hoverText = hoverText + "\n§7clan: " + main.getClanHandler().getPlayerClan(e.getPlayer().getUniqueId());
          //  }
           // if (main.getMarriageHandler().getPlayerClan(e.getPlayer().getUniqueId()) != null) {

           //     ArrayList<String> playersInMarriage = new ArrayList<>(main.getMarriageHandler().getPlayersInClan(e.getPlayer().getName()));
           ///     if (playersInMarriage.size() > 1) {
           //         playersInMarriage.remove(e.getPlayer().getUniqueId().toString());
           //         hoverText = hoverText + "\n§d♡ §7" + main.getClanHandler().getPlayerChatName(Bukkit.getOfflinePlayer(UUID.fromString(playersInMarriage.get(0))).getName()) + " §d♡";
           //     }
          //  }
        }


        name.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder(hoverText).create())  );

        TextComponent message = new TextComponent("§r§7: §7" + e.getMessage());



        if (!e.isCancelled()) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                player.spigot().sendMessage(name, message);
            }

        }
        e.setCancelled(true);

    }

    public String getPingsMessage(String message) {
        ArrayList<String> correctPings = pingUser(message);

        for (int i = 0; i < correctPings.size(); i++) {
            message = message.replace("@" +correctPings.get(i), "§b@" +correctPings.get(i) + "§7");
        }

        return message;
    }

    public ArrayList<String> pingUser(String message) {
        ArrayList<String> correctNames = new ArrayList<>();
        if (message.contains(("@"))) {
            String[] ats = message.split("@");
            int size = ats.length;
            for (int i = 1; i < size; i++) {
                String player = ats[i].split(" ")[0];
                if (player.length() >0) {
                    if ((getServer().getPlayer(player) == null)) {
                        Object[] names = Bukkit.getServer().getOnlinePlayers().toArray();
                        for (int j = 0; j < names.length; j++) {
                            String displayName = ((Player) names[j]).getDisplayName().toLowerCase(Locale.ROOT);
                            if (displayName.contains("§")) {

                                displayName = displayName.substring(0,displayName.length()-2);
                            }


                            if (displayName.equals(player.toLowerCase(Locale.ROOT))) {
                                correctNames.add(player);
                                ((Player) names[j]).playSound(((Player) names[j]).getLocation(), Sound.ENTITY_ARROW_SHOOT, 30, 20);
                            }
                        }
                    } else {
                        if (Bukkit.getPlayer(player).getName().toLowerCase(Locale.ROOT).equals(player.toLowerCase(Locale.ROOT))) {
                            Bukkit.getPlayer(player).playSound(Bukkit.getPlayer(player).getLocation(), Sound.ENTITY_ARROW_SHOOT, 30, 20);
                            correctNames.add(player);
                        }
                    }
                }
            }

        }
        return correctNames;
    }



    public static String chatFilter(String message) {

        for (String string : getSlurs()) {
            message = message.replace(string,"****");
        }
        return message;
    }

    public static ArrayList<String> getSlurs() {
        ArrayList<String> slurs = new ArrayList<>();

        slurs.add("fuck");
        slurs.add("cunt");
        slurs.add("fuck");
        slurs.add("retard");
        slurs.add("fag");
        slurs.add("nigg");

        return slurs;
    }
}

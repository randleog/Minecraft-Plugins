package me.injata.arneo;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scoreboard.*;

import java.util.Collections;
import java.util.List;

public class Scores {
    private final JavaPlugin plugin;
    public Scores(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    private Scoreboard getPersonalScoreboard(Player player) {
        Scoreboard board = player.getScoreboard();
        if(board == null || board.equals(plugin.getServer().getScoreboardManager().getMainScoreboard())) {
            board = plugin.getServer().getScoreboardManager().getNewScoreboard();
            player.setScoreboard(board);
        }

        return board;
    }

    private Objective getPersonalSidebar(Scoreboard board, String display) {
        String name = ChatColor.RESET + "sidebar";
        Objective objective = board.getObjective(name);
        if(objective == null) {
            objective = board.registerNewObjective(name, "dummy");
            objective.setDisplaySlot(DisplaySlot.SIDEBAR);
        }
        objective.setDisplayName(display);

        return objective;
    }

    private Objective getUnderName(Scoreboard board, double value) {
        String name = ChatColor.RESET + "undername";
        Objective objective = board.getObjective(name);
        if(objective == null) {
            objective = board.registerNewObjective(name, "dummy");
            objective.setDisplaySlot(DisplaySlot.BELOW_NAME);
        }


        return objective;
    }

    private void setTeamEntries(Team team, List<String> entries) {
        for(String entry : team.getEntries()) {
            if(!entries.contains(entry)) {
                team.removeEntry(entry);
                team.getScoreboard().resetScores(entry);
            }
        }
        for(String entry : entries) {
            if(!team.hasEntry(entry)) {
                team.addEntry(entry);
            }
        }
    }

    private Team sidebarGetTeam(Scoreboard board, int i) {
        return sidebarGetTeam(board, i, true);
    }
    private Team sidebarGetTeam(Scoreboard board, int i, boolean create) {
        String teamName = "sidebar@" + i;
        Team team = board.getTeam(teamName);
        if(create && team == null) {
            team = board.registerNewTeam(teamName);
        }
        return team;
    }


    public void setSidebar(Player player, String title, String... items) {
        Scoreboard board = getPersonalScoreboard(player);
        Objective sidebarObjective = getPersonalSidebar(board, title);



        for(int i = 0; i < items.length; ++i) {
            String itemText = items[i];

            PrefixSuffixItem item = PrefixSuffixItem.split(itemText, "\u00A7" + Character.toString((char)('a' + i)) + ChatColor.RESET, 16, 40, 14);

           // System.out.println(item.toString().replace('\u00A7', '&'));

            Team team = sidebarGetTeam(board, i);
            Score score = sidebarObjective.getScore(item.name);

            setTeamEntries(team, Collections.singletonList(score.getEntry()));

            team.setPrefix(item.prefix);
            team.setSuffix(item.suffix);

            score.setScore(0);
        }


        for(int i = items.length;; ++i) {
            Team team = sidebarGetTeam(board, i, false);
            if(team == null) {
                break;
            }
            if(team.getEntries().size() <= 0) {
                break;
            }
            setTeamEntries(team, Collections.emptyList());
        }
    }



}
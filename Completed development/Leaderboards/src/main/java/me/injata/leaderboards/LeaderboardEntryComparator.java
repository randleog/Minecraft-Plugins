package me.injata.leaderboards;

import java.util.Comparator;

public class LeaderboardEntryComparator implements Comparator<LeaderboardEntry> {

    private int ordering;

    public LeaderboardEntryComparator(int ordering) {
        this.ordering = ordering;
    }


    @Override
    public int compare(LeaderboardEntry o1, LeaderboardEntry o2) {
        return ordering==1 ? Double.compare(o1.getEntry(), o2.getEntry()) : Double.compare(o2.getEntry(), o1.getEntry());
    }
}

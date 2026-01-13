package me.injata.arneo;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Score;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

class PrefixSuffixItem {
    public final String prefix;
    public final String name;
    public final String suffix;

    private PrefixSuffixItem(String prefix, String name, String suffix) {
        this.prefix = prefix;
        this.name = name;
        this.suffix = suffix;
    }

    private static class SplitStrings {
        protected final String a;
        protected final String b;

        protected SplitStrings(String a, String b) {
            this.a = a;
            this.b = b;
        }

        @Override
        public String toString() {
            return Arrays.toString(new String[] {a, b});
        }
    }

    private static final char COLORS = '\u00A7';

    private static SplitStrings splitSafe(String text, int at, boolean leftMustShrink, int maxLength) {
        String before = "";
        String after;

        while(true) {
            if(at <= 0) {
                return new SplitStrings("", text);
            }
            if(text.length() <= at) {
                return new SplitStrings(text, "");
            }

            while(at > 0 && text.charAt(at - 1) == COLORS) {
                if(leftMustShrink) {
                    --at;
                } else {
                    at += 2;
                }
            }
            before = text.substring(0, at);
            after = ChatColor.getLastColors(before) + text.substring(at);

            if(!leftMustShrink) {
                if(after.length() > maxLength) {
                    ++at;
                    continue;
                }
            }
            break;
        }

        return new SplitStrings(before, after);
    }
    public static PrefixSuffixItem split(String name, String namePrefix, int prefixLength, int nameLength, int suffixLength) {
        String originalName = name;

        String prefix;
        {
            SplitStrings prefixSplit = splitSafe(name, prefixLength, true, 16);
            prefix = prefixSplit.a;
            name = prefixSplit.b;
        }
        String suffix;
        {
            SplitStrings suffixSplit = splitSafe(name, name.length() - suffixLength, false, suffixLength);
            name = suffixSplit.a;
            suffix = suffixSplit.b;
        }

        name = namePrefix + name;

        if(name.length() > nameLength) {
            int maxLength = originalName.length() - name.length() + nameLength;
            throw new IllegalArgumentException("Name is too long (Given " + name.length() + ", expected at most " + maxLength + ").");
        }

        return new PrefixSuffixItem(
                prefix,
                name,
                suffix
        );
    }

    @Override
    public String toString() {
        return Arrays.toString(new String[] {prefix, name, suffix});
    }
}


package me.injata.arneo;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.TimeUnit;

public class ChatGame implements Listener, CommandExecutor {
    private static final String IS_INT_REGEX = "^-?\\d+$";
    private static final int MIN_REWARD = 50;
    private Main main;

    private HashMap<String, ChatGameAnswer> answers;

    public ChatGame(Main main) {
        this.main = main;
        answers = new HashMap<>();
    }
    private Random random = new Random();
    @Override
    public boolean onCommand(CommandSender commandSender, Command command, String s, String[] strings) {

        //remember to account for preexisting questions

        if (!s.equalsIgnoreCase("chatgame")) {
            return false;
        }

        if (!(strings.length > 1)) {
            return false;
        }

        if (!(strings[0].matches(IS_INT_REGEX))) {
            return false;
        }
        if (Integer.parseInt(strings[0]) < MIN_REWARD) {
            commandSender.sendMessage("§creward must be at least $ " + MIN_REWARD);
            return true;
        }


        boolean hasMadeAlready = false;
        for (Map.Entry<String, ChatGameAnswer> chatGameAnswer : answers.entrySet()) {
            if (chatGameAnswer.getValue().getHost().equalsIgnoreCase(commandSender.getName())) {
                hasMadeAlready = true;
            }
        }
        if (hasMadeAlready) {
            commandSender.sendMessage("§cyou already have an ongoing chat game");
            return true;
        }
        if (!(main.getEconomy().getBalance(commandSender.getName()) > Integer.parseInt(strings[0]))) {
            commandSender.sendMessage("§cyou dont have enough money");
            return true;
        }


        String question = strings[1];
        String answer;
        if ((strings.length > 2)) {

            answer = strings[2];

        } else {
            question = "unscramble letters: " + obfoscateWord(strings[1]);
            answer = strings[1];

        }


        if (!answers.containsKey(answer)) {
            Bukkit.broadcastMessage("§a§l(" + commandSender.getName() + ") | question: " + question + " | for $" + strings[0]);
            answers.put(answer, new ChatGameAnswer(System.currentTimeMillis(), Integer.parseInt(strings[0]), commandSender.getName()));
            if (!commandSender.isOp()) {
                main.takePlayerMoney(commandSender.getName(), Integer.parseInt(strings[0]));
            }
        } else {
            commandSender.sendMessage("§cgame already exists with this answer");
            return true;
        }


        return true;
    }



    public String obfoscateWord(String input) {
        String output = "";
        int length = input.length();
        for (int i = 0; i < length; i++) {
            int currentIndex = random.nextInt(input.length());
            output = output + input.charAt(currentIndex);
            input = input.substring(0,currentIndex) + input.substring(currentIndex+1);
        }

        return output;

    }

    public String formatSeconds(Long seconds) {
        int day = (int) TimeUnit.SECONDS.toDays(seconds);
        long hours = TimeUnit.SECONDS.toHours(seconds) - (day *24);
        long minute = TimeUnit.SECONDS.toMinutes(seconds) - (TimeUnit.SECONDS.toHours(seconds)* 60);
        long second = TimeUnit.SECONDS.toSeconds(seconds) - (TimeUnit.SECONDS.toMinutes(seconds) *60);


        if (day > 0) {

            return day + " days, " + hours + " hours";
        }

        if (hours > 0) {
            return hours + " hours, " + minute + " minutes";
        }

        if (minute > 0) {
            return minute + " minutes, " + second + " seconds";
        }

        return second + " seconds";

    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent e) {
        if (answers.containsKey(e.getMessage().toLowerCase(Locale.ROOT))) {
            if (answers.get(e.getMessage().toLowerCase(Locale.ROOT)).getHost().equals(e.getPlayer().getName())) {
                e.getPlayer().sendMessage("§cyou cant guess!");
                e.setCancelled(true);
                return;
            }
            Bukkit.broadcastMessage("§a§l" + e.getPlayer().getName() + " has answered correctly in "
                    + formatSeconds((System.currentTimeMillis()-answers.get(e.getMessage().toLowerCase(Locale.ROOT)).getTime())/1000) +  ". (" + e.getMessage().toLowerCase(Locale.ROOT) + ")");
            main.givePlayerMoney(e.getPlayer().getName(), answers.get(e.getMessage().toLowerCase(Locale.ROOT)).getMoney());
            answers.remove(e.getMessage().toLowerCase(Locale.ROOT));
        }

    }
}

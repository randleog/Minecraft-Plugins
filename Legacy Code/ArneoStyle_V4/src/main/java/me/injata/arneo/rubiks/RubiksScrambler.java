package me.injata.arneo.rubiks;
import java.util.ArrayList;
import java.util.Random;

/**
 * @author William Randle (randleog)
 */
public class RubiksScrambler {
    public static int scrambleLength = 30;

    private static ArrayList<String> availableChars = new ArrayList<>();
    private static ArrayList<String> additionalScramble = new ArrayList<>();


    private static ArrayList<String> scrambles = new ArrayList<>();
    private static int currentScramble = -1;

    private static Random random = new Random();




    public static void loadScrambles() {

        for (int i = 0; i < 1000; i++) {
            scrambles.add(generateScramble());
        }





    }

    public static String generateScramble() {
        String scramble = "";
        ArrayList<String> letters = new ArrayList<>();
        while (letters.size() < scrambleLength) {
            letters.add(getScrambleLetter(letters));
        }

        for (String letter : letters) {
            scramble = scramble + letter + additionalScramble.get(random.nextInt(additionalScramble.size())) + " ";
        }
        System.out.println(scramble);

        scramble = scramble.replaceAll("  ", " ");
        scramble =  scramble.replaceAll("  ", " ");

        System.out.println(scramble);
        return scramble;
    }

    public static String getScramble() {

        return generateScramble();

    }

    private static boolean opposite(String moves1, String move2) {
        switch(moves1) {
            case "RL":
                return move2.equals("R");
            case "LR":
                return move2.equals("L");
            case "FB":
                return move2.equals("F");
            case "BF":
                return move2.equals("B");
            case "UD":
                return move2.equals("U");
            case "DU":
                return move2.equals("D");
            default:
                return false;
        }

    }



    private static String getScrambleLetter(ArrayList<String> lastMoves) {
        String newMove = "";
        if (lastMoves.size() == 0) {
            newMove = availableChars.get(random.nextInt(availableChars.size()));
        } else {

            ArrayList<String> tempMoves = getAllowedMoves(lastMoves);
            newMove = tempMoves.get(random.nextInt(tempMoves.size()));
        }
        return newMove;

    }

    private static ArrayList<String> getAllowedMoves(ArrayList<String> lastMoves) {
        ArrayList<String> tempMoves = new ArrayList<>();
        tempMoves.addAll(availableChars);
        if (lastMoves.size()>=1) {
            tempMoves.removeIf(s -> (s.equals(lastMoves.get(lastMoves.size() - 1))));
        }
        if (lastMoves.size()>=2) {
            tempMoves.removeIf(s -> (opposite(lastMoves.get(lastMoves.size() - 2) + lastMoves.get(lastMoves.size() - 1), s)));
        }
        return tempMoves;
    }


    public static void initializeScrambleLegal() {

        availableChars = new ArrayList<>();
        additionalScramble = new ArrayList<>();

        availableChars.add("R");
        availableChars.add("U");
        availableChars.add("L");
        availableChars.add("D");
        availableChars.add("B");
        //  availableChars.add("F");


        additionalScramble.add("'");
        additionalScramble.add("2");
        additionalScramble.add("");

    }

}

package me.injata.arneo.admin;

import io.papermc.paper.math.Position;
import it.unimi.dsi.fastutil.Hash;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import me.injata.arneo.Main;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.CommandBlock;
import org.bukkit.block.data.BlockData;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.awt.*;
import java.io.*;
import java.util.*;
import java.util.List;


public class BadApple implements CommandExecutor {

    private String intensity = "@$#*!=;:~-,. ";

    private int height = 99;

    private HashMap<String, Integer> widths = new HashMap<>();

    private int framerate = 2;
    private int actualFramerate = 2;

    private static final int FPS_DIVISOR = 1600;

    private HashMap<String,Float>nativeFrames = new HashMap<>();

    private HashMap<String,Sound>audio = new HashMap<>();

    private float[][]buffer;
 //   private HashMap<String,Map<String,BlockData>>images = new HashMap<>();



    private String currentVideo = "Bad_Apple.txt";

    //"Bad_Apple.txt"
    //

    //100 = 10
    //100x100 = 10000
    //25 =1.125

    private boolean stop = false;

    private int[] pos;

    private Main main;

    boolean vertical = false;

    public BadApple(Main main) {
        this.main = main;
        assignHashes();


    }

    private HashMap<String, ArrayList<String[]>> frames = new HashMap<>();


    public float getIntensity(char letter) {
        for (int i = 0; i < intensity.length(); i++) {
            if (intensity.charAt(i) == letter) {
                return (i * 1.0f / (intensity.length() - 1));
            }

        }

        return 0f;
    }

    public Material editMaterial(float intensity) {
        Material material = Material.AIR;

        if (intensity < 0.08) {
            material = Material.WHITE_CONCRETE;

        } else if (intensity < 0.16) {
            material = Material.LIGHT_GRAY_CONCRETE;
        } else if (intensity < 0.24) {
            material = Material.GRAY_CONCRETE;
        } else if (intensity < 0.31) {
            material = Material.BROWN_CONCRETE;
        } else if (intensity < 0.40) {
            material = Material.RED_CONCRETE;
        }else if (intensity < 0.47) {
            material = Material.ORANGE_CONCRETE;
        }else if (intensity < 0.54) {
            material = Material.LIGHT_BLUE_CONCRETE;
        }else if (intensity < 0.62) {
            material = Material.YELLOW_CONCRETE;
        }else if (intensity < 0.7) {
            material = Material.GREEN_CONCRETE;

        }else if (intensity < 0.77) {
            material = Material.LIME_CONCRETE;

        }else if (intensity < 0.85) {
            material = Material.BLUE_CONCRETE;

        }else if (intensity < 0.93) {
            material = Material.CYAN_CONCRETE;
        } else {
            material = Material.BLACK_CONCRETE;
        }




        return material;

        // return Material.AIR;

    }



  //  private void initialiseColors() {
   //     colors.put("5,0,0",Material.RED_CONCRETE);
  //  }

    public Material editMaterial(Integer[] intensity) {
        Float[] i = new Float[]{intensity[0]/255f,intensity[1]/255f,intensity[2]/255f};


        //monochrome detection:
        if (i[0] <i[1]+0.1 && i[0] >i[1]-0.1
        &&i[0] <i[2]+0.1 && i[0] >i[2]-0.1) {
            return editMaterial(i[0]);


        }

        if (i[0]>i[1] && i[0] > i[2]) {
            return Material.RED_CONCRETE;
        }
        if (i[1]>i[2] && i[1] > i[0]) {
            return Material.LIME_CONCRETE;
        }
        if (i[2]>i[1] && i[2] > i[0]) {
            return Material.BLUE_CONCRETE;
        }
        //Material.RED_CONCRETE
      //  Material.YELLOW_CONCRETE;
     //   Material.BLUE_CONCRETE;
     //   Material.GREEN_CONCRETE;
     //   Material.PURPLE_CONCRETE;
      //  Material.BROWN_CONCRETE
      //          Material.CYAN_CONCRETE;
      //  Material.LIME_CONCRETE;

   //     Material.LIGHT_BLUE_CONCRETE;
        //Material.

        return Material.AIR;

        // return Material.AIR;

    }


    private Map<String,BlockData> getImageFromConverted(ArrayList<String> lines) {
        String[] info = lines.get(0).split(" ");

        int length = Integer.parseInt(info[1]);
        int height = Integer.parseInt(info[2]);
        String type = info[0];


        lines.remove(0);

        return writeToNormalImage(lines, length, height);


    }

    private static HashMap<String, Integer> code = new HashMap<>();
    private static String[] reverseCode = new String[260];
    private static void assignHash(String text, Integer value) {
        code.put(text, value);
        reverseCode[value] = text;
        System.out.println(text + " " + value);

    }
    private static void assignHashes() {
        int current = 0;
        for (int i = 36; i < 127; i++) {
            assignHash((char) i + "", current);
            current++;

        }
        for (int i = 174; i < 256; i++) {
            assignHash((char) i + "", current);
            current++;

        }

        // for (int i = 12353; i < 12437; i++) {
        //      assignHash((char)i+"", current);
        //      current++;

        //   }

        largestIndex = current - 1;
    }

    private static int largestIndex = 0;
    private static int addExtra(String current, int index) {

        boolean shouldAdd = false;
        if (current.charAt(index) == '!') {
            shouldAdd = true;
            index++;
        }

        if (code.get(current.charAt(index) + "") == null) {
            return 0;
        }
        return code.get(current.charAt(index) + "") + (shouldAdd ? largestIndex : 0);

    }
    private Map<String,BlockData> writeToNormalImage(ArrayList<String> lines, int length, int height) {
        BlockData last = null;
        Map<String,BlockData> map = new HashMap<>();
        for (int i = 0; i < length; i++) {
            String row = lines.get(i);

            int index = 0;
            for (int j = 0; j < height; j++) {


                //  String current = row;


                if (row.charAt(index) == '\"') {

                    map.put(i+","+j,last);

                    index++;
                } else {


                    int r = addExtra(row, index);

                    if (r > largestIndex) {
                        index++;
                    }
                    index++;
                    BlockData currentColor;

                    if (row.charAt(index) == '#') { //monochrome detection
                        currentColor = Bukkit.createBlockData(editMaterial(new Integer[]{r,r,r}));
                        map.put(i+","+j,currentColor);
                        index++;
                    } else {
                        int g = addExtra(row, index);
                        index++;
                        if (g > largestIndex) {
                            index++;
                        }
                        int b = addExtra(row, index);
                        index++;
                        if (b > largestIndex) {
                            index++;
                        }

                        currentColor = Bukkit.createBlockData(editMaterial(new Integer[]{r,g,b}));
                        map.put(i+","+j,currentColor);


                    }

                    last = currentColor;
                }
            }
        }
        return map;
    }

    private static ArrayList<String> loadConverted(String fileName) {


        FileInputStream inputstream = null;
        try {
            inputstream = new FileInputStream(fileName);


        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
        Scanner text = new Scanner(inputstream);
        ArrayList<String> lines = new ArrayList<>();


        while (text.hasNextLine()) {
            lines.add(text.nextLine());

        }

        text.close();


        return lines;
    }


    private void displayImage(World world) {
        Collection<Entity> entities = world.getBlockAt(pos[0] , pos[1], pos[2]).getLocation().getNearbyEntities(200, 100, 200);
        Map<String, BlockData> map = getImageFromConverted(loadConverted(currentVideo));
        for (Entity entity : entities) {
            if (entity instanceof Player) {

                for (String location : map.keySet()) {
                    int z = pos[2]-Integer.parseInt(location.split(",")[0]);
                    int y = pos[1]-Integer.parseInt(location.split(",")[1]);
                    ((Player) entity).sendBlockChange(world.getBlockAt(pos[0], y, z).getLocation(), map.get(location));
                }
                //   ((Player) entity).sendMultiBlockChange(map);

            }
        }
    }

    private void loadVideo(String name) {
        try {

            ArrayList<String[]> currentFrames = new ArrayList<>();
            File file = new File(name);

            Scanner scanner = new Scanner(file);

            String[] frame = new String[height];
            int currentPos = 0;
            while (scanner.hasNextLine()) {

                String currentLine = "";

                currentLine = scanner.nextLine();

                if (currentLine.length() < 3) {
                    currentFrames.add(frame.clone());

                    frame = new String[height];

                    currentPos = 0;
                } else {
                    //  frame[currentPos] = currentLine;
                    addFrame(frame, currentLine, currentPos);

                }

                currentPos++;


            }


            scanner.close();

            frames.put(name, currentFrames);


        } catch (FileNotFoundException e) {
            e.printStackTrace();

        }

    }




    public void initialise() {
        // frames.put("badapple",new ArrayList<>());
        pos = new int[]{0, 0, 0, height};
        setupVideo("Bad_Apple.txt", 2, 134);
        setupVideo("Kana_Kute.txt", 0.6666666667f, 176, Sound.MUSIC_DISC_MALL);

        setupVideo("BeastTitanFight.txt", 2, 176);
        setupVideo("KennyFight.txt", 2, 176);
        setupVideo("YourName.txt", 2, 176,Sound.MUSIC_DISC_WAIT);
        setupVideo("AkuaDance.txt", 2, 176,Sound.MUSIC_DISC_STAL);
        setupVideo("CarRideKana.txt", 2, 176, Sound.MUSIC_DISC_CAT);

        setupVideo("ChainsawMan.txt", 2, 176, Sound.MUSIC_DISC_CHIRP);
        setupVideo("ChikaDance.txt", 2, 176, Sound.MUSIC_DISC_FAR);
        setupVideo("LeviBackstory.txt", 2, 176);
        setupVideo("LeviVsFemaleTitan.txt", 2, 176);
        setupVideo("LoveIsWarBars.txt", 2, 176,Sound.MUSIC_DISC_BLOCKS);
        setupVideo("MeguminExplosion.txt", 2, 176);

        setupVideo("MobPsycho.txt", 2, 176);
        setupVideo("PotatoChip.txt", 2, 176,Sound.MUSIC_DISC_13);
        setupVideo("PromisedNeverland.txt", 2, 176, Sound.MUSIC_DISC_11);
        setupVideo("SoulEater.txt", 0.7f, 176, Sound.MUSIC_DISC_5);


    }

    private void setupVideo(String name, float framerate, int width, Sound...audio) {
        nativeFrames.put(name,framerate);
        widths.put(name,width);
        loadVideo(name);
        if (audio.length > 0) {
            this.audio.put(name,audio[0]);
        }

    }

    private void addFrame(String[] frame, String newLine, int pos) {


        if (pos < frame.length) {

            frame[pos] = newLine;
        }
    }



    private float interpolate(float pos, float intensity1, float intensity2) {


        return (pos - (int) pos) * intensity2 + (1f - (pos - (int) pos)) * intensity1;


    }

    boolean isPlaying = false;

    private void stop(Collection<Entity> entities) {
        Bukkit.broadcastMessage("§eStopping video");
        stop = false;
        isPlaying = false;
        for (Entity entity : entities) {
            if (entity instanceof Player player) {

                player.stopAllSounds();

            }
        }
    }

    private void display(World world) {

        Collection<Entity> entities = world.getBlockAt(pos[0] , pos[1], pos[2]).getLocation().getNearbyEntities(200, 100, 200);
        if (audio.containsKey(currentVideo)) {
            for (Entity entity : entities) {
                if (entity instanceof Player player) {
                    //    player.stopAllSounds();
                    player.playSound(player, audio.get(currentVideo), 1f, 1f);
                }
            }
        }
        int width =widths.get(currentVideo);
        float factor = (width / (height * 1f));
        int newWidth = (int) (factor * pos[3]);

        float diffFactor = newWidth / (width * 1f);
        float ogfps = nativeFrames.get(currentVideo);

        actualFramerate = (int )(Math.max((pos[3] * pos[3]) / FPS_DIVISOR, nativeFrames.get(currentVideo)));
        Bukkit.broadcastMessage("§ePlaying video " + currentVideo +" at fps:" + (20f/actualFramerate) +", resolution:" + pos[3] + "x" + newWidth);
        //Bukkit.getServer().getWorld(stringWorld).getBlockAt(loc
        // ))

        new BukkitRunnable() {

            int current = 0;
            int iterations = 0;

            @Override
            public void run() {
                isPlaying = true;

                Map<Location, BlockData> map = new HashMap<>();
                if (current >= frames.get(currentVideo).size()) {

                    stop(entities);
                    cancel();

                    return;
                }

                if (stop) {

                    stop(entities);
                    cancel();

                    return;
                }






                for (int i = 0; i < pos[3]; i++) {
                    if (frames.get(currentVideo).get(current)[i] != null) {
                        for (int j = 0; j < newWidth; j++) {
                            map.put(world.getBlockAt(pos[0] + ((vertical) ? 0 : i), pos[1] - ((vertical) ? i : 0), pos[2] - j).getLocation(),
                            Bukkit.createBlockData(editMaterial(interpolate(
                                            j / diffFactor
                                            , interpolate(i / diffFactor
                                                    , getIntensity(frames.get(currentVideo).get(current)[(int) (i / diffFactor)].charAt(Math.min((int) (j / diffFactor), width - 1)))
                                                    , getIntensity(frames.get(currentVideo).get(current)[Math.min((int) Math.ceil(i / diffFactor), height - 1)].charAt((int) (j / diffFactor))))

                                            , interpolate(i / diffFactor
                                                    , getIntensity(frames.get(currentVideo).get(current)[(int) (i / diffFactor)].charAt(Math.min((int) Math.ceil(j / diffFactor), width - 1)))
                                                    , getIntensity(frames.get(currentVideo).get(current)[Math.min((int) Math.ceil(i / diffFactor), height - 1)].charAt((int) Math.ceil(j / diffFactor))))))));
                        }
                    }
                }


                for (Entity entity : entities) {
                    if (entity instanceof Player) {

                        for (Location location : map.keySet()) {
                            ((Player) entity).sendBlockChange(location, map.get(location));
                        }
                     //   ((Player) entity).sendMultiBlockChange(map);

                    }
                }

                iterations++;

                current= (int)(iterations*(actualFramerate*1.0/ogfps));

            }
        }.runTaskTimerAsynchronously(main, 0, actualFramerate);

    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {


        if (!sender.isOp()) {
            sender.sendMessage("must be opped to activate.");
            return true;
        }
        boolean isImage = command.getName().equalsIgnoreCase("displayImage");
        int offsetRead = 1;
        if (command.getName().equalsIgnoreCase("badapple")) {
            currentVideo = "Bad_Apple.txt";
            offsetRead = 0;
        } else {

            if (args.length > 0) {
                if (args[0].equalsIgnoreCase("list")) {
                    for (String string : widths.keySet()) {
                        sender.sendMessage(string);
                    }

                    return true;
                }  else {
                    currentVideo = args[0];
                }
            } else {
                sender.sendMessage("need more params");
                return true;
            }
        }

        boolean isStopAction = false;



        String player = sender.getName();
        if (args.length > 2 + offsetRead) {
            for (int i = 0; i < 3; i++) {
                if (args[i + offsetRead].matches(Main.IS_INT_REGEX)) {
                    pos[i] = Integer.parseInt(args[i + offsetRead]);
                } else {
                    if (args[i + offsetRead].equalsIgnoreCase("stop")) {
                        if (isPlaying) {
                            stop = true;
                        }
                        isStopAction = true;
                    }
                }

            }
            if (args.length > 3 + offsetRead) {
                if (args[3 + offsetRead].matches(Main.IS_INT_REGEX)) {
                    pos[3] = Math.min(Integer.parseInt(args[3 + offsetRead]), height * 2);
                }
            }
            if (args.length > 4 + offsetRead) {
                if (args[4 + offsetRead].equals("vertical")) {
                    vertical = true;
                } else if (args[4 + offsetRead].equals("horizontal")) {
                    vertical = false;
                }
            }
            if (args.length > 5 + offsetRead) {
                player = args[5 + offsetRead];
            }

        }
        currentVideo = currentVideo.replace("[","").replace("]","");


        if (!isStopAction) {
            if (isImage) {
                displayImage(Bukkit.getPlayer(player).getWorld());
            } else {
                if (!widths.containsKey(currentVideo)) {
                    sender.sendMessage("video " + currentVideo + " doesnt exist");
                    return true;
                }
                if (sender instanceof Player) {
                    display(((Player) sender).getWorld());
                    sender.sendMessage("starting video");
                } else {
                    display(Bukkit.getPlayer(player).getWorld());

                }
            }
        }

        return true;

    }
}

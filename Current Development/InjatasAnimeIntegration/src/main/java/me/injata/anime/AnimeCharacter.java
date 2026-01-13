package me.injata.anime;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.HashMap;

//do gamma correctio for preprocessing you douchebag
//make "guess the anime character from the ascii" chat game
//make a very wide brightness variation of like 8 different letters
public class AnimeCharacter {
    private String jsonText;
    private String name;
    private String nativeName;
    private String description;
    private String dateOfBirth;
    private String bloodType;
    private String age;
    private String gender;
    private int id;
    private int favorites;
    private String largeImageURL;

    private int serverFavorites;

    private static long min_interval_load_image = 1000;


    private String mediumImageURL;
    private String siteURL;
    private static long lastImageLoad = 0;
    private BufferedImage mediumimage;
    private BufferedImage smallImage;
    private String chatImage = "";

    public static interface colorcodes {
        public String color();
    }

    public static enum MCCOLORS implements colorcodes {
        BLACK {
            public String color() {
                return "0";
            }
        },
        WHITE {
            public String color() {
                return "f";
            }
        },
        DARK_BLUE {
            public String color() {
                return "1";
            }
        },
        DARK_GREEN {
            public String color() {
                return "2";
            }
        },
        DARK_AQUA {
            public String color() {
                return "3";
            }
        },
        DARK_RED {
            public String color() {
                return "4";
            }
        },
        DARK_PURPLE {
            public String color() {
                return "5";
            }
        },
        GOLD {
            public String color() {
                return "6";
            }
        },
        GRAY {
            public String color() {
                return "7";
            }
        },
        DARK_GRAY {
            public String color() {
                return "8";
            }
        },
        BLUE {
            public String color() {
                return "9";
            }
        },
        GREEN {
            public String color() {
                return "a";
            }
        },
        AQUA {
            public String color() {
                return "b";
            }
        },
        RED {
            public String color() {
                return "c";
            }
        },
        PINK {
            public String color() {
                return "d";
            }
        },
        YELLOW {
            public String color() {
                return "e";
            }
        }
    }


    public void displayBlockPacketWaifu(Player player) {
        World world = player.getWorld();

        for (Player p : world.getPlayers()) {
            displayWaifu(player.getLocation(), p, true);

        }

    }

    private void displayWaifu(Location location, Player player, boolean north) {

        int width = smallImage.getWidth();
        int height = smallImage.getHeight();
        location = location.add(0, height, 0);
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                int colorRGB = smallImage.getRGB((int) j, (int) i);
                //   int a = (colorRGB >> 24) & 0xff;
                int r = (colorRGB >> 16) & 0xff;
                int g = (colorRGB >> 8) & 0xff;
                int b = colorRGB & 0xff;
                //      System.out.println(r + " " + g + " " + b);
                player.sendBlockChange(location.getBlock().getLocation().add(j, -i, 0), Bukkit.createBlockData(getBlockColor(r, g, b)));
                // chatImage = chatImage+"§"+getColorCodeSimple(r,g,b)+"█"; //alternative: ⬤
                //▪▫□〓≡▬▂▃▄■▀▢▅▆▇▌▐█▓▒░‖

            }
            chatImage = chatImage + "\n";

        }
    }


    public Material getBlockColor(int r, int g, int b) {
        double intensity = 1 - ((r * 0.3 + g * 0.59 + b * 0.11) / 255);
        Material material = Material.AIR;

        if (intensity < 0.08) {
            material = Material.WHITE_WOOL;

        } else if (intensity < 0.17) {
            material = Material.WHITE_CONCRETE;
        } else if (intensity < 0.4) {
            material = Material.LIGHT_GRAY_CONCRETE;
        } else if (intensity < 0.65) {
            material = Material.CYAN_CONCRETE;
        } else if (intensity < 0.8) {
            material = Material.GRAY_CONCRETE;
            //     } else if (intensity < 0.31) {
            //       material = Material.BROWN_CONCRETE;
            //     } else if (intensity < 0.40) {
            //      material = Material.RED_CONCRETE;
            //    } else if (intensity < 0.47) {
            //        material = Material.ORANGE_CONCRETE;
            //    } else if (intensity < 0.54) {
            //        material = Material.LIGHT_BLUE_CONCRETE;
            //      } else if (intensity < 0.62) {
            //         material = Material.YELLOW_CONCRETE;
            //      } else if (intensity < 0.7) {
            //        material = Material.GREEN_CONCRETE;

            //    } else if (intensity < 0.77) {
            //        material = Material.LIME_CONCRETE;

            //      } else if (intensity < 0.85) {
            //       material = Material.BLUE_CONCRETE;
//
        } else if (intensity < 0.93) {
            material = Material.BLACKSTONE;
        } else {
            material = Material.BLACK_CONCRETE;
        }


        return material;

        // return Material.AIR;

    }


    public void loadChatImage() {
        if (smallImage == null) {
            System.out.println("unable to load chat image");
            return;
        }
        chatImage = "";

        int width = smallImage.getWidth();
        int height = smallImage.getHeight();

        //  double ratio = width/(smallSize*1f);


        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                int colorRGB = smallImage.getRGB((int) j, (int) i);
                //   int a = (colorRGB >> 24) & 0xff;
                int r = (colorRGB >> 16) & 0xff;
                int g = (colorRGB >> 8) & 0xff;
                int b = colorRGB & 0xff;
                //      System.out.println(r + " " + g + " " + b);
                double intensity = (r * 0.3 + g * 0.59 + b * 0.11) / 255;

                chatImage = chatImage + "§" + getColorCodeSimple(r, g, b); //alternative: ⬤ //§l§m§n
                //▪▫□〓≡▬▂▃▄■▀▢▅▆▇▌▐█▓▒░

            }
            chatImage = chatImage + "\n";
        }
        chatImage = chatImage.replace(MAX_INTENSITY+"§f".repeat(12),"§f§l▌");


    }

    public String getChatImage() {
        return chatImage;
    }

    private static final String MAX_INTENSITY = "§l§n§m┇";
    private static final String MED_INTENSITY = "§l┇";
    private static final String MIN_INTENSITY = "§l⋮";
//⋅⋮︴┇‖Ⅰ

    public String decision(String letter1, String letter2, double threshold, double testValue) {
        if (testValue > threshold) {
            return letter2;
        }
        return letter1;
    }

    public String getColorCodeSimple(int r, int g, int b) {
        //check if it is simply too light or dark
        int totalBrightness = r + g + b;
        double intensity = ((r * 0.3 + g * 0.59 + b * 0.11) / 255);

        /*
        0 to 1 by dividing each by 255. Then, find the maximum (Cmax) and minimum (Cmin)
        of these values; if Cmax is 0, saturation is 0. If the lightness (L)
        is less than 0.5, use the formula: Saturation = (Cmax - Cmin) / (Cmax + Cmin);
        if L is greater than 0.5, use: Saturation = (Cmax - Cmin) / (2.0 - (Cmax + Cmin)).
         */
        double saturationdifference = 0;
        if (r + g + b == 0) {
            saturationdifference = 0;
        } else {
            double cr = r / 255f;
            double cg = g / 255f;
            double cb = b / 255f;
            double cMax = Math.max(Math.max(cr, cg), cb);
            double cMin = Math.min(Math.min(cr, cg), cb);
            double l = (cMax + cMin) / 2f;
            if (l > 0.5) {
                saturationdifference = (cMax - cMin) / (cMax + cMin);
            } else {
                saturationdifference = (cMax - cMin) / (2.0 - (cMax + cMin));
            }
        }
        if (saturationdifference < 0.27) {
            if (intensity < 0.15) {

                return MCCOLORS.BLACK.color() + MAX_INTENSITY;
            } else if (intensity < 0.3) {
                return MCCOLORS.DARK_GRAY.color() + MIN_INTENSITY;
            } else if (intensity < 0.5) {
                return MCCOLORS.DARK_GRAY.color() + decision(MAX_INTENSITY, MED_INTENSITY, 0.25, intensity);
            } else if (intensity < 0.8) {
                return MCCOLORS.GRAY.color() + decision(MAX_INTENSITY, MED_INTENSITY, 0.6, intensity);
            } else {
                return MCCOLORS.WHITE.color() + decision(MAX_INTENSITY, MED_INTENSITY, 0.9, intensity);
            }
        }

        String letter = MAX_INTENSITY;
        if (intensity < 0.2) {
            letter = MIN_INTENSITY;
        } else if (intensity < 0.4) {
            letter = MED_INTENSITY;
        }


        // r = (int)Math.ceil((r / 85f));
        //  g = (int)Math.ceil((g / 85f));
        // b = (int)Math.ceil((b / 85f));

        boolean isRedProminent = r > totalBrightness / 4;
        boolean isBlueProminent = b > totalBrightness / 4;
        boolean isGreenProminent = g > totalBrightness / 4;
        if (isRedProminent && isBlueProminent && isGreenProminent) {
            isRedProminent = r > (totalBrightness / 3);
            isBlueProminent = b > totalBrightness / 3;
            isGreenProminent = g > totalBrightness / 3;
        }

        if (!isRedProminent && !isBlueProminent && !isGreenProminent) {
            isRedProminent = r > totalBrightness / 5;
            isBlueProminent = b > totalBrightness / 5;
            isGreenProminent = g > totalBrightness / 5;
        }
        if (isRedProminent && isBlueProminent && isGreenProminent) {
            isRedProminent = r > totalBrightness / 2;
            isBlueProminent = b > totalBrightness / 2;
            isGreenProminent = g > totalBrightness / 2;
        }

        String yonValue = isRedProminent + "," + isGreenProminent + "," + isBlueProminent;

        if (intensity > 0.6) {
            switch (yonValue) {
                case "false,false,true" -> {
                    return MCCOLORS.BLUE.color() + letter;
                }
                case "false,true,false" -> {
                    return MCCOLORS.GREEN.color() + letter;
                }
                case "true,false,false" -> {
                    return MCCOLORS.RED.color() + letter;
                }
                case "true,true,false" -> {
                    return MCCOLORS.YELLOW.color() + letter;
                }
                case "true,false,true" -> {
                    return MCCOLORS.PINK.color() + letter;
                }
                case "false,true,true" -> {
                    return MCCOLORS.AQUA.color() + letter;
                }
            }

           /* switch (yonValue) {
                case "1,2,1", "0,3,0", "1,3,1", "2,3,2" -> {
                    return MCCOLORS.GREEN.color()+letter;
                }
                case "2,1,1", "3,0,0", "3,1,1", "3,2,2" -> {
                    return MCCOLORS.RED.color()+letter;
                }
                case "1,1,2", "0,0,3", "1,1,3", "2,2,3" -> {
                    return MCCOLORS.BLUE.color()+letter;
                }
                case "2,0,2", "2,1,2", "3,1,2", "2,1,3", "3,1,3", "3,0,3", "3,2,3" -> {
                    return MCCOLORS.PINK.color()+letter;
                }
                case "2,2,1", "3,2,1", "2,3,1", "3,3,1", "3,3,0", "3,3,2" -> {
                    return MCCOLORS.YELLOW.color()+letter;
                }
                case "1,2,2", "1,2,3", "1,3,2", "1,3,3", "0,3,3", "2,3,3" -> {
                    return MCCOLORS.AQUA.color()+letter;
                }

            }

            */
        } else {
            switch (yonValue) {
                case "false,false,true" -> {
                    return MCCOLORS.DARK_BLUE.color() + letter;
                }
                case "false,true,false" -> {
                    return MCCOLORS.DARK_GREEN.color() + letter;
                }
                case "true,false,false" -> {
                    return MCCOLORS.DARK_RED.color() + letter;
                }
                case "true,true,false" -> {
                    return MCCOLORS.GOLD.color() + letter;
                }
                case "true,false,true" -> {
                    return MCCOLORS.DARK_PURPLE.color() + letter;
                }
                case "false,true,true" -> {
                    return MCCOLORS.DARK_AQUA.color() + letter;
                }
            }

        }

        //monochrome

        System.out.println(yonValue + " r:" + r + " g:" + g + " b:" + b + " unaccounted for color");


        return MCCOLORS.PINK.color() + "?";
    }


    public String getColorCode(int r, int g, int b) {
        //check if it is simply too light or dark
        int totalBrightness = r + g + b;
        if (totalBrightness > 700) {
            return MCCOLORS.WHITE.color();
        }
        if (totalBrightness < 7) {
            return MCCOLORS.BLACK.color();
        }

        //find if the color is desaturated enough to be a gray variant.
        int saturationdifference = Math.abs(r - g) + Math.abs(r - b);
        if (saturationdifference < 30) {
            if (totalBrightness < 10) {
                return MCCOLORS.BLACK.color();
            } else if (totalBrightness < 400) {
                return MCCOLORS.DARK_GRAY.color();
            } else if (totalBrightness < 700) {
                return MCCOLORS.GRAY.color();
            } else {
                return MCCOLORS.WHITE.color();
            }
        }

        int redness = (int) (Math.sqrt(r) - Math.sqrt(g) / 2 - Math.sqrt(b) / 2);
        int blueness = (int) (Math.sqrt(b) - Math.sqrt(g) / 2 - Math.sqrt(r) / 2);
        int greenness = (int) (Math.sqrt(g) - Math.sqrt(r) / 2 - Math.sqrt(b) / 2);
        boolean isLight = (totalBrightness > 400);
        int mainColorThreshold = 9;
        if (redness > mainColorThreshold) {
            return (isLight ? MCCOLORS.RED.color() : MCCOLORS.DARK_RED.color());
        } else if (blueness > mainColorThreshold) {
            return (isLight ? MCCOLORS.BLUE.color() : MCCOLORS.DARK_BLUE.color());
        } else if (greenness > mainColorThreshold) {
            return (isLight ? MCCOLORS.GREEN.color() : MCCOLORS.DARK_GREEN.color());
        }

        if (redness > 0 && greenness > 0) {
            return (isLight ? MCCOLORS.YELLOW.color() : MCCOLORS.GOLD.color());
        } else if (redness > 0 && blueness > 0) {
            return (isLight ? MCCOLORS.PINK.color() : MCCOLORS.DARK_PURPLE.color());
        } else if (blueness > 0 && greenness > 0) {
            return (isLight ? MCCOLORS.AQUA.color() : MCCOLORS.DARK_AQUA.color());
        }


        return "0";
    }


    private static final double withFactor = 3.572;//3.572 when bold, 4.4 when not bold

    public void loadImage() {
        if (mediumImageURL.isEmpty()) {
            System.out.println("unable to load image");
            return;
        }
        try {
            //mediumimage = ImageIO.read((new URI(mediumImageURL)).toURL());#
            //    System.out.println(mediumImageURL + " " + mediumImageURL.charAt(0));
            URI uri = new URI(largeImageURL);


            mediumimage = ImageIO.read(uri.toURL());
        } catch (IOException e) {

            e.printStackTrace();
        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }

        double ratio = mediumimage.getWidth() / (smallSize * 1f);

        int w = (int) ((mediumimage.getWidth() / ratio)*withFactor);
        int h = (int) (mediumimage.getHeight() / ratio);
        BufferedImage scale = new BufferedImage(w, h, mediumimage.getType());
        AffineTransform at = new AffineTransform();
        at.scale(withFactor / ratio, 1 / ratio);
        AffineTransformOp scaleOp =
                new AffineTransformOp(at, AffineTransformOp.TYPE_BILINEAR);
        smallImage = scaleOp.filter(mediumimage, scale);


        //       loadSmallImage();
        loadChatImage();

    }

    int smallSize = 27;

    /*
    private void loadSmallImage() {
        if (mediumimage == null) {
            System.out.println("unable to load small image");
            return;
        }
        double ratio = mediumimage.getWidth() / (mediumimage.getHeight() * 1f);


        int newWidth = (int) (ratio * smallSize);
        int newHeight = (int) ((1f / ratio) * smallSize);
        smallImage = new BufferedImage(mediumimage,newWidth,newHeight);


    }

     */

    public void decreaseFavorites() {
        serverFavorites--;
    }

    public void increaseFavorites() {
        serverFavorites++;
    }

    public AnimeCharacter(String jsonText) {
        this.jsonText = jsonText;
        try {
            JsonNode node = new ObjectMapper().readTree(jsonText);
            JsonNode character = node.get("data").get("Character");
            name = unpackJsonNodeString(character, "name", "full");
            nativeName = unpackJsonNodeString(character, "name", "native");

            description = unpackJsonNodeString(character, "description");
            favorites = unpackJsonNodeInt(character, "favourites");
            dateOfBirth = unpackJsonNodeInt(character, "dateOfBirth", "year") + "-"
                    + unpackJsonNodeInt(character, "dateOfBirth", "month") + "-"
                    + unpackJsonNodeInt(character, "dateOfBirth", "day");


            age = unpackJsonNodeString(character, "age");
            bloodType = unpackJsonNodeString(character, "bloodType");
            gender = unpackJsonNodeString(character, "gender");
            id = unpackJsonNodeInt(node, "data", "Character", "id");

            largeImageURL = unpackJsonNodeString(character, "image", "large").replace("\"", "");
            mediumImageURL = unpackJsonNodeString(character, "image", "medium").replace("\"", "");
            siteURL = unpackJsonNodeString(character, "siteUrl").replace("\"", "");
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        loadImage();
    }

    private String unpackJsonNodeString(JsonNode node, String... path) {
        JsonNode copy = node.get(path[0]);
        for (int i = 1; i < path.length; i++) {

            copy = copy.get(path[i]);
            if (copy == null) {
                System.out.println("not found json node String: " + path[i]);
                //       System.out.println("from: " + jsonText);
                return "";
            }
        }
        if (copy == null) {
            System.out.println("not found json node String: " + path[path.length - 1]);
            //  System.out.println("from: " + jsonText);
            return "";
        }
        return copy.toString();

    }

    private int unpackJsonNodeInt(JsonNode node, String... path) {
        JsonNode copy = node.get(path[0]);
        for (int i = 1; i < path.length; i++) {

            copy = copy.get(path[i]);
            if (copy == null) {
                System.out.println("not found json node int: " + path[i]);
                // System.out.println("from: " + jsonText);
                return -1;
            }
        }
        if (copy == null) {
            System.out.println("not found json node int: " + path[path.length - 1]);
            // System.out.println("from: " + jsonText);
            return -1;
        }
        return copy.intValue();

    }


    public String addFieldValue(String currentMessage, String field, String value) {
        if (value.isEmpty()) {
            System.out.println(field + " is empty");
            return currentMessage;
        }
        return currentMessage + "\n" + field + ": " + value;
    }

    public String getJsonText() {
        return jsonText;
    }

    public String getDisplayShort(boolean hideScandal) {
        String output = "- " + name + " -\n";

        if (!hideScandal) {
            output = addFieldValue(output, "age", age);
        }
        output = addFieldValue(output, "native name", nativeName);

        return output;
    }

    public String getDescription(int length) {

        if (length > 0) {
            return (description + "...").substring(0, Math.min(length, description.length()));
        } else {
            return description;
        }

    }

    public String getDisplayFull(boolean hideScandal, int descriptionLength, boolean image) {
        String output = "- " + name + " -\n";

        if (!hideScandal) {
            output = addFieldValue(output, "age", age);
        }

        output = addFieldValue(output, "bloodtype", bloodType);
        output = addFieldValue(output, "birthday", dateOfBirth);
        output = addFieldValue(output, "gender", gender);
        if (descriptionLength > 0) {
            output = addFieldValue(output, "description", (description + "...").substring(0, Math.min(descriptionLength, description.length())));
        }
        output = addFieldValue(output, "native name", nativeName);
        output = addFieldValue(output, "anilist favorites", favorites + "");
        //  if (image) {
        //output = output + "\n" + chatImage;
        //  }
        return output;
    }
}

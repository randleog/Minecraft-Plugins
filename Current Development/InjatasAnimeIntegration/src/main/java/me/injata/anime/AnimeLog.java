package me.injata.anime;

import com.fasterxml.jackson.databind.JsonNode;


import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;


public class AnimeLog  {

    public static double determinedDiff = 17.28;
    public static final long YEAR = 86400000L;
    public static final long space = (long)(((1000)*86400000L)/determinedDiff);
    public static final long dayDiff = (long)(86400000L/determinedDiff);


    public static final long dayDiffA = (long)(86400000L);
    public static double getAnimeDayDifference(long startdate, long enddate) {
        return (getRelativeValue(startdate, enddate))/determinedDiff;
    }


    public static double getRelativeValue(long start, long end) {
        return ((end-start)/5000000.0);
    }







    public static int max_score_value = 100;

    public static double gap = 75;
    public ArrayList<String> relations = new ArrayList<>();


    public ArrayList<String[]> activityLog = new ArrayList<>();


    public boolean isManga = false;

    public int episodes;

    public int progress;
    public double score;

    public long startDate;
    public long endDate;


    public long showStartDate;
    public long showEndDate;

    public String mediaType = "";

    public JsonNode rawData;
    public static double minZoomImage = 1.5;

    public static long min_interval_load_image = 100;//need to do the same but for querying the api in general as well. however, that would be with the config saving the last query, so we dont question more than every 2 minutes
    public static long lastImageLoad = 0;

    public int rewatches;


    public HashMap<String, String> animeValues;

    public boolean displayEN = true;

    public static ArrayList<Integer[]> colors;


    public String format = "Anime";

    public static double lines_visible = 1.5;

    public static double max_text_Size_zoom = 2;
    public static double imageWidth = gap * 0.667;
    public static double imageHeight = gap * 0.95;

    private int duration = 0;

    public int id;

    private int isFirst = -1;

    private AnimeLog originator = null;

    public static enum relations {
        ADAPTION, SUMMARY, CHARACTER, SEQUEL, PREQUEL, ALTERNATIVE, OTHER, SIDE_STORY, SPIN_OFF, PARENT;
    }

    boolean hasCheckedDays = false;
    double days = 0;



    public boolean areYouAFirst() {
        if (isFirst == -1) {
            isFirst = (getRelation("PREQUEL") == -1) ? 1 : 0;
        }

        return isFirst == 1;
    }


    //note: make an enum for ADAPTION, SUMMARY, CHARACTER, SEQUEL, PREQUEL, ALTERNATIVE, OTHER, SIDE_STORY, SPIN_OFF, PARENT
    public int getRelation(String relationType) {
        for (String s : relations) {
            if (s.contains(relationType)) {

                return Integer.parseInt(s.split(",")[0]);
            }
        }
        return -1;
    }


    public static void loadColors() {
        colors = new ArrayList<>();

        colors.add(new Integer[]{0, 0, 0});
        colors.add(new Integer[]{30, 0, 0});
        colors.add(new Integer[]{55, 0, 0});
        colors.add(new Integer[]{80, 0, 0});
        colors.add(new Integer[]{105, 0, 0});
        colors.add(new Integer[]{130, 0, 0});
        colors.add(new Integer[]{180, 0, 0});
        colors.add(new Integer[]{255, 30, 0});
        colors.add(new Integer[]{255, 70, 0});
        colors.add(new Integer[]{250, 80, 0});
        colors.add(new Integer[]{240, 100, 0});
        colors.add(new Integer[]{230, 115, 0});
        colors.add(new Integer[]{210, 135, 0});
        colors.add(new Integer[]{190, 150, 0});
        colors.add(new Integer[]{180, 180, 0});
        colors.add(new Integer[]{170, 180, 0});
        colors.add(new Integer[]{160, 190, 0});
        colors.add(new Integer[]{150, 200, 0});
        colors.add(new Integer[]{0, 255, 0});
        colors.add(new Integer[]{0, 255, 180});
        colors.add(new Integer[]{0, 255, 320});

    }







    public boolean findingImage = false;


    public status animestatus;

    public void setProgress(int progress) {
        this.progress = progress;
    }


    public void getAnimePaceAtDays(long startDate, HashMap<String, Double> dayLog, String mediaKey) {
        if (animestatus==status.PAUSED) {
            return;
        }
        int start = (int) ((getStartDate() - startDate) / 86400000);
        int end = (int) ((getEndDate() - startDate) / 86400000);
        if (start < 0) {
            start = end;
        }

        double multiplier = getDuration()*2;
        if (multiplier == 0) {
            multiplier = 2.0;
        }
        if (mediaKey.equalsIgnoreCase("Manga")) {
            multiplier = multiplier*6;
        }

      //  if (format != null)
        if (format != null && format.equalsIgnoreCase("NOVEL")) {
            multiplier = 2.0*multiplier;
        }
        //  int lastAccountedEpisode = 1;
        int lastAccountedTime = start;
        int completedEpisodes = getProgress();
        if (animestatus==status.COMPLETED || animestatus == status.REPEATING) {
            completedEpisodes = getEpisodes();
        }
        int accountedForEpisodes = 0;
        int lastEpisodeAccounted = 0;

        int accountedForRewatchEpisodes = 0;
        int lastRewatchedEpisodeAccounted = 0;


        addToDayLog(dayLog,completedEpisodes,start,end,end-start,mediaKey,0,multiplier);
        accountedForEpisodes = getEpisodes();
        if (animestatus==status.COMPLETED || animestatus==status.REPEATING ) {
            int topup = Math.max((getEpisodes()- accountedForEpisodes),0);
            addToDayLog(dayLog, topup, start, end, end - start, mediaKey, 1,multiplier);
        }
        //  System.out.println("accounted for episodes: " + accountedForEpisodes + "/" + getProgress() );


    }


    public void addToDayLog(HashMap<String, Double> dayLog, double pace, int startDay, int endDay, int dayCount, String mediaKey, int ongoing, double multiplier) {
        if (dayCount > 0) {
            for (int i = 0; i <= dayCount; i++) {

                dayLog.put(((startDay + i) + "_" + mediaKey + "Pace"), dayLog.getOrDefault(((startDay + i)  + "_" + mediaKey + "Pace"), 0.0) + pace*multiplier /(1.0*( (dayCount + 1))));
                //System.out.println("pace of " + (endDay - startDay + 1));

                dayLog.put(((startDay + i)  + "_" + mediaKey + "Count"), dayLog.getOrDefault(((startDay + i)  + "_" + mediaKey + "Count"), 0.0) + ongoing);


            }
        } else if (startDay == endDay) {
            dayLog.put((startDay + "_" + mediaKey + "Pace"), dayLog.getOrDefault((startDay + "_" + mediaKey + "Pace"), 0.0) + pace*multiplier);

            dayLog.put((startDay + "_" + mediaKey + "Count"), dayLog.getOrDefault((startDay + "_" + mediaKey + "Count"), 0.0) + 1);

        }


    }


    public enum status {
        COMPLETED {
            public String textValue() {
                return "COMPLETED";
            }
        },
        DROPPED {
            public String textValue() {
                return "DROPPED";
            }
        },
        REPEATING {
            public String textValue() {
                return "REPEATING";
            }
        },
        PAUSED {
            public String textValue() {
                return "PAUSED";
            }
        },
        PLANNING {
            public String textValue() {
                return "PLANNING";
            }
        },
        CURRENT {
            public String textValue() {
                return "CURRENT";
            }
        };

        public abstract String textValue();

    }


    public AnimeLog() {

        startDate = 0;
        endDate = 0;
        score = 0;
        progress = 0;
        episodes = 0;
        animeValues = new HashMap<>();
        animestatus = status.PAUSED;
        rewatches = 0;


    }

    public String getBasicString() {
        return getDisplayName() + " - "
                + getValue("my_score") + "/100 - " +getValue("my_finish_date");
    }

    public String getDisplayString() {
        return getDisplayName() + "\n"
                + getValue("my_score") + "/100 " + getValue("my_status") + " re-watch:" + rewatches + "\n"
                + getValue("my_start_date") + " to " + getValue("my_finish_date");
    }

    public String getDisplayName() {
        return getValue("series_title" + (displayEN ? "_english" : "")) + " [" + format + "]";
    }


    public int getDuration() {
        return duration;
    }


    private static boolean has_used_non_point5 = false;
    private static boolean has_used_Decimal = false;
    private static double highestRawScore = 0;

    public void setScore(double score) {
        this.score = score;

        if ((int) score < score) {
            has_used_Decimal = true;
            if ((int) score + 0.5 != score) {
                has_used_non_point5 = true;
            }
        }
        if (score > highestRawScore) {
            highestRawScore = score;
        }
    }

    public void setValue(String type, String input) {
        if (input == null) {
            return;
        }
        switch (type) {

            case "my_status" -> {
                animestatus = status.valueOf(input);
                animeValues.put(type, input);
            }
            case "duration" -> {
                duration = Integer.parseInt(input);
            }
            case "series_episodes" -> episodes = Integer.parseInt(input);
            case "my_watched_episodes" -> progress = Integer.parseInt(input);
            case "my_score" -> {
                score = Integer.parseInt(input);

            }
            case "repeat" -> rewatches = Integer.parseInt(input);
            case "my_start_date" -> {
                input = input.replace("null", "0");
                SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd");
                Date d = null;
                try {
                    d = f.parse(input);
                } catch (ParseException e) {
                    throw new RuntimeException(e);
                }
                startDate = d.getTime();
                animeValues.put(type, input);
            }
            case "my_finish_date" -> {
                input = input.replace("null", "0");
                SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd");
                Date d = null;
                try {
                    d = f.parse(input);
                } catch (ParseException e) {
                    throw new RuntimeException(e);
                }
                endDate = d.getTime();
                animeValues.put(type, input);
            }
            case "series_start" -> {
                input = input.replace("null", "0");
                SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd");
                Date d = null;
                try {
                    d = f.parse(input);
                } catch (ParseException e) {
                    throw new RuntimeException(e);
                }
                showStartDate = d.getTime();
                animeValues.put(type, input);
            }
            case "series_end" -> {
                input = input.replace("null", "0");
                SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd");
                Date d = null;
                try {
                    d = f.parse(input);
                } catch (ParseException e) {
                    throw new RuntimeException(e);
                }
                showEndDate = d.getTime();
                animeValues.put(type, input);
            }

            case "animeid" -> {
                System.out.println("seriously what");
                // id = Integer.parseInt(input);
            }
            default -> animeValues.put(type, input);

        }
    }

    private double oldY;
    private long animation_length = 500;



    private static long lastPosUpdate = System.currentTimeMillis();



    public long getEndDate() {


        if (endDate > 0) {
            return endDate;
        }

        return getStartDate();
    }

    public long getStartDate() {
        return startDate <= 0 ? Long.MAX_VALUE : startDate;
    }

    public int getRewatches() {
        return rewatches;
    }

    public long getShowEndDate() {
        return showEndDate <= 0 ? getShowStartDate() : showEndDate;
    }

    public long getShowStartDate() {
        return showStartDate <= 0 ? Long.MAX_VALUE : showStartDate;
    }

    public int getTimeWatching() {

        return (int) Math.ceil(getAnimeDayDifference(startDate, endDate));
    }

    public double getWatchPace() {

        int timeWatching = getTimeWatching() + 1;
        if (timeWatching <= 0) {
            timeWatching = Integer.MAX_VALUE;
        }

        return ((progress * 1.0) / Math.max(timeWatching, 1.0));
    }

    public int getEpisodes() {
        return episodes;
    }

    public int getProgress() {
        return progress;
    }


    private int displayScore = -2;

    public int getScore() {

        if (displayScore == -2) {

            if (has_used_Decimal) {
               // System.out.println(max_score_value);
                if (has_used_non_point5) {
                    max_score_value = (int) (highestRawScore * 10);
                } else {
                    max_score_value = (int) (highestRawScore * 2);
                }
            } else {
                max_score_value = (int) highestRawScore;
            }


            displayScore = (int) (((score) / max_score_value) * 100.0);
        }
        return displayScore;

    }



    public int getValueInt(String type) {
        return switch (type) {
            case "series_episodes" -> episodes;
            case "my_watched_episodes" -> progress;
            case "my_score" -> getScore();
            default -> Integer.parseInt(animeValues.getOrDefault(type, "0"));

        };
    }

    public String getValue(String type) {
        return switch (type) {
            case "series_episodes" -> episodes + "";
            case "my_watched_episodes" -> progress + "";
            case "my_score" -> getScore() + "";
            case "color" -> animeValues.getOrDefault(type, "#ffffff");
            default -> animeValues.getOrDefault(type, "-1");

        };
    }
}

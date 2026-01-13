package me.injata.anime;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;

public class AnilistQueryManager {


    private static String directory = "animelists/";

    private static int searchingIndex = 0;
    private static String lastSearch = "";
    private static ArrayList<AnimeLog> searchResults = new ArrayList<>();


    public static AnimeProfile getAnimeProfile(String anilistName) {


        String profileText = "";
        //below is probably actually a bad idea. better to use ram than to use my 1gb of storage
        /*
        File file = new File(directory+anilistName+"_list.txt");
        if (new File(directory+anilistName+"_list.txt").exists()) {
            if (System.currentTimeMillis() - file.lastModified() > 120000) {
                profileText = queryAnilistAPI(anilistName);
            } else {
                try {
                    profileText = Files.readString(Path.of(directory+anilistName+ "_list.txt"), StandardCharsets.UTF_8);

                } catch (FileNotFoundException e) {
                    System.out.println("Failed to read file " + file.getName());
                    throw new RuntimeException(e);
                } catch (IOException e) {
                    System.out.println("Failed to read file " + file.getName());
                    throw new RuntimeException(e);
                }

            }
        }

         */

        profileText = queryAnilistAPI(anilistName);

        return getAnimeProfileJson(profileText, anilistName, "");

    }

    public static boolean characterSaved(String name) {


        return new File(directory + name + "_character.txt").exists();

    }


    public static AnimeCharacter queryAnimeCharacter(String name) {

        if (characterSaved(name)) {
            try {
                return new AnimeCharacter(Files.readString(Path.of(directory + name + "_character.txt"), StandardCharsets.UTF_8));
            } catch (IOException e) {
                throw new RuntimeException(e);

            }
        }


        String query = "query Character {\n" +
                "  Character(search: \"" + name + "\") {\n" +
                "    name {\n" +
                "      full\n" +
                "      native\n" +
                "    }\n" +
                "    description\n" +
                "    favourites\n" +
                "    dateOfBirth {\n" +
                "      day\n" +
                "      month\n" +
                "      year\n" +
                "    }\n" +
                "    bloodType\n" +
                "    age\n" +
                "    gender\n" +
                "    id\n" +
                "    image {\n" +
                "      large\n" +
                "      medium\n" +
                "    }\n" +
                "    siteUrl\n" +
                "  }\n" +
                "}";

        ObjectNode json = new ObjectMapper().createObjectNode();
        json.put("query", query);

        try {
            URL url = new URL("https://graphql.anilist.co");
            HttpURLConnection con = (HttpURLConnection) url.openConnection();

            con.setRequestMethod("POST");
            con.setRequestProperty("Content-Type", "application/json");
            con.setRequestProperty("Accept", "application/json");
            con.setDoOutput(true);
            con.setDoInput(true);
            // updateTextPool(true, "Error", "Anilist connection established.\nRequesting information...");


            OutputStream out = con.getOutputStream();

            out.write(json.toString().getBytes());

            int statusCode = con.getResponseCode();

            InputStream is = null;

            if (statusCode >= 200 && statusCode < 400) {
                is = con.getInputStream();
                System.out.println("managed to get input");

            } else {

                is = con.getErrorStream();
                System.out.println("Response Code:"
                        + con.getResponseCode());
                System.out.println(
                        "Response Message:"
                                + con.getResponseMessage());

            }


            BufferedReader responseReader = new BufferedReader(new InputStreamReader(is));

            String inputLine;
            StringBuffer response = new StringBuffer();

            while ((inputLine = responseReader.readLine()) != null) {
                response.append(inputLine);
            }
            responseReader.close();
            if (statusCode == 200) {//&& SAVE_FILES_ENABLED
                File file = new File(directory + name + "_character.txt");
                if (!file.exists()) {
                    (new File(directory)).mkdir();
                   // file.mkdir();
                    file.createNewFile();
                }
                FileWriter fileWriter = new FileWriter(file);
                fileWriter.write(response.toString().replace("{", "\n{"));
                fileWriter.close();
                System.out.println(" should have created the file "+directory + name + "_character.txt");

                return new AnimeCharacter(response.toString().replace("{", "\n{"));
            } else {
                //       updateTextPool(true, "Error", response.toString().replace("{", "\n{"));
                return null;
            }


        } catch (IOException e) {

            e.printStackTrace();
            //  updateTextPool(true, "Error", "IO Exception. please contact Injata (the dev):\n" + e.getMessage());
            return null;
        }

    }

    public static String queryAnilistAPI(String username) {
        String query = "query  { MediaListCollection(type: ANIME userName: \"" + username + "\") { user {id } lists { name entries {  id score repeat progress advancedScores status customLists notes startedAt { day month year } completedAt { day month year} media { format " +
                "relations {\n" +
                "         \n" +
                "            edges { " +
                "              relationType " +
                "              node { id title { romaji } }\n" +
                "            }\n" +
                "          }\n" +
                "id coverImage {extraLarge large medium color}  title { romaji english } episodes duration startDate {day month year} endDate {day month year} tags { category name } genres meanScore} } } } } ";
        ObjectNode json = new ObjectMapper().createObjectNode();
        json.put("query", query);

        try {
            URL url = new URL("https://graphql.anilist.co");
            HttpURLConnection con = (HttpURLConnection) url.openConnection();

            con.setRequestMethod("POST");
            con.setRequestProperty("Content-Type", "application/json");
            con.setRequestProperty("Accept", "application/json");
            con.setDoOutput(true);
            con.setDoInput(true);
            // updateTextPool(true, "Error", "Anilist connection established.\nRequesting information...");


            OutputStream out = con.getOutputStream();

            out.write(json.toString().getBytes());

            int statusCode = con.getResponseCode();

            InputStream is = null;

            if (statusCode >= 200 && statusCode < 400) {
                is = con.getInputStream();
                System.out.println("managed to get input");

            } else {

                is = con.getErrorStream();
                System.out.println("Response Code:"
                        + con.getResponseCode());
                System.out.println(
                        "Response Message:"
                                + con.getResponseMessage());

            }


            BufferedReader responseReader = new BufferedReader(new InputStreamReader(is));

            String inputLine;
            StringBuffer response = new StringBuffer();

            while ((inputLine = responseReader.readLine()) != null) {
                response.append(inputLine);
            }
            responseReader.close();
            if (statusCode == 200) {//&& SAVE_FILES_ENABLED
                // File file = new File(directory + username + "_list.txt");
                //   if (!file.exists()) {
                //        file.mkdir();
                //       file.createNewFile();
                //    }
                //    FileWriter fileWriter = new FileWriter(file);
                //    fileWriter.write(response.toString().replace("{", "\n{"));
                //    fileWriter.close();

                return response.toString().replace("{", "\n{");
            } else {
                //       updateTextPool(true, "Error", response.toString().replace("{", "\n{"));
                return "!" + response.toString().replace("{", "\n{");
            }


        } catch (IOException e) {

            e.printStackTrace();
            //  updateTextPool(true, "Error", "IO Exception. please contact Injata (the dev):\n" + e.getMessage());
            return "IO Exception. please contact Injata (the dev):\n" + e.getMessage();
        }

    }


    public static AnimeProfile getAnimeProfileJson(String input, String username, String type) {
        AnimeProfile profile = new AnimeProfile();
        try {
            JsonNode node = new ObjectMapper().readTree(input);


            profile.setProfileValue("user_name", username);

            profile.id = node.get("data").get("MediaListCollection").get("user").get("id").asInt();


            HashMap<String, String> hash = new HashMap<>();


            int i = 0;
            while (node.get("data").get("MediaListCollection").get("lists").get(i) != null) {
                int j = 0;
                JsonNode currentNode = node.get("data").get("MediaListCollection").get("lists").get(i);
                //    while (node.get("data").get("MediaListCollection").get("lists").get(i).get(j) != null) {


                while (currentNode.get("entries").get(j) != null) {
                    JsonNode animeLogJson = currentNode.get("entries").get(j);
                    String status = node.get("data").get("MediaListCollection").get("lists").get(i).get("name").textValue();

                    profile.addProfileValue("user_total_" + status, status);
                    if (!hash.containsKey(animeLogJson.get("media").get("id").asText())) {
                        hash.put(animeLogJson.get("media").get("id").asText(), "true");
                        // System.out.println(animeLogJson.get("media").get("title").get("romaji"));
                        AnimeLog log = new AnimeLog();
                        log.id = animeLogJson.get("media").get("id").intValue();

                        log.setScore(Double.parseDouble(animeLogJson.get("score").asText()));

                        log.setValue("repeat", animeLogJson.get("repeat").asText());


                        if (animeLogJson.get("media").has("format")) {
                            log.format = animeLogJson.get("media").get("format").textValue();
                        }

                        if (type.equals("Manga: ")) {
                            log.isManga = true;
                            log.setValue("series_episodes", animeLogJson.get("media").get("chapters").intValue() + "");


                        } else {
                            log.setValue("series_episodes", animeLogJson.get("media").get("episodes").intValue() + "");
                        }
                        log.setProgress(animeLogJson.get("progress").intValue());
                        // log.setValue("series_episodes",animeLogJson.get("media").get("chapters").intValue()+"");
                        log.setValue("duration", animeLogJson.get("media").get("duration").intValue() + "");
                        log.setValue("my_status", animeLogJson.get("status").textValue());

                        JsonNode startedAt = animeLogJson.get("startedAt");
                        log.setValue("my_start_date", startedAt.get("year").intValue() + "-" + startedAt.get("month").intValue() + "-" + startedAt.get("day").intValue());
                        JsonNode completedAt = animeLogJson.get("completedAt");
                        log.setValue("my_finish_date", completedAt.get("year").intValue() + "-" + completedAt.get("month").intValue() + "-" + completedAt.get("day").intValue());

                        JsonNode series_start = animeLogJson.get("media").get("startDate");
                        log.setValue("series_start", series_start.get("year").intValue() + "-" + series_start.get("month").intValue() + "-" + series_start.get("day").intValue());
                        JsonNode series_end = animeLogJson.get("media").get("endDate");
                        log.setValue("series_end", series_end.get("year").intValue() + "-" + series_end.get("month").intValue() + "-" + series_end.get("day").intValue());


                        log.setValue("series_title_english", type + animeLogJson.get("media").get("title").get("english").textValue());
                        if (log.getValue("series_title_english").equals("-1")) {
                            log.setValue("series_title_english", type + animeLogJson.get("media").get("title").get("romaji").textValue());
                        }
                        log.mediaType = type;

                        log.setValue("image", animeLogJson.get("media").get("coverImage").get("medium").textValue());
                        addLogValueIfNotNull(log, animeLogJson.get("media").get("coverImage"), "color");
                        log.rawData = animeLogJson;

                        profile.addAnime(log);


                        int x = 0;

                        if (animeLogJson.get("media").get("relations") != null) {
                            while (animeLogJson.get("media").get("relations").get("edges").get(x) != null) {
                                log.relations.add(animeLogJson.get("media").get("relations").get("edges").get(x).get("node").get("id").intValue() + "," + "," + animeLogJson.get("media").get("relations").get("edges").get(x).get("relationType").textValue());
                                //    System.out.println(animeLogJson.get("media").get("relations").get("edges").get(x).get("node").get("id").intValue() + "," + animeLogJson.get("media").get("relations").get("edges").get(x).get("relationType").textValue());
                                x++;
                            }
                        }
                    }
                    j++;


                }


                //     }

                i++;

            }
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        return profile;
    }

    public static void addLogValueIfNotNull(AnimeLog log, JsonNode node, String value) {
        if (node.get(value) == null) {

        } else {

            log.setValue("color", node.get("color").textValue());
        }
    }


}

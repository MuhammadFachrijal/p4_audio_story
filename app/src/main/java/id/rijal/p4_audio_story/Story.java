package id.rijal.p4_audio_story;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Story implements Serializable {
    public String id;
    public String title;
    public String themeColor;
    public String coverImage; // Diganti dari coverEmoji
    public List<Page> pages;

    public static class Page implements Serializable {
        public String text;
        public String image; // Diganti dari emoji

        public Page(String text, String image) {
            this.text = text;
            this.image = image;
        }
    }

    // Helper untuk parsing JSON
    public static List<Story> parseJson(String jsonString) {
        List<Story> stories = new ArrayList<>();
        try {
            JSONArray jsonArray = new JSONArray(jsonString);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);
                Story story = new Story();
                story.id = obj.getString("id");
                story.title = obj.getString("title");
                story.themeColor = obj.getString("themeColor");

                // Fallback jika json lama masih ada emoji, tapi prioritaskan image
                if (obj.has("coverImage")) {
                    story.coverImage = obj.getString("coverImage");
                } else {
                    story.coverImage = "default_cover.png";
                }

                story.pages = new ArrayList<>();
                JSONArray pagesArray = obj.getJSONArray("pages");
                for (int j = 0; j < pagesArray.length(); j++) {
                    JSONObject pageObj = pagesArray.getJSONObject(j);
                    String img = pageObj.has("image") ? pageObj.getString("image") : "default_page.png";

                    story.pages.add(new Page(
                            pageObj.getString("text"),
                            img
                    ));
                }
                stories.add(story);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return stories;
    }
}
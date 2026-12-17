package org.example.clientPlatform.response;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.ToString;

import java.util.List;

@Getter
@ToString
public class YouTubeVideoResponse {
    private List<Item> items;

    @Getter
    @ToString
    public static class Item{
        private String id;
        private Snippet snippet;
        private Statistics statistics;


        @Getter
        @ToString
        public static class Snippet{
            private String publishedAt;
            private String title;
            @SerializedName("channelTitle")
            private String channelName;
        }

        @Getter
        @ToString
        public static class Statistics{
            private Long viewCount;
            private Long likeCount;
            private Long commentCount;
        }}

}

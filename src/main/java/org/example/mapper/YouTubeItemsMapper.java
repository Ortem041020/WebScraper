package org.example.mapper;

import org.example.clientPlatform.response.YouTubeVideoResponse;

import java.util.HashMap;
import java.util.Map;

public class YouTubeItemsMapper {
    public Map<String, YouTubeVideoResponse.Item> toMap(YouTubeVideoResponse response){
        Map<String, YouTubeVideoResponse.Item> itemsById =  new HashMap<>();
        if (response!=null&&response.getItems()!=null){
            for (YouTubeVideoResponse.Item item:response.getItems()){
                itemsById.put(item.getId(),item);
            }
        }
        return itemsById;
    }
}

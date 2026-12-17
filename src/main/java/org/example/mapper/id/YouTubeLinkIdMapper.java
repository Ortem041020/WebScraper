package org.example.mapper.id;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class YouTubeLinkIdMapper {
    private static final Logger logger= LogManager.getLogger(YouTubeLinkIdMapper.class);
    private static final Pattern VIDEO_ID = Pattern.compile("[A-Za-z0-9_-]{11}");

    public List<String> extractId(List<String> links){
        List<URI> uris = links.stream()
                .map(URI::create)
                .toList();
        List<String> idList = new ArrayList<>();
        for (URI uri:uris){
            String host =uri.getHost();
            String path = uri.getPath();
            String query = uri.getQuery();

            if (query!=null&&path.equals("/watch")){
                String[] parameters = query.split("&");
                boolean found=false;
                for (String item: parameters){
                    if (item.startsWith("v=")){
                        String[] pair = item.split("=",2);
                        if (pair.length==2&&pair[0].equals("v") && VIDEO_ID.matcher(pair[1]).matches()){
                            found=true;
                            idList.add(pair[1]);
                        }
                    }
                }
                if (!found){
                    logger.info("Не найден корректный Video ID в параметре v");
                }
            }else if(path.contains("/shorts")) {
                boolean found=false;
                String[] items = path.split("/");
                if(items.length>=2 && VIDEO_ID.matcher(items[items.length-1]).matches()){
                    found=true;
                    idList.add(items[items.length-1]);
                }  if (!found){
                    logger.info("Не найден корректный Video ID в path");
                }

            }else if(host.equals("youtu.be")){
                boolean found=false;
                String candidate = path.substring(1);

                if (VIDEO_ID.matcher(candidate).matches()){
                    found=true;
                    idList.add(path);
                }
                if (!found){
                    logger.info("Не найден корректный Video ID в path ");
                }
            }
        }

        return idList;
    }
}

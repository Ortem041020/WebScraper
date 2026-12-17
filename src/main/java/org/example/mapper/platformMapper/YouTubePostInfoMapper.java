package org.example.mapper.platformMapper;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.clientPlatform.modelData.PostInfo;
import org.example.clientPlatform.response.YouTubeVideoResponse;
import org.example.platform.Platform;

import java.util.List;
import java.util.Optional;

public class YouTubePostInfoMapper {
    private static final Logger logger = LogManager.getLogger(YouTubePostInfoMapper.class);
    public Optional<PostInfo> toPostInfo(YouTubeVideoResponse response,
                                         String url){


    if (response==null){
        logger.info("Не удалось получить объект из JSON");
        return Optional.empty();
    }
    var items=response.getItems();
    if (items==null||items.isEmpty()){
        logger.info("Список видео пуст ");
        return Optional.empty();
    }

    var item = items.get(0);

    var snippet = item.getSnippet();
    var statistics = item.getStatistics();

    if (snippet==null){
        logger.info("Snippet пуст");
        return Optional.empty();
    }
    String author=snippet.getChannelName();
    String title =snippet.getTitle();
    String publishedAt = snippet.getPublishedAt();
    Long view = null;
    Long like = null;
    Long comment = null;

    if (statistics==null){
        logger.info("Statistics - empty");
    }else {
        like = statistics.getLikeCount();
        comment = statistics.getCommentCount();
        view = statistics.getViewCount();
    }
        PostInfo postInfo = new PostInfo(
                Platform.YOUTUBE,
                url,
                author,
                title,
                publishedAt,
                view,
                like,
                comment
        );


        return Optional.of(postInfo);
    }
}

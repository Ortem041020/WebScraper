package org.example.clientPlatform.DTO;

import com.google.gson.Gson;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.clientPlatform.response.YouTubeVideoResponse;
import org.example.mapper.YouTubeItemsMapper;
import org.example.mapper.id.YouTubeLinkIdMapper;
import org.example.validator.UrlListValidator;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

//Translator: Request-запрос, Sender- отправитель;
public class YouTubeRequestSender {

    private static final Logger logger = LogManager.getLogger(YouTubeRequestSender.class);

    private static final String API_URL=  "https://www.googleapis.com/youtube/v3/videos";
    private static final String PART="snippet,statistics";
    private final HttpClient httpClient;
    private final String apiKey;
    private static final int MAX_IDS_PER_REQUEST=50;
    private final Gson gson;
    private final UrlListValidator urlListValidator = new UrlListValidator();
    private final YouTubeItemsMapper mapper = new YouTubeItemsMapper();

    public YouTubeRequestSender(HttpClient httpClient, String apiKey,Gson gson) {
        this.httpClient = httpClient;
        this.apiKey = apiKey;
        this.gson=gson;
    }

    /**
     * <p>1. Извлекает ID видео из списка URL.
     * <p>2. Формирует строку ID для HTTP-запроса.
     *<p> 3. Отправляет GET-запрос к YouTube API.
     *<p> 4. Возвращает тело HTTP-ответа.
     * @param videoUrls список с ссылками
     * @return  String
     */
    private String getVideoJson(List<String> videoUrls) throws IOException, InterruptedException{
       urlListValidator.validate(videoUrls);
        List<String> videoIds = new YouTubeLinkIdMapper().extractId(videoUrls);
        String videoIdLine = String.join(",",videoIds );
        logger.info("готовая строка id-{}",videoIdLine);

        URI apiUri = URI.create(API_URL
                +"?id="+videoIdLine
                +"&part="+PART);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(apiUri)
                .header("x-goog-api-key", apiKey)
                .timeout(Duration.ofSeconds(15))
                .GET()
                .build();

        HttpResponse<String> response = httpClient
                .send(request,HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("YouTube API ответил кодом " + response.statusCode()
                    + ": " + response.body());
        }
        return response.body();
    }

    /**
     *<p> 1. Удаляет дубликаты URL.
     *<p> 2. Разбивает список на группы по 50 элементов.
     * <p>3. Получает JSON с данными видео для каждой группы.
     *<p>4. Преобразует JSON в объект YouTubeVideoResponse.
     * <p>5. Добавляет полученные Item в HashMap:
     *    key — ID видео, value — объект Item.
     * @param videoUrls  список с ссылками
     * @return {@code  Map<String,YouTubeVideoResponse.Item>}
     */
    //Translator: fetch-получать;
    public Map<String,YouTubeVideoResponse.Item> fetchItems(List<String> videoUrls) throws IOException, InterruptedException {
        urlListValidator.validate(videoUrls);
        List<String>uniqueUrls=videoUrls.stream()
                .distinct()
                .toList();

        logger.info("Количество URL: {}, количество дубликатов: {}",
                videoUrls.size(),
                uniqueUrls.size()-videoUrls.size());

        Map<String,YouTubeVideoResponse.Item> itemsById = new HashMap<>();

        for (int fromIndex=0;fromIndex<uniqueUrls.size();fromIndex+=MAX_IDS_PER_REQUEST){

            int toIndex=Math.min(fromIndex+MAX_IDS_PER_REQUEST,uniqueUrls.size());

            //Translator:batch-партия;
            List<String> batch = uniqueUrls.subList(fromIndex,toIndex);
            logger.info("Количество id переданных для отправки запроса-{}",batch.size());
            String json = getVideoJson(batch);
            YouTubeVideoResponse response =gson.fromJson(json,YouTubeVideoResponse.class);
            itemsById.putAll(mapper.toMap(response));
        }
        return itemsById;
    }
}




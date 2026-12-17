package org.example.app;


import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.clientPlatform.DTO.YouTubeRequestSender;
import org.example.clientPlatform.response.YouTubeVideoResponse;
import org.example.config.AppConfig;
import org.example.platform.Platform;
import org.example.repository.FileUrlRepository;
import org.example.service.WebScraperService;

import java.io.IOException;
import java.net.http.HttpClient;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;


public class App {
    private static final Logger logger= LogManager.getLogger(App.class);
    public static void main( String[] args ) throws IOException, InterruptedException, ExecutionException {

        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(15))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();

        Gson gson = new GsonBuilder()
                .setPrettyPrinting()
                .create();



      Map<Platform, List<String>> run = new WebScraperService(new FileUrlRepository(), client).run();
        AppConfig config = new AppConfig(Path.of("config.properties"));
        String apiKey=config.getRequired("YOUTUBE_API_KEY");
        YouTubeRequestSender tubeRequest = new YouTubeRequestSender(client, apiKey,gson);
        Map<String, YouTubeVideoResponse.Item> stringItemMap = tubeRequest.fetchItems(run.get(Platform.YOUTUBE));
        System.out.println(stringItemMap==null);
       /* for (Map.Entry<String, YouTubeVideoResponse.Item> entry : stringItemMap.entrySet()) {
            System.out.println("Key: " + entry.getKey());
            System.out.println("Value: " + entry.getValue());
        }*/



    }



}


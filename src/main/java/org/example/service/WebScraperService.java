package org.example.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.mapper.PlatformLinkGroupingMapper;
import org.example.mapper.PlatformLinkMapper;
import org.example.mapper.id.YouTubeLinkIdMapper;
import org.example.platform.Platform;
import org.example.platform.PlatformLink;
import org.example.repository.Repository;
import org.example.validator.LinkAvailabilityChecker;

import java.awt.*;
import java.awt.font.FontRenderContext;
import java.net.http.HttpClient;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.*;

public class WebScraperService {

    private static final Logger logger= LogManager.getLogger(WebScraperService.class);
    private static final int THREAD_MAX_COUNT=20;//назначаем максимальное количество потоков в пуле
    private final Repository repository;
    private final HttpClient httpClient;

    public WebScraperService(Repository repository, HttpClient httpClient){
        this.repository=repository;
        this.httpClient = httpClient;
    }

    public Map<Platform,List<String>> run() throws InterruptedException, ExecutionException {

        LinkAvailabilityChecker checker = new LinkAvailabilityChecker(httpClient);//создаем обьект который будет проверять ссылку
        List<String> loads =repository.load();//загрузили все содержимое из файла
        long start =System.currentTimeMillis();
        List<PlatformLink> platformLinks=loads.stream()
                .map(PlatformLinkMapper::toKnownPlatformLinks)//преобразуем url в обьект PlatformLinks
                .filter(Objects::nonNull)//отбрасываем значение null
                .toList();

        ExecutorService pool=Executors.newFixedThreadPool(THREAD_MAX_COUNT);
        List<Future<Boolean>> futures=new ArrayList<>();

        for (int i=0;i<platformLinks.size();i++){
            int numb=i;
            Callable<Boolean> task =()->{
                PlatformLink platformLink = platformLinks.get(numb);
                return checker.isValidLink(platformLink.toURI());
            };
            futures.add(pool.submit(task));
        }
        pool.shutdown();
        List<Boolean> responseThreads=new ArrayList<>();
        for (Future<Boolean> future:futures){
            try {
                responseThreads.add(future.get());
            }catch (ExecutionException e){
                responseThreads.add(false);
            }
        }

        List<PlatformLink> validPlatformLinks=new ArrayList<>();
        List<PlatformLink> notValidPlatformLinks=new ArrayList<>();
        for (int i=0;i<platformLinks.size();i++){
            if (responseThreads.get(i)){
                validPlatformLinks.add(platformLinks.get(i));
            }else notValidPlatformLinks.add(platformLinks.get(i));
        }

        logger.info("Pool закончил задачи за - {}",(System.currentTimeMillis()-start));
        logger.info("Не вылидные ссылки :{};",notValidPlatformLinks);
        logger.info("Из {} ссылок валидными являются: {}",loads.size(),validPlatformLinks.size());

        Map<Platform,List<String>> platformByLists = new PlatformLinkGroupingMapper().sortingPlatformLink(validPlatformLinks);


        return platformByLists;
    }
}

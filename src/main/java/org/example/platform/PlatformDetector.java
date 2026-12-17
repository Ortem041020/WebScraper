package org.example.platform;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.net.URI;

import static org.example.platform.Platform.UNKNOWN;

public class PlatformDetector  {

    private static final Logger log = LogManager.getLogger(PlatformDetector.class);

   public Platform detectPlatform(String url){

        try {
           URI uri= URI.create(url);
           if (uri.getHost()==null){
               log.warn("В строке \"{}\" нет хоста, это не ссылка", url);
               return UNKNOWN;
           }

        switch (uri.getHost()){
            case "youtube.com","www.youtube.com", "m.youtube.com","youtu.be", "music.youtube.com"-> {
                return Platform.YOUTUBE;
            }case "instagram.com", "www.instagram.com", "m.instagram.com","l.instagram.com", "instagr.am"-> {
                return Platform.INSTAGRAM;
            }case "tiktok.com", "www.tiktok.com", "m.tiktok.com", "vm.tiktok.com", "vt.tiktok.com"-> {
                return Platform.TIKTOK;
            }case "pinterest.com", "www.pinterest.com", "ru.pinterest.com", "pin.it"-> {
                return Platform.PINTEREST;
            }case "threads.net", "www.threads.net", "threads.com", "www.threads.com"-> {
                return Platform.THREADS;
            }case "vk.ru", "vk.com", "vkontakte.ru", "vk.me", "vk.cc", "vkvideo.ru", "vk.link"-> {
                return Platform.VK;
            }default -> {
                return UNKNOWN;
            }
        }
        }catch (IllegalArgumentException  e ){
            log.warn("строка: \"{}\" не соответствует синтаксису URI",url);
        }
        return UNKNOWN;
    }
}

package org.example.mapper;

import org.example.platform.Platform;
import org.example.platform.PlatformDetector;
import org.example.platform.PlatformLink;

import java.util.List;

public class PlatformLinkMapper {

    /**
     *  Преобразует URL-адрес в объект {@code PlatformLink},
     * содержащий определённую платформу и исходную ссылку.
     * @param url URL-адрес для определения платформы
     * @return PlatformLink, если платформа распознана;
     *         {@code null}, если платформа неизвестна или переданный url не является ссылкой
     *
     * */
    public static PlatformLink toKnownPlatformLinks(String url){
        PlatformDetector detector = new PlatformDetector();
        PlatformLink platformLink = new PlatformLink(detector.detectPlatform(url), url);
        return platformLink.getPlatform()!=Platform.UNKNOWN?platformLink:null;
    }

}

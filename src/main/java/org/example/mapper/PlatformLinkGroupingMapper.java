package org.example.mapper;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.platform.Platform;
import org.example.platform.PlatformLink;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class PlatformLinkGroupingMapper {
    private static final Logger logger= LogManager.getLogger(PlatformLinkGroupingMapper.class);
    /**
     *<p>Группирует ссылки по платформам.
     *<p> В качестве ключа используется {@code Platform.class},
     *<p> в качестве значения — список ссылок соответствующей платформы.
     *
     * @param links список объектов PlatformLink
     * @return {@code Map<Platform, List<String>>}
     */

    public Map<Platform,List<String>> sortingPlatformLink(List<PlatformLink> links){
        Map<Platform,List<String>> groupList= links.stream()
                .collect(Collectors.groupingBy(
                        PlatformLink::getPlatform,
                        () -> new EnumMap<>(Platform.class),
                        Collectors.mapping(
                                PlatformLink::getLink,
                                Collectors.toList()
                        )
                ));
        groupList.forEach((platform, linkList) ->
                logger.info("Платформа: {}, Количество ссылок: {} шт.",
                        platform, linkList.size())
        );//todo научусь выводить логи в файл под каждый класс переделать в debug;

        return groupList;
    }
}

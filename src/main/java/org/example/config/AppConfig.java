package org.example.config;


import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.Properties;

public class AppConfig {

    private static final Logger logger = LogManager.getLogger(AppConfig.class);
    /**
     *{@code Properties} это встроенный в Java класс для настроек вида «имя=значение». По сути, словарь Map<String, String> с готовым методом чтения из файла.
     * */
    private final Properties properties = new Properties();


    /**
     *<p> {@code Path configFile} это путь к файлу. {@code Path} современнее, чем {@code File}, он из пакета java.nio.file.
     *<p> {@code Files.exists(configFile)} проверяет, что файл есть. Если нет, пишем в лог и выходим через return. Это нормально: ключ может быть задан переменной окружения, и файл не обязателен.
     * <p>{@code try (BufferedReader reader = ...) { ... } }это try-with-resources. Всё, что объявлено в круглых скобках, Java закрывает автоматически по выходу из блока, даже если случилась ошибка. Без этого пришлось бы писать {@code finally} и вызывать {@code reader.close()} вручную.
     * <p>{@code StandardCharsets.UTF_8} задаёт кодировку. Без неё русские комментарии в файле могли бы читаться как мусор.
     *<p> {@code properties.load(reader)} читает файл и заполняет словарь.
     *<p> {@code catch (IOException e)}: если файл не прочитался, не роняем программу, а пишем предупреждение. Решать, что делать без ключа, будет тот, кто его запросит.
     * */
    public AppConfig(Path configFile){
        if(!Files.exists(configFile)){
            logger.info("Файл настроек {} не найден, используем только переменные окружения", configFile);
            return;
        }
        try(BufferedReader reader = Files.newBufferedReader(configFile, StandardCharsets.UTF_8) ){
            properties.load(reader);
        }catch (IOException e){
            logger.warn("Не удалось прочитать файл настроек {}: {}", configFile, e.getMessage());
        }
    }

    /**
     * <p>Порядок поиска: сначала переменная окружения, потом файл. Это общепринятый приоритет: окружение сильнее файла, поэтому в боевой среде (сервер) настройки можно переопределить, не трогая файл.
     * <p>isBlank() ловит и null-подобные случаи вроде пустой строки или пробелов.
     * <p>Возвращаем Optional<String>: значения может не быть, и вызывающий код обязан это учесть (как в YoutubeVideoIdExtractor).
     * @param name -
     *  */
    public Optional<String> get(String name){
        String value = System.getenv(name);

        if(value==null|| value.isBlank()){
            value=properties.getProperty(name);
        }
        if(value==null|| value.isBlank()){
            return Optional.empty();
        }
        return Optional.of(value.strip());
    }

    /**
     * <p>Для обязательных настроек: если значения нет, бросаем IllegalStateException («программа в неправильном состоянии, настройки не хватает»).
     *<p> orElseThrow(() -> new ...) это метод Optional: «достань значение, а если пусто, брось вот такое исключение». Лямбда () -> new ... нужна, чтобы исключение создавалось только при необходимости.
     * <p>Программа сразу упадёт с понятным сообщением, а не через минуту с загадочным NullPointerException. В профессиональной разработке это называется «fail fast» (падай быстро).
     * */
    public String getRequired(String name){
        return get(name).orElseThrow(()->
                new IllegalArgumentException("Не задана настройка " + name
                        + " (переменная окружения или config.properties)"));

    }


}

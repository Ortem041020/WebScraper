package org.example.validator;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;

public class LinkAvailabilityChecker {
    private static final Logger logger = LogManager.getLogger(LinkAvailabilityChecker.class);
    private final HttpClient httpClient;

    public LinkAvailabilityChecker(HttpClient httpClient){
        this.httpClient=httpClient;
    }
/**
 * Метод проверяет рабочая ли сылка
 *
 * @param uri - URI из класса {@code PlatformLink}
 * @return boolean значение
 */
    public  boolean isValidLink(URI uri){

        HttpRequest request = HttpRequest.newBuilder()
                .uri(uri)
                .timeout(Duration.ofSeconds(15))
                .GET()
                .build();

        try {
            HttpResponse<Void> response= httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.discarding()
            );
            int status=response.statusCode();

            if(status==HttpStatusResponse.BAD_REQUEST.getStatus()){
            logger.warn("Ошибка №{}. Запрос составлен неправильно по ссылке: {}"
                    ,HttpStatusResponse.BAD_REQUEST.getStatus()
                    ,uri);
            }else if(status==HttpStatusResponse.UNAUTHORIZED.getStatus()){
                logger.warn("Ошибка №{}. Нужно войти в аккаунт: {}"
                        ,HttpStatusResponse.UNAUTHORIZED.getStatus()
                        ,uri);
            }else if(status==HttpStatusResponse.NOT_FOUND.getStatus()){
                logger.warn("Ошибка №{}. Страницы с таким адресом нет: {}"
                        ,HttpStatusResponse.NOT_FOUND.getStatus()
                        ,uri);
            }
            if (status>=200&&status<400){
                logger.info("{} прошел проверку.",uri);
                return true;
            }else {
                return false;
            }

        }catch (HttpTimeoutException e) {
            logger.warn("Сервер не ответил за 15 секунд: {}", uri);
            return false;
        }catch (IOException e) {
            logger.warn("Ошибка соединения: {}",e.getMessage());
            return false;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.warn("Запрос был прерван на ссылке: {}",uri);
            return false;
        }
    }
}
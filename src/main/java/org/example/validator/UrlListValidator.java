package org.example.validator;

import java.util.List;
import java.util.Objects;

public class UrlListValidator {
    public void validate(List<String> urls){
        Objects.requireNonNull(urls,"Список ссылок переданный в метод является null");
        if (urls.isEmpty()){
            throw new IllegalArgumentException("Список ссылок переданный в метод пустой");
        }
    }
}

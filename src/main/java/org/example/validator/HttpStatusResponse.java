package org.example.validator;

import lombok.Getter;

@Getter
public enum HttpStatusResponse {

    BAD_REQUEST(400),
    UNAUTHORIZED(401),
    NOT_FOUND(404);

    private final int status;

    HttpStatusResponse(int status){
        this.status=status;
    }

}

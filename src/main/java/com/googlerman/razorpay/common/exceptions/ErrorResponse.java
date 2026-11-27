package com.googlerman.razorpay.common.exceptions;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(String errorCode, String description, LocalDateTime timeStamp, List<FieldError> fieldErrors) {

    public record FieldError(String errorMessage,String field){

    }

    public static ErrorResponse of(String errorCode,String description,LocalDateTime timeStamp){
        return new ErrorResponse(errorCode,description,timeStamp,null);
    }
    public static ErrorResponse of(String errorCode,String description,LocalDateTime timeStamp,List<FieldError>fieldErrors){
        return new ErrorResponse(errorCode,description,timeStamp,fieldErrors);
    }

}

package com.googlerman.razorpay.common.exceptions;

import lombok.Getter;

@Getter
public class DuplicateFoundException extends RuntimeException{
           private final String errorCode;
          public DuplicateFoundException (String errorCode,String exception){
              super(exception);
              this.errorCode=errorCode;
          }
}

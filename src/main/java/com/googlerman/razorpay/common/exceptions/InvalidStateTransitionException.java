package com.googlerman.razorpay.common.exceptions;

import lombok.Getter;

@Getter
public class InvalidStateTransitionException extends RuntimeException{
    private final String fromState;
    private final String event;

    public InvalidStateTransitionException(String fromState,String event){

        super("invalid state from "+fromState+" to " + event);
        this.fromState=fromState;
        this.event=event;
    }

}

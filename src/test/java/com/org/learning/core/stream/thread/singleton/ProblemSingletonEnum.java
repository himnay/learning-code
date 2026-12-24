package com.org.learning.core.stream.thread.singleton;

import lombok.Getter;

@Getter
public enum ProblemSingletonEnum {

    INSTANCE;   // the single instance of the enum

    private int someValue;

    public void setSomeValue(int someValue) {
        this.someValue = someValue;
    }
}

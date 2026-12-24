package com.org.learning.core.stream.thread.singleton;

import java.io.Serializable;

public class ProblemSingleton implements Serializable, Cloneable {

    // MUST be volatile to ensure proper visibility in DCL
    private static volatile ProblemSingleton instance;

    private ProblemSingleton() {
        // Rejects a reflective call once the instance exists. A reflective call before the first
        // getInstance() still gets through: only the enum variant is safe against that.
        if (instance != null) {
            throw new IllegalStateException(
                    "Singleton instance already created. Reflection attack prevented."
            );
        }
    }

    public static ProblemSingleton getInstance() {
        if (instance == null) {
            synchronized (ProblemSingleton.class) {
                if (instance == null) {
                    instance = new ProblemSingleton();
                }
            }
        }
        return instance;
    }

    // Deserialization returns the singleton instead of the copy it has just read. It must be getInstance():
    // in a JVM that hasn't used the singleton yet, the field itself is still null.
    private Object readResolve() {
        return getInstance();
    }

    @Override
    protected Object clone() throws CloneNotSupportedException {
        throw new CloneNotSupportedException("Cloning of this singleton is not allowed.");
    }
}

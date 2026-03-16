package com.idf.currencyratesvirtual1.exeption;

public class OptimisticLockException extends RuntimeException {
    public OptimisticLockException(String message) {
        super(message);
    }
}

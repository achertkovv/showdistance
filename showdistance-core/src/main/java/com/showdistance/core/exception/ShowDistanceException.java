package com.showdistance.core.exception;

/**
 * Базовое исключение проекта. Все остальные наследуются от него —
 * в UI достаточно ловить один тип.
 */
public class ShowDistanceException extends RuntimeException {
    public ShowDistanceException(String message) {
        super(message);
    }

    public ShowDistanceException(String message, Throwable cause) {
        super(message, cause);
    }
}

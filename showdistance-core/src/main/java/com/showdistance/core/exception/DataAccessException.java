package com.showdistance.core.exception;

/**
 * Ошибка чтения/записи CSV: файл не найден, нет прав, неверный формат.
 */
public class DataAccessException extends ShowDistanceException {
    public DataAccessException(String message) {
        super(message);
    }

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}

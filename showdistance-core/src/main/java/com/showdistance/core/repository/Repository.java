package com.showdistance.core.repository;

import java.util.List;

/**
 * Общий контракт любого хранилища: список элементов + сохранение.
 */
public interface Repository<T> {

    /**
     * Прочитать все элементы из источника.
     */
    List<T> findAll();

    /**
     * Перезаписать источник списком элементов.
     */
    void replaceAll(List<T> items);

    /**
     * Добавить один элемент, если его ещё нет. Возвращает true, если добавлен.
     */
    boolean append(T item);
}
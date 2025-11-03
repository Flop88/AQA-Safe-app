package com.example.myapplication.pages

import com.example.myapplication.base.UiActions

/**
 * Базовый класс для всех Page Object'ов
 * Содержит общие методы для работы со страницами
 */
abstract class BasePage(protected val uiActions: UiActions) {

    /**
     * Проверка что страница открыта (переопределить в наследниках)
     */
    abstract fun isDisplayed(): Boolean

    /**
     * Пауза для удобства
     */
    protected fun pause(millis: Long) {
        Thread.sleep(millis)
    }
}

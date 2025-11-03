package com.example.myapplication.pages

import com.example.myapplication.base.UiActions
import com.example.myapplication.config.TestConfig
import com.example.myapplication.utils.Logger

/**
 * Page Object для экрана онбординга (Introduction)
 */
class IntroductionPage(uiActions: UiActions) : BasePage(uiActions) {

    override fun isDisplayed(): Boolean {
        return uiActions.elementExists(TestConfig.SavefromIds.BTN_NEXT)
    }

    /**
     * Проходит весь процесс онбординга
     */
    fun completeIntroduction() {
        Logger.step(1, "Нажимаем кнопку Next 3 раза")
        repeat(3) { index ->
            Logger.info("Клик ${index + 1}/3")
            uiActions.clickByResourceId(TestConfig.SavefromIds.BTN_NEXT)
            pause(TestConfig.TIMEOUT_SHORT)
        }

        Logger.step(2, "Нажимаем кнопку Got it")
        uiActions.clickByResourceId(TestConfig.SavefromIds.BTN_NEXT)
        pause(TestConfig.TIMEOUT_SHORT)

        Logger.step(3, "Нажимаем кнопку OK")
        uiActions.clickByResourceId(TestConfig.SavefromIds.BTN_OK)
        pause(TestConfig.TIMEOUT_SHORT)
    }

    /**
     * Нажимает кнопку Next
     */
    fun clickNext() {
        uiActions.clickByResourceId(TestConfig.SavefromIds.BTN_NEXT)
        pause(TestConfig.TIMEOUT_SHORT)
    }

    /**
     * Нажимает кнопку OK
     */
    fun clickOk() {
        uiActions.clickByResourceId(TestConfig.SavefromIds.BTN_OK)
        pause(TestConfig.TIMEOUT_SHORT)
    }
}

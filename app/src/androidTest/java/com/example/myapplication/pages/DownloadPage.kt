package com.example.myapplication.pages

import com.example.myapplication.base.UiActions
import com.example.myapplication.config.TestConfig
import com.example.myapplication.utils.Logger

/**
 * Page Object для экрана загрузки видео
 */
class DownloadPage(uiActions: UiActions) : BasePage(uiActions) {

    override fun isDisplayed(): Boolean {
        return uiActions.elementExists(TestConfig.SavefromIds.ET_URL)
    }

    /**
     * Вводит URL видео
     */
    fun enterVideoUrl(url: String, pressDone: Boolean = true) {
        Logger.input("Вводим URL: $url")
        uiActions.inputTextByResourceId(
            resourceId = TestConfig.SavefromIds.ET_URL,
            text = url,
            clear = true,
            pressDone = pressDone
        )
    }

    /**
     * Нажимает кнопку поиска/анализа и ждет результатов
     */
    fun clickSearchButton(waitForResults: Boolean = true) {
        Logger.action("Нажимаем кнопку поиска")
        uiActions.clickByResourceId(TestConfig.SavefromIds.BTN_SEARCH)

        if (waitForResults) {
            Logger.info("Ожидание загрузки результатов...")
            // Ждем появления элементов с качеством видео
            uiActions.waitForElement(
                TestConfig.SavefromIds.TV_LABEL,
                timeout = TestConfig.TIMEOUT_NETWORK,
                throwOnTimeout = true
            )
        }
    }

    /**
     * Выбирает качество видео по тексту (например, "(720p)")
     * @param waitTimeout - время ожидания появления списка качеств
     */
    fun selectQuality(qualityText: String, waitTimeout: Long = 10000) {
        Logger.action("Выбираем качество: $qualityText")
        uiActions.clickByResourceIdAndText(
            resourceId = TestConfig.SavefromIds.TV_LABEL,
            text = qualityText,
            waitTimeout = waitTimeout
        )
        pause(TestConfig.TIMEOUT_SHORT)
    }

    /**
     * Нажимает кнопку Download
     */
    fun clickDownload() {
        Logger.action("Нажимаем кнопку Download")
        uiActions.clickByResourceId(TestConfig.SavefromIds.BTN_DOWNLOAD)
        pause(TestConfig.TIMEOUT_MEDIUM)
    }

    /**
     * Полный процесс загрузки видео
     */
    fun downloadVideo(
        url: String = TestConfig.TestData.TEST_VIDEO_URL,
        quality: String = TestConfig.TestData.VIDEO_QUALITY_720P
    ) {
        Logger.step(1, "Вводим URL видео и нажимаем Done")
        enterVideoUrl(url, pressDone = true)

        // Увеличенная пауза чтобы приложение обработало URL
        Logger.info("Ждем обработки URL приложением...")
        pause(TestConfig.TIMEOUT_EXTRA_LONG)

        Logger.step(2, "Нажимаем кнопку поиска и ждем результатов")
        clickSearchButton(waitForResults = true)

        Logger.step(3, "Выбираем качество ($quality)")
        selectQuality(quality)

        Logger.step(4, "Нажимаем кнопку Download")
        clickDownload()
    }
}

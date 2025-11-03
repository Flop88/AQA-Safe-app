package com.example.myapplication

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.myapplication.base.BaseTest
import com.example.myapplication.config.TestConfig
import com.example.myapplication.pages.DownloadPage
import com.example.myapplication.pages.IntroductionPage
import com.example.myapplication.utils.Logger
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Тесты для приложения Savefrom Helper
 * Использует Page Object Pattern для удобства поддержки
 */
@RunWith(AndroidJUnit4::class)
class SavefromHelperTest : BaseTest() {

    private lateinit var introductionPage: IntroductionPage
    private lateinit var downloadPage: DownloadPage

    // Указываем package для автоматической диагностики при ошибках
    override val targetPackage = TestConfig.SAVEFROM_PACKAGE

    // Включаем перезапуск приложения перед каждым тестом
    override val restartBeforeEachTest = true

    // Очищаем данные при перезапуске (каждый тест начинается с чистого состояния)
    override val clearDataOnRestart = true

    override fun onSetup() {
        // Инициализируем Page Objects
        introductionPage = IntroductionPage(uiActions)
        downloadPage = DownloadPage(uiActions)

        // Приложение уже запущено в handleAppRestart() из BaseTest
        // Просто даем время на загрузку
        pause(TestConfig.TIMEOUT_MEDIUM)
    }

//    @Test
//    fun testIntroduction() {
//        Logger.testStart("Introduction")
//
//        // Просто вызываем метод Page Object'а
//        introductionPage.completeIntroduction()
//
//        Logger.testEnd()
//    }

    @Test
    fun testStepByStep720P() {
        Logger.testStart("Step by Step Download")

        // Или можно вызывать методы по отдельности для более детального контроля
        Logger.step(1, "Вводим URL")
        downloadPage.enterVideoUrl(TestConfig.TestData.TEST_VIDEO_URL)

        // Увеличенная пауза чтобы приложение обработало URL
        Logger.info("Ждем обработки URL приложением...")
        pause(TestConfig.TIMEOUT_EXTRA_LONG)

        Logger.step(2, "Нажимаем поиск и ждем результатов")
        downloadPage.clickSearchButton(waitForResults = true)

        Logger.step(3, "Выбираем качество")
        downloadPage.selectQuality(TestConfig.TestData.VIDEO_QUALITY_720P)

        Logger.step(4, "Начинаем загрузку")
        downloadPage.clickDownload()

        Logger.testEnd()
    }

    @Test
    fun testStepByStep480P() {
        Logger.testStart("Step by Step Download")

        // Или можно вызывать методы по отдельности для более детального контроля
        Logger.step(1, "Вводим URL")
        downloadPage.enterVideoUrl(TestConfig.TestData.TEST_VIDEO_URL)

        // Увеличенная пауза чтобы приложение обработало URL
        Logger.info("Ждем обработки URL приложением...")
        pause(TestConfig.TIMEOUT_EXTRA_LONG)

        Logger.step(2, "Нажимаем поиск и ждем результатов")
        downloadPage.clickSearchButton(waitForResults = true)

        Logger.step(3, "Выбираем качество")
        downloadPage.selectQuality(TestConfig.TestData.VIDEO_QUALITY_480P)

        Logger.step(4, "Начинаем загрузку")
        downloadPage.clickDownload()

        Logger.testEnd()
    }

    /**
     * Отладочный тест для просмотра структуры экрана
     */
//    @Test
//    fun debugScreen() {
//        uiActions.debugScreen(TestConfig.SAVEFROM_PACKAGE)
//    }
}

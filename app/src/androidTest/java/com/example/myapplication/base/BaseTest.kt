package com.example.myapplication.base

import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import com.example.myapplication.utils.AppLauncher
import com.example.myapplication.utils.Logger
import org.junit.Before
import org.junit.Rule
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/**
 * Базовый класс для всех UI тестов
 * Предоставляет общие инструменты: device, uiActions, appLauncher
 */
abstract class BaseTest {

    protected lateinit var device: UiDevice
    protected lateinit var uiActions: UiActions
    protected lateinit var appLauncher: AppLauncher

    /**
     * Package name приложения для тестирования
     * Переопределите в наследниках
     */
    protected open val targetPackage: String? = null

    /**
     * Перезапускать ли приложение перед каждым тестом
     * По умолчанию false - запуск только один раз в setUp
     */
    protected open val restartBeforeEachTest: Boolean = false

    /**
     * Очищать ли данные при перезапуске
     * Если true - полный сброс приложения (как первый запуск)
     * Если false - просто перезапуск (данные сохраняются)
     */
    protected open val clearDataOnRestart: Boolean = false

    /**
     * Правило для автоматической диагностики при падении теста
     */
    @get:Rule
    val testWatcher = object : TestWatcher() {
        override fun failed(e: Throwable?, description: Description?) {
            Logger.error("Тест упал: ${description?.methodName}")
            Logger.error("Причина: ${e?.message}")

            // Если указан package, показываем debug screen
            targetPackage?.let { pkg ->
                try {
                    Logger.info("Автоматическая диагностика экрана...")
                    uiActions.debugScreen(pkg)
                } catch (debugError: Exception) {
                    Logger.error("Не удалось выполнить диагностику: ${debugError.message}")
                }
            }
        }

        override fun succeeded(description: Description?) {
            Logger.success("Тест пройден: ${description?.methodName}")
        }
    }

    // Флаг для отслеживания первого запуска
    private var isFirstRun = true

    @Before
    fun baseSetup() {
        device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
        uiActions = UiActions(device)
        appLauncher = AppLauncher(device)

        // Обрабатываем перезапуск приложения
        handleAppRestart()

        // Вызываем setup наследника (если есть)
        onSetup()
    }

    /**
     * Обрабатывает логику перезапуска приложения перед тестом
     */
    private fun handleAppRestart() {
        targetPackage?.let { pkg ->
            when {
                // Первый запуск с перезапуском - запускаем с очисткой данных если нужно
                isFirstRun && restartBeforeEachTest -> {
                    isFirstRun = false
                    if (clearDataOnRestart) {
                        Logger.info("🔄 Первый запуск с очисткой данных...")
                        appLauncher.clearAppData(pkg)
                    }
                    appLauncher.launchApp(pkg, waitTime = 5000L)
                }
                // Первый запуск БЕЗ перезапуска - onSetup() сам запустит
                isFirstRun -> {
                    isFirstRun = false
                    // onSetup() сам запустит приложение
                }
                // Не первый запуск и включен перезапуск
                restartBeforeEachTest -> {
                    Logger.info("⚡ Перезапуск приложения перед тестом...")
                    appLauncher.restartApp(
                        packageName = pkg,
                        clearData = clearDataOnRestart,
                        waitTime = 5000L
                    )
                }
                // Просто продолжаем с текущим состоянием
                else -> {
                    Logger.info("ℹ️  Используется текущее состояние приложения")
                }
            }
        }
    }

    /**
     * Переопределите этот метод для дополнительной настройки в наследниках
     */
    protected open fun onSetup() {
        // По умолчанию ничего не делаем
    }

    /**
     * Удобный метод для паузы
     */
    protected fun pause(millis: Long) {
        Thread.sleep(millis)
    }

    /**
     * Безопасное выполнение действия с повторами
     */
    protected fun <T> retryOnFailure(
        attempts: Int = 3,
        delayMs: Long = 1000,
        action: () -> T
    ): T {
        var lastException: Exception? = null

        repeat(attempts) { attempt ->
            try {
                Logger.debug("Попытка ${attempt + 1}/$attempts")
                return action()
            } catch (e: Exception) {
                lastException = e
                Logger.error("Попытка ${attempt + 1} не удалась: ${e.message}")
                if (attempt < attempts - 1) {
                    Thread.sleep(delayMs)
                }
            }
        }

        throw lastException ?: IllegalStateException("Неизвестная ошибка")
    }
}

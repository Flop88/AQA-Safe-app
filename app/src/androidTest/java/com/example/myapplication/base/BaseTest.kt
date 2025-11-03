package com.example.myapplication.base

import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import com.example.myapplication.config.TestConfig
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

    companion object {
        // Флаг для отслеживания первого запуска ВСЕХ тестов (общий для всех экземпляров)
        private val firstRunMap = mutableMapOf<String, Boolean>()
    }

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
            // Определяем это первый запуск для данного пакета или нет
            val testClassKey = "${this::class.java.name}_$pkg"
            val isFirstRun = !firstRunMap.getOrDefault(testClassKey, false)

            if (isFirstRun) {
                firstRunMap[testClassKey] = true
            }

            when {
                // Включен перезапуск - ВСЕГДА перезапускаем
                restartBeforeEachTest -> {
                    if (isFirstRun) {
                        Logger.info("🔄 Первый запуск с очисткой данных...")
                    } else {
                        Logger.info("⚡ Перезапуск приложения перед тестом...")
                    }

                    // Используем resetApp если нужна очистка данных, иначе restartApp
                    if (clearDataOnRestart) {
                        appLauncher.resetApp(packageName = pkg, waitTime = 5000L)
                    } else {
                        appLauncher.restartApp(
                            packageName = pkg,
                            clearData = false,
                            waitTime = 5000L
                        )
                    }
                }
                // Первый запуск БЕЗ перезапуска - onSetup() сам запустит
                isFirstRun -> {
                    Logger.info("ℹ️  Первый запуск - onSetup() запустит приложение")
                    // onSetup() сам запустит приложение
                }
                // Не первый запуск, перезапуск выключен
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

    /**
     * Вручную сбрасывает приложение в начальное состояние
     * (останавливает, очищает данные, запускает заново)
     * Используйте если нужен сброс внутри теста
     */
    protected fun resetApp() {
        targetPackage?.let { pkg ->
            Logger.info("🔄 Ручной сброс приложения...")
            appLauncher.resetApp(packageName = pkg, waitTime = 5000L)
            pause(TestConfig.TIMEOUT_MEDIUM)
        } ?: run {
            Logger.error("targetPackage не указан - невозможно сбросить приложение")
        }
    }

    /**
     * Проверяет установлено ли тестируемое приложение
     */
    protected fun isAppInstalled(): Boolean {
        return targetPackage?.let { pkg ->
            appLauncher.isAppInstalled(pkg)
        } ?: false
    }

    /**
     * Перезапускает приложение без очистки данных
     * Используйте если нужно просто перезапустить приложение
     */
    protected fun restartApp() {
        targetPackage?.let { pkg ->
            Logger.info("🔄 Ручной перезапуск приложения...")
            appLauncher.restartApp(packageName = pkg, clearData = false, waitTime = 5000L)
            pause(TestConfig.TIMEOUT_MEDIUM)
        } ?: run {
            Logger.error("targetPackage не указан - невозможно перезапустить приложение")
        }
    }
}

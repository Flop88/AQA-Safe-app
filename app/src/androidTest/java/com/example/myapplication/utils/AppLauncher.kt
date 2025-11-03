package com.example.myapplication.utils

import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice

/**
 * Утилита для запуска приложений
 */
class AppLauncher(private val device: UiDevice) {

    /**
     * Запускает приложение по package name
     * @param packageName - имя пакета приложения
     * @param waitTime - время ожидания после запуска (в миллисекундах)
     * @throws IllegalStateException если приложение не установлено или не запустилось
     */
    fun launchApp(packageName: String, waitTime: Long = 5000L) {
        Logger.info("Автоматический запуск приложения: $packageName")

        // Проверяем что приложение установлено
        if (!isAppInstalled(packageName)) {
            throw IllegalStateException(
                "❌ Приложение $packageName не установлено на устройстве!\n\n" +
                "Для установки APK выполните:\n" +
                "adb install -r путь/к/приложению.apk"
            )
        }

        // Возвращаемся на home screen
        device.pressHome()
        Thread.sleep(1000)

        try {
            // Запускаем через monkey
            val result = device.executeShellCommand("monkey -p $packageName 1")
            Logger.debug("Результат запуска: $result")

            if (result.contains("No activities found") || result.contains("not installed")) {
                throw IllegalStateException(
                    "❌ Приложение $packageName не установлено на устройстве!\n\n" +
                    "Для проверки установленных приложений выполните:\n" +
                    "adb shell pm list packages | grep ${packageName.split(".").last()}\n\n" +
                    "Для установки APK:\n" +
                    "adb install -r путь/к/приложению.apk"
                )
            }

            Logger.success("Приложение запущено")
        } catch (e: Exception) {
            Logger.error("Ошибка при запуске: ${e.message}")
            throw IllegalStateException(
                "❌ Не удалось запустить приложение $packageName\n" +
                "Убедитесь, что:\n" +
                "1. Приложение установлено на эмуляторе\n" +
                "2. Название пакета правильное: $packageName\n\n" +
                "Ошибка: ${e.message}"
            )
        }

        // Ждем загрузки приложения
        Logger.info("Ожидание загрузки приложения...")
        Thread.sleep(waitTime)

        // Проверяем что приложение открыто
        verifyAppIsRunning(packageName)
    }

    /**
     * Проверяет что приложение запущено
     */
    private fun verifyAppIsRunning(packageName: String) {
        val isAppRunning = device.hasObject(By.pkg(packageName))
        if (!isAppRunning) {
            val currentApp = device.currentPackageName
            throw IllegalStateException(
                "❌ Приложение $packageName не запустилось!\n" +
                "Текущее активное приложение: $currentApp\n\n" +
                "Проверьте:\n" +
                "1. Приложение установлено: adb shell pm list packages | grep ${packageName.split(".").last()}\n" +
                "2. Правильность имени пакета\n" +
                "3. Запустите приложение вручную и проверьте работает ли оно"
            )
        }
        Logger.success("Приложение успешно запущено и готово к тестированию")
    }

    /**
     * Проверяет установлено ли приложение
     */
    fun isAppInstalled(packageName: String): Boolean {
        // pm path возвращает путь к apk если приложение установлено
        // или пустую строку если не установлено
        val result = device.executeShellCommand("pm path $packageName")
        Logger.debug("Проверка установки $packageName: '$result'")

        // Если приложение установлено, команда вернет "package:/path/to/app"
        return result.trim().isNotEmpty() && result.startsWith("package:")
    }

    /**
     * Останавливает приложение (force-stop)
     */
    fun stopApp(packageName: String) {
        Logger.info("Остановка приложения: $packageName")
        device.executeShellCommand("am force-stop $packageName")
        Thread.sleep(1000)
        Logger.success("Приложение остановлено")
    }

    /**
     * Очищает данные приложения (аналог "Clear Data" в настройках)
     * ВНИМАНИЕ: удаляет все данные приложения!
     */
    fun clearAppData(packageName: String) {
        Logger.info("Очистка данных приложения: $packageName")
        val result = device.executeShellCommand("pm clear $packageName")
        Thread.sleep(1000)

        Logger.debug("Результат pm clear: '$result'")

        // Проверяем что команда выполнена успешно
        // Success, пустая строка или отсутствие ошибок считаются успехом
        if (result.contains("Success", ignoreCase = true) ||
            result.trim().isEmpty() ||
            !result.contains("Error", ignoreCase = true)) {
            Logger.success("Данные приложения очищены")
        } else {
            Logger.error("Не удалось очистить данные: $result")
        }
    }

    /**
     * Перезапускает приложение (останавливает и запускает заново)
     * @param clearData - если true, очищает данные приложения перед запуском
     */
    fun restartApp(packageName: String, clearData: Boolean = false, waitTime: Long = 5000L) {
        Logger.info("Перезапуск приложения: $packageName")

        // Останавливаем приложение
        stopApp(packageName)

        // Очищаем данные если нужно
        if (clearData) {
            clearAppData(packageName)
        }

        // Запускаем заново
        launchApp(packageName, waitTime)
    }

    /**
     * Возвращает приложение в начальное состояние
     * (останавливает, очищает данные, запускает)
     */
    fun resetApp(packageName: String, waitTime: Long = 5000L) {
        Logger.info("Сброс приложения в начальное состояние")
        restartApp(packageName, clearData = true, waitTime = waitTime)
    }
}

package com.example.myapplication

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SavefromHelperTest {

    private lateinit var device: UiDevice
    private lateinit var testManager: TestManager
    private val targetPackage = "com.example.savefromNew"

    @Before
    fun setup() {
        device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
        testManager = TestManager(device)

        // Возвращаемся на home screen
        device.pressHome()
        Thread.sleep(1000)

        // Запускаем приложение через adb команду (более надежный способ)
        println("🚀 Автоматический запуск приложения: $targetPackage")

        try {
            // Способ 1: Через monkey (работает всегда, если приложение установлено)
            val result = device.executeShellCommand("monkey -p $targetPackage 1")
            println("Результат запуска: $result")

            if (result.contains("No activities found") || result.contains("not installed")) {
                throw IllegalStateException(
                    "❌ Приложение $targetPackage не установлено на устройстве!\n\n" +
                    "Для проверки установленных приложений выполните:\n" +
                    "adb shell pm list packages | grep savefrom\n\n" +
                    "Для установки APK:\n" +
                    "adb install -r путь/к/savefrom.apk"
                )
            }

            println("✅ Приложение запущено")
        } catch (e: Exception) {
            println("❌ Ошибка при запуске: ${e.message}")
            throw IllegalStateException(
                "❌ Не удалось запустить приложение $targetPackage\n" +
                "Убедитесь, что:\n" +
                "1. Приложение установлено на эмуляторе\n" +
                "2. Название пакета правильное: $targetPackage\n\n" +
                "Ошибка: ${e.message}"
            )
        }

        // Ждем загрузки приложения
        println("⏳ Ожидание загрузки приложения...")
        Thread.sleep(5000)

        // Проверяем что приложение открыто
        val isAppRunning = device.hasObject(By.pkg(targetPackage))
        if (!isAppRunning) {
            // Показываем список запущенных приложений для отладки
            val currentApp = device.currentPackageName
            throw IllegalStateException(
                "❌ Приложение $targetPackage не запустилось!\n" +
                "Текущее активное приложение: $currentApp\n\n" +
                "Проверьте:\n" +
                "1. Приложение установлено: adb shell pm list packages | grep savefrom\n" +
                "2. Правильность имени пакета\n" +
                "3. Запустите приложение вручную и проверьте работает ли оно"
            )
        }

        println("✅ Приложение успешно запущено и готово к тестированию")
    }

    @Test
    fun testIntroduction() {
        println("\n" + "=".repeat(60))
        println("🚀 НАЧАЛО ТЕСТА: Introduction")
        println("=".repeat(60))

        // Даем время на просмотр экрана
        pause(2000)

        // 1. Кликаем на кнопку Next 3 раза
        println("\n1️⃣ Нажимаем кнопку Next 3 раза...")
        repeat(3) { index ->
            println("  Клик ${index + 1}/3")
            testManager.clickElementByResourceId("com.example.savefromNew:id/btn_next")
            pause(1000)
        }

        // 2. Кликаем на кнопку Got it
        println("\n2️⃣ Нажимаем кнопку Got it...")
        testManager.clickElementByResourceId("com.example.savefromNew:id/btn_next")
        pause(1000)

        // 3. Кликаем на кнопку OK
        println("\n3️⃣ Нажимаем кнопку OK...")
        testManager.clickElementByResourceId("android:id/button1")
        pause(1000)

        println("\n✅ ТЕСТ ЗАВЕРШЕН УСПЕШНО!")
        println("=".repeat(60) + "\n")
    }

    @Test
    fun testDownloadVideo() {
        println("\n" + "=".repeat(60))
        println("🚀 НАЧАЛО ТЕСТА: Download Video")
        println("=".repeat(60))

        // Даем время на просмотр экрана
        pause(2000)

        // 1. Вставляем URL в поле ввода и нажимаем Done
        println("\n1️⃣ Вводим URL видео и нажимаем Done...")
        testManager.inputTextByResourceId(
            "com.example.savefromNew:id/et_url",
            "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
            pressDone = true
        )
        pause(7000)

        // 2. Кликаем на кнопку
        println("\n2️⃣ Нажимаем кнопку поиска...")
        testManager.clickElementByResourceId("com.example.savefromNew:id/button")
        pause(3000) // Ждем загрузки вариантов

        // 3. Выбираем качество 720p
        println("\n3️⃣ Выбираем качество (720p)...")
        testManager.clickElementByResourceIdAndText("com.example.savefromNew:id/tv_label", "(720p)")
        pause(1000)

        // 4. Кликаем на кнопку Download
        println("\n4️⃣ Нажимаем кнопку Download...")
        testManager.clickElementByResourceId("com.example.savefromNew:id/btn_download")
        pause(2000)

        println("\n✅ ТЕСТ ЗАВЕРШЕН УСПЕШНО!")
        println("=".repeat(60) + "\n")
    }

    // ========== HELPER МЕТОДЫ ==========

    private fun pause(millis: Long) {
        Thread.sleep(millis)
    }

    @Test
    fun debugScreen() {
        testManager.debugScreen(targetPackage)
    }
}

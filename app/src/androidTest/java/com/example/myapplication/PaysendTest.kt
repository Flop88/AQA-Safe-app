package com.example.myapplication

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PaysendTest {

    private lateinit var device: UiDevice
    private lateinit var testManager: TestManager
    private val targetPackage = "com.paysend.smt"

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
                    "adb shell pm list packages | grep paysend\n\n" +
                    "Для установки APK:\n" +
                    "adb install -r путь/к/paysend.apk"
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
                "1. Приложение установлено: adb shell pm list packages | grep paysend\n" +
                "2. Правильность имени пакета\n" +
                "3. Запустите приложение вручную и проверьте работает ли оно"
            )
        }

        println("✅ Приложение успешно запущено и готово к тестированию")
    }

    @Test
    fun testPhoneInputFlow() {
        println("\n" + "=".repeat(60))
        println("🚀 НАЧАЛО ТЕСТА")
        println("=".repeat(60))

        // Даем время на просмотр экрана
        pause(2000)

        testManager.clickElementByText("Log in", index = 0)
        pause(2000)


        testManager.clickElementByContentDescription("KeyboardArrowDown")
        pause(500)
        testManager.clickElementByText("Serbia", index = 0)

        testManager.inputText("381616295204")
        pause(1300)

        // 3. Клик по второй кнопке
        println("\n3️⃣ Нажимаем вторую кнопку...")
        testManager.clickElementByText("Continue", index = 0)

        pause(15000)

        // Ждем смс и вводим вручную


        pause(10000)

        testManager.clickElementByText("Withdrawal", index = 0)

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
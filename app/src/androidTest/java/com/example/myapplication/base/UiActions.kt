package com.example.myapplication.base

import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import com.example.myapplication.utils.Logger
import androidx.test.uiautomator.Until

/**
 * Базовые UI действия для взаимодействия с элементами
 */
class UiActions(private val device: UiDevice) {

    /**
     * Клик по элементу по resource ID
     * @param waitTimeout - время ожидания элемента (0 = не ждать)
     */
    fun clickByResourceId(resourceId: String, index: Int = 0, waitTimeout: Long = 0) {
        // Ждем появления элемента если нужно
        if (waitTimeout > 0) {
            Logger.debug("Ожидание появления элемента '$resourceId' (timeout: ${waitTimeout}ms)")
            val appeared = device.wait(Until.hasObject(By.res(resourceId)), waitTimeout)
            if (!appeared) {
                Logger.error("Элемент не появился за ${waitTimeout}ms")
                throw IllegalStateException(
                    "❌ Элемент с resource-id '$resourceId' не появился за ${waitTimeout}ms!\n" +
                    "Используйте debugScreen() для просмотра доступных элементов."
                )
            }
        }

        val elements = device.findObjects(By.res(resourceId))

        if (elements.isEmpty()) {
            throw IllegalStateException(
                "❌ Элементы с resource-id '$resourceId' не найдены!\n" +
                "Используйте debugScreen() для просмотра доступных элементов."
            )
        }

        if (elements.size <= index) {
            throw IllegalStateException(
                "❌ Недостаточно элементов '$resourceId'\n" +
                "Найдено: ${elements.size}, требуется индекс: $index"
            )
        }

        Logger.action("Клик по элементу с id '$resourceId' [индекс $index из ${elements.size}]")
        elements[index].click()
        Logger.success("Клик выполнен")
    }

    /**
     * Клик по элементу по тексту
     */
    fun clickByText(text: String, index: Int = 0) {
        val elements = device.findObjects(By.text(text))

        if (elements.isEmpty()) {
            throw IllegalStateException(
                "❌ Элементы с текстом '$text' не найдены!\n" +
                "Используйте debugScreen() для просмотра доступных элементов."
            )
        }

        if (elements.size <= index) {
            throw IllegalStateException(
                "❌ Недостаточно элементов '$text'\n" +
                "Найдено: ${elements.size}, требуется индекс: $index"
            )
        }

        Logger.action("Клик по элементу с текстом '$text' [индекс $index из ${elements.size}]")
        elements[index].click()
        Logger.success("Клик выполнен")
    }

    /**
     * Клик по элементу по content description
     */
    fun clickByContentDescription(description: String, index: Int = 0) {
        val elements = device.findObjects(By.desc(description))

        if (elements.isEmpty()) {
            throw IllegalStateException(
                "❌ Элементы с description '$description' не найдены!\n" +
                "Используйте debugScreen() для просмотра доступных элементов."
            )
        }

        if (elements.size <= index) {
            throw IllegalStateException(
                "❌ Недостаточно элементов '$description'\n" +
                "Найдено: ${elements.size}, требуется индекс: $index"
            )
        }

        Logger.action("Клик по элементу с description '$description' [индекс $index из ${elements.size}]")
        elements[index].click()
        Logger.success("Клик выполнен")
    }

    /**
     * Клик по элементу с resource ID и конкретным текстом
     * @param waitTimeout - время ожидания появления элементов (в миллисекундах)
     */
    fun clickByResourceIdAndText(
        resourceId: String,
        text: String,
        waitTimeout: Long = 5000
    ) {
        Logger.debug("Ожидание появления элементов с id '$resourceId' (timeout: ${waitTimeout}ms)")

        // Ждем появления элементов
        val appeared = device.wait(Until.hasObject(By.res(resourceId)), waitTimeout)

        if (!appeared) {
            Logger.error("Элементы не появились за ${waitTimeout}ms")
            throw IllegalStateException(
                "❌ Элементы с resource-id '$resourceId' не появились за ${waitTimeout}ms!\n" +
                "Используйте debugScreen() для просмотра доступных элементов."
            )
        }

        val elements = device.findObjects(By.res(resourceId))

        if (elements.isEmpty()) {
            throw IllegalStateException(
                "❌ Элементы с resource-id '$resourceId' не найдены!\n" +
                "Используйте debugScreen() для просмотра доступных элементов."
            )
        }

        val matchingElement = elements.find { it.text == text }

        if (matchingElement == null) {
            val availableTexts = elements.map { "\"${it.text}\"" }.joinToString(", ")
            throw IllegalStateException(
                "❌ Элемент с resource-id '$resourceId' и текстом '$text' не найден!\n" +
                "Найдено элементов с id '$resourceId': ${elements.size}\n" +
                "Доступные тексты: $availableTexts"
            )
        }

        Logger.action("Клик по элементу с id '$resourceId' и текстом '$text'")
        matchingElement.click()
        Logger.success("Клик выполнен")
    }

    fun clickByText(
        text: String,
        waitTimeout: Long = 5000
    ) {
        Logger.debug("Ожидание появления элементов с text '$text' (timeout: ${waitTimeout}ms)")

        // Ждем появления элементов
//        val appeared = device.wait(Until.hasObject(By.res(resourceId)), waitTimeout)

//        if (!appeared) {
//            Logger.error("Элементы не появились за ${waitTimeout}ms")
//            throw IllegalStateException(
//                "❌ Элементы с resource-id '$resourceId' не появились за ${waitTimeout}ms!\n" +
//                        "Используйте debugScreen() для просмотра доступных элементов."
//            )
//        }

        val elements = device.findObjects(By.text(text))

        if (elements.isEmpty()) {
            throw IllegalStateException(
                "❌ Элементы с text '$text' не найдены!\n" +
                        "Используйте debugScreen() для просмотра доступных элементов."
            )
        }

        val matchingElement = elements.find { it.text == text }

        if (matchingElement == null) {
            val availableTexts = elements.map { "\"${it.text}\"" }.joinToString(", ")
            throw IllegalStateException(
                "❌ Элемент с  текстом '$text' не найден!\n" +
                        "Доступные тексты: $availableTexts"
            )
        }

        Logger.action("Клик по элементу c текстом '$text'")
        matchingElement.click()
        Logger.success("Клик выполнен")
    }

    /**
     * Ввод текста в поле по resource ID
     */
    fun inputTextByResourceId(
        resourceId: String,
        text: String,
        clear: Boolean = true,
        pressDone: Boolean = false
    ) {
        val element = device.findObject(By.res(resourceId))

        if (element == null) {
            throw IllegalStateException(
                "❌ Поле ввода с resource-id '$resourceId' не найдено!\n" +
                "Используйте debugScreen() для просмотра доступных элементов."
            )
        }

        Logger.input("Ввод текста в поле '$resourceId'")

        // Кликаем на поле чтобы установить фокус
        element.click()
        Thread.sleep(500)

        // Очищаем поле если нужно
        if (clear) {
            element.clear()
        }

        // Вводим текст
        element.text = text
        Logger.success("Текст введен: '$text'")

        // Нажимаем Done на клавиатуре если нужно
        if (pressDone) {
            Thread.sleep(300)
            device.pressEnter()
            Logger.success("Нажата кнопка Done")
        }
    }

    /**
     * Проверка существования элемента по resource ID
     */
    fun elementExists(resourceId: String): Boolean {
        return device.hasObject(By.res(resourceId))
    }

    /**
     * Ожидание появления элемента
     * @param throwOnTimeout - бросить исключение если элемент не появился
     */
    fun waitForElement(
        resourceId: String,
        timeout: Long = 5000,
        throwOnTimeout: Boolean = false
    ): Boolean {
        Logger.debug("Ожидание элемента '$resourceId' (timeout: ${timeout}ms)")
        val appeared = device.wait(Until.hasObject(By.res(resourceId)), timeout)

        if (!appeared && throwOnTimeout) {
            Logger.error("Элемент '$resourceId' не появился за ${timeout}ms")
            throw IllegalStateException(
                "❌ Элемент '$resourceId' не появился за ${timeout}ms!\n" +
                "Используйте debugScreen() для просмотра доступных элементов."
            )
        }

        if (appeared) {
            Logger.success("Элемент '$resourceId' появился")
        }

        return appeared
    }

    /**
     * Безопасная проверка элемента с подробной диагностикой
     */
    fun findElementsSafe(resourceId: String): List<ElementInfo> {
        val elements = device.findObjects(By.res(resourceId))
        return elements.map { element ->
            ElementInfo(
                resourceId = element.resourceName,
                text = element.text,
                description = element.contentDescription,
                isClickable = element.isClickable,
                isEnabled = element.isEnabled
            )
        }
    }

    data class ElementInfo(
        val resourceId: String,
        val text: String,
        val description: String,
        val isClickable: Boolean,
        val isEnabled: Boolean
    )

    /**
     * Пауза (для удобства)
     */
    fun pause(millis: Long) {
        Thread.sleep(millis)
    }

    /**
     * Отладка экрана - показывает все доступные элементы
     */
    fun debugScreen(targetPackage: String) {
        println("\n${"=".repeat(70)}")
        println("🔍 АНАЛИЗ ЭКРАНА")
        println("=".repeat(70))

        // 1. Проверяем что приложение открыто
        val isRunning = device.hasObject(By.pkg(targetPackage))
        println("\nПриложение запущено: ${if (isRunning) "✅ ДА" else "❌ НЕТ"}")

        if (!isRunning) {
            println("\n⚠️  Откройте приложение вручную!")
            return
        }

        // 2. Все кликабельные элементы
        println("\n🖱️  Все кликабельные элементы:")
        val clickables = device.findObjects(By.clickable(true))
        println("  Всего найдено: ${clickables.size}")
        clickables.take(15).forEachIndexed { i, el ->
            val desc = if (el.contentDescription.isNotEmpty()) {
                el.contentDescription.take(50)
            } else {
                "(нет описания)"
            }
            val text = if (el.text.isNotEmpty()) " text='${el.text.take(30)}'" else ""
            val resId = if (el.resourceName.isNotEmpty()) " id='${el.resourceName}'" else ""
            println("    [$i] desc='$desc'$text$resId")
        }

        // 3. Все поля ввода
        println("\n⌨️  Все поля ввода:")
        val editTexts = device.findObjects(By.clazz("android.widget.EditText"))
        println("  Найдено: ${editTexts.size}")
        editTexts.forEachIndexed { i, et ->
            val resId = if (et.resourceName.isNotEmpty()) " id='${et.resourceName}'" else ""
            println("    [$i] desc='${et.contentDescription}' text='${et.text}'$resId")
        }

        println("\n${"=".repeat(70)}\n")
    }
}

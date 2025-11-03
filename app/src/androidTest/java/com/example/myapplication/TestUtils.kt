package com.example.myapplication

import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import org.junit.Test

class TestManager(
    val device: UiDevice
) {

    fun clickElementByContentDescription(testTag: String, index: Int = 0) {
        val elements = device.findObjects(By.desc(testTag))

        if (elements.isEmpty()) {
            throw IllegalStateException(
                "❌ Элементы с тегом '$testTag' не найдены!\n" +
                        "Запустите debugScreen() чтобы увидеть доступные элементы."
            )
        }

        if (elements.size <= index) {
            throw IllegalStateException(
                "❌ Недостаточно элементов '$testTag'\n" +
                        "Найдено: ${elements.size}, требуется индекс: $index"
            )
        }

        println("    🖱️  Клик по элементу [индекс $index из ${elements.size}]")
        elements[index].click()
        println("    ✅ Клик выполнен")
    }

    fun clickElementByText(testTag: String, index: Int = 0) {
        val elements = device.findObjects(By.text(testTag))

        if (elements.isEmpty()) {
            throw IllegalStateException(
                "❌ Элементы с тегом '$testTag' не найдены!\n" +
                        "Запустите debugScreen() чтобы увидеть доступные элементы."
            )
        }

        if (elements.size <= index) {
            throw IllegalStateException(
                "❌ Недостаточно элементов '$testTag'\n" +
                        "Найдено: ${elements.size}, требуется индекс: $index"
            )
        }

        println("    🖱️  Клик по элементу [индекс $index из ${elements.size}]")
        elements[index].click()
        println("    ✅ Клик выполнен")
    }

    fun clickElementByResourceId(resourceId: String, index: Int = 0) {
        val elements = device.findObjects(By.res(resourceId))

        if (elements.isEmpty()) {
            throw IllegalStateException(
                "❌ Элементы с resource-id '$resourceId' не найдены!\n" +
                        "Запустите debugScreen() чтобы увидеть доступные элементы."
            )
        }

        if (elements.size <= index) {
            throw IllegalStateException(
                "❌ Недостаточно элементов '$resourceId'\n" +
                        "Найдено: ${elements.size}, требуется индекс: $index"
            )
        }

        println("    🖱️  Клик по элементу с id '$resourceId' [индекс $index из ${elements.size}]")
        elements[index].click()
        println("    ✅ Клик выполнен")
    }

    fun inputText(text: String, clear: Boolean = false) {
        // Очищаем поле
        if (clear) {
            device.pressKeyCode(android.view.KeyEvent.KEYCODE_MOVE_END)
            repeat(50) { device.pressDelete() }
        }

        // Вводим текст
        device.findObject(By.focused(true))?.text = text

    }

    fun inputTextByResourceId(resourceId: String, text: String, clear: Boolean = true, pressDone: Boolean = false) {
        val element = device.findObject(By.res(resourceId))

        if (element == null) {
            throw IllegalStateException(
                "❌ Поле ввода с resource-id '$resourceId' не найдено!\n" +
                        "Запустите debugScreen() чтобы увидеть доступные элементы."
            )
        }

        println("    ⌨️  Ввод текста в поле '$resourceId'")

        // Кликаем на поле чтобы установить фокус
        element.click()
        Thread.sleep(500)

        // Очищаем поле если нужно
        if (clear) {
            element.clear()
        }

        // Вводим текст
        element.text = text
        println("    ✅ Текст введен: '$text'")

        // Нажимаем Done на клавиатуре если нужно
        if (pressDone) {
            Thread.sleep(300)
            device.pressEnter()
            println("    ✅ Нажата кнопка Done")
        }
    }

    fun clickElementByResourceIdAndText(resourceId: String, text: String) {
        val elements = device.findObjects(By.res(resourceId))

        if (elements.isEmpty()) {
            throw IllegalStateException(
                "❌ Элементы с resource-id '$resourceId' не найдены!\n" +
                        "Запустите debugScreen() чтобы увидеть доступные элементы."
            )
        }

        // Ищем элемент с нужным текстом
        val matchingElement = elements.find { it.text == text }

        if (matchingElement == null) {
            val availableTexts = elements.map { "\"${it.text}\"" }.joinToString(", ")
            throw IllegalStateException(
                "❌ Элемент с resource-id '$resourceId' и текстом '$text' не найден!\n" +
                        "Найдено элементов с id '$resourceId': ${elements.size}\n" +
                        "Доступные тексты: $availableTexts"
            )
        }

        println("    🖱️  Клик по элементу с id '$resourceId' и текстом '$text'")
        matchingElement.click()
        println("    ✅ Клик выполнен")
    }

    fun debugScreen(targetPackage: String) {
        println("\n" + "=".repeat(70))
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

        // 4. Ищем элементы Compose
        println("\n🎨 Элементы Compose (по частичному совпадению):")
        val composeElements = device.findObjects(By.descContains("widget"))
        println("  Найдено элементов с 'widget': ${composeElements.size}")
        composeElements.take(10).forEachIndexed { i, el ->
            println("    [$i] ${el.contentDescription}")
        }

        println("\n" + "=".repeat(70) + "\n")
    }

}
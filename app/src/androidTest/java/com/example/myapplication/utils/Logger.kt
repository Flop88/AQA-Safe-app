package com.example.myapplication.utils

/**
 * Утилита для логирования с форматированием
 */
object Logger {

    private const val SEPARATOR = "="

    fun testStart(testName: String) {
        println("\n${SEPARATOR.repeat(60)}")
        println("🚀 НАЧАЛО ТЕСТА: $testName")
        println(SEPARATOR.repeat(60))
    }

    fun testEnd() {
        println("\n✅ ТЕСТ ЗАВЕРШЕН УСПЕШНО!")
        println("${SEPARATOR.repeat(60)}\n")
    }

    fun step(stepNumber: Int, description: String) {
        println("\n${getStepEmoji(stepNumber)} $description...")
    }

    fun info(message: String) {
        println("    ℹ️  $message")
    }

    fun success(message: String) {
        println("    ✅ $message")
    }

    fun action(message: String) {
        println("    🖱️  $message")
    }

    fun input(message: String) {
        println("    ⌨️  $message")
    }

    fun error(message: String) {
        println("    ❌ $message")
    }

    fun debug(message: String) {
        println("    🔍 $message")
    }

    private fun getStepEmoji(step: Int): String {
        return when (step) {
            1 -> "1️⃣"
            2 -> "2️⃣"
            3 -> "3️⃣"
            4 -> "4️⃣"
            5 -> "5️⃣"
            6 -> "6️⃣"
            7 -> "7️⃣"
            8 -> "8️⃣"
            9 -> "9️⃣"
            else -> "🔟"
        }
    }
}
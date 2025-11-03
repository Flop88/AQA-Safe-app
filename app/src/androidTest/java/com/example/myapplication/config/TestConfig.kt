package com.example.myapplication.config

/**
 * Централизованная конфигурация для всех тестов
 *
 * Здесь хранятся:
 * - Package names приложений
 * - Timeouts для различных операций
 * - Resource IDs элементов UI
 * - Тестовые данные
 */
object TestConfig {

    // Package names
    const val SAVEFROM_PACKAGE = "com.example.savefromNew"

    // Timeouts (в миллисекундах)
    const val TIMEOUT_SHORT = 1000L
    const val TIMEOUT_MEDIUM = 3000L
    const val TIMEOUT_LONG = 5000L
    const val TIMEOUT_EXTRA_LONG = 7000L
    const val TIMEOUT_NETWORK = 10000L // Для загрузки данных из сети

    // Resource IDs для Savefrom приложения
    object SavefromIds {
        const val BTN_NEXT = "com.example.savefromNew:id/btn_next"
        const val BTN_OK = "android:id/button1"
        const val ET_URL = "com.example.savefromNew:id/et_url"
        const val BTN_SEARCH = "com.example.savefromNew:id/button"
        const val TV_LABEL = "com.example.savefromNew:id/tv_label"
        const val BTN_DOWNLOAD = "com.example.savefromNew:id/btn_download"
        const val IV_BACK = "com.example.savefromNew:id/iv_back"
        const val IV_REFRESH = "com.example.savefromNew:id/iv_refresh"
    }

    // Тестовые данные
    object TestData {
        const val TEST_VIDEO_URL = "https://www.youtube.com/watch?v=dQw4w9WgXcQ"
        const val VIDEO_QUALITY_720P = "(720p)"
        const val VIDEO_QUALITY_480P = "(480p)"
    }
}
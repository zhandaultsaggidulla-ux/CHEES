package com.chees.chess

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    private val green = Color.rgb(43, 190, 111)
    private val dark = Color.rgb(13, 20, 17)
    private val panel = Color.rgb(25, 36, 30)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showHome()
    }

    private fun showHome() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(dark)
            setPadding(20, 28, 20, 16)
        }

        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val logo = TextView(this).apply {
            text = "♚ CHEES"
            textSize = 34f
            setTextColor(green)
            typeface = Typeface.DEFAULT_BOLD
        }
        content.addView(logo)

        content.addView(label("ONLINE CHESS PLATFORM", 12f, green))
        content.addView(space(24))

        content.addView(label("Добро пожаловать!", 25f, Color.WHITE, true))
        content.addView(label("Играй. Тренируйся. Побеждай.", 14f, 0xFF9EAAA2.toInt()))
        content.addView(space(22))

        addCard(content, "♟  Играть в шахматы",
            "Игроки со всего мира") {
            showMessage("Онлайн-матчи будут подключены к серверу CHEES.")
        }

        addCard(content, "🤖  ИИ-соперники",
            "4000 шахматных профилей и уровней") {
            showMessage("Здесь появится выбор ИИ-соперника.")
        }

        addCard(content, "🎓  Тренеры",
            "Обучение от новичка до мастера") {
            showMessage("Здесь появится школа шахмат.")
        }

        addCard(content, "👤  Мой профиль",
            "ЭЛО, подписчики, публикации и достижения") {
            showMessage("Профили будут подключены к аккаунтам.")
        }

        addCard(content, "🪙  Магазин монет",
            "Скины, доски и уровни профиля") {
            showMessage("Магазин CHEES.")
        }

        addCard(content, "🏆  Турниры",
            "Соревнования и рейтинги") {
            showMessage("Турниры скоро появятся.")
        }

        addCard(content, "⚙  Настройки",
            "Аккаунт и параметры игры") {
            showMessage("Настройки CHEES.")
        }

        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val footer = TextView(this).apply {
            text = "CHEES  •  VERSION 1.0.0"
            gravity = Gravity.CENTER
            textSize = 11f
            setTextColor(0xFF819187.toInt())
            setPadding(0, 16, 0, 8)
        }
        root.addView(footer)
        setContentView(root)
    }

    private fun label(
        value: String,
        size: Float,
        color: Int,
        bold: Boolean = false
    ): TextView = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)
        if (bold) typeface = Typeface.DEFAULT_BOLD
        setPadding(0, 5, 0, 5)
    }

    private fun space(height: Int) = TextView(this).apply {
        this.height = height
    }

    private fun addCard(
        parent: LinearLayout,
        title: String,
        subtitle: String,
        action: () -> Unit
    ) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(17, 15, 17, 15)
            setBackgroundColor(panel)
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
        }

        card.addView(label(title, 18f, Color.WHITE, true))
        card.addView(label(subtitle, 13f, 0xFF9EAAA2.toInt()))

        val params = LinearLayout.LayoutParams(-1, -2)
        params.bottomMargin = 12
        parent.addView(card, params)
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}

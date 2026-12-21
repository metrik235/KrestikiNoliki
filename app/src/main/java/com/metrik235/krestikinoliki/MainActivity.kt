package com.metrik235.krestikinoliki

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val cells = MutableList(9) { "" }
    private val buttons = mutableListOf<Button>()
    private var current = "X"
    private var gameOver = false
    private var vsComputer = true
    private var scoreX = 0
    private var scoreO = 0
    private var draws = 0
    private var playerName = "Игрок"
    private lateinit var status: TextView
    private lateinit var score: TextView
    private lateinit var aiButton: Button
    private lateinit var twoButton: Button
    private val prefs by lazy { getSharedPreferences("tic_tac_toe", MODE_PRIVATE) }
    private val bg = Color.rgb(13, 20, 36)
    private val panel = Color.rgb(25, 37, 59)
    private val blue = Color.rgb(55, 135, 235)
    private val wins = listOf(
        listOf(0,1,2), listOf(3,4,5), listOf(6,7,8),
        listOf(0,3,6), listOf(1,4,7), listOf(2,5,8),
        listOf(0,4,8), listOf(2,4,6)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        playerName = prefs.getString("player_name", "") ?: ""
        if (playerName.isBlank()) showLogin() else showHome()
    }

    private fun root(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER
        setPadding(22, 28, 22, 24)
        setBackgroundColor(bg)
    }

    private fun heading(text: String, size: Float = 27f) = TextView(this).apply {
        this.text = text; textSize = size; setTextColor(Color.WHITE)
        typeface = Typeface.DEFAULT_BOLD; gravity = Gravity.CENTER
        setPadding(0, 8, 0, 10)
    }

    private fun label(text: String, size: Float = 16f) = TextView(this).apply {
        this.text = text; textSize = size; setTextColor(Color.rgb(185, 202, 225))
        gravity = Gravity.CENTER; setPadding(8, 8, 8, 8)
    }

    private fun actionButton(text: String, action: () -> Unit) = Button(this).apply {
        this.text = text; textSize = 16f; isAllCaps = false
        setTextColor(Color.WHITE); setBackgroundColor(blue)
        setOnClickListener { action() }
    }

    private fun showLogin() {
        val page = root()
        page.addView(heading("⭕ КРЕСТИКИ-НОЛИКИ", 26f), matchWrap())
        page.addView(label("Добро пожаловать!\nПридумай имя игрока, чтобы войти.", 17f), matchWrap())
        val name = EditText(this).apply {
            hint = "Твоё имя"; textSize = 18f; setSingleLine(true)
            setTextColor(Color.WHITE); setHintTextColor(Color.LTGRAY)
            setPadding(18, 14, 18, 14); setBackgroundColor(panel)
        }
        page.addView(name, LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 22, 0, 12) })
        page.addView(actionButton("ВОЙТИ") {
            val entered = name.text.toString().trim()
            if (entered.isBlank()) {
                Toast.makeText(this, "Введи имя игрока", Toast.LENGTH_SHORT).show()
            } else {
                playerName = entered.take(20)
                prefs.edit().putString("player_name", playerName).apply()
                showHome()
            }
        }, LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 8, 0, 8) })
        page.addView(label("Профиль хранится только на этом устройстве. Пароль и регистрация не нужны.", 12f), matchWrap())
        setContentView(page)
    }

    private fun showHome() {
        val page = root()
        page.addView(heading("⭕ КРЕСТИКИ-НОЛИКИ", 27f), matchWrap())
        page.addView(label("Привет, $playerName! 👋", 20f), matchWrap())
        page.addView(label("Готов сыграть?", 17f), matchWrap())
        page.addView(actionButton("▶  НАЧАТЬ ИГРУ") {
            vsComputer = true
            resetData()
            showGame()
        }, LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 28, 0, 10) })
        page.addView(actionButton("👥  ИГРА НА ДВОИХ") {
            vsComputer = false
            resetData()
            showGame()
        }, LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 8, 0, 10) })
        page.addView(actionButton("СМЕНИТЬ ИМЯ") {
            prefs.edit().remove("player_name").apply()
            showLogin()
        }, LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 24, 0, 8) })
        page.addView(label("Версия 1.0", 12f), matchWrap())
        setContentView(page)
    }

    private fun showGame() {
        buttons.clear()
        val page = root()
        page.addView(heading("ИГРА", 25f), matchWrap())
        page.addView(label(if (vsComputer) "Игрок: $playerName  •  Соперник: ИИ" else "Игроки: $playerName и второй игрок", 14f), matchWrap())

        val modes = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        aiButton = actionButton("🤖 Против ИИ") { setMode(true) }
        twoButton = actionButton("👥 На двоих") { setMode(false) }
        modes.addView(aiButton, LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(3,8,3,3) })
        modes.addView(twoButton, LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(3,8,3,3) })
        page.addView(modes)

        status = label("Твой ход — X", 19f)
        page.addView(status, matchWrap())
        score = label("", 15f)
        page.addView(score, matchWrap())

        val board = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        for (r in 0..2) {
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            for (c in 0..2) {
                val index = r * 3 + c
                val button = Button(this).apply {
                    text = ""; textSize = 34f; typeface = Typeface.DEFAULT_BOLD
                    setTextColor(Color.WHITE); setBackgroundColor(Color.rgb(43,58,82))
                    isAllCaps = false; setOnClickListener { makeMove(index) }
                }
                buttons.add(button)
                row.addView(button, LinearLayout.LayoutParams(0, 94, 1f).apply { setMargins(5,5,5,5) })
            }
            board.addView(row)
        }
        page.addView(board)

        page.addView(actionButton("↻  НОВАЯ ПАРТИЯ") { resetBoard() },
            LinearLayout.LayoutParams(-1, -2).apply { setMargins(0,16,0,5) })
        page.addView(actionButton("⌂  ГЛАВНОЕ МЕНЮ") { showHome() },
            LinearLayout.LayoutParams(-1, -2).apply { setMargins(0,5,0,5) })
        updateModeButtons()
        resetBoard()
        setContentView(page)
    }

    private fun setMode(computer: Boolean) {
        if (vsComputer == computer) return
        vsComputer = computer
        scoreX = 0; scoreO = 0; draws = 0
        showGame()
    }

    private fun updateModeButtons() {
        aiButton.setBackgroundColor(if (vsComputer) blue else Color.rgb(55,70,90))
        twoButton.setBackgroundColor(if (!vsComputer) blue else Color.rgb(55,70,90))
    }

    private fun makeMove(index: Int) {
        if (gameOver || cells[index].isNotEmpty()) return
        cells[index] = current
        buttons[index].text = current
        buttons[index].setTextColor(if (current == "X") Color.rgb(80,190,255) else Color.rgb(255,190,90))
        if (finishIfNeeded()) return
        current = if (current == "X") "O" else "X"
        status.text = if (vsComputer && current == "O") "Компьютер думает…" else "Ход игрока $current"
        if (vsComputer && current == "O") {
            buttons.forEach { it.isEnabled = false }
            buttons.firstOrNull { it.text.isEmpty() }?.postDelayed({
                computerMove()
                buttons.forEach { it.isEnabled = !gameOver }
            }, 280)
        }
    }

    private fun computerMove() {
        if (gameOver) return
        var best = Int.MIN_VALUE
        var choice = -1
        for (i in cells.indices) if (cells[i].isEmpty()) {
            cells[i] = "O"; val value = minimax(0, false); cells[i] = ""
            if (value > best) { best = value; choice = i }
        }
        if (choice >= 0) {
            cells[choice] = "O"; buttons[choice].text = "O"
            buttons[choice].setTextColor(Color.rgb(255,190,90))
            if (!finishIfNeeded()) { current = "X"; status.text = "Твой ход — X" }
        }
    }

    private fun minimax(depth: Int, maximize: Boolean): Int {
        val win = wins.firstOrNull { line -> cells[line[0]].isNotEmpty() && line.all { cells[it] == cells[line[0]] } }
        if (win != null) return if (cells[win[0]] == "O") 10-depth else depth-10
        if (cells.all { it.isNotEmpty() }) return 0
        var best = if (maximize) Int.MIN_VALUE else Int.MAX_VALUE
        for (i in cells.indices) if (cells[i].isEmpty()) {
            cells[i] = if (maximize) "O" else "X"
            val value = minimax(depth+1, !maximize)
            cells[i] = ""
            best = if (maximize) maxOf(best,value) else minOf(best,value)
        }
        return best
    }

    private fun finishIfNeeded(): Boolean {
        val line = wins.firstOrNull { it.all { i -> cells[i] == current } }
        if (line != null) {
            gameOver = true
            if (current == "X") scoreX++ else scoreO++
            line.forEach { buttons[it].setBackgroundColor(Color.rgb(35,115,90)) }
            status.text = if (current == "X") "Победил $playerName! 🎉" else if (vsComputer) "Победил компьютер!" else "Победил игрок O!"
            updateScore()
            buttons.forEach { it.isEnabled = false }; return true
        }
        if (cells.all { it.isNotEmpty() }) {
            gameOver = true; draws++; status.text = "Ничья! 🤝"; updateScore()
            buttons.forEach { it.isEnabled = false }; return true
        }
        updateScore(); return false
    }

    private fun resetData() { scoreX = 0; scoreO = 0; draws = 0 }

    private fun resetBoard() {
        cells.indices.forEach {
            cells[it] = ""; buttons[it].text = ""; buttons[it].isEnabled = true
            buttons[it].setBackgroundColor(Color.rgb(43,58,82))
        }
        current = "X"; gameOver = false
        status.text = if (vsComputer) "Твой ход — X" else "Ход игрока X"
        updateScore()
    }

    private fun updateScore() {
        score.text = "$playerName (X): $scoreX     Ничьи: $draws     O: $scoreO"
    }

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        if (playerName.isNotBlank()) showHome() else super.onBackPressed()
    }

    private fun matchWrap() = LinearLayout.LayoutParams(-1, -2)
}

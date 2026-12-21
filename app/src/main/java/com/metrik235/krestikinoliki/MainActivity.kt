package com.metrik235.krestikinoliki

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private val cells = MutableList(9) { "" }
    private val buttons = mutableListOf<Button>()
    private var current = "X"
    private var gameOver = false
    private var vsComputer = true
    private var scoreX = 0
    private var scoreO = 0
    private var draws = 0
    private lateinit var status: TextView
    private lateinit var score: TextView
    private lateinit var aiButton: Button
    private lateinit var twoButton: Button
    private val wins = listOf(
        listOf(0,1,2), listOf(3,4,5), listOf(6,7,8),
        listOf(0,3,6), listOf(1,4,7), listOf(2,5,8),
        listOf(0,4,8), listOf(2,4,6)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
        updateLabels()
    }

    private fun buildScreen() {
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(22, 28, 22, 24)
            setBackgroundColor(Color.rgb(16, 24, 40))
        }
        page.addView(TextView(this).apply {
            text = "КРЕСТИКИ-НОЛИКИ"; textSize = 25f
            setTextColor(Color.WHITE); typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }, matchWrap())

        val modes = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        aiButton = makeButton("🤖 Против ИИ") { setMode(true) }
        twoButton = makeButton("👥 На двоих") { setMode(false) }
        modes.addView(aiButton, LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(3,18,3,3) })
        modes.addView(twoButton, LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(3,18,3,3) })
        page.addView(modes)

        status = TextView(this).apply {
            textSize = 19f; setTextColor(Color.rgb(220,230,245))
            gravity = Gravity.CENTER; setPadding(0,20,0,10)
        }
        page.addView(status, matchWrap())
        score = TextView(this).apply {
            textSize = 16f; setTextColor(Color.rgb(160,190,225))
            gravity = Gravity.CENTER; setPadding(0,0,0,18)
        }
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
                row.addView(button, LinearLayout.LayoutParams(0,100,1f).apply { setMargins(5,5,5,5) })
            }
            board.addView(row)
        }
        page.addView(board)

        val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        actions.addView(makeButton("Новая игра") { resetBoard() },
            LinearLayout.LayoutParams(0,-2,1f).apply { setMargins(3,20,3,3) })
        actions.addView(makeButton("Сброс счёта") {
            scoreX = 0; scoreO = 0; draws = 0; resetBoard()
        }, LinearLayout.LayoutParams(0,-2,1f).apply { setMargins(3,20,3,3) })
        page.addView(actions)
        setContentView(page)
        updateModeButtons()
    }

    private fun makeButton(label: String, action: () -> Unit) =
        Button(this).apply { text = label; textSize = 14f; isAllCaps = false; setOnClickListener { action() } }

    private fun setMode(computer: Boolean) {
        vsComputer = computer; updateModeButtons(); resetBoard()
    }
    private fun updateModeButtons() {
        aiButton.setBackgroundColor(if (vsComputer) Color.rgb(35,105,175) else Color.rgb(55,70,90))
        twoButton.setBackgroundColor(if (!vsComputer) Color.rgb(35,105,175) else Color.rgb(55,70,90))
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
            status.text = "Победили $current! 🎉"; updateScore()
            buttons.forEach { it.isEnabled = false }; return true
        }
        if (cells.all { it.isNotEmpty() }) {
            gameOver = true; draws++; status.text = "Ничья! 🤝"; updateScore()
            buttons.forEach { it.isEnabled = false }; return true
        }
        updateScore(); return false
    }

    private fun resetBoard() {
        cells.indices.forEach {
            cells[it] = ""; buttons[it].text = ""; buttons[it].isEnabled = true
            buttons[it].setBackgroundColor(Color.rgb(43,58,82))
        }
        current = "X"; gameOver = false
        status.text = if (vsComputer) "Твой ход — X" else "Ход игрока X"
        updateScore()
    }
    private fun updateLabels() {
        status.text = if (vsComputer) "Твой ход — X" else "Ход игрока X"; updateScore()
    }
    private fun updateScore() { score.text = "X: $scoreX     Ничьи: $draws     O: $scoreO" }
    private fun matchWrap() = LinearLayout.LayoutParams(-1,-2)
}

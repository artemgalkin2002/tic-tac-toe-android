
package com.example.tictactoe

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {

    private var board = MutableList(9) { ' ' }
    private var playerSymbol = 'X'
    private var computerSymbol = 'O'
    private var gameOver = false

    private var playerScore = 0
    private var computerScore = 0

    private lateinit var root: LinearLayout
    private lateinit var scorePlayer: TextView
    private lateinit var scoreComputer: TextView
    private lateinit var status: TextView
    private lateinit var choiceLayout: LinearLayout
    private lateinit var boardLayout: LinearLayout
    private lateinit var newGameButton: Button

    private val cells = mutableListOf<TextView>()

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("scores", MODE_PRIVATE)
        playerScore = prefs.getInt("player", 0)
        computerScore = prefs.getInt("computer", 0)

        createInterface()
        showScores()
    }

    private fun gradient(): GradientDrawable {
        return GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(
                Color.rgb(35, 45, 145),
                Color.rgb(105, 55, 175),
                Color.rgb(55, 75, 190)
            )
        )
    }

    private fun rounded(color: Int, radius: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun createInterface() {

        val scroll = ScrollView(this).apply {
            fillViewport = true
            setBackgroundColor(Color.rgb(45, 55, 160))
        }

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(18), dp(20), dp(18), dp(25))
            background = gradient()
        }

        scroll.addView(
            root,
            ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT,
                ScrollView.LayoutParams.WRAP_CONTENT
            )
        )

        // ЗАГОЛОВОК

        val title = TextView(this).apply {
            text = "КРЕСТИКИ-НОЛИКИ"
            textSize = 25f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        root.addView(
            title,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(55)
            )
        )

        // СЧЁТ

        val scoreRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        scorePlayer = createScoreCard("ИГРОК")
        scoreComputer = createScoreCard("КОМПЬЮТЕР")

        scoreRow.addView(
            scorePlayer.parent as View,
            LinearLayout.LayoutParams(0, dp(85), 1f).apply {
                setMargins(dp(5), dp(5), dp(5), dp(5))
            }
        )

        scoreRow.addView(
            scoreComputer.parent as View,
            LinearLayout.LayoutParams(0, dp(85), 1f).apply {
                setMargins(dp(5), dp(5), dp(5), dp(5))
            }
        )

        root.addView(
            scoreRow,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(100)
            )
        )

        // СООБЩЕНИЕ

        status = TextView(this).apply {
            text = "Выбери, за кого будешь играть"
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(15))
        }

        root.addView(
            status,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        // ВЫБОР СИМВОЛА

        choiceLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        val xButton = createButton(
            "КРЕСТИКИ  X",
            Color.WHITE,
            Color.rgb(65, 55, 160)
        )

        val oButton = createButton(
            "НОЛИКИ  O",
            Color.WHITE,
            Color.rgb(65, 55, 160)
        )

        xButton.setOnClickListener { startGame('X') }
        oButton.setOnClickListener { startGame('O') }

        choiceLayout.addView(
            xButton,
            LinearLayout.LayoutParams(0, dp(60), 1f).apply {
                setMargins(dp(4), dp(5), dp(4), dp(5))
            }
        )

        choiceLayout.addView(
            oButton,
            LinearLayout.LayoutParams(0, dp(60), 1f).apply {
                setMargins(dp(4), dp(5), dp(4), dp(5))
            }
        )

        root.addView(
            choiceLayout,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(75)
            )
        )

        // ИГРОВОЕ ПОЛЕ

        val screenWidth = (
            resources.displayMetrics.widthPixels /
                resources.displayMetrics.density
            ).toInt()

        val boardSize = (screenWidth - 48).coerceIn(220, 330)
        val cellSize = (boardSize - 12) / 3

        boardLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            visibility = View.GONE
            setPadding(dp(6), dp(6), dp(6), dp(6))
            background = rounded(Color.WHITE, 18)
        }

        for (row in 0..2) {

            val rowLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }

            for (col in 0..2) {

                val index = row * 3 + col

                val cell = TextView(this).apply {
                    text = ""
                    textSize = 48f
                    typeface = Typeface.DEFAULT_BOLD
                    gravity = Gravity.CENTER
                    includeFontPadding = false

                    setTextColor(Color.rgb(45, 75, 220))
                    background = rounded(
                        Color.rgb(235, 235, 255),
                        12
                    )

                    isClickable = true
                    isFocusable = true

                    setOnClickListener {
                        playerMove(index)
                    }
                }

                val params = LinearLayout.LayoutParams(
                    0,
                    dp(cellSize - 8),
                    1f
                )

                params.setMargins(
                    dp(4), dp(4), dp(4), dp(4)
                )

                rowLayout.addView(cell, params)
                cells.add(cell)
            }

            boardLayout.addView(
                rowLayout,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    dp(cellSize)
                )
            )
        }

        root.addView(
            boardLayout,
            LinearLayout.LayoutParams(
                dp(boardSize),
                dp(boardSize)
            ).apply {
                setMargins(0, dp(8), 0, dp(10))
            }
        )

        // НОВАЯ ИГРА

        newGameButton = createButton(
            "НОВАЯ ИГРА",
            Color.WHITE,
            Color.rgb(75, 55, 175)
        )

        newGameButton.visibility = View.GONE

        newGameButton.setOnClickListener {
            startGame(playerSymbol)
        }

        root.addView(
            newGameButton,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(58)
            ).apply {
                setMargins(0, dp(12), 0, 0)
            }
        )

        setContentView(scroll)
    }

    // КАРТОЧКА СЧЁТА

    private fun createScoreCard(label: String): TextView {

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = rounded(
                Color.rgb(85, 75, 180),
                14
            )
        }

        val labelView = TextView(this).apply {
            text = label
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        val numberView = TextView(this).apply {
            text = "0"
            textSize = 32f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        card.addView(labelView)
        card.addView(numberView)

        numberView.tag = card

        return numberView
    }

    // КНОПКИ

    private fun createButton(
        label: String,
        textColor: Int,
        backgroundColor: Int
    ): Button {

        return Button(this).apply {
            text = label
            textSize = 16f
            isAllCaps = false
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(textColor)
            minHeight = 0
            minWidth = 0
            background = rounded(backgroundColor, 16)
        }
    }

    // ОБНОВЛЕНИЕ СЧЁТА

    private fun showScores() {
        scorePlayer.text = playerScore.toString()
        scoreComputer.text = computerScore.toString()
    }

    // НАЧАЛО ИГРЫ

    private fun startGame(symbol: Char) {

        playerSymbol = symbol
        computerSymbol = if (symbol == 'X') 'O' else 'X'

        board = MutableList(9) { ' ' }
        gameOver = false

        choiceLayout.visibility = View.GONE
        boardLayout.visibility = View.VISIBLE
        newGameButton.visibility = View.GONE

        status.text = "Ты играешь за $playerSymbol"

        updateBoard()

        if (computerSymbol == 'X') {
            computerMove()
        }
    }

    // ОТОБРАЖЕНИЕ КРЕСТИКОВ И НОЛИКОВ

    private fun updateBoard() {

        for (i in 0..8) {

            val value = board[i]

            cells[i].text =
                if (value == ' ') "" else value.toString()

            cells[i].isEnabled = !gameOver && value == ' '

            cells[i].setTextColor(
                if (value == 'X') {
                    Color.rgb(35, 75, 225)
                } else {
                    Color.rgb(180, 45, 190)
                }
            )
        }
    }

    // ХОД ИГРОКА

    private fun playerMove(index: Int) {

        if (gameOver || board[index] != ' ') return

        board[index] = playerSymbol

        updateBoard()

        if (checkResult()) return

        computerMove()
    }

    // ХОД КОМПЬЮТЕРА

    private fun computerMove() {

        if (gameOver) return

        var bestMove = -1
        var bestScore = Int.MIN_VALUE

        for (i in 0..8) {

            if (board[i] == ' ') {

                board[i] = computerSymbol

                val score = minimax(false, 0)

                board[i] = ' '

                if (score > bestScore) {
                    bestScore = score
                    bestMove = i
                }
            }
        }

        if (bestMove != -1) {
            board[bestMove] = computerSymbol
        }

        updateBoard()
        checkResult()
    }

    // ЛОГИКА КОМПЬЮТЕРА

    private fun minimax(
        isComputerTurn: Boolean,
        depth: Int
    ): Int {

        val winner = getWinner()

        if (winner == computerSymbol) return 10 - depth
        if (winner == playerSymbol) return depth - 10
        if (board.none { it == ' ' }) return 0

        if (isComputerTurn) {

            var best = Int.MIN_VALUE

            for (i in 0..8) {

                if (board[i] == ' ') {

                    board[i] = computerSymbol

                    best = maxOf(
                        best,
                        minimax(false, depth + 1)
                    )

                    board[i] = ' '
                }
            }

            return best

        } else {

            var best = Int.MAX_VALUE

            for (i in 0..8) {

                if (board[i] == ' ') {

                    board[i] = playerSymbol

                    best = minOf(
                        best,
                        minimax(true, depth + 1)
                    )

                    board[i] = ' '
                }
            }

            return best
        }
    }

    // ПРОВЕРКА ПОБЕДИТЕЛЯ

    private fun getWinner(): Char {

        val lines = arrayOf(
            intArrayOf(0, 1, 2),
            intArrayOf(3, 4, 5),
            intArrayOf(6, 7, 8),
            intArrayOf(0, 3, 6),
            intArrayOf(1, 4, 7),
            intArrayOf(2, 5, 8),
            intArrayOf(0, 4, 8),
            intArrayOf(2, 4, 6)
        )

        for (line in lines) {

            val a = board[line[0]]

            if (
                a != ' ' &&
                a == board[line[1]] &&
                a == board[line[2]]
            ) {
                return a
            }
        }

        return ' '
    }

    // ПРОВЕРКА РЕЗУЛЬТАТА

    private fun checkResult(): Boolean {

        val winner = getWinner()

        if (winner == playerSymbol) {

            playerScore++
            finishGame("Ты победил! 🎉")
            return true
        }

        if (winner == computerSymbol) {

            computerScore++
            finishGame("Компьютер победил!")
            return true
        }

        if (board.none { it == ' ' }) {

            finishGame("Ничья!")
            return true
        }

        return false
    }

    // ЗАВЕРШЕНИЕ ИГРЫ

    private fun finishGame(message: String) {

        gameOver = true
        status.text = message

        getSharedPreferences("scores", MODE_PRIVATE)
            .edit()
            .putInt("player", playerScore)
            .putInt("computer", computerScore)
            .apply()

        showScores()
        updateBoard()

        newGameButton.visibility = View.VISIBLE
    }
}

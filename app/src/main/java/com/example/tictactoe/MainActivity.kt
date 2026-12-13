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
    private val cells = mutableListOf<Button>()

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

    private fun createInterface() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(20, 20, 20, 20)
            background = gradient()
        }

        val title = TextView(this).apply {
            text = "КРЕСТИКИ-НОЛИКИ"
            textSize = 25f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        root.addView(title)

        val scoreRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, 25, 0, 15)
        }

        scorePlayer = scoreText("ИГРОК\n0")
        scoreComputer = scoreText("КОМПЬЮТЕР\n0")

        scoreRow.addView(scorePlayer, LinearLayout.LayoutParams(0, 75, 1f))
        scoreRow.addView(scoreComputer, LinearLayout.LayoutParams(0, 75, 1f))
        root.addView(scoreRow)

        status = TextView(this).apply {
            text = "Выбери, за кого будешь играть"
            textSize = 18f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 15, 0, 20)
        }
        root.addView(status)

        choiceLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        val xButton = createButton("КРЕСТИКИ  X", Color.WHITE, Color.rgb(65, 55, 160))
        val oButton = createButton("НОЛИКИ  O", Color.WHITE, Color.rgb(65, 55, 160))

        xButton.setOnClickListener { startGame('X') }
        oButton.setOnClickListener { startGame('O') }

        choiceLayout.addView(xButton, LinearLayout.LayoutParams(0, 65, 1f).apply {
            setMargins(5, 5, 5, 5)
        })
        choiceLayout.addView(oButton, LinearLayout.LayoutParams(0, 65, 1f).apply {
            setMargins(5, 5, 5, 5)
        })

        root.addView(choiceLayout)

        boardLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            visibility = View.GONE
            setPadding(0, 10, 0, 10)
            background = rounded(Color.WHITE, 18)
        }

        for (row in 0..2) {
            val rowLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }

            for (col in 0..2) {
                val index = row * 3 + col

                val cell = Button(this).apply {
                    text = ""
                    textSize = 38f
                    typeface = Typeface.DEFAULT_BOLD
                    isAllCaps = false
                    setTextColor(Color.rgb(65, 55, 160))
                    background = rounded(Color.rgb(245, 245, 255), 10)
                    setOnClickListener { playerMove(index) }
                }

                val params = LinearLayout.LayoutParams(0, 88, 1f)
                params.setMargins(4, 4, 4, 4)
                rowLayout.addView(cell, params)
                cells.add(cell)
            }

            val rowParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 96
            )
            rowParams.setMargins(5, 0, 5, 0)
            boardLayout.addView(rowLayout, rowParams)
        }

        root.addView(
            boardLayout,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                300
            ).apply {
                setMargins(0, 5, 0, 10)
            }
        )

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
                LinearLayout.LayoutParams.MATCH_PARENT, 60
            ).apply {
                setMargins(0, 15, 0, 0)
            }
        )

        setContentView(root)
    }

    private fun scoreText(value: String): TextView {
        return TextView(this).apply {
            text = value
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
    }

    private fun rounded(color: Int, radius: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius.toFloat()
        }
    }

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
            background = rounded(backgroundColor, 16)
        }
    }

    private fun showScores() {
        scorePlayer.text = "ИГРОК\n$playerScore"
        scoreComputer.text = "КОМПЬЮТЕР\n$computerScore"
    }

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

    private fun updateBoard() {
        for (i in 0..8) {
            val value = board[i]
            cells[i].text = if (value == ' ') "" else value.toString()
            cells[i].isEnabled = !gameOver && value == ' '

            cells[i].setTextColor(
                if (value == 'X') Color.rgb(65, 75, 210)
                else Color.rgb(160, 65, 180)
            )
        }
    }

    private fun playerMove(index: Int) {
        if (gameOver || board[index] != ' ') return

        board[index] = playerSymbol
        updateBoard()

        if (checkResult()) return

        computerMove()
    }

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

    private fun minimax(isComputerTurn: Boolean, depth: Int): Int {
        val winner = getWinner()

        if (winner == computerSymbol) return 10 - depth
        if (winner == playerSymbol) return depth - 10
        if (board.none { it == ' ' }) return 0

        if (isComputerTurn) {
            var best = Int.MIN_VALUE
            for (i in 0..8) {
                if (board[i] == ' ') {
                    board[i] = computerSymbol
                    best = maxOf(best, minimax(false, depth + 1))
                    board[i] = ' '
                }
            }
            return best
        } else {
            var best = Int.MAX_VALUE
            for (i in 0..8) {
                if (board[i] == ' ') {
                    board[i] = playerSymbol
                    best = minOf(best, minimax(true, depth + 1))
                    board[i] = ' '
                }
            }
            return best
        }
    }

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
            if (a != ' ' && a == board[line[1]] && a == board[line[2]]) {
                return a
            }
        }

        return ' '
    }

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

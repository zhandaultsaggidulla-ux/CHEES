package com.chees.chess

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.*
import android.view.View

class MainActivity : Activity() {

    private val dark = Color.rgb(13, 20, 17)
    private val green = Color.rgb(43, 190, 111)
    private val lightSquare = Color.rgb(225, 225, 205)
    private val darkSquare = Color.rgb(65, 115, 85)
    private val highlight = Color.rgb(235, 190, 70)

    private var board = Array(8) { CharArray(8) }
    private var whiteTurn = true
    private var selected: Pair<Int, Int>? = null
    private var legal = listOf<Move>()
    private var whiteKingSide = true
    private var whiteQueenSide = true
    private var blackKingSide = true
    private var blackQueenSide = true
    private var enPassant: Pair<Int, Int>? = null
    private var gameOver = false
    private var vsComputer = false
    private var pinkParty = false
    private var mammothPoints = 0

    private lateinit var status: TextView
    private lateinit var boardView: GridLayout
    private lateinit var squares: Array<Array<Button>>

    private val handler = Handler(Looper.getMainLooper())

    private data class Move(
        val fr: Int,
        val fc: Int,
        val tr: Int,
        val tc: Int,
        val promotion: Char = 'Q',
        val enPassant: Boolean = false,
        val castle: Int = 0
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showHome()
    }

    private fun showHome() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 30, 24, 30)
            setBackgroundColor(dark)
        }

        val logo = TextView(this).apply {
            text = "♚ CHEES"
            textSize = 38f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(green)
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "НАСТОЯЩИЕ ШАХМАТЫ"
            textSize = 14f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }

        root.addView(logo)
        root.addView(subtitle)
        root.addView(space(45))

        addHomeButton(root, "♟  ИГРА НА ДВОИХ") {
            startGame(false)
        }

        addHomeButton(root, "🤖  ИГРАТЬ ПРОТИВ КОМПЬЮТЕРА") {
            startGame(true)
        }

        addHomeButton(root, "РОЗОВАЯ ПАРТИЯ") {
            startGame(false, true)
        }

        addHomeButton(root, "♜  НОВАЯ ПАРТИЯ") {
            startGame(false)
        }

        addHomeButton(root, "ВЫХОД") {
            finish()
        }

        setContentView(root)
    }

    private fun addHomeButton(
        parent: LinearLayout,
        title: String,
        action: () -> Unit
    ) {
        val button = Button(this).apply {
            text = title
            textSize = 15f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(35, 85, 58))
            isAllCaps = false
            setOnClickListener { action() }
        }

        val params = LinearLayout.LayoutParams(-1, 65)
        params.bottomMargin = 14
        parent.addView(button, params)
    }

    private fun space(height: Int) = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(1, height)
    }

    private fun startGame(computer: Boolean, pink: Boolean = false) {
        vsComputer = computer
        pinkParty = pink
        resetGame()
        showGame()
    }

    private fun resetGame() {
        board = Array(8) { CharArray(8) { '.' } }

        val back = "RNBQKBNR"

        for (c in 0..7) {
            board[0][c] = back[c].lowercaseChar()
            board[1][c] = 'p'
            board[6][c] = 'P'
            board[7][c] = back[c]
        }

        whiteTurn = true
        selected = null
        legal = emptyList()

        whiteKingSide = true
        whiteQueenSide = true
        blackKingSide = true
        blackQueenSide = true

        enPassant = null
        gameOver = false
        mammothPoints = 0
    }

    private fun showGame() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(10, 10, 10, 10)
            setBackgroundColor(dark)
        }

        val title = TextView(this).apply {
            text = if (pinkParty) "CHEES PINK" else "♚ CHEES"
            textSize = 27f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(green)
            gravity = Gravity.CENTER
        }

        status = TextView(this).apply {
            textSize = 16f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(4, 12, 4, 12)
        }

        root.addView(title)
        root.addView(status)

        val width = resources.displayMetrics.widthPixels -
            (20 * resources.displayMetrics.density).toInt()
        val cell = width / 8

        boardView = GridLayout(this).apply {
            rowCount = 8
            columnCount = 8
            useDefaultMargins = false
        }

        squares = Array(8) { r ->
            Array(8) { c ->
                Button(this).apply {
                    textSize = 29f
                    gravity = Gravity.CENTER
                    setPadding(0, 0, 0, 0)
                    minWidth = 0
                    minHeight = 0
                    stateListAnimator = null
                    isAllCaps = false

                    val params = GridLayout.LayoutParams()
                    params.width = cell
                    params.height = cell
                    params.rowSpec = GridLayout.spec(r)
                    params.columnSpec = GridLayout.spec(c)

                    boardView.addView(this, params)
                    setOnClickListener { onSquareClick(r, c) }
                }
            }
        }

        root.addView(boardView)

        val buttons = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        val newGame = Button(this).apply {
            text = "Новая партия"
            isAllCaps = false
            setOnClickListener {
                resetGame()
                renderBoard()
            }
        }

        val home = Button(this).apply {
            text = "Меню"
            isAllCaps = false
            setOnClickListener { showHome() }
        }

        buttons.addView(newGame, LinearLayout.LayoutParams(0, 55, 1f))
        buttons.addView(home, LinearLayout.LayoutParams(0, 55, 1f))
        root.addView(buttons)

        val hint = TextView(this).apply {
            text = "Выбери фигуру, затем клетку для хода."
            textSize = 12f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(4, 12, 4, 8)
        }

        root.addView(hint)
        setContentView(root)
        renderBoard()
    }

    private fun pieceSymbol(piece: Char): String {
        return when (piece) {
            'K' -> "♔"
            'Q' -> "♕"
            'R' -> "♖"
            'B' -> "♗"
            'N' -> "♘"
            'P' -> "♙"
            'k' -> "♚"
            'q' -> "♛"
            'r' -> "♜"
            'b' -> "♝"
            'n' -> "♞"
            'p' -> "♟"
            else -> ""
        }
    }

    private fun renderBoard() {
        val moves = selected?.let { legalMoves(it.first, it.second) }
            ?: emptyList()

        for (r in 0..7) {
            for (c in 0..7) {
                val button = squares[r][c]
                val piece = board[r][c]

                button.text = pieceSymbol(piece)
                button.setTextColor(
                    if (piece.isUpperCase()) Color.WHITE
                    else Color.BLACK
                )

                var color = if (pinkParty) {
                    if ((r + c) % 2 == 0) Color.rgb(255, 225, 239)
                    else Color.rgb(201, 95, 145)
                } else {
                    if ((r + c) % 2 == 0) lightSquare else darkSquare
                }

                if (selected == Pair(r, c)) {
                    color = if (pinkParty) Color.rgb(255, 190, 70) else highlight
                }

                if (moves.any { it.tr == r && it.tc == c }) {
                    color = if (pinkParty) Color.rgb(245, 145, 185)
                    else Color.rgb(125, 170, 90)
                }

                button.setBackgroundColor(color)
                button.elevation = 4f
            }
        }

        val side = if (whiteTurn) "Белые" else "Чёрные"
        val check = isInCheck(whiteTurn)

        status.text = when {
            gameOver -> "Партия завершена • Мамонт: $mammothPoints"
            check -> "$side: ШАХ! • Мамонт: $mammothPoints"
            else -> "Ход: $side" +
                (if (vsComputer) "  •  Компьютер" else "  •  Два игрока") +
                "  •  Мамонт: $mammothPoints"
        }
    }

    private fun onSquareClick(r: Int, c: Int) {
        if (gameOver) return
        if (vsComputer && !whiteTurn) return

        val piece = board[r][c]

        if (selected != null) {
            val move = legalMoves(
                selected!!.first,
                selected!!.second
            ).firstOrNull { it.tr == r && it.tc == c }

            if (move != null) {
                makeMove(move)
                return
            }
        }

        if (piece != '.' && piece.isUpperCase() == whiteTurn) {
            selected = Pair(r, c)
        } else {
            selected = null
        }

        renderBoard()
    }

    private fun legalMoves(r: Int, c: Int): List<Move> {
        val piece = board[r][c]
        if (piece == '.') return emptyList()

        val white = piece.isUpperCase()
        if (white != whiteTurn) return emptyList()

        return pseudoMoves(r, c).filter { move ->
            val copy = copyBoard(board)
            applyToBoard(copy, move)
            !isInCheck(copy, white)
        }
    }

    private fun allLegalMoves(white: Boolean): List<Move> {
        val result = mutableListOf<Move>()

        for (r in 0..7) {
            for (c in 0..7) {
                val p = board[r][c]
                if (p != '.' && p.isUpperCase() == white) {
                    result.addAll(pseudoMoves(r, c).filter { move ->
                        val copy = copyBoard(board)
                        applyToBoard(copy, move)
                        !isInCheck(copy, white)
                    })
                }
            }
        }

        return result
    }

    private fun pseudoMoves(r: Int, c: Int): List<Move> {
        val p = board[r][c]
        if (p == '.') return emptyList()

        val white = p.isUpperCase()
        val type = p.uppercaseChar()
        val result = mutableListOf<Move>()

        fun add(nr: Int, nc: Int, extra: Move? = null) {
            if (nr !in 0..7 || nc !in 0..7) return
            val target = board[nr][nc]

            if (target != '.' && target.isUpperCase() == white) return
            if (target.uppercaseChar() == 'K') return

            result.add(extra ?: Move(r, c, nr, nc))
        }

        when (type) {
            'P' -> {
                val dir = if (white) -1 else 1
                val start = if (white) 6 else 1

                val nr = r + dir

                if (nr in 0..7 && board[nr][c] == '.') {
                    add(nr, c)

                    if (r == start && board[r + 2 * dir][c] == '.') {
                        add(r + 2 * dir, c)
                    }
                }

                for (dc in listOf(-1, 1)) {
                    val nc = c + dc
                    if (nr !in 0..7 || nc !in 0..7) continue

                    val target = board[nr][nc]

                    if (target != '.' && target.isUpperCase() != white &&
                        target.uppercaseChar() != 'K') {
                        add(nr, nc)
                    }

                    if (enPassant == Pair(nr, nc)) {
                        result.add(
                            Move(r, c, nr, nc, enPassant = true)
                        )
                    }
                }
            }

            'N' -> {
                val offsets = listOf(
                    -2 to -1, -2 to 1,
                    -1 to -2, -1 to 2,
                    1 to -2, 1 to 2,
                    2 to -1, 2 to 1
                )

                offsets.forEach { (dr, dc) ->
                    add(r + dr, c + dc)
                }
            }

            'B', 'R', 'Q' -> {
                val directions = mutableListOf<Pair<Int, Int>>()

                if (type != 'R') {
                    directions.addAll(
                        listOf(
                            -1 to -1, -1 to 1,
                            1 to -1, 1 to 1
                        )
                    )
                }

                if (type != 'B') {
                    directions.addAll(
                        listOf(
                            -1 to 0, 1 to 0,
                            0 to -1, 0 to 1
                        )
                    )
                }

                for ((dr, dc) in directions) {
                    var nr = r + dr
                    var nc = c + dc

                    while (nr in 0..7 && nc in 0..7) {
                        val target = board[nr][nc]

                        if (target == '.') {
                            add(nr, nc)
                        } else {
                            if (target.isUpperCase() != white &&
                                target.uppercaseChar() != 'K') {
                                add(nr, nc)
                            }
                            break
                        }

                        nr += dr
                        nc += dc
                    }
                }
            }

            'K' -> {
                for (dr in -1..1) {
                    for (dc in -1..1) {
                        if (dr != 0 || dc != 0) {
                            add(r + dr, c + dc)
                        }
                    }
                }

                if (white && r == 7 && c == 4 &&
                    !isInCheck(board, true)) {

                    if (whiteKingSide &&
                        board[7][5] == '.' &&
                        board[7][6] == '.' &&
                        board[7][7] == 'R' &&
                        !isAttacked(board, 7, 5, false) &&
                        !isAttacked(board, 7, 6, false)) {
                        result.add(Move(r, c, 7, 6, castle = 1))
                    }

                    if (whiteQueenSide &&
                        board[7][1] == '.' &&
                        board[7][2] == '.' &&
                        board[7][3] == '.' &&
                        board[7][0] == 'R' &&
                        !isAttacked(board, 7, 3, false) &&
                        !isAttacked(board, 7, 2, false)) {
                        result.add(Move(r, c, 7, 2, castle = 2))
                    }
                }

                if (!white && r == 0 && c == 4 &&
                    !isInCheck(board, false)) {

                    if (blackKingSide &&
                        board[0][5] == '.' &&
                        board[0][6] == '.' &&
                        board[0][7] == 'r' &&
                        !isAttacked(board, 0, 5, true) &&
                        !isAttacked(board, 0, 6, true)) {
                        result.add(Move(r, c, 0, 6, castle = 1))
                    }

                    if (blackQueenSide &&
                        board[0][1] == '.' &&
                        board[0][2] == '.' &&
                        board[0][3] == '.' &&
                        board[0][0] == 'r' &&
                        !isAttacked(board, 0, 3, true) &&
                        !isAttacked(board, 0, 2, true)) {
                        result.add(Move(r, c, 0, 2, castle = 2))
                    }
                }
            }
        }

        return result
    }

    private fun copyBoard(source: Array<CharArray>): Array<CharArray> {
        return Array(8) { source[it].clone() }
    }

    private fun applyToBoard(b: Array<CharArray>, m: Move) {
        val piece = b[m.fr][m.fc]

        b[m.fr][m.fc] = '.'

        if (m.enPassant) {
            b[if (piece.isUpperCase()) m.tr + 1 else m.tr - 1][m.tc] = '.'
        }

        b[m.tr][m.tc] = when {
            piece == 'P' && m.tr == 0 -> 'Q'
            piece == 'p' && m.tr == 7 -> 'q'
            else -> piece
        }

        if (m.castle != 0) {
            val row = m.fr

            if (m.castle == 1) {
                b[row][5] = b[row][7]
                b[row][7] = '.'
            } else {
                b[row][3] = b[row][0]
                b[row][0] = '.'
            }
        }
    }

    private fun makeMove(m: Move) {
        val piece = board[m.fr][m.fc]
        val captured = board[m.tr][m.tc]
        if (captured != '.' || m.enPassant) mammothPoints++

        if (piece == 'K') {
            whiteKingSide = false
            whiteQueenSide = false
        }

        if (piece == 'k') {
            blackKingSide = false
            blackQueenSide = false
        }

        if (m.fr == 7 && m.fc == 0 || m.tr == 7 && m.tc == 0 && captured == 'R') {
            whiteQueenSide = false
        }
        if (m.fr == 7 && m.fc == 7 || m.tr == 7 && m.tc == 7 && captured == 'R') {
            whiteKingSide = false
        }
        if (m.fr == 0 && m.fc == 0 || m.tr == 0 && m.tc == 0 && captured == 'r') {
            blackQueenSide = false
        }
        if (m.fr == 0 && m.fc == 7 || m.tr == 0 && m.tc == 7 && captured == 'r') {
            blackKingSide = false
        }

        enPassant = null

        if (piece.uppercaseChar() == 'P' && kotlin.math.abs(m.tr - m.fr) == 2) {
            enPassant = Pair((m.tr + m.fr) / 2, m.fc)
        }

        applyToBoard(board, m)

        whiteTurn = !whiteTurn
        selected = null
        legal = emptyList()

        val possible = allLegalMoves(whiteTurn)

        if (possible.isEmpty()) {
            gameOver = true
            status.text = if (isInCheck(whiteTurn)) {
                if (whiteTurn) "МАТ! Победили чёрные!" else "МАТ! Победили белые!"
            } else {
                "Ничья! Пат."
            }
            renderBoard()
            return
        }

        renderBoard()

        if (vsComputer && !whiteTurn && !gameOver) {
            handler.postDelayed({
                computerMove()
            }, 450)
        }
    }

    private fun computerMove() {
        if (gameOver || whiteTurn) return

        val moves = allLegalMoves(false)
        if (moves.isEmpty()) return

        val move = moves.random()
        makeMove(move)
    }

    private fun isInCheck(
        b: Array<CharArray>,
        white: Boolean
    ): Boolean {
        val king = if (white) 'K' else 'k'

        for (r in 0..7) {
            for (c in 0..7) {
                if (b[r][c] == king) {
                    return isAttacked(b, r, c, !white)
                }
            }
        }

        return true
    }

    private fun isInCheck(white: Boolean): Boolean {
        return isInCheck(board, white)
    }

    private fun isAttacked(
        b: Array<CharArray>,
        r: Int,
        c: Int,
        byWhite: Boolean
    ): Boolean {

        val pawnRow = if (byWhite) r + 1 else r - 1
        val pawn = if (byWhite) 'P' else 'p'

        for (dc in listOf(-1, 1)) {
            val nc = c + dc
            if (pawnRow in 0..7 && nc in 0..7 &&
                b[pawnRow][nc] == pawn) return true
        }

        val knight = if (byWhite) 'N' else 'n'

        for ((dr, dc) in listOf(
            -2 to -1, -2 to 1, -1 to -2, -1 to 2,
            1 to -2, 1 to 2, 2 to -1, 2 to 1
        )) {
            val nr = r + dr
            val nc = c + dc
            if (nr in 0..7 && nc in 0..7 &&
                b[nr][nc] == knight) return true
        }

        val king = if (byWhite) 'K' else 'k'

        for (dr in -1..1) {
            for (dc in -1..1) {
                if (dr == 0 && dc == 0) continue
                val nr = r + dr
                val nc = c + dc
                if (nr in 0..7 && nc in 0..7 &&
                    b[nr][nc] == king) return true
            }
        }

        val directions = listOf(
            -1 to 0, 1 to 0, 0 to -1, 0 to 1,
            -1 to -1, -1 to 1, 1 to -1, 1 to 1
        )

        for ((index, direction) in directions.withIndex()) {
            val (dr, dc) = direction
            var nr = r + dr
            var nc = c + dc

            while (nr in 0..7 && nc in 0..7) {
                val p = b[nr][nc]

                if (p != '.') {
                    if (p.isUpperCase() == byWhite) {
                        val type = p.uppercaseChar()

                        if (type == 'Q' ||
                            (index < 4 && type == 'R') ||
                            (index >= 4 && type == 'B')) {
                            return true
                        }
                    }
                    break
                }

                nr += dr
                nc += dc
            }
        }

        return false
    }
}

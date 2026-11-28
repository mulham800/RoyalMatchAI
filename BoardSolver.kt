package com.royalmatch.ai

/**
 * Pure match-3 helper. It evaluates a supplied, already-recognized board.
 * It does NOT read pixels or make assumptions about Royal Match's hidden rules.
 */
object BoardSolver {
    data class Move(val fromRow: Int, val fromCol: Int, val toRow: Int, val toCol: Int, val score: Int)

    /** Board cells are short color/type IDs; null means blocked/empty. */
    fun bestSwap(board: Array<Array<String?>>, rows: Int, cols: Int): Move? {
        if (board.size != rows || board.any { it.size != cols }) return null
        var best: Move? = null
        for (r in 0 until rows) for (c in 0 until cols) {
            if (board[r][c] == null) continue
            val candidates = listOf(r to (c + 1), (r + 1) to c)
            for ((nr, nc) in candidates) {
                if (nr !in 0 until rows || nc !in 0 until cols || board[nr][nc] == null) continue
                val copy = Array(rows) { rr -> board[rr].copyOf() }
                val tmp = copy[r][c]
                copy[r][c] = copy[nr][nc]
                copy[nr][nc] = tmp
                val matched = matchedCells(copy, rows, cols)
                if (matched.isEmpty()) continue
                val score = matched.size * 10 + longestRunBonus(copy, rows, cols)
                if (best == null || score > best.score) best = Move(r, c, nr, nc, score)
            }
        }
        return best
    }

    fun matchedCells(board: Array<Array<String?>>, rows: Int, cols: Int): Set<Pair<Int, Int>> {
        val result = mutableSetOf<Pair<Int, Int>>()
        for (r in 0 until rows) {
            var c = 0
            while (c < cols) {
                val value = board[r][c]
                if (value == null) { c++; continue }
                var end = c + 1
                while (end < cols && board[r][end] == value) end++
                if (end - c >= 3) for (x in c until end) result.add(r to x)
                c = end
            }
        }
        for (c in 0 until cols) {
            var r = 0
            while (r < rows) {
                val value = board[r][c]
                if (value == null) { r++; continue }
                var end = r + 1
                while (end < rows && board[end][c] == value) end++
                if (end - r >= 3) for (y in r until end) result.add(y to c)
                r = end
            }
        }
        return result
    }

    private fun longestRunBonus(board: Array<Array<String?>>, rows: Int, cols: Int): Int {
        var bonus = 0
        for (r in 0 until rows) for (c in 0 until cols) {
            val v = board[r][c] ?: continue
            var h = 1
            while (c + h < cols && board[r][c + h] == v) h++
            var w = 1
            while (r + w < rows && board[r + w][c] == v) w++
            if (h >= 4) bonus += (h - 3) * 5
            if (w >= 4) bonus += (w - 3) * 5
        }
        return bonus
    }
}

package com.example.games.baghchal

import kotlin.math.abs

enum class Piece { EMPTY, TIGER, GOAT }

data class Point(val x: Int, val y: Int)

data class BaghchalState(
    // 5x5 board represented as a 1D list of 25 spaces
    val board: List<Piece> = List(25) { Piece.EMPTY },
    val tigersCapturedGoats: Int = 0,
    val goatsPlaced: Int = 0, // max 20
    val goatsActiveCount: Int = 0,
    val isGoatTurn: Boolean = true, // Goats start first
    val selectedPosition: Int? = null, // for moving pieces
    val statusMessage: String = "Placing Goats: Place a Goat on an empty intersection.",
    val winningPiece: Piece? = null
) {
    fun getPieceAt(x: Int, y: Int): Piece = board[y * 5 + x]
}

object BaghchalEngine {

    const val BOARD_SIZE = 5

    // Check if there is an orthogonal or diagonal connection between two points on the Baghchal board.
    fun areConnected(p1: Point, p2: Point): Boolean {
        val dx = abs(p1.x - p2.x)
        val dy = abs(p1.y - p2.y)
        
        // Adjacent moves (distance = 1)
        if (dx <= 1 && dy <= 1) {
            // All nodes have orthogonal connections
            if (dx == 0 || dy == 0) return true
            
            // Only alternating nodes have diagonal connections.
            // Diagonal is allowed if (x + y) is even.
            val isP1DiagonalNode = (p1.x + p1.y) % 2 == 0
            if (isP1DiagonalNode) return true
        }
        return false
    }

    // Check if tiger can jump over a goat
    fun getJumpDestination(start: Point, over: Point): Point? {
        val dx = over.x - start.x
        val dy = over.y - start.y
        
        // A jump must be straight (orthogonal or diagonal along valid connections)
        if (abs(dx) <= 1 && abs(dy) <= 1) {
            // Verify if diagonal jump is on a valid diagonal intersection node
            if (dx != 0 && dy != 0) {
                if ((start.x + start.y) % 2 != 0) return null
            }
            
            val destX = start.x + dx * 2
            val destY = start.y + dy * 2
            
            if (destX in 0 until BOARD_SIZE && destY in 0 until BOARD_SIZE) {
                return Point(destX, destY)
            }
        }
        return null
    }

    fun getInitialState(): BaghchalState {
        val initialBoard = MutableList(25) { Piece.EMPTY }
        // 4 Tigers start in 4 corners
        initialBoard[0] = Piece.TIGER         // (0,0)
        initialBoard[4] = Piece.TIGER         // (4,0)
        initialBoard[20] = Piece.TIGER        // (0,4)
        initialBoard[24] = Piece.TIGER        // (4,4)
        
        return BaghchalState(
            board = initialBoard,
            tigersCapturedGoats = 0,
            goatsPlaced = 0,
            goatsActiveCount = 0,
            isGoatTurn = true,
            statusMessage = "Place Goat on any intersection (Goats remaining: 20)"
        )
    }

    // Core validation: Get all valid moves for a piece on Board
    fun getValidMoves(state: BaghchalState, fromIndex: Int): List<Int> {
        val type = state.board[fromIndex]
        if (type == Piece.EMPTY) return emptyList()
        
        val fromX = fromIndex % 5
        val fromY = fromIndex / 5
        val fromPt = Point(fromX, fromY)
        val moves = mutableListOf<Int>()
        
        for (y in 0 until BOARD_SIZE) {
            for (x in 0 until BOARD_SIZE) {
                val index = y * 5 + x
                if (state.board[index] != Piece.EMPTY) continue
                
                val toPt = Point(x, y)
                // Normal slide move
                if (areConnected(fromPt, toPt)) {
                    moves.add(index)
                }
                
                // Tiger jump-capturing move
                if (type == Piece.TIGER) {
                    val midX = (fromPt.x + toPt.x) / 2
                    val midY = (fromPt.y + toPt.y) / 2
                    // Check if x and y distance is exactly 2 and mid-point has GOAT
                    val isMidInt = (fromPt.x + toPt.x) % 2 == 0 && (fromPt.y + toPt.y) % 2 == 0
                    if (isMidInt && abs(fromPt.x - toPt.x) <= 2 && abs(fromPt.y - toPt.y) <= 2) {
                        if (areConnected(fromPt, Point(midX, midY)) && areConnected(Point(midX, midY), toPt)) {
                            val midPiece = state.getPieceAt(midX, midY)
                            if (midPiece == Piece.GOAT) {
                                moves.add(index)
                            }
                        }
                    }
                }
            }
        }
        return moves
    }

    // Check if Tigers have any valid move left
    fun countTigerAvailableMoves(state: BaghchalState): Int {
        var count = 0
        for (i in 0 until 25) {
            if (state.board[i] == Piece.TIGER) {
                count += getValidMoves(state, i).size
            }
        }
        return count
    }

    // Core logic to handle a user click at slot
    fun handleCellClick(state: BaghchalState, index: Int): BaghchalState {
        if (state.winningPiece != null) return state
        
        val cellType = state.board[index]
        val isPlacementPhase = state.goatsPlaced < 20
        
        if (state.isGoatTurn) {
            // GOAT TURN
            if (isPlacementPhase) {
                if (cellType == Piece.EMPTY) {
                    val newBoard = state.board.toMutableList()
                    newBoard[index] = Piece.GOAT
                    val newPlaced = state.goatsPlaced + 1
                    val remaining = 20 - newPlaced
                    val nextStatus = if (remaining > 0) {
                        "Place Goat on any intersection (Goats remaining: $remaining)"
                    } else {
                        "All goats placed! Slide a goat to an adjacent intersection."
                    }
                    
                    val intermediateState = state.copy(
                        board = newBoard,
                        goatsPlaced = newPlaced,
                        goatsActiveCount = state.goatsActiveCount + 1,
                        isGoatTurn = false,
                        selectedPosition = null,
                        statusMessage = "Tigers take their turn."
                    )
                    return verifyWinnability(intermediateState)
                }
                return state.copy(statusMessage = "Invalid. Place Goat on empty spots.")
            } else {
                // Moving phase
                if (state.selectedPosition == null) {
                    if (cellType == Piece.GOAT) {
                        val valid = getValidMoves(state, index)
                        if (valid.isNotEmpty()) {
                            return state.copy(
                                selectedPosition = index,
                                statusMessage = "Goat selected. Choose adjacent empty node."
                            )
                        }
                        return state.copy(statusMessage = "This goat has no valid moves!")
                    }
                    return state.copy(statusMessage = "Select one of your Goats to slide.")
                } else {
                    // Try to move to index
                    val from = state.selectedPosition
                    if (index == from) {
                        return state.copy(selectedPosition = null, statusMessage = "Deselected Goats.")
                    }
                    val validMoves = getValidMoves(state, from)
                    if (validMoves.contains(index)) {
                        val newBoard = state.board.toMutableList()
                        newBoard[from] = Piece.EMPTY
                        newBoard[index] = Piece.GOAT
                        
                        val intermediateState = state.copy(
                            board = newBoard,
                            isGoatTurn = false,
                            selectedPosition = null,
                            statusMessage = "Goat moved successfully. Tiger turn."
                        )
                        return verifyWinnability(intermediateState)
                    } else {
                        if (cellType == Piece.GOAT) {
                            return state.copy(
                                selectedPosition = index,
                                statusMessage = "Changed goat selection."
                            )
                        }
                        return state.copy(statusMessage = "Invalid move. Goats can only slide 1 step.")
                    }
                }
            }
        } else {
            // TIGER TURN
            if (state.selectedPosition == null) {
                if (cellType == Piece.TIGER) {
                    val valid = getValidMoves(state, index)
                    if (valid.isNotEmpty()) {
                        return state.copy(
                            selectedPosition = index,
                            statusMessage = "Tiger selected. Move to green spots or jump over a Goat to capture!"
                        )
                    }
                    return state.copy(statusMessage = "This Tiger is completely blocked!")
                }
                return state.copy(statusMessage = "Select a Tiger to move or attack.")
            } else {
                val from = state.selectedPosition
                if (index == from) {
                    return state.copy(selectedPosition = null, statusMessage = "Deselected Tiger.")
                }
                val validMoves = getValidMoves(state, from)
                if (validMoves.contains(index)) {
                    val newBoard = state.board.toMutableList()
                    val fromX = from % 5
                    val fromY = from / 5
                    val toX = index % 5
                    val toY = index / 5
                    
                    var captureCount = state.tigersCapturedGoats
                    var activeGoats = state.goatsActiveCount
                    
                    // Check if it's a jump capture
                    if (abs(fromX - toX) == 2 || abs(fromY - toY) == 2) {
                        val midX = (fromX + toX) / 2
                        val midY = (fromY + toY) / 2
                        val midIndex = midY * 5 + midX
                        if (newBoard[midIndex] == Piece.GOAT) {
                            newBoard[midIndex] = Piece.EMPTY
                            captureCount++
                            activeGoats--
                        }
                    }
                    
                    newBoard[from] = Piece.EMPTY
                    newBoard[index] = Piece.TIGER
                    
                    val intermediateState = state.copy(
                        board = newBoard,
                        tigersCapturedGoats = captureCount,
                        goatsActiveCount = activeGoats,
                        isGoatTurn = true,
                        selectedPosition = null,
                        statusMessage = "Tiger moved. Goats take turn."
                    )
                    return verifyWinnability(intermediateState)
                } else {
                    if (cellType == Piece.TIGER) {
                        return state.copy(
                            selectedPosition = index,
                            statusMessage = "Changed Tiger selection."
                        )
                    }
                    return state.copy(statusMessage = "Invalid move. Tigers can only slide 1 step or leap over a Goat.")
                }
            }
        }
    }

    // Check winner conditions
    // Tigers win if they capture 5 goats.
    // Goats win if tigers have 0 available moves combined.
    private fun verifyWinnability(state: BaghchalState): BaghchalState {
        if (state.tigersCapturedGoats >= 5) {
            return state.copy(
                winningPiece = Piece.TIGER,
                statusMessage = "Game Over: Tigers captured 5 goats! Tigers Win!"
            )
        }
        
        val tigerMoves = countTigerAvailableMoves(state)
        if (tigerMoves == 0) {
            return state.copy(
                winningPiece = Piece.GOAT,
                statusMessage = "Game Over: Goats trapped all Tigers! Goats Win!"
            )
        }
        
        return state
    }

    // Adaptive intelligence for Baghchal opponent
    fun getAITigerMove(state: BaghchalState, difficulty: com.example.core.data.DifficultyLevel): BaghchalState {
        if (state.winningPiece != null || state.isGoatTurn) return state
        
        // Find all possible tiger moves and prioritize jump captures
        val captures = mutableListOf<Pair<Int, Int>>() // list of (fromIdx, toIdx)
        val normalMoves = mutableListOf<Pair<Int, Int>>()
        
        for (i in 0 until 25) {
            if (state.board[i] == Piece.TIGER) {
                val moves = getValidMoves(state, i)
                for (dest in moves) {
                    val fromX = i % 5
                    val fromY = i / 5
                    val toX = dest % 5
                    val toY = dest / 5
                    if (abs(fromX - toX) == 2 || abs(fromY - toY) == 2) {
                        captures.add(Pair(i, dest))
                    } else {
                        normalMoves.add(Pair(i, dest))
                    }
                }
            }
        }
        
        // 1. Play capture if available
        if (captures.isNotEmpty()) {
            // EASY difficulty might occasionally make a mistake and miss a capture (15% chance)
            if (difficulty == com.example.core.data.DifficultyLevel.EASY && kotlin.random.Random.nextDouble() < 0.20 && normalMoves.isNotEmpty()) {
                val mixedMove = normalMoves.random()
                val nextState = handleCellClick(state, mixedMove.first)
                return handleCellClick(nextState, mixedMove.second)
            }
            val bestCapture = captures.random()
            val nextState = handleCellClick(state, bestCapture.first) // Select tiger
            return handleCellClick(nextState, bestCapture.second)    // Execute jump
        }
        
        // 2. Otherwise play normal move with evaluation
        if (normalMoves.isNotEmpty()) {
            if (difficulty == com.example.core.data.DifficultyLevel.HARD) {
                // Heuristic evaluation: Simulate moves and choose one that maximizes Tigers' upcoming movements (liberties)
                var bestMove = normalMoves.random()
                var maxScore = -9999
                for (mv in normalMoves) {
                    val tempState = handleCellClick(state, mv.first)
                    val simState = handleCellClick(tempState, mv.second)
                    val liberties = countTigerAvailableMoves(simState)
                    // Avoid getting trapped!
                    if (liberties > maxScore) {
                        maxScore = liberties
                        bestMove = mv
                    }
                }
                val nextState = handleCellClick(state, bestMove.first)
                return handleCellClick(nextState, bestMove.second)
            } else {
                val bestMove = normalMoves.random()
                val nextState = handleCellClick(state, bestMove.first)
                return handleCellClick(nextState, bestMove.second)
            }
        }
        
        return state
    }

    // Simple opponent that plays placements or movements for Goats with heuristic
    fun getAIGoatMove(state: BaghchalState, difficulty: com.example.core.data.DifficultyLevel): BaghchalState {
        if (state.winningPiece != null || !state.isGoatTurn) return state
        
        val isPlacementPhase = state.goatsPlaced < 20
        
        if (isPlacementPhase) {
            val emptyIndices = state.board.indices.filter { state.board[it] == Piece.EMPTY }
            val tigerIndices = state.board.indices.filter { state.board[it] == Piece.TIGER }
            
            if (difficulty == com.example.core.data.DifficultyLevel.HARD) {
                // Heuristic placement: Place goats adjacent to each other to trap tigers, but NOT where they can be captured instantly
                var bestIdx = emptyIndices.random()
                var maxScore = -9999
                
                for (idx in emptyIndices) {
                    val pt = Point(idx % 5, idx / 5)
                    // Compute closeness to other Goats and distance to Tigers
                    var goatAdjacency = 0
                    var tigerAdjacency = 0
                    for (i in 0 until 25) {
                        if (state.board[i] == Piece.GOAT && areConnected(pt, Point(i % 5, i / 5))) {
                            goatAdjacency++
                        }
                        if (state.board[i] == Piece.TIGER && areConnected(pt, Point(i % 5, i / 5))) {
                            tigerAdjacency++
                        }
                    }
                    val score = (goatAdjacency * 15) - (tigerAdjacency * 30)
                    if (score > maxScore) {
                        maxScore = score
                        bestIdx = idx
                    }
                }
                return handleCellClick(state, bestIdx)
            } else {
                val safeEmpty = emptyIndices.filter { idx ->
                    val pt = Point(idx % 5, idx / 5)
                    tigerIndices.none { tIdx ->
                        val tPt = Point(tIdx % 5, tIdx / 5)
                        areConnected(pt, tPt)
                    }
                }
                val chosenIdx = if (safeEmpty.isNotEmpty()) safeEmpty.random() else emptyIndices.random()
                return handleCellClick(state, chosenIdx)
            }
        } else {
            // Find valid goat moves
            val goatMoves = mutableListOf<Pair<Int, Int>>()
            for (i in 0 until 25) {
                if (state.board[i] == Piece.GOAT) {
                    val moves = getValidMoves(state, i)
                    for (dest in moves) {
                        goatMoves.add(Pair(i, dest))
                    }
                }
            }
            
            if (goatMoves.isNotEmpty()) {
                if (difficulty == com.example.core.data.DifficultyLevel.HARD) {
                    // Heuristic shift: Minimize remaining Tiger moves (trap them!)
                    var bestMove = goatMoves.random()
                    var minTigerMoves = 9999
                    for (mv in goatMoves) {
                        val temp = handleCellClick(state, mv.first)
                        val sim = handleCellClick(temp, mv.second)
                        val tigerLiberties = countTigerAvailableMoves(sim)
                        if (tigerLiberties < minTigerMoves) {
                            minTigerMoves = tigerLiberties
                            bestMove = mv
                        }
                    }
                    val nextState = handleCellClick(state, bestMove.first)
                    return handleCellClick(nextState, bestMove.second)
                } else {
                    val chosenMove = goatMoves.random()
                    val nextState = handleCellClick(state, chosenMove.first)
                    return handleCellClick(nextState, chosenMove.second)
                }
            }
        }
        return state
    }
}

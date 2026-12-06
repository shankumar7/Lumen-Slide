package com.example.game

import java.util.ArrayDeque

object PuzzlePhysics {

    /**
     * Simulates sliding the crystal puck from [fromPos] in [direction] until it hits a wall,
     * stops on a STOP_PAD, reaches an unlocked GOAL, or hits a HAZARD.
     * Passing over KEY tiles collects them immediately.
     * Entering a PORTAL_A or PORTAL_B teleports the puck to its twin portal and preserves momentum.
     */
    fun simulateSlide(
        level: PuzzleLevel,
        fromPos: GridPos,
        alreadyCollectedKeys: Set<GridPos>,
        direction: Direction
    ): SlideResult {
        val collected = alreadyCollectedKeys.toMutableSet()
        val segments = mutableListOf<MutableList<GridPos>>()
        var currentSegment = mutableListOf(fromPos)
        segments.add(currentSegment)

        var cur = fromPos
        var moved = false
        var usedPortal = false
        var usedStopPad = false
        var steps = 0
        val maxSteps = level.rows * level.cols * 3 + 12

        // Track visited (pos, portalCount) to avoid infinite portal loops
        val portalHopTracker = mutableSetOf<GridPos>()

        while (steps < maxSteps) {
            val nextRow = cur.row + direction.dr
            val nextCol = cur.col + direction.dc

            if (!level.inBounds(nextRow, nextCol)) break
            val nextTile = level.tileAt(nextRow, nextCol)
            if (nextTile == TileType.WALL) break

            val nextPos = GridPos(nextRow, nextCol)
            cur = nextPos
            moved = true
            steps++
            currentSegment.add(cur)

            when (nextTile) {
                TileType.HAZARD -> {
                    return SlideResult(
                        endPos = cur,
                        pathSegments = segments,
                        collectedKeys = collected,
                        hitHazard = true,
                        reachedGoal = false,
                        moved = true,
                        usedPortal = usedPortal,
                        usedStopPad = usedStopPad
                    )
                }

                TileType.KEY -> {
                    collected.add(cur)
                }

                TileType.GOAL -> {
                    if (collected.size >= level.keys.size) {
                        return SlideResult(
                            endPos = cur,
                            pathSegments = segments,
                            collectedKeys = collected,
                            hitHazard = false,
                            reachedGoal = true,
                            moved = true,
                            usedPortal = usedPortal,
                            usedStopPad = usedStopPad
                        )
                    }
                    // If keys are still missing, the puck glides smoothly over the locked beacon.
                }

                TileType.STOP_PAD -> {
                    usedStopPad = true
                    break
                }

                TileType.PORTAL_A -> {
                    val twin = findTwinPortal(level.portalAPair, cur)
                    if (twin != null && !portalHopTracker.contains(cur)) {
                        portalHopTracker.add(cur)
                        portalHopTracker.add(twin)
                        usedPortal = true
                        cur = twin
                        currentSegment = mutableListOf(cur)
                        segments.add(currentSegment)
                    } else {
                        break
                    }
                }

                TileType.PORTAL_B -> {
                    val twin = findTwinPortal(level.portalBPair, cur)
                    if (twin != null && !portalHopTracker.contains(cur)) {
                        portalHopTracker.add(cur)
                        portalHopTracker.add(twin)
                        usedPortal = true
                        cur = twin
                        currentSegment = mutableListOf(cur)
                        segments.add(currentSegment)
                    } else {
                        break
                    }
                }

                TileType.EMPTY, TileType.WALL -> Unit
            }
        }

        return SlideResult(
            endPos = cur,
            pathSegments = segments,
            collectedKeys = collected,
            hitHazard = false,
            reachedGoal = false,
            moved = moved,
            usedPortal = usedPortal,
            usedStopPad = usedStopPad
        )
    }

    private fun findTwinPortal(pair: Pair<GridPos, GridPos>?, pos: GridPos): GridPos? {
        if (pair == null) return null
        return when (pos) {
            pair.first -> pair.second
            pair.second -> pair.first
            else -> null
        }
    }

    private data class SolverNode(
        val row: Int,
        val col: Int,
        val keyMask: Int
    )

    data class SolveMetrics(
        val moves: List<Direction>,
        val usedStopPad: Boolean,
        val usedPortal: Boolean
    )

    /**
     * Runs an exact Breadth-First Search from [startPos] with [collectedKeys] to find the
     * shortest valid move sequence to complete [level].
     */
    fun solveOptimal(
        level: PuzzleLevel,
        startPos: GridPos = level.start,
        collectedKeys: Set<GridPos> = emptySet(),
        maxDepth: Int = 24
    ): List<Direction>? {
        return solveWithMetrics(level, startPos, collectedKeys, maxDepth)?.moves
    }

    fun solveWithMetrics(
        level: PuzzleLevel,
        startPos: GridPos = level.start,
        collectedKeys: Set<GridPos> = emptySet(),
        maxDepth: Int = 24
    ): SolveMetrics? {
        val keyIndexMap = level.keys.withIndex().associate { it.value to it.index }
        val initialMask = maskFromKeys(collectedKeys, keyIndexMap)

        if (startPos == level.goal && collectedKeys.size >= level.keys.size) {
            return SolveMetrics(emptyList(), usedStopPad = false, usedPortal = false)
        }

        val startNode = SolverNode(startPos.row, startPos.col, initialMask)
        val visited = HashMap<SolverNode, Pair<SolverNode?, Direction?>>()
        val depthMap = HashMap<SolverNode, Int>()
        val queue = ArrayDeque<SolverNode>()

        visited[startNode] = null to null
        depthMap[startNode] = 0
        queue.add(startNode)

        var goalNode: SolverNode? = null

        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            val curDepth = depthMap[current] ?: 0
            if (curDepth >= maxDepth) continue

            val curKeys = keysFromMask(current.keyMask, level.keys)
            val curPos = GridPos(current.row, current.col)

            for (dir in Direction.entries) {
                val res = simulateSlide(level, curPos, curKeys, dir)
                if (!res.moved || res.hitHazard) continue

                val nextMask = maskFromKeys(res.collectedKeys, keyIndexMap)
                val nextNode = SolverNode(res.endPos.row, res.endPos.col, nextMask)

                if (res.reachedGoal) {
                    visited[nextNode] = current to dir
                    goalNode = nextNode
                    break
                }

                if (!visited.containsKey(nextNode)) {
                    visited[nextNode] = current to dir
                    depthMap[nextNode] = curDepth + 1
                    queue.add(nextNode)
                }
            }
            if (goalNode != null) break
        }

        val end = goalNode ?: return null
        val path = mutableListOf<Direction>()
        var cursor: SolverNode? = end
        while (cursor != null && cursor != startNode) {
            val parentEntry = visited[cursor] ?: break
            val dir = parentEntry.second ?: break
            path.add(dir)
            cursor = parentEntry.first
        }
        path.reverse()

        // Replay optimal path to record mechanic engagement
        var simPos = startPos
        var simKeys = collectedKeys
        var usedStop = false
        var usedPortal = false
        for (dir in path) {
            val step = simulateSlide(level, simPos, simKeys, dir)
            if (step.usedStopPad) usedStop = true
            if (step.usedPortal) usedPortal = true
            simPos = step.endPos
            simKeys = step.collectedKeys
        }

        return SolveMetrics(
            moves = path,
            usedStopPad = usedStop,
            usedPortal = usedPortal
        )
    }

    private fun maskFromKeys(keys: Set<GridPos>, keyIndexMap: Map<GridPos, Int>): Int {
        var mask = 0
        for (k in keys) {
            val idx = keyIndexMap[k] ?: continue
            mask = mask or (1 shl idx)
        }
        return mask
    }

    private fun keysFromMask(mask: Int, allKeys: List<GridPos>): Set<GridPos> {
        if (mask == 0 || allKeys.isEmpty()) return emptySet()
        val result = mutableSetOf<GridPos>()
        for (i in allKeys.indices) {
            if ((mask and (1 shl i)) != 0) {
                result.add(allKeys[i])
            }
        }
        return result
    }
}

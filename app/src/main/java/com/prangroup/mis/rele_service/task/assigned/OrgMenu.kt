package com.prangroup.mis.rele_service.task.assigned

enum class OrgMenu(val orgCode: Int, val solveCode: Int, val unSolveCode: Int) {
    THA(8, 1, 2),
    RAC(7, 1, 2),
    RMIL(0, 5, 1);

    fun getSolvedUnSolved(): Pair<Int, Int> {
        return when (this) {
            THA -> Pair(1, 2)
            RAC -> Pair(1, 2)
            RMIL -> Pair(5, 1)
        }
    }
}
package me.inflowsolutions.multibank.kotlin

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

fun <T1, T2> combineTuple(f1: Flow<T1>, f2: Flow<T2>): Flow<Pair<T1, T2>> =
    combine(f1, f2) { t1, t2 -> Pair(t1, t2) }
\
package com.example.splitease.data.settlement

import com.example.splitease.data.models.Expense
import com.example.splitease.data.models.SettlementTx
import kotlin.math.abs
import kotlin.math.min

/**
 * Compute net balances per user from a list of expenses.
 * Positive = others owe them; Negative = they owe others.
 */
fun computeNetBalances(expenses: List<Expense>): MutableMap<String, Double> {
    val net = mutableMapOf<String, Double>()
    for (e in expenses) {
        if (e.participantIds.isEmpty()) continue
        val share = e.amount / e.participantIds.size
        // payer gets credited
        net[e.payerId] = (net[e.payerId] ?: 0.0) + e.amount
        // each participant owes their share
        for (p in e.participantIds) {
            net[p] = (net[p] ?: 0.0) - share
        }
    }
    // Normalize near-zero to zero
    for ((k, v) in net.toMap()) {
        if (abs(v) < 1e-6) net[k] = 0.0
    }
    return net
}

/**
 * Minimize cash flow: greedy match biggest creditor with biggest debtor.
 */
fun minimizeTransactions(net: Map<String, Double>): List<SettlementTx> {
    val creditors = net.filter { it.value > 0 }.toMutableMap()
    val debtors = net.filter { it.value < 0 }.toMutableMap()

    val result = mutableListOf<SettlementTx>()
    fun nextCreditor() = creditors.maxByOrNull { it.value }?.key
    fun nextDebtor() = debtors.minByOrNull { it.value }?.key

    while (creditors.isNotEmpty() && debtors.isNotEmpty()) {
        val c = nextCreditor() ?: break
        val d = nextDebtor() ?: break
        val credit = creditors[c] ?: 0.0
        val debt = -(debtors[d] ?: 0.0)
        val pay = min(credit, debt)
        if (pay <= 0) break
        result += SettlementTx(fromUserId = d, toUserId = c, amount = String.format("%.2f", pay).toDouble())
        val newC = credit - pay
        val newD = debt - pay
        if (newC <= 1e-6) creditors.remove(c) else creditors[c] = newC
        if (newD <= 1e-6) debtors.remove(d) else debtors[d] = -newD
    }
    return result
}

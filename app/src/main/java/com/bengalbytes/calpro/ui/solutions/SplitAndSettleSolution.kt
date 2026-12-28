package com.bengalbytes.calpro.ui.solutions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bengalbytes.calpro.design.BalanceStrip
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

data class Transfer(val from: String, val to: String, val amount: BigDecimal)

private class PersonBalance(val person: String, var balance: BigDecimal)

object SettleUpCalculator {
    fun calculateSettleUp(balances: Map<String, BigDecimal>): List<Transfer> {
        val debtors = mutableListOf<PersonBalance>()
        val creditors = mutableListOf<PersonBalance>()

        balances.forEach { (person, amount) ->
            if (amount < BigDecimal.ZERO) {
                debtors.add(PersonBalance(person, amount.abs()))
            } else if (amount > BigDecimal.ZERO) {
                creditors.add(PersonBalance(person, amount))
            }
        }

        val transfers = mutableListOf<Transfer>()
        var i = 0
        var j = 0

        while (i < debtors.size && j < creditors.size) {
            val debtor = debtors[i]
            val creditor = creditors[j]

            val payment = debtor.balance.min(creditor.balance)
            if (payment > BigDecimal.ZERO) {
                transfers.add(Transfer(debtor.person, creditor.person, payment))
                debtor.balance -= payment
                creditor.balance -= payment
            }

            if (debtor.balance == BigDecimal.ZERO) i++
            if (creditor.balance == BigDecimal.ZERO) j++
        }

        return transfers
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SplitAndSettleSolution(
    onNavigateBack: () -> Unit
) {
    var totalAmountInput by remember { mutableStateOf("120.00") }
    var taxInput by remember { mutableStateOf("10.00") }
    var selectedTipPercent by remember { mutableIntStateOf(18) }
    var peopleCount by remember { mutableIntStateOf(3) }

    val totalAmount = totalAmountInput.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val tax = taxInput.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val tipAmount = totalAmount * BigDecimal(selectedTipPercent).divide(BigDecimal("100"))
    val grandTotal = totalAmount + tax + tipAmount

    val perPersonShares = remember(grandTotal, peopleCount) {
        if (peopleCount <= 0 || grandTotal <= BigDecimal.ZERO) emptyList()
        else {
            val cents = (grandTotal * BigDecimal("100")).setScale(0, RoundingMode.HALF_UP).toLong()
            val baseShareCents = cents / peopleCount
            val remainderCents = (cents % peopleCount).toInt()

            (0 until peopleCount).map { index ->
                val extra = if (index < remainderCents) 1 else 0
                BigDecimal(baseShareCents + extra).divide(BigDecimal("100"), 2, RoundingMode.HALF_UP)
            }
        }
    }

    val sumShares = perPersonShares.fold(BigDecimal.ZERO) { acc, d -> acc + d }
    val isBalanced = (sumShares == grandTotal.setScale(2, RoundingMode.HALF_UP))

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Split & Settle") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                OutlinedTextField(
                    value = totalAmountInput,
                    onValueChange = { totalAmountInput = it },
                    label = { Text("Bill Subtotal") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = taxInput,
                        onValueChange = { taxInput = it },
                        label = { Text("Tax") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Text("Tip Percentage", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0, 10, 15, 18, 20).forEach { pct ->
                        FilterChip(
                            selected = selectedTipPercent == pct,
                            onClick = { selectedTipPercent = pct },
                            label = { Text("$pct%") }
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Number of Guests", style = MaterialTheme.typography.titleMedium)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { if (peopleCount > 1) peopleCount-- }) {
                            Text("−", fontSize = 24.sp)
                        }
                        Text("$peopleCount", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        IconButton(onClick = { peopleCount++ }) {
                            Text("+", fontSize = 24.sp)
                        }
                    }
                }
            }

            item {
                BalanceStrip(
                    isBalanced = isBalanced,
                    message = if (isBalanced) "Totals match the bill exactly!" else "Shares differ from total by $${grandTotal - sumShares}"
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Grand Total: $${grandTotal.setScale(2, RoundingMode.HALF_UP)}", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("Tip: $${tipAmount.setScale(2, RoundingMode.HALF_UP)}", fontSize = 14.sp)
                    }
                }
            }

            item {
                Text("Per Person Breakdown", style = MaterialTheme.typography.titleMedium)
            }

            items(perPersonShares.indices.toList()) { index ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Guest ${index + 1}", fontWeight = FontWeight.Medium)
                        Text("$${perPersonShares[index]}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                }
            }
        }
    }
}

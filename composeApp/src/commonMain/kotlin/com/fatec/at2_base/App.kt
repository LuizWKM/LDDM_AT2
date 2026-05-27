package com.fatec.at2_base

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun App(baseUrl: String? = null) {
    MaterialTheme {
        val service = remember(baseUrl) {
            InventoryService(baseUrl = baseUrl ?: defaultBaseUrl())
        }
        val scope = rememberCoroutineScope()

        var items by remember { mutableStateOf<List<InventoryItem>>(emptyList()) }
        var isLoading by remember { mutableStateOf(false) }
        var message by remember { mutableStateOf<String?>(null) }

        var name by remember { mutableStateOf("") }
        var quantityText by remember { mutableStateOf("") }

        fun formatHeaderRow(): String {
            val idCell = "ID".padEnd(4)
            val nameCell = "NOME".padEnd(20)
            val qtyCell = "QTD".padStart(4)
            return "$idCell  $nameCell  $qtyCell"
        }

        fun formatItemRow(item: InventoryItem): String {
            val idCell = item.id.toString().padEnd(4)
            val nameCell = item.name.take(20).padEnd(20)
            val qtyCell = item.quantity.toString().padStart(4)
            return "$idCell  $nameCell  $qtyCell"
        }

        fun refresh() {
            scope.launch {
                isLoading = true
                message = null
                try {
                    items = service.listItems()
                } catch (e: Exception) {
                    message = "Erro ao carregar: ${e.message}"
                } finally {
                    isLoading = false
                }
            }
        }

        LaunchedEffect(Unit) {
            refresh()
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .statusBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {

            item {
                Text("Inventário", style = MaterialTheme.typography.headlineSmall)
            }

            if (isLoading) {
                item { Text("Carregando...") }
            }

            if (message != null) {
                item { Text(message!!) }
            }

            item {
                Text(
                    text = formatHeaderRow(),
                    style = MaterialTheme.typography.labelLarge,
                    fontFamily = FontFamily.Monospace,
                )
                HorizontalDivider()
            }

            if (!isLoading && items.isEmpty()) {
                item {
                    Text(
                        text = "Sem itens no inventário",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }

            items(items) { item ->
                Text(
                    text = formatItemRow(item),
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = FontFamily.Monospace,
                )
            }

            item {
                HorizontalDivider()
            }

            item {
                Spacer(Modifier.height(4.dp))
                Text("Novo item", style = MaterialTheme.typography.titleMedium)

                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome") },
                    singleLine = true,
                )

                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = quantityText,
                    onValueChange = { quantityText = it },
                    label = { Text("Quantidade") },
                    singleLine = true,
                )

                Button(
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading,
                    onClick = {
                        val trimmedName = name.trim()
                        val quantity = quantityText.trim().toIntOrNull()

                        if (trimmedName.isBlank()) {
                            message = "Informe um nome"
                            return@Button
                        }
                        if (quantity == null || quantity < 0) {
                            message = "Quantidade inválida"
                            return@Button
                        }

                        scope.launch {
                            isLoading = true
                            message = null
                            try {
                                service.addItem(trimmedName, quantity)
                                name = ""
                                quantityText = ""
                                message = "Item adicionado com sucesso"
                                items = service.listItems()
                            } catch (e: Exception) {
                                message = "Erro ao adicionar: ${e.message}"
                            } finally {
                                isLoading = false
                            }
                        }
                    },
                ) {
                    Text("Adicionar")
                }

            }
        }
    }
}
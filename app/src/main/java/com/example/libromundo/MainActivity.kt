package com.example.libromundo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight

import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    private val viewModel: BookViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LibroMundoTheme {
                BookStoreApp(viewModel)
            }
        }
    }
}

@Composable
fun CustomSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    snackbar: @Composable (SnackbarData) -> Unit = { CustomSnackbar(it) }
) {
    SnackbarHost(hostState, modifier, snackbar)
}

@Composable
fun CustomSnackbar(
    snackbarData: SnackbarData,
    modifier: Modifier = Modifier
) {
    // Color para Snackbars
    val message = snackbarData.visuals.message
    val containerColor = when {
        message.contains("¡Genial!") -> androidx.compose.ui.graphics.Color(0xFF4CAF50) // Verde
        message.contains("¡Excelente!") -> androidx.compose.ui.graphics.Color(0xFF2196F3) // Azul
        message.contains("¡Increíble!") -> androidx.compose.ui.graphics.Color(0xFFFFD700) // Dorado
        message.contains("No hay descuento") -> androidx.compose.ui.graphics.Color(0xFF808080) // Gris
        message.contains("Libro agregado") -> androidx.compose.ui.graphics.Color(0xFF4CAF50) // Verde para éxito
        message.contains("Carrito limpiado") -> androidx.compose.ui.graphics.Color(0xFF2196F3) // Azul para info
        message.contains("Libro eliminado") -> androidx.compose.ui.graphics.Color(0xFFFF9800) // Naranja para advertencia
        else -> MaterialTheme.colorScheme.inverseSurface
    }

    val contentColor = when (containerColor) {
        androidx.compose.ui.graphics.Color(0xFFFFD700) -> androidx.compose.ui.graphics.Color.Black // Texto negro para dorado
        else -> androidx.compose.ui.graphics.Color.White // Texto blanco para otros colores
    }

    Snackbar(
        modifier = modifier,
        containerColor = containerColor,
        contentColor = contentColor,
        action = snackbarData.visuals.actionLabel?.let { actionLabel ->
            @Composable {
                TextButton(
                    onClick = { snackbarData.performAction() }
                ) {
                    Text(
                        actionLabel,
                        color = contentColor
                    )
                }
            }
        }
    ) {
        Text(snackbarData.visuals.message)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookStoreApp(viewModel: BookViewModel) {
    var showSummaryDialog by remember { mutableStateOf(false) }

    // Estados Snackbars
    val snackbarHostState = remember { SnackbarHostState() }

    // Estados de Snackbar del ViewModel
    LaunchedEffect(key1 = viewModel.showSuccessSnackbar.value) {
        if (viewModel.showSuccessSnackbar.value) {
            snackbarHostState.showSnackbar(viewModel.snackbarMessage.value)
            viewModel.dismissSuccessSnackbar()
        }
    }

    LaunchedEffect(key1 = viewModel.showInfoSnackbar.value) {
        if (viewModel.showInfoSnackbar.value) {
            snackbarHostState.showSnackbar(viewModel.snackbarMessage.value)
            viewModel.dismissInfoSnackbar()
        }
    }

    LaunchedEffect(key1 = viewModel.showWarningSnackbar.value) {
        if (viewModel.showWarningSnackbar.value) {
            snackbarHostState.showSnackbar(viewModel.snackbarMessage.value)
            viewModel.dismissWarningSnackbar()
        }
    }

    LaunchedEffect(key1 = viewModel.showDiscountSnackbar.value) {
        if (viewModel.showDiscountSnackbar.value) {
            snackbarHostState.showSnackbar(viewModel.snackbarMessage.value)
            viewModel.dismissDiscountSnackbar()
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "LibroMundo",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                }
            )
        },
        floatingActionButton = {
            if (viewModel.showSummaryEnabled.value) {
                ExtendedFloatingActionButton(
                    onClick = {
                        showSummaryDialog = true
                    },
                    icon = { Icon(Icons.Default.ShoppingCart, "Resumen") },
                    text = { Text("MOSTRAR RESUMEN") }
                )
            }
        },
        snackbarHost = { CustomSnackbarHost(hostState = snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Formulario libros
            BookForm(viewModel)

            Spacer(modifier = Modifier.height(16.dp))

            // Lista libros
            BookList(viewModel)

            Spacer(modifier = Modifier.height(16.dp))

            // Botones
            ActionButtons(viewModel)

            // cálculos actuales
            CalculationSummary(viewModel)
        }


        if (viewModel.showErrorDialog.value) {
            ErrorDialog(viewModel.errorMessage.value) { viewModel.dismissError() }
        }

        if (showSummaryDialog) {
            SummaryDialog(viewModel) { showSummaryDialog = false }
        }

        if (viewModel.showClearDialog.value) {
            ClearCartDialog(viewModel)
        }

        if (viewModel.showDeleteDialog.value && viewModel.bookToDelete.value != null) {
            DeleteBookDialog(viewModel, viewModel.bookToDelete.value!!)
        }
    }
}

@Composable
fun ErrorDialog(message: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Error") },
        text = { Text(message) },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Aceptar")
            }
        }
    )
}

@Composable
fun SummaryDialog(viewModel: BookViewModel, onDismiss: () -> Unit) {
    val (discountMessage, colorValue) = viewModel.getDiscountMessage()
    val color = androidx.compose.ui.graphics.Color(colorValue)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Resumen de Compra") },
        text = {
            Column {
                Text("Subtotal: S/. ${"%.2f".format(viewModel.subtotal.value)}")
                Text("Descuento (${viewModel.discountPercentage.value}%): S/. ${"%.2f".format(viewModel.discount.value)}")
                Text("Total a pagar: S/. ${"%.2f".format(viewModel.total.value)}",
                    fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text(discountMessage, color = color)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Aceptar")
            }
        }
    )
}

@Composable
fun ClearCartDialog(viewModel: BookViewModel) {
    AlertDialog(
        onDismissRequest = { viewModel.dismissClearDialog() },
        title = { Text("Limpiar Carrito") },
        text = { Text("¿Está seguro de limpiar el carrito?") },
        confirmButton = {
            TextButton(
                onClick = { viewModel.clearCart() }
            ) {
                Text("Limpiar")
            }
        },
        dismissButton = {
            TextButton(onClick = { viewModel.dismissClearDialog() }) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
fun DeleteBookDialog(viewModel: BookViewModel, book: Book) {
    AlertDialog(
        onDismissRequest = { viewModel.dismissDeleteDialog() },
        title = { Text("Eliminar Libro") },
        text = { Text("¿Eliminar '${book.title}' del carrito?") },
        confirmButton = {
            TextButton(
                onClick = { viewModel.confirmDeleteBook() }
            ) {
                Text("Eliminar")
            }
        },
        dismissButton = {
            TextButton(onClick = { viewModel.dismissDeleteDialog() }) {
                Text("Cancelar")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookForm(viewModel: BookViewModel) {
    Card {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                "Agregar Libro",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            OutlinedTextField(
                value = viewModel.bookTitle.value,
                onValueChange = { viewModel.bookTitle.value = it },
                label = { Text("Título del libro *") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = viewModel.bookPrice.value,
                    onValueChange = { viewModel.bookPrice.value = it },
                    label = { Text("Precio (S/.) *") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    )
                )

                OutlinedTextField(
                    value = viewModel.bookQuantity.value,
                    onValueChange = { viewModel.bookQuantity.value = it },
                    label = { Text("Cantidad *") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Selector categoría
            var expanded by remember { mutableStateOf(false) }
            val categories = listOf("Ficción", "No Ficción", "Ciencia", "Historia", "Infantil", "Tecnología")

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = viewModel.selectedCategory.value,
                    onValueChange = {},
                    label = { Text("Categoría *") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    categories.forEach { category ->
                        DropdownMenuItem(
                            text = { Text(category) },
                            onClick = {
                                viewModel.selectedCategory.value = category
                                expanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { viewModel.addBookToCart() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Add, "Agregar")
                Spacer(modifier = Modifier.width(8.dp))
                Text("AGREGAR AL CARRITO")
            }
        }
    }
}

@Composable
fun BookList(viewModel: BookViewModel) {
    Card {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Text(
                "Carrito de Compras (${viewModel.books.size} libros)",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            if (viewModel.books.isEmpty()) {
                Text(
                    "No hay libros en el carrito",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 400.dp)
                ) {
                    items(viewModel.books) { book ->
                        BookItem(book, viewModel)
                    }
                }
            }
        }
    }
}

@Composable
fun BookItem(book: Book, viewModel: BookViewModel) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    book.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
                Text("Categoría: ${book.category}",
                    style = MaterialTheme.typography.bodySmall)
                Text("Precio: S/. ${"%.2f".format(book.price)}",
                    style = MaterialTheme.typography.bodySmall)
                Text("Cantidad: ${book.quantity}",
                    style = MaterialTheme.typography.bodySmall)
                Text(
                    "Subtotal: S/. ${"%.2f".format(book.subtotal)}",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            IconButton(
                onClick = { viewModel.requestDeleteBook(book) }
            ) {
                Icon(Icons.Default.Delete, "Eliminar", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
fun ActionButtons(viewModel: BookViewModel) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Button(
            onClick = { viewModel.calculateTotal() },
            modifier = Modifier.weight(1f)
        ) {
            Text("CALCULAR TOTAL")
        }

        OutlinedButton(
            onClick = { viewModel.showClearDialog.value = true },
            modifier = Modifier.weight(1f)
        ) {
            Text("LIMPIAR CARRITO")
        }
    }
}

@Composable
fun CalculationSummary(viewModel: BookViewModel) {
    if (viewModel.subtotal.value > 0) {
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    "Resumen de Cálculos",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Text("Subtotal: S/. ${"%.2f".format(viewModel.subtotal.value)}")
                Text("Descuento: ${viewModel.discountPercentage.value}%")
                Text("Total descuento: S/. ${"%.2f".format(viewModel.discount.value)}")
                Text(
                    "Total a pagar: S/. ${"%.2f".format(viewModel.total.value)}",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun LibroMundoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        content = content
    )
}
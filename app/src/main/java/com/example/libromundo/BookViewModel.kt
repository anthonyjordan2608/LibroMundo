package com.example.libromundo

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel

class BookViewModel : ViewModel() {

    // E carrito
    private val _books = mutableStateListOf<Book>()
    val books: List<Book> get() = _books

    // E entrada
    var bookTitle = mutableStateOf("")
        private set
    var bookPrice = mutableStateOf("")
        private set
    var bookQuantity = mutableStateOf("")
        private set
    var selectedCategory = mutableStateOf("")
        private set

    // E cálculos
    var subtotal = mutableStateOf(0.0)
        private set
    var discount = mutableStateOf(0.0)
        private set
    var total = mutableStateOf(0.0)
        private set
    var discountPercentage = mutableStateOf(0)
        private set

    var showSummaryEnabled = mutableStateOf(false)
        private set

    // E diálogos
    var showErrorDialog = mutableStateOf(false)
        private set
    var errorMessage = mutableStateOf("")
        private set
    var showClearDialog = mutableStateOf(false)
        private set
    var showDeleteDialog = mutableStateOf(false)
        private set
    var bookToDelete = mutableStateOf<Book?>(null)
        private set

    // E Snackbars
    var showSuccessSnackbar = mutableStateOf(false)
        private set
    var showInfoSnackbar = mutableStateOf(false)
        private set
    var showWarningSnackbar = mutableStateOf(false)
        private set
    var showDiscountSnackbar = mutableStateOf(false)
        private set

    var snackbarMessage = mutableStateOf("")
        private set
    var snackbarColor = mutableStateOf(0xFF6750A4L) // Color por defecto
        private set

    // Tabla descuentos
    private val discountTable = mapOf(
        1 to 0, 2 to 0, 3 to 10, 4 to 10,
        5 to 15, 6 to 15, 7 to 20, 8 to 20
    )

    fun addBookToCart() {
        // Validaciones
        when {
            bookTitle.value.isBlank() -> {
                showError("Por favor ingrese el título del libro")
                return
            }
            bookPrice.value.toDoubleOrNull() == null || bookPrice.value.toDouble() <= 0 -> {
                showError("El precio debe ser mayor a 0")
                return
            }
            bookQuantity.value.toIntOrNull() == null || bookQuantity.value.toInt() <= 0 -> {
                showError("La cantidad debe ser mayor a 0")
                return
            }
            selectedCategory.value.isBlank() -> {
                showError("Por favor seleccione una categoría")
                return
            }
        }

        val price = bookPrice.value.toDouble()
        val quantity = bookQuantity.value.toInt()
        val bookSubtotal = price * quantity

        val newBook = Book(
            id = _books.size + 1,
            title = bookTitle.value,
            price = price,
            quantity = quantity,
            category = selectedCategory.value,
            subtotal = bookSubtotal
        )

        _books.add(newBook)
        // Snackbar éxitoso
        showSuccessSnackbar("Libro agregado al carrito")

        // Limpiar campos
        bookTitle.value = ""
        bookPrice.value = ""
        bookQuantity.value = ""
    }

    fun calculateTotal() {
        if (_books.isEmpty()) {
            showError("No hay libros en el carrito")
            return
        }

        subtotal.value = _books.sumOf { it.subtotal }
        val totalBooks = _books.sumOf { it.quantity }

        discountPercentage.value = when {
            totalBooks >= 9 -> 20 // Más de 8 libros: 20%
            else -> discountTable[totalBooks] ?: 0
        }

        discount.value = subtotal.value * discountPercentage.value / 100
        total.value = subtotal.value - discount.value
        showSummaryEnabled.value = true

        showDiscountSnackbar()
    }

    fun clearCart() {
        _books.clear()
        resetCalculations()
        clearAllFields()
        showSummaryEnabled.value = false
        // Snackbar info
        showInfoSnackbar("Carrito limpiado")
    }

    fun requestDeleteBook(book: Book) {
        bookToDelete.value = book
        showDeleteDialog.value = true
    }

    fun confirmDeleteBook() {
        bookToDelete.value?.let { book ->
            _books.remove(book)
            // Snackbar advertencia
            showWarningSnackbar("Libro eliminado del carrito")

            if (_books.isNotEmpty()) {
                calculateTotal()
            } else {
                resetCalculations()
                showSummaryEnabled.value = false
            }
        }
        bookToDelete.value = null
        showDeleteDialog.value = false
    }

    private fun resetCalculations() {
        subtotal.value = 0.0
        discount.value = 0.0
        total.value = 0.0
        discountPercentage.value = 0
    }

    private fun clearAllFields() {
        bookTitle.value = ""
        bookPrice.value = ""
        bookQuantity.value = ""

    }

    private fun showError(message: String) {
        errorMessage.value = message
        showErrorDialog.value = true
    }

    // Métodos Snackbars
    private fun showSuccessSnackbar(message: String) {
        snackbarMessage.value = message
        snackbarColor.value = 0xFF4CAF50 // Verde
        showSuccessSnackbar.value = true
    }

    private fun showInfoSnackbar(message: String) {
        snackbarMessage.value = message
        snackbarColor.value = 0xFF2196F3 // Azul
        showInfoSnackbar.value = true
    }

    private fun showWarningSnackbar(message: String) {
        snackbarMessage.value = message
        snackbarColor.value = 0xFFFF9800 // Naranja/Ámbar
        showWarningSnackbar.value = true
    }

    private fun showDiscountSnackbar() {
        val (message, color) = getDiscountMessage()
        snackbarMessage.value = message
        snackbarColor.value = color
        showDiscountSnackbar.value = true
    }

    // Métodos ocultar Snackbars
    fun dismissSuccessSnackbar() {
        showSuccessSnackbar.value = false
    }

    fun dismissInfoSnackbar() {
        showInfoSnackbar.value = false
    }

    fun dismissWarningSnackbar() {
        showWarningSnackbar.value = false
    }

    fun dismissDiscountSnackbar() {
        showDiscountSnackbar.value = false
    }

    fun getDiscountMessage(): Pair<String, Long> {
        return when (discountPercentage.value) {
            0 -> Pair("No hay descuento aplicado", 0xFF808080) // Gris
            10 -> Pair("¡Genial! Ahorraste S/. ${"%.2f".format(discount.value)}", 0xFF4CAF50) // Verde
            15 -> Pair("¡Excelente! Ahorraste S/. ${"%.2f".format(discount.value)}", 0xFF2196F3) // Azul
            20 -> Pair("¡Increíble! Ahorraste S/. ${"%.2f".format(discount.value)}", 0xFFFFD700) // Dorado
            else -> Pair("No hay descuento aplicado", 0xFF808080)
        }
    }

    fun dismissError() {
        showErrorDialog.value = false
    }

    fun dismissClearDialog() {
        showClearDialog.value = false
    }

    fun dismissDeleteDialog() {
        showDeleteDialog.value = false
        bookToDelete.value = null
    }
}
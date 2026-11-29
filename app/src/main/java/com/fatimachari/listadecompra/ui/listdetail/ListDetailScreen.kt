package com.fatimachari.listadecompra.ui.listdetail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fatimachari.listadecompra.data.ShoppingRepository
import com.fatimachari.listadecompra.models.Category
import com.fatimachari.listadecompra.models.Product
import com.fatimachari.listadecompra.ui.theme.*
import com.fatimachari.listadecompra.util.CategoriaAutomatica

@Composable
fun ListDetailScreen(
    listId: String,
    onBack: () -> Unit
) {
    val repository = remember { ShoppingRepository() }

    val categories = remember { mutableStateListOf<Category>() }
    val products = remember { mutableStateListOf<Product>() }

    var nombreLista by remember { mutableStateOf("") }

    var expandedCategories by remember {
        mutableStateOf(setOf<String>())
    }

    var showDialog by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    var selectedCategoryId by remember { mutableStateOf("") }
    var editingProduct by remember { mutableStateOf<Product?>(null) }
    var categoriaManual by remember { mutableStateOf(false) }

    var showCategoryDialog by remember { mutableStateOf(false) }
    var categoryName by remember { mutableStateOf("") }
    var categoryError by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<Category?>(null) }
    var categoryToDelete by remember { mutableStateOf<Category?>(null) }

    DisposableEffect(listId) {

        val categoriesListener = repository.listenCategories(listId) {
            categories.clear()
            categories.addAll(it)
        }

        val productsListener = repository.listenProducts(listId) {
            products.clear()
            products.addAll(it)
        }

        val nameListener = repository.listenListName(listId) {
            nombreLista = it
        }

        onDispose {
            categoriesListener.remove()
            productsListener.remove()
            nameListener.remove()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fondo)
            .statusBarsPadding()
    ) {

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {

            val comprados = products.count { it.completed }

            ListHeader(
                nombreLista = nombreLista,
                comprados = comprados,
                total = products.size,
                onBack = onBack
            )

            if (categories.isEmpty()) {
                EmptyCategories()
            }

            categories.forEachIndexed { index, category ->

                val color = when (index % 4) {
                    0 -> Color(0xFFD9E8DC)
                    1 -> Color(0xFFEADFC2)
                    2 -> Color(0xFFCCE2D6)
                    else -> Color(0xFFE6D9CF)
                }

                val isExpanded = category.id in expandedCategories

                CategoryItem(
                    category = category,
                    color = color,
                    isExpanded = isExpanded,
                    productCount = products.count {
                        it.categoryId == category.id
                    },
                    onToggle = {
                        if (isExpanded) {
                            expandedCategories =
                                expandedCategories - category.id
                        } else {
                            expandedCategories =
                                expandedCategories + category.id
                        }
                    },
                    onEdit = {
                        editingCategory = category
                        categoryName = category.name
                        categoryError = false
                        showCategoryDialog = true
                    },
                    onDelete = {
                        categoryToDelete = category
                    }
                )

                if (isExpanded) {

                    products
                        .filter { it.categoryId == category.id }
                        .forEach { product ->

                            ProductItem(
                                product = product,
                                onCheck = {
                                    repository.saveProduct(
                                        listId,
                                        product.copy(
                                            completed = !product.completed
                                        )
                                    )
                                },
                                onEdit = {
                                    editingProduct = product
                                    categoriaManual = true
                                    newName = product.name
                                    selectedCategoryId = product.categoryId
                                    error = false
                                    showDialog = true
                                },
                                onDelete = {
                                    repository.deleteProduct(
                                        listId,
                                        product.id
                                    )
                                }
                            )
                        }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Fondo)
                .navigationBarsPadding()
                .padding(16.dp)
        ) {

            Button(
                onClick = {
                    editingProduct = null
                    categoriaManual = false
                    newName = ""

                    if (categories.isNotEmpty()) {
                        selectedCategoryId = categories[0].id
                    } else {
                        selectedCategoryId = ""
                    }

                    error = false
                    showDialog = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Principal
                )
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Añadir producto")
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = {
                    editingCategory = null
                    categoryName = ""
                    categoryError = false
                    showCategoryDialog = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Principal
                )
            ) {
                Text("Nueva categoría")
            }
        }
    }

    if (showCategoryDialog) {

        CategoryDialog(
            name = categoryName,
            error = categoryError,
            isEditing = editingCategory != null,
            onNameChange = {
                categoryName = it
                categoryError = false
            },
            onSave = {

                if (categoryName.isBlank()) {
                    categoryError = true
                } else {

                    val category = editingCategory

                    if (category == null) {
                        repository.saveCategory(
                            listId,
                            Category(name = categoryName.trim())
                        )
                    } else {
                        repository.saveCategory(
                            listId,
                            category.copy(name = categoryName.trim())
                        )
                    }

                    showCategoryDialog = false
                    categoryName = ""
                }
            },
            onDismiss = {
                showCategoryDialog = false
            }
        )
    }

    val category = categoryToDelete

    if (category != null) {

        DeleteCategoryDialog(
            categoryName = category.name,
            onConfirm = {

                val productIds = mutableListOf<String>()

                for (product in products) {
                    if (product.categoryId == category.id) {
                        productIds.add(product.id)
                    }
                }

                repository.deleteCategory(
                    listId,
                    category.id,
                    productIds
                )

                expandedCategories =
                    expandedCategories - category.id

                categoryToDelete = null
            },
            onDismiss = {
                categoryToDelete = null
            }
        )
    }

    if (showDialog) {

        ProductDialog(
            name = newName,
            error = error,
            categories = categories,
            selectedCategoryId = selectedCategoryId,
            isEditing = editingProduct != null,
            categoriaManual = categoriaManual,
            onNameChange = { name ->

                newName = name
                error = false

                if (editingProduct == null && !categoriaManual) {

                    val sugerida = CategoriaAutomatica.sugerir(name)
                    var categoriaEncontrada: Category? = null

                    if (sugerida != null) {
                        for (category in categories) {
                            if (
                                CategoriaAutomatica.coincide(
                                    category.name,
                                    sugerida
                                )
                            ) {
                                categoriaEncontrada = category
                                break
                            }
                        }
                    }

                    if (categoriaEncontrada != null) {
                        selectedCategoryId = categoriaEncontrada.id
                    } else if (sugerida != null) {
                        selectedCategoryId = ""
                    } else if (categories.isNotEmpty()) {
                        selectedCategoryId = categories[0].id
                    } else {
                        selectedCategoryId = ""
                    }
                }
            },
            onCategorySelected = { id ->
                categoriaManual = true
                selectedCategoryId = id
            },
            onSave = {

                if (newName.isBlank()) {
                    error = true
                } else {

                    val editing = editingProduct

                    if (editing == null) {

                        var categoryId = selectedCategoryId

                        var sugerida: String? = null

                        if (!categoriaManual) {
                            sugerida = CategoriaAutomatica.sugerir(newName)
                        }

                        if (sugerida != null) {

                            var categoriaEncontrada: Category? = null

                            for (category in categories) {
                                if (
                                    CategoriaAutomatica.coincide(
                                        category.name,
                                        sugerida
                                    )
                                ) {
                                    categoriaEncontrada = category
                                    break
                                }
                            }

                            if (categoriaEncontrada != null) {
                                categoryId = categoriaEncontrada.id
                            } else {
                                categoryId = repository.saveCategory(
                                    listId,
                                    Category(name = sugerida)
                                )
                            }

                        } else if (categoryId == "") {

                            categoryId = repository.saveCategory(
                                listId,
                                Category(name = "Otros")
                            )
                        }

                        repository.saveProduct(
                            listId,
                            Product(
                                name = newName.trim(),
                                categoryId = categoryId
                            )
                        )

                        expandedCategories =
                            expandedCategories + categoryId

                    } else {

                        repository.saveProduct(
                            listId,
                            editing.copy(
                                name = newName.trim(),
                                categoryId = selectedCategoryId
                            )
                        )
                    }

                    newName = ""
                    showDialog = false
                }
            },
            onDismiss = {
                showDialog = false
            }
        )
    }
}

@Composable
private fun ListHeader(
    nombreLista: String,
    comprados: Int,
    total: Int,
    onBack: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {

        IconButton(
            onClick = onBack,
            modifier = Modifier.background(
                Color.White,
                CircleShape
            )
        ) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Volver",
                tint = Principal
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column {
            Text(
                text = nombreLista,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Texto
            )

            Text(
                text = "$comprados de $total comprados",
                fontSize = 13.sp,
                color = Gris
            )
        }
    }

    if (total > 0) {

        Spacer(modifier = Modifier.height(16.dp))

        LinearProgressIndicator(
            progress = { comprados.toFloat() / total },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50.dp)),
            color = Principal,
            trackColor = Borde
        )
    }

    Spacer(modifier = Modifier.height(12.dp))
}

@Composable
private fun EmptyCategories() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Icon(
            Icons.Default.List,
            contentDescription = null,
            tint = Principal,
            modifier = Modifier.size(56.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            "Todavía no hay categorías",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Texto
        )

        Text(
            "Añade un producto y su categoría se crea sola",
            color = Gris
        )
    }
}

@Composable
private fun CategoryItem(
    category: Category,
    color: Color,
    isExpanded: Boolean,
    productCount: Int,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var menuAbierto by remember {
        mutableStateOf(false)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Surface(
            modifier = Modifier
                .weight(1f)
                .clickable { onToggle() },
            shape = RoundedCornerShape(50.dp),
            color = color
        ) {

            Row(
                modifier = Modifier.padding(
                    horizontal = 16.dp,
                    vertical = 12.dp
                ),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = category.name,
                    color = Texto,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = productCount.toString(),
                    color = Texto,
                    fontSize = 13.sp
                )

                Icon(
                    if (isExpanded) {
                        Icons.Default.KeyboardArrowUp
                    } else {
                        Icons.Default.KeyboardArrowDown
                    },
                    contentDescription = null,
                    tint = Texto
                )
            }
        }

        Box {
            IconButton(
                onClick = { menuAbierto = true }
            ) {
                Icon(
                    Icons.Default.MoreVert,
                    contentDescription = "Opciones",
                    tint = Principal
                )
            }

            DropdownMenu(
                expanded = menuAbierto,
                onDismissRequest = { menuAbierto = false }
            ) {

                DropdownMenuItem(
                    text = { Text("Editar") },
                    leadingIcon = {
                        Icon(Icons.Default.Edit, contentDescription = null)
                    },
                    onClick = {
                        onEdit()
                        menuAbierto = false
                    }
                )

                DropdownMenuItem(
                    text = { Text("Eliminar") },
                    leadingIcon = {
                        Icon(Icons.Default.Delete, contentDescription = null)
                    },
                    onClick = {
                        onDelete()
                        menuAbierto = false
                    }
                )
            }
        }
    }
}

@Composable
private fun ProductItem(
    product: Product,
    onCheck: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var menuAbierto by remember {
        mutableStateOf(false)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                bottom = 8.dp,
                top = 6.dp
            ),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 12.dp,
                    vertical = 8.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(25.dp)
                    .background(
                        if (product.completed) Principal else Color.Transparent,
                        CircleShape
                    )
                    .border(
                        width = 1.5.dp,
                        color = if (product.completed) Principal else Gris,
                        shape = CircleShape
                    )
                    .clickable { onCheck() },
                contentAlignment = Alignment.Center
            ) {
                if (product.completed) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = "Comprado",
                        tint = Color.White,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }

            Text(
                text = product.name,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp),
                color = if (product.completed) Gris else Texto,
                textDecoration = if (product.completed) {
                    TextDecoration.LineThrough
                } else {
                    null
                }
            )

            Box {
                IconButton(
                    onClick = { menuAbierto = true }
                ) {
                    Icon(
                        Icons.Default.MoreVert,
                        contentDescription = "Opciones",
                        tint = Principal
                    )
                }

                DropdownMenu(
                    expanded = menuAbierto,
                    onDismissRequest = { menuAbierto = false }
                ) {

                    DropdownMenuItem(
                        text = { Text("Editar") },
                        leadingIcon = {
                            Icon(Icons.Default.Edit, contentDescription = null)
                        },
                        onClick = {
                            onEdit()
                            menuAbierto = false
                        }
                    )

                    DropdownMenuItem(
                        text = { Text("Eliminar") },
                        leadingIcon = {
                            Icon(Icons.Default.Delete, contentDescription = null)
                        },
                        onClick = {
                            onDelete()
                            menuAbierto = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryDialog(
    name: String,
    error: Boolean,
    isEditing: Boolean,
    onNameChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (isEditing) {
                    "Editar categoría"
                } else {
                    "Nueva categoría"
                }
            )
        },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                label = { Text("Nombre de la categoría") },
                isError = error,
                supportingText = {
                    if (error) {
                        Text("El nombre no puede estar vacío")
                    }
                }
            )
        },
        confirmButton = {
            Button(onClick = onSave) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        },
        containerColor = Fondo
    )
}

@Composable
private fun DeleteCategoryDialog(
    categoryName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Eliminar categoría")
        },
        text = {
            Text(
                "¿Seguro que quieres eliminar \"$categoryName\"? " +
                        "También se eliminarán todos sus productos."
            )
        },
        confirmButton = {
            Button(onClick = onConfirm) {
                Text("Eliminar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        },
        containerColor = Fondo
    )
}

@Composable
private fun ProductDialog(
    name: String,
    error: Boolean,
    categories: List<Category>,
    selectedCategoryId: String,
    isEditing: Boolean,
    categoriaManual: Boolean,
    onNameChange: (String) -> Unit,
    onCategorySelected: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
    var sugerida: String? = null

    if (!isEditing && !categoriaManual && name.isNotBlank()) {
        sugerida = CategoriaAutomatica.sugerir(name)
    }

    var categoriaExistente: Category? = null

    if (sugerida != null) {
        for (category in categories) {
            if (
                CategoriaAutomatica.coincide(
                    category.name,
                    sugerida
                )
            ) {
                categoriaExistente = category
                break
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (isEditing) {
                    "Editar producto"
                } else {
                    "Añadir producto"
                }
            )
        },
        text = {
            Column {

                OutlinedTextField(
                    value = name,
                    onValueChange = onNameChange,
                    label = { Text("Nombre del producto") },
                    isError = error,
                    supportingText = {
                        if (error) {
                            Text("El nombre no puede estar vacío")
                        }
                    }
                )

                if (sugerida != null) {

                    Text(
                        text = if (categoriaExistente != null) {
                            "Categoría automática: «${categoriaExistente.name}»"
                        } else {
                            "Se creará la categoría «$sugerida»"
                        },
                        color = Principal,
                        fontSize = 13.sp
                    )
                }

                Text(
                    "Categoría",
                    modifier = Modifier.padding(top = 16.dp)
                )

                categories.forEach { category ->

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        RadioButton(
                            selected = selectedCategoryId == category.id,
                            onClick = {
                                onCategorySelected(category.id)
                            }
                        )

                        Text(category.name)
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onSave) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        },
        containerColor = Fondo
    )
}
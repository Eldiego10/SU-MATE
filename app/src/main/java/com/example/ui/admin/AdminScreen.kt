package com.example.ui.admin

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.data.ComercioMetrica
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBanner
import com.example.ui.components.FidelizaTopBar
import com.example.ui.components.StatusPill
import com.example.ui.components.SupabaseConfigBanner
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMintContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.util.Formatters

@Composable
fun AdminScreen(
    onBack: () -> Unit,
    viewModel: AdminViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showCreateDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            FidelizaTopBar(
                title = "Panel Super-Admin",
                subtitle = if (state.isAuthenticated) "Gestión de comercios" else "Acceso protegido",
                onBack = onBack,
                actions = {
                    if (state.isAuthenticated) {
                        IconButton(
                            onClick = { viewModel.cargarMetricas() },
                            modifier = Modifier.testTag("admin_refresh_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = stringResource(R.string.cd_refresh),
                            )
                        }
                        IconButton(
                            onClick = { viewModel.cerrarSesion() },
                            modifier = Modifier.testTag("admin_logout_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = stringResource(R.string.cd_logout),
                            )
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            if (!state.isAuthenticated) {
                AdminLoginContent(
                    isConfigured = state.isConfigured,
                    error = state.error,
                    onSubmit = { viewModel.validarClaveMaestra(it) },
                )
            } else {
                AdminDashboardContent(
                    state = state,
                    onOpenCreate = { showCreateDialog = true },
                    onToggleActivo = { viewModel.toggleComercioActivo(it.comercio) },
                    onRetry = { viewModel.cargarMetricas() },
                )
            }
        }
    }

    if (showCreateDialog) {
        CreateComercioDialog(
            isWorking = state.isWorking,
            onDismiss = { showCreateDialog = false },
            onCreate = { nombre, rubro, regla, clave ->
                viewModel.crearComercio(nombre, rubro, regla, clave) {
                    showCreateDialog = false
                }
            },
        )
    }
}

@Composable
private fun AdminLoginContent(
    isConfigured: Boolean,
    error: String?,
    onSubmit: (String) -> Unit,
) {
    var clave by rememberSaveable { mutableStateOf("") }
    var visible by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 520.dp),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            if (!isConfigured) {
                SupabaseConfigBanner()
                Spacer(modifier = Modifier.height(12.dp))
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(EmeraldMintContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AdminPanelSettings,
                                contentDescription = null,
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                        Column {
                            Text(
                                text = "Clave maestra",
                                style = MaterialTheme.typography.headlineMedium,
                            )
                            Text(
                                text = "Solo para administración global de Fideliza",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    OutlinedTextField(
                        value = clave,
                        onValueChange = { clave = it },
                        label = { Text("Contraseña de Super-Admin") },
                        leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                        trailingIcon = {
                            IconButton(onClick = { visible = !visible }) {
                                Icon(
                                    imageVector = if (visible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = if (visible) "Ocultar clave" else "Mostrar clave",
                                )
                            }
                        },
                        singleLine = true,
                        visualTransformation = if (visible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(onDone = { onSubmit(clave) }),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_clave_input"),
                    )

                    AnimatedVisibility(visible = !error.isNullOrBlank()) {
                        ErrorBanner(message = error.orEmpty())
                    }

                    Button(
                        onClick = { onSubmit(clave) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("admin_ingresar_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    ) {
                        Text(
                            text = "Ingresar al Panel",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminDashboardContent(
    state: AdminUiState,
    onOpenCreate: () -> Unit,
    onToggleActivo: (ComercioMetrica) -> Unit,
    onRetry: () -> Unit,
) {
    val totalComercios = state.metricas.size
    val totalActivos = state.metricas.count { it.comercio.activo }
    val totalClientes = state.metricas.sumOf { it.totalClientes }
    val totalPuntos = state.metricas.sumOf { it.totalPuntosEntregados }

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (!state.isConfigured) {
            item { SupabaseConfigBanner() }
        }
        if (!state.error.isNullOrBlank()) {
            item { ErrorBanner(message = state.error, onRetry = onRetry) }
        }
        if (!state.successMessage.isNullOrBlank()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = EmeraldMintContainer,
                    border = BorderStroke(1.dp, EmeraldBright.copy(alpha = 0.5f)),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldPrimary)
                        Text(
                            text = state.successMessage,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = EmeraldDeep,
                        )
                    }
                }
            }
        }

        // KPI globales
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MetricTile(
                    label = "Comercios",
                    value = "$totalActivos/$totalComercios",
                    modifier = Modifier.weight(1f),
                )
                MetricTile(
                    label = "Clientes",
                    value = Formatters.formatPuntos(totalClientes),
                    modifier = Modifier.weight(1f),
                )
                MetricTile(
                    label = "Pts entregados",
                    value = Formatters.formatPuntos(totalPuntos),
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Encabezado + botón Nuevo comercio
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Comercios",
                    style = MaterialTheme.typography.headlineMedium,
                )
                Button(
                    onClick = onOpenCreate,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("admin_nuevo_comercio_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Alta comercio")
                }
            }
        }

        if (state.isLoading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = EmeraldPrimary)
                }
            }
        } else if (state.metricas.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.Storefront,
                    title = "No hay comercios cargados",
                    description = "Dá de alta tu primer local para empezar a sumar clientes y puntos en Fideliza.",
                    actionLabel = "Dar de alta comercio",
                    onAction = onOpenCreate,
                )
            }
        } else {
            items(state.metricas, key = { it.comercio.id }) { metrica ->
                AdminComercioCard(
                    metrica = metrica,
                    onToggleActivo = { onToggleActivo(metrica) },
                )
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontFeatureSettings = "tnum",
                ),
                color = EmeraldPrimary,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun AdminComercioCard(
    metrica: ComercioMetrica,
    onToggleActivo: () -> Unit,
) {
    val comercio = metrica.comercio
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (comercio.activo) EmeraldMintContainer
                            else MaterialTheme.colorScheme.surfaceVariant
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Storefront,
                        contentDescription = null,
                        tint = if (comercio.activo) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = comercio.nombre,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    )
                    Text(
                        text = "${comercio.rubro} · ${Formatters.formatReglaLegible(comercio.reglaPuntos)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = comercio.activo,
                    onCheckedChange = { onToggleActivo() },
                    modifier = Modifier.testTag("admin_comercio_switch_${comercio.id}"),
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = EmeraldPrimary,
                    ),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StatusPill(
                    text = if (comercio.activo) "Activo" else "Pausado",
                    containerColor = if (comercio.activo) EmeraldMintContainer else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (comercio.activo) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                StatusPill(
                    text = "${metrica.totalClientes} clientes",
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    icon = Icons.Rounded.Groups,
                )
                StatusPill(
                    text = "${Formatters.formatPuntos(metrica.totalPuntosEntregados)} pts",
                    containerColor = EmeraldMintContainer,
                    contentColor = EmeraldDeep,
                    icon = Icons.Rounded.Stars,
                )
            }
        }
    }
}

@Composable
private fun CreateComercioDialog(
    isWorking: Boolean,
    onDismiss: () -> Unit,
    onCreate: (String, String, String, String) -> Unit,
) {
    var nombre by remember { mutableStateOf("") }
    var rubro by remember { mutableStateOf("") }
    var regla by remember { mutableStateOf("0.01") }
    var claveAdmin by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "Alta de comercio",
                    style = MaterialTheme.typography.headlineMedium,
                )
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre del local") },
                    placeholder = { Text("Ej: Panadería El Sol") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_nuevo_nombre_input"),
                )
                OutlinedTextField(
                    value = rubro,
                    onValueChange = { rubro = it },
                    label = { Text("Rubro") },
                    placeholder = { Text("Ej: Cafetería, Indumentaria") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_nuevo_rubro_input"),
                )
                OutlinedTextField(
                    value = regla,
                    onValueChange = { regla = it.replace(',', '.') },
                    label = { Text("Puntos por $1 gastado (regla_puntos)") },
                    supportingText = {
                        val r = regla.toDoubleOrNull() ?: 0.0
                        Text(Formatters.formatReglaLegible(r))
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_nuevo_regla_input"),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FilterChip(
                        selected = regla == "0.01",
                        onClick = { regla = "0.01" },
                        label = { Text("1/$100") },
                    )
                    FilterChip(
                        selected = regla == "0.02",
                        onClick = { regla = "0.02" },
                        label = { Text("1/$50") },
                    )
                    FilterChip(
                        selected = regla == "0.1",
                        onClick = { regla = "0.1" },
                        label = { Text("1/$10") },
                    )
                }
                OutlinedTextField(
                    value = claveAdmin,
                    onValueChange = { claveAdmin = it },
                    label = { Text("Clave de acceso (clave_admin)") },
                    placeholder = { Text("Ej: elsol2026") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_nuevo_clave_input"),
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancelar") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onCreate(nombre, rubro, regla, claveAdmin) },
                        enabled = !isWorking,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        modifier = Modifier.testTag("admin_guardar_comercio_button"),
                    ) {
                        Text("Crear comercio")
                    }
                }
            }
        }
    }
}

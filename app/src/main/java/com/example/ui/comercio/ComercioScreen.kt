package com.example.ui.comercio

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.data.Comercio
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBanner
import com.example.ui.components.FidelizaLogoMark
import com.example.ui.components.FidelizaTopBar
import com.example.ui.components.QrScannerDialog
import com.example.ui.components.SupabaseConfigBanner
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMintContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.util.Formatters

@Composable
fun ComercioScreen(
    onBack: () -> Unit,
    viewModel: ComercioViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showScanner by remember { mutableStateOf(false) }
    var showQuickClientDialog by remember { mutableStateOf(false) }
    var showCreatePremioDialog by remember { mutableStateOf(false) }

    val comercio = state.comercioAutenticado

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            FidelizaTopBar(
                title = comercio?.nombre ?: "Soy Comercio",
                subtitle = comercio?.let { "${it.rubro} · ${Formatters.formatReglaLegible(it.reglaPuntos)}" },
                onBack = onBack,
                actions = {
                    if (comercio != null) {
                        IconButton(
                            onClick = {
                                when (state.tabActual) {
                                    ComercioTab.ESCANEAR -> viewModel.cargarPremios()
                                    ComercioTab.PREMIOS -> viewModel.cargarPremios()
                                    ComercioTab.MOVIMIENTOS -> viewModel.cargarMovimientos()
                                }
                            },
                            modifier = Modifier.testTag("comercio_refresh_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = stringResource(R.string.cd_refresh),
                            )
                        }
                        IconButton(
                            onClick = { viewModel.cerrarSesion() },
                            modifier = Modifier.testTag("comercio_logout_button"),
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
        bottomBar = {
            if (comercio != null) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                ) {
                    NavigationBarItem(
                        selected = state.tabActual == ComercioTab.ESCANEAR,
                        onClick = { viewModel.cambiarTab(ComercioTab.ESCANEAR) },
                        icon = { Icon(Icons.Rounded.QrCodeScanner, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_scan)) },
                        modifier = Modifier.testTag("comercio_tab_escanear"),
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = EmeraldDeep,
                            selectedTextColor = EmeraldPrimary,
                            indicatorColor = EmeraldMintContainer,
                        ),
                    )
                    NavigationBarItem(
                        selected = state.tabActual == ComercioTab.PREMIOS,
                        onClick = { viewModel.cambiarTab(ComercioTab.PREMIOS) },
                        icon = { Icon(Icons.Rounded.CardGiftcard, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_rewards)) },
                        modifier = Modifier.testTag("comercio_tab_premios"),
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = EmeraldDeep,
                            selectedTextColor = EmeraldPrimary,
                            indicatorColor = EmeraldMintContainer,
                        ),
                    )
                    NavigationBarItem(
                        selected = state.tabActual == ComercioTab.MOVIMIENTOS,
                        onClick = { viewModel.cambiarTab(ComercioTab.MOVIMIENTOS) },
                        icon = { Icon(Icons.Rounded.History, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_movements)) },
                        modifier = Modifier.testTag("comercio_tab_movimientos"),
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = EmeraldDeep,
                            selectedTextColor = EmeraldPrimary,
                            indicatorColor = EmeraldMintContainer,
                        ),
                    )
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            if (comercio == null) {
                ComercioLoginContent(
                    state = state,
                    onSelectComercio = { viewModel.seleccionarComercioLogin(it) },
                    onSubmit = { viewModel.ingresarComercio(it) },
                    onRetry = { viewModel.cargarComerciosActivos() },
                )
            } else {
                when (state.tabActual) {
                    ComercioTab.ESCANEAR -> ComercioEscanearTab(
                        comercio = comercio,
                        state = state,
                        onOpenScanner = { showScanner = true },
                        onOpenQuickClient = { showQuickClientDialog = true },
                        onSearchQueryChange = { viewModel.onSearchQueryChanged(it) },
                        onSelectCliente = { viewModel.seleccionarCliente(it) },
                        onClearCliente = { viewModel.limpiarClienteSeleccionado() },
                        onMontoChange = { viewModel.onMontoChanged(it) },
                        onSumarPuntos = { viewModel.sumarPuntos() },
                        onCanjearPremio = { viewModel.canjearPremio(it) },
                    )
                    ComercioTab.PREMIOS -> ComercioPremiosTab(
                        state = state,
                        onOpenCreate = { showCreatePremioDialog = true },
                        onToggleActivo = { viewModel.togglePremioActivo(it) },
                    )
                    ComercioTab.MOVIMIENTOS -> ComercioMovimientosTab(
                        state = state,
                        onRefresh = { viewModel.cargarMovimientos() },
                    )
                }
            }
        }
    }

    if (showScanner) {
        QrScannerDialog(
            onDismiss = { showScanner = false },
            onQrScanned = { rawId ->
                showScanner = false
                viewModel.onQrEscaneado(rawId)
            },
        )
    }

    if (showQuickClientDialog) {
        QuickClientDialog(
            isWorking = state.isWorking,
            onDismiss = { showQuickClientDialog = false },
            onCreate = { nombre, telefono ->
                viewModel.crearClienteRapido(nombre, telefono) {
                    showQuickClientDialog = false
                }
            },
        )
    }

    if (showCreatePremioDialog) {
        CreatePremioDialog(
            isWorking = state.isWorking,
            onDismiss = { showCreatePremioDialog = false },
            onCreate = { nombre, desc, pts ->
                viewModel.crearPremio(nombre, desc, pts) {
                    showCreatePremioDialog = false
                }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ComercioLoginContent(
    state: ComercioUiState,
    onSelectComercio: (Comercio) -> Unit,
    onSubmit: (String) -> Unit,
    onRetry: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    var clave by rememberSaveable { mutableStateOf("") }
    var claveVisible by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 520.dp),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            if (!state.isConfigured) {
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
                        FidelizaLogoMark(size = 44.dp)
                        Column {
                            Text(
                                text = "Acceso Comercio",
                                style = MaterialTheme.typography.headlineMedium,
                            )
                            Text(
                                text = "Elegí tu local e ingresá tu clave",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    if (state.isLoading) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(color = EmeraldPrimary)
                        }
                    } else if (state.comerciosActivos.isEmpty()) {
                        EmptyStateCard(
                            icon = Icons.Rounded.Storefront,
                            title = "Sin comercios activos",
                            description = "Pedile al administrador que dé de alta o active tu comercio desde el Panel Super-Admin.",
                            actionLabel = "Actualizar",
                            onAction = onRetry,
                        )
                    } else {
                        ExposedDropdownMenuBox(
                            expanded = expanded,
                            onExpandedChange = { expanded = it },
                        ) {
                            OutlinedTextField(
                                value = state.comercioLoginSeleccionado?.let {
                                    "${it.nombre} · ${it.rubro}"
                                } ?: "Seleccioná tu comercio",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Tu comercio") },
                                leadingIcon = {
                                    Icon(
                                        Icons.Rounded.Storefront,
                                        contentDescription = null,
                                        tint = EmeraldPrimary,
                                    )
                                },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .testTag("comercio_login_dropdown"),
                            )
                            ExposedDropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false },
                            ) {
                                state.comerciosActivos.forEach { item ->
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(item.nombre, style = MaterialTheme.typography.titleMedium)
                                                Text(
                                                    item.rubro,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                        },
                                        onClick = {
                                            expanded = false
                                            onSelectComercio(item)
                                        },
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = clave,
                            onValueChange = { clave = it },
                            label = { Text("Clave de acceso (clave_admin)") },
                            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                            trailingIcon = {
                                IconButton(onClick = { claveVisible = !claveVisible }) {
                                    Icon(
                                        imageVector = if (claveVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = if (claveVisible) "Ocultar clave" else "Mostrar clave",
                                    )
                                }
                            },
                            singleLine = true,
                            visualTransformation = if (claveVisible) {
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
                                .testTag("comercio_clave_input"),
                        )

                        Button(
                            onClick = { onSubmit(clave) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("comercio_ingresar_button"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        ) {
                            Text(
                                text = "Entrar al panel",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                        }
                    }

                    AnimatedVisibility(visible = !state.error.isNullOrBlank()) {
                        ErrorBanner(message = state.error.orEmpty())
                    }
                }
            }
        }
    }
}

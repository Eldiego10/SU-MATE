package com.example.ui.cliente

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.data.Cliente
import com.example.data.Comercio
import com.example.data.Premio
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBanner
import com.example.ui.components.FidelizaLogoMark
import com.example.ui.components.FidelizaTopBar
import com.example.ui.components.StatusPill
import com.example.ui.components.SupabaseConfigBanner
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberDarkInk
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMintContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.util.Formatters
import com.example.util.QrGenerator

@Composable
fun ClienteScreen(
    onBack: () -> Unit,
    viewModel: ClienteViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showQrFullscreen by remember { mutableStateOf(false) }
    var premioDetalle by remember { mutableStateOf<Premio?>(null) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            FidelizaTopBar(
                title = if (state.cliente == null) "Soy Cliente" else "Mi Tarjeta Fideliza",
                subtitle = state.cliente?.telefono,
                onBack = onBack,
                actions = {
                    if (state.cliente != null) {
                        IconButton(
                            onClick = { viewModel.refrescar() },
                            modifier = Modifier.testTag("cliente_refresh_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = stringResource(R.string.cd_refresh),
                            )
                        }
                        IconButton(
                            onClick = { viewModel.cerrarSesion() },
                            modifier = Modifier.testTag("cliente_logout_button"),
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
            val cliente = state.cliente
            if (cliente == null) {
                ClienteLoginContent(
                    isConfigured = state.isConfigured,
                    isLoading = state.isLoading,
                    error = state.error,
                    onSubmit = { nombre, telefono -> viewModel.ingresar(nombre, telefono) },
                )
            } else {
                ClienteDashboardContent(
                    cliente = cliente,
                    state = state,
                    onSelectComercio = { viewModel.seleccionarComercio(it) },
                    onEnlargeQr = { showQrFullscreen = true },
                    onClickPremio = { premioDetalle = it },
                    onRetry = { viewModel.refrescar() },
                )
            }
        }
    }

    if (showQrFullscreen && state.cliente != null) {
        QrFullscreenDialog(
            cliente = state.cliente!!,
            onDismiss = { showQrFullscreen = false },
        )
    }

    val premioSeleccionado = premioDetalle
    if (premioSeleccionado != null) {
        val puntosActuales = state.billetera?.puntos ?: 0
        val faltan = (premioSeleccionado.puntosRequeridos - puntosActuales).coerceAtLeast(0)
        Dialog(onDismissRequest = { premioDetalle = null }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CardGiftcard,
                            contentDescription = null,
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = premioSeleccionado.nombre,
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center,
                    )
                    if (!premioSeleccionado.descripcion.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = premioSeleccionado.descripcion,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = if (faltan == 0) EmeraldMintContainer else AmberContainer,
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = if (faltan == 0) {
                                    "¡Ya te alcanza para canjearlo!"
                                } else {
                                    "Te faltan ${Formatters.formatPuntos(faltan)} pts"
                                },
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = if (faltan == 0) EmeraldDeep else AmberDarkInk,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tenés ${Formatters.formatPuntos(puntosActuales)} de ${Formatters.formatPuntos(premioSeleccionado.puntosRequeridos)} pts necesarios",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (faltan == 0) EmeraldDark else AmberDarkInk,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    TextButton(
                        onClick = { premioDetalle = null },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                    ) {
                        Text("Cerrar")
                    }
                }
            }
        }
    }
}

@Composable
private fun ClienteLoginContent(
    isConfigured: Boolean,
    isLoading: Boolean,
    error: String?,
    onSubmit: (String, String) -> Unit,
) {
    var telefono by rememberSaveable { mutableStateOf("") }
    var nombre by rememberSaveable { mutableStateOf("") }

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
                        FidelizaLogoMark(size = 44.dp)
                        Column {
                            Text(
                                text = "Ingreso rápido",
                                style = MaterialTheme.typography.headlineMedium,
                            )
                            Text(
                                text = "Sin contraseñas ni registros largos",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Text(
                        text = "Ingresá tu celular y tu nombre. Si ya tenés cuenta recuperamos tus puntos; si sos nuevo te creamos tu Tarjeta Fideliza al toque.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    OutlinedTextField(
                        value = telefono,
                        onValueChange = { telefono = it },
                        label = { Text("Número de teléfono") },
                        placeholder = { Text("Ej: 1155667788") },
                        leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Phone,
                            imeAction = ImeAction.Next,
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cliente_telefono_input"),
                    )

                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombre = it },
                        label = { Text("Tu nombre") },
                        placeholder = { Text("Ej: Sofía Gómez") },
                        leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { onSubmit(nombre, telefono) }
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cliente_nombre_input"),
                    )

                    AnimatedVisibility(visible = !error.isNullOrBlank()) {
                        ErrorBanner(message = error.orEmpty())
                    }

                    Button(
                        onClick = { onSubmit(nombre, telefono) },
                        enabled = !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("cliente_ingresar_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.White,
                                strokeWidth = 2.5.dp,
                            )
                        } else {
                            Text(
                                text = "Ver mi Tarjeta Digital",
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
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ClienteDashboardContent(
    cliente: Cliente,
    state: ClienteUiState,
    onSelectComercio: (Comercio) -> Unit,
    onEnlargeQr: () -> Unit,
    onClickPremio: (Premio) -> Unit,
    onRetry: () -> Unit,
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val puntosActuales = state.billetera?.puntos ?: 0

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 560.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (!state.isConfigured) {
            item { SupabaseConfigBanner() }
        }

        if (!state.error.isNullOrBlank()) {
            item { ErrorBanner(message = state.error, onRetry = onRetry) }
        }

        // Tarjeta Digital Fideliza
        item {
            DigitalLoyaltyCard(
                cliente = cliente,
                onEnlargeQr = onEnlargeQr,
            )
        }

        // Selector desplegable de comercios activos
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Comercio seleccionado",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (state.comerciosActivos.isEmpty() && !state.isRefreshing) {
                    EmptyStateCard(
                        icon = Icons.Rounded.Storefront,
                        title = "Todavía no hay comercios activos",
                        description = "Cuando un comercio se sume a Fideliza, va a aparecer acá para que sumes puntos.",
                    )
                } else {
                    ExposedDropdownMenuBox(
                        expanded = menuExpanded,
                        onExpandedChange = { menuExpanded = it },
                    ) {
                        OutlinedTextField(
                            value = state.comercioSeleccionado?.let { "${it.nombre} · ${it.rubro}" }
                                ?: "Elegí un comercio...",
                            onValueChange = {},
                            readOnly = true,
                            leadingIcon = {
                                Icon(
                                    Icons.Rounded.Storefront,
                                    contentDescription = null,
                                    tint = EmeraldPrimary,
                                )
                            },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuExpanded)
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .testTag("cliente_comercio_dropdown"),
                        )
                        ExposedDropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                        ) {
                            state.comerciosActivos.forEach { comercio ->
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(
                                                text = comercio.nombre,
                                                style = MaterialTheme.typography.titleMedium,
                                            )
                                            Text(
                                                text = "${comercio.rubro} · ${Formatters.formatReglaLegible(comercio.reglaPuntos)}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        onSelectComercio(comercio)
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }

        // Saldo actual de puntos en el comercio seleccionado
        if (state.comercioSeleccionado != null) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cliente_saldo_card"),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Tus puntos disponibles",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = Formatters.formatPuntos(puntosActuales),
                                    style = MaterialTheme.typography.displayLarge.copy(
                                        fontSize = 40.sp,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = EmeraldPrimary,
                                )
                                Text(
                                    text = "pts",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = EmeraldDark,
                                    modifier = Modifier.padding(bottom = 6.dp),
                                )
                            }
                            StatusPill(
                                text = Formatters.formatReglaLegible(state.comercioSeleccionado.reglaPuntos),
                                containerColor = EmeraldMintContainer,
                                contentColor = EmeraldDeep,
                                icon = Icons.Rounded.Stars,
                            )
                        }
                        if (state.isRefreshing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(28.dp),
                                color = EmeraldPrimary,
                                strokeWidth = 3.dp,
                            )
                        }
                    }
                }
            }

            // Sección Premios activos
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Premios disponibles",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = "${state.premiosActivos.size} activos",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (state.premiosActivos.isEmpty() && !state.isRefreshing) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.CardGiftcard,
                        title = "Sin premios publicados aún",
                        description = "Seguí sumando puntos en ${state.comercioSeleccionado.nombre} — pronto va a haber premios para canjear.",
                    )
                }
            } else {
                items(state.premiosActivos, key = { it.id }) { premio ->
                    ClientePremioCard(
                        premio = premio,
                        puntosActuales = puntosActuales,
                        onClick = { onClickPremio(premio) },
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
private fun DigitalLoyaltyCard(
    cliente: Cliente,
    onEnlargeQr: () -> Unit,
) {
    val qrBitmap = remember(cliente.id) {
        QrGenerator.generateQrBitmap(cliente.id, sizePx = 420)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cliente_digital_card"),
        shape = RoundedCornerShape(26.dp),
        color = EmeraldDeep,
        shadowElevation = 8.dp,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF064E3B),
                            Color(0xFF047857),
                            Color(0xFF059669),
                        )
                    )
                ),
        ) {
            // Arcos geométricos sutiles
            Canvas(modifier = Modifier.matchParentSize()) {
                drawCircle(
                    color = EmeraldBright.copy(alpha = 0.22f),
                    radius = size.height * 0.85f,
                    center = Offset(size.width * 0.95f, size.height * 0.1f),
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.08f),
                    radius = size.height * 0.65f,
                    center = Offset(size.width * 0.08f, size.height * 1.05f),
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "F",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp,
                            )
                        }
                        Text(
                            text = "Tarjeta Digital Fideliza",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                            ),
                            color = Color.White,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color.White.copy(alpha = 0.18f),
                    ) {
                        Text(
                            text = "ID #${cliente.id.take(6)}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = cliente.nombre,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                            ),
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = cliente.telefono,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White.copy(alpha = 0.85f),
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Tocá el QR para agrandarlo en caja",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.78f),
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Surface(
                        modifier = Modifier
                            .size(108.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(onClick = onEnlargeQr)
                            .testTag("cliente_qr_preview"),
                        color = Color.White,
                        shadowElevation = 4.dp,
                    ) {
                        if (qrBitmap != null) {
                            Image(
                                bitmap = qrBitmap.asImageBitmap(),
                                contentDescription = stringResource(R.string.cd_qr_code),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(6.dp),
                            )
                        } else {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.QrCode2,
                                    contentDescription = stringResource(R.string.cd_qr_code),
                                    tint = EmeraldDeep,
                                    modifier = Modifier.size(48.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ClientePremioCard(
    premio: Premio,
    puntosActuales: Int,
    onClick: () -> Unit,
) {
    val required = premio.puntosRequeridos.coerceAtLeast(1)
    val progress = (puntosActuales.toFloat() / required.toFloat()).coerceIn(0f, 1f)
    val faltan = (premio.puntosRequeridos - puntosActuales).coerceAtLeast(0)
    val disponible = faltan == 0

    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cliente_premio_card_${premio.id}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (disponible) 1.5.dp else 1.dp,
            color = if (disponible) EmeraldPrimary else MaterialTheme.colorScheme.outline,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (disponible) EmeraldMintContainer
                            else MaterialTheme.colorScheme.surfaceVariant
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (disponible) Icons.Rounded.CheckCircle else Icons.Rounded.CardGiftcard,
                        contentDescription = null,
                        tint = if (disponible) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = premio.nombre,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (!premio.descripcion.isNullOrBlank()) {
                        Text(
                            text = premio.descripcion,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Text(
                    text = "${Formatters.formatPuntos(premio.puntosRequeridos)} pts",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFeatureSettings = "tnum",
                        fontWeight = FontWeight.Bold,
                    ),
                    color = EmeraldPrimary,
                )
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = EmeraldPrimary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StatusPill(
                    text = if (disponible) {
                        "¡Podés canjearlo!"
                    } else {
                        "Te faltan ${Formatters.formatPuntos(faltan)} pts"
                    },
                    containerColor = if (disponible) EmeraldMintContainer else AmberContainer,
                    contentColor = if (disponible) EmeraldDeep else AmberDarkInk,
                )
                Text(
                    text = "Ver detalle",
                    style = MaterialTheme.typography.labelLarge,
                    color = EmeraldPrimary,
                )
            }
        }
    }
}

@Composable
private fun QrFullscreenDialog(
    cliente: Cliente,
    onDismiss: () -> Unit,
) {
    val qrBitmap = remember(cliente.id) {
        QrGenerator.generateQrBitmap(cliente.id, sizePx = 720)
    }
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color.White,
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Tu QR Fideliza",
                        style = MaterialTheme.typography.titleLarge,
                        color = EmeraldDeep,
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_close),
                            tint = EmeraldDeep,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                if (qrBitmap != null) {
                    Image(
                        bitmap = qrBitmap.asImageBitmap(),
                        contentDescription = stringResource(R.string.cd_qr_code),
                        modifier = Modifier
                            .size(260.dp)
                            .clip(RoundedCornerShape(16.dp)),
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = cliente.nombre,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(0xFF0F1D18),
                )
                Text(
                    text = "ID: ${cliente.id}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF4B5E57),
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Mostrale este código al comercio para sumar o canjear puntos",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF4B5E57),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

package com.example.ui.comercio

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AttachMoney
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.Cliente
import com.example.data.Comercio
import com.example.data.FidelizaRepository
import com.example.data.Movimiento
import com.example.data.Premio
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBanner
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberDarkInk
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMintContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.WhatsAppGreen
import com.example.util.Formatters
import com.example.util.WhatsAppHelper
import java.util.Locale

@Composable
fun ComercioEscanearTab(
    comercio: Comercio,
    state: ComercioUiState,
    onOpenScanner: () -> Unit,
    onOpenQuickClient: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectCliente: (Cliente) -> Unit,
    onClearCliente: () -> Unit,
    onMontoChange: (String) -> Unit,
    onSumarPuntos: () -> Unit,
    onCanjearPremio: (Premio) -> Unit,
) {
    val context = LocalContext.current
    var premioACanjear by remember { mutableStateOf<Premio?>(null) }
    val cliente = state.clienteSeleccionado

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 580.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (!state.error.isNullOrBlank()) {
            item { ErrorBanner(message = state.error) }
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
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = EmeraldPrimary,
                        )
                        Text(
                            text = state.successMessage,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = EmeraldDeep,
                        )
                    }
                }
            }
        }

        // Botón grande para abrir la cámara y escanear QR
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = onOpenScanner,
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .testTag("comercio_scan_qr_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.QrCodeScanner,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Escanear QR",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    )
                }
                OutlinedButton(
                    onClick = onOpenQuickClient,
                    modifier = Modifier
                        .height(56.dp)
                        .testTag("comercio_quick_client_button"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, EmeraldPrimary),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PersonAdd,
                        contentDescription = null,
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "+ Cliente",
                        color = EmeraldPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        // Si hay un cliente seleccionado, mostrar consola de carga y canje
        if (cliente != null) {
            item {
                val puntosActuales = state.billeteraCliente?.puntos ?: 0
                val montoDouble = state.montoCompraText.toDoubleOrNull() ?: 0.0
                val puntosPreview = FidelizaRepository.calcularPuntos(montoDouble, comercio.reglaPuntos)

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("comercio_cliente_activo_card"),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.5.dp, EmeraldPrimary.copy(alpha = 0.4f)),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldMintContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = cliente.nombre.take(1).uppercase(Locale.ROOT),
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = EmeraldPrimary,
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = cliente.nombre,
                                    style = MaterialTheme.typography.titleLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = cliente.telefono,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            IconButton(
                                onClick = onClearCliente,
                                modifier = Modifier.testTag("comercio_clear_cliente_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Cambiar cliente",
                                )
                            }
                        }

                        // Saldo del cliente
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = EmeraldMintContainer,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Saldo actual",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = EmeraldDeep,
                                )
                                Text(
                                    text = "${Formatters.formatPuntos(puntosActuales)} pts",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontFeatureSettings = "tnum",
                                        fontWeight = FontWeight.ExtraBold,
                                    ),
                                    color = EmeraldPrimary,
                                )
                            }
                        }

                        // Campo de monto en pesos ($)
                        OutlinedTextField(
                            value = state.montoCompraText,
                            onValueChange = onMontoChange,
                            label = { Text("Monto de la compra ($)") },
                            placeholder = { Text("Ej: 15000") },
                            leadingIcon = {
                                Icon(
                                    Icons.Rounded.AttachMoney,
                                    contentDescription = null,
                                    tint = EmeraldPrimary,
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("comercio_monto_input"),
                        )

                        // Preview en vivo de puntos a sumar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Regla: ${Formatters.formatReglaLegible(comercio.reglaPuntos)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            StatusPill(
                                text = "+${Formatters.formatPuntos(puntosPreview)} pts",
                                containerColor = if (puntosPreview > 0) EmeraldMintContainer else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (puntosPreview > 0) EmeraldDeep else MaterialTheme.colorScheme.onSurfaceVariant,
                                icon = Icons.Rounded.Stars,
                            )
                        }

                        Button(
                            onClick = onSumarPuntos,
                            enabled = !state.isWorking && puntosPreview > 0,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("comercio_sumar_puntos_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        ) {
                            if (state.isWorking) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color.White,
                                    strokeWidth = 2.5.dp,
                                )
                            } else {
                                Text(
                                    text = "Sumar Puntos",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                    ),
                                )
                            }
                        }

                        // Botón verde WhatsApp tras acreditar puntos
                        AnimatedVisibility(visible = state.ultimoComprobante != null) {
                            val comprobante = state.ultimoComprobante
                            if (comprobante != null) {
                                Button(
                                    onClick = { WhatsAppHelper.openReceipt(context, comprobante) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("comercio_whatsapp_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = WhatsAppGreen,
                                        contentColor = Color.White,
                                    ),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Share,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Enviar comprobante por WhatsApp",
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

            // Canje de premios disponibles para este cliente
            val premiosDisponibles = state.premiosComercio.filter { it.activo }
            if (premiosDisponibles.isNotEmpty()) {
                item {
                    Text(
                        text = "Canjear premio",
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
                items(premiosDisponibles, key = { it.id }) { premio ->
                    val puntosActuales = state.billeteraCliente?.puntos ?: 0
                    val alcanza = puntosActuales >= premio.puntosRequeridos
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (alcanza) EmeraldPrimary.copy(alpha = 0.5f)
                            else MaterialTheme.colorScheme.outline,
                        ),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (alcanza) EmeraldMintContainer
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CardGiftcard,
                                    contentDescription = null,
                                    tint = if (alcanza) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = premio.nombre,
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(
                                    text = "${Formatters.formatPuntos(premio.puntosRequeridos)} pts",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (alcanza) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Button(
                                onClick = { premioACanjear = premio },
                                enabled = alcanza && !state.isWorking,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("comercio_canjear_${premio.id}"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmeraldPrimary,
                                ),
                            ) {
                                Text(if (alcanza) "Canjear" else "Faltan")
                            }
                        }
                    }
                }
            }
        } else {
            // Buscador instantáneo por teléfono o nombre
            item {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchQueryChange,
                    label = { Text("Buscar por teléfono o nombre") },
                    placeholder = { Text("Ideal para compras por WhatsApp o envíos") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Limpiar búsqueda")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("comercio_search_input"),
                )
            }

            if (state.searchResults.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Search,
                        title = "No encontramos clientes",
                        description = "Probá buscando otro nombre o teléfono, escaneá el QR o creá un cliente rápido.",
                        actionLabel = "+ Cliente rápido",
                        onAction = onOpenQuickClient,
                    )
                }
            } else {
                item {
                    Text(
                        text = if (state.searchQuery.isBlank()) "Clientes recientes" else "Resultados",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                items(state.searchResults, key = { it.id }) { itemCliente ->
                    Surface(
                        onClick = { onSelectCliente(itemCliente) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("comercio_cliente_row_${itemCliente.id}"),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldMintContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = itemCliente.nombre.take(1).uppercase(Locale.ROOT),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = EmeraldPrimary,
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = itemCliente.nombre,
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(
                                    text = itemCliente.telefono,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    val confirmPremio = premioACanjear
    if (confirmPremio != null && cliente != null) {
        AlertDialog(
            onDismissRequest = { premioACanjear = null },
            title = { Text("Confirmar canje") },
            text = {
                Text("¿Entregar \"${confirmPremio.nombre}\" a ${cliente.nombre}? Se van a descontar ${Formatters.formatPuntos(confirmPremio.puntosRequeridos)} pts.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        premioACanjear = null
                        onCanjearPremio(confirmPremio)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                ) {
                    Text("Confirmar canje")
                }
            },
            dismissButton = {
                TextButton(onClick = { premioACanjear = null }) {
                    Text("Cancelar")
                }
            },
        )
    }
}

@Composable
fun ComercioPremiosTab(
    state: ComercioUiState,
    onOpenCreate: () -> Unit,
    onToggleActivo: (Premio) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 580.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Catálogo de premios",
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    Text(
                        text = "Activá o pausá lo que ven tus clientes",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Button(
                    onClick = onOpenCreate,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("comercio_nuevo_premio_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Nuevo")
                }
            }
        }

        if (!state.error.isNullOrBlank()) {
            item { ErrorBanner(message = state.error) }
        }

        if (state.premiosComercio.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.CardGiftcard,
                    title = "Todavía no cargaste premios",
                    description = "Creá tu primer premio para que tus clientes tengan un objetivo claro al sumar puntos.",
                    actionLabel = "Crear primer premio",
                    onAction = onOpenCreate,
                )
            }
        } else {
            items(state.premiosComercio, key = { it.id }) { premio ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = premio.nombre,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                    ),
                                )
                            }
                            if (!premio.descripcion.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = premio.descripcion,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatusPill(
                                    text = "${Formatters.formatPuntos(premio.puntosRequeridos)} pts",
                                    containerColor = EmeraldMintContainer,
                                    contentColor = EmeraldDeep,
                                )
                                StatusPill(
                                    text = if (premio.activo) "Activo" else "Pausado",
                                    containerColor = if (premio.activo) EmeraldMintContainer else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (premio.activo) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Switch(
                            checked = premio.activo,
                            onCheckedChange = { onToggleActivo(premio) },
                            modifier = Modifier.testTag("premio_switch_${premio.id}"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = EmeraldPrimary,
                            ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ComercioMovimientosTab(
    state: ComercioUiState,
    onRefresh: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 580.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Text(
                text = "Movimientos recientes",
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                text = "Ordenados del más reciente al más antiguo",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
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
        } else if (state.movimientos.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.History,
                    title = "Sin movimientos todavía",
                    description = "Cuando sumes puntos o entregues un premio, el historial completo va a aparecer acá.",
                    actionLabel = "Actualizar",
                    onAction = onRefresh,
                )
            }
        } else {
            items(state.movimientos, key = { it.id }) { mov ->
                MovimientoRow(
                    mov = mov,
                    clienteNombre = state.clientesMap[mov.clienteId]?.nombre ?: "Cliente #${mov.clienteId.take(6)}",
                )
            }
        }
    }
}

@Composable
private fun MovimientoRow(
    mov: Movimiento,
    clienteNombre: String,
) {
    val isCarga = mov.tipo.lowercase(Locale.ROOT).contains("carga")
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(if (isCarga) EmeraldMintContainer else AmberContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isCarga) Icons.Rounded.ArrowUpward else Icons.Rounded.ArrowDownward,
                    contentDescription = if (isCarga) "Carga de puntos" else "Canje de premio",
                    tint = if (isCarga) EmeraldPrimary else AmberDarkInk,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = clienteNombre,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = buildString {
                        append(if (isCarga) "Carga" else "Canje")
                        if (mov.montoCompra != null && mov.montoCompra > 0) {
                            append(" · ${Formatters.formatPesos(mov.montoCompra)}")
                        }
                        append(" · ${Formatters.formatFechaArgentina(mov.fecha)}")
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                )
            }
            Text(
                text = "${if (isCarga) "+" else "-"}${Formatters.formatPuntos(mov.puntos)} pts",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                    fontSize = 15.sp,
                ),
                color = if (isCarga) EmeraldPrimary else AmberDarkInk,
            )
        }
    }
}

@Composable
fun QuickClientDialog(
    isWorking: Boolean,
    onDismiss: () -> Unit,
    onCreate: (String, String) -> Unit,
) {
    var nombre by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Cliente rápido",
                    style = MaterialTheme.typography.headlineMedium,
                )
                Text(
                    text = "Registralo en el momento para acreditarle puntos aunque no tenga la app abierta.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quick_client_nombre_input"),
                )
                OutlinedTextField(
                    value = telefono,
                    onValueChange = { telefono = it },
                    label = { Text("Teléfono") },
                    placeholder = { Text("Ej: 1144556677") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quick_client_telefono_input"),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancelar") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onCreate(nombre, telefono) },
                        enabled = !isWorking,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        modifier = Modifier.testTag("quick_client_guardar_button"),
                    ) {
                        Text("Crear y elegir")
                    }
                }
            }
        }
    }
}

@Composable
fun CreatePremioDialog(
    isWorking: Boolean,
    onDismiss: () -> Unit,
    onCreate: (String, String, String) -> Unit,
) {
    var nombre by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var puntos by remember { mutableStateOf("") }
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Nuevo premio",
                    style = MaterialTheme.typography.headlineMedium,
                )
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre del premio") },
                    placeholder = { Text("Ej: Café con medialunas") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_premio_nombre_input"),
                )
                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = { Text("Descripción") },
                    placeholder = { Text("Detalles o condiciones del canje") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_premio_descripcion_input"),
                )
                OutlinedTextField(
                    value = puntos,
                    onValueChange = { puntos = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Puntos requeridos") },
                    placeholder = { Text("Ej: 100") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_premio_puntos_input"),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancelar") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onCreate(nombre, descripcion, puntos) },
                        enabled = !isWorking,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        modifier = Modifier.testTag("create_premio_guardar_button"),
                    ) {
                        Text("Crear premio")
                    }
                }
            }
        }
    }
}

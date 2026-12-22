package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map

private val Context.fidelizaDataStore by preferencesDataStore(name = "fideliza_session")

class SessionStore(private val context: Context) {

    private val keyClienteId = stringPreferencesKey("cliente_id")
    private val keyClienteNombre = stringPreferencesKey("cliente_nombre")
    private val keyClienteTelefono = stringPreferencesKey("cliente_telefono")
    private val keyUltimoComercioId = stringPreferencesKey("ultimo_comercio_id")

    suspend fun saveCliente(cliente: Cliente) {
        context.fidelizaDataStore.edit { prefs ->
            prefs[keyClienteId] = cliente.id
            prefs[keyClienteNombre] = cliente.nombre
            prefs[keyClienteTelefono] = cliente.telefono
        }
    }

    suspend fun loadSavedCliente(): Cliente? {
        return context.fidelizaDataStore.data.map { prefs ->
            val id = prefs[keyClienteId].orEmpty()
            val nombre = prefs[keyClienteNombre].orEmpty()
            val telefono = prefs[keyClienteTelefono].orEmpty()
            if (id.isNotBlank() && telefono.isNotBlank()) {
                Cliente(id = id, nombre = nombre, telefono = telefono)
            } else {
                null
            }
        }.firstOrNull()
    }

    suspend fun clearCliente() {
        context.fidelizaDataStore.edit { prefs ->
            prefs.remove(keyClienteId)
            prefs.remove(keyClienteNombre)
            prefs.remove(keyClienteTelefono)
        }
    }

    suspend fun saveUltimoComercio(comercioId: String) {
        context.fidelizaDataStore.edit { prefs ->
            prefs[keyUltimoComercioId] = comercioId
        }
    }

    suspend fun loadUltimoComercio(): String? {
        return context.fidelizaDataStore.data.map { prefs ->
            prefs[keyUltimoComercioId]
        }.firstOrNull()
    }
}

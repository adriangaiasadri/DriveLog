package com.example.drivelog.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.drivelog.data.local.DriveLogDatabase
import com.example.drivelog.data.local.VehiculoEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId

class VehiculoViewModel(application: Application) : AndroidViewModel(application) {

    private val vehiculoDao = DriveLogDatabase.getDatabase(application).vehiculoDao()

    val vehiculos: StateFlow<List<VehiculoEntity>> = vehiculoDao.obtenerVehiculos()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun insertarVehiculo(vehiculo: VehiculoEntity) {
        viewModelScope.launch {
            vehiculoDao.insertarVehiculo(vehiculo)
        }
    }

    fun eliminarVehiculo(vehiculo: VehiculoEntity) {
        viewModelScope.launch {
            vehiculoDao.eliminarVehiculo(vehiculo)
        }
    }

    fun renovarITV(vehiculo: VehiculoEntity) {
        viewModelScope.launch {
            val zonaHoraria = ZoneId.systemDefault()
            val hoy = Instant.now().atZone(zonaHoraria)

            // 1. Calculamos la antigüedad basándonos en la matriculación
            val fechaMatriculacionZoned = Instant.ofEpochMilli(vehiculo.fechaMatriculacion).atZone(zonaHoraria)
            val antiguedadAnios = java.time.temporal.ChronoUnit.YEARS.between(fechaMatriculacionZoned, hoy)

            // 2. Determinamos cuántos años sumar según el tipo y la edad
            // NOTA: Esto asume que tipoVehiculo es estrictamente "Coche" o "Moto"
            val aniosASumar = when (vehiculo.tipoVehiculo.lowercase().trim()) {
                "moto" -> 2L // Las motos siempre son cada 2 años tras la exención inicial
                else -> { // Lógica por defecto para Coches
                    if (antiguedadAnios < 10) 2L else 1L
                }
            }

            // 3. Resolvemos el ancla temporal: si está caducada, sumamos desde HOY. Si está en vigor, sumamos desde el límite actual.
            val fechaActualITVZoned = Instant.ofEpochMilli(vehiculo.fechaProximaITV).atZone(zonaHoraria)
            val baseParaSumar = if (hoy.isAfter(fechaActualITVZoned)) hoy else fechaActualITVZoned

            // 4. Calculamos y actualizamos
            val nuevaFechaZoned = baseParaSumar.plusYears(aniosASumar)
            val nuevoTimestamp = nuevaFechaZoned.toInstant().toEpochMilli()

            val vehiculoRenovado = vehiculo.copy(fechaProximaITV = nuevoTimestamp)
            vehiculoDao.updateVehiculo(vehiculoRenovado)
        }
    }
}
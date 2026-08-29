package com.example.drivelog.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.drivelog.data.local.DriveLogDatabase
import com.example.drivelog.data.local.GastoEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class GastoViewModel(application: Application) : AndroidViewModel(application) {
    private val database = DriveLogDatabase.getDatabase(application)
    private val gastoDao = database.gastoDao()
    private val vehiculoDao = database.vehiculoDao()

    fun obtenerGastos(vehiculoId: Int): Flow<List<GastoEntity>> {
        return gastoDao.getGastosByVehiculo(vehiculoId)
    }

    fun obtenerTotalGastos(vehiculoId: Int): Flow<Double?> {
        return gastoDao.getTotalGastosByVehiculo(vehiculoId)
    }

    fun insertarGastoConKilometraje(gasto: GastoEntity) {
        viewModelScope.launch {
            gastoDao.insertGasto(gasto)

            val vehiculo = vehiculoDao.getVehiculoById(gasto.vehiculoId)


            if (vehiculo != null && gasto.kilometrosVehiculo > vehiculo.kmActuales) {


                val requiereRecalculoRevision = gasto.categoria == "Mantenimiento"


                val nuevaRevision = if (requiereRecalculoRevision) {
                    val incremento = if (vehiculo.tipoVehiculo == "Coche") 10000 else 5000
                    gasto.kilometrosVehiculo + incremento
                } else {
                    vehiculo.kmProximaRevision
                }

                val vehiculoActualizado = vehiculo.copy(
                    kmActuales = gasto.kilometrosVehiculo,
                    kmProximaRevision = nuevaRevision
                )

                vehiculoDao.updateVehiculo(vehiculoActualizado)
            }
        }
    }

    fun eliminarGasto(gasto: GastoEntity) {
        viewModelScope.launch {
            gastoDao.deleteGasto(gasto)
        }
    }
}
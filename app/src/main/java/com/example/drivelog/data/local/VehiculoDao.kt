package com.example.drivelog.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface VehiculoDao {
    @Query("SELECT * FROM vehiculos")
    fun obtenerVehiculos(): Flow<List<VehiculoEntity>>

    // Método necesario para buscar un vehículo por su ID al actualizar los km desde el gasto
    @Query("SELECT * FROM vehiculos WHERE id = :vehiculoId")
    suspend fun getVehiculoById(vehiculoId: Int): VehiculoEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarVehiculo(vehiculo: VehiculoEntity)

    // Método necesario para actualizar el vehículo con los nuevos km y revisiones
    @Update
    suspend fun updateVehiculo(vehiculo: VehiculoEntity)

    @Delete
    suspend fun eliminarVehiculo(vehiculo: VehiculoEntity)
}
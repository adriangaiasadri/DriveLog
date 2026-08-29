package com.example.drivelog.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface GastoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGasto(gasto: GastoEntity)

    @Update
    suspend fun updateGasto(gasto: GastoEntity)

    @Delete
    suspend fun deleteGasto(gasto: GastoEntity)

    @Query("SELECT * FROM gastos WHERE vehiculoId = :vehiculoId ORDER BY fechaGasto DESC")
    fun getGastosByVehiculo(vehiculoId: Int): Flow<List<GastoEntity>>

    @Query("SELECT SUM(importe) FROM gastos WHERE vehiculoId = :vehiculoId")
    fun getTotalGastosByVehiculo(vehiculoId: Int): Flow<Double?>
}
package com.example.drivelog.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "gastos",
    foreignKeys = [
        ForeignKey(
            entity = VehiculoEntity::class,
            parentColumns = ["id"],
            childColumns = ["vehiculoId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["vehiculoId"])]
)
data class GastoEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val vehiculoId: Int,
    val titulo: String,
    val categoria: String,
    val importe: Double,
    val fechaGasto: Long,
    val kilometrosVehiculo: Int
)
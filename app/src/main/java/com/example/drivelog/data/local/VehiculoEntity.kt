package com.example.drivelog.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vehiculos")
data class VehiculoEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val matricula: String,
    val marca: String,
    val modelo: String,
    val fechaMatriculacion: Long,
    val tipoVehiculo: String,
    val kmActuales: Int,
    val kmProximaRevision: Int,
    val fechaProximaITV: Long
)
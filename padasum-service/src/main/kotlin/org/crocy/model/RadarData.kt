package org.crocy.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.LocalDateTime

@Entity
@Table(name = "radar_data")
open class RadarData {
    @Id
    @Column(name = "time", nullable = false)
    open var time: LocalDateTime? = null

//    https://postgis.net/documentation/getting_started/
    @Column(name = "raster_data", columnDefinition = "raster")
    open var rasterData: ByteArray? = null
}

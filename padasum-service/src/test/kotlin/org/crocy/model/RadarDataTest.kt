package org.crocy.model

import io.quarkus.test.junit.QuarkusTest
import jakarta.inject.Inject
import jakarta.persistence.EntityManager
import jakarta.transaction.Transactional
import org.junit.jupiter.api.Test
import java.time.LocalDateTime
import org.junit.jupiter.api.Assertions.assertNotNull

@QuarkusTest
open class RadarDataTest {

    @Inject
    lateinit var entityManager: EntityManager

    @Test
    @Transactional
    open fun testPersistRadarData() {
        val radarData = RadarData().apply {
            time = LocalDateTime.now()
            rasterData = "test".toByteArray()
        }
        entityManager.persist(radarData)
        entityManager.flush()
        
        val found = entityManager.find(RadarData::class.java, radarData.time)
        assertNotNull(found)
    }
}

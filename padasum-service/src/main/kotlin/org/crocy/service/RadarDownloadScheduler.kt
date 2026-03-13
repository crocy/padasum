package org.crocy.service

import io.quarkus.scheduler.Scheduled
import jakarta.enterprise.context.ApplicationScoped
import jakarta.inject.Inject
import org.jboss.logging.Logger

@ApplicationScoped
class RadarDownloadScheduler {

    @Inject
    lateinit var radarDataService: RadarDataService

    private val log = Logger.getLogger(RadarDownloadScheduler::class.java)

    @Scheduled(every = "5m")
    fun scheduleDownload() {
        log.info("Starting scheduled radar data download...")
        radarDataService.downloadAndStoreNative()
    }
}

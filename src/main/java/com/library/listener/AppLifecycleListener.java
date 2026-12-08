package com.library.listener;

import com.library.service.OverdueMonitorTask;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

/**
 * Web application lifecycle listener managing background scheduler threads cleanly.
 */
@WebListener
public class AppLifecycleListener implements ServletContextListener {

    private static final Logger LOGGER = Logger.getLogger(AppLifecycleListener.class.getName());
    private ScheduledExecutorService scheduler;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "LibraryHub-OverdueMonitor");
            t.setDaemon(true);
            return t;
        });
        // Run initial overdue scan 10s after startup, then every 30 minutes
        scheduler.scheduleAtFixedRate(new OverdueMonitorTask(), 10, 1800, TimeUnit.SECONDS);
        LOGGER.info("LibraryHub OverdueMonitor background scheduler initialized.");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdownNow();
            LOGGER.info("LibraryHub OverdueMonitor background scheduler stopped.");
        }
    }
}

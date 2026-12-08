package com.library.service;

import com.library.dao.BorrowingDAO;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Background daemon worker (Runnable) executed by ScheduledExecutorService.
 * Periodically scans active loans and marks expired ones as OVERDUE without blocking HTTP threads.
 */
public class OverdueMonitorTask implements Runnable {

    private static final Logger LOGGER = Logger.getLogger(OverdueMonitorTask.class.getName());
    private final BorrowingDAO borrowingDAO = new BorrowingDAO();

    @Override
    public void run() {
        try {
            int updated = borrowingDAO.updateOverdueStatuses();
            if (updated > 0) {
                LOGGER.info("OverdueMonitorTask: Marked " + updated + " expired loan(s) as OVERDUE.");
            }
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "OverdueMonitorTask error during background scan: " + e.getMessage(), e);
        }
    }
}

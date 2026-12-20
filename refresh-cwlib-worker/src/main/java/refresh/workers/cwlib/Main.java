package refresh.workers.cwlib;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.slf4j.bridge.SLF4JBridgeHandler;

import refresh.configs.ConfigStore;
import refresh.configs.WorkerFileSystem;
import refresh.workers.WorkerManager;

import java.io.IOException;
import java.sql.SQLException;

public class Main {
    private static final Logger logger = LogManager.getLogger();

    public static void main(String[] args) throws SQLException, IOException {
        // setup logging stuffs
        SLF4JBridgeHandler.removeHandlersForRootLogger();
        SLF4JBridgeHandler.install();

        logger.info("Starting up worker manager...");

        logger.info("Initializing configs...");
        WorkerFileSystem.GetDataDirectory(); // init now to not throw later potentially
        ConfigStore configs = new ConfigStore();

        logger.info("Starting worker manager!");

        WorkerManager manager = new WorkerManager(configs);
        manager.start();

        try {
            manager.waitForExit();
        } catch (InterruptedException e) {
            logger.warn("Interrupted, exiting...");
            System.exit(0);
        }
    }
}
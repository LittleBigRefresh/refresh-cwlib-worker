package refresh.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

// Based on https://github.com/LittleBigRefresh/Bunkum/blob/main/Bunkum.Core/BunkumFileSystem.cs
public abstract class WorkerFileSystem {
    private static final Logger logger = LogManager.getLogger();
    private static Path DataDirectory;

    public static Path GetDataDirectory() {
        if (DataDirectory != null) return DataDirectory;

        String pathStr = System.getenv("WORKER_DATA_FOLDER");
        boolean isSet = pathStr != null;

        if (!isSet) {
            logger.warn("WORKER_DATA_FOLDER is not set! We will fall back to using the current directory for configs.");
            pathStr = System.getProperty("user.dir"); // fall back to current directory
        }

        Path path = Path.of(pathStr);

        // Create directory if it doesn't exist already
        if (isSet && !Files.isDirectory(path)) {
            try {
                Files.createDirectories(path);
            }
            catch (IOException ex) {
                logger.warn("Couldn't create directories for WORKER_DATA_FOLDER because of an IOException: '" + ex.getMessage() + "'."
                    + " We will fall back to using the current directory for configs.");
            }
        }

        DataDirectory = path;
        return DataDirectory;
    }
}

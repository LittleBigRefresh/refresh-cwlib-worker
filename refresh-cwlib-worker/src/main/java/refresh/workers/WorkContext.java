package refresh.workers;

import refresh.config.WorkerConfig;
import refresh.database.GameDatabaseContext;

import java.sql.SQLException;

public class WorkContext implements AutoCloseable {
    public final WorkerConfig Config;
    public final GameDatabaseContext Database;

    public WorkContext(WorkerConfig config) throws SQLException {
        this.Config = config;
        this.Database = new GameDatabaseContext(config.DatabaseConnectionString);
    }

    @Override
    public void close() throws Exception {
        this.Database.close();
    }
}

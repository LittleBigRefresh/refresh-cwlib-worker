package refresh.config;

import java.nio.file.Path;

import com.fasterxml.jackson.databind.node.ObjectNode;

import refresh.config.properties.DatabaseProperties;

public class WorkerConfig extends Config {
    public int GetCurrentConfigVersion() {
        return 1;
    }

    protected void Migrate(int oldVer, ObjectNode oldConfig) {
        // Nothing needed, yet
    }

    public String DataStorePath = Path.of(WorkerFileSystem.GetDataDirectory().toString(), "dataStore").toString();
    public DatabaseProperties Database = new DatabaseProperties();
}

package refresh.configs;

import java.nio.file.Path;

import com.fasterxml.jackson.databind.node.ObjectNode;

import refresh.configs.properties.DatabaseProperties;

public class WorkerConfig extends Config {
    public int GetCurrentConfigVersion() {
        return 2;
    }

    protected void Migrate(int oldVer, ObjectNode oldConfig) {
        if (oldVer < 2) {
            // In version 2, database credentials were moved from root to DatabaseProperties.
            // Technically, we don't need migration code for this, as version 1 was never in a stable release,
            // instead this is intended to be example code (and to test migration).
            DatabaseProperties dbProperties = new DatabaseProperties();
            dbProperties.Host = oldConfig.remove("DatabaseHost").asText();
            dbProperties.Name = oldConfig.remove("DatabaseName").asText();
            dbProperties.User = oldConfig.remove("DatabaseUser").asText();
            dbProperties.Password = oldConfig.remove("DatabasePassword").asText();

            oldConfig.set("Database", mapper.valueToTree(dbProperties));
        }
    }

    public String DataStorePath = Path.of(WorkerFileSystem.GetDataDirectory().toString(), "dataStore").toString();
    public DatabaseProperties Database = new DatabaseProperties();
}

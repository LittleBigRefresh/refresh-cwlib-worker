package refresh.config;

import com.fasterxml.jackson.databind.JsonNode;

public class WorkerConfig extends Config {
    public int GetCurrentConfigVersion() {
        return 1;
    }

    protected void Migrate(int oldVer, JsonNode oldConfig) {
        // Nothing needed, yet
    }

    public String DataStorePath;
    public String DatabaseConnectionString;
}

package refresh.configs;

import java.io.IOException;

public class ConfigStore {
    public WorkerConfig Worker;

    public ConfigStore() throws IOException {
        this.Worker = Config.LoadFromJsonFile("cwlibWorker.json", WorkerConfig.class);
    }
}

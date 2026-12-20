package refresh.configs;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cwlib.ex.SerializationException;
import refresh.exceptions.WorkerException;

// Based on https://github.com/LittleBigRefresh/Bunkum/blob/main/Bunkum.Core/Configuration/Config.cs
public abstract class Config {
    private static final Logger logger = LogManager.getLogger();
    protected static ObjectMapper mapper = new ObjectMapper();
    protected Path Filepath;

    /**
     * The current schema version of the serialized config.
     */
    public int Version;

    /**
     * The expected schema version of the config. If the serialized config's version is too low, the config gets migrated.
     */
    public abstract int GetCurrentConfigVersion();

    /**
     * Allows sub-class types to apply migrations to the passed oldConfig if its schema version is lower than
     * what GetCurrentConfigVersion() returns. This method's purpose is to apply migrations by modifying the ObjectNode
     * passed by oldConfig, so LoadFromJsonFile could then deserialize it to an object of this sub-class' type.
     */
    protected abstract void Migrate(int oldVer, ObjectNode oldConfig);

    /**
     * Use this constructor to load from a file. The filename specified will be combined with what's set in
     * WORKER_DATA_FOLDER.
     */
    public static <T extends Config> T LoadFromJsonFile(String filename, Class<T> clazz) throws IOException, SerializationException {
        T config;

        try { 
            config = clazz.getDeclaredConstructor().newInstance(); 
        }
        catch (Exception ex)
        {
            throw new WorkerException(ex.getClass().getTypeName() + " happened while creating instance of " + clazz.getSimpleName() + " in LoadFromJsonFile(): " + ex.getMessage());
        }

        Path filepath = Path.of(WorkerFileSystem.GetDataDirectory().toString(), filename);
        boolean shouldSave = false;

        if (Files.exists(filepath)) {
            ObjectNode deserialized = (ObjectNode)(new ObjectMapper().readTree(Files.readString(filepath)));
            int serializedVersion = deserialized.get("Version").asInt();

            // Migrate if necessary (serialized version is lower than what we expect)
            if (serializedVersion < config.GetCurrentConfigVersion()) {
                try {
                    config.Migrate(serializedVersion, deserialized);
                }
                catch (NullPointerException ex) {
                    throw new WorkerException("NullPointerException happened while migrating " + clazz.getSimpleName() + " (" + filepath + ")! "
                        + "This likely means you've manually removed expected attributes, or you've manually modified your config version, so you'll have to fix this yourself.");
                }
                
                logger.info("Successfully migrated {} from version {} to {}!", clazz.getSimpleName(), serializedVersion, config.GetCurrentConfigVersion());
                shouldSave = true;
            }
            
            // The ObjectNode we parsed out of the file was adjusted, so now we can try deserializing.
            config = mapper.treeToValue(deserialized, clazz);
        }
        else {
            logger.info("A new {} is being created at {}.", clazz.getSimpleName(), filepath);
            shouldSave = true;
        }

        config.Filepath = filepath;
        config.Version = config.GetCurrentConfigVersion();

        // Now save the config if we've either migrated it, or newly created it.
        if (shouldSave) {
            config.SaveToJsonFile();
        }

        return config;
    }

    public void SaveToJsonFile() throws JsonProcessingException, IOException {
        logger.debug("Saving {} to {}.", this.getClass().getSimpleName(), this.Filepath);

        String reserialized = mapper
            // Ensure this config's formatting allows the operator to easily edit it in a text editor.
            .writerWithDefaultPrettyPrinter()
            .writeValueAsString(this);

        Files.writeString(this.Filepath, reserialized);
    }
}

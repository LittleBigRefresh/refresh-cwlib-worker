package refresh.workers.cwlib.jobs;

import java.io.File;
import java.io.IOException;

import refresh.workers.WorkContext;
import refresh.workers.WorkerJob;

public class StatelessTestJob extends WorkerJob {
    @Override
    public void executeJob(WorkContext context) throws IOException {
        File file = new File("/var/home/ich/Development/LBP/Refresh-DB/dataStore/");
        file.listFiles();

        // Just print the name of a random file
        File[] files = file.listFiles();
        int randomIndex = (int)(Math.random() * files.length);
        System.out.println("Stateless test job: file at random index " + randomIndex + " is named '" + files[randomIndex].getName() + "'.");
    }
}

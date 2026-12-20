package refresh.exceptions;

/**
 * Proper runtime exception for errors related to the worker (jobs, configs etc).
 */
public class WorkerException extends RuntimeException {
    public WorkerException(String message) {
        super(message);
    }
}

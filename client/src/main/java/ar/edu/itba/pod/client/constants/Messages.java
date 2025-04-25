package ar.edu.itba.pod.client.constants;

public class Messages {
    private Messages() {
        throw new AssertionError("This class should not be instantiated");
    }

    // PlatformAdminClient
    public static final String PLATFORM_ADDED = "\uD83D\uDE89 Platform #%d (%s) added%n";
    public static final String TRAIN_UNLOADED= "\\uD83D\\uDE85%s (%s) unloaded %d\\uD83E\\uDDCDin \\uD83D\\uDE89 Platform #%d (%s)%n";
    public static final String PLATFORM_IDLE= "\uD83D\uDE89 Platform #%d (%s) is IDLE%n";
    public static final String PLATFORM_CLOSED = "\uD83D\uDE89 Platform #%d (%s) is CLOSED%n";
    public static final String PLATFORM_OPEN = "\uD83D\uDE89 Platform #%d (%s) is OPEN%n";

    public static final String UNKNOWN_ACTION = "Unknown action: %s%n";
}

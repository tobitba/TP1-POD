package ar.edu.itba.pod.client.constants;

public class Messages {
    private Messages() {
        throw new AssertionError("This class should not be instantiated");
    }

    // PlatformAdminClient
    public static final String PLATFORM_ADDED = "\uD83D\uDE89 Platform #%d (%s) added%n";
    public static final String PLATFORM_IDLE= "\uD83D\uDE89 Platform #%d (%s) is IDLE%n";
    public static final String PLATFORM_CLOSED = "\uD83D\uDE89 Platform #%d (%s) is CLOSED%n";
    public static final String PLATFORM_OPEN = "\uD83D\uDE89 Platform #%d (%s) is OPEN%n";

    // TrainAdminClient
    public static final String TRAIN_PROCEED = "%s%s (%s) (%d\uD83E\uDDCD) proceed to \uD83D\uDE89 Platform #%d (%s)%n";
    public static final String TRAIN_SPLIT_AND_PROCEED = "\uD83D\uDE85\uD83D\uDE85%s (%s) (%d\uD83E\uDDCD) split and proceed to \uD83D\uDE89 Platform #%d (%s) and \uD83D\uDE89 Platform #%d (%s)%n";
    public static final String TRAIN_UNLOAD= "%s%s (%s) unloaded %d\uD83E\uDDCDin \uD83D\uDE89 Platform #%d (%s)%n";
    public static final String TRAIN_LOAD = "%s%s (%s) left \uD83D\uDE89 Platform #%d (%s) after loading %d\uD83E\uDDCD%n";
    public static final String TRAIN_WAITING = "%s%s (%s) (%d\uD83E\uDDCD) is waiting for a platform with %d trains ahead%n";
    public static final String TRAIN_READY_TO_LEAVE = "\uD83D\uDE85\uD83D\uDE85%s (%s) ready to leave \uD83D\uDE89 Platform #%d (%s)%n";
    public static final String TRAIN_REJOINED = "\uD83D\uDE85\uD83D\uDE85%s (%s) rejoined and left \uD83D\uDE89 Platform #%d (%s) after loading %d \uD83E\uDDCD%n";
    // AlertClient
    public static final String ALERT_REGISTERED = "\uD83D\uDE89 Platform #%d registered for alerts%n";
    public static final String ALERT_ANNOUNCEMENT = "\uD83D\uDE89 Platform #%d (%s) \uD83D\uDCE3\n %s%n";
    public static final String ALERT_UNREGISTERED = "\uD83D\uDE89 Platform #%d unregistered%n";

    // BoardClient
    public static final String LIVE_BOARD = "\n### LIVE BOARD ###";
    public static final String END_LIVE_BOARD = "###";
    public static final String BOARD_HEADER = "Platform | Size | Status";
    public static final String BOARD_FORMAT = "%-9d| %-5s| %s %s\n";
    public static final String SINGLE_TRAIN = "\uD83D\uDE85";
    public static final String DOUBLE_TRAIN = "\uD83D\uDE85\uD83D\uDE85";
    public static final String ANNOUNCEMENT = "\uD83D\uDCE3 %s";
    public static final String IDLE = "IDLE";
    public static final String CLOSED = "CLOSED";
    public static final String TRAIN = "%s%s (%s)";
    public static final String SET_ANNOUNCEMENT = "\uD83D\uDE89 Number and Announcement:";

    // ReportsClient
    public static final String WAITING_TRAIN = "%s (%s) (%d\uD83E\uDDCD)";

    // Errors
    public static final String UNKNOWN_ACTION = "Unknown action: %s%n";
    public static final String UNKNOWN_ALERT = "Unknown alert %n";
    public static final String FILE_WRITER_ERROR = "Error while creating or writing to file %s: %s %n";
}

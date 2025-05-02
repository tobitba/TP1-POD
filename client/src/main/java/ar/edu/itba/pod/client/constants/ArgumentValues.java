package ar.edu.itba.pod.client.constants;

public class ArgumentValues {

    private ArgumentValues() {
        throw new AssertionError("This class should not be instantiated");
    }

    // PlatformAdminClient
    public static final String ADD = "add";
    public static final String STATUS = "status";
    public static final String TOGGLE = "toggle";

    // AlertClient
    public static final String REGISTER = "register";
    public static final String UNREGISTER = "unregister";

    // BoardClient
    public static final String SNAPSHOT = "snapshot";
    public static final String LIVE = "live";

    // TrainsAdminClient
    public static final String REQUEST = "request";
    public static final String PROCEED = "proceed";
    public static final String DEPART = "depart";

    // ReportsClient
    public static final String WAITING = "waiting";
    public static final String LEFT = "left";
}

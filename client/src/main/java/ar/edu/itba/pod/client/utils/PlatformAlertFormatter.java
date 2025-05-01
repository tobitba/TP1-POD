package ar.edu.itba.pod.client.utils;
import ar.edu.itba.pod.client.constants.Messages;
import ar.edu.itba.pod.grpc.alert.PlatformAlert;
import ar.edu.itba.pod.grpc.alert.AlertType;
import shared.PlatformMessage;
import shared.TrainMessage;

import static ar.edu.itba.pod.client.constants.Messages.DOUBLE_TRAIN;
import static ar.edu.itba.pod.client.constants.Messages.SINGLE_TRAIN;

public class PlatformAlertFormatter {

    private PlatformAlertFormatter() {
        throw new AssertionError("This class should not be instantiated");
    }

    public static String format(PlatformAlert alert) {
        AlertType alertType = alert.getType();
        PlatformMessage platform = alert.getPlatform();

        int id = platform.getId();

        switch (alertType) {
            case ALERT_TYPE_REGISTER: {
                return String.format(Messages.ALERT_REGISTERED, id);
            }
            case ALERT_TYPE_STATUS:{
                String size = SizeMapper.toString(platform.getSize());
                if (alert.getPlatform().getIsOpen()){
                    return String.format(Messages.PLATFORM_OPEN, id, size);
                }
                else {
                    return String.format(Messages.PLATFORM_CLOSED, id, size);
                }
            }
            case ALERT_TYPE_PROCEED: {
                TrainMessage train = platform.getTrain();
                String platformSize = SizeMapper.toString(platform.getSize());
                String trainSize = SizeMapper.toString(train.getSize());
                String trainTraction = train.getHasDoubleTraction() ? DOUBLE_TRAIN : SINGLE_TRAIN;
                return String.format(Messages.TRAIN_PROCEED, trainTraction, train.getId(), trainSize, train.getOccupancy(), id, platformSize);
            }
            case ALERT_TYPE_UNLOAD: {
                TrainMessage train = platform.getTrain();
                String platformSize = SizeMapper.toString(platform.getSize());
                String trainSize = SizeMapper.toString(train.getSize());
                String trainTraction = train.getHasDoubleTraction() ? DOUBLE_TRAIN : SINGLE_TRAIN;
                return String.format(Messages.TRAIN_UNLOAD, trainTraction, train.getId(), trainSize, train.getOccupancy(), id, platformSize);
            }
            case ALERT_TYPE_LOAD: {
                TrainMessage train = platform.getTrain();
                String platformSize = SizeMapper.toString(platform.getSize());
                String trainSize = SizeMapper.toString(train.getSize());
                String trainTraction = train.getHasDoubleTraction() ? DOUBLE_TRAIN : SINGLE_TRAIN;
                return String.format(Messages.TRAIN_LOAD, trainTraction, train.getId(), trainSize, id, platformSize, train.getOccupancy());
            }
            case ALERT_TYPE_NEW_MESSAGE: {
                String size = SizeMapper.toString(platform.getSize());
                return String.format(Messages.ALERT_ANNOUNCEMENT, id, size, platform.getAnnouncement());
            }
            case ALERT_TYPE_UNREGISTER: {
                return String.format(Messages.ALERT_UNREGISTERED, id);
            }
            default:
                return Messages.UNKNOWN_ALERT; // Should never happen
        }
    }
}

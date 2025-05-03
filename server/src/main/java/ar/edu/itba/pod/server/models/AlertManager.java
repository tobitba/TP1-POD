package ar.edu.itba.pod.server.models;

import ar.edu.itba.pod.grpc.alert.AlertType;
import ar.edu.itba.pod.grpc.alert.PlatformAlert;
import ar.edu.itba.pod.server.exceptions.PlatformAlreadyRegistered;
import ar.edu.itba.pod.server.exceptions.PlatformNotRegistered;
import io.grpc.stub.StreamObserver;
import shared.PlatformMessage;
import shared.Size;
import shared.TrainMessage;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// TODO: ask if multiple observers can be registered to the same platform
public class AlertManager {
    private final Map<Integer, StreamObserver<PlatformAlert>> registeredPlatforms;

    public AlertManager() {
        this.registeredPlatforms = new ConcurrentHashMap<>();
    }

    public void addObserver(Integer id, StreamObserver<PlatformAlert> observer) {
        if (registeredPlatforms.containsKey(id)) {
            throw new PlatformAlreadyRegistered(id);
        }
        registeredPlatforms.putIfAbsent(id, observer);
        alert(observer, AlertType.ALERT_TYPE_REGISTER, PlatformMessage.newBuilder().setId(id).build());
    }

    public void removeObserver(Integer id) {
        if (!registeredPlatforms.containsKey(id)) {
            throw new PlatformNotRegistered(id);
        }
        StreamObserver<PlatformAlert> observer = registeredPlatforms.get(id);
        alert(observer, AlertType.ALERT_TYPE_UNREGISTER, PlatformMessage.newBuilder().setId(id).build());
        observer.onCompleted();
        registeredPlatforms.remove(id);
    }

    private void alert(StreamObserver<PlatformAlert> observer, AlertType alertType, PlatformMessage platformMessage) {
        observer.onNext(PlatformAlert.newBuilder().setType(alertType).setPlatform(platformMessage).build());
    }

    private void getAndAlert(AlertType alertType, PlatformMessage platformMessage) {
        final StreamObserver<PlatformAlert> observer = registeredPlatforms.get(platformMessage.getId());
        alert(observer, alertType, platformMessage);
    }

    public void alertStatus(Integer id, Size size, boolean isOpen) {
        if (registeredPlatforms.containsKey(id)) {
            final PlatformMessage platformMessage = shared.PlatformMessage
                    .newBuilder()
                    .setId(id)
                    .setSize(size)
                    .setIsOpen(isOpen)
                    .build();
            getAndAlert(AlertType.ALERT_TYPE_STATUS, platformMessage);
        }
    }

    public void alertProceed(Integer id, Size size, TrainMessage train) {
        if (registeredPlatforms.containsKey(id)) {
            final PlatformMessage platformMessage = shared.PlatformMessage
                    .newBuilder()
                    .setId(id)
                    .setSize(size)
                    .setTrain(train)
                    .build();
            getAndAlert(AlertType.ALERT_TYPE_PROCEED, platformMessage);
        }
    }

    public void alertUnload(Integer id, Size size, TrainMessage train) {
        if (registeredPlatforms.containsKey(id)) {
            final PlatformMessage platformMessage = shared.PlatformMessage
                    .newBuilder()
                    .setId(id)
                    .setSize(size)
                    .setTrain(train)
                    .build();
            getAndAlert(AlertType.ALERT_TYPE_UNLOAD, platformMessage);
        }
    }

    public void alertLoad(Integer id, Size size, TrainMessage train) {
        if (registeredPlatforms.containsKey(id)) {
            final PlatformMessage platformMessage = shared.PlatformMessage
                    .newBuilder()
                    .setId(id)
                    .setSize(size)
                    .setTrain(train)
                    .build();
            getAndAlert(AlertType.ALERT_TYPE_LOAD, platformMessage);
        }
    }

    public void alertNewMessage(Integer id, Size size, String announcement) {
        if (registeredPlatforms.containsKey(id)) {
            final PlatformMessage platformMessage = shared.PlatformMessage
                    .newBuilder()
                    .setId(id)
                    .setSize(size)
                    .setAnnouncement(announcement)
                    .build();
            getAndAlert(AlertType.ALERT_TYPE_NEW_MESSAGE, platformMessage);
        }
    }

}

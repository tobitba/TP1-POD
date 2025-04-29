package ar.edu.itba.pod.server.servants;
import ar.edu.itba.pod.grpc.alert.AlertServiceGrpc;
import ar.edu.itba.pod.server.models.AlertManager;
import io.grpc.stub.StreamObserver;
import com.google.protobuf.Int32Value;
import ar.edu.itba.pod.grpc.alert.PlatformAlert;
import ar.edu.itba.pod.grpc.alert.AlertType;
import shared.PlatformMessage;

public class AlertServant extends AlertServiceGrpc.AlertServiceImplBase {
    private final AlertManager alertManager;

    public AlertServant(AlertManager alertManager) {
        this.alertManager = alertManager;
    }

    @Override
    public void register(Int32Value request, StreamObserver<PlatformAlert> responseObserver){
        alertManager.registerObserver(request.getValue(), responseObserver);
    }

    @Override
    public void unregister(Int32Value request, StreamObserver<PlatformAlert> responseObserver){
        final int id = request.getValue();
        alertManager.unregisterObserver(id);
        responseObserver.onNext(PlatformAlert.newBuilder()
                .setType(AlertType.ALERT_TYPE_UNREGISTER)
                .setPlatform(PlatformMessage.newBuilder().setId(id).build())
                .build()
        );
        responseObserver.onCompleted();
    }

}

package ar.edu.itba.pod.server.servants;

import ar.edu.itba.pod.grpc.platform.PlatformAdminServiceGrpc;
import ar.edu.itba.pod.grpc.platform.SizeMessage;
import ar.edu.itba.pod.server.models.Platform;
import ar.edu.itba.pod.server.models.TrainStation;
import com.google.protobuf.Int32Value;
import io.grpc.stub.StreamObserver;
import shared.PlatformMessage;
import shared.Shared;

public class PlatformAdminServant extends PlatformAdminServiceGrpc.PlatformAdminServiceImplBase {

    private final TrainStation trainStation;

    public PlatformAdminServant(TrainStation trainStation) {
        this.trainStation = trainStation;
    }

    @Override
    public void add(SizeMessage request, StreamObserver<Int32Value> responseObserver) {
        int platformId = trainStation.addPlatform(request.getSize());
        responseObserver.onNext(Int32Value.of(platformId));
        responseObserver.onCompleted();
    }

    @Override
    public void status(Int32Value request, StreamObserver<PlatformMessage> responseObserver) {
        Platform platform = trainStation.getPlatformById(request.getValue());
        responseObserver.onNext(platform.toMessage());
        responseObserver.onCompleted();
    }

    @Override
    public void toggle(Int32Value request, StreamObserver<PlatformMessage> responseObserver) {
        Platform platform = trainStation.togglePlatform(request.getValue());
        responseObserver.onNext(platform.toMessage());
        responseObserver.onCompleted();
    }
}

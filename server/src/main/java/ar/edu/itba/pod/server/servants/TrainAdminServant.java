package ar.edu.itba.pod.server.servants;

import ar.edu.itba.pod.grpc.train.*;
import ar.edu.itba.pod.grpc.train.TrainAdminServiceGrpc;
import ar.edu.itba.pod.server.models.Platform;
import ar.edu.itba.pod.server.models.TrainStation;
import io.grpc.stub.StreamObserver;
import shared.PlatformMessage;
import shared.TrainMessage;

public class TrainAdminServant extends TrainAdminServiceGrpc.TrainAdminServiceImplBase {

    private final TrainStation trainStation;

    public TrainAdminServant(TrainStation trainStation) {
        this.trainStation = trainStation;
    }

    @Override
    public void request(TrainMessage request, StreamObserver<PlatformRequestMessage> responseObserver) {
        responseObserver.onNext(trainStation.requestPlatform(request));
        responseObserver.onCompleted();
    }

    @Override
    public void proceed(ProceedRequest request, StreamObserver<PlatformMessage> responseObserver) {
        Platform assignedPlatform = trainStation.assignPlatform(request.getTrainId(), request.getPlatformId());
        responseObserver.onNext(assignedPlatform.toMessage());
        responseObserver.onCompleted();
    }

    @Override
    public void depart(DepartRequest request, StreamObserver<DepartResponse> responseObserver) {
        DepartResponse res = trainStation.loadPassengersAndLeave(
                request.getPlatformId(),
                request.getTrainId(),
                request.getOccupancy()
        );
        responseObserver.onNext(res);
        responseObserver.onCompleted();
    }
}

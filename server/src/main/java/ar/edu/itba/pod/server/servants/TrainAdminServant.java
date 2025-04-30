package ar.edu.itba.pod.server.servants;

import ar.edu.itba.pod.grpc.train.DepartRequest;
import ar.edu.itba.pod.grpc.train.PlatformRequestMessage;
import ar.edu.itba.pod.grpc.train.ProceedRequest;
import ar.edu.itba.pod.grpc.train.TrainAdminServiceGrpc;
import ar.edu.itba.pod.grpc.platform.SizeMessage;
import ar.edu.itba.pod.server.models.TrainStation;
import com.google.protobuf.Int32Value;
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
        trainStation.requestPlatform(request);
        super.request(request, responseObserver);
    }

    @Override
    public void proceed(ProceedRequest request, StreamObserver<PlatformMessage> responseObserver) {
        super.proceed(request, responseObserver);
    }

    @Override
    public void depart(DepartRequest request, StreamObserver<PlatformMessage> responseObserver) {
        super.depart(request, responseObserver);
    }
}

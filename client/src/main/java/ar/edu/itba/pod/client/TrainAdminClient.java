package ar.edu.itba.pod.client;

import ar.edu.itba.pod.client.constants.ArgumentValues;
import ar.edu.itba.pod.client.constants.Arguments;
import ar.edu.itba.pod.grpc.train.PlatformRequestMessage;
import ar.edu.itba.pod.grpc.train.DepartResponse;
import ar.edu.itba.pod.client.utils.SizeMapper;
import ar.edu.itba.pod.grpc.train.PlatformRequestMessage;
import ar.edu.itba.pod.grpc.train.ProceedRequest;
import ar.edu.itba.pod.grpc.train.TrainAdminServiceGrpc;
import io.grpc.ManagedChannel;

import static ar.edu.itba.pod.client.constants.Messages.*;

public class TrainAdminClient extends Client {

    public static void main(String[] args) {
        TrainAdminClient client = new TrainAdminClient();

        try {
            client.run(client.getChannel());
        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
        }

        client.shutdown();
    }

    @Override
    public void run(ManagedChannel channel) throws RuntimeException {
        TrainAdminServiceGrpc.TrainAdminServiceBlockingStub stub = TrainAdminServiceGrpc.newBlockingStub(channel);
        String action = System.getProperty(Arguments.ACTION);

        switch (action) {
            case ArgumentValues.REQUEST -> request(stub);
            case ArgumentValues.PROCEED -> proceed(stub);
            case ArgumentValues.DEPART -> depart(stub);
            default -> System.out.printf(UNKNOWN_ACTION, action);
        }
    }

    private PlatformRequestMessage getPlatformRequestMessage(TrainAdminServiceGrpc.TrainAdminServiceBlockingStub stub) {
        String trainId = System.getProperty(Arguments.ID);
        String size = System.getProperty(Arguments.SIZE);
        String traction = System.getProperty(Arguments.TRACTION);
        String occupancy = System.getProperty(Arguments.OCCUPANCY);
        shared.TrainMessage.Builder builder = shared.TrainMessage.newBuilder().setId(trainId);

        if (size != null && occupancy != null) {
            boolean hasDoubleTraction;
            if (traction != null) {
                switch (traction) {
                    case "simple" -> hasDoubleTraction = false;
                    case "double" -> hasDoubleTraction = true;
                    default -> throw new IllegalArgumentException("Invalid traction: " + traction);
                }
            } else {
                hasDoubleTraction = false;
            }
            builder.setId(trainId)
                    .setSize(SizeMapper.fromString(size))
                    .setOccupancy(Integer.parseInt(occupancy))
                    .setHasDoubleTraction(hasDoubleTraction);

        }
        return stub.request(builder.build());
    }

    private void printRequest(PlatformRequestMessage message) {
        shared.TrainMessage train = message.getTrain();
        String trainId = train.getId();
        String trainSize = SizeMapper.toString(train.getSize());
        int trainOccupancy = train.getOccupancy();
        String trainTraction = train.getHasDoubleTraction() ? DOUBLE_TRAIN : SINGLE_TRAIN;
        if (message.hasPlatform1()) {
            shared.PlatformMessage platform1 = message.getPlatform1();
            int platform1Id = platform1.getId();
            String platform1Size = SizeMapper.toString(platform1.getSize());
            if (message.hasPlatform2()) {
                shared.PlatformMessage platform2 = message.getPlatform2();
                System.out.printf(TRAIN_SPLIT_AND_PROCEED,
                        trainId, trainSize, trainOccupancy,
                        platform1Id, platform1Size, platform2.getId(),
                        SizeMapper.toString(platform2.getSize()));
            } else {
                System.out.printf(TRAIN_PROCEED,
                        trainTraction, trainId, trainSize, trainOccupancy,
                        platform1Id, platform1Size);
            }
        } else {
            System.out.printf(TRAIN_WAITING,
                    trainTraction, trainId, trainSize,
                    trainOccupancy, message.getQueueSize());
        }
    }

    private void request(TrainAdminServiceGrpc.TrainAdminServiceBlockingStub stub) {
        PlatformRequestMessage message = getPlatformRequestMessage(stub);
        printRequest(message);
    }

    private void proceed(TrainAdminServiceGrpc.TrainAdminServiceBlockingStub stub) {
        int platformId = Integer.parseInt(System.getProperty(Arguments.PLATFORM));
        String trainId = System.getProperty(Arguments.ID);
        shared.PlatformMessage platform = stub.proceed(ProceedRequest.newBuilder().setPlatformId(platformId).setTrainId(trainId).build());
        String platformSize = SizeMapper.toString(platform.getSize());
        shared.TrainMessage train = platform.getTrain();
        String trainTraction = train.getHasDoubleTraction() ? DOUBLE_TRAIN : SINGLE_TRAIN;
        String trainSize = SizeMapper.toString(train.getSize());
        System.out.printf(TRAIN_UNLOAD, trainTraction, train.getId(), trainSize, train.getOccupancy(), platformId, platformSize);
    }

    private void depart(TrainAdminServiceGrpc.TrainAdminServiceBlockingStub stub) {
        String trainId = System.getProperty(Arguments.ID);
        int platformId = Integer.parseInt(System.getProperty(Arguments.PLATFORM));
        int occupancy = Integer.parseInt(System.getProperty(Arguments.OCCUPANCY));
        DepartResponse response = stub.depart(ar.edu.itba.pod.grpc.train.DepartRequest.newBuilder().setTrainId(trainId).setPlatformId(platformId).setOccupancy(occupancy).build());
        shared.PlatformMessage platform = response.getPlatform();
        String trainSize = SizeMapper.toString(platform.getTrain().getSize());
        if (response.hasIsReadyToLeave()) {
            if (response.getIsReadyToLeave()) {
                System.out.printf(TRAIN_READY_TO_LEAVE,trainId, trainSize,platformId, SizeMapper.toString(platform.getSize()));
            } else {
                occupancy = platform.getTrain().getOccupancy();
                System.out.printf(TRAIN_REJOINED,trainId, trainSize,platformId, SizeMapper.toString(platform.getSize()),occupancy);
            }
        } else {
            System.out.printf(TRAIN_LOAD,SINGLE_TRAIN,trainId, trainSize,platformId, SizeMapper.toString(platform.getSize()),occupancy);
        }
    }
}

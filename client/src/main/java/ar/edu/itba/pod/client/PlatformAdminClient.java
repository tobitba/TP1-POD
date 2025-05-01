package ar.edu.itba.pod.client;

import ar.edu.itba.pod.client.constants.ArgumentValues;
import ar.edu.itba.pod.client.constants.Arguments;
import ar.edu.itba.pod.client.constants.Messages;
import ar.edu.itba.pod.client.utils.SizeMapper;
import ar.edu.itba.pod.grpc.platform.PlatformAdminServiceGrpc;
import ar.edu.itba.pod.grpc.platform.SizeMessage;
import com.google.protobuf.Int32Value;
import io.grpc.ManagedChannel;
import shared.PlatformMessage;
import shared.TrainMessage;


import static ar.edu.itba.pod.client.constants.Messages.DOUBLE_TRAIN;
import static ar.edu.itba.pod.client.constants.Messages.SINGLE_TRAIN;

public class PlatformAdminClient extends Client {

    public static void main(String[] args){

        PlatformAdminClient client = new PlatformAdminClient();

        try {
            client.run(client.getChannel());
        }
        catch (InterruptedException | RuntimeException e){
            System.out.println(e.getMessage());
        }

        client.shutdown();
    }

    @Override
    public void run(ManagedChannel channel) throws InterruptedException {
        PlatformAdminServiceGrpc.PlatformAdminServiceBlockingStub stub = PlatformAdminServiceGrpc.newBlockingStub(channel);

        final String action = System.getProperty(Arguments.ACTION);

        switch (action){
            case ArgumentValues.ADD: {
                final String size = System.getProperty(Arguments.SIZE);
                final SizeMessage sizeTypeMessage = SizeMessage.newBuilder()
                        .setSize(SizeMapper.fromString(size))
                        .build();
                final Int32Value response = stub.add(sizeTypeMessage);
                System.out.printf(Messages.PLATFORM_ADDED, response.getValue(), size);
                break;
            }
            case ArgumentValues.STATUS: {
                final int platformId = Integer.parseInt(System.getProperty(Arguments.PLATFORM));
                final PlatformMessage platformMessage = stub.status(Int32Value.of(platformId));
                final boolean isOpen = platformMessage.getIsOpen();
                final String size = SizeMapper.toString(platformMessage.getSize());
                if (isOpen){
                    if (platformMessage.hasTrain()){
                        final TrainMessage train = platformMessage.getTrain();
                        String trainTraction = train.getHasDoubleTraction() ? DOUBLE_TRAIN : SINGLE_TRAIN;
                        System.out.printf(Messages.TRAIN_UNLOAD,
                                trainTraction, train.getId(), train.getSize(), train.getOccupancy(), platformId, size);
                    }
                    else {
                        System.out.printf(Messages.PLATFORM_IDLE, platformId, size);
                    }
                }
                else {
                    System.out.printf(Messages.PLATFORM_CLOSED, platformId, size);
                }
                break;
            }
            case ArgumentValues.TOGGLE: {
                final int platformId = Integer.parseInt(System.getProperty(Arguments.PLATFORM));
                final PlatformMessage platformMessage = stub.toggle(Int32Value.of(platformId));
                final boolean isOpen = platformMessage.getIsOpen();
                final String size = SizeMapper.toString(platformMessage.getSize());
                if (isOpen){
                    System.out.printf(Messages.PLATFORM_OPEN, platformId, size);
                }
                else {
                    System.out.printf(Messages.PLATFORM_CLOSED, platformId, size);
                }
                break;
            }
            default:
                System.out.printf(Messages.UNKNOWN_ACTION, action);
        }
    }
}

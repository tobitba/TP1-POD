package ar.edu.itba.pod.client;

import ar.edu.itba.pod.client.constants.Arguments;
import ar.edu.itba.pod.client.constants.Messages;
import ar.edu.itba.pod.client.utils.SizeMapper;
import ar.edu.itba.pod.grpc.platform.PlatformAdminServiceGrpc;
import ar.edu.itba.pod.grpc.platform.SizeMessage;
import com.google.protobuf.Int32Value;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import shared.Size;
import shared.PlatformMessage;
import shared.TrainMessage;

import java.util.concurrent.TimeUnit;

public class PlatformAdminClient {
    public static void main(String[] args) throws InterruptedException {
        ManagedChannel channel = ManagedChannelBuilder.forTarget(System.getProperty(Arguments.SERVER_ADDRESS))
                .usePlaintext()
                .build();

        final String action = System.getProperty(Arguments.ACTION);

        PlatformAdminServiceGrpc.PlatformAdminServiceBlockingStub stub = PlatformAdminServiceGrpc.newBlockingStub(channel);

        switch (action){
            case "add": {
                final String sizeType = System.getProperty(Arguments.SIZE);
                final Size size = SizeMapper.fromString(sizeType);
                final SizeMessage sizeTypeMessage = SizeMessage.newBuilder()
                        .setSize(size)
                        .build();
                final Int32Value response = stub.add(sizeTypeMessage);
                System.out.printf(Messages.PLATFORM_ADDED, response.getValue(), size);
                break;
            }
            case "status": {
                final int platformId = Integer.parseInt(System.getProperty(Arguments.PLATFORM));
                final PlatformMessage platformMessage = stub.status(Int32Value.of(platformId));
                final boolean isOpen = platformMessage.getIsOpen();
                if (isOpen){
                    if (platformMessage.hasTrain()){
                        final TrainMessage train = platformMessage.getTrain();
                        System.out.printf(Messages.TRAIN_UNLOADED,
                                train.getId(), train.getSize(), train.getOccupancy(), platformId, platformMessage.getSize());
                    }
                    else {
                        System.out.printf(Messages.PLATFORM_IDLE, platformId, platformMessage.getSize());
                    }
                }
                else {
                    System.out.printf(Messages.PLATFORM_CLOSED, platformId, platformMessage.getSize());
                }
                break;
            }
            case "toggle": {
                final int platformId = Integer.parseInt(System.getProperty(Arguments.PLATFORM));
                final PlatformMessage platformMessage = stub.toggle(Int32Value.of(platformId));
                final boolean isOpen = platformMessage.getIsOpen();
                if (isOpen){
                    System.out.printf(Messages.PLATFORM_OPEN, platformId, platformMessage.getSize());
                }
                else {
                    System.out.printf(Messages.PLATFORM_CLOSED, platformId, platformMessage.getSize());
                }
                break;
            }
            default:
                System.out.printf(Messages.UNKNOWN_ACTION, action);
                channel.shutdownNow().awaitTermination(5, TimeUnit.SECONDS);
                System.exit(1);
        }

        channel.shutdownNow().awaitTermination(5, TimeUnit.SECONDS);

    }
}

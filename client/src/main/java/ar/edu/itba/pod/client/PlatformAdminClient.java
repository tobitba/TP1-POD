package ar.edu.itba.pod.client;

import ar.edu.itba.pod.client.utils.SizeMapper;
import ar.edu.itba.pod.grpc.platform.PlatformAdminServiceGrpc;
import ar.edu.itba.pod.grpc.platform.SizeMessage;
import com.google.protobuf.Int32Value;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import shared.Size;
import shared.PlatformMessage;
import shared.TrainMessage;

import java.util.concurrent.TimeUnit;

public class PlatformAdminClient {
    private static final Logger logger = LoggerFactory.getLogger(PlatformAdminClient.class);

    public static void main(String[] args) throws InterruptedException {
        ManagedChannel channel = ManagedChannelBuilder.forTarget(System.getProperty("serverAddress"))
                .usePlaintext()
                .build();

        final String action = System.getProperty("action");

        PlatformAdminServiceGrpc.PlatformAdminServiceBlockingStub stub = PlatformAdminServiceGrpc.newBlockingStub(channel);

        switch (action){
            case "add": {
                final String sizeType = System.getProperty("size");
                final Size size = SizeMapper.fromString(sizeType);
                final SizeMessage sizeTypeMessage = SizeMessage.newBuilder()
                        .setSize(size)
                        .build();
                final Int32Value response = stub.add(sizeTypeMessage);
                logger.info(String.format("\uD83D\uDE89 Platform #%d (%s) added\n", response.getValue(), size));
                break;
            }
            case "status": {
                final int platformId = Integer.parseInt(System.getProperty("platform"));
                final PlatformMessage platformMessage = stub.status(Int32Value.of(platformId));
                final boolean isOpen = platformMessage.getIsOpen();
                if (isOpen){
                    if (platformMessage.hasTrain()){
                        final TrainMessage train = platformMessage.getTrain();
                        logger.info(String.format("\uD83D\uDE85%s (%s) unloaded %d\uD83E\uDDCDin \uD83D\uDE89 Platform #%d (%s)",
                                train.getId(), train.getSize(), train.getOccupancy(), platformId, platformMessage.getSize()));
                    }
                    else {
                        logger.info(String.format("\uD83D\uDE89 Platform #%d (%s) is IDLE", platformId, platformMessage.getSize()));
                    }
                }
                else {
                    logger.info(String.format("\uD83D\uDE89 Platform #%d (%s) is CLOSED", platformId, platformMessage.getSize()));
                }
                break;
            }
            case "toggle": {
                final int platformId = Integer.parseInt(System.getProperty("platform"));
                final PlatformMessage platformMessage = stub.toggle(Int32Value.of(platformId));
                final boolean isOpen = platformMessage.getIsOpen();
                if (isOpen){
                    logger.info(String.format("\uD83D\uDE89 Platform #%d (%s) is OPEN", platformId, platformMessage.getSize()));
                }
                else {
                    logger.info(String.format("\uD83D\uDE89 Platform #%d (%s) is CLOSED", platformId, platformMessage.getSize()));
                }
                break;
            }
            default:
                System.exit(1);
        }

        channel.shutdownNow().awaitTermination(5, TimeUnit.SECONDS);

    }
}

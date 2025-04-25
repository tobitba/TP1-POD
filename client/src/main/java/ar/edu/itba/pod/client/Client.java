package ar.edu.itba.pod.client;

import ar.edu.itba.pod.client.constants.Arguments;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

public abstract class Client {
    private final ManagedChannel channel;

    public Client(){
        channel = ManagedChannelBuilder.forTarget(System.getProperty(Arguments.SERVER_ADDRESS))
                .usePlaintext()
                .build();
    }

    public ManagedChannel getChannel() {
        return channel;
    }
}

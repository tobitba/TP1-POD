package ar.edu.itba.pod.server;

import ar.edu.itba.pod.server.interceptors.GlobalExceptionHandlerInterceptor;
import ar.edu.itba.pod.server.models.AlertManager;
import ar.edu.itba.pod.server.models.BoardManager;
import ar.edu.itba.pod.server.models.Platform;
import ar.edu.itba.pod.server.models.TrainStation;
import ar.edu.itba.pod.server.servants.AlertServant;
import ar.edu.itba.pod.server.servants.BoardServant;
import ar.edu.itba.pod.server.servants.PlatformAdminServant;
import ar.edu.itba.pod.server.servants.ReportsServant;
import io.grpc.ServerBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.concurrent.CopyOnWriteArrayList;

public class Server {
    private static Logger logger = LoggerFactory.getLogger(Server.class);

    public static void main(String[] args) throws InterruptedException, IOException {
        logger.info(" Server Starting ...");
        final CopyOnWriteArrayList<Platform> orderedPlatforms = new CopyOnWriteArrayList<>();
        final Map<shared.Size, ConcurrentSkipListSet<Platform>> platforms = new EnumMap<>(shared.Size.class);
        for (shared.Size size : shared.Size.values()) {
            platforms.put(size, new ConcurrentSkipListSet<>());
        }
        BoardManager boardManager = new BoardManager(orderedPlatforms);
        AlertManager alertManager = new AlertManager();
        TrainStation trainStation = new TrainStation(platforms, orderedPlatforms, boardManager, alertManager);
        int port = 50051;
        io.grpc.Server server = ServerBuilder.forPort(port)
                .addService(new PlatformAdminServant(trainStation))
                .addService(new BoardServant(boardManager))
                .addService(new AlertServant(trainStation))
                .addService(new ReportsServant(trainStation))
                .intercept(new GlobalExceptionHandlerInterceptor())
                .build();
        server.start();
        logger.info("Server started, listening on " + port);
        server.awaitTermination();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            logger.info("Shutting down gRPC server since JVM is shutting down");
            server.shutdown();
            logger.info("Server shut down");
        }));
    }
}

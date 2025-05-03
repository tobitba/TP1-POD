package ar.edu.itba.pod.server;

import ar.edu.itba.pod.server.exceptions.PlatformClosed;
import ar.edu.itba.pod.server.models.TrainStation;
import org.junit.jupiter.api.Test;
import shared.Size;

import static org.junit.jupiter.api.Assertions.*;

class TrainAdminServiceTest extends TrainStationTest {
    @org.junit.jupiter.api.BeforeEach
    void setUp() {
        createPlatforms();
    }

    private void createPlatforms() {
        trainStation.addPlatform(Size.SIZE_L);
        trainStation.addPlatform(Size.SIZE_M);
        trainStation.addPlatform(Size.SIZE_M);
    }

    @org.junit.jupiter.api.AfterEach
    void tearDown() {
        trainStation = new TrainStation(boardManager, alertManager);
    }


    @Test
    public final void firstRequest() {
        shared.TrainMessage train1 = shared.TrainMessage.newBuilder().setId("ABC123").setOccupancy(20).setSize(Size.SIZE_L).setHasDoubleTraction(true).build();
        ar.edu.itba.pod.grpc.train.PlatformRequestMessage message = trainStation.requestPlatform(train1);
        assertEquals(1, message.getPlatform1().getId());
        assertEquals(Size.SIZE_L, message.getPlatform1().getSize());
    }

    @Test
    public final void firstProceed() {
        int occupancy = 20;
        shared.TrainMessage train1 = shared.TrainMessage.newBuilder().setHasDoubleTraction(true).setId("ABC123").setOccupancy(occupancy).setSize(Size.SIZE_L).build();
        ar.edu.itba.pod.grpc.train.PlatformRequestMessage message = trainStation.requestPlatform(train1);
        ar.edu.itba.pod.grpc.train.ProceedResponse response = trainStation.proceedToPlatform(train1.getId(), message.getPlatform1().getId());
        assertEquals(occupancy, response.getPlatform().getTrain().getOccupancy());
        assertEquals(1, response.getPlatform().getId());

    }

    @Test
    public final void proceedToOccupiedPlatform() {
        shared.TrainMessage train1 = shared.TrainMessage.newBuilder().setHasDoubleTraction(true).setId("ABC123").setOccupancy(20).setSize(Size.SIZE_L).build();
        ar.edu.itba.pod.grpc.train.PlatformRequestMessage message = trainStation.requestPlatform(train1);
        trainStation.togglePlatform(message.getPlatform1().getId());
        assertThrows(PlatformClosed.class, () -> trainStation.proceedToPlatform(train1.getId(), message.getPlatform1().getId()));
    }

    @Test
    public final void splitRequest() {
        shared.TrainMessage train1 = shared.TrainMessage.newBuilder().setId("ABC123").setOccupancy(20).setSize(Size.SIZE_L).setHasDoubleTraction(true).build();
        shared.TrainMessage train2 = shared.TrainMessage.newBuilder().setId("DEF456").setOccupancy(20).setSize(Size.SIZE_L).setHasDoubleTraction(true).build();
        //this request should give train 1 platform 1
        trainStation.requestPlatform(train1);
        trainStation.proceedToPlatform(train1.getId(), 1);
        //Since platform 1 (size L) is busy, the request for train 2 should indicate split and proceed
        ar.edu.itba.pod.grpc.train.PlatformRequestMessage message = trainStation.requestPlatform(train2);
        assertEquals(2, message.getPlatform1().getId());
        assertEquals(Size.SIZE_M, message.getPlatform1().getSize());
        assertEquals(3, message.getPlatform2().getId());
        assertEquals(Size.SIZE_M, message.getPlatform2().getSize());
    }

    @Test
    public final void notFirstInLineTrain() {
        shared.TrainMessage train1 = shared.TrainMessage.newBuilder().setId("ABC123").setOccupancy(20).setSize(Size.SIZE_L).setHasDoubleTraction(true).build();
        shared.TrainMessage train2 = shared.TrainMessage.newBuilder().setId("DEF456").setOccupancy(20).setSize(Size.SIZE_L).setHasDoubleTraction(true).build();
        trainStation.requestPlatform(train1);
        trainStation.requestPlatform(train2);
        assertThrows(IllegalArgumentException.class, () -> trainStation.proceedToPlatform(train2.getId(), 1));
    }

    @Test
    public final void notValidPlatformIdForProceed() {
        shared.TrainMessage train1 = shared.TrainMessage.newBuilder().setId("ABC123").setOccupancy(20).setSize(Size.SIZE_L).setHasDoubleTraction(true).build();
        trainStation.requestPlatform(train1);
        assertThrows(IllegalArgumentException.class, () -> trainStation.proceedToPlatform(train1.getId(), 2));
    }

    @Test
    public final void depart() {
        shared.TrainMessage train1 = shared.TrainMessage.newBuilder().setId("ABC123").setOccupancy(20).setSize(Size.SIZE_L).setHasDoubleTraction(false).build();
        ar.edu.itba.pod.grpc.train.PlatformRequestMessage message = trainStation.requestPlatform(train1);
        trainStation.proceedToPlatform(train1.getId(), message.getPlatform1().getId());
        ar.edu.itba.pod.grpc.train.DepartResponse response = trainStation.loadPassengersAndLeave(message.getPlatform1().getId(), train1.getId(), 20);
        assertEquals(20, response.getPlatform().getTrain().getOccupancy());
    }

    @Test
    public final void watingTrains() {
        shared.TrainMessage train1 = shared.TrainMessage.newBuilder().setId("ABC123").setOccupancy(20).setSize(Size.SIZE_L).setHasDoubleTraction(true).build();
        shared.TrainMessage train2 = shared.TrainMessage.newBuilder().setId("DEF456").setOccupancy(20).setSize(Size.SIZE_L).setHasDoubleTraction(true).build();
        shared.TrainMessage train3 = shared.TrainMessage.newBuilder().setId("DSD256").setOccupancy(20).setSize(Size.SIZE_L).setHasDoubleTraction(true).build();
        ar.edu.itba.pod.grpc.train.PlatformRequestMessage message1 = trainStation.requestPlatform(train1);
        ar.edu.itba.pod.grpc.train.PlatformRequestMessage message2 = trainStation.requestPlatform(train2);
        ar.edu.itba.pod.grpc.train.PlatformRequestMessage message3 = trainStation.requestPlatform(train3);
        assertEquals(0, message1.getQueueSize());
        assertEquals(1, message2.getQueueSize());
        assertEquals(2, message3.getQueueSize());

    }

    @Test
    public final void alreadyInPlatformRequest() {
        shared.TrainMessage train1 = shared.TrainMessage.newBuilder().setId("ABC123").setOccupancy(20).setSize(Size.SIZE_L).setHasDoubleTraction(true).build();
        ar.edu.itba.pod.grpc.train.PlatformRequestMessage message = trainStation.requestPlatform(train1);
        trainStation.proceedToPlatform(train1.getId(), message.getPlatform1().getId());
        assertThrows(IllegalArgumentException.class, () -> trainStation.requestPlatform(train1));
    }

    @Test
    public final void alreadyInLeftRequest() {
        shared.TrainMessage train1 = shared.TrainMessage.newBuilder().setId("ABC123").setOccupancy(20).setSize(Size.SIZE_L).setHasDoubleTraction(false).build();
        ar.edu.itba.pod.grpc.train.PlatformRequestMessage message = trainStation.requestPlatform(train1);
        trainStation.proceedToPlatform(train1.getId(), message.getPlatform1().getId());
        trainStation.loadPassengersAndLeave(message.getPlatform1().getId(), train1.getId(), 20);
        assertThrows(IllegalArgumentException.class, () -> trainStation.requestPlatform(train1));
    }

    @Test
    public final void departForClosedPlatform() {
        trainStation.togglePlatform(1);
        assertThrows(IllegalArgumentException.class, () -> trainStation.loadPassengersAndLeave(1, "ABC123", 20));
    }

    @Test
    public final void departForIdlePlatform() {
        assertThrows(IllegalArgumentException.class, () -> trainStation.loadPassengersAndLeave(1, "ABC123", 20));
    }


}
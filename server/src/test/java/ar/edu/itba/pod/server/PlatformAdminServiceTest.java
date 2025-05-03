package ar.edu.itba.pod.server;

import ar.edu.itba.pod.server.exceptions.PlatformDoesNotExist;
import ar.edu.itba.pod.server.exceptions.PlatformNotIdle;
import org.junit.jupiter.api.Test;
import shared.Size;

import static org.junit.jupiter.api.Assertions.*;

public class PlatformAdminServiceTest extends TrainStationTest {
    @Test
    public void addPlatform() {
        assertEquals(1, trainStation.addPlatform(Size.SIZE_S));
    }

    @Test
    public final void addAndTogglePlatformTest() {
        int id = trainStation.addPlatform(Size.SIZE_S);
        assertTrue(trainStation.getPlatformById(id).isOpen());
        trainStation.togglePlatform(id);
        assertFalse(trainStation.getPlatformById(id).isOpen());
    }

    @Test
    public final void nonExistentPlatformTest() {
        //this method both for status and toggle requests
        assertThrows(PlatformDoesNotExist.class, () -> trainStation.getPlatformById(100));
    }

    @Test
    public void toggleBusyPlatform(){
        trainStation.addPlatform(Size.SIZE_S);
        shared.TrainMessage train1 = shared.TrainMessage.newBuilder().setHasDoubleTraction(true).setId("ABC123").setOccupancy(20).setSize(Size.SIZE_S).build();
        ar.edu.itba.pod.grpc.train.PlatformRequestMessage message = trainStation.requestPlatform(train1);
        trainStation.proceedToPlatform(train1.getId(),message.getPlatform1().getId());
        assertThrows(PlatformNotIdle.class, () -> trainStation.togglePlatform(message.getPlatform1().getId()));
    }


}

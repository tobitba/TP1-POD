package ar.edu.itba.pod.server;

import org.junit.jupiter.api.Test;
import shared.Size;

import static org.junit.jupiter.api.Assertions.*;

public class PlatformAdminServiceTest extends TrainStationTest {
    @Test
    public void addPlatform() {
        assertEquals(trainStation.addPlatform(Size.SIZE_S), 1);
    }

    @Test
    public final void addAndTogglePlatformTest() {
        int id = trainStation.addPlatform(Size.SIZE_S);
        assertTrue(trainStation.getPlatformById(id).isOpen());
        trainStation.togglePlatform(id);
        assertFalse(trainStation.getPlatformById(id).isOpen());
    }
}

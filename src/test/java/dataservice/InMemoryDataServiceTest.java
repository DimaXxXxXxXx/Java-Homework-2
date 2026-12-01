package dataservice;

import dataservice.core.InMemoryDataService;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryDataServiceTest {

    private final InMemoryDataService service = new InMemoryDataService();

    @Test
    void savesReplacesFindsAndDeletes() {
        service.saveData("k", "v1");
        assertEquals(Optional.of("v1"), service.findDataByKey("k"));

        service.saveData("k", "v2");
        assertEquals(Optional.of("v2"), service.findDataByKey("k"));

        assertTrue(service.deleteData("k"));
        assertEquals(Optional.empty(), service.findDataByKey("k"));
        assertFalse(service.deleteData("k"));
    }

    @Test
    void rejectsNulls() {
        assertThrows(NullPointerException.class, () -> service.findDataByKey(null));
        assertThrows(NullPointerException.class, () -> service.saveData(null, "v"));
        assertThrows(NullPointerException.class, () -> service.saveData("k", null));
        assertThrows(NullPointerException.class, () -> service.deleteData(null));
    }

    @Test
    void storesBlankStrings() {
        service.saveData("k", "");
        assertEquals(Optional.of(""), service.findDataByKey("k"));
    }
}
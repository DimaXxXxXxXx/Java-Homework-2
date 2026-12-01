package dataservice;

import dataservice.api.DataService;
import dataservice.core.InMemoryDataService;
import dataservice.decorator.LoggingDataServiceDecorator;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class LoggingDataServiceDecoratorTest {

    @Test
    void logsExactMessages() {
        List<String> logs = new ArrayList<>();
        DataService service = new LoggingDataServiceDecorator(new InMemoryDataService(), logs::add);

        service.saveData("k", "v");
        service.findDataByKey("k");
        service.findDataByKey("missing");
        service.deleteData("k");
        service.deleteData("k");

        assertEquals(List.of(
                "save key=k",
                "find key=k found=true",
                "find key=missing found=false",
                "delete key=k deleted=true",
                "delete key=k deleted=false"
        ), logs);
    }

    @Test
    void noLogOnDelegateException() {
        List<String> logs = new ArrayList<>();
        DataService failing = new DataService() {
            @Override public Optional<String> findDataByKey(String key) { throw new IllegalStateException(); }
            @Override public void saveData(String key, String data) { throw new IllegalStateException(); }
            @Override public boolean deleteData(String key) { throw new IllegalStateException(); }
        };
        DataService service = new LoggingDataServiceDecorator(failing, logs::add);

        assertThrows(IllegalStateException.class, () -> service.findDataByKey("k"));
        assertThrows(IllegalStateException.class, () -> service.saveData("k", "v"));
        assertThrows(IllegalStateException.class, () -> service.deleteData("k"));
        assertTrue(logs.isEmpty());
    }
}
package dataservice;

import dataservice.api.DataService;
import dataservice.decorator.ValidationDataServiceDecorator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ValidationDataServiceDecoratorTest {

    static final class RecordingService implements DataService {
        int calls;
        @Override public Optional<String> findDataByKey(String key) { calls++; return Optional.empty(); }
        @Override public void saveData(String key, String data) { calls++; }
        @Override public boolean deleteData(String key) { calls++; return false; }
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "   ", "\t\n"})
    void rejectsBlankKey(String key) {
        RecordingService delegate = new RecordingService();
        DataService service = new ValidationDataServiceDecorator(delegate);

        assertThrows(IllegalArgumentException.class, () -> service.findDataByKey(key));
        assertThrows(IllegalArgumentException.class, () -> service.saveData(key, "v"));
        assertThrows(IllegalArgumentException.class, () -> service.deleteData(key));
        assertEquals(0, delegate.calls);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "   "})
    void rejectsBlankValue(String value) {
        RecordingService delegate = new RecordingService();
        DataService service = new ValidationDataServiceDecorator(delegate);

        assertThrows(IllegalArgumentException.class, () -> service.saveData("k", value));
        assertEquals(0, delegate.calls);
    }

    @Test
    void rejectsNulls() {
        DataService service = new ValidationDataServiceDecorator(new RecordingService());
        assertThrows(NullPointerException.class, () -> service.findDataByKey(null));
        assertThrows(NullPointerException.class, () -> service.saveData(null, "v"));
        assertThrows(NullPointerException.class, () -> service.saveData("k", null));
        assertThrows(NullPointerException.class, () -> service.deleteData(null));
    }

    @Test
    void acceptsLength1000AndRejects1001() {
        RecordingService delegate = new RecordingService();
        DataService service = new ValidationDataServiceDecorator(delegate);

        String ok = "a".repeat(1000);
        String tooLong = "a".repeat(1001);

        assertDoesNotThrow(() -> service.saveData("k", ok));
        assertEquals(1, delegate.calls);

        assertThrows(IllegalArgumentException.class, () -> service.saveData("k", tooLong));
        assertEquals(1, delegate.calls);
    }
}
package dataservice;

import dataservice.core.InMemoryDataService;
import dataservice.event.DataEvent;
import dataservice.event.DataOperation;
import dataservice.event.DataServiceListener;
import dataservice.event.ObservableDataServiceDecorator;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ObservableDataServiceDecoratorTest {

    @Test
    void addRemoveAndDuplicateProtection() {
        ObservableDataServiceDecorator service = new ObservableDataServiceDecorator(new InMemoryDataService());
        DataServiceListener listener = event -> {};

        assertTrue(service.addListener(listener));
        assertFalse(service.addListener(listener));
        assertTrue(service.removeListener(listener));
        assertFalse(service.removeListener(listener));
        assertThrows(NullPointerException.class, () -> service.addListener(null));
        assertThrows(NullPointerException.class, () -> service.removeListener(null));
    }

    @Test
    void publishesCorrectEventsForSavedAndDeleted() {
        ObservableDataServiceDecorator service = new ObservableDataServiceDecorator(new InMemoryDataService());
        List<DataEvent> events = new ArrayList<>();
        service.addListener(events::add);

        service.saveData("k", "v");
        service.findDataByKey("k");
        service.deleteData("missing");
        service.deleteData("k");

        assertEquals(2, events.size());

        DataEvent saved = events.get(0);
        assertEquals(DataOperation.SAVED, saved.operation());
        assertEquals("k", saved.key());
        assertEquals(Optional.of("v"), saved.value());

        DataEvent deleted = events.get(1);
        assertEquals(DataOperation.DELETED, deleted.operation());
        assertEquals("k", deleted.key());
        assertEquals(Optional.empty(), deleted.value());
    }

    @Test
    void notifiesInOrderAndSupportsListenerMutationInsideCallback() {
        ObservableDataServiceDecorator service = new ObservableDataServiceDecorator(new InMemoryDataService());
        List<String> calls = new ArrayList<>();
        DataServiceListener second = e -> calls.add("second");

        DataServiceListener first = e -> {
            calls.add("first");
            service.removeListener(second);
        };

        service.addListener(first);
        service.addListener(second);

        service.saveData("k", "v");
        assertEquals(List.of("first", "second"), calls);

        calls.clear();
        service.saveData("k2", "v2");
        assertEquals(List.of("first"), calls);
    }

    @Test
    void exceptionInListenerPropagates() {
        ObservableDataServiceDecorator service = new ObservableDataServiceDecorator(new InMemoryDataService());
        service.addListener(e -> { throw new IllegalStateException("listener boom"); });

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> service.saveData("k", "v"));
        assertEquals("listener boom", ex.getMessage());
    }
}
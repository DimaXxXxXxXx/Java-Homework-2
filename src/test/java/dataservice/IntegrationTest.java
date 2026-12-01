package dataservice;

import dataservice.api.DataService;
import dataservice.cache.CachePolicies;
import dataservice.cache.CachingDataServiceDecorator;
import dataservice.core.InMemoryDataService;
import dataservice.decorator.LoggingDataServiceDecorator;
import dataservice.decorator.MetricsDataServiceDecorator;
import dataservice.decorator.ValidationDataServiceDecorator;
import dataservice.event.DataEvent;
import dataservice.event.ObservableDataServiceDecorator;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;

class IntegrationTest {

    record Metric(String op, long nanos) {}

    @Test
    void validSaveGoesThroughWholeChainAndProducesOneOfEach() {
        List<String> logs = new ArrayList<>();
        List<Metric> metrics = new ArrayList<>();
        List<DataEvent> events = new ArrayList<>();
        AtomicLong clock = new AtomicLong(0);

        DataService storage = new InMemoryDataService();
        DataService cached = new CachingDataServiceDecorator(storage, CachePolicies.presentResultsOnly());
        ObservableDataServiceDecorator observable = new ObservableDataServiceDecorator(cached);
        observable.addListener(events::add);

        DataService service = new ValidationDataServiceDecorator(
                new LoggingDataServiceDecorator(
                        new MetricsDataServiceDecorator(observable, () -> clock.getAndAdd(7),
                                (op, n) -> metrics.add(new Metric(op, n))),
                        logs::add));

        service.saveData("k", "v");

        assertEquals(1, logs.size());
        assertEquals("save key=k", logs.get(0));
        assertEquals(1, metrics.size());
        assertEquals("save", metrics.get(0).op());
        assertEquals(1, events.size());
        assertEquals("k", events.get(0).key());
        assertEquals(Optional.of("v"), events.get(0).value());
    }

    @Test
    void invalidCallRejectedBeforeDelegation() {
        List<String> logs = new ArrayList<>();
        List<Metric> metrics = new ArrayList<>();
        List<DataEvent> events = new ArrayList<>();

        DataService storage = new InMemoryDataService();
        DataService cached = new CachingDataServiceDecorator(storage, CachePolicies.presentResultsOnly());
        ObservableDataServiceDecorator observable = new ObservableDataServiceDecorator(cached);
        observable.addListener(events::add);

        DataService service = new ValidationDataServiceDecorator(
                new LoggingDataServiceDecorator(
                        new MetricsDataServiceDecorator(observable, System::nanoTime,
                                (op, n) -> metrics.add(new Metric(op, n))),
                        logs::add));

        assertThrows(IllegalArgumentException.class, () -> service.saveData("k", "   "));

        assertTrue(logs.isEmpty());
        assertTrue(metrics.isEmpty());
        assertTrue(events.isEmpty());
    }

    @Test
    void successfulDeleteInvalidatesCacheAndPublishesEvent() {
        List<DataEvent> events = new ArrayList<>();

        DataService storage = new InMemoryDataService();
        storage.saveData("k", "v");
        DataService cached = new CachingDataServiceDecorator(storage, CachePolicies.allResults());
        ObservableDataServiceDecorator observable = new ObservableDataServiceDecorator(cached);
        observable.addListener(events::add);

        assertEquals(Optional.of("v"), observable.findDataByKey("k"));

        assertTrue(observable.deleteData("k"));

        assertEquals(1, events.size());
        assertEquals(Optional.empty(), events.get(0).value());

        assertEquals(Optional.empty(), observable.findDataByKey("k"));
    }
}
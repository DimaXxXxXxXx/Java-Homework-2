package dataservice;

import dataservice.api.DataService;
import dataservice.core.InMemoryDataService;
import dataservice.decorator.MetricsDataServiceDecorator;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;

class MetricsDataServiceDecoratorTest {

    record Metric(String op, long nanos) {}

    @Test
    void recordsMetricsForSuccessfulCalls() {
        List<Metric> metrics = new ArrayList<>();
        AtomicLong clock = new AtomicLong(100);
        java.util.function.LongSupplier time = () -> clock.getAndAdd(10);

        DataService service = new MetricsDataServiceDecorator(
                new InMemoryDataService(), time, (op, n) -> metrics.add(new Metric(op, n)));

        service.saveData("k", "v");
        service.findDataByKey("k");
        service.deleteData("k");

        assertEquals(List.of(
                new Metric("save", 10),
                new Metric("find", 10),
                new Metric("delete", 10)
        ), metrics);
    }

    @Test
    void recordsMetricAndPropagatesException() {
        List<Metric> metrics = new ArrayList<>();
        AtomicLong clock = new AtomicLong(0);
        java.util.function.LongSupplier time = () -> clock.getAndAdd(5);

        DataService failing = new DataService() {
            @Override public Optional<String> findDataByKey(String key) { throw new IllegalStateException("boom"); }
            @Override public void saveData(String key, String data) { throw new IllegalStateException("boom"); }
            @Override public boolean deleteData(String key) { throw new IllegalStateException("boom"); }
        };

        DataService service = new MetricsDataServiceDecorator(
                failing, time, (op, n) -> metrics.add(new Metric(op, n)));

        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> service.findDataByKey("k"));
        assertEquals("boom", ex.getMessage());

        assertEquals(1, metrics.size());
        assertEquals("find", metrics.get(0).op());
        assertEquals(5, metrics.get(0).nanos());
    }
}
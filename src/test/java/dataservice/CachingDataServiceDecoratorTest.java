package dataservice;

import dataservice.api.DataService;
import dataservice.cache.CachePolicies;
import dataservice.cache.CachingDataServiceDecorator;
import dataservice.core.InMemoryDataService;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class CachingDataServiceDecoratorTest {

    static final class CountingDelegate implements DataService {
        final InMemoryDataService inner = new InMemoryDataService();
        int findCalls;
        @Override public Optional<String> findDataByKey(String key) { findCalls++; return inner.findDataByKey(key); }
        @Override public void saveData(String key, String data) { inner.saveData(key, data); }
        @Override public boolean deleteData(String key) { return inner.deleteData(key); }
    }

    @Test
    void firstFindCallsDelegateSecondUsesCache() {
        CountingDelegate delegate = new CountingDelegate();
        delegate.inner.saveData("k", "v");
        DataService service = new CachingDataServiceDecorator(delegate, CachePolicies.allResults());

        assertEquals(Optional.of("v"), service.findDataByKey("k"));
        assertEquals(Optional.of("v"), service.findDataByKey("k"));
        assertEquals(1, delegate.findCalls);
    }

    @Test
    void presentResultsOnlyDoesNotCacheEmpty() {
        CountingDelegate delegate = new CountingDelegate();
        DataService service = new CachingDataServiceDecorator(delegate, CachePolicies.presentResultsOnly());

        service.findDataByKey("k");
        service.findDataByKey("k");
        assertEquals(2, delegate.findCalls);
    }

    @Test
    void allResultsDoesNegativeCaching() {
        CountingDelegate delegate = new CountingDelegate();
        DataService service = new CachingDataServiceDecorator(delegate, CachePolicies.allResults());

        service.findDataByKey("k");
        service.findDataByKey("k");
        assertEquals(1, delegate.findCalls);
    }

    @Test
    void saveUpdatesCacheAndDeleteInvalidates() {
        CountingDelegate delegate = new CountingDelegate();
        DataService service = new CachingDataServiceDecorator(delegate, CachePolicies.allResults());

        service.saveData("k", "v1");
        assertEquals(Optional.of("v1"), service.findDataByKey("k"));
        assertEquals(0, delegate.findCalls);

        service.saveData("k", "v2");
        assertEquals(Optional.of("v2"), service.findDataByKey("k"));

        assertTrue(service.deleteData("k"));
        assertEquals(Optional.empty(), service.findDataByKey("k"));
        assertEquals(1, delegate.findCalls);
    }

    @Test
    void failedSaveOrDeleteDoesNotCorruptCache() {
        InMemoryDataService inner = new InMemoryDataService();
        inner.saveData("k", "old");

        DataService failing = new DataService() {
            @Override public Optional<String> findDataByKey(String key) { return inner.findDataByKey(key); }
            @Override public void saveData(String key, String data) { throw new IllegalStateException("boom"); }
            @Override public boolean deleteData(String key) { throw new IllegalStateException("boom"); }
        };

        DataService service = new CachingDataServiceDecorator(failing, CachePolicies.allResults());
        assertEquals(Optional.of("old"), service.findDataByKey("k")); // прогрели кэш

        assertThrows(IllegalStateException.class, () -> service.saveData("k", "new"));
        assertThrows(IllegalStateException.class, () -> service.deleteData("k"));

        assertEquals(Optional.of("old"), service.findDataByKey("k"));
    }
}
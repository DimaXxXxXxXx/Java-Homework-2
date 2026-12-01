package dataservice.cache;

import dataservice.api.DataService;
import dataservice.decorator.DataServiceDecorator;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class CachingDataServiceDecorator extends DataServiceDecorator {

    private final Map<String, Optional<String>> cache = new HashMap<>();
    private final CachePolicy cachePolicy;

    public CachingDataServiceDecorator(DataService delegate, CachePolicy cachePolicy) {
        super(delegate);
        this.cachePolicy = Objects.requireNonNull(cachePolicy, "cachePolicy must not be null");
    }

    @Override
    public Optional<String> findDataByKey(String key) {
        Objects.requireNonNull(key, "key must not be null");

        if (cache.containsKey(key)) {
            return cache.get(key);
        }

        Optional<String> result = Objects.requireNonNull(delegate.findDataByKey(key), "delegate.findDataByKey must not return null");

        if (cachePolicy.shouldCache(key, result)) {
            cache.put(key, result);
        }
        return result;
    }

    @Override
    public void saveData(String key, String data) {
        Objects.requireNonNull(key, "key must not be null");
        Objects.requireNonNull(data, "data must not be null");

        delegate.saveData(key, data);
        cache.put(key, Optional.of(data));
    }

    @Override
    public boolean deleteData(String key) {
        Objects.requireNonNull(key, "key must not be null");

        boolean deleted = delegate.deleteData(key);
        cache.remove(key);
        return deleted;
    }
}
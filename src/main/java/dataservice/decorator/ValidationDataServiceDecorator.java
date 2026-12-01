package dataservice.decorator;

import dataservice.api.DataService;

import java.util.Objects;
import java.util.Optional;

public final class ValidationDataServiceDecorator extends DataServiceDecorator {

    private static final int MAX_VALUE_LENGTH = 1000;

    public ValidationDataServiceDecorator(DataService delegate) {
        super(delegate);
    }

    @Override
    public Optional<String> findDataByKey(String key) {
        validateKey(key);
        return delegate.findDataByKey(key);
    }

    @Override
    public void saveData(String key, String data) {
        validateKey(key);
        validateValue(data);
        delegate.saveData(key, data);
    }

    @Override
    public boolean deleteData(String key) {
        validateKey(key);
        return delegate.deleteData(key);
    }

    private static void validateKey(String key) {
        Objects.requireNonNull(key, "key must not be null");
        if (key.isBlank()) {
            throw new IllegalArgumentException("key must not be blank");
        }
    }

    private static void validateValue(String data) {
        Objects.requireNonNull(data, "data must not be null");
        if (data.isBlank()) {
            throw new IllegalArgumentException("data must not be blank");
        }
        if (data.length() > MAX_VALUE_LENGTH) {
            throw new IllegalArgumentException(
                    "data length must not exceed " + MAX_VALUE_LENGTH + " characters, but was " + data.length());
        }
    }
}
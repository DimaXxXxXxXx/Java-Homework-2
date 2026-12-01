package dataservice.event;

import java.util.Objects;
import java.util.Optional;

public record DataEvent(DataOperation operation, String key, Optional<String> value) {

    public DataEvent {
        Objects.requireNonNull(operation, "operation must not be null");
        Objects.requireNonNull(key, "key must not be null");
        Objects.requireNonNull(value, "value must not be null");
    }
}
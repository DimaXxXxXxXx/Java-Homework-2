package dataservice.event;

import dataservice.api.DataService;
import dataservice.decorator.DataServiceDecorator;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class ObservableDataServiceDecorator extends DataServiceDecorator {

    private final List<DataServiceListener> listeners = new ArrayList<>();

    public ObservableDataServiceDecorator(DataService delegate) {
        super(delegate);
    }

    public boolean addListener(DataServiceListener listener) {
        Objects.requireNonNull(listener, "listener must not be null");
        for (DataServiceListener existing : listeners) {
            if (existing == listener) {
                return false;
            }
        }
        listeners.add(listener);
        return true;
    }

    public boolean removeListener(DataServiceListener listener) {
        Objects.requireNonNull(listener, "listener must not be null");
        for (int i = 0; i < listeners.size(); i++) {
            if (listeners.get(i) == listener) {
                listeners.remove(i);
                return true;
            }
        }
        return false;
    }

    @Override
    public Optional<String> findDataByKey(String key) {
        return delegate.findDataByKey(key);
    }

    @Override
    public void saveData(String key, String data) {
        delegate.saveData(key, data);
        publish(new DataEvent(DataOperation.SAVED, key, Optional.of(data)));
    }

    @Override
    public boolean deleteData(String key) {
        boolean deleted = delegate.deleteData(key);
        if (deleted) {
            publish(new DataEvent(DataOperation.DELETED, key, Optional.empty()));
        }
        return deleted;
    }

    private void publish(DataEvent event) {
        for (DataServiceListener listener : List.copyOf(listeners)) {
            listener.onDataChanged(event);
        }
    }
}
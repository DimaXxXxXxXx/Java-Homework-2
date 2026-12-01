package dataservice.decorator;

import dataservice.api.DataService;

import java.util.Objects;

public abstract class DataServiceDecorator implements DataService {

    protected final DataService delegate;

    protected DataServiceDecorator(DataService delegate) {
        this.delegate = Objects.requireNonNull(delegate, "delegate must not be null");
    }
}
package dataservice.sink;

@FunctionalInterface
public interface MetricSink {
    void record(String operation, long elapsedNanos);
}
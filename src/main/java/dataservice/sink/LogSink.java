package dataservice.sink;

@FunctionalInterface
public interface LogSink {
    void log(String message);
}
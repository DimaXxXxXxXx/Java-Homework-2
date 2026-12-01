package dataservice.event;

@FunctionalInterface
public interface DataServiceListener {
    void onDataChanged(DataEvent event);
}
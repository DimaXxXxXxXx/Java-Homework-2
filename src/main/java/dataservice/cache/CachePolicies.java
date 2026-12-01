package dataservice.cache;

public final class CachePolicies {

    private CachePolicies() {
    }

    public static CachePolicy allResults() {
        return (key, result) -> true;
    }

    public static CachePolicy presentResultsOnly() {
        return (key, result) -> result.isPresent();
    }
}
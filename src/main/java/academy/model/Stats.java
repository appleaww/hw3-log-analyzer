package academy.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;
import java.util.Map;

public class Stats {
    private List<String> files;
    private long totalRequestsCount;
    private Map<String, Object> responseSizeInBytes;
    private List<Map<String, Object>> resources;
    private List<Map<String, Object>> responseCodes;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private List<Map<String, Object>> requestsPerDate;

    private List<String> uniqueProtocols;

    public List<String> getFiles() {
        return files;
    }

    public void setFiles(List<String> files) {
        this.files = files;
    }

    public long getTotalRequestsCount() {
        return totalRequestsCount;
    }

    public void setTotalRequestsCount(long totalRequestsCount) {
        this.totalRequestsCount = totalRequestsCount;
    }

    public Map<String, Object> getResponseSizeInBytes() {
        return responseSizeInBytes;
    }

    public void setResponseSizeInBytes(Map<String, Object> responseSizeInBytes) {
        this.responseSizeInBytes = responseSizeInBytes;
    }

    public List<Map<String, Object>> getResources() {
        return resources;
    }

    public void setResources(List<Map<String, Object>> resources) {
        this.resources = resources;
    }

    public List<Map<String, Object>> getResponseCodes() {
        return responseCodes;
    }

    public void setResponseCodes(List<Map<String, Object>> responseCodes) {
        this.responseCodes = responseCodes;
    }

    public List<Map<String, Object>> getRequestsPerDate() {
        return requestsPerDate;
    }

    public void setRequestsPerDate(List<Map<String, Object>> requestsPerDate) {
        this.requestsPerDate = requestsPerDate;
    }

    public List<String> getUniqueProtocols() {
        return uniqueProtocols;
    }

    public void setUniqueProtocols(List<String> uniqueProtocols) {
        this.uniqueProtocols = uniqueProtocols;
    }
}

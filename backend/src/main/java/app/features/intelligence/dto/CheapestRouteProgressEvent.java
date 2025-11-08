package app.features.intelligence.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class CheapestRouteProgressEvent {

    public enum EventType {
        PREPARING,
        STARTED,
        SCENARIO_EVALUATED,
        SCENARIO_FAILED,
        STAGE,
        COMPLETED,
        ERROR
    }

    private EventType type;
    private int completed;
    private int total;
    private Integer totalCandidates;
    private Boolean truncated;
    private String message;
    private Boolean success;
    private String exportIso3;
    private String transportMode;
    private CheapestRouteDiscoveryResponse.ScenarioResult scenario;
    private CheapestRouteDiscoveryResponse finalResponse;
    private String importIso3;
    private String htsCode;

    public static CheapestRouteProgressEvent preparing(String message) {
        CheapestRouteProgressEvent event = new CheapestRouteProgressEvent();
        event.type = EventType.PREPARING;
        event.message = message;
        return event;
    }

    public static CheapestRouteProgressEvent started(int shortlisted, int totalCandidates,
            CheapestRouteDiscoveryRequest request) {
        CheapestRouteProgressEvent event = new CheapestRouteProgressEvent();
        event.type = EventType.STARTED;
        event.total = shortlisted;
        event.totalCandidates = totalCandidates;
        event.completed = 0;
        event.importIso3 = request.getImportIso3();
        event.htsCode = request.getHtsCode();
        event.message = String.format("Evaluating top %d of %d candidate routes...", shortlisted, totalCandidates);
        return event;
    }

    public static CheapestRouteProgressEvent stage(String message, int step, int total) {
        CheapestRouteProgressEvent event = new CheapestRouteProgressEvent();
        event.type = EventType.STAGE;
        event.message = message;
        event.completed = step;
        event.total = total;
        return event;
    }

    public static CheapestRouteProgressEvent scenarioEvaluated(
            CheapestRouteDiscoveryResponse.ScenarioResult scenario,
            int completed,
            int total) {
        CheapestRouteProgressEvent event = new CheapestRouteProgressEvent();
        event.type = EventType.SCENARIO_EVALUATED;
        event.scenario = scenario;
        event.completed = completed;
        event.total = total;
        event.success = Boolean.TRUE;
        event.exportIso3 = scenario != null ? scenario.getExportIso3() : null;
        event.transportMode = scenario != null ? scenario.getTransportMode() : null;
        return event;
    }

    public static CheapestRouteProgressEvent scenarioFailed(
            String exportIso3,
            String transportMode,
            String message,
            int completed,
            int total) {
        CheapestRouteProgressEvent event = new CheapestRouteProgressEvent();
        event.type = EventType.SCENARIO_FAILED;
        event.completed = completed;
        event.total = total;
        event.success = Boolean.FALSE;
        event.exportIso3 = exportIso3;
        event.transportMode = transportMode;
        event.message = message;
        return event;
    }

    public static CheapestRouteProgressEvent completed(CheapestRouteDiscoveryResponse response) {
        CheapestRouteProgressEvent event = new CheapestRouteProgressEvent();
        event.type = EventType.COMPLETED;
        event.finalResponse = response;
        event.truncated = response != null ? response.isTruncated() : null;
        event.total = response != null ? response.getEvaluatedScenarios() : 0;
        event.completed = event.total;
        return event;
    }

    public static CheapestRouteProgressEvent error(String message) {
        CheapestRouteProgressEvent event = new CheapestRouteProgressEvent();
        event.type = EventType.ERROR;
        event.message = message;
        return event;
    }

    public EventType getType() {
        return type;
    }

    public int getCompleted() {
        return completed;
    }

    public int getTotal() {
        return total;
    }

    public Integer getTotalCandidates() {
        return totalCandidates;
    }

    public Boolean getTruncated() {
        return truncated;
    }

    public String getMessage() {
        return message;
    }

    public Boolean getSuccess() {
        return success;
    }

    public String getExportIso3() {
        return exportIso3;
    }

    public String getTransportMode() {
        return transportMode;
    }

    public CheapestRouteDiscoveryResponse.ScenarioResult getScenario() {
        return scenario;
    }

    public CheapestRouteDiscoveryResponse getFinalResponse() {
        return finalResponse;
    }

    public String getImportIso3() {
        return importIso3;
    }

    public String getHtsCode() {
        return htsCode;
    }
}

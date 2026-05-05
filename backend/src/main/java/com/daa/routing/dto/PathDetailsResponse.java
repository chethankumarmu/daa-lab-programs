package com.daa.routing.dto;

import java.util.List;

public class PathDetailsResponse {
    private String algorithm;
    private List<NodeDto> pathDetails;
    private List<NodeDto> visitedNodesDetails;
    private Double totalDistance;
    private Long executionTimeMs;
    private Integer nodesExplored;
    private Long memoryUsedBytes;

    public static class NodeDto {
        public double lat;
        public double lng;
        public NodeDto(double lat, double lng) { this.lat = lat; this.lng = lng; }
    }

    public String getAlgorithm() { return algorithm; }
    public void setAlgorithm(String algorithm) { this.algorithm = algorithm; }
    public List<NodeDto> getPathDetails() { return pathDetails; }
    public void setPathDetails(List<NodeDto> pathDetails) { this.pathDetails = pathDetails; }
    public List<NodeDto> getVisitedNodesDetails() { return visitedNodesDetails; }
    public void setVisitedNodesDetails(List<NodeDto> visitedNodesDetails) { this.visitedNodesDetails = visitedNodesDetails; }
    public Double getTotalDistance() { return totalDistance; }
    public void setTotalDistance(Double totalDistance) { this.totalDistance = totalDistance; }
    public Long getExecutionTimeMs() { return executionTimeMs; }
    public void setExecutionTimeMs(Long executionTimeMs) { this.executionTimeMs = executionTimeMs; }
    public Integer getNodesExplored() { return nodesExplored; }
    public void setNodesExplored(Integer nodesExplored) { this.nodesExplored = nodesExplored; }
    public Long getMemoryUsedBytes() { return memoryUsedBytes; }
    public void setMemoryUsedBytes(Long memoryUsedBytes) { this.memoryUsedBytes = memoryUsedBytes; }
}

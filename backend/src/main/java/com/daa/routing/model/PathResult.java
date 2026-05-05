package com.daa.routing.model;

import java.util.List;

public class PathResult {
    private String algorithm;
    private List<Integer> path;
    private Double totalDistance;
    private Long executionTimeMs;
    private Integer nodesExplored;
    private Long memoryUsedBytes;
    private List<Integer> visitedNodesInOrder;

    public PathResult() {}

    public String getAlgorithm() { return algorithm; }
    public void setAlgorithm(String algorithm) { this.algorithm = algorithm; }
    public List<Integer> getPath() { return path; }
    public void setPath(List<Integer> path) { this.path = path; }
    public Double getTotalDistance() { return totalDistance; }
    public void setTotalDistance(Double totalDistance) { this.totalDistance = totalDistance; }
    public Long getExecutionTimeMs() { return executionTimeMs; }
    public void setExecutionTimeMs(Long executionTimeMs) { this.executionTimeMs = executionTimeMs; }
    public Integer getNodesExplored() { return nodesExplored; }
    public void setNodesExplored(Integer nodesExplored) { this.nodesExplored = nodesExplored; }
    public Long getMemoryUsedBytes() { return memoryUsedBytes; }
    public void setMemoryUsedBytes(Long memoryUsedBytes) { this.memoryUsedBytes = memoryUsedBytes; }
    public List<Integer> getVisitedNodesInOrder() { return visitedNodesInOrder; }
    public void setVisitedNodesInOrder(List<Integer> visitedNodesInOrder) { this.visitedNodesInOrder = visitedNodesInOrder; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private PathResult result = new PathResult();
        public Builder algorithm(String algorithm) { result.setAlgorithm(algorithm); return this; }
        public Builder path(List<Integer> path) { result.setPath(path); return this; }
        public Builder totalDistance(Double totalDistance) { result.setTotalDistance(totalDistance); return this; }
        public Builder executionTimeMs(Long executionTimeMs) { result.setExecutionTimeMs(executionTimeMs); return this; }
        public Builder nodesExplored(Integer nodesExplored) { result.setNodesExplored(nodesExplored); return this; }
        public Builder memoryUsedBytes(Long memoryUsedBytes) { result.setMemoryUsedBytes(memoryUsedBytes); return this; }
        public Builder visitedNodesInOrder(List<Integer> visitedNodesInOrder) { result.setVisitedNodesInOrder(visitedNodesInOrder); return this; }
        public PathResult build() { return result; }
    }
}

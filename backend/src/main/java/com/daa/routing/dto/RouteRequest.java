package com.daa.routing.dto;

public class RouteRequest {
    private Double startLat;
    private Double startLng;
    private Double endLat;
    private Double endLng;
    private String algorithm;
    private Integer graphId;

    public RouteRequest() {}

    public Double getStartLat() { return startLat; }
    public void setStartLat(Double startLat) { this.startLat = startLat; }
    public Double getStartLng() { return startLng; }
    public void setStartLng(Double startLng) { this.startLng = startLng; }
    public Double getEndLat() { return endLat; }
    public void setEndLat(Double endLat) { this.endLat = endLat; }
    public Double getEndLng() { return endLng; }
    public void setEndLng(Double endLng) { this.endLng = endLng; }
    public String getAlgorithm() { return algorithm; }
    public void setAlgorithm(String algorithm) { this.algorithm = algorithm; }
    public Integer getGraphId() { return graphId; }
    public void setGraphId(Integer graphId) { this.graphId = graphId; }
}

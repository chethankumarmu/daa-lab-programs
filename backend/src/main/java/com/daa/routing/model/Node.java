package com.daa.routing.model;

public class Node {
    private Long id;
    private Integer graphId;
    private Integer nodeId;
    private Double latitude;
    private Double longitude;
    private String name;
    private Integer contractionOrder;

    public Node() {}

    public Node(Long id, Integer graphId, Integer nodeId, Double latitude, Double longitude, String name, Integer contractionOrder) {
        this.id = id;
        this.graphId = graphId;
        this.nodeId = nodeId;
        this.latitude = latitude;
        this.longitude = longitude;
        this.name = name;
        this.contractionOrder = contractionOrder;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Integer getGraphId() { return graphId; }
    public void setGraphId(Integer graphId) { this.graphId = graphId; }
    public Integer getNodeId() { return nodeId; }
    public void setNodeId(Integer nodeId) { this.nodeId = nodeId; }
    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }
    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Integer getContractionOrder() { return contractionOrder; }
    public void setContractionOrder(Integer contractionOrder) { this.contractionOrder = contractionOrder; }
}

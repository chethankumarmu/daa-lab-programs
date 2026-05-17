package com.daa.routing.model;

public class Edge {
    private Long id;
    private Integer graphId;
    private Integer sourceNode;
    private Integer targetNode;
    private Double weight;
    private Boolean isShortcut = false;

    public Edge() {}

    public Edge(Long id, Integer graphId, Integer sourceNode, Integer targetNode, Double weight, Boolean isShortcut) {
        this.id = id;
        this.graphId = graphId;
        this.sourceNode = sourceNode;
        this.targetNode = targetNode;
        this.weight = weight;
        this.isShortcut = isShortcut;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Integer getGraphId() { return graphId; }
    public void setGraphId(Integer graphId) { this.graphId = graphId; }
    public Integer getSourceNode() { return sourceNode; }
    public void setSourceNode(Integer sourceNode) { this.sourceNode = sourceNode; }
    public Integer getTargetNode() { return targetNode; }
    public void setTargetNode(Integer targetNode) { this.targetNode = targetNode; }
    public Double getWeight() { return weight; }
    public void setWeight(Double weight) { this.weight = weight; }
    public Boolean getIsShortcut() { return isShortcut; }
    public void setIsShortcut(Boolean isShortcut) { this.isShortcut = isShortcut; }
}

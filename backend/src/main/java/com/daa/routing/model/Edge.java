package com.daa.routing.model;

import jakarta.persistence.*;

@Entity
@Table(name = "edges")
public class Edge {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "graph_id")
    private Integer graphId;

    @Column(name = "source_node")
    private Integer sourceNode;

    @Column(name = "target_node")
    private Integer targetNode;

    private Double weight;

    @Column(name = "is_shortcut")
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

package com.daa.routing.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Graph {
    private Map<Integer, Node> nodes;
    private Map<Integer, List<Edge>> adjacencyList;

    public Graph() {
        this.nodes = new HashMap<>();
        this.adjacencyList = new HashMap<>();
    }

    public void addNode(Node node) {
        nodes.put(node.getNodeId(), node);
        if (!adjacencyList.containsKey(node.getNodeId())) {
            adjacencyList.put(node.getNodeId(), new ArrayList<>());
        }
    }

    public void addEdge(Edge edge) {
        adjacencyList.get(edge.getSourceNode()).add(edge);
    }

    public List<Edge> getNeighbors(int nodeId) {
        return adjacencyList.getOrDefault(nodeId, new ArrayList<>());
    }

    public Node getNode(int nodeId) {
        return nodes.get(nodeId);
    }

    public int getNodeCount() {
        return nodes.size();
    }

    public int getEdgeCount() {
        return adjacencyList.values().stream().mapToInt(List::size).sum();
    }
    
    public Map<Integer, Node> getNodes() { return nodes; }
    public void setNodes(Map<Integer, Node> nodes) { this.nodes = nodes; }
    public Map<Integer, List<Edge>> getAdjacencyList() { return adjacencyList; }
    public void setAdjacencyList(Map<Integer, List<Edge>> adjacencyList) { this.adjacencyList = adjacencyList; }
}

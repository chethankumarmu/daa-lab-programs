package com.daa.routing.algorithms;

import com.daa.routing.model.Edge;
import com.daa.routing.model.Graph;
import com.daa.routing.model.Node;
import com.daa.routing.model.PathResult;

import java.util.*;

public class ContractionHierarchies {
    private final Graph originalGraph;
    // Work on a private copy so the shared cached graph is never mutated
    private Graph workGraph;
    private final Map<Integer, Integer> nodeRanks = new HashMap<>();
    private int nextRank = 0;

    public ContractionHierarchies(Graph originalGraph) {
        this.originalGraph = originalGraph;
        this.workGraph = cloneGraph(originalGraph);
    }

    /** Shallow-clone adjacency lists so shortcuts don't pollute the original */
    private Graph cloneGraph(Graph src) {
        Graph g = new Graph();
        for (Node n : src.getNodes().values()) {
            g.addNode(n);
        }
        for (List<Edge> edges : src.getAdjacencyList().values()) {
            for (Edge e : edges) {
                g.getAdjacencyList().get(e.getSourceNode()).add(e);
            }
        }
        return g;
    }

    public void preprocess() {
        List<Integer> nodes = new ArrayList<>(workGraph.getNodes().keySet());
        for (int nodeId : nodes) {
            contractNode(nodeId);
            nodeRanks.put(nodeId, nextRank++);
        }
    }

    private void contractNode(int v) {
        List<Edge> neighbors = workGraph.getNeighbors(v);
        long edgeId = System.nanoTime();
        for (int i = 0; i < neighbors.size(); i++) {
            for (int j = i + 1; j < neighbors.size(); j++) {
                int u = neighbors.get(i).getTargetNode();
                int w = neighbors.get(j).getTargetNode();
                if (nodeRanks.containsKey(u) || nodeRanks.containsKey(w)) continue;
                double directDist = neighbors.get(i).getWeight() + neighbors.get(j).getWeight();
                Node nu = workGraph.getNode(u);
                if (nu == null) continue;
                workGraph.addEdge(new Edge(edgeId++, nu.getGraphId(), u, w, directDist, true));
                workGraph.addEdge(new Edge(edgeId++, nu.getGraphId(), w, u, directDist, true));
            }
        }
    }

    public PathResult findPath(int startId, int goalId) {
        preprocess();

        long startTime   = System.currentTimeMillis();
        long startMemory = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();

        Map<Integer, Double> distF = new HashMap<>();
        Map<Integer, Double> distB = new HashMap<>();
        Set<Integer> visitedF = new HashSet<>();
        Set<Integer> visitedB = new HashSet<>();
        List<Integer> visitedNodesInOrder = new ArrayList<>();

        PriorityQueue<NodeDist> pqF = new PriorityQueue<>(Comparator.comparingDouble(n -> n.dist));
        PriorityQueue<NodeDist> pqB = new PriorityQueue<>(Comparator.comparingDouble(n -> n.dist));

        distF.put(startId, 0.0);
        pqF.add(new NodeDist(startId, 0.0));
        distB.put(goalId, 0.0);
        pqB.add(new NodeDist(goalId, 0.0));

        double bestDistance = Double.MAX_VALUE;
        int meetingNode = -1;

        while (!pqF.isEmpty() || !pqB.isEmpty()) {
            if (!pqF.isEmpty()) {
                NodeDist curr = pqF.poll();
                if (!visitedF.contains(curr.nodeId) && curr.dist <= bestDistance) {
                    visitedF.add(curr.nodeId);
                    visitedNodesInOrder.add(curr.nodeId);
                    for (Edge e : workGraph.getNeighbors(curr.nodeId)) {
                        int v = e.getTargetNode();
                        if (nodeRanks.getOrDefault(v, 0) <= nodeRanks.getOrDefault(curr.nodeId, 0)) continue;
                        double nd = distF.getOrDefault(curr.nodeId, Double.MAX_VALUE) + e.getWeight();
                        if (nd < distF.getOrDefault(v, Double.MAX_VALUE)) {
                            distF.put(v, nd);
                            pqF.add(new NodeDist(v, nd));
                        }
                    }
                    if (visitedB.contains(curr.nodeId)) {
                        double total = distF.get(curr.nodeId) + distB.getOrDefault(curr.nodeId, Double.MAX_VALUE);
                        if (total < bestDistance) { bestDistance = total; meetingNode = curr.nodeId; }
                    }
                }
            }
            if (!pqB.isEmpty()) {
                NodeDist curr = pqB.poll();
                if (!visitedB.contains(curr.nodeId) && curr.dist <= bestDistance) {
                    visitedB.add(curr.nodeId);
                    visitedNodesInOrder.add(curr.nodeId);
                    for (Edge e : workGraph.getNeighbors(curr.nodeId)) {
                        int v = e.getTargetNode();
                        if (nodeRanks.getOrDefault(v, 0) <= nodeRanks.getOrDefault(curr.nodeId, 0)) continue;
                        double nd = distB.getOrDefault(curr.nodeId, Double.MAX_VALUE) + e.getWeight();
                        if (nd < distB.getOrDefault(v, Double.MAX_VALUE)) {
                            distB.put(v, nd);
                            pqB.add(new NodeDist(v, nd));
                        }
                    }
                    if (visitedF.contains(curr.nodeId)) {
                        double total = distF.getOrDefault(curr.nodeId, Double.MAX_VALUE) + distB.get(curr.nodeId);
                        if (total < bestDistance) { bestDistance = total; meetingNode = curr.nodeId; }
                    }
                }
            }
        }

        long executionTime = System.currentTimeMillis() - startTime;
        long endMemory     = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();

        List<Integer> path = meetingNode != -1 ? Arrays.asList(startId, meetingNode, goalId) : null;

        return PathResult.builder()
                .algorithm("CH")
                .path(path)
                .totalDistance(bestDistance == Double.MAX_VALUE ? 0.0 : bestDistance)
                .executionTimeMs(executionTime)
                .nodesExplored(visitedNodesInOrder.size())
                .memoryUsedBytes(Math.max(0, endMemory - startMemory))
                .visitedNodesInOrder(visitedNodesInOrder)
                .build();
    }

    private static class NodeDist {
        int nodeId; double dist;
        NodeDist(int n, double d) { nodeId = n; dist = d; }
    }
}

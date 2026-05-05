package com.daa.routing.algorithms;

import com.daa.routing.model.Edge;
import com.daa.routing.model.Graph;
import com.daa.routing.model.PathResult;

import java.util.*;

public class DijkstraAlgorithm {
    private final Graph graph;

    public DijkstraAlgorithm(Graph graph) {
        this.graph = graph;
    }

    public PathResult findPath(int startId, int goalId) {
        long startTime = System.currentTimeMillis();
        long startMemory = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();

        Map<Integer, Double> dist = new HashMap<>();
        Map<Integer, Integer> cameFrom = new HashMap<>();
        Set<Integer> visited = new HashSet<>();
        List<Integer> visitedNodesInOrder = new ArrayList<>();

        PriorityQueue<NodeDistance> pq = new PriorityQueue<>(Comparator.comparingDouble(nd -> nd.distance));
        
        dist.put(startId, 0.0);
        pq.add(new NodeDistance(startId, 0.0));

        while (!pq.isEmpty()) {
            NodeDistance current = pq.poll();
            int currentId = current.nodeId;

            if (visited.contains(currentId)) {
                continue;
            }

            visited.add(currentId);
            visitedNodesInOrder.add(currentId);

            if (currentId == goalId) {
                return buildResult("DIJKSTRA", cameFrom, goalId, dist.get(goalId), 
                                   startTime, startMemory, visitedNodesInOrder);
            }

            for (Edge edge : graph.getNeighbors(currentId)) {
                int neighborId = edge.getTargetNode();
                if (visited.contains(neighborId)) continue;

                double newDist = dist.getOrDefault(currentId, Double.MAX_VALUE) + edge.getWeight();
                
                if (newDist < dist.getOrDefault(neighborId, Double.MAX_VALUE)) {
                    dist.put(neighborId, newDist);
                    cameFrom.put(neighborId, currentId);
                    pq.add(new NodeDistance(neighborId, newDist));
                }
            }
        }

        return buildResult("DIJKSTRA", null, goalId, 0.0, startTime, startMemory, visitedNodesInOrder);
    }

    private PathResult buildResult(String algo, Map<Integer, Integer> cameFrom, int goalId, 
                                   double totalDist, long startTime, long startMemory, 
                                   List<Integer> visitedNodes) {
        long executionTime = System.currentTimeMillis() - startTime;
        long endMemory = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
        
        List<Integer> path = new ArrayList<>();
        if (cameFrom != null) {
            int current = goalId;
            while (cameFrom.containsKey(current)) {
                path.add(0, current);
                current = cameFrom.get(current);
            }
            path.add(0, current); // add start node
        }

        return PathResult.builder()
                .algorithm(algo)
                .path(path.isEmpty() ? null : path)
                .totalDistance(totalDist)
                .executionTimeMs(executionTime)
                .nodesExplored(visitedNodes.size())
                .memoryUsedBytes(Math.max(0, endMemory - startMemory))
                .visitedNodesInOrder(visitedNodes)
                .build();
    }

    private static class NodeDistance {
        int nodeId;
        double distance;

        NodeDistance(int nodeId, double distance) {
            this.nodeId = nodeId;
            this.distance = distance;
        }
    }
}

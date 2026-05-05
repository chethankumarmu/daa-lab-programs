package com.daa.routing.util;

import com.daa.routing.algorithms.HeuristicFunction;
import com.daa.routing.model.Edge;
import com.daa.routing.model.Graph;
import com.daa.routing.model.Node;

public class GraphBuilder {
    
    /**
     * Generates a realistic-looking grid graph over a bounding box.
     * Useful for allowing the user to click anywhere and snap to nearest node.
     */
    public static Graph buildGridGraph(int rows, int cols, double minLat, double minLng, double maxLat, double maxLng) {
        Graph graph = new Graph();
        double latStep = (maxLat - minLat) / (rows - 1);
        double lngStep = (maxLng - minLng) / (cols - 1);

        int idCounter = 0;
        Node[][] nodeGrid = new Node[rows][cols];

        // Create nodes
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                double lat = minLat + (i * latStep);
                double lng = minLng + (j * lngStep);
                Node n = new Node((long)idCounter, 1, idCounter, lat, lng, "Node_" + idCounter, 0);
                graph.addNode(n);
                nodeGrid[i][j] = n;
                idCounter++;
            }
        }

        long edgeId = 0;
        // Create edges (horizontal and vertical connections)
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                Node curr = nodeGrid[i][j];

                // Connect Right
                if (j < cols - 1) {
                    Node right = nodeGrid[i][j+1];
                    double dist = HeuristicFunction.haversine(curr, right);
                    graph.addEdge(new Edge(edgeId++, 1, curr.getNodeId(), right.getNodeId(), dist, false));
                    graph.addEdge(new Edge(edgeId++, 1, right.getNodeId(), curr.getNodeId(), dist, false));
                }

                // Connect Down
                if (i < rows - 1) {
                    Node down = nodeGrid[i+1][j];
                    double dist = HeuristicFunction.haversine(curr, down);
                    graph.addEdge(new Edge(edgeId++, 1, curr.getNodeId(), down.getNodeId(), dist, false));
                    graph.addEdge(new Edge(edgeId++, 1, down.getNodeId(), curr.getNodeId(), dist, false));
                }
            }
        }

        return graph;
    }

    public static int findNearestNode(Graph graph, double lat, double lng) {
        int nearestId = -1;
        double minDistance = Double.MAX_VALUE;
        Node target = new Node(0L, 0, 0, lat, lng, "", 0);

        for (Node node : graph.getNodes().values()) {
            double dist = HeuristicFunction.haversine(node, target);
            if (dist < minDistance) {
                minDistance = dist;
                nearestId = node.getNodeId();
            }
        }
        return nearestId;
    }
}

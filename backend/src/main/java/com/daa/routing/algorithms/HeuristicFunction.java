package com.daa.routing.algorithms;

import com.daa.routing.model.Node;

public class HeuristicFunction {

    /**
     * Calculates the Haversine distance between two nodes in kilometers.
     * This is useful when the coordinates are real GPS coordinates.
     */
    public static double haversine(Node a, Node b) {
        if (a == null || b == null) return 0.0;
        
        double R = 6371.0; // Earth radius in km
        double lat1 = Math.toRadians(a.getLatitude());
        double lat2 = Math.toRadians(b.getLatitude());
        double dLat = Math.toRadians(b.getLatitude() - a.getLatitude());
        double dLon = Math.toRadians(b.getLongitude() - a.getLongitude());
        
        double x = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                   Math.cos(lat1) * Math.cos(lat2) *
                   Math.sin(dLon / 2) * Math.sin(dLon / 2);
        
        double c = 2 * Math.atan2(Math.sqrt(x), Math.sqrt(1 - x));
        return R * c;
    }

    /**
     * Euclidean distance for flat grid graphs.
     */
    public static double euclidean(Node a, Node b) {
        if (a == null || b == null) return 0.0;
        double dx = a.getLongitude() - b.getLongitude();
        double dy = a.getLatitude() - b.getLatitude();
        return Math.sqrt(dx * dx + dy * dy);
    }
}

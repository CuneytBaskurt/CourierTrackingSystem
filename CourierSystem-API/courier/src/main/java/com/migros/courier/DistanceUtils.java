package com.migros.courier;

public final class DistanceUtils {

	private DistanceUtils() {
		throw new UnsupportedOperationException("Utility class");
	}

	public static double haversineDistance(double lat1, double lon1, double lat2, double lon2) {
		int R = 6371000;

		double dLat = Math.toRadians(lat2 - lat1);

		double dLon = Math.toRadians(lon2 - lon1);

		double a = Math.sin(dLat / 2.0) * Math.sin(dLat / 2.0) + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) * Math.sin(dLon / 2.0) * Math.sin(dLon / 2.0);

		double c = 2.0 * Math.atan2(Math.sqrt(a), Math.sqrt(1.0 - a));

		return 6371000.0 * c;
	}
}

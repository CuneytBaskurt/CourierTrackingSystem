package com.migros.courier.service;

import com.migros.courier.DistanceUtils;
import com.migros.courier.request.CourierLocationRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.SetOperations;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class CourierLocationService {

	private final RedisTemplate<String, String> redisTemplate;

	private final HashOperations<String, String, String> hashOps;

	private final SetOperations<String, String> setOps;

	private final String COURIER_SET_KEY = "courier:ids";

	Logger logger = LoggerFactory.getLogger(CourierLocationService.class);

	private static final String COURIER_KEY_PREFIX = "courier:";

	public CourierLocationService(RedisTemplate<String, String> redisTemplate) {
		this.redisTemplate = redisTemplate;
		this.hashOps = redisTemplate.opsForHash();
		this.setOps = redisTemplate.opsForSet();
	}

	private String getKey(int courierId) {
		return COURIER_KEY_PREFIX + courierId;
	}

	public Map<Object, Object> getLocation(Integer courierId) {
		String key = getKey(courierId);
		return redisTemplate.opsForHash().entries(key);
	}

	public void saveLocation(int courierId, CourierLocationRequest request) {
		String key = getKey(courierId);

		Map<String, String> courierData = new HashMap<>();
		courierData.put("lat", String.valueOf(request.getLat()));
		courierData.put("lng", String.valueOf(request.getLng()));
		courierData.put("totalDistance", "0.0");

		hashOps.putAll(key, courierData);
		setOps.add(COURIER_SET_KEY, String.valueOf(courierId));
	}

	public Optional<Double> getTotalDistance(Integer courierId) {
		String key = getKey(courierId);
		Object totalDistance = redisTemplate.opsForHash().get(key, "totalDistance");

		if (totalDistance == null) {
			return Optional.empty();
		}

		try {
			Double distance = Double.parseDouble(totalDistance.toString());
			return Optional.of(distance);
		} catch (NumberFormatException e) {
			return Optional.empty();
		}
	}

	public Optional<Double> update(int id, double newLat, double newLng) {
		String key = getKey(id);

		Object totalDistanceObj = hashOps.get(key, "totalDistance");
		Object prevLatObj = hashOps.get(key, "lat");
		Object prevLngObj = hashOps.get(key, "lng");

		if (totalDistanceObj == null || prevLatObj == null || prevLngObj == null) {
			logger.warn("Courier with id {} not found in Redis!", id);
			return Optional.empty();
		}

		double prevLat = Double.parseDouble(prevLatObj.toString());
		double prevLng = Double.parseDouble(prevLngObj.toString());
		double currentTotal = Double.parseDouble(totalDistanceObj.toString());

		double distanceDelta = DistanceUtils.haversineDistance(prevLat, prevLng, newLat, newLng);
		double newDistance = currentTotal + distanceDelta;

		Map<String, String> courierData = new HashMap<>();
		courierData.put("lat", String.valueOf(newLat));
		courierData.put("lng", String.valueOf(newLng));
		courierData.put("totalDistance", String.valueOf(newDistance));

		hashOps.putAll(key, courierData);

		logger.info("Updated courier {}: newLat={}, newLng={}, +{}km, totalDistance={}",
				id, newLat, newLng, distanceDelta, newDistance);

		return Optional.of(newDistance);
	}

	public void deleteLocation(int courierId) {
		String key = getKey(courierId);
		try {
			redisTemplate.delete(key);
			setOps.remove(COURIER_SET_KEY, String.valueOf(courierId));
			logger.info("Courier removed successfully");
		} catch (Exception e) {
			logger.error("Error while deleting courier from Redis", e);
		}
	}

}
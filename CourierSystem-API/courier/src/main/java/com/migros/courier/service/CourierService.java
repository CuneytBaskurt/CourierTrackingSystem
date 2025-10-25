package com.migros.courier.service;

import com.migros.courier.entity.Courier;
import com.migros.courier.repository.CourierRepository;
import com.migros.courier.request.CreateCourierRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CourierService {

	private static final Logger logger = LoggerFactory.getLogger(CourierService.class);

	private final CourierRepository courierRepository;

	private final CourierLocationService courierLocationService;

	public CourierService(CourierRepository courierRepository, CourierLocationService courierLocationService) {
		this.courierRepository = courierRepository;
		this.courierLocationService = courierLocationService;
	}

	public Page<Map<String, Object>> getAll(int page, int size) {
		var pageable = PageRequest.of(page, size);
		Page<Courier> courierPage = this.courierRepository.findAll(pageable);

		if (courierPage.isEmpty()) {
			return new PageImpl<>(List.of(), pageable, 0);
		}

		List<Map<String, Object>> combinedDataList = courierPage.getContent().stream()
				.map(courier -> {
					Map<String, Object> combinedData = new HashMap<>();

					combinedData.put("courier_id", courier.getId());
					combinedData.put("courier_name", courier.getName());
					combinedData.put("phone_number", courier.getPhoneNumber());
					combinedData.put("courier_vehicle", courier.getVehicleType());
					combinedData.put("created_at", courier.getCreatedAt());
					combinedData.put("last_updated_at", courier.getLastUpdatedAt());

					Map<Object, Object> location = courierLocationService.getLocation(courier.getId());

					if (location != null && !location.isEmpty()) {
						combinedData.put("lat", location.get("lat"));
						combinedData.put("lng", location.get("lng"));
						combinedData.put("total_distance", location.get("totalDistance"));
					}
					return combinedData;
				})
				.collect(Collectors.toList());

		return new PageImpl<>(combinedDataList, pageable, courierPage.getTotalElements());
	}

	public Courier add(CreateCourierRequest request) {
		Courier courier = request.toCourier();
		courierRepository.save(courier);
		logger.info("Courier saved successfully");
		return courier;
	}

	public void delete(int id) {
		int deletedCount = courierRepository.deleteCourierById(id);

		if (deletedCount > 0) {
			courierLocationService.deleteLocation(id);
			logger.info("Courier deleted successfully! Courier ID: {}", id);
		} else {
			logger.warn("Courier not found for deletion. ID: {}", id);
		}
	}
}


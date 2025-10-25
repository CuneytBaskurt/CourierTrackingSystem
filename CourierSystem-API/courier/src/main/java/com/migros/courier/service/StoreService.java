package com.migros.courier.service;

import com.migros.courier.entity.Store;
import com.migros.courier.repository.StoreRepository;
import com.migros.courier.request.CreateStoreRequest;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class StoreService {
	private static final Logger logger = LoggerFactory.getLogger(StoreService.class);
	private final StoreRepository storeRepository;

	public StoreService(StoreRepository storeRepository) {
		this.storeRepository = storeRepository;
	}

	public List<Store> addStores(List<CreateStoreRequest> requests) {
		if (CollectionUtils.isEmpty(requests)) {
			logger.warn("The store list is null or empty. No operation was performed.");
			return Collections.emptyList();
		} else {
			List<Store> stores = requests.stream()
					.map(CreateStoreRequest::toStore)
					.collect(Collectors.toList());

			List<Store> savedStores = storeRepository.saveAll(stores);
			logger.info("{} stores successfully saved.", savedStores.size());
			return savedStores;
		}
	}

	public Page<Map<String, Object>> getAllStores(int page, int size) {
		var pageable = PageRequest.of(page, size);
		Page<Store> storePage = storeRepository.findAll(pageable);

		if (storePage.isEmpty()) {
			return new PageImpl<>(List.of(), pageable, 0);
		}

		List<Map<String, Object>> combinedDataList = storePage.getContent().stream()
				.map(store -> {
					Map<String, Object> combinedData = new HashMap<>();

					combinedData.put("id", store.getId());
					combinedData.put("city", store.getCity());
					combinedData.put("created_at", store.getCreatedAt());
					combinedData.put("last_updated_at", store.getLastUpdatedAt());
					combinedData.put("lat", store.getLat());
					combinedData.put("lng", store.getLng());
					combinedData.put("name", store.getName());

					return combinedData;
				})
				.collect(Collectors.toList());

		return new PageImpl<>(combinedDataList, pageable, storePage.getTotalElements());
	}

	public List<Store> getAllStoresByCity(String city) {
		if (CollectionUtils.isEmpty(storeRepository.findByCity(city))) {
			logger.warn("There is no store in this city !");
			return Collections.emptyList();
		} else {
			return storeRepository.findByCity(city);
		}
	}

	public List<Map<String, Object>> findNearestStores(double lat, double lng, int limit, double distance) {
		logger.info("Searching closest stores with lat: {}, lng: {}, limit: {}, distance: {}", lat, lng, limit, distance);

		List<Object[]> results = storeRepository.findNearestStoresRaw(lat, lng, distance);

		List<Map<String, Object>> nearestStores = results.stream()
				.limit(limit)
				.map(r -> Map.of(
						"name", r[0],
						"lat", r[1],
						"lng", r[2],
						"city", r[3]
				))
				.collect(Collectors.toList());

		if (nearestStores.isEmpty()) {
			logger.info("No stores found within distance");
		} else {
			logger.info("Found {} nearest stores", nearestStores.size());
		}

		return nearestStores;
	}

	public Boolean isInRange(double lat, double lng, int maxDistance) {
		List<Object[]> nearestStoresList = storeRepository.findNearestStoresRaw(lat, lng, maxDistance);
		if (CollectionUtils.isEmpty(nearestStoresList)) {
			logger.info("The location is not near any shops within 100 meters.");
			return false;
		} else {
			logger.info("The location is near at least one store within {} meters. Nearest store: {}", maxDistance, nearestStoresList.get(0));
			return true;
		}
	}

	@Transactional
	public boolean deleteStore(int id) {
		if (storeRepository.existsById(id)) {
			storeRepository.deleteById(id);
			return true;
		} else {
			return false;
		}
	}

}
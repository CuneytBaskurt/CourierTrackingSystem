package com.migros.courier.controller;

import com.migros.courier.entity.Store;
import com.migros.courier.request.CreateStoreRequest;
import com.migros.courier.service.StoreService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping({"/api/stores"})
@Validated
public class StoreController {

	private final StoreService storeService;

	public StoreController(StoreService storeService) {
		this.storeService = storeService;
	}

	@PostMapping("/add")
	public ResponseEntity<List<Store>> addAll(@RequestBody @Valid List<CreateStoreRequest> request) {
		List<Store> added = storeService.addStores(request);
		return new ResponseEntity<>(added, HttpStatus.CREATED);
	}

	@GetMapping({"/nearest"})
	public ResponseEntity<List<Map<String, Object>>> getAllNearby(
			@RequestParam @NotNull @DecimalMin("-90.0") @DecimalMax("90.0") Double lat,
			@RequestParam @NotNull @DecimalMin("-180.0") @DecimalMax("180.0") Double lng,
			@RequestParam @NotNull @Min(1L) @Max(100L) Integer limit,
			@RequestParam @NotNull Double distance) {

		List<Map<String, Object>> nearestStores = storeService.findNearestStores(lat, lng, limit, distance);
		return ResponseEntity.ok(nearestStores);
	}

	@GetMapping({"/all"})
	public ResponseEntity<Page<Map<String, Object>>> getAll(
			@RequestParam @NotNull Integer page,
			@RequestParam @NotNull Integer size
	) {
		Page<Map<String, Object>> stores = storeService.getAllStores(page, size);

		return ResponseEntity.ok(stores);
	}

	@GetMapping({"/cities/{city}"})
	public ResponseEntity<List<Store>> getAllByCity(@PathVariable String city) {
		List<Store> storesByCity = storeService.getAllStoresByCity(city);
		return ResponseEntity.ok(storesByCity);
	}

	@GetMapping({"/is-in-range"})
	public ResponseEntity<Boolean> isInRange(
			@RequestParam @NotNull @DecimalMin("-90.0") @DecimalMax("90.0") Double lat,
			@RequestParam @NotNull @DecimalMin("-180.0") @DecimalMax("180.0") Double lng,
			@RequestParam @NotNull Integer maxDistance) {
		boolean inRange = storeService.isInRange(lat, lng, 100);
		return ResponseEntity.ok(inRange);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteStore(@PathVariable Integer id) {
		boolean isDeleted = storeService.deleteStore(id);
		return ResponseEntity.noContent().build();
	}
}


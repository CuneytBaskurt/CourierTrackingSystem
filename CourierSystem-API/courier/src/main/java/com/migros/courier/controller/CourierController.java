package com.migros.courier.controller;

import com.migros.courier.entity.Courier;
import com.migros.courier.request.CreateCourierWithLocationRequest;
import com.migros.courier.service.CourierLocationService;
import com.migros.courier.service.CourierService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/couriers")
public class CourierController {

	private final CourierService courierService;

	private final CourierLocationService courierLocationService;

	public CourierController(CourierService courierService, CourierLocationService courierLocationService) {
		this.courierService = courierService;
		this.courierLocationService = courierLocationService;
	}

	@GetMapping({"/all"})
	public ResponseEntity<Page<Map<String, Object>>> getAll(
			@RequestParam @NotNull int page,
			@RequestParam @NotNull int size) {

		Page<Map<String, Object>> all = courierService.getAll(page, size);

		return ResponseEntity.ok(all);
	}

	@PostMapping
	public ResponseEntity<Courier> add(@RequestBody @Valid @NotNull CreateCourierWithLocationRequest request) {

		Courier saved = courierService.add(request.getCourier());
		int newId = saved.getId();

		courierLocationService.saveLocation(newId, request.getLocation());

		return new ResponseEntity<>(saved, HttpStatus.CREATED);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Integer id) {

		courierService.delete(id);

		return new ResponseEntity<>(HttpStatus.NO_CONTENT);
	}

	@PutMapping("/{id}/location")
	public ResponseEntity<Double> updateTotalDistance(@PathVariable int id,
													  @RequestParam double lat,
													  @RequestParam double lng) {
		return courierLocationService.update(id, lat, lng)
				.map(ResponseEntity::ok)
				.orElse(ResponseEntity.notFound().build());
	}

	@GetMapping("/{id}/get-total-distance")
	public Optional<Double> getTotalDistance(@PathVariable Integer id){
		return courierLocationService.getTotalDistance(id);
	}
}
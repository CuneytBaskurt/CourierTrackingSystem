package com.migros.courier.request;

import com.migros.courier.entity.Store;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class CreateStoreRequest {

	@NotBlank
	@Size(max = 75)
	private String name;

	@NotNull
	private double lat;

	@NotNull
	private double lng;

	@NotBlank
	@Size(max = 75)
	private String city;

	public Store toStore() {
		var store = new Store();
		store.setName(name);
		store.setLat(lat);
		store.setLng(lng);
		store.setCity(city);
		LocalDateTime now = LocalDateTime.now();
		store.setCreatedAt(now);
		store.setLastUpdatedAt(now);
		return store;
	}

}

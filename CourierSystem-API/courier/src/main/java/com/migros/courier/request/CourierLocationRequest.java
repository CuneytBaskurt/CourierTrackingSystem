package com.migros.courier.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CourierLocationRequest {

	@NotNull
	private Double lat;

	@NotNull
	private Double lng;

}
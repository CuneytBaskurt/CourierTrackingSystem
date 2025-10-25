package com.migros.courier.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateCourierWithLocationRequest {
	@Valid
	@NotNull
	private CreateCourierRequest courier;

	@Valid
	@NotNull
	private CourierLocationRequest location;
}


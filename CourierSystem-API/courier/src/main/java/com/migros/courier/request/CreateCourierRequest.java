package com.migros.courier.request;

import com.migros.courier.entity.Courier;
import com.migros.courier.enums.VehicleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class CreateCourierRequest {

	@NotNull
	private VehicleType vehicleType;

	@NotBlank
	@Size(max = 75)
	private String name;

	@NotBlank
	@Pattern(regexp = "^(0|\\+90)?[2-9][0-9]{9}$", message = "Please enter a valid phone number.")
	private String phoneNumber;

	public Courier toCourier() {
		var courier = new Courier();
		courier.setVehicleType(vehicleType);
		courier.setName(name);
		courier.setPhoneNumber(phoneNumber);
		LocalDateTime now = LocalDateTime.now();
		courier.setCreatedAt(now);
		courier.setLastUpdatedAt(now);
		return courier;
	}
}
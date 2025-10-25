package com.migros.courier.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.migros.courier.enums.VehicleType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Table(name = "couriers")
public final class Courier {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@JsonProperty("courier_id")
	@Column(name = "id", nullable = false)
	private int id;

	@JsonProperty("courier_name")
	@Column(name = "name", nullable = false)
	private String name;

	@JsonProperty("courier_vehicle")
	@Column(name = "vehicleType", nullable = false)
	@Enumerated(EnumType.STRING)
	private VehicleType vehicleType;

	@JsonProperty("phone_number")
	@Column(name = "phoneNumber", nullable = false)
	private String phoneNumber;

	@JsonProperty("created_at")
	@Column(name = "created_at")
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime createdAt;

	@JsonProperty("last_updated_at")
	@Column(name = "last_updated_at")
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime lastUpdatedAt;

}
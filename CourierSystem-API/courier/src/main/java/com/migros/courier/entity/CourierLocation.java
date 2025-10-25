package com.migros.courier.entity;

import jakarta.persistence.Id;
import lombok.*;
import org.springframework.data.redis.core.RedisHash;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@RedisHash("courier_location")
public final class CourierLocation {

	@Id
	private int courierId;

	private double totalDistance;

	private double lat;

	private double lng;

}

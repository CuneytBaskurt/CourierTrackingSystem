package com.migros.courier.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.io.ParseException;
import org.locationtech.jts.io.WKTReader;

import java.time.LocalDateTime;
import java.util.Locale;

@Entity
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Table(name = "stores", indexes = {
		@Index(name = "idx_city", columnList = "city")
})
public final class Store {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@JsonProperty("id")
	@Column(name = "id", nullable = false)
	private int id;

	@JsonProperty("name")
	@Column(name = "name", nullable = false, unique = true)
	private String name;

	@JsonProperty("lat")
	@Column(name = "lat", nullable = false)
	private double lat;

	@JsonProperty("lng")
	@Column(name = "lng", nullable = false)
	private double lng;

	@JsonProperty("city")
	@Column(name = "city", nullable = false)
	private String city;

	@JsonIgnore
	@Column(name = "location", columnDefinition = "POINT", nullable = true)
	private Point location;

	@JsonProperty("created_at")
	@Column(name = "createdAt")
	private LocalDateTime createdAt;

	@JsonProperty("lastUpdatedAt")
	@Column(name = "lastUpdatedAt")
	private LocalDateTime lastUpdatedAt;

	@PrePersist
	@PreUpdate
	public void convertLatAndLngToPoint() {
		String wktPoint = String.format(Locale.US, "POINT(%s %s)", this.lng, this.lat);

		try {
			this.location = (Point) (new WKTReader()).read(wktPoint);
		} catch (ParseException var3) {
			ParseException e = var3;
			throw new RuntimeException("WKT formatındaki konum verisi işlenirken hata oluştu.", e);
		}
	}
}
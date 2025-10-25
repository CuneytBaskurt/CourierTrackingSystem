package com.migros.courier.repository;

import com.migros.courier.entity.Store;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StoreRepository extends JpaRepository<Store, Integer> {
	@Query(
			value = "SELECT s.name, s.lat, s.lng, s.city FROM stores s " +
					"WHERE ST_Distance_Sphere(POINT(s.lng, s.lat), POINT(:lng, :lat)) <= :distance " +
					"ORDER BY ST_Distance_Sphere(POINT(s.lng, s.lat), POINT(:lng, :lat)) ASC",
			nativeQuery = true
	)
	List<Object[]> findNearestStoresRaw(@Param("lat") double lat,
										@Param("lng") double lng,
										@Param("distance") double distance);

	List<Store> findByCity(String city);
}
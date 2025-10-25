package com.migros.courier.repository;

import com.migros.courier.entity.Courier;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface CourierRepository extends JpaRepository<Courier, Integer> {

	@Modifying
	@Transactional
	@Query("DELETE FROM Courier c WHERE c.id = :id")
	int deleteCourierById(@Param("id") int id);
}
package com.bayzdelivery.repositories;

import com.bayzdelivery.model.dto.TopDeliveryManDTO;
import com.bayzdelivery.model.entity.Delivery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RestResource;

import java.time.Instant;
import java.util.List;

@RestResource(exported = false)
public interface DeliveryRepository extends CrudRepository<Delivery, Long> {

    boolean existsByDeliveryManIdAndEndTimeIsNull(Long deliveryManId);

    @Query(
            value = "SELECT * FROM delivery d " +
                    "WHERE d.end_time IS NULL " +
                    "AND EXTRACT(EPOCH FROM (CURRENT_TIMESTAMP - d.start_time)) / 60 > :minutes",
            nativeQuery = true
    )
    List<Delivery> findActiveDeliveriesLongerThan(@Param("minutes") int minutes);

    @Query("""
    SELECT new com.bayzdelivery.model.dto.TopDeliveryManDTO(
        d.deliveryMan.id,
        d.deliveryMan.name,
        SUM(d.commission),
        AVG(d.commission),
        COUNT(d)
    )
    FROM Delivery d
    WHERE d.startTime >= :start
      AND d.endTime <= :end
      AND d.commission IS NOT NULL
    GROUP BY d.deliveryMan.id, d.deliveryMan.name
    ORDER BY SUM(d.commission) DESC
""")
    List<TopDeliveryManDTO> findTopDeliveryMenBetween(
            @Param("start") Instant start,
            @Param("end") Instant end
    );
}
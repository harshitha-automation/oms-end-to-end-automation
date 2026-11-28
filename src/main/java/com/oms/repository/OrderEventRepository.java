package com.oms.repository;

import com.oms.event.OrderEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderEventRepository
        extends JpaRepository<OrderEvent, Long> {
}

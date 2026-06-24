package com.rk.bt3.repository;

import com.rk.bt3.model.PurchaseOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {

    @Query("select distinct po from PurchaseOrder po left join fetch po.items i left join fetch i.product where po.user.id = :userId")
    List<PurchaseOrder> findAllByUserIdWithItems(@Param("userId") Long userId);
}


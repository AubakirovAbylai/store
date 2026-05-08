package com.opencode.store.repository;

import com.opencode.store.entity.SaleItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SaleItemRepository extends JpaRepository<SaleItem, Long> {

    boolean existsByItemId(Long itemId);

    @Query("select sum(si.quantity) from SaleItem si where si.item.id = :itemId")
    Integer sumQuantityByItemId(@Param("itemId") Long itemId);
}

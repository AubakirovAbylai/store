package com.opencode.store.repository;

import com.opencode.store.entity.Receipt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ReceiptRepository extends JpaRepository<Receipt, Long> {

    List<Receipt> findTop10ByOrderByCreatedAtDesc();

    List<Receipt> findAllByOrderByCreatedAtDesc();
    
    boolean existsByItemId(Long itemId);
    
    @Query("SELECT SUM(r.quantity) FROM Receipt r WHERE r.item.id = :itemId")
    Integer sumQuantityByItemId(@Param("itemId") Long itemId);

    Optional<Receipt> findTopByItemIdOrderByReceivedOnDescCreatedAtDesc(Long itemId);
    
    @Query("SELECT SUM(r.totalCost) FROM Receipt r WHERE r.item.id = :itemId")
    Integer sumTotalCostByItemId(@Param("itemId") Long itemId);
    
    @Query("SELECT SUM(r.totalCost) FROM Receipt r WHERE r.receivedOn >= :fromDate")
    Integer sumTotalCostFromDate(@Param("fromDate") LocalDate fromDate);
    
    @Query("SELECT SUM(r.totalCost) FROM Receipt r WHERE r.receivedOn BETWEEN :startDate AND :endDate")
    Integer sumTotalCostBetweenDates(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}

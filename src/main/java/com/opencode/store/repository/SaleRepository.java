package com.opencode.store.repository;

import com.opencode.store.entity.Sale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface SaleRepository extends JpaRepository<Sale, Long> {

    List<Sale> findTop10ByOrderByCreatedAtDesc();

    List<Sale> findAllByOrderByCreatedAtDesc();
    
    @Query("SELECT SUM(s.totalAmount) FROM Sale s WHERE s.soldOn >= :fromDate")
    Integer sumTotalAmountFromDate(@Param("fromDate") LocalDate fromDate);
    
    @Query("SELECT SUM(s.totalAmount) FROM Sale s WHERE s.soldOn BETWEEN :startDate AND :endDate")
    Integer sumTotalAmountBetweenDates(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}
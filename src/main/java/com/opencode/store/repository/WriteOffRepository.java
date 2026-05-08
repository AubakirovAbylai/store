package com.opencode.store.repository;

import com.opencode.store.entity.WriteOff;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface WriteOffRepository extends JpaRepository<WriteOff, Long> {

    List<WriteOff> findAllByOrderByCreatedAtDesc();

    List<WriteOff> findTop10ByOrderByCreatedAtDesc();

    boolean existsByItemId(Long itemId);

    @Query("select sum(w.quantity) from WriteOff w where w.item.id = :itemId")
    Integer sumQuantityByItemId(@Param("itemId") Long itemId);
}

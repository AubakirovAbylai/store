package com.opencode.store.repository;

import com.opencode.store.entity.Category;
import com.opencode.store.entity.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ItemRepository extends JpaRepository<Item, Long> {

    List<Item> findAllByOrderByNameAsc();

    List<Item> findAllByCategoryOrderByNameAsc(Category category);

    List<Item> findAllBySupplierOrderByNameAsc(String supplier);

    Optional<Item> findByBarcode(String barcode);

    boolean existsByBarcode(String barcode);

    boolean existsByBarcodeAndIdNot(String barcode, Long id);

    long countByCategoryId(Long categoryId);

    @Query("select distinct c from Item i join i.category c where c is not null order by c.name")
    List<Category> findDistinctCategories();

    @Query("select distinct i.supplier from Item i where i.supplier is not null and i.supplier <> '' order by i.supplier")
    List<String> findDistinctSuppliers();
}

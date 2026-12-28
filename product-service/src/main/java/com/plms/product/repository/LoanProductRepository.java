package com.plms.product.repository;

import com.plms.product.domain.LoanProduct;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanProductRepository extends JpaRepository<LoanProduct, String> {
    Page<LoanProduct> findByActiveTrue(Pageable pageable);
}

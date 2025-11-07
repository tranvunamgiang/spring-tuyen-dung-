package com.example.jobboard.repository;

import com.example.jobboard.model.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {
    // JpaRepository đã cung cấp sẵn các hàm CRUD: save, findById, findAll, deleteById
}
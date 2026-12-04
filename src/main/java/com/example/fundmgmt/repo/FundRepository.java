package com.example.fundmgmt.repo;

import com.example.fundmgmt.domain.Fund;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FundRepository extends JpaRepository<Fund, Long> {}
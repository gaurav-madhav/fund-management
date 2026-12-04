package com.example.fundmgmt.repo;

import com.example.fundmgmt.domain.Investor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvestorRepository extends JpaRepository<Investor, Long> {}
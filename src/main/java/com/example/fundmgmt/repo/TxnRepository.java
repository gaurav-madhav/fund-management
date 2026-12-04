package com.example.fundmgmt.repo;

import com.example.fundmgmt.domain.Txn;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TxnRepository extends JpaRepository<Txn, Long>, JpaSpecificationExecutor<Txn> {

    // Rows: [type, sum]
    @Query("select t.type, sum(t.amount) from Txn t where t.fund.id = :fundId group by t.type")
    List<Object[]> totalsByType(@Param("fundId") Long fundId);

    // Rows: [investorId, investorName, type, sum]
    @Query("select t.investor.id, t.investor.name, t.type, sum(t.amount) from Txn t "
            + "where t.fund.id = :fundId group by t.investor.id, t.investor.name, t.type")
    List<Object[]> investorTotalsForFund(@Param("fundId") Long fundId);

    // Rows: [fundId, fundName, type, sum]
    @Query("select t.fund.id, t.fund.name, t.type, sum(t.amount) from Txn t "
            + "where t.investor.id = :investorId group by t.fund.id, t.fund.name, t.type")
    List<Object[]> fundTotalsForInvestor(@Param("investorId") Long investorId);

    boolean existsByFundId(Long fundId);

    boolean existsByInvestorId(Long investorId);
}
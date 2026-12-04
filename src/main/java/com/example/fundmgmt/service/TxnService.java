package com.example.fundmgmt.service;

import com.example.fundmgmt.domain.Txn;
import com.example.fundmgmt.dto.Dtos;
import com.example.fundmgmt.exception.NotFoundException;
import com.example.fundmgmt.repo.FundRepository;
import com.example.fundmgmt.repo.InvestorRepository;
import com.example.fundmgmt.repo.TxnRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class TxnService {
    private final TxnRepository txns;
    private final FundRepository funds;
    private final InvestorRepository investors;

    public TxnService(TxnRepository txns, FundRepository funds, InvestorRepository investors) {
        this.txns = txns;
        this.funds = funds;
        this.investors = investors;
    }

    public Dtos.TxnResponse create(Dtos.TxnRequest r) {
        return toDto(txns.save(apply(new Txn(), r)));
    }

    public Dtos.TxnResponse update(Long id, Dtos.TxnRequest r) {
        return toDto(txns.save(apply(find(id), r)));
    }

    public void delete(Long id) {
        txns.delete(find(id));
    }

    @Transactional(readOnly = true)
    public Dtos.TxnResponse get(Long id) {
        return toDto(find(id));
    }

    // Specification avoids the "null parameter type" problems of "(:p is null or ...)" JPQL on PostgreSQL.
    @Transactional(readOnly = true)
    public Page<Dtos.TxnResponse> search(Long fundId, Long investorId, LocalDate from, LocalDate to, Pageable pageable) {
        Specification<Txn> spec = (root, query, cb) -> {
            List<Predicate> ps = new ArrayList<>();
            if (fundId != null) ps.add(cb.equal(root.get("fund").get("id"), fundId));
            if (investorId != null) ps.add(cb.equal(root.get("investor").get("id"), investorId));
            if (from != null) ps.add(cb.greaterThanOrEqualTo(root.get("date"), from));
            if (to != null) ps.add(cb.lessThanOrEqualTo(root.get("date"), to));
            return cb.and(ps.toArray(new Predicate[0]));
        };
        return txns.findAll(spec, pageable).map(this::toDto);
    }

    private Txn find(Long id) {
        return txns.findById(id).orElseThrow(() -> new NotFoundException("Transaction " + id));
    }

    private Txn apply(Txn t, Dtos.TxnRequest r) {
        t.setFund(funds.findById(r.fundId()).orElseThrow(() -> new NotFoundException("Fund " + r.fundId())));
        t.setInvestor(investors.findById(r.investorId()).orElseThrow(() -> new NotFoundException("Investor " + r.investorId())));
        t.setType(r.type());
        t.setAmount(r.amount());
        t.setDate(r.date());
        return t;
    }

    private Dtos.TxnResponse toDto(Txn t) {
        return new Dtos.TxnResponse(t.getId(), t.getFund().getId(), t.getInvestor().getId(),
                t.getType(), t.getAmount(), t.getDate());
    }
}

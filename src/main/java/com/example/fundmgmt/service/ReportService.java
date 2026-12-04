package com.example.fundmgmt.service;

import com.example.fundmgmt.domain.Fund;
import com.example.fundmgmt.domain.Investor;
import com.example.fundmgmt.domain.TransactionType;
import com.example.fundmgmt.dto.Dtos;
import com.example.fundmgmt.exception.NotFoundException;
import com.example.fundmgmt.repo.FundRepository;
import com.example.fundmgmt.repo.InvestorRepository;
import com.example.fundmgmt.repo.TxnRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class ReportService {
    private final FundRepository funds;
    private final InvestorRepository investors;
    private final TxnRepository txns;

    public ReportService(FundRepository funds, InvestorRepository investors, TxnRepository txns) {
        this.funds = funds;
        this.investors = investors;
        this.txns = txns;
    }

    public Dtos.FundReport fundReport(Long id) {
        Fund fund = funds.findById(id).orElseThrow(() -> new NotFoundException("Fund " + id));

        List<Dtos.TypeTotal> byType = txns.totalsByType(id).stream()
                .map(r -> new Dtos.TypeTotal((TransactionType) r[0], (BigDecimal) r[1]))
                .toList();
        BigDecimal balance = byType.stream()
                .map(t -> t.type().signed(t.total()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<Long, BigDecimal> balances = new LinkedHashMap<>();
        Map<Long, String> names = new HashMap<>();
        for (Object[] r : txns.investorTotalsForFund(id)) {
            Long investorId = (Long) r[0];
            names.put(investorId, (String) r[1]);
            balances.merge(investorId, ((TransactionType) r[2]).signed((BigDecimal) r[3]), BigDecimal::add);
        }
        List<Dtos.InvestorBalance> perInvestor = balances.entrySet().stream()
                .map(e -> new Dtos.InvestorBalance(e.getKey(), names.get(e.getKey()), e.getValue()))
                .toList();

        return new Dtos.FundReport(id, fund.getName(), balance, byType, perInvestor);
    }

    public Dtos.InvestorReport investorReport(Long id) {
        Investor investor = investors.findById(id).orElseThrow(() -> new NotFoundException("Investor " + id));

        Map<Long, BigDecimal> balances = new LinkedHashMap<>();
        Map<Long, String> names = new HashMap<>();
        for (Object[] r : txns.fundTotalsForInvestor(id)) {
            Long fundId = (Long) r[0];
            names.put(fundId, (String) r[1]);
            balances.merge(fundId, ((TransactionType) r[2]).signed((BigDecimal) r[3]), BigDecimal::add);
        }
        List<Dtos.FundBalance> perFund = balances.entrySet().stream()
                .map(e -> new Dtos.FundBalance(e.getKey(), names.get(e.getKey()), e.getValue()))
                .toList();
        BigDecimal net = perFund.stream()
                .map(Dtos.FundBalance::balance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new Dtos.InvestorReport(id, investor.getName(), net, perFund);
    }
}
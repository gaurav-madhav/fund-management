package com.example.fundmgmt.dto;

import com.example.fundmgmt.domain.TransactionType;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public final class Dtos {
    private Dtos() {}

    public record FundRequest(@NotBlank String name, String description) {}

    public record InvestorRequest(@NotBlank String name, @NotBlank @Email String email) {}

    public record TxnRequest(@NotNull Long fundId, @NotNull Long investorId,
                             @NotNull TransactionType type,
                             @NotNull @Positive BigDecimal amount,
                             @NotNull LocalDate date) {}

    public record TxnResponse(Long id, Long fundId, Long investorId, TransactionType type,
                              BigDecimal amount, LocalDate date) {}

    public record TypeTotal(TransactionType type, BigDecimal total) {}
    public record InvestorBalance(Long investorId, String investorName, BigDecimal balance) {}
    public record FundBalance(Long fundId, String fundName, BigDecimal balance) {}

    public record FundReport(Long fundId, String name, BigDecimal balance,
                             List<TypeTotal> totalsByType, List<InvestorBalance> investors) {}

    public record InvestorReport(Long investorId, String name, BigDecimal netPosition,
                                 List<FundBalance> funds) {}
}
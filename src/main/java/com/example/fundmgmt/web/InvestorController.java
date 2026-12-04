package com.example.fundmgmt.web;

import com.example.fundmgmt.domain.Investor;
import com.example.fundmgmt.dto.Dtos;
import com.example.fundmgmt.exception.ConflictException;
import com.example.fundmgmt.exception.NotFoundException;
import com.example.fundmgmt.repo.InvestorRepository;
import com.example.fundmgmt.repo.TxnRepository;
import com.example.fundmgmt.service.ReportService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/investors")
public class InvestorController {
    private final InvestorRepository repo;
    private final TxnRepository txns;
    private final ReportService reports;

    public InvestorController(InvestorRepository repo, TxnRepository txns, ReportService reports) {
        this.repo = repo;
        this.txns = txns;
        this.reports = reports;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Investor create(@Valid @RequestBody Dtos.InvestorRequest r) {
        Investor i = new Investor();
        i.setName(r.name());
        i.setEmail(r.email());
        return repo.save(i);
    }

    @GetMapping
    public Page<Investor> list(Pageable pageable) {
        return repo.findAll(pageable);
    }

    @GetMapping("/{id}")
    public Investor get(@PathVariable Long id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Investor " + id));
    }

    @PutMapping("/{id}")
    public Investor update(@PathVariable Long id, @Valid @RequestBody Dtos.InvestorRequest r) {
        Investor i = get(id);
        i.setName(r.name());
        i.setEmail(r.email());
        return repo.save(i);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        Investor i = get(id);
        if (txns.existsByInvestorId(id)) throw new ConflictException("Investor has transactions and cannot be deleted");
        repo.delete(i);
    }

    @GetMapping("/{id}/report")
    public Dtos.InvestorReport report(@PathVariable Long id) {
        return reports.investorReport(id);
    }
}
package com.example.fundmgmt.web;

import com.example.fundmgmt.domain.Fund;
import com.example.fundmgmt.dto.Dtos;
import com.example.fundmgmt.exception.ConflictException;
import com.example.fundmgmt.exception.NotFoundException;
import com.example.fundmgmt.repo.FundRepository;
import com.example.fundmgmt.repo.TxnRepository;
import com.example.fundmgmt.service.ReportService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/funds")
public class FundController {
    private final FundRepository repo;
    private final TxnRepository txns;
    private final ReportService reports;

    public FundController(FundRepository repo, TxnRepository txns, ReportService reports) {
        this.repo = repo;
        this.txns = txns;
        this.reports = reports;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Fund create(@Valid @RequestBody Dtos.FundRequest r) {
        Fund f = new Fund();
        f.setName(r.name());
        f.setDescription(r.description());
        return repo.save(f);
    }

    @GetMapping
    public Page<Fund> list(Pageable pageable) {
        return repo.findAll(pageable);
    }

    @GetMapping("/{id}")
    public Fund get(@PathVariable Long id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Fund " + id));
    }

    @PutMapping("/{id}")
    public Fund update(@PathVariable Long id, @Valid @RequestBody Dtos.FundRequest r) {
        Fund f = get(id);
        f.setName(r.name());
        f.setDescription(r.description());
        return repo.save(f);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        Fund f = get(id);
        if (txns.existsByFundId(id)) throw new ConflictException("Fund has transactions and cannot be deleted");
        repo.delete(f);
    }

    @GetMapping("/{id}/report")
    public Dtos.FundReport report(@PathVariable Long id) {
        return reports.fundReport(id);
    }
}

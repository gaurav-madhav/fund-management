package com.example.fundmgmt.web;

import com.example.fundmgmt.dto.Dtos;
import com.example.fundmgmt.service.TxnService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {
    private final TxnService service;

    public TransactionController(TxnService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Dtos.TxnResponse create(@Valid @RequestBody Dtos.TxnRequest r) {
        return service.create(r);
    }

    @GetMapping("/{id}")
    public Dtos.TxnResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @GetMapping
    public Page<Dtos.TxnResponse> search(
            @RequestParam(required = false) Long fundId,
            @RequestParam(required = false) Long investorId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @PageableDefault(size = 20, sort = "date", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.search(fundId, investorId, from, to, pageable);
    }

    @PutMapping("/{id}")
    public Dtos.TxnResponse update(@PathVariable Long id, @Valid @RequestBody Dtos.TxnRequest r) {
        return service.update(id, r);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
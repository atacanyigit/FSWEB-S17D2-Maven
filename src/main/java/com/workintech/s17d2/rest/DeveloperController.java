package com.workintech.s17d2.rest;

import com.workintech.s17d2.model.Developer;
import com.workintech.s17d2.model.JuniorDeveloper;
import com.workintech.s17d2.model.MidDeveloper;
import com.workintech.s17d2.model.SeniorDeveloper;
import com.workintech.s17d2.s17d2.tax.Taxable;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/developers")
public class DeveloperController {

    // 1. ADIM: MainTest'in erişebilmesi için ya public yap ya da aşağıya Getter ekle
    public Map<Integer, Developer> developers;
    private final Taxable taxable;

    @Autowired
    public DeveloperController(Taxable taxable) {
        this.taxable = taxable;
    }

    @PostConstruct
    public void init() {
        this.developers = new HashMap<>();
    }

    @GetMapping
    public List<Developer> getAll() {
        return new ArrayList<>(developers.values());
    }

    @GetMapping("/{id}") // 2. ADIM: Başındaki '/' işaretini unutma
    public Developer getById(@PathVariable int id) {
        return developers.get(id);
    }

    @PutMapping("/{id}") // 3. ADIM: @PathVariable kullanıyorsan URL'de {id} olmalı
    public Developer update(@PathVariable int id, @RequestBody Developer developer) {
        if (developers.containsKey(id)) {
            developers.put(id, developer);
            return developer;
        }
        return null;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED) // Testlerin 201 Created beklemesi ihtimaline karşı
    public Developer save(@RequestBody Developer developer) {
        double taxRate = 0;

        // Developer tipine göre vergi oranını Taxable üzerinden al
        if (developer instanceof JuniorDeveloper) {
            taxRate = taxable.getSimpleTaxRate();
        } else if (developer instanceof MidDeveloper) {
            taxRate = taxable.getMiddleTaxRate();
        } else if (developer instanceof SeniorDeveloper) {
            taxRate = taxable.getUpperTaxRate();
        }

        // Net maaşı hesapla (Örn: Maaştan vergi tutarını düş)
        double netSalary = developer.getSalary() * (1 - taxRate / 100);
        developer.setSalary(netSalary);

        developers.put(developer.getId(), developer);
        return developer;
    }

    @DeleteMapping("/{id}") // 5. ADIM: {id} eklemeyi unutma
    public Developer delete(@PathVariable int id) {
        return developers.remove(id);
    }
}
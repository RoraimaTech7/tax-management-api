package com.erp.tax_management_api.controller;

import com.erp.tax_management_api.model.Taxpayer;
import com.erp.tax_management_api.repository.TaxpayerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController // Le dice a Spring que esta clase responderá a peticiones web
@RequestMapping("/api/taxpayers") // Esta es la URL base que escribiremos en el navegador
public class TaxpayerController {

    @Autowired // Spring inyectará automáticamente el repositorio que acabas de crear
    private TaxpayerRepository taxpayerRepository;

    // Crear un contribuyente (ESTO es lo que le falta a tu Postman)
    @PostMapping
    public Taxpayer createTaxpayer(@RequestBody Taxpayer taxpayer) {
        return taxpayerRepository.save(taxpayer);
    }

    @GetMapping // Indica que este método se ejecutará cuando alguien entre a la URL
    public List<Taxpayer> getAllTaxpayers() {
        return taxpayerRepository.findAll(); // ¡Magia! Busca todos los registros en Oracle sin escribir SQL
    }
}
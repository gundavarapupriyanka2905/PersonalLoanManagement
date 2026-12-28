package com.plms.product.web;

import com.plms.product.dto.ProductDtos.*;
import com.plms.product.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/emi")
public class EmiController {

    private final ProductService service;

    public EmiController(ProductService service) {
        this.service = service;
    }

    @PostMapping("/quote")
    public EmiQuoteResponse quote(@Valid @RequestBody EmiQuoteRequest req) {
        return service.quote(req);
    }
}

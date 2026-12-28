package com.plms.application.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "product-service", configuration = FeignClientConfig.class)
public interface ProductClient {
    @GetMapping("/api/v1/loan-products/{id}")
    ProductView getProduct(@PathVariable("id") String id);
}

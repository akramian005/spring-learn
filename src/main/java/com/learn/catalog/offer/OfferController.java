package com.learn.catalog.offer;

import com.learn.catalog.common.web.PageResponse;
import com.learn.catalog.offer.dto.OfferRequest;
import com.learn.catalog.offer.dto.OfferResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/products/{productId}/offers")
public class OfferController {

    private final OfferService offerService;

    public OfferController(OfferService offerService) {
        this.offerService = offerService;
    }

    @GetMapping
    public PageResponse<OfferResponse> getAll(@PathVariable Long productId,
                                              @PageableDefault(size = 20, sort = {"price", "id"}) Pageable pageable) {
        return offerService.getAll(productId, pageable);
    }

    @PostMapping
    public ResponseEntity<OfferResponse> create(@PathVariable Long productId,
                                                @Valid @RequestBody OfferRequest request) {
        OfferResponse offer = offerService.create(productId, request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .path("/{id}")
                .buildAndExpand(offer.id())
                .toUri();
        return ResponseEntity.created(location).body(offer);
    }
}

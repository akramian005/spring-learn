package com.learn.catalog.offer;

import com.learn.catalog.common.web.PageResponse;
import com.learn.catalog.common.web.SortValidator;
import com.learn.catalog.offer.dto.CreateOfferRequest;
import com.learn.catalog.offer.dto.OfferResponse;
import com.learn.catalog.offer.dto.UpdateOfferRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/products/{productId}/offers")
public class OfferController {

    private static final List<String> SORTABLE_FIELDS =
            List.of("id", "seller", "price", "quantity", "createdAt", "updatedAt");

    private final OfferService offerService;

    public OfferController(OfferService offerService) {
        this.offerService = offerService;
    }

    @GetMapping
    public PageResponse<OfferResponse> getAll(@PathVariable Long productId,
                                              @PageableDefault(size = 20, sort = {"price", "id"}) Pageable pageable) {
        SortValidator.validate(pageable.getSort(), SORTABLE_FIELDS);
        return offerService.getAll(productId, pageable);
    }

    @GetMapping("/{offerId}")
    public OfferResponse getById(@PathVariable Long productId, @PathVariable Long offerId) {
        return offerService.getById(productId, offerId);
    }

    @PostMapping
    public ResponseEntity<OfferResponse> create(@PathVariable Long productId,
                                                @Valid @RequestBody CreateOfferRequest request) {
        OfferResponse offer = offerService.create(productId, request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .path("/{id}")
                .buildAndExpand(offer.id())
                .toUri();
        return ResponseEntity.created(location).body(offer);
    }

    @PutMapping("/{offerId}")
    public OfferResponse update(@PathVariable Long productId, @PathVariable Long offerId,
                                @Valid @RequestBody UpdateOfferRequest request) {
        return offerService.update(productId, offerId, request);
    }

    @DeleteMapping("/{offerId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long productId, @PathVariable Long offerId) {
        offerService.delete(productId, offerId);
    }
}

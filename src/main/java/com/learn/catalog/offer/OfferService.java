package com.learn.catalog.offer;

import com.learn.catalog.common.exception.ConflictException;
import com.learn.catalog.common.exception.NotFoundException;
import com.learn.catalog.common.web.PageResponse;
import com.learn.catalog.offer.dto.CreateOfferRequest;
import com.learn.catalog.offer.dto.OfferResponse;
import com.learn.catalog.offer.dto.UpdateOfferRequest;
import com.learn.catalog.product.Product;
import com.learn.catalog.product.ProductRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class OfferService {

    private final OfferRepository offerRepository;
    private final ProductRepository productRepository;

    public OfferService(OfferRepository offerRepository, ProductRepository productRepository) {
        this.offerRepository = offerRepository;
        this.productRepository = productRepository;
    }

    public PageResponse<OfferResponse> getAll(Long productId, Pageable pageable) {
        if (!productRepository.existsById(productId)) {
            throw new NotFoundException("Product", productId);
        }
        return PageResponse.from(offerRepository.findAllByProductId(productId, pageable)
                .map(OfferResponse::from));
    }

    public OfferResponse getById(Long productId, Long offerId) {
        return OfferResponse.from(findOfferOrThrow(productId, offerId));
    }

    @Transactional
    public OfferResponse create(Long productId, CreateOfferRequest request) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new NotFoundException("Product", productId));
        Offer offer = new Offer(product, request.seller(), request.price(), request.quantity());
        return OfferResponse.from(offerRepository.save(offer));
    }

    @Transactional
    public OfferResponse update(Long productId, Long offerId, UpdateOfferRequest request) {
        Offer offer = findOfferOrThrow(productId, offerId);
        if (!offer.getVersion().equals(request.version())) {
            throw new ConflictException(
                    "Offer with id %d has been changed by someone else, reload it and try again".formatted(offerId));
        }
        offer.setSeller(request.seller());
        offer.setPrice(request.price());
        offer.setQuantity(request.quantity());
        offerRepository.flush();
        return OfferResponse.from(offer);
    }

    @Transactional
    public void delete(Long productId, Long offerId) {
        Offer offer = findOfferOrThrow(productId, offerId);
        offerRepository.delete(offer);
    }

    private Offer findOfferOrThrow(Long productId, Long offerId) {
        return offerRepository.findByIdAndProductId(offerId, productId)
                .orElseThrow(() -> new NotFoundException("Offer", offerId));
    }
}

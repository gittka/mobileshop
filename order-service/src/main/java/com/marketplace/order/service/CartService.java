package com.marketplace.order.service;

import com.marketplace.common.exception.BusinessRuleViolationException;
import com.marketplace.common.exception.ForbiddenException;
import com.marketplace.common.exception.ResourceNotFoundException;
import com.marketplace.common.security.JwtUserDetails;
import com.marketplace.order.client.CatalogClient;
import com.marketplace.order.client.dto.CatalogProductViewDto;
import com.marketplace.order.client.dto.CatalogVariantViewDto;
import com.marketplace.order.dto.CartItemDto;
import com.marketplace.order.dto.CartRequest;
import com.marketplace.order.entity.CartItem;
import com.marketplace.order.repository.CartItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Customer cart. The cart stores only ids and quantities; display prices are
 * always hydrated from the catalog at read time so stale or tampered values
 * can never be used for charging.
 */
@Service
@RequiredArgsConstructor
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final CatalogClient catalogClient;

    @Transactional
    public CartItemDto addItem(JwtUserDetails user, CartRequest request) {
        CartItem existing = request.getVariantId() == null
                ? cartItemRepository.findByCustomerIdAndProductIdAndVariantIdIsNull(
                        user.getUserId(), request.getProductId()).orElse(null)
                : cartItemRepository.findByCustomerIdAndProductIdAndVariantId(
                        user.getUserId(), request.getProductId(), request.getVariantId())
                        .orElse(null);

        int newQuantity = (existing != null ? existing.getQuantity() : 0) + request.getQuantity();
        if (newQuantity < 1) {
            throw new BusinessRuleViolationException("Cart quantity must be at least 1");
        }

        CartItem item = existing != null ? existing : CartItem.builder()
                .id(UUID.randomUUID())
                .customerId(user.getUserId())
                .productId(request.getProductId())
                .variantId(request.getVariantId())
                .build();
        item.setQuantity(newQuantity);
        CartItem saved = cartItemRepository.save(item);

        return hydrate(saved);
    }

    @Transactional(readOnly = true)
    public List<CartItemDto> getCart(JwtUserDetails user) {
        return cartItemRepository.findByCustomerId(user.getUserId()).stream()
                .map(this::hydrate)
                .collect(Collectors.toList());
    }

    @Transactional
    public void updateQuantity(JwtUserDetails user, UUID cartItemId, int quantity) {
        CartItem item = loadOwnedCartLine(user.getUserId(), cartItemId);
        if (quantity < 1) {
            cartItemRepository.delete(item);
        } else {
            item.setQuantity(quantity);
            cartItemRepository.save(item);
        }
    }

    @Transactional
    public void removeItem(JwtUserDetails user, UUID cartItemId) {
        cartItemRepository.delete(loadOwnedCartLine(user.getUserId(), cartItemId));
    }

    @Transactional
    public void clearCart(JwtUserDetails user) {
        cartItemRepository.deleteByCustomerId(user.getUserId());
    }

    private CartItem loadOwnedCartLine(UUID customerId, UUID cartItemId) {
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found: " + cartItemId));
        if (!item.getCustomerId().equals(customerId)) {
            throw new ForbiddenException("Cart item does not belong to the authenticated user");
        }
        return item;
    }

    private CartItemDto hydrate(CartItem cartItem) {
        CatalogProductViewDto product = catalogClient.getProductById(cartItem.getProductId());

        BigDecimal unitPrice;
        String sku;
        if (cartItem.getVariantId() != null) {
            CatalogVariantViewDto variant = findVariant(product, cartItem.getVariantId());
            unitPrice = variant.getPrice();
            sku = variant.getSku();
        } else {
            unitPrice = product.getBasePrice();
            sku = product.getSku();
        }

        return CartItemDto.builder()
                .id(cartItem.getId())
                .productId(cartItem.getProductId())
                .variantId(cartItem.getVariantId())
                .quantity(cartItem.getQuantity())
                .productName(product.getName())
                .sku(sku)
                .unitPrice(unitPrice)
                .lineTotal(unitPrice.multiply(BigDecimal.valueOf(cartItem.getQuantity())))
                .build();
    }

    private CatalogVariantViewDto findVariant(CatalogProductViewDto product, UUID variantId) {
        return product.getVariants() == null ? null
                : product.getVariants().stream()
                        .filter(v -> variantId.equals(v.getId()))
                        .findFirst()
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Variant no longer available: " + variantId));
    }
}

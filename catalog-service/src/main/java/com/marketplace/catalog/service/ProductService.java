package com.marketplace.catalog.service;

import com.marketplace.catalog.client.StoreClient;
import com.marketplace.catalog.client.dto.StoreViewDto;
import com.marketplace.catalog.dto.CreateProductRequest;
import com.marketplace.catalog.dto.ProductDto;
import com.marketplace.catalog.dto.UpdateProductRequest;
import com.marketplace.catalog.entity.Product;
import com.marketplace.catalog.entity.ProductImage;
import com.marketplace.catalog.entity.ProductVariant;
import com.marketplace.catalog.exception.ProductNotFoundException;
import com.marketplace.catalog.mapper.ProductMapper;
import com.marketplace.catalog.repository.BrandRepository;
import com.marketplace.catalog.repository.CategoryRepository;
import com.marketplace.catalog.repository.ProductRepository;
import com.marketplace.common.exception.BusinessRuleViolationException;
import com.marketplace.common.exception.ForbiddenException;
import com.marketplace.common.security.JwtUserDetails;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * Product management for the catalog service.
 *
 * <p>Reads are public (served through the gateway's {@code permitAll} rule);
 * every write operation is gated on <em>store ownership</em>: a caller may
 * only publish or modify products in a store they own, staff, or (as {@code
 * ADMIN}) moderate. Ownership is verified against store-service over Feign
 * using the gateway-verified caller identity — never trusted from the request
 * body.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final ProductMapper productMapper;
    private final StoreClient storeClient;

    private static final SecureRandom RANDOM = new SecureRandom();

    // ------------------------------------------------------------------ reads

    public ProductDto getProductById(UUID id) {
        return productRepository.findById(id)
                .map(productMapper::toDto)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + id));
    }

    public Page<ProductDto> search(String q, UUID storeId, UUID categoryId, UUID brandId,
                                  BigDecimal minPrice, BigDecimal maxPrice,
                                  Product.ProductStatus status, Pageable pageable) {
        Pageable effectivePageable = pageable != null ? pageable : Pageable.ofSize(20);
        Page<Product> page = searchActiveProducts(q, storeId, categoryId, brandId, minPrice, maxPrice,
                status, effectivePageable);
        return page.map(productMapper::toDto);
    }

    /**
     * Seller console view: every product of the caller's stores regardless of
     * status or visibility (drafts, archived, hidden — everything they own
     * or staff).
     */
    public Page<ProductDto> sellerProducts(JwtUserDetails user, Pageable pageable) {
        List<UUID> storeIds = resolveCallableStoreIds(user.getUserId());
        Pageable effectivePageable = pageable != null ? pageable : Pageable.ofSize(20);
        if (storeIds.isEmpty()) {
            return new org.springframework.data.domain.PageImpl<>(List.of(), effectivePageable, 0);
        }
        Page<Product> page = productRepository.findAll(
                (root, query, cb) -> root.get("storeId").in(storeIds),
                effectivePageable);
        return page.map(productMapper::toDto);
    }

    /**
     * Public listing of a store's sellable catalog (active, visible or
     * catalog-only products).
     */
    public Page<ProductDto> listByStore(UUID storeId, Pageable pageable) {
        Pageable effectivePageable = pageable != null ? pageable : Pageable.ofSize(20);
        Page<Product> page = productRepository.findActiveByStoreId(storeId,
                effectivePageable);
        return page.map(productMapper::toDto);
    }

    /**
     * The stores the caller may manage: their owned stores plus every active
     * staff position. Both lists are resolved against store-service over the
     * forwarded, gateway-verified identity, so a caller cannot learn about —
     * or reach into — stores they have no rights on.
     */
    private List<UUID> resolveCallableStoreIds(UUID callerId) {
        Set<UUID> storeIds = new LinkedHashSet<>();
        try {
            var stores = storeClient.myStores().getData();
            if (stores != null && stores.getContent() != null) {
                stores.getContent().stream()
                        .filter(s -> callerId.equals(s.getOwnerId()))
                        .map(StoreViewDto::getId)
                        .filter(java.util.Objects::nonNull)
                        .forEach(storeIds::add);
            }
        } catch (Exception ignored) {
            // owned-store lookup unavailable — staff positions below still apply
        }
        try {
            var positions = storeClient.myStaffPositions().getData();
            if (positions != null) {
                positions.stream()
                        .filter(p -> callerId.equals(p.getUserId())
                                && Boolean.TRUE.equals(p.getIsActive()))
                        .map(p -> p.getStoreId())
                        .filter(java.util.Objects::nonNull)
                        .forEach(storeIds::add);
            }
        } catch (Exception ignored) {
            // staff lookup unavailable — owned stores above still apply
        }
        return new ArrayList<>(storeIds);
    }

    private Page<Product> searchActiveProducts(String q, UUID storeId, UUID categoryId, UUID brandId,
                                              BigDecimal minPrice, BigDecimal maxPrice,
                                              Product.ProductStatus status, Pageable pageable) {
        Pageable effectivePageable = pageable != null ? pageable : Pageable.ofSize(20);
        Specification<Product> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            Product.ProductStatus effectiveStatus =
                    status != null ? status : Product.ProductStatus.ACTIVE;
            predicates.add(cb.equal(root.get("status"), effectiveStatus));
            predicates.add(root.get("visibility").in(
                    Product.ProductVisibility.VISIBLE,
                    Product.ProductVisibility.CATALOG_ONLY,
                    Product.ProductVisibility.SEARCH_ONLY));

            // Replaced manual CriteriaBuilder with standard JPA CriteriaBuilder methods compatible with JPA 3+
            if (storeId != null) {
                predicates.add(cb.equal(root.get("storeId"), storeId));
            }
            if (categoryId != null) {
                predicates.add(cb.equal(root.get("category").get("id"), categoryId));
            }
            if (brandId != null) {
                predicates.add(cb.equal(root.get("brand").get("id"), brandId));
            }
            if (minPrice != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("basePrice"), minPrice));
            }
            if (maxPrice != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("basePrice"), maxPrice));
            }
            if (StringUtils.hasText(q)) {
                String pattern = "%" + q.trim().toLowerCase(Locale.ROOT) + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("name")), pattern),
                        cb.like(cb.lower(root.get("description")), pattern),
                        cb.like(cb.lower(root.get("shortDescription")), pattern),
                        cb.like(cb.lower(root.get("sku")), pattern)));
            }

            query.where(predicates.toArray(new Predicate[0]));
            return query.getRestriction();
        };

        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt")
                .and(Sort.by(Sort.Direction.ASC, "name"));
        org.springframework.data.domain.PageRequest finalPageable =
                org.springframework.data.domain.PageRequest.of(
                        effectivePageable.getPageNumber(),
                        effectivePageable.getPageSize(),
                        effectivePageable.getSort().isSorted() ? effectivePageable.getSort().and(sort) : sort);
        return productRepository.findAll(spec, finalPageable);
    }

    // ---------------------------------------------------------------- writes

    @Transactional
    public ProductDto createProduct(CreateProductRequest request, JwtUserDetails user) {
        verifyOwnership(request.getStoreId(), user);

        var category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ProductNotFoundException("Category not found: " + request.getCategoryId()));
        var brand = request.getBrandId() == null
                ? null
                : brandRepository.findById(request.getBrandId())
                        .orElseThrow(() -> new ProductNotFoundException("Brand not found: " + request.getBrandId()));

        Product product = Product.builder()
                .storeId(request.getStoreId())
                .category(category)
                .brand(brand)
                .name(request.getName())
                .slug(uniqueSlug(request.getName(), request.getSlug()))
                .description(request.getDescription())
                .shortDescription(request.getShortDescription())
                .sku(StringUtils.hasText(request.getSku())
                        ? ensureUniqueSku(request.getSku().trim())
                        : generateSku(request.getName()))
                .status(parseStatus(request.getStatus(), Product.ProductStatus.DRAFT))
                .visibility(parseVisibility(request.getVisibility(), Product.ProductVisibility.VISIBLE))
                .basePrice(request.getBasePrice())
                .compareAtPrice(request.getCompareAtPrice())
                .costPrice(request.getCostPrice())
                .currency(StringUtils.hasText(request.getCurrency()) ? request.getCurrency() : "USD")
                .trackInventory(Boolean.TRUE.equals(request.getTrackInventory()))
                .continueSellingWhenOutOfStock(Boolean.TRUE.equals(request.getContinueSellingWhenOutOfStock()))
                .build();

        if (product.getStatus() == Product.ProductStatus.ACTIVE) {
            if (product.getPublishedAt() == null) {
                product.setPublishedAt(Instant.now());
            }
        }
        product.setCreatedBy(user.getUserId());

        List<ProductVariant> variants = new ArrayList<>();
        if (request.getVariants() != null) {
            int position = 0;
            for (CreateProductRequest.ProductVariantRequest vr : request.getVariants()) {
                ProductVariant variant = ProductVariant.builder()
                        .product(product)
                        .name(vr.getName())
                        .sku(vr.getSku() != null ? vr.getSku() : generateVariantSku(product.getSku(), position))
                        .price(vr.getPrice())
                        .compareAtPrice(vr.getCompareAtPrice())
                        .costPrice(vr.getCostPrice())
                        .barcode(vr.getBarcode())
                        .inventoryQuantity(vr.getInventoryQuantity() != null ? vr.getInventoryQuantity() : 0)
                        .inventoryPolicy(parseVariantPolicy(vr.getInventoryPolicy()))
                        .isDefault(Boolean.TRUE.equals(vr.getIsDefault()))
                        .position(position++)
                        .status(parseVariantStatus(vr.getStatus()))
                        .createdBy(user.getUserId())
                        .build();
                variants.add(variant);
            }
        }
        if (variants.isEmpty()) {
            variants.add(ProductVariant.builder()
                    .product(product)
                    .sku(generateVariantSku(product.getSku(), 0))
                    .price(product.getBasePrice())
                    .compareAtPrice(product.getCompareAtPrice())
                    .costPrice(product.getCostPrice())
                    .inventoryQuantity(0)
                    .inventoryPolicy(ProductVariant.InventoryPolicy.DENY)
                    .isDefault(true)
                    .position(0)
                    .status(ProductVariant.VariantStatus.ACTIVE)
                    .createdBy(user.getUserId())
                    .build());
        }
        product.setVariants(variants);

        List<ProductImage> images = new ArrayList<>();
        if (request.getImages() != null) {
            int imgPosition = 0;
            for (CreateProductRequest.ProductImageRequest ir : request.getImages()) {
                images.add(ProductImage.builder()
                        .product(product)
                        .url(ir.getUrl())
                        .altText(ir.getAltText())
                        .position(ir.getPosition() != null ? ir.getPosition() : imgPosition++)
                        .isMain(Boolean.TRUE.equals(ir.getIsMain()))
                        .build());
            }
        }
        product.setImages(images);

        Product saved = productRepository.save(product);
        return productMapper.toDto(saved);
    }

    @Transactional
    public ProductDto updateProduct(UUID id, UpdateProductRequest request, JwtUserDetails user) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found: " + id));
        verifyOwnership(product.getStoreId(), user);

        if (StringUtils.hasText(request.getName())) product.setName(request.getName());
        if (request.getDescription() != null) product.setDescription(request.getDescription());
        if (request.getShortDescription() != null) product.setShortDescription(request.getShortDescription());
        if (request.getStatus() != null) {
            Product.ProductStatus status = parseStatus(request.getStatus(), product.getStatus());
            product.setStatus(status);
            if (status == Product.ProductStatus.ACTIVE && product.getPublishedAt() == null) {
                product.setPublishedAt(Instant.now());
            }
        }
        if (request.getVisibility() != null) {
            product.setVisibility(parseVisibility(request.getVisibility(), product.getVisibility()));
        }
        if (request.getBasePrice() != null) product.setBasePrice(request.getBasePrice());
        if (request.getCompareAtPrice() != null) product.setCompareAtPrice(request.getCompareAtPrice());
        if (request.getCostPrice() != null) product.setCostPrice(request.getCostPrice());
        if (StringUtils.hasText(request.getCurrency())) product.setCurrency(request.getCurrency());
        if (request.getTrackInventory() != null) product.setTrackInventory(request.getTrackInventory());
        if (request.getContinueSellingWhenOutOfStock() != null) {
            product.setContinueSellingWhenOutOfStock(request.getContinueSellingWhenOutOfStock());
        }
        if (request.getCategoryId() != null) {
            product.setCategory(categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ProductNotFoundException("Category not found: " + request.getCategoryId())));
        }
        if (request.getBrandId() != null) {
            product.setBrand(brandRepository.findById(request.getBrandId())
                    .orElseThrow(() -> new ProductNotFoundException("Brand not found: " + request.getBrandId())));
        }
        product.setUpdatedBy(user.getUserId());

        if (request.getVariants() != null) {
            List<ProductVariant> variants = new ArrayList<>();
            int position = 0;
            for (CreateProductRequest.ProductVariantRequest vr : request.getVariants()) {
                variants.add(ProductVariant.builder()
                        .product(product)
                        .name(vr.getName())
                        .sku(vr.getSku() != null ? vr.getSku() : generateVariantSku(product.getSku(), position))
                        .price(vr.getPrice())
                        .compareAtPrice(vr.getCompareAtPrice())
                        .costPrice(vr.getCostPrice())
                        .barcode(vr.getBarcode())
                        .inventoryQuantity(vr.getInventoryQuantity() != null ? vr.getInventoryQuantity() : 0)
                        .inventoryPolicy(parseVariantPolicy(vr.getInventoryPolicy()))
                        .isDefault(Boolean.TRUE.equals(vr.getIsDefault()))
                        .position(position++)
                        .status(parseVariantStatus(vr.getStatus()))
                        .build());
            }
            product.setVariants(variants);
        }
        if (request.getImages() != null) {
            List<ProductImage> images = new ArrayList<>();
            int imgPosition = 0;
            for (CreateProductRequest.ProductImageRequest ir : request.getImages()) {
                images.add(ProductImage.builder()
                        .product(product)
                        .url(ir.getUrl())
                        .altText(ir.getAltText())
                        .position(ir.getPosition() != null ? ir.getPosition() : imgPosition++)
                        .isMain(Boolean.TRUE.equals(ir.getIsMain()))
                        .build());
            }
            product.setImages(images);
        }

        Product saved = productRepository.save(product);
        return productMapper.toDto(saved);
    }

    /**
     * Soft-remove: archive the product so order history (which references it)
     * remains intact. A hard delete would cascade to its variants and orphan
     * historical order lines.
     */
    @Transactional
    public ProductDto archiveProduct(UUID id, JwtUserDetails user) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found: " + id));
        verifyOwnership(product.getStoreId(), user);
        product.setStatus(Product.ProductStatus.ARCHIVED);
        product.setVisibility(Product.ProductVisibility.HIDDEN);
        product.setUpdatedBy(user.getUserId());
        return productMapper.toDto(productRepository.save(product));
    }

    // -------------------------------------------------------- ownership check

    /**
     * Verify the caller may manage products of {@code storeId}: they must be
     * the store owner, a staff member of the store, or an {@code ADMIN}. The
     * check runs against store-service so it can never be satisfied by
     * guessing a store id.
     */
    private void verifyOwnership(UUID storeId, JwtUserDetails user) {
        if (user == null || user.getUserId() == null) {
            throw new ForbiddenException("Authentication required");
        }

        boolean isStaff = false;
        boolean isOwner = false;
        try {
            StoreViewDto store = storeClient.getStore(storeId).getData();
            if (store != null) {
                isOwner = user.getUserId().equals(store.getOwnerId());
            }
        } catch (Exception e) {
            throw new ForbiddenException("Cannot verify access to store " + storeId);
        }

        if (isOwner) {
            return;
        }
        if (hasAdminRole(user)) {
            return;
        }
        try {
            var positions = storeClient.myStaffPositions().getData();
            isStaff = positions != null && positions.stream()
                    .anyMatch(p -> storeId.equals(p.getStoreId())
                            && Boolean.TRUE.equals(p.getIsActive()));
        } catch (Exception e) {
            isStaff = false;
        }

        if (!isStaff) {
            throw new ForbiddenException("You do not have access to this store");
        }
    }

    private boolean hasAdminRole(JwtUserDetails user) {
        List<String> roles = user.getRoles();
        if (roles == null) {
            return false;
        }
        return roles.contains("ADMIN") || roles.contains("SUPER_ADMIN");
    }

    // ------------------------------------------------------------ helpers

    private Product.ProductStatus parseStatus(String s, Product.ProductStatus def) {
        if (!StringUtils.hasText(s)) return def;
        try {
            return Product.ProductStatus.valueOf(s.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            return def;
        }
    }

    private Product.ProductVisibility parseVisibility(String s, Product.ProductVisibility def) {
        if (!StringUtils.hasText(s)) return def;
        try {
            return Product.ProductVisibility.valueOf(s.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            return def;
        }
    }

    private ProductVariant.InventoryPolicy parseVariantPolicy(String s) {
        if (!StringUtils.hasText(s)) return ProductVariant.InventoryPolicy.DENY;
        try {
            return ProductVariant.InventoryPolicy.valueOf(s.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            return ProductVariant.InventoryPolicy.DENY;
        }
    }

    private ProductVariant.VariantStatus parseVariantStatus(String s) {
        if (!StringUtils.hasText(s)) return ProductVariant.VariantStatus.ACTIVE;
        try {
            return ProductVariant.VariantStatus.valueOf(s.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            return ProductVariant.VariantStatus.ACTIVE;
        }
    }

    private String uniqueSlug(String name, String requestedSlug) {
        String base = StringUtils.hasText(requestedSlug) ? requestedSlug : slugify(name);
        String slug = base;
        if (productRepository.existsBySlug(slug)) {
            slug = base + "-" + RANDOM.nextInt(100000);
        }
        return slug;
    }

    private String ensureUniqueSku(String requested) {
        String sku = requested.trim();
        if (productRepository.existsBySku(sku)) {
            throw new BusinessRuleViolationException(
                    "A product with SKU '" + sku + "' already exists; SKUs must be unique");
        }
        return sku;
    }

    private String generateSku(String name) {
        String base = slugify(name);
        String suffix = Integer.toHexString(RANDOM.nextInt(0x7fffffff));
        String candidate = base + "-" + suffix;
        int guard = 0;
        while (productRepository.existsBySku(candidate) && guard < 10) {
            candidate = base + "-" + Integer.toHexString(RANDOM.nextInt(0x7fffffff));
            guard++;
        }
        return candidate;
    }

    private String generateVariantSku(String productSku, int position) {
        String candidate = productSku + "-" + position;
        int guard = 0;
        while (productRepository.existsBySku(candidate) && guard < 10) {
            candidate = productSku + "-" + position + "-" + RANDOM.nextInt(100000);
            guard++;
        }
        return candidate;
    }

    private String slugify(String input) {
        if (!StringUtils.hasText(input)) {
            return UUID.randomUUID().toString().substring(0, 8);
        }
        String slug = input.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
        if (slug.length() < 3) {
            slug = slug + "-" + UUID.randomUUID().toString().substring(0, 8);
        }
        return slug;
    }
}

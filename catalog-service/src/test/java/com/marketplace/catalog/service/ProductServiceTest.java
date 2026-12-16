package com.marketplace.catalog.service;

import com.marketplace.catalog.client.StoreClient;
import com.marketplace.catalog.client.dto.StoreApiResponse;
import com.marketplace.catalog.client.dto.StoreStaffView;
import com.marketplace.catalog.client.dto.StoreViewDto;
import com.marketplace.catalog.dto.CreateProductRequest;
import com.marketplace.catalog.repository.BrandRepository;
import com.marketplace.catalog.repository.CategoryRepository;
import com.marketplace.catalog.repository.ProductRepository;
import com.marketplace.common.exception.ForbiddenException;
import com.marketplace.common.security.JwtUserDetails;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private BrandRepository brandRepository;

    @Mock
    private com.marketplace.catalog.mapper.ProductMapper productMapper;

    @Mock
    private StoreClient storeClient;

    @InjectMocks
    private ProductService productService;

    private final UUID callerId = UUID.fromString("33333333-3333-3333-3333-333333333333"); // customer, not owner
    private final UUID foreignOwnerId = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private final UUID storeId = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
    private final UUID categoryId = UUID.fromString("a0000000-0000-0000-0000-000000000001");

    @Test
    void createProduct_sellerCannotTouchOtherStore_throwsForbidden() {
        // store owned by someone else
        StoreViewDto store = new StoreViewDto();
        store.setId(storeId);
        store.setOwnerId(foreignOwnerId);
        StoreApiResponse<StoreViewDto> storeResp = new StoreApiResponse<>();
        storeResp.setSuccess(true);
        storeResp.setData(store);
        when(storeClient.getStore(storeId)).thenReturn(storeResp);

        // no staff positions for caller
        StoreApiResponse<List<StoreStaffView>> staffResp = new StoreApiResponse<>();
        staffResp.setSuccess(true);
        staffResp.setData(List.of());
        when(storeClient.myStaffPositions()).thenReturn(staffResp);

        JwtUserDetails user = JwtUserDetails.builder()
                .userId(callerId)
                .roles(List.of()) // not admin
                .build();

        CreateProductRequest req = CreateProductRequest.builder()
                .storeId(storeId)
                .categoryId(categoryId)
                .name("Hijacked Product")
                .basePrice(new BigDecimal("9.99"))
                .trackInventory(true)
                .build();

        assertThatThrownBy(() -> productService.createProduct(req, user))
                .isInstanceOf(ForbiddenException.class)
                .hasMessage("You do not have access to this store");

        verify(productRepository, never()).save(any());
    }

    @Test
    void createProduct_unauthenticated_throwsForbidden() {
        JwtUserDetails user = null;
        CreateProductRequest req = CreateProductRequest.builder()
                .storeId(storeId)
                .categoryId(categoryId)
                .name("X")
                .basePrice(new BigDecimal("1.00"))
                .trackInventory(true)
                .build();

        assertThatThrownBy(() -> productService.createProduct(req, user))
                .isInstanceOf(ForbiddenException.class)
                .hasMessage("Authentication required");

        verify(storeClient, never()).getStore(any());
    }

    @Test
    void createProduct_adminCanTouchAnyStore_allowedThroughOwnership() {
        StoreViewDto store = new StoreViewDto();
        store.setId(storeId);
        store.setOwnerId(foreignOwnerId);
        StoreApiResponse<StoreViewDto> storeResp = new StoreApiResponse<>();
        storeResp.setSuccess(true);
        storeResp.setData(store);
        when(storeClient.getStore(storeId)).thenReturn(storeResp);

        // admin role bypasses ownership; but createProduct proceeds to category lookup -> ProductNotFoundException
        // We only assert ownership check passes (no ForbiddenException). Stub category to throw to stop flow.
        when(categoryRepository.findById(categoryId)).thenThrow(new RuntimeException("stop"));

        JwtUserDetails user = JwtUserDetails.builder()
                .userId(callerId)
                .roles(List.of("ADMIN"))
                .build();

        CreateProductRequest req = CreateProductRequest.builder()
                .storeId(storeId)
                .categoryId(categoryId)
                .name("Admin Product")
                .basePrice(new BigDecimal("1.00"))
                .trackInventory(true)
                .build();

        // ownership passes; downstream throws (not ForbiddenException)
        assertThatThrownBy(() -> productService.createProduct(req, user))
                .isNotInstanceOf(ForbiddenException.class);
    }
}
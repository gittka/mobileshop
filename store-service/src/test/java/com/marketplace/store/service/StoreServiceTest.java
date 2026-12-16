package com.marketplace.store.service;

import com.marketplace.common.exception.ResourceNotFoundException;
import com.marketplace.common.exception.ValidationException;
import com.marketplace.common.util.SlugGenerator;
import com.marketplace.store.dto.StoreDto;
import com.marketplace.store.entity.Store;
import com.marketplace.store.repository.StoreRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StoreServiceTest {

    @Mock
    private StoreRepository storeRepository;

    @Spy
    private SlugGenerator slugGenerator = new SlugGenerator();

    @InjectMocks
    private StoreService storeService;

    private final UUID ownerId = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private final UUID foreignUserId = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private final UUID storeId = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");

    private Store store;

    @BeforeEach
    void setUp() {
        store = Store.builder()
                .id(storeId)
                .ownerId(ownerId)
                .name("Tech Zone")
                .slug("tech-zone")
                .description("Tech gadgets")
                .status(Store.StoreStatus.ACTIVE)
                .isActive(true)
                .build();
    }

    @Test
    void createStore_enforcesOneStorePerUser() {
        when(storeRepository.countByOwnerId(ownerId)).thenReturn(1L);

        StoreDto dto = StoreDto.builder().name("Second Store").build();

        assertThatThrownBy(() -> storeService.createStore(ownerId, dto))
                .isInstanceOf(ValidationException.class)
                .hasMessage("User already has a store. Only one store per user is allowed.");

        verify(storeRepository, never()).save(any());
    }

    @Test
    void createStore_generatesUniqueSlug() {
        when(storeRepository.countByOwnerId(ownerId)).thenReturn(0L);
        when(storeRepository.existsBySlug("tech-zone")).thenReturn(true);
        when(storeRepository.existsBySlug("tech-zone-1")).thenReturn(false);

        when(storeRepository.save(any(Store.class))).thenAnswer(inv -> {
            Store s = inv.getArgument(0);
            s.setId(storeId);
            return s;
        });

        StoreDto dto = StoreDto.builder().name("Tech Zone").build();
        StoreDto created = storeService.createStore(ownerId, dto);

        assertThat(created.getSlug()).isEqualTo("tech-zone-1");
        assertThat(created.getOwnerId()).isEqualTo(ownerId);
        assertThat(created.getStatus()).isEqualTo(Store.StoreStatus.PENDING);
        assertThat(created.getIsActive()).isFalse();
    }

    @Test
    void updateStore_ownerOnly_failsForForeignUser() {
        when(storeRepository.findById(storeId)).thenReturn(Optional.of(store));

        StoreDto dto = StoreDto.builder().name("Renamed Store").build();

        assertThatThrownBy(() -> storeService.updateStore(storeId, foreignUserId, dto))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Store not found for user: " + foreignUserId);

        verify(storeRepository, never()).save(any());
    }

    @Test
    void updateStore_ownerOnly_succeedsForOwner() {
        when(storeRepository.findById(storeId)).thenReturn(Optional.of(store));
        when(storeRepository.save(any(Store.class))).thenAnswer(inv -> inv.getArgument(0));

        StoreDto dto = StoreDto.builder().name("Tech Zone Updated").description("New desc").build();

        StoreDto updated = storeService.updateStore(storeId, ownerId, dto);

        assertThat(updated.getName()).isEqualTo("Tech Zone Updated");
        assertThat(updated.getSlug()).isEqualTo("tech-zone-updated");
    }

    @Test
    void deleteStore_ownerOnly_failsForForeignUser() {
        when(storeRepository.findById(storeId)).thenReturn(Optional.of(store));

        assertThatThrownBy(() -> storeService.deleteStore(storeId, foreignUserId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Store not found for user: " + foreignUserId);

        verify(storeRepository, never()).delete(any());
    }

    @Test
    void deleteStore_ownerOnly_succeedsForOwner() {
        when(storeRepository.findById(storeId)).thenReturn(Optional.of(store));

        storeService.deleteStore(storeId, ownerId);

        verify(storeRepository).delete(store);
    }
}

package com.marketplace.user.repository;

import com.marketplace.user.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AddressRepository extends JpaRepository<Address, UUID> {

    List<Address> findByUserIdOrderByIsDefaultDescCreatedAtAsc(UUID userId);

    List<Address> findByUserIdAndAddressType(UUID userId, Address.AddressType addressType);

    Optional<Address> findByUserIdAndIsDefaultTrueAndAddressType(UUID userId, Address.AddressType addressType);

    Optional<Address> findByUserIdAndIsDefaultTrue(UUID userId);

    @Modifying
    @Transactional
    @Query("UPDATE Address a SET a.isDefault = false WHERE a.userId = :userId AND a.addressType = :addressType")
    void unsetDefaultAddresses(@Param("userId") UUID userId, @Param("addressType") Address.AddressType addressType);

    @Modifying
    @Transactional
    @Query("UPDATE Address a SET a.isDefault = false WHERE a.userId = :userId")
    void unsetAllDefaultAddresses(@Param("userId") UUID userId);

    boolean existsByUserIdAndId(UUID userId, UUID addressId);

    long countByUserIdAndAddressType(UUID userId, Address.AddressType addressType);
}
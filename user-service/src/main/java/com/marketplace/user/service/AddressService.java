package com.marketplace.user.service;

import com.marketplace.common.exception.ResourceNotFoundException;
import com.marketplace.common.exception.ValidationException;
import com.marketplace.user.dto.AddressDto;
import com.marketplace.user.entity.Address;
import com.marketplace.user.repository.AddressRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AddressService {

    private final AddressRepository addressRepository;

    public List<AddressDto> getAllAddresses(UUID userId) {
        return addressRepository.findByUserIdOrderByIsDefaultDescCreatedAtAsc(userId)
                .stream()
                .map(AddressDto::fromEntity)
                .collect(Collectors.toList());
    }

    public List<AddressDto> getAddressesByType(UUID userId, Address.AddressType addressType) {
        return addressRepository.findByUserIdAndAddressType(userId, addressType)
                .stream()
                .map(AddressDto::fromEntity)
                .collect(Collectors.toList());
    }

    public AddressDto getDefaultAddress(UUID userId, Address.AddressType addressType) {
        return addressRepository.findByUserIdAndIsDefaultTrueAndAddressType(userId, addressType)
                .map(AddressDto::fromEntity)
                .orElse(null);
    }

    public AddressDto getAddress(UUID userId, UUID addressId) {
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found: " + addressId));

        if (!address.getUserId().equals(userId)) {
            throw new ResourceNotFoundException("Address not found for user: " + userId);
        }

        return AddressDto.fromEntity(address);
    }

    public AddressDto createAddress(UUID userId, AddressDto addressDto) {
        // If setting as default, unset other defaults of same type
        if (Boolean.TRUE.equals(addressDto.getIsDefault())) {
            addressRepository.unsetDefaultAddresses(userId, addressDto.getAddressType());
        }

        // If this is the first address of this type, make it default
        long count = addressRepository.countByUserIdAndAddressType(userId, addressDto.getAddressType());
        boolean isFirst = count == 0;

        Address address = Address.builder()
                .userId(userId)
                .addressType(addressDto.getAddressType())
                .label(addressDto.getLabel())
                .fullName(addressDto.getFullName())
                .phoneNumber(addressDto.getPhoneNumber())
                .addressLine1(addressDto.getAddressLine1())
                .addressLine2(addressDto.getAddressLine2())
                .city(addressDto.getCity())
                .stateProvince(addressDto.getStateProvince())
                .postalCode(addressDto.getPostalCode())
                .country(addressDto.getCountry())
                .countryCode(addressDto.getCountryCode())
                .isDefault(isFirst || Boolean.TRUE.equals(addressDto.getIsDefault()))
                .instructions(addressDto.getInstructions())
                .build();

        Address saved = addressRepository.save(address);
        log.info("Address created for user: {}, addressId: {}", userId, saved.getId());
        return AddressDto.fromEntity(saved);
    }

    public AddressDto updateAddress(UUID userId, UUID addressId, AddressDto addressDto) {
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found: " + addressId));

        if (!address.getUserId().equals(userId)) {
            throw new ResourceNotFoundException("Address not found for user: " + userId);
        }

        // Handle default address change
        if (Boolean.TRUE.equals(addressDto.getIsDefault()) && !Boolean.TRUE.equals(address.getIsDefault())) {
            addressRepository.unsetDefaultAddresses(userId, addressDto.getAddressType());
        }

        address.setAddressType(addressDto.getAddressType());
        address.setLabel(addressDto.getLabel());
        address.setFullName(addressDto.getFullName());
        address.setPhoneNumber(addressDto.getPhoneNumber());
        address.setAddressLine1(addressDto.getAddressLine1());
        address.setAddressLine2(addressDto.getAddressLine2());
        address.setCity(addressDto.getCity());
        address.setStateProvince(addressDto.getStateProvince());
        address.setPostalCode(addressDto.getPostalCode());
        address.setCountry(addressDto.getCountry());
        address.setCountryCode(addressDto.getCountryCode());
        address.setIsDefault(addressDto.getIsDefault());
        address.setInstructions(addressDto.getInstructions());

        Address saved = addressRepository.save(address);
        log.info("Address updated for user: {}, addressId: {}", userId, saved.getId());
        return AddressDto.fromEntity(saved);
    }

    public void deleteAddress(UUID userId, UUID addressId) {
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found: " + addressId));

        if (!address.getUserId().equals(userId)) {
            throw new ResourceNotFoundException("Address not found for user: " + userId);
        }

        boolean wasDefault = Boolean.TRUE.equals(address.getIsDefault());
        addressRepository.delete(address);

        // If deleted address was default, set another as default
        if (wasDefault) {
            addressRepository.findByUserIdAndAddressType(userId, address.getAddressType())
                    .stream()
                    .findFirst()
                    .ifPresent(a -> {
                        a.setIsDefault(true);
                        addressRepository.save(a);
                    });
        }

        log.info("Address deleted for user: {}, addressId: {}", userId, addressId);
    }

    public AddressDto setDefaultAddress(UUID userId, UUID addressId) {
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found: " + addressId));

        if (!address.getUserId().equals(userId)) {
            throw new ResourceNotFoundException("Address not found for user: " + userId);
        }

        addressRepository.unsetDefaultAddresses(userId, address.getAddressType());
        address.setIsDefault(true);
        Address saved = addressRepository.save(address);
        log.info("Default address set for user: {}, addressId: {}", userId, saved.getId());
        return AddressDto.fromEntity(saved);
    }
}
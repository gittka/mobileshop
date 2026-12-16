package com.marketplace.user.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.marketplace.user.entity.Address;
import jakarta.validation.constraints.*;
import lombok.*;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AddressDto {

    private UUID id;
    private UUID userId;

    private Address.AddressType addressType = Address.AddressType.SHIPPING;

    @Size(max = 50)
    private String label;

    @NotBlank
    @Size(max = 100)
    private String fullName;

    @Size(max = 30)
    private String phoneNumber;

    @NotBlank
    @Size(max = 255)
    private String addressLine1;

    @Size(max = 255)
    private String addressLine2;

    @NotBlank
    @Size(max = 100)
    private String city;

    @NotBlank
    @Size(max = 100)
    private String stateProvince;

    @NotBlank
    @Size(max = 20)
    private String postalCode;

    @NotBlank
    @Size(max = 100)
    private String country;

    @Size(min = 2, max = 2)
    private String countryCode;

    private Boolean isDefault = false;

    @Size(max = 500)
    private String instructions;

    public static AddressDto fromEntity(Address address) {
        if (address == null) return null;
        return AddressDto.builder()
                .id(address.getId())
                .userId(address.getUserId())
                .addressType(address.getAddressType())
                .label(address.getLabel())
                .fullName(address.getFullName())
                .phoneNumber(address.getPhoneNumber())
                .addressLine1(address.getAddressLine1())
                .addressLine2(address.getAddressLine2())
                .city(address.getCity())
                .stateProvince(address.getStateProvince())
                .postalCode(address.getPostalCode())
                .country(address.getCountry())
                .countryCode(address.getCountryCode())
                .isDefault(address.getIsDefault())
                .instructions(address.getInstructions())
                .build();
    }
}
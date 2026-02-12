package com.tariffe.common.api.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.Data;

/**
 * Merchant registration request DTO.
 */
@Data
public class MerchantRegisterRequest {

    /**
     * Merchant name
     */
    @NotBlank(message = "Merchant name cannot be empty")
    @Size(max = 128, message = "Merchant name max length is 128 characters")
    private String merchantName;

    /**
     * Contact name
     */
    @NotBlank(message = "Contact name cannot be empty")
    private String contactName;

    /**
     * Contact phone number (Chinese mobile format)
     */
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "Invalid phone number format")
    private String contactPhone;

    /**
     * Contact email
     */
    @Email(message = "Invalid email format")
    private String contactEmail;

    /**
     * Callback notification URL
     */
    @Size(max = 512, message = "Callback URL max length is 512 characters")
    private String notifyUrl;

    /**
     * IP whitelist for API access
     */
    private List<String> ipWhitelist;
}

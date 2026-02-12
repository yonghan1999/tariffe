package com.tariffe.common.api.exception;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Validation error message for field-level errors.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValidationErrorMessage {

    /**
     * Field name with error
     */
    private String field;

    /**
     * Error message
     */
    private String message;
}

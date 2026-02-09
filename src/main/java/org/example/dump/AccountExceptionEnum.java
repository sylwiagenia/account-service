package org.example.dump;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AccountExceptionEnum {
    NOT_ENOUGH_BALANCE("Not enough balance"),
    NEGATIVE_AMOUNT("Negative amount");

    private final String message;


}

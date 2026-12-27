package com.example.multitools;

import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class UnitConversionTools {

    @Tool(description = "Convert a temperature in Celsius to Fahrenheit.")
    public BigDecimal celsiusToFahrenheit(
            @ToolParam(description = "Temperature in degrees Celsius") BigDecimal celsius) {
        celsius = validate(celsius);
        return celsius.multiply(BigDecimal.valueOf(9))
                .divide(BigDecimal.valueOf(5), 4, RoundingMode.HALF_UP)
                .add(BigDecimal.valueOf(32))
                .stripTrailingZeros();
    }

    @Tool(description = "Convert a distance in kilometers to miles.")
    public BigDecimal kilometersToMiles(
            @ToolParam(description = "Distance in kilometers") BigDecimal kilometers) {
        kilometers = validate(kilometers);
        return kilometers.multiply(new BigDecimal("0.6213711922"))
                .setScale(4, RoundingMode.HALF_UP)
                .stripTrailingZeros();
    }

    private BigDecimal validate(BigDecimal value) {
        if (value == null) {
            throw new IllegalArgumentException("A number is required.");
        }
        if (value.precision() > 30 || value.scale() < -8 || value.scale() > 8
                || value.abs().compareTo(new BigDecimal("1000000000000")) > 0) {
            throw new IllegalArgumentException("Values must be within ±1,000,000,000,000 and use at most 8 decimal places.");
        }
        return value;
    }
}

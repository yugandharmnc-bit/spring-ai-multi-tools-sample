package com.example.multitools;

import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class CalculatorTools {

    @Tool(description = "Add two numbers. Use this for arithmetic addition.")
    public BigDecimal add(
            @ToolParam(description = "First number") BigDecimal first,
            @ToolParam(description = "Second number") BigDecimal second) {
        return validate(first).add(validate(second));
    }

    @Tool(description = "Subtract the second number from the first number.")
    public BigDecimal subtract(
            @ToolParam(description = "Number to subtract from") BigDecimal first,
            @ToolParam(description = "Number to subtract") BigDecimal second) {
        return validate(first).subtract(validate(second));
    }

    @Tool(description = "Multiply two numbers.")
    public BigDecimal multiply(
            @ToolParam(description = "First number") BigDecimal first,
            @ToolParam(description = "Second number") BigDecimal second) {
        return validate(first).multiply(validate(second));
    }

    @Tool(description = "Divide the first number by the second number. Use this for arithmetic division.")
    public BigDecimal divide(
            @ToolParam(description = "Number to divide") BigDecimal first,
            @ToolParam(description = "Divisor; must not be zero") BigDecimal second) {
        first = validate(first);
        second = validate(second);
        if (second.signum() == 0) {
            throw new IllegalArgumentException("Cannot divide by zero.");
        }
        return first.divide(second, 8, RoundingMode.HALF_UP).stripTrailingZeros();
    }

    private BigDecimal validate(BigDecimal value) {
        if (value == null) {
            throw new IllegalArgumentException("A number is required.");
        }
        if (value.precision() > 30 || value.scale() < -8 || value.scale() > 8
                || value.abs().compareTo(new BigDecimal("1000000000000")) > 0) {
            throw new IllegalArgumentException("Numbers must be within ±1,000,000,000,000 and use at most 8 decimal places.");
        }
        return value;
    }
}

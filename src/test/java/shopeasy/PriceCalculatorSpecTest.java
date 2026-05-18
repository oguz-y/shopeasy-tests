package shopeasy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.*;

/**
 * Task 1 – Specification-Based Testing (Chapter 2)
 *
 * <p>Target class: {@link PriceCalculator}
 */
class PriceCalculatorSpecTest {

    private PriceCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new PriceCalculator();
    }

    // -----------------------------------------------------------------------
    // VALID PARTITIONS & BOUNDARIES
    // -----------------------------------------------------------------------

    /** * Domain Testing: Partition and Boundary Value Analysis for valid inputs.
     * Covers:
     * - basePrice: typical positive, zero (on-point boundary), large value.
     * - discountRate: typical (0-100), 0 (on-point boundary), 100 (on-point boundary).
     * - taxRate: typical (0-100), 0 (on-point boundary), 100 (on-point boundary).
     */
    @ParameterizedTest(name = "{0} => base={1}, disc={2}%, tax={3}% => expected={4}")
    @CsvSource({
        "Typical valid inputs, 100.0, 10.0, 10.0, 99.0",
        "On-point boundary: Zero base price, 0.0, 10.0, 10.0, 0.0",
        "On-point boundary: Zero discount, 100.0, 0.0, 10.0, 110.0",
        "On-point boundary: Zero tax, 100.0, 10.0, 0.0, 90.0",
        "On-point boundary: Max valid discount (100%), 100.0, 100.0, 10.0, 0.0",
        "On-point boundary: Max valid tax (100%), 100.0, 10.0, 100.0, 180.0",
        "Boundary: All dimensions at zero, 0.0, 0.0, 0.0, 0.0",
        "Partition: Very large base price, 1000000.0, 20.0, 18.0, 944000.0"
    })
    void validPartitionsAndBoundaries(String description, double base, double disc, double tax, double expected) {
        assertThat(calculator.calculate(base, disc, tax))
            .isCloseTo(expected, within(0.001));
    }

    // -----------------------------------------------------------------------
    // INVALID PARTITIONS & OFF-POINT BOUNDARIES (Relies on Task 3 assertions)
    // -----------------------------------------------------------------------

    /** Off-point boundary: Negative base price (Invalid partition < 0) */
    @Test
    void offPointBoundary_NegativeBasePrice_ThrowsException() {
        assertThatThrownBy(() -> calculator.calculate(-1.0, 10.0, 10.0))
            .isInstanceOf(AssertionError.class);
    }

    /** Off-point boundary: Negative discount rate (Invalid partition < 0) */
    @Test
    void offPointBoundary_NegativeDiscountRate_ThrowsException() {
        assertThatThrownBy(() -> calculator.calculate(100.0, -0.01, 10.0))
            .isInstanceOf(AssertionError.class);
    }

    /** Off-point boundary: Discount rate slightly over 100 (Invalid partition > 100) */
    @Test
    void offPointBoundary_OverMaxDiscountRate_ThrowsException() {
        assertThatThrownBy(() -> calculator.calculate(100.0, 100.01, 10.0))
            .isInstanceOf(AssertionError.class);
    }

    /** Off-point boundary: Negative tax rate (Invalid partition < 0) */
    @Test
    void offPointBoundary_NegativeTaxRate_ThrowsException() {
        assertThatThrownBy(() -> calculator.calculate(100.0, 10.0, -0.01))
            .isInstanceOf(AssertionError.class);
    }

    /** Off-point boundary: Tax rate slightly over 100 (Invalid partition > 100) */
    @Test
    void offPointBoundary_OverMaxTaxRate_ThrowsException() {
        assertThatThrownBy(() -> calculator.calculate(100.0, 10.0, 100.01))
            .isInstanceOf(AssertionError.class);
    }
}
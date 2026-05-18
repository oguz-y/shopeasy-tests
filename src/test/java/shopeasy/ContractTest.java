package shopeasy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

/**
 * Task 3 – Design by Contract (Chapter 4)
 *
 * <p>This task has two parts:
 *
 * <h3>Part A – Add contracts to production code</h3>
 * Open {@link ShoppingCart} and {@link PriceCalculator} and add {@code assert}
 * statements for the pre-conditions and post-conditions described in their Javadoc.
 * Note: assertions are enabled via {@code -ea} in Maven Surefire (already configured
 * in {@code pom.xml}).
 *
 * <p>Contracts to implement:
 * <ul>
 *   <li><b>ShoppingCart.addItem</b>: pre — {@code product != null}, {@code quantity > 0};
 *       post — {@code itemCount()} increased or product quantity updated.</li>
 *   <li><b>ShoppingCart.applyDiscount</b>: pre — {@code 0 <= discountRate <= 100};
 *       post — result &lt;= {@code total()} when {@code discountRate > 0}.</li>
 *   <li><b>PriceCalculator.calculate</b>: pre — {@code basePrice >= 0},
 *       {@code 0 <= discountRate <= 100}, {@code 0 <= taxRate <= 100};
 *       post — result {@code >= 0}.</li>
 *   <li><b>ShoppingCart invariant</b>: {@code total() >= 0} after any operation.</li>
 * </ul>
 *
 * <h3>Part B – Write contract tests</h3>
 * Write tests below that:
 * <ol>
 *   <li>Verify contracts hold for valid inputs (positive tests).</li>
 *   <li>Verify contracts are violated ({@code AssertionError}) for invalid inputs (negative tests).</li>
 * </ol>
 *
 * <p>Use {@code assertThatThrownBy(...).isInstanceOf(AssertionError.class)} to test violations.
 */
class ContractTest {

    private ShoppingCart cart;
    private PriceCalculator calculator;
    private Product product;

    @BeforeEach
    void setUp() {
        cart       = new ShoppingCart();
        calculator = new PriceCalculator();
        product    = new Product("P001", "Widget", 10.0, 50);
    }

    // =======================================================================
    // ShoppingCart.addItem Contracts
    // =======================================================================

    @Test
    void addItem_validInput_shouldNotThrow() {
        // Pre-conditions met, should not throw
        assertThatCode(() -> cart.addItem(product, 3))
            .doesNotThrowAnyException();
    }

    @Test
    void addItem_nullProduct_shouldViolatePreCondition() {
        // Pre-condition: product != null
        assertThatThrownBy(() -> cart.addItem(null, 1))
            .isInstanceOf(AssertionError.class);
    }

    @Test
    void addItem_zeroQuantity_shouldViolatePreCondition() {
        // Pre-condition: quantity > 0
        assertThatThrownBy(() -> cart.addItem(product, 0))
            .isInstanceOf(AssertionError.class);
    }

    @Test
    void addItem_negativeQuantity_shouldViolatePreCondition() {
        // Pre-condition: quantity > 0
        assertThatThrownBy(() -> cart.addItem(product, -5))
            .isInstanceOf(AssertionError.class);
    }

    // =======================================================================
    // ShoppingCart.applyDiscount Contracts
    // =======================================================================

    @Test
    void applyDiscount_validInput_shouldNotThrow() {
        cart.addItem(product, 1);
        // Pre-condition met (0 <= rate <= 100), should not throw
        assertThatCode(() -> cart.applyDiscount(20.0))
            .doesNotThrowAnyException();
    }

    @Test
    void applyDiscount_negativeRate_shouldViolatePreCondition() {
        // Pre-condition: discountRate >= 0
        assertThatThrownBy(() -> cart.applyDiscount(-10.0))
            .isInstanceOf(AssertionError.class);
    }

    @Test
    void applyDiscount_over100Rate_shouldViolatePreCondition() {
        // Pre-condition: discountRate <= 100
        assertThatThrownBy(() -> cart.applyDiscount(150.0))
            .isInstanceOf(AssertionError.class);
    }

    // =======================================================================
    // PriceCalculator.calculate Contracts
    // =======================================================================

    @Test
    void calculate_validInputs_shouldNotThrow() {
        // Pre-conditions met, should not throw
        assertThatCode(() -> calculator.calculate(100.0, 10.0, 18.0))
            .doesNotThrowAnyException();
    }

    @Test
    void calculate_negativeBasePrice_shouldViolatePreCondition() {
        // Pre-condition: basePrice >= 0
        assertThatThrownBy(() -> calculator.calculate(-50.0, 10.0, 18.0))
            .isInstanceOf(AssertionError.class);
    }

    @Test
    void calculate_negativeDiscount_shouldViolatePreCondition() {
        // Pre-condition: discountRate >= 0
        assertThatThrownBy(() -> calculator.calculate(100.0, -5.0, 18.0))
            .isInstanceOf(AssertionError.class);
    }

    @Test
    void calculate_over100Discount_shouldViolatePreCondition() {
        // Pre-condition: discountRate <= 100
        assertThatThrownBy(() -> calculator.calculate(100.0, 105.0, 18.0))
            .isInstanceOf(AssertionError.class);
    }

    @Test
    void calculate_negativeTax_shouldViolatePreCondition() {
        // Pre-condition: taxRate >= 0
        assertThatThrownBy(() -> calculator.calculate(100.0, 10.0, -1.0))
            .isInstanceOf(AssertionError.class);
    }

    @Test
    void calculate_over100Tax_shouldViolatePreCondition() {
        // Pre-condition: taxRate <= 100
        assertThatThrownBy(() -> calculator.calculate(100.0, 10.0, 120.0))
            .isInstanceOf(AssertionError.class);
    }
}

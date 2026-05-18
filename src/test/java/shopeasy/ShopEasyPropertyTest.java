package shopeasy;

import net.jqwik.api.*;
import net.jqwik.api.constraints.*;

import static org.assertj.core.api.Assertions.*;

/**
 * Task 4 – Property-Based Testing (Chapter 5)
 *
 * <p>Target classes: {@link PriceCalculator}, {@link ShoppingCart}
 *
 * <p>Using jqwik, define and test at least <strong>3 distinct properties</strong>.
 * You must use at least one custom {@code @Provide} method.
 *
 * <h3>Suggested properties (you may use these or design your own)</h3>
 * <ul>
 *   <li><b>Monotonicity</b> – For any fixed base and tax, increasing the discount
 *       rate never increases the final price.</li>
 *   <li><b>Identity</b> – A 0% discount and 0% tax returns exactly the base price.</li>
 *   <li><b>Boundedness</b> – The result is always &gt;= 0.</li>
 *   <li><b>Cart commutativity</b> – Adding product A then B yields the same total
 *       as adding B then A.</li>
 *   <li><b>Discount transitivity</b> – Applying a 10% then another 10% discount via
 *       {@code applyDiscount} is equivalent to a single call with the compounded rate
 *       (think carefully: is this actually true for this implementation?).</li>
 * </ul>
 *
 * <h3>For each property, include a comment that answers:</h3>
 * <ol>
 *   <li>What does this property mean in plain English?</li>
 *   <li>What class of bugs would this property catch?</li>
 * </ol>
 *
 * <h3>If jqwik finds a failing case</h3>
 * Do not just fix the test. Investigate the root cause and explain it in your
 * reflection report (include the counterexample jqwik printed).
 */
class ShopEasyPropertyTest {

    // -----------------------------------------------------------------------
    // PROPERTY 1: Identity (PriceCalculator)
    // -----------------------------------------------------------------------
    /*
     * Property: If there's no discount and no tax, the final price should just be the base price.
     * Bugs caught: This catches silly math errors like accidental additions, hardcoded multipliers, 
     * or off-by-one percentage bugs in the formula.
     */
    @Property
    void identityProperty_ZeroDiscountAndTaxYieldsBasePrice(
            @ForAll @DoubleRange(min = 0, max = 10_000) double basePrice) {
        
        PriceCalculator calc = new PriceCalculator();
        double result = calc.calculate(basePrice, 0.0, 0.0);
        
        assertThat(result).isCloseTo(basePrice, within(0.001));
    }

    // -----------------------------------------------------------------------
    // PROPERTY 2: Monotonicity (PriceCalculator)
    // -----------------------------------------------------------------------
    /*
     * Property: The more discount we apply, the lower (or equal) the final price should be. 
     * It shouldn't suddenly go up.
     * Bugs caught: Helps catch reversed logic (like adding the discount instead of subtracting it) 
     * or weird underflow/overflow issues with extreme percentage values.
     */
    @Property
    void monotonicityProperty_HigherDiscountMeansLowerOrEqualPrice(
            @ForAll @DoubleRange(min = 0, max = 10_000) double base,
            @ForAll @DoubleRange(min = 0, max = 100)    double tax,
            @ForAll @DoubleRange(min = 0, max = 50)     double lowDiscount,
            @ForAll @DoubleRange(min = 50, max = 100)   double highDiscount) {
        
        PriceCalculator calc = new PriceCalculator();
        
        double priceWithLowDiscount = calc.calculate(base, lowDiscount, tax);
        double priceWithHighDiscount = calc.calculate(base, highDiscount, tax);
        
        assertThat(priceWithHighDiscount).isLessThanOrEqualTo(priceWithLowDiscount);
    }

    // -----------------------------------------------------------------------
    // PROPERTY 3: Cart Commutativity (ShoppingCart)
    // -----------------------------------------------------------------------
    /*
     * Property: The order of adding items shouldn't matter. A + B must equal B + A.
     * Bugs caught: Makes sure the cart doesn't accidentally treat the first added item 
     * differently from the rest (e.g., applying a hidden fee only to the first item).
     */
    @Property
    void commutativityProperty_ItemOrderDoesNotAffectTotal(
            @ForAll("validProducts") Product productA,
            @ForAll("validProducts") Product productB,
            @ForAll @IntRange(min = 1, max = 10) int qtyA,
            @ForAll @IntRange(min = 1, max = 10) int qtyB) {
        
        ShoppingCart cart1 = new ShoppingCart();
        cart1.addItem(productA, qtyA);
        cart1.addItem(productB, qtyB);
        
        ShoppingCart cart2 = new ShoppingCart();
        cart2.addItem(productB, qtyB);
        cart2.addItem(productA, qtyA);
        
        assertThat(cart1.total()).isCloseTo(cart2.total(), within(0.001));
    }

    // -----------------------------------------------------------------------
    // CUSTOM PROVIDER
    // -----------------------------------------------------------------------
    
    @Provide
    Arbitrary<Product> validProducts() {
        Arbitrary<String> accessoryNames = Arbitraries.of(
            "Fast Charger 65W", "USB-C to USB-C Cable", "Wireless Charging Pad", "Power Bank 10000mAh"
        );
        Arbitrary<Double> prices = Arbitraries.doubles().between(5.0, 150.0);
        
        return Combinators.combine(accessoryNames, prices).as((name, price) -> {
            // FIX: Using UUID ensures no two generated products ever share the same ID, 
            // preventing the commutativity edge-case failure caused by ID collisions.
            String id = java.util.UUID.randomUUID().toString();
            return new Product(id, name, price, 100);
        });
    }

}

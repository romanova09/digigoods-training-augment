package com.example.digigoods.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.digigoods.exception.InvalidDiscountException;
import com.example.digigoods.model.Discount;
import com.example.digigoods.model.DiscountType;
import com.example.digigoods.repository.DiscountRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DiscountServiceTest {

  @Mock
  private DiscountRepository discountRepository;

  @InjectMocks
  private DiscountService discountService;

  private Discount validDiscount;
  private Discount expiredDiscount;
  private Discount notYetValidDiscount;
  private Discount noUsesLeftDiscount;

  @BeforeEach
  void setUp() {
    final LocalDate today = LocalDate.now();

    // Valid discount
    validDiscount = new Discount();
    validDiscount.setId(1L);
    validDiscount.setCode("VALID20");
    validDiscount.setPercentage(new BigDecimal("20.00"));
    validDiscount.setType(DiscountType.GENERAL);
    validDiscount.setValidFrom(today.minusDays(1));
    validDiscount.setValidUntil(today.plusDays(30));
    validDiscount.setRemainingUses(5);
    validDiscount.setApplicableProducts(new HashSet<>());

    // Expired discount
    expiredDiscount = new Discount();
    expiredDiscount.setId(2L);
    expiredDiscount.setCode("EXPIRED10");
    expiredDiscount.setPercentage(new BigDecimal("10.00"));
    expiredDiscount.setType(DiscountType.GENERAL);
    expiredDiscount.setValidFrom(today.minusDays(10));
    expiredDiscount.setValidUntil(today.minusDays(1));
    expiredDiscount.setRemainingUses(3);
    expiredDiscount.setApplicableProducts(new HashSet<>());

    // Not yet valid discount
    notYetValidDiscount = new Discount();
    notYetValidDiscount.setId(3L);
    notYetValidDiscount.setCode("FUTURE15");
    notYetValidDiscount.setPercentage(new BigDecimal("15.00"));
    notYetValidDiscount.setType(DiscountType.PRODUCT_SPECIFIC);
    notYetValidDiscount.setValidFrom(today.plusDays(1));
    notYetValidDiscount.setValidUntil(today.plusDays(30));
    notYetValidDiscount.setRemainingUses(2);
    notYetValidDiscount.setApplicableProducts(new HashSet<>());

    // No uses left discount
    noUsesLeftDiscount = new Discount();
    noUsesLeftDiscount.setId(4L);
    noUsesLeftDiscount.setCode("NOUSES25");
    noUsesLeftDiscount.setPercentage(new BigDecimal("25.00"));
    noUsesLeftDiscount.setType(DiscountType.GENERAL);
    noUsesLeftDiscount.setValidFrom(today.minusDays(5));
    noUsesLeftDiscount.setValidUntil(today.plusDays(15));
    noUsesLeftDiscount.setRemainingUses(0);
    noUsesLeftDiscount.setApplicableProducts(new HashSet<>());
  }

  @Nested
  @DisplayName("getAllDiscounts Tests")
  class GetAllDiscountsTest {

    @Test
    @DisplayName("Given discounts exist, when getting all discounts, then return all discounts")
    void givenDiscountsExist_whenGettingAllDiscounts_thenReturnAllDiscounts() {
      // Arrange
      List<Discount> expectedDiscounts = List.of(validDiscount, expiredDiscount);
      when(discountRepository.findAll()).thenReturn(expectedDiscounts);

      // Act
      List<Discount> actualDiscounts = discountService.getAllDiscounts();

      // Assert
      assertEquals(expectedDiscounts, actualDiscounts);
      verify(discountRepository).findAll();
    }

    @Test
    @DisplayName("Given no discounts exist, when getting all discounts, then return empty list")
    void givenNoDiscountsExist_whenGettingAllDiscounts_thenReturnEmptyList() {
      // Arrange
      when(discountRepository.findAll()).thenReturn(new ArrayList<>());

      // Act
      List<Discount> actualDiscounts = discountService.getAllDiscounts();

      // Assert
      assertTrue(actualDiscounts.isEmpty());
      verify(discountRepository).findAll();
    }
  }

  @Nested
  @DisplayName("validateAndGetDiscounts Tests")
  class ValidateAndGetDiscountsTest {

    @Test
    @DisplayName("Given null discount codes, when validating, then return empty list")
    void givenNullDiscountCodes_whenValidating_thenReturnEmptyList() {
      // Arrange
      List<String> discountCodes = null;

      // Act
      List<Discount> result = discountService.validateAndGetDiscounts(discountCodes);

      // Assert
      assertTrue(result.isEmpty());
      verify(discountRepository, never()).findAllByCodeIn(anyList());
    }

    @Test
    @DisplayName("Given empty discount codes, when validating, then return empty list")
    void givenEmptyDiscountCodes_whenValidating_thenReturnEmptyList() {
      // Arrange
      List<String> discountCodes = new ArrayList<>();

      // Act
      List<Discount> result = discountService.validateAndGetDiscounts(discountCodes);

      // Assert
      assertTrue(result.isEmpty());
      verify(discountRepository, never()).findAllByCodeIn(anyList());
    }

    @Test
    @DisplayName("Given valid discount codes, when validating, then return valid discounts")
    void givenValidDiscountCodes_whenValidating_thenReturnValidDiscounts() {
      // Arrange
      List<String> discountCodes = List.of("VALID20");
      List<Discount> foundDiscounts = List.of(validDiscount);
      when(discountRepository.findAllByCodeIn(discountCodes)).thenReturn(foundDiscounts);

      // Act
      List<Discount> result = discountService.validateAndGetDiscounts(discountCodes);

      // Assert
      assertEquals(foundDiscounts, result);
      verify(discountRepository).findAllByCodeIn(discountCodes);
    }

    @Test
    @DisplayName("Given missing discount code, when validating, "
        + "then throw InvalidDiscountException")
    void givenMissingDiscountCode_whenValidating_thenThrowInvalidDiscountException() {
      // Arrange
      List<String> discountCodes = List.of("VALID20", "MISSING30");
      List<Discount> foundDiscounts = List.of(validDiscount); // Only one found
      when(discountRepository.findAllByCodeIn(discountCodes)).thenReturn(foundDiscounts);

      // Act & Assert
      InvalidDiscountException exception = assertThrows(InvalidDiscountException.class,
          () -> discountService.validateAndGetDiscounts(discountCodes));
      
      assertTrue(exception.getMessage().contains("MISSING30"));
      assertTrue(exception.getMessage().contains("discount code not found"));
      verify(discountRepository).findAllByCodeIn(discountCodes);
    }

    @Test
    @DisplayName("Given expired discount code, when validating, "
        + "then throw InvalidDiscountException")
    void givenExpiredDiscountCode_whenValidating_thenThrowInvalidDiscountException() {
      // Arrange
      List<String> discountCodes = List.of("EXPIRED10");
      List<Discount> foundDiscounts = List.of(expiredDiscount);
      when(discountRepository.findAllByCodeIn(discountCodes)).thenReturn(foundDiscounts);

      // Act & Assert
      InvalidDiscountException exception = assertThrows(InvalidDiscountException.class,
          () -> discountService.validateAndGetDiscounts(discountCodes));
      
      assertTrue(exception.getMessage().contains("EXPIRED10"));
      assertTrue(exception.getMessage().contains("discount has expired"));
      verify(discountRepository).findAllByCodeIn(discountCodes);
    }

    @Test
    @DisplayName("Given not yet valid discount code, when validating, "
        + "then throw InvalidDiscountException")
    void givenNotYetValidDiscountCode_whenValidating_thenThrowInvalidDiscountException() {
      // Arrange
      List<String> discountCodes = List.of("FUTURE15");
      List<Discount> foundDiscounts = List.of(notYetValidDiscount);
      when(discountRepository.findAllByCodeIn(discountCodes)).thenReturn(foundDiscounts);

      // Act & Assert
      InvalidDiscountException exception = assertThrows(InvalidDiscountException.class,
          () -> discountService.validateAndGetDiscounts(discountCodes));
      
      assertTrue(exception.getMessage().contains("FUTURE15"));
      assertTrue(exception.getMessage().contains("discount is not yet valid"));
      verify(discountRepository).findAllByCodeIn(discountCodes);
    }

    @Test
    @DisplayName("Given discount with no remaining uses, when validating, "
        + "then throw InvalidDiscountException")
    void givenDiscountWithNoRemainingUses_whenValidating_thenThrowInvalidDiscountException() {
      // Arrange
      List<String> discountCodes = List.of("NOUSES25");
      List<Discount> foundDiscounts = List.of(noUsesLeftDiscount);
      when(discountRepository.findAllByCodeIn(discountCodes)).thenReturn(foundDiscounts);

      // Act & Assert
      InvalidDiscountException exception = assertThrows(InvalidDiscountException.class,
          () -> discountService.validateAndGetDiscounts(discountCodes));
      
      assertTrue(exception.getMessage().contains("NOUSES25"));
      assertTrue(exception.getMessage().contains("discount has no remaining uses"));
      verify(discountRepository).findAllByCodeIn(discountCodes);
    }

    @Test
    @DisplayName("Given multiple valid discount codes, when validating, "
        + "then return all valid discounts")
    void givenMultipleValidDiscountCodes_whenValidating_thenReturnAllValidDiscounts() {
      // Arrange
      Discount anotherValidDiscount = new Discount();
      anotherValidDiscount.setId(5L);
      anotherValidDiscount.setCode("ANOTHER30");
      anotherValidDiscount.setPercentage(new BigDecimal("30.00"));
      anotherValidDiscount.setType(DiscountType.PRODUCT_SPECIFIC);
      anotherValidDiscount.setValidFrom(LocalDate.now().minusDays(2));
      anotherValidDiscount.setValidUntil(LocalDate.now().plusDays(20));
      anotherValidDiscount.setRemainingUses(3);
      anotherValidDiscount.setApplicableProducts(new HashSet<>());

      List<String> discountCodes = List.of("VALID20", "ANOTHER30");
      List<Discount> foundDiscounts = List.of(validDiscount, anotherValidDiscount);
      when(discountRepository.findAllByCodeIn(discountCodes)).thenReturn(foundDiscounts);

      // Act
      List<Discount> result = discountService.validateAndGetDiscounts(discountCodes);

      // Assert
      assertEquals(foundDiscounts, result);
      assertEquals(2, result.size());
      verify(discountRepository).findAllByCodeIn(discountCodes);
    }
  }

  @Nested
  @DisplayName("updateDiscountUsage Tests")
  class UpdateDiscountUsageTest {

    @Test
    @DisplayName("Given discounts with remaining uses, when updating usage, "
        + "then decrement remaining uses and save")
    void givenDiscountsWithRemainingUses_whenUpdatingUsage_thenDecrementRemainingUsesAndSave() {
      // Arrange
      Discount discount1 = new Discount();
      discount1.setId(1L);
      discount1.setCode("DISCOUNT1");
      discount1.setRemainingUses(5);

      Discount discount2 = new Discount();
      discount2.setId(2L);
      discount2.setCode("DISCOUNT2");
      discount2.setRemainingUses(3);

      List<Discount> discounts = List.of(discount1, discount2);

      // Act
      discountService.updateDiscountUsage(discounts);

      // Assert
      assertEquals(4, discount1.getRemainingUses());
      assertEquals(2, discount2.getRemainingUses());
      verify(discountRepository, times(2)).save(any(Discount.class));
      verify(discountRepository).save(discount1);
      verify(discountRepository).save(discount2);
    }

    @Test
    @DisplayName("Given empty discount list, when updating usage, then no repository calls made")
    void givenEmptyDiscountList_whenUpdatingUsage_thenNoRepositoryCallsMade() {
      // Arrange
      List<Discount> discounts = new ArrayList<>();

      // Act
      discountService.updateDiscountUsage(discounts);

      // Assert
      verify(discountRepository, never()).save(any(Discount.class));
    }

    @Test
    @DisplayName("Given discount with one remaining use, when updating usage, "
        + "then set remaining uses to zero")
    void givenDiscountWithOneRemainingUse_whenUpdatingUsage_thenSetRemainingUsesToZero() {
      // Arrange
      Discount discount = new Discount();
      discount.setId(1L);
      discount.setCode("LASTUSE");
      discount.setRemainingUses(1);
      List<Discount> discounts = List.of(discount);

      // Act
      discountService.updateDiscountUsage(discounts);

      // Assert
      assertEquals(0, discount.getRemainingUses());
      verify(discountRepository).save(discount);
    }

    @Test
    @DisplayName("Given discount with zero remaining uses, when updating usage, "
        + "then set remaining uses to negative")
    void givenDiscountWithZeroRemainingUses_whenUpdatingUsage_thenSetRemainingUsesToNegative() {
      // Arrange
      Discount discount = new Discount();
      discount.setId(1L);
      discount.setCode("ZEROUSES");
      discount.setRemainingUses(0);
      List<Discount> discounts = List.of(discount);

      // Act
      discountService.updateDiscountUsage(discounts);

      // Assert
      assertEquals(-1, discount.getRemainingUses());
      verify(discountRepository).save(discount);
    }

    @Test
    @DisplayName("Given single discount, when updating usage, then decrement and save once")
    void givenSingleDiscount_whenUpdatingUsage_thenDecrementAndSaveOnce() {
      // Arrange
      Discount discount = new Discount();
      discount.setId(1L);
      discount.setCode("SINGLE");
      discount.setRemainingUses(10);
      List<Discount> discounts = List.of(discount);

      // Act
      discountService.updateDiscountUsage(discounts);

      // Assert
      assertEquals(9, discount.getRemainingUses());
      verify(discountRepository, times(1)).save(discount);
    }
  }

  @Nested
  @DisplayName("Edge Cases and Boundary Conditions")
  class EdgeCasesTest {

    @Test
    @DisplayName("Given discount valid exactly today, when validating, then should be valid")
    void givenDiscountValidExactlyToday_whenValidating_thenShouldBeValid() {
      // Arrange
      LocalDate today = LocalDate.now();
      Discount todayValidDiscount = new Discount();
      todayValidDiscount.setId(1L);
      todayValidDiscount.setCode("TODAY");
      todayValidDiscount.setPercentage(new BigDecimal("10.00"));
      todayValidDiscount.setType(DiscountType.GENERAL);
      todayValidDiscount.setValidFrom(today);
      todayValidDiscount.setValidUntil(today);
      todayValidDiscount.setRemainingUses(1);
      todayValidDiscount.setApplicableProducts(new HashSet<>());

      List<String> discountCodes = List.of("TODAY");
      List<Discount> foundDiscounts = List.of(todayValidDiscount);
      when(discountRepository.findAllByCodeIn(discountCodes)).thenReturn(foundDiscounts);

      // Act
      List<Discount> result = discountService.validateAndGetDiscounts(discountCodes);

      // Assert
      assertEquals(1, result.size());
      assertEquals(todayValidDiscount, result.get(0));
    }

    @Test
    @DisplayName("Given discount with maximum percentage, when validating, "
        + "then should be valid")
    void givenDiscountWithMaximumPercentage_whenValidating_thenShouldBeValid() {
      // Arrange
      Discount maxPercentageDiscount = new Discount();
      maxPercentageDiscount.setId(1L);
      maxPercentageDiscount.setCode("MAX100");
      maxPercentageDiscount.setPercentage(new BigDecimal("100.00"));
      maxPercentageDiscount.setType(DiscountType.GENERAL);
      maxPercentageDiscount.setValidFrom(LocalDate.now().minusDays(1));
      maxPercentageDiscount.setValidUntil(LocalDate.now().plusDays(1));
      maxPercentageDiscount.setRemainingUses(1);
      maxPercentageDiscount.setApplicableProducts(new HashSet<>());

      List<String> discountCodes = List.of("MAX100");
      List<Discount> foundDiscounts = List.of(maxPercentageDiscount);
      when(discountRepository.findAllByCodeIn(discountCodes)).thenReturn(foundDiscounts);

      // Act
      List<Discount> result = discountService.validateAndGetDiscounts(discountCodes);

      // Assert
      assertEquals(1, result.size());
      assertEquals(maxPercentageDiscount, result.get(0));
    }

    @Test
    @DisplayName("Given discount with minimum percentage, when validating, "
        + "then should be valid")
    void givenDiscountWithMinimumPercentage_whenValidating_thenShouldBeValid() {
      // Arrange
      Discount minPercentageDiscount = new Discount();
      minPercentageDiscount.setId(1L);
      minPercentageDiscount.setCode("MIN001");
      minPercentageDiscount.setPercentage(new BigDecimal("0.01"));
      minPercentageDiscount.setType(DiscountType.PRODUCT_SPECIFIC);
      minPercentageDiscount.setValidFrom(LocalDate.now().minusDays(1));
      minPercentageDiscount.setValidUntil(LocalDate.now().plusDays(1));
      minPercentageDiscount.setRemainingUses(1);
      minPercentageDiscount.setApplicableProducts(new HashSet<>());

      List<String> discountCodes = List.of("MIN001");
      List<Discount> foundDiscounts = List.of(minPercentageDiscount);
      when(discountRepository.findAllByCodeIn(discountCodes)).thenReturn(foundDiscounts);

      // Act
      List<Discount> result = discountService.validateAndGetDiscounts(discountCodes);

      // Assert
      assertEquals(1, result.size());
      assertEquals(minPercentageDiscount, result.get(0));
    }

    @Test
    @DisplayName("Given discount with very high remaining uses, when updating usage, "
        + "then decrement correctly")
    void givenDiscountWithVeryHighRemainingUses_whenUpdatingUsage_thenDecrementCorrectly() {
      // Arrange
      Discount highUsesDiscount = new Discount();
      highUsesDiscount.setId(1L);
      highUsesDiscount.setCode("HIGHUSES");
      highUsesDiscount.setRemainingUses(Integer.MAX_VALUE);
      List<Discount> discounts = List.of(highUsesDiscount);

      // Act
      discountService.updateDiscountUsage(discounts);

      // Assert
      assertEquals(Integer.MAX_VALUE - 1, highUsesDiscount.getRemainingUses());
      verify(discountRepository).save(highUsesDiscount);
    }

    @Test
    @DisplayName("Given discount codes with mixed case, when validating missing codes, "
        + "then find correct missing code")
    void givenDiscountCodesWithMixedCase_whenValidatingMissingCodes_thenFindCorrectMissingCode() {
      // Arrange
      List<String> discountCodes = List.of("VALID20", "missing", "ANOTHER");
      List<Discount> foundDiscounts = List.of(validDiscount); // Only VALID20 found
      when(discountRepository.findAllByCodeIn(discountCodes)).thenReturn(foundDiscounts);

      // Act & Assert
      InvalidDiscountException exception = assertThrows(InvalidDiscountException.class,
          () -> discountService.validateAndGetDiscounts(discountCodes));

      // Should find one of the missing codes (either "missing" or "ANOTHER")
      assertTrue(exception.getMessage().contains("missing")
                 || exception.getMessage().contains("ANOTHER"));
      assertTrue(exception.getMessage().contains("discount code not found"));
    }

    @Test
    @DisplayName("Given discount with negative remaining uses, when updating usage, "
        + "then decrement further")
    void givenDiscountWithNegativeRemainingUses_whenUpdatingUsage_thenDecrementFurther() {
      // Arrange
      Discount negativeUsesDiscount = new Discount();
      negativeUsesDiscount.setId(1L);
      negativeUsesDiscount.setCode("NEGATIVE");
      negativeUsesDiscount.setRemainingUses(-5);
      List<Discount> discounts = List.of(negativeUsesDiscount);

      // Act
      discountService.updateDiscountUsage(discounts);

      // Assert
      assertEquals(-6, negativeUsesDiscount.getRemainingUses());
      verify(discountRepository).save(negativeUsesDiscount);
    }
  }
}

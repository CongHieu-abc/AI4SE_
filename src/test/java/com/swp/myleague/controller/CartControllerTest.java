package com.swp.myleague.controller;

import com.swp.myleague.model.entities.saleproduct.CartItem;
import com.swp.myleague.model.entities.saleproduct.Product;
import com.swp.myleague.model.service.saleproductservice.ProductService;

import org.junit.jupiter.api.*;
import org.mockito.*;
import org.springframework.ui.Model;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.util.*;
import java.util.UUID; // ✅ thêm để dùng UUID

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Comprehensive JUnit 5 tests for CartController
 * Designed to run smoothly in VS Code (Java Test Runner)
 */
public class CartControllerTest {

    @InjectMocks
    private CartController cartController;

    @Mock
    private ProductService productService;

    @Mock
    private Model model;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpSession session;

    private HashMap<String, CartItem> cart;
    private Product sampleProduct;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        cart = new HashMap<>();

        sampleProduct = new Product();
        sampleProduct.setProductId(UUID.fromString("123e4567-e89b-12d3-a456-426614174000"));
        sampleProduct.setProductName("Test Product");

        when(session.getAttribute("cart")).thenReturn(cart);

        // 🔹 getById(String) chỉ nhận String, không phải UUID
        when(productService.getById("P001")).thenReturn(sampleProduct);
    }

    @AfterEach
    void tearDown() {
        cart.clear();
        clearInvocations(productService, session, model);
    }

    // ------------------- TC001 -------------------
    @Test
    void addProductToEmptyCart_createsNewCart() {
        when(session.getAttribute("cart")).thenReturn(null);

        String result = cartController.addProductToCart(model, request,
                "P001", "2", "M", null, session);

        verify(session, times(1)).setAttribute(eq("cart"), any());
        assertEquals("redirect:product", result);
    }

    // ------------------- TC002 -------------------
    @Test
    void addExistingProduct_incrementsAmount() {
        CartItem existing = new CartItem();
        existing.setProduct(sampleProduct);
        existing.setProductAmount(2);
        cart.put("P001", existing);

        cartController.addProductToCart(model, request, "P001", "1", null, null, session);

        assertEquals(3, cart.get("P001").getProductAmount());
    }

    // ------------------- TC003 -------------------
    @Test
    void addNewProductWhenCartHasOtherProduct() {
        Product product2 = new Product();
        product2.setProductId(UUID.fromString("223e4567-e89b-12d3-a456-426614174111"));

        when(productService.getById("P002")).thenReturn(product2);

        CartItem item = new CartItem();
        item.setProduct(sampleProduct);
        item.setProductAmount(1);
        cart.put("P001", item);

        cartController.addProductToCart(model, request, "P002", "1", null, null, session);

        assertTrue(cart.containsKey("P002"));
    }

    // ------------------- TC004 -------------------
    @Test
    void addProduct_missingAmount_defaultsToOne() {
        cartController.addProductToCart(model, request, "P001", null, null, null, session);
        assertEquals(1, cart.get("P001").getProductAmount());
    }

    // ------------------- TC005 -------------------
    @Test
    void addProduct_negativeAmount_treatedAsOne() {
        cartController.addProductToCart(model, request, "P001", "-5", null, null, session);
        assertEquals(1, cart.get("P001").getProductAmount());
    }

    // ------------------- TC006 -------------------
    @Test
    void decrease_nonexistentProduct_noError() {
        assertDoesNotThrow(() -> cartController.decreaseAmountProduct("X01", model, request, session));
    }

    // ------------------- TC007 -------------------
    @Test
    void increase_whenNoCart_createsCartAndAddsProduct() {
        when(session.getAttribute("cart")).thenReturn(null);
        when(productService.getById("P001")).thenReturn(sampleProduct);

        assertDoesNotThrow(() ->
                cartController.increaseAmountProduct("P001", model, request, session));
    }

    // ------------------- TC008 -------------------
    @Test
    void increase_existingProduct_incrementsQuantity() {
        CartItem ct = new CartItem();
        ct.setProduct(sampleProduct);
        ct.setProductAmount(1);
        cart.put("P001", ct);

        cartController.increaseAmountProduct("P001", model, request, session);

        assertEquals(2, cart.get("P001").getProductAmount());
    }

    // ------------------- TC009 -------------------
    @Test
    void decrease_productWithAmountOne_removesFromCart() {
        CartItem ct = new CartItem();
        ct.setProduct(sampleProduct);
        ct.setProductAmount(1);
        cart.put("P001", ct);

        cartController.decreaseAmountProduct("P001", model, request, session);

        assertFalse(cart.containsKey("P001"));
    }

    // ------------------- TC010 -------------------
    @Test
    void addProduct_invalidAmountString_defaultsToOne() {
        cartController.addProductToCart(model, request, "P001", "abc", null, null, session);
        assertEquals(1, cart.get("P001").getProductAmount());
    }

    // ------------------- TC011 -------------------
    @Test
    void getCart_emptySession_returnsCheckoutView() {
        when(session.getAttribute("cart")).thenReturn(null);

        String view = cartController.getCart(model, request, session);

        assertEquals("Checkout", view);
        verify(model, atLeastOnce()).addAttribute(eq("cartProducts"), any());
    }

    // ------------------- TC012 -------------------
    @Test
    void addProduct_withSizeAndUrl_redirectsCorrectly() {
        String view = cartController.addProductToCart(model, request,
                "P001", "2", "L", "/products", session);

        assertEquals("redirect:product", view);
        assertEquals(2, cart.get("P001").getProductAmount());
    }

    // ------------------- TC013 -------------------
    @Test
    void addProduct_zeroAmount_treatedAsOne() {
        cartController.addProductToCart(model, request, "P001", "0", null, null, session);
        assertEquals(1, cart.get("P001").getProductAmount());
    }

    // ------------------- TC014 -------------------
    @Test
    void decrease_productAmountGreaterThanOne_decrements() {
        CartItem ct = new CartItem();
        ct.setProduct(sampleProduct);
        ct.setProductAmount(3);
        cart.put("P001", ct);

        cartController.decreaseAmountProduct("P001", model, request, session);

        assertEquals(2, cart.get("P001").getProductAmount());
    }

    // ------------------- TC015 -------------------
    @Test
    void increase_productWithNullAmount_setsToOne() {
        CartItem ct = new CartItem();
        ct.setProduct(sampleProduct);
        ct.setProductAmount(null);
        cart.put("P001", ct);

        cartController.increaseAmountProduct("P001", model, request, session);

        assertEquals(1, cart.get("P001").getProductAmount());
    }

    // ------------------- TC016 -------------------
    @Test
    void addProduct_productServiceReturnsNull_storesNullProduct() {
        when(productService.getById("P999")).thenReturn(null);

        cartController.addProductToCart(model, request, "P999", "1", null, null, session);

        assertTrue(cart.containsKey("P999"));
        assertNull(cart.get("P999").getProduct());
    }

    // ------------------- TC017 -------------------
    @Test
    void increase_productServiceReturnsNull_createsItemWithNullProduct() {
        when(productService.getById("P999")).thenReturn(null);

        cartController.increaseAmountProduct("P999", model, request, session);

        assertTrue(cart.containsKey("P999"));
        assertNull(cart.get("P999").getProduct());
    }
}

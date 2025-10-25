package com.swp.myleague.controller;

import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.swp.myleague.model.entities.saleproduct.CartItem;
import com.swp.myleague.model.service.saleproductservice.ProductService;
import org.springframework.web.bind.annotation.GetMapping;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequestMapping(value = { "/cart" })
public class CartController {

    @Autowired
    private ProductService productService;

    @GetMapping(value = { "/", "" })
    public String getCart(Model model, HttpServletRequest request, HttpSession session) {
        Map<String, CartItem> cart = (Map<String, CartItem>) session.getAttribute("cart");
        if (cart == null) {
            cart = new HashMap<>();
        }

        // ✅ Dùng local variable thay vì nối chuỗi toàn cục (tránh tràn bộ nhớ)
        StringBuilder listProductIds = new StringBuilder();
        cart.values().forEach(item -> {
            listProductIds.append(":").append(item.getProduct().getProductId());
        });

        model.addAttribute("listProductIds", listProductIds.toString());
        model.addAttribute("cartProducts", cart);
        return "Checkout";
    }

    @GetMapping(value = { "/dp" })
    public String decreaseAmountProduct(
            @RequestParam(name = "productId") String productId,
            Model model, HttpServletRequest request, HttpSession session) {

        Map<String, CartItem> cart = (Map<String, CartItem>) session.getAttribute("cart");
        if (cart == null) {
            cart = new HashMap<>();
        }

        CartItem ct = cart.get(productId);
        if (ct != null) {
            int amount = ct.getProductAmount();
            if (amount > 1) {
                ct.setProductAmount(amount - 1);
                cart.put(productId, ct);
            } else {
                cart.remove(productId);
            }
        }

        session.setAttribute("cart", cart);
        return "redirect:/cart";
    }

    @GetMapping(value = { "/ip" })
    public String increaseAmountProduct(
            @RequestParam(name = "productId") String productId,
            Model model, HttpServletRequest request, HttpSession session) {

        Map<String, CartItem> cart = (Map<String, CartItem>) session.getAttribute("cart");
        if (cart == null) {
            cart = new HashMap<>();
        }

        CartItem ct = cart.get(productId);
        if (ct == null) {
            ct = new CartItem();
            ct.setProduct(productService.getById(productId));
            ct.setProductAmount(1);
        } else {
            int current = (ct.getProductAmount() == null || ct.getProductAmount() < 0)
                    ? 0 : ct.getProductAmount();
            ct.setProductAmount(current + 1);
        }

        cart.put(productId, ct);
        session.setAttribute("cart", cart);
        return "redirect:/cart";
    }

    @PostMapping(value = { "", "/" })
    public String addProductToCart(
            Model model, HttpServletRequest request,
            @RequestParam("productId") String productId,
            @RequestParam(name = "productAmount", required = false) String productAmount,
            @RequestParam(name = "size", required = false) String size,
            @RequestParam(name = "url", required = false) String url,
            HttpSession session) {

        Map<String, CartItem> cart = (Map<String, CartItem>) session.getAttribute("cart");
        if (cart == null) {
            cart = new HashMap<>();
        }

        int amountToAdd = 1;
        try {
            if (productAmount != null && !productAmount.trim().isEmpty()) {
                amountToAdd = Integer.parseInt(productAmount);
            }
        } catch (NumberFormatException e) {
            amountToAdd = 1;
        }
        if (amountToAdd <= 0) amountToAdd = 1;

        CartItem ct = cart.get(productId);
        if (ct == null) {
            ct = new CartItem();
            ct.setProduct(productService.getById(productId));
            ct.setProductAmount(amountToAdd);
        } else {
            int current = (ct.getProductAmount() == null) ? 0 : ct.getProductAmount();
            ct.setProductAmount(current + amountToAdd);
        }

        cart.put(productId, ct);
        session.setAttribute("cart", cart);
        return "redirect:product";
    }
}

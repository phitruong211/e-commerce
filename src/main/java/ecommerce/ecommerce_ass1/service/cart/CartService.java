package ecommerce.ecommerce_ass1.service.cart;

import ecommerce.ecommerce_ass1.model.dto.shopping_cart.CartDTO;
import ecommerce.ecommerce_ass1.model.dto.shopping_cart.CartItemDTO;
import ecommerce.ecommerce_ass1.model.dto.shopping_cart.UpdateCartItemRequest;
import jakarta.servlet.http.HttpSession;

import java.util.UUID;

public interface CartService {

    CartDTO getMyCart(HttpSession session);
    CartDTO addToCart(HttpSession session, CartItemDTO cartItem);
    CartDTO updateItem(HttpSession session, UpdateCartItemRequest updateCartItemRequest);
    CartDTO deleteItem(HttpSession session, UUID productId);
    CartDTO clearCart(HttpSession session);
    CartDTO checkoutCart(HttpSession session);
}

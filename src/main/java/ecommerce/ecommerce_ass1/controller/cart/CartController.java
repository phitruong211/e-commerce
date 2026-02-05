package ecommerce.ecommerce_ass1.controller.cart;

import ecommerce.ecommerce_ass1.common.exception.ErrorCode;
import ecommerce.ecommerce_ass1.common.response.ApiResponse;
import ecommerce.ecommerce_ass1.model.dto.product.ProductResponseDto;
import ecommerce.ecommerce_ass1.model.dto.shopping_cart.CartDTO;
import ecommerce.ecommerce_ass1.model.dto.shopping_cart.CartItemDTO;
import ecommerce.ecommerce_ass1.model.dto.shopping_cart.UpdateCartItemRequest;
import ecommerce.ecommerce_ass1.service.cart.CartService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    @GetMapping("/myCart")
    public ResponseEntity<ApiResponse<CartDTO>> getMyCart(HttpSession session, HttpServletRequest request){
        return ResponseEntity.ok(
                ApiResponse.<CartDTO>builder()
                        .code(ErrorCode.SUCCESS.getCode())
                        .message("Get cart successfully!")
                        .result(cartService.getMyCart(session))
                        .path(request.getRequestURI()) // đường dẫn API đã được gọi
                        .timestamp(Instant.now())
                        .build()
        );

    }

    @PostMapping("/addToCart")
    public ResponseEntity<ApiResponse<CartDTO>> addToCart(HttpSession session, HttpServletRequest request, @Valid @RequestBody CartItemDTO carItem){
        return ResponseEntity.ok(
                ApiResponse.<CartDTO>builder()
                        .code(ErrorCode.SUCCESS.getCode())
                        .message("Add item to cart successfully!")
                        .result(cartService.addToCart(session, carItem))
                        .path(request.getRequestURI()) // đường dẫn API đã được gọi
                        .timestamp(Instant.now())
                        .build()
        );

    }
    @PutMapping("/updateItem")
    public ResponseEntity<ApiResponse<CartDTO>> updateItem(HttpSession session, HttpServletRequest request, @Valid @RequestBody UpdateCartItemRequest updateCartItemRequest){
        return ResponseEntity.ok(
                ApiResponse.<CartDTO>builder()
                        .code(ErrorCode.SUCCESS.getCode())
                        .message("Update item to cart successfully!")
                        .result(cartService.updateItem(session, updateCartItemRequest))
                        .path(request.getRequestURI()) // đường dẫn API đã được gọi
                        .timestamp(Instant.now())
                        .build()
        );

    }
    @DeleteMapping("/deleteItem/{productId}")
    public ResponseEntity<ApiResponse<CartDTO>> deleteItem(HttpSession session, HttpServletRequest request,@PathVariable UUID productId){
        return ResponseEntity.ok(
                ApiResponse.<CartDTO>builder()
                        .code(ErrorCode.SUCCESS.getCode())
                        .message("Delete item successfully!")
                        .result(cartService.deleteItem(session, productId))
                        .path(request.getRequestURI()) // đường dẫn API đã được gọi
                        .timestamp(Instant.now())
                        .build()
        );

    }
    @DeleteMapping("/clearCart")
    public ResponseEntity<ApiResponse<CartDTO>> clearCart(HttpSession session, HttpServletRequest request){
        return ResponseEntity.ok(
                ApiResponse.<CartDTO>builder()
                        .code(ErrorCode.SUCCESS.getCode())
                        .message("Clear cart successfully!")
                        .result(cartService.clearCart(session))
                        .path(request.getRequestURI()) // đường dẫn API đã được gọi
                        .timestamp(Instant.now())
                        .build()
        );

    }
    @PostMapping("/checkout")
    public ResponseEntity<ApiResponse<CartDTO>> checkoutCart(HttpSession session, HttpServletRequest request){
        return ResponseEntity.ok(
                ApiResponse.<CartDTO>builder()
                        .code(ErrorCode.SUCCESS.getCode())
                        .message("Check out cart successfully!")
                        .result(cartService.checkoutCart(session))
                        .path(request.getRequestURI()) // đường dẫn API đã được gọi
                        .timestamp(Instant.now())
                        .build()
        );

    }


}

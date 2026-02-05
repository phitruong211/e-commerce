package ecommerce.ecommerce_ass1.service.cart;

import ecommerce.ecommerce_ass1.common.exception.ApiException;
import ecommerce.ecommerce_ass1.common.exception.ErrorCode;
import ecommerce.ecommerce_ass1.model.dto.product.ProductRequestDto;
import ecommerce.ecommerce_ass1.model.dto.product.ProductResponseDto;
import ecommerce.ecommerce_ass1.model.dto.shopping_cart.CartDTO;
import ecommerce.ecommerce_ass1.model.dto.shopping_cart.CartItemDTO;
import ecommerce.ecommerce_ass1.model.dto.shopping_cart.UpdateCartItemRequest;
import ecommerce.ecommerce_ass1.model.entity.ProductEntity;
import ecommerce.ecommerce_ass1.service.product.ProductService;
import jakarta.servlet.http.HttpSession;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
@RequiredArgsConstructor
@Service
public class CartServiceImpl implements  CartService {
    private static final String CART_SESSION_KEY = "SHOPPING_CART";
    private final ProductService  productService;

    @Override
    public CartDTO getMyCart(HttpSession session) {
        CartDTO cart  = (CartDTO) session.getAttribute(CART_SESSION_KEY);
        if(cart == null){
            cart = new CartDTO();
            session.setAttribute(CART_SESSION_KEY,cart);
        }
        return cart;
    }

    @Override
    public CartDTO addToCart(HttpSession session, CartItemDTO cartItem) {
        CartDTO cart = (CartDTO) session.getAttribute(CART_SESSION_KEY);
        if(cart == null){
            cart = new CartDTO();
        }
        // set giá của item tại back end chứ không nhận trên UI xuống, gây rủi ro
        ProductResponseDto pd = productService.findById(cartItem.getProductId());
        if(pd == null){
            throw new ApiException(ErrorCode.INVALID_INPUT, "Product not found");
        }


        cartItem.setPrice(pd.price());
        // lấy cart cũ nếu có
        Optional<CartItemDTO> item = cart.getItems().stream()
                .filter(i -> i.getProductId().equals(cartItem.getProductId()))
                .findFirst();
        if(item.isPresent()){ // có tăng số lượng lên
            // check stock quantity của product
            // nếu product hiện tại lớn hơn hoặc bằng stock quantity
            if(item.get().getQuantity() >= pd.stockQuantity() ){
                throw new ApiException(ErrorCode.INVALID_INPUT, "Product stock is not enough");
            }
            item.get().setQuantity(item.get().getQuantity() + cartItem.getQuantity());


        }else{
            if(cartItem.getQuantity() > pd.stockQuantity() ){
                throw new ApiException(ErrorCode.INVALID_INPUT, "Product stock is not enough");
            }
            cart.getItems().add(cartItem);
        }


        cart.calculateTotals(); // tính lại totals
        session.setAttribute(CART_SESSION_KEY, cart);
        return cart;
    }

    @Override
    public CartDTO updateItem(HttpSession session, UpdateCartItemRequest  updateCartItemRequest) {
        CartDTO  cart = (CartDTO) session.getAttribute(CART_SESSION_KEY);
        if(cart == null){
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "Cart is null ");
        }
        // kiểm tra product có còn không
        // thêm điều kiện active và số lượng
        ProductResponseDto pd = productService.findById(updateCartItemRequest.getProductId());
        if(pd == null){
            throw new ApiException(ErrorCode.INVALID_INPUT, "Product not found");
        }
        // nếu số update lớn hơn stock quantity
        if(updateCartItemRequest.getQuantity() > pd.stockQuantity() ){
            throw new ApiException(ErrorCode.INVALID_INPUT, "Product stock is not enough");
        }
        CartItemDTO item = cart.getItems().stream()
                .filter(i -> i.getProductId().equals(updateCartItemRequest.getProductId()))
                .findFirst()
                .orElseThrow(() -> new ApiException(ErrorCode.INVALID_INPUT, "Item is not valid"));
        if(updateCartItemRequest.getQuantity() <= 0){
            cart.getItems().removeIf(pdd -> item.getProductId().equals(pdd.getProductId()));
        }else {
            item.setQuantity(updateCartItemRequest.getQuantity());
        }
        cart.calculateTotals();
        session.setAttribute(CART_SESSION_KEY,cart);
        return cart;
    }

    @Override
    public CartDTO deleteItem(HttpSession session, UUID productId) {
        CartDTO cart = (CartDTO) session.getAttribute(CART_SESSION_KEY);
        if(cart == null){
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "Cart is null ");
        }
        if(productService.findById(productId)==null){
            throw new ApiException(ErrorCode.INVALID_INPUT, "Product not found");
        }
        CartItemDTO item = cart.getItems().stream()
                .filter(i -> i.getProductId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new ApiException(ErrorCode.INVALID_INPUT, "Item is not valid"));
        cart.getItems().remove(item);
        cart.calculateTotals();
        session.setAttribute(CART_SESSION_KEY,cart);
        return cart;
    }

    @Override
    public CartDTO clearCart(HttpSession session) {
        CartDTO cart = (CartDTO) session.getAttribute(CART_SESSION_KEY);
        if(cart == null){
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "Cart is null");
        }
        cart.getItems().clear();
        cart.calculateTotals();
        session.setAttribute(CART_SESSION_KEY,cart);
        return cart;
    }

    @Override
    public CartDTO checkoutCart(HttpSession session) {
        CartDTO cart = (CartDTO) session.getAttribute(CART_SESSION_KEY);
        // check cart is empty?
        if(cart == null){
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "Cart is null");
        }
        // check product in cart ( price and id ) double check
        // anyMatch TRUE khi tìm thấy ít nhất 1 phần tử thỏa đk
        // allMatch TRUE khi tất cả thỏa mản đk
        // noneMatch TRUE khi  không có phần tử nào thỏa mãn đk
        boolean validatePrice = cart.getItems().stream().noneMatch(
                i -> productService.findById(i.getProductId()).price().compareTo(i.getPrice()) != 0);
        if(!validatePrice){
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "Price is error");
        }
        boolean validateStock = cart.getItems().stream().noneMatch(
                i -> productService.findById(i.getProductId()).stockQuantity() < i.getQuantity());
        // double check Stock
        if(!validateStock){
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "Product stock is not enough");
        }
        // thao tác trừ stock product khi đã checkout
        // không sài map vì map yêu cầu trã về một đối tượng
        cart.getItems().stream().forEach(i -> {
            ProductEntity pd =  productService.findEnityById(i.getProductId());
            pd.setStockQuantity(pd.getStockQuantity() - (long) i.getQuantity());
            productService.updateProductEntity(pd);
        });
        // dọn dẹp giỏ hàng
        clearCart(session);
        return cart;
    }

}

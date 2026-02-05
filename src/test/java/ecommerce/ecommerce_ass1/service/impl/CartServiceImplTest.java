package ecommerce.ecommerce_ass1.service.impl;

import ecommerce.ecommerce_ass1.common.exception.ApiException;
import ecommerce.ecommerce_ass1.model.dto.product.ProductResponseDto;
import ecommerce.ecommerce_ass1.model.dto.shopping_cart.CartDTO;
import ecommerce.ecommerce_ass1.model.dto.shopping_cart.CartItemDTO;
import ecommerce.ecommerce_ass1.model.dto.shopping_cart.UpdateCartItemRequest;
import ecommerce.ecommerce_ass1.model.entity.ProductEntity;
import ecommerce.ecommerce_ass1.service.cart.CartServiceImpl;
import ecommerce.ecommerce_ass1.service.product.ProductService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpSession;

import java.math.BigDecimal;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceImplTest {

    @Mock
    private ProductService productService;

    @InjectMocks
    private CartServiceImpl cartService;

    private MockHttpSession session;
    private static final String CART_SESSION_KEY = "SHOPPING_CART";

    @BeforeEach
    void setUp() {
        session = new MockHttpSession();
    }

    // ============ getMyCart Tests ============
    @Test
    void getMyCart_NewCart_Success() {
        // When
        CartDTO result = cartService.getMyCart(session);

        // Then
        Assertions.assertNotNull(result);
        Assertions.assertTrue(result.getItems().isEmpty());
        Assertions.assertNotNull(session.getAttribute(CART_SESSION_KEY));
    }

    @Test
    void getMyCart_ExistingCart_Success() {
        // Given
        CartDTO existingCart = new CartDTO();
        CartItemDTO item = new CartItemDTO();
        item.setProductId(UUID.randomUUID());
        item.setQuantity(1);
        item.setPrice(new BigDecimal("100"));
        existingCart.getItems().add(item);
        session.setAttribute(CART_SESSION_KEY, existingCart);

        // When
        CartDTO result = cartService.getMyCart(session);

        // Then
        Assertions.assertNotNull(result);
        Assertions.assertEquals(1, result.getItems().size());
    }

    // ============ addToCart Tests ============
    @Test
    void addToCart_NewItem_Success() {
        // Given
        UUID productId = UUID.randomUUID();
        CartItemDTO itemDTO = new CartItemDTO();
        itemDTO.setProductId(productId);
        itemDTO.setQuantity(2);

        ProductResponseDto mockPd = new ProductResponseDto(
                productId, "Laptop Gaming", "Mô tả", new BigDecimal("2000"), 10, "Electronics", UUID.randomUUID(), null
        );

        when(productService.findById(productId)).thenReturn(mockPd);

        // When
        CartDTO result = cartService.addToCart(session, itemDTO);

        // Then
        Assertions.assertEquals(1, result.getItems().size());
        Assertions.assertEquals(new BigDecimal("2000"), result.getItems().get(0).getPrice());
        verify(productService).findById(productId);
    }

    @Test
    void addToCart_ExistingItem_IncreaseQuantity() {
        // Given
        UUID productId = UUID.randomUUID();
        CartDTO existingCart = new CartDTO();
        CartItemDTO existingItem = new CartItemDTO();
        existingItem.setProductId(productId);
        existingItem.setQuantity(2);
        existingItem.setPrice(new BigDecimal("1000"));
        existingCart.getItems().add(existingItem);
        session.setAttribute(CART_SESSION_KEY, existingCart);

        CartItemDTO newItem = new CartItemDTO();
        newItem.setProductId(productId);
        newItem.setQuantity(1);

        ProductResponseDto mockPd = new ProductResponseDto(
                productId, "Product", "Desc", new BigDecimal("1000"), 10, "Cate", UUID.randomUUID(), null
        );

        when(productService.findById(productId)).thenReturn(mockPd);

        // When
        CartDTO result = cartService.addToCart(session, newItem);

        // Then
        Assertions.assertEquals(1, result.getItems().size());
        Assertions.assertEquals(3, result.getItems().get(0).getQuantity());
    }

    @Test
    void addToCart_ProductNotFound_ThrowException() {
        // Given
        UUID productId = UUID.randomUUID();
        CartItemDTO itemDTO = new CartItemDTO();
        itemDTO.setProductId(productId);
        itemDTO.setQuantity(1);

        when(productService.findById(productId)).thenReturn(null);

        // When & Then
        Assertions.assertThrows(ApiException.class, () -> cartService.addToCart(session, itemDTO));
    }

    @Test
    void addToCart_ExceedStock_ThrowException() {
        // Given
        UUID productId = UUID.randomUUID();
        CartItemDTO itemDTO = new CartItemDTO();
        itemDTO.setProductId(productId);
        itemDTO.setQuantity(20);

        ProductResponseDto mockPd = new ProductResponseDto(
                productId, "Product", "Desc", new BigDecimal("1000"), 10, "Cate", UUID.randomUUID(), null
        );

        when(productService.findById(productId)).thenReturn(mockPd);

        // When & Then
        Assertions.assertThrows(ApiException.class, () -> cartService.addToCart(session, itemDTO));
    }

    @Test
    void addToCart_ExistingItemExceedStock_ThrowException() {
        // Given
        UUID productId = UUID.randomUUID();
        CartDTO existingCart = new CartDTO();
        CartItemDTO existingItem = new CartItemDTO();
        existingItem.setProductId(productId);
        existingItem.setQuantity(10);
        existingItem.setPrice(new BigDecimal("1000"));
        existingCart.getItems().add(existingItem);
        session.setAttribute(CART_SESSION_KEY, existingCart);

        CartItemDTO newItem = new CartItemDTO();
        newItem.setProductId(productId);
        newItem.setQuantity(1);

        ProductResponseDto mockPd = new ProductResponseDto(
                productId, "Product", "Desc", new BigDecimal("1000"), 10, "Cate", UUID.randomUUID(), null
        );

        when(productService.findById(productId)).thenReturn(mockPd);

        // When & Then
        Assertions.assertThrows(ApiException.class, () -> cartService.addToCart(session, newItem));
    }

    // ============ updateItem Tests ============
    @Test
    void updateItem_Success() {
        // Given
        UUID productId = UUID.randomUUID();
        CartDTO cart = new CartDTO();
        CartItemDTO item = new CartItemDTO();
        item.setProductId(productId);
        item.setQuantity(2);
        item.setPrice(new BigDecimal("500"));
        cart.getItems().add(item);
        session.setAttribute(CART_SESSION_KEY, cart);

        UpdateCartItemRequest updateRequest = new UpdateCartItemRequest();
        updateRequest.setProductId(productId);
        updateRequest.setQuantity(5);

        ProductResponseDto mockPd = new ProductResponseDto(
                productId, "Product", "Desc", new BigDecimal("500"), 10, "Cate", UUID.randomUUID(), null
        );

        when(productService.findById(productId)).thenReturn(mockPd);

        // When
        CartDTO result = cartService.updateItem(session, updateRequest);

        // Then
        Assertions.assertEquals(5, result.getItems().get(0).getQuantity());
    }

    @Test
    void updateItem_ZeroQuantity_RemoveItem() {
        // Given
        UUID productId = UUID.randomUUID();
        CartDTO cart = new CartDTO();
        CartItemDTO item = new CartItemDTO();
        item.setProductId(productId);
        item.setQuantity(2);
        item.setPrice(new BigDecimal("500"));
        cart.getItems().add(item);
        session.setAttribute(CART_SESSION_KEY, cart);

        UpdateCartItemRequest updateRequest = new UpdateCartItemRequest();
        updateRequest.setProductId(productId);
        updateRequest.setQuantity(0);

        ProductResponseDto mockPd = new ProductResponseDto(
                productId, "Product", "Desc", new BigDecimal("500"), 10, "Cate", UUID.randomUUID(), null
        );

        when(productService.findById(productId)).thenReturn(mockPd);

        // When
        CartDTO result = cartService.updateItem(session, updateRequest);

        // Then
        Assertions.assertTrue(result.getItems().isEmpty());
    }

    @Test
    void updateItem_NullCart_ThrowException() {
        // Given
        UpdateCartItemRequest updateRequest = new UpdateCartItemRequest();
        updateRequest.setProductId(UUID.randomUUID());
        updateRequest.setQuantity(5);

        // When & Then
        Assertions.assertThrows(ApiException.class, () -> cartService.updateItem(session, updateRequest));
    }

    @Test
    void updateItem_ProductNotFound_ThrowException() {
        // Given
        UUID productId = UUID.randomUUID();
        CartDTO cart = new CartDTO();
        session.setAttribute(CART_SESSION_KEY, cart);

        UpdateCartItemRequest updateRequest = new UpdateCartItemRequest();
        updateRequest.setProductId(productId);
        updateRequest.setQuantity(5);

        when(productService.findById(productId)).thenReturn(null);

        // When & Then
        Assertions.assertThrows(ApiException.class, () -> cartService.updateItem(session, updateRequest));
    }

    @Test
    void updateItem_ExceedStock_ThrowException() {
        // Given
        UUID productId = UUID.randomUUID();
        CartDTO cart = new CartDTO();
        CartItemDTO item = new CartItemDTO();
        item.setProductId(productId);
        item.setQuantity(2);
        item.setPrice(new BigDecimal("500"));
        cart.getItems().add(item);
        session.setAttribute(CART_SESSION_KEY, cart);

        UpdateCartItemRequest updateRequest = new UpdateCartItemRequest();
        updateRequest.setProductId(productId);
        updateRequest.setQuantity(20);

        ProductResponseDto mockPd = new ProductResponseDto(
                productId, "Product", "Desc", new BigDecimal("500"), 10, "Cate", UUID.randomUUID(), null
        );

        when(productService.findById(productId)).thenReturn(mockPd);

        // When & Then
        Assertions.assertThrows(ApiException.class, () -> cartService.updateItem(session, updateRequest));
    }

    @Test
    void updateItem_ItemNotInCart_ThrowException() {
        // Given
        UUID productId = UUID.randomUUID();
        CartDTO cart = new CartDTO();
        session.setAttribute(CART_SESSION_KEY, cart);

        UpdateCartItemRequest updateRequest = new UpdateCartItemRequest();
        updateRequest.setProductId(productId);
        updateRequest.setQuantity(5);

        ProductResponseDto mockPd = new ProductResponseDto(
                productId, "Product", "Desc", new BigDecimal("500"), 10, "Cate", UUID.randomUUID(), null
        );

        when(productService.findById(productId)).thenReturn(mockPd);

        // When & Then
        Assertions.assertThrows(ApiException.class, () -> cartService.updateItem(session, updateRequest));
    }

    // ============ deleteItem Tests ============
    @Test
    void deleteItem_Success() {
        // Given
        UUID productId = UUID.randomUUID();
        CartDTO cart = new CartDTO();
        CartItemDTO item = new CartItemDTO();
        item.setProductId(productId);
        item.setQuantity(2);
        item.setPrice(new BigDecimal("500"));
        cart.getItems().add(item);
        session.setAttribute(CART_SESSION_KEY, cart);

        ProductResponseDto mockPd = new ProductResponseDto(
                productId, "Product", "Desc", new BigDecimal("500"), 10, "Cate", UUID.randomUUID(), null
        );

        when(productService.findById(productId)).thenReturn(mockPd);

        // When
        CartDTO result = cartService.deleteItem(session, productId);

        // Then
        Assertions.assertTrue(result.getItems().isEmpty());
    }

    @Test
    void deleteItem_NullCart_ThrowException() {
        // When & Then
        Assertions.assertThrows(ApiException.class, () -> cartService.deleteItem(session, UUID.randomUUID()));
    }

    @Test
    void deleteItem_ProductNotFound_ThrowException() {
        // Given
        UUID productId = UUID.randomUUID();
        CartDTO cart = new CartDTO();
        session.setAttribute(CART_SESSION_KEY, cart);

        when(productService.findById(productId)).thenReturn(null);

        // When & Then
        Assertions.assertThrows(ApiException.class, () -> cartService.deleteItem(session, productId));
    }

    @Test
    void deleteItem_ItemNotInCart_ThrowException() {
        // Given
        UUID productId = UUID.randomUUID();
        CartDTO cart = new CartDTO();
        session.setAttribute(CART_SESSION_KEY, cart);

        ProductResponseDto mockPd = new ProductResponseDto(
                productId, "Product", "Desc", new BigDecimal("500"), 10, "Cate", UUID.randomUUID(), null
        );

        when(productService.findById(productId)).thenReturn(mockPd);

        // When & Then
        Assertions.assertThrows(ApiException.class, () -> cartService.deleteItem(session, productId));
    }

    // ============ clearCart Tests ============
    @Test
    void clearCart_Success() {
        // Given
        CartDTO cart = new CartDTO();
        CartItemDTO item = new CartItemDTO();
        item.setProductId(UUID.randomUUID());
        item.setQuantity(2);
        item.setPrice(new BigDecimal("500"));
        cart.getItems().add(item);
        session.setAttribute(CART_SESSION_KEY, cart);

        // When
        CartDTO result = cartService.clearCart(session);

        // Then
        Assertions.assertTrue(result.getItems().isEmpty());
    }

    @Test
    void clearCart_NullCart_ThrowException() {
        // When & Then
        Assertions.assertThrows(ApiException.class, () -> cartService.clearCart(session));
    }

    // ============ checkoutCart Tests ============
    @Test
    void checkoutCart_Success() {
        // Given
        UUID pId = UUID.randomUUID();
        CartDTO cart = new CartDTO();
        CartItemDTO item = new CartItemDTO();
        item.setProductId(pId);
        item.setQuantity(1);
        item.setPrice(new BigDecimal("500"));
        cart.getItems().add(item);
        session.setAttribute(CART_SESSION_KEY, cart);

        ProductResponseDto pdDto = new ProductResponseDto(
                pId, "A", "Desc", new BigDecimal("500"), 10, "Cate", UUID.randomUUID(), null
        );

        ProductEntity pdEntity = new ProductEntity();
        pdEntity.setId(pId);
        pdEntity.setStockQuantity(10L);

        when(productService.findById(pId)).thenReturn(pdDto);
        when(productService.findEnityById(pId)).thenReturn(pdEntity);

        // When
        cartService.checkoutCart(session);

        // Then
        verify(productService).updateProductEntity(argThat(entity -> entity.getStockQuantity() == 9));
        CartDTO finalCart = (CartDTO) session.getAttribute(CART_SESSION_KEY);
        Assertions.assertNotNull(finalCart);
        Assertions.assertTrue(finalCart.getItems().isEmpty());
    }

    @Test
    void checkoutCart_NullCart_ThrowException() {
        // When & Then
        Assertions.assertThrows(ApiException.class, () -> cartService.checkoutCart(session));
    }

    @Test
    void checkoutCart_PriceMismatch_ThrowException() {
        // Given
        UUID pId = UUID.randomUUID();
        CartDTO cart = new CartDTO();
        CartItemDTO item = new CartItemDTO();
        item.setProductId(pId);
        item.setQuantity(1);
        item.setPrice(new BigDecimal("500"));
        cart.getItems().add(item);
        session.setAttribute(CART_SESSION_KEY, cart);

        ProductResponseDto pdDto = new ProductResponseDto(
                pId, "A", "Desc", new BigDecimal("600"), 10, "Cate", UUID.randomUUID(), null
        );

        when(productService.findById(pId)).thenReturn(pdDto);

        // When & Then
        Assertions.assertThrows(ApiException.class, () -> cartService.checkoutCart(session));
    }

    @Test
    void checkoutCart_InsufficientStock_ThrowException() {
        // Given
        UUID pId = UUID.randomUUID();
        CartDTO cart = new CartDTO();
        CartItemDTO item = new CartItemDTO();
        item.setProductId(pId);
        item.setQuantity(10);
        item.setPrice(new BigDecimal("500"));
        cart.getItems().add(item);
        session.setAttribute(CART_SESSION_KEY, cart);

        ProductResponseDto pdDto = new ProductResponseDto(
                pId, "A", "Desc", new BigDecimal("500"), 5, "Cate", UUID.randomUUID(), null
        );

        when(productService.findById(pId)).thenReturn(pdDto);

        // When & Then
        Assertions.assertThrows(ApiException.class, () -> cartService.checkoutCart(session));
    }

    @Test
    void checkoutCart_MultipleItems_Success() {
        // Given
        UUID pId1 = UUID.randomUUID();
        UUID pId2 = UUID.randomUUID();
        CartDTO cart = new CartDTO();

        CartItemDTO item1 = new CartItemDTO();
        item1.setProductId(pId1);
        item1.setQuantity(2);
        item1.setPrice(new BigDecimal("100"));
        cart.getItems().add(item1);

        CartItemDTO item2 = new CartItemDTO();
        item2.setProductId(pId2);
        item2.setQuantity(3);
        item2.setPrice(new BigDecimal("200"));
        cart.getItems().add(item2);

        session.setAttribute(CART_SESSION_KEY, cart);

        ProductResponseDto pdDto1 = new ProductResponseDto(
                pId1, "Product1", "Desc", new BigDecimal("100"), 10, "Cate", UUID.randomUUID(), null
        );
        ProductResponseDto pdDto2 = new ProductResponseDto(
                pId2, "Product2", "Desc", new BigDecimal("200"), 15, "Cate", UUID.randomUUID(), null
        );

        ProductEntity pdEntity1 = new ProductEntity();
        pdEntity1.setId(pId1);
        pdEntity1.setStockQuantity(10L);

        ProductEntity pdEntity2 = new ProductEntity();
        pdEntity2.setId(pId2);
        pdEntity2.setStockQuantity(15L);

        when(productService.findById(pId1)).thenReturn(pdDto1);
        when(productService.findById(pId2)).thenReturn(pdDto2);
        when(productService.findEnityById(pId1)).thenReturn(pdEntity1);
        when(productService.findEnityById(pId2)).thenReturn(pdEntity2);

        // When
        cartService.checkoutCart(session);

        // Then
        verify(productService).updateProductEntity(argThat(entity ->
            entity.getId().equals(pId1) && entity.getStockQuantity() == 8
        ));
        verify(productService).updateProductEntity(argThat(entity ->
            entity.getId().equals(pId2) && entity.getStockQuantity() == 12
        ));
        CartDTO finalCart = (CartDTO) session.getAttribute(CART_SESSION_KEY);
        Assertions.assertNotNull(finalCart);
        Assertions.assertTrue(finalCart.getItems().isEmpty());
    }
}
package ecommerce.ecommerce_ass1.controller.product;

import ecommerce.ecommerce_ass1.common.exception.ApiException;
import ecommerce.ecommerce_ass1.common.exception.ErrorCode;
import ecommerce.ecommerce_ass1.common.response.ApiResponse;
import ecommerce.ecommerce_ass1.model.dto.product.ProductRequestDto;
import ecommerce.ecommerce_ass1.model.dto.product.ProductResponseDto;
import ecommerce.ecommerce_ass1.model.dto.product.SortProductRequestDTO;
import ecommerce.ecommerce_ass1.service.product.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/products")
@Slf4j
@Tag(name = "Product Management", description = "APIs quản lý sản phẩm với upload ảnh lên S3")
public class ProductController {

    private final ProductService productService;

    @Operation(
            summary = "Tạo sản phẩm mới",
            description = "Tạo sản phẩm với thông tin và ảnh (tùy chọn). Ảnh sẽ được upload lên S3.",
            security = @SecurityRequirement(name = "Bearer Authentication")
    )
    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping(value = "/insert", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<ProductResponseDto>> insert(
            HttpServletRequest request,

            @Parameter(
                    description = "Thông tin sản phẩm (JSON)",
                    required = true,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ProductRequestDto.class)
                    )
            )
            @RequestPart("product") @Valid ProductRequestDto productRequestDto,

            @Parameter(
                    description = "Danh sách ảnh sản phẩm (tối đa 10 file, mỗi file tối đa 10MB)",
                    required = false
            )
            @RequestPart(value = "images", required = false) List<MultipartFile> images
    ) {
        log.info("[INSERT] Tạo sản phẩm: {}", productRequestDto.productName());


        ProductResponseDto result = productService.addProduct(productRequestDto, images);

        log.info("Tạo sản phẩm thành công");

        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.<ProductResponseDto>builder()
                        .code(ErrorCode.SUCCESS.getCode())
                        .message("Thêm sản phẩm thành công")
                        .result(result)
                        .path(request.getRequestURI())
                        .timestamp(Instant.now())
                        .build()
        );
    }

    // ═══════════════════════════════════════════════════════════════
    // UPDATE PRODUCT
    // ═══════════════════════════════════════════════════════════════

    @Operation(
            summary = "Cập nhật sản phẩm",
            description = "Cập nhật thông tin sản phẩm và/hoặc ảnh. Có thể cập nhật chỉ thông tin, chỉ ảnh, hoặc cả hai.",
            security = @SecurityRequirement(name = "Bearer Authentication")
    )
    @PreAuthorize("hasAuthority('ADMIN')")
    @PutMapping(value = "/update/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<ProductResponseDto>> update(
            HttpServletRequest request,

            @Parameter(description = "ID sản phẩm", required = true)
            @PathVariable UUID id,

            @Parameter(
                    description = "Thông tin cập nhật (JSON, tùy chọn)",
                    required = false,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ProductRequestDto.class)
                    )
            )
            @RequestPart(value = "product", required = false) ProductRequestDto productRequestDto,

            @Parameter(
                    description = "Ảnh mới cần thêm (tùy chọn)",
                    required = false
            )
            @RequestPart(value = "newImages", required = false) List<MultipartFile> newImages,

            @Parameter(
                    description = "Danh sách ID ảnh cần xóa (JSON Array, tùy chọn)",
                    required = false,
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
            )
            @RequestParam(value = "deleteImageIds", required = false) List<UUID> deleteImageIds
    ) {
        log.info("[UPDATE] Cập nhật sản phẩm");

        // Validate: ít nhất 1 trong 3 phải có
        if (productRequestDto == null &&
                (newImages == null || newImages.isEmpty()) &&
                (deleteImageIds == null || deleteImageIds.isEmpty())) {
            throw new ApiException(
                    ErrorCode.INVALID_REQUEST,
                    "Phải cung cấp ít nhất một trong: product, newImages, hoặc deleteImageIds"
            );
        }

        if (productRequestDto != null) {
            log.info("📝 [UPDATE] Cập nhật thông tin");
        }
        if (newImages != null && !newImages.isEmpty()) {
            log.info("📸 [UPDATE] Thêm {} ảnh mới", newImages.size());
        }
        if (deleteImageIds != null && !deleteImageIds.isEmpty()) {
            log.info("🗑️  [UPDATE] Xóa {} ảnh", deleteImageIds.size());
        }

        ProductResponseDto result = productService.updateProduct(productRequestDto, id, newImages, deleteImageIds);

        log.info("[UPDATE] Cập nhật thành công: {}", id);

        return ResponseEntity.ok(
                ApiResponse.<ProductResponseDto>builder()
                        .code(ErrorCode.SUCCESS.getCode())
                        .message("Cập nhật sản phẩm thành công")
                        .result(result)
                        .path(request.getRequestURI())
                        .timestamp(Instant.now())
                        .build()
        );
    }

    // ═══════════════════════════════════════════════════════════════
    // DELETE PRODUCT
    // ═══════════════════════════════════════════════════════════════

    @Operation(
            summary = "Xóa sản phẩm",
            description = "Xóa sản phẩm và tất cả ảnh liên quan từ S3",
            security = @SecurityRequirement(name = "Bearer Authentication")
    )
    @PreAuthorize("hasAuthority('ADMIN')")
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<ApiResponse<Boolean>> delete(
            HttpServletRequest request,

            @Parameter(description = "ID sản phẩm", required = true)
            @PathVariable UUID id
    ) {
        log.info("[DELETE] Xóa sản phẩm ID: {}", id);

        boolean result = productService.deleteProduct(id);

        log.info("[DELETE] Xóa thành công: {}", id);

        return ResponseEntity.ok(
                ApiResponse.<Boolean>builder()
                        .code(ErrorCode.SUCCESS.getCode())
                        .message("Xóa sản phẩm thành công")
                        .result(result)
                        .path(request.getRequestURI())
                        .timestamp(Instant.now())
                        .build()
        );
    }

    // ═══════════════════════════════════════════════════════════════
    // QUERY ENDPOINTS
    // ═══════════════════════════════════════════════════════════════

    @Operation(summary = "Lấy tất cả sản phẩm")
    @GetMapping("/showAll")
    public ResponseEntity<ApiResponse<List<ProductResponseDto>>> findAll(HttpServletRequest request) {
        List<ProductResponseDto> result = productService.findAll();
        return ResponseEntity.ok(
                ApiResponse.<List<ProductResponseDto>>builder()
                        .code(ErrorCode.SUCCESS.getCode())
                        .message("Lấy danh sách sản phẩm thành công")
                        .result(result)
                        .path(request.getRequestURI())
                        .timestamp(Instant.now())
                        .build()
        );
    }

    @Operation(summary = "Lấy sản phẩm theo ID")
    @GetMapping("/getProduct/{id}")
    public ResponseEntity<ApiResponse<ProductResponseDto>> findById(
            HttpServletRequest request,
            @PathVariable UUID id
    ) {
        ProductResponseDto result = productService.findById(id);
        return ResponseEntity.ok(
                ApiResponse.<ProductResponseDto>builder()
                        .code(ErrorCode.SUCCESS.getCode())
                        .message("Lấy thông tin sản phẩm thành công")
                        .result(result)
                        .path(request.getRequestURI())
                        .timestamp(Instant.now())
                        .build()
        );
    }

    @Operation(summary = "Sắp xếp và tìm kiếm sản phẩm")
    @PostMapping("/sortAndSearchProduct")
    public ResponseEntity<ApiResponse<List<ProductResponseDto>>> sortProduct(
            HttpServletRequest request,
            @RequestBody SortProductRequestDTO sortRequest
    ) {
        List<ProductResponseDto> result = productService.sortAndSearchProduct(sortRequest);
        return ResponseEntity.ok(
                ApiResponse.<List<ProductResponseDto>>builder()
                        .code(ErrorCode.SUCCESS.getCode())
                        .message("Lọc sản phẩm thành công")
                        .result(result)
                        .path(request.getRequestURI())
                        .timestamp(Instant.now())
                        .build()
        );
    }



    @Operation(summary = "Lấy sản phẩm theo danh mục")
    @GetMapping("/category")
    public ResponseEntity<ApiResponse<List<ProductResponseDto>>> findByCategory(
            HttpServletRequest request,
            @RequestParam String name
    ) {
        List<ProductResponseDto> result = productService.findByCategory(name);
        return ResponseEntity.ok(
                ApiResponse.<List<ProductResponseDto>>builder()
                        .code(ErrorCode.SUCCESS.getCode())
                        .message("Lấy sản phẩm theo danh mục thành công")
                        .result(result)
                        .path(request.getRequestURI())
                        .timestamp(Instant.now())
                        .build()
        );
    }
}
package ecommerce.ecommerce_ass1.controller.category;

import ecommerce.ecommerce_ass1.common.exception.ApiException;
import ecommerce.ecommerce_ass1.common.exception.ErrorCode;
import ecommerce.ecommerce_ass1.common.response.ApiResponse;
import ecommerce.ecommerce_ass1.model.dto.category.request.CategoryRequestDTO;
import ecommerce.ecommerce_ass1.model.dto.category.response.CategoryResponseDTO;
import ecommerce.ecommerce_ass1.service.category.CategoryService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping()
@Slf4j
@RequiredArgsConstructor

public class CategoryController {

    private final CategoryService categoryService;
    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping("/category")
    public ResponseEntity<ApiResponse<CategoryResponseDTO>> createCategory(HttpServletRequest request, @RequestBody CategoryRequestDTO categoryRequestDTO){
        return ResponseEntity.ok(
                ApiResponse.<CategoryResponseDTO>builder()
                        .code(ErrorCode.SUCCESS.getCode())
                        .message("Create category successfully")
                        .result(categoryService.insertCategory(categoryRequestDTO))
                        .path(request.getRequestURI())
                        .timestamp(Instant.now())
                        .build()
        );
    }
    @PreAuthorize("hasAuthority('ADMIN')")
    @PutMapping("/category/{id}")
    public ResponseEntity<ApiResponse<CategoryResponseDTO>> updateCategory(HttpServletRequest request, @PathVariable("id") UUID id, @RequestBody CategoryRequestDTO categoryRequestDTO) {
        return ResponseEntity.ok(
                ApiResponse.<CategoryResponseDTO>builder()
                        .code(ErrorCode.SUCCESS.getCode())
                        .message("Update category successfully")
                        .result(categoryService.updateCategory(id, categoryRequestDTO))
                        .path(request.getRequestURI())
                        .timestamp(Instant.now())
                        .build()
        );
    }
    @PreAuthorize("hasAuthority('ADMIN')")
    @DeleteMapping("/category/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(HttpServletRequest request, @PathVariable("id") UUID id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .code(ErrorCode.SUCCESS.getCode())
                        .message("Delete category successfully")
                        .path(request.getRequestURI())
                        .timestamp(Instant.now())
                        .build()
        );
    }
    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/category/{id}")
    public ResponseEntity<ApiResponse<CategoryResponseDTO>> getCategoryById(HttpServletRequest request, @PathVariable("id") UUID id) {
        return ResponseEntity.ok(
                ApiResponse.<CategoryResponseDTO>builder()
                        .code(ErrorCode.SUCCESS.getCode())
                        .message("Get category by id successfully")
                        .result(categoryService.getCategoryResponseById(id))
                        .path(request.getRequestURI())
                        .timestamp(Instant.now())
                        .build()
        );
    }

    @GetMapping("/categories")
    public ResponseEntity<ApiResponse<List<CategoryResponseDTO>>> getAllCategories(HttpServletRequest request) {
        return ResponseEntity.ok(
                ApiResponse.<List<CategoryResponseDTO>>builder()
                        .code(ErrorCode.SUCCESS.getCode())
                        .message("Get category ist successfully")
                        .result(categoryService.getAllCategories())
                        .path(request.getRequestURI())
                        .timestamp(Instant.now())
                        .build()
        );
    }
}

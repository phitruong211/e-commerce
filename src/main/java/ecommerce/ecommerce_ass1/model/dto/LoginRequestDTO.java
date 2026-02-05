package ecommerce.ecommerce_ass1.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record LoginRequestDTO(

                @NotBlank(message = "Số điện thoại không được để trống")
                @Pattern(regexp = "^\\d{10,15}$", message = "Số điện thoại phải 10-15 số") String phone,

                @NotBlank(message = "Mật khẩu không được để trống") String password) {
}

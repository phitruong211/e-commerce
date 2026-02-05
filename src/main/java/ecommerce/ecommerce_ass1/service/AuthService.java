package ecommerce.ecommerce_ass1.service;

import ecommerce.ecommerce_ass1.model.dto.LoginRequestDTO;
import ecommerce.ecommerce_ass1.model.dto.LoginResponseDTO;

public interface AuthService {
    LoginResponseDTO login(LoginRequestDTO request);
    LoginResponseDTO refresh(String refreshToken);
    void logout(String refreshToken);
}

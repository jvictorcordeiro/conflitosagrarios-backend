package com.bcccoworking.conflitosagrarios.service;

import com.bcccoworking.conflitosagrarios.dto.AuthResponse;
import com.bcccoworking.conflitosagrarios.dto.LoginRequest;
import com.bcccoworking.conflitosagrarios.dto.RefreshRequest;
import com.bcccoworking.conflitosagrarios.entity.RefreshToken;
import com.bcccoworking.conflitosagrarios.entity.Usuario;
import com.bcccoworking.conflitosagrarios.repository.RefreshTokenRepository;
import com.bcccoworking.conflitosagrarios.repository.UsuarioRepository;
import com.bcccoworking.conflitosagrarios.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Value("${jwt.refresh-token-expiration}")
    private long refreshTokenExpiration;

    @Transactional
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.cpf(), request.senha())
        );

        Usuario usuario = usuarioRepository.findByCpf(request.cpf()).orElseThrow();

        refreshTokenRepository.revogarTodosPorUsuario(usuario.getId());

        String accessToken = jwtService.gerarAccessToken(usuario.getCpf());
        RefreshToken refreshToken = criarRefreshToken(usuario);

        return new AuthResponse(accessToken, refreshToken.getToken(), "Bearer");
    }

    @Transactional
    public AuthResponse refresh(RefreshRequest request) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(request.refreshToken())
                .orElseThrow(() -> new IllegalArgumentException("Refresh token inválido"));

        if (refreshToken.isRevoked()) {
            throw new IllegalArgumentException("Refresh token revogado");
        }
        if (refreshToken.getExpiresAt().isBefore(Instant.now())) {
            throw new IllegalArgumentException("Refresh token expirado");
        }

        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);

        String accessToken = jwtService.gerarAccessToken(refreshToken.getUsuario().getCpf());
        RefreshToken novoRefreshToken = criarRefreshToken(refreshToken.getUsuario());

        return new AuthResponse(accessToken, novoRefreshToken.getToken(), "Bearer");
    }

    private RefreshToken criarRefreshToken(Usuario usuario) {
        return refreshTokenRepository.save(RefreshToken.builder()
                .token(UUID.randomUUID().toString())
                .usuario(usuario)
                .expiresAt(Instant.now().plusMillis(refreshTokenExpiration))
                .revoked(false)
                .build());
    }
}

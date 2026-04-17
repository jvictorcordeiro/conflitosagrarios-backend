package com.bcccoworking.conflitosagrarios.config;

import com.bcccoworking.conflitosagrarios.entity.Usuario;
import com.bcccoworking.conflitosagrarios.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("dev")
@RequiredArgsConstructor
@Slf4j
public class DataLoader implements ApplicationRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (usuarioRepository.findByCpf("00000000000").isPresent()) return;

        usuarioRepository.save(Usuario.builder()
                .nome("Usuário Teste")
                .cpf("00000000000")
                .email("teste@teste.com")
                .password(passwordEncoder.encode("senha123"))
                .ativo(true)
                .build());

        log.info("==> Usuário de teste criado: CPF=00000000000 / senha=senha123");
    }
}

package com.gabriel.marketplace.service;

import com.gabriel.marketplace.dto.AppUserDTO.CreateRequest;
import com.gabriel.marketplace.dto.AppUserDTO.UserResponse;
import com.gabriel.marketplace.entity.AppUser;
import com.gabriel.marketplace.exception.DuplicateResourceException;
import com.gabriel.marketplace.exception.ResourceNotFoundException;
import com.gabriel.marketplace.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AppUserService {
    private final AppUserRepository repository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<UserResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public UserResponse findById(Long id) {
        return toResponse(getUser(id));
    }

    @Transactional
    public UserResponse create(CreateRequest request) {
        String email = request.email().trim().toLowerCase();
        if (repository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("Já existe um usuário com este e-mail.");
        }
        AppUser user = AppUser.builder()
                .name(request.name().trim())
                .email(email)
                .passwordHash(passwordEncoder.encode(request.password()))
                .role(request.role())
                .active(true)
                .build();
        return toResponse(repository.save(user));
    }

    @Transactional
    public UserResponse update(Long id, CreateRequest request) {
        AppUser existing = getUser(id);
        String email = request.email().trim().toLowerCase();
        repository.findByEmailIgnoreCase(email).filter(user -> !user.getId().equals(id))
                .ifPresent(user -> { throw new DuplicateResourceException("Já existe um usuário com este e-mail."); });
        existing.update(request.name().trim(), email,
                passwordEncoder.encode(request.password()), request.role());
        return toResponse(existing);
    }

    @Transactional
    public void deactivate(Long id) {
        getUser(id).deactivate();
    }

    private AppUser getUser(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado: " + id));
    }

    private UserResponse toResponse(AppUser user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole(),
                user.isActive(), user.getCreatedAt());
    }
}

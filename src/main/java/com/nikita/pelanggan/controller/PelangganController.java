package com.nikita.pelanggan.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.nikita.pelanggan.entity.Pelanggan;
import com.nikita.pelanggan.repository.PelangganRepository;
import com.nikita.pelanggan.service.PelangganService;

@RestController
@RequestMapping("/api/pelanggan")
public class PelangganController {

    private final PelangganService pelangganService;
    private final PelangganRepository pelangganRepository;

    public PelangganController(
            PelangganService pelangganService,
            PelangganRepository pelangganRepository
    ) {
        this.pelangganService = pelangganService;
        this.pelangganRepository = pelangganRepository;
    }

    // SecurityConfig membatasi daftar untuk ADMIN.
    @GetMapping
    public List<Pelanggan> getAll() {
        return pelangganService.getAllPelanggan();
    }

    @GetMapping("/me")
    public Pelanggan getMe(@AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        return pelangganRepository.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Profil pelanggan belum dibuat"));
    }

    @GetMapping("/{id}")
    public Pelanggan getById(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Pelanggan pelanggan = cariPelanggan(id);
        periksaPemilik(pelanggan, jwt);
        return pelanggan;
    }

    @PostMapping
    public ResponseEntity<Pelanggan> create(
            @RequestBody Pelanggan input,
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID userId = UUID.fromString(jwt.getSubject());
        if (pelangganRepository.existsByUserId(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Akun ini sudah memiliki profil pelanggan");
        }

        // id dan userId berasal dari server, bukan dari JSON klien.
        input.setId(null);
        input.setUserId(userId);
        Pelanggan saved = pelangganService.savePelanggan(input);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public Pelanggan update(
            @PathVariable Long id,
            @RequestBody Pelanggan input,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Pelanggan existing = cariPelanggan(id);
        periksaPemilik(existing, jwt);
        // PelangganService yang ada hanya mengubah nama, alamat, jenis kelamin.
        return pelangganService.updatePelanggan(id, input);
    }

    // SecurityConfig membatasi DELETE untuk ADMIN.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!pelangganService.deletePelanggan(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }

    private Pelanggan cariPelanggan(Long id) {
        return pelangganRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Pelanggan tidak ditemukan"));
    }

    private void periksaPemilik(Pelanggan pelanggan, Jwt jwt) {
        if (isAdmin(jwt)) {
            return;
        }
        UUID userId = UUID.fromString(jwt.getSubject());
        if (!userId.equals(pelanggan.getUserId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Anda hanya boleh mengakses profil sendiri");
        }
    }

    private boolean isAdmin(Jwt jwt) {
        List<String> roles = jwt.getClaimAsStringList("roles");
        return roles != null && roles.contains("ADMIN");
    }
}

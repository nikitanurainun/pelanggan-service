package com.nikita.pelanggan.service;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

import org.springframework.stereotype.Service;

import com.nikita.pelanggan.entity.Pelanggan;
import com.nikita.pelanggan.repository.PelangganRepository;

@Service
@Slf4j

public class PelangganService {

    private final PelangganRepository pelangganRepository;

    public PelangganService(PelangganRepository pelangganRepository) {
        this.pelangganRepository = pelangganRepository;
    }

    public List<Pelanggan> getAllPelanggan() {
         log.info("ambil semua data pelanggan");
        return pelangganRepository.findAll();
    }

    public Pelanggan getPelangganById(Long id) {
         log.info("ambil data pelanggan dengan id {}", id);
        return pelangganRepository.findById(id).orElse(null);
    }

    public Pelanggan savePelanggan(Pelanggan pelanggan) {
        log.info("Menyimpan data pelanggan");
        return pelangganRepository.save(pelanggan);
    }

    public Pelanggan updatePelanggan(Long id, Pelanggan updatedPelanggan) {
         log.info("Permintaan update pelanggan dengan id {}", id);
        Pelanggan existingPelanggan = pelangganRepository.findById(id).orElse(null);

        if (existingPelanggan == null) {
             log.warn("Pelanggan dengan id {} tidak ditemukan", id);
            return null;
        }

        existingPelanggan.setNama(updatedPelanggan.getNama());
        existingPelanggan.setAlamat(updatedPelanggan.getAlamat());
        existingPelanggan.setJenisKelamin(updatedPelanggan.getJenisKelamin());
        existingPelanggan.setNoHp(updatedPelanggan.getNoHp());
        existingPelanggan.setEmail(updatedPelanggan.getEmail());
        existingPelanggan.setJenisPelanggan(updatedPelanggan.getJenisPelanggan());

        return pelangganRepository.save(existingPelanggan);
    }

    public boolean deletePelanggan(Long id) {
        if (!pelangganRepository.existsById(id)) {
            log.info("Menghapus data pelanggan dengan id {}", id);
            return false;
        }

        pelangganRepository.deleteById(id);
          log.warn("Pelanggan dengan id {} tidak ditemukan", id);
        return true;
    }
}

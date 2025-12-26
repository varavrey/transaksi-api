package ui.ft.ccit.faculty.transaksi.transaksi.view;

import ui.ft.ccit.faculty.transaksi.DataAlreadyExistsException;
import ui.ft.ccit.faculty.transaksi.DataNotFoundException;
import ui.ft.ccit.faculty.transaksi.transaksi.model.Transaksi;
import ui.ft.ccit.faculty.transaksi.transaksi.model.TransaksiRepository;
import ui.ft.ccit.faculty.transaksi.pelanggan.model.PelangganRepository;
import ui.ft.ccit.faculty.transaksi.karyawan.model.KaryawanRepository;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class TransaksiService {

    private final TransaksiRepository repository;
    private final PelangganRepository pelangganRepository;
    private final KaryawanRepository karyawanRepository;

    public TransaksiService(TransaksiRepository repository,
            PelangganRepository pelangganRepository,
            KaryawanRepository karyawanRepository) {
        this.repository = repository;
        this.pelangganRepository = pelangganRepository;
        this.karyawanRepository = karyawanRepository;
    }

    public List<Transaksi> getAll() {
        return repository.findAll();
    }

    public List<Transaksi> getAllWithPagination(int page, int size) {
        return repository.findAll(PageRequest.of(page, size)).getContent();
    }

    public Transaksi getById(String kodeTransaksi) {
        return repository.findById(kodeTransaksi)
                .orElseThrow(() -> new DataNotFoundException("Transaksi", kodeTransaksi));
    }

    public List<Transaksi> getByPelanggan(String idPelanggan) {
        return repository.findByIdPelanggan(idPelanggan);
    }

    public List<Transaksi> getByKaryawan(String idKaryawan) {
        return repository.findByIdKaryawan(idKaryawan);
    }

    public List<Transaksi> getByDateRange(LocalDateTime start, LocalDateTime end) {
        return repository.findByTglTransaksiBetween(start, end);
    }

    public List<Transaksi> filter(String idPelanggan, String idKaryawan,
            LocalDateTime startDate, LocalDateTime endDate) {
        return repository.filterTransaksi(idPelanggan, idKaryawan, startDate, endDate);
    }

    // CREATE
    public Transaksi save(Transaksi transaksi) {
        if (transaksi.getKodeTransaksi() == null || transaksi.getKodeTransaksi().isBlank()) {
            throw new IllegalArgumentException("kodeTransaksi wajib diisi");
        }
        if (repository.existsById(transaksi.getKodeTransaksi())) {
            throw new DataAlreadyExistsException("Transaksi", transaksi.getKodeTransaksi());
        }

        // Validasi FK
        if (!pelangganRepository.existsById(transaksi.getIdPelanggan())) {
            throw new DataNotFoundException("Pelanggan", transaksi.getIdPelanggan());
        }
        if (!karyawanRepository.existsById(transaksi.getIdKaryawan())) {
            throw new DataNotFoundException("Karyawan", transaksi.getIdKaryawan());
        }

        // Set tanggal transaksi jika null
        if (transaksi.getTglTransaksi() == null) {
            transaksi.setTglTransaksi(LocalDateTime.now());
        }

        return repository.save(transaksi);
    }

    @Transactional
    public List<Transaksi> saveBulk(List<Transaksi> transaksiList) {
        for (Transaksi transaksi : transaksiList) {
            if (transaksi.getKodeTransaksi() == null || transaksi.getKodeTransaksi().isBlank()) {
                throw new IllegalArgumentException("kodeTransaksi wajib diisi untuk setiap transaksi");
            }
            if (repository.existsById(transaksi.getKodeTransaksi())) {
                throw new DataAlreadyExistsException("Transaksi", transaksi.getKodeTransaksi());
            }
            if (!pelangganRepository.existsById(transaksi.getIdPelanggan())) {
                throw new DataNotFoundException("Pelanggan", transaksi.getIdPelanggan());
            }
            if (!karyawanRepository.existsById(transaksi.getIdKaryawan())) {
                throw new DataNotFoundException("Karyawan", transaksi.getIdKaryawan());
            }
            if (transaksi.getTglTransaksi() == null) {
                transaksi.setTglTransaksi(LocalDateTime.now());
            }
        }
        return repository.saveAll(transaksiList);
    }

    // UPDATE
    public Transaksi update(String kodeTransaksi, Transaksi updated) {
        Transaksi existing = getById(kodeTransaksi);

        // Validasi FK jika berubah
        if (!existing.getIdPelanggan().equals(updated.getIdPelanggan())) {
            if (!pelangganRepository.existsById(updated.getIdPelanggan())) {
                throw new DataNotFoundException("Pelanggan", updated.getIdPelanggan());
            }
        }
        if (!existing.getIdKaryawan().equals(updated.getIdKaryawan())) {
            if (!karyawanRepository.existsById(updated.getIdKaryawan())) {
                throw new DataNotFoundException("Karyawan", updated.getIdKaryawan());
            }
        }

        existing.setTglTransaksi(updated.getTglTransaksi());
        existing.setIdPelanggan(updated.getIdPelanggan());
        existing.setIdKaryawan(updated.getIdKaryawan());
        return repository.save(existing);
    }

    // DELETE
    public void delete(String kodeTransaksi) {
        if (!repository.existsById(kodeTransaksi)) {
            throw new DataNotFoundException("Transaksi", kodeTransaksi);
        }
        repository.deleteById(kodeTransaksi);
    }

    @Transactional
    public void deleteBulk(List<String> kodeTransaksiList) {
        if (kodeTransaksiList == null || kodeTransaksiList.isEmpty()) {
            throw new IllegalArgumentException("List kode transaksi tidak boleh kosong");
        }
        if (kodeTransaksiList.size() > 100) {
            throw new IllegalArgumentException("Maksimal 100 data per bulk delete");
        }
        long existingCount = repository.countByKodeTransaksiIn(kodeTransaksiList);
        if (existingCount != kodeTransaksiList.size()) {
            throw new IllegalStateException("Sebagian kode transaksi tidak ditemukan, operasi dibatalkan");
        }
        repository.deleteAllById(kodeTransaksiList);
    }
}

package ui.ft.ccit.faculty.transaksi.detailtransaksi.view;

import ui.ft.ccit.faculty.transaksi.DataAlreadyExistsException;
import ui.ft.ccit.faculty.transaksi.DataNotFoundException;
import ui.ft.ccit.faculty.transaksi.barang.model.Barang;
import ui.ft.ccit.faculty.transaksi.barang.model.BarangRepository;
import ui.ft.ccit.faculty.transaksi.detailtransaksi.model.*;
import ui.ft.ccit.faculty.transaksi.transaksi.model.TransaksiRepository;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class DetailTransaksiService {

    private final DetailTransaksiRepository repository;
    private final TransaksiRepository transaksiRepository;
    private final BarangRepository barangRepository;

    public DetailTransaksiService(DetailTransaksiRepository repository,
            TransaksiRepository transaksiRepository,
            BarangRepository barangRepository) {
        this.repository = repository;
        this.transaksiRepository = transaksiRepository;
        this.barangRepository = barangRepository;
    }

    public List<DetailTransaksi> getAll() {
        return repository.findAll();
    }

    public List<DetailTransaksi> getAllWithPagination(int page, int size) {
        return repository.findAll(PageRequest.of(page, size)).getContent();
    }

    public DetailTransaksi getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new DataNotFoundException("DetailTransaksi", id.toString()));
    }

    public List<DetailTransaksi> getByKodeTransaksi(String kodeTransaksi) {
        return repository.findByKodeTransaksi(kodeTransaksi);
    }

    public List<DetailTransaksi> getByIdBarang(String idBarang) {
        return repository.findByIdBarang(idBarang);
    }

    // Calculate subtotal for single detail
    public SubtotalResponse getSubtotal(Long id) {
        DetailTransaksi detail = getById(id);
        Barang barang = barangRepository.findById(detail.getIdBarang())
                .orElseThrow(() -> new DataNotFoundException("Barang", detail.getIdBarang()));

        return new SubtotalResponse(
                detail.getId(),
                detail.getKodeTransaksi(),
                barang.getIdBarang(),
                barang.getNama(),
                detail.getJumlah(),
                barang.getHarga(),
                barang.getPersenLaba(),
                barang.getDiskon());
    }

    // Calculate total for entire transaction
    public TotalTransaksiResponse getTotalByKodeTransaksi(String kodeTransaksi) {
        if (!transaksiRepository.existsById(kodeTransaksi)) {
            throw new DataNotFoundException("Transaksi", kodeTransaksi);
        }

        List<DetailTransaksi> details = repository.findByKodeTransaksi(kodeTransaksi);
        List<SubtotalResponse> items = new ArrayList<>();

        for (DetailTransaksi detail : details) {
            Barang barang = barangRepository.findById(detail.getIdBarang())
                    .orElseThrow(() -> new DataNotFoundException("Barang", detail.getIdBarang()));

            items.add(new SubtotalResponse(
                    detail.getId(),
                    detail.getKodeTransaksi(),
                    barang.getIdBarang(),
                    barang.getNama(),
                    detail.getJumlah(),
                    barang.getHarga(),
                    barang.getPersenLaba(),
                    barang.getDiskon()));
        }

        return new TotalTransaksiResponse(kodeTransaksi, items);
    }

    // CREATE with stock reduction
    public DetailTransaksi save(DetailTransaksi detail) {
        validateDetailTransaksi(detail);

        // Check if already exists (same transaksi + barang)
        if (repository.findByKodeTransaksiAndIdBarang(
                detail.getKodeTransaksi(), detail.getIdBarang()).isPresent()) {
            throw new DataAlreadyExistsException("DetailTransaksi",
                    detail.getKodeTransaksi() + "-" + detail.getIdBarang());
        }

        // Reduce stock
        reduceStock(detail.getIdBarang(), detail.getJumlah());

        return repository.save(detail);
    }

    @Transactional
    public List<DetailTransaksi> saveBulk(List<DetailTransaksi> detailList) {
        for (DetailTransaksi detail : detailList) {
            validateDetailTransaksi(detail);

            if (repository.findByKodeTransaksiAndIdBarang(
                    detail.getKodeTransaksi(), detail.getIdBarang()).isPresent()) {
                throw new DataAlreadyExistsException("DetailTransaksi",
                        detail.getKodeTransaksi() + "-" + detail.getIdBarang());
            }
        }

        // Reduce stock for all items
        for (DetailTransaksi detail : detailList) {
            reduceStock(detail.getIdBarang(), detail.getJumlah());
        }

        return repository.saveAll(detailList);
    }

    // UPDATE with stock adjustment
    public DetailTransaksi update(Long id, DetailTransaksi updated) {
        DetailTransaksi existing = getById(id);

        // Validasi FK
        if (!transaksiRepository.existsById(updated.getKodeTransaksi())) {
            throw new DataNotFoundException("Transaksi", updated.getKodeTransaksi());
        }
        if (!barangRepository.existsById(updated.getIdBarang())) {
            throw new DataNotFoundException("Barang", updated.getIdBarang());
        }

        // Adjust stock if quantity changed
        if (!existing.getJumlah().equals(updated.getJumlah()) ||
                !existing.getIdBarang().equals(updated.getIdBarang())) {

            // Restore old stock
            restoreStock(existing.getIdBarang(), existing.getJumlah());

            // Reduce new stock
            reduceStock(updated.getIdBarang(), updated.getJumlah());
        }

        existing.setKodeTransaksi(updated.getKodeTransaksi());
        existing.setIdBarang(updated.getIdBarang());
        existing.setJumlah(updated.getJumlah());

        return repository.save(existing);
    }

    // DELETE with stock restoration
    public void delete(Long id) {
        DetailTransaksi existing = getById(id);

        // Restore stock
        restoreStock(existing.getIdBarang(), existing.getJumlah());

        repository.deleteById(id);
    }

    @Transactional
    public void deleteBulk(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new IllegalArgumentException("List ID tidak boleh kosong");
        }
        if (ids.size() > 100) {
            throw new IllegalArgumentException("Maksimal 100 data per bulk delete");
        }

        long existingCount = repository.countByIdIn(ids);
        if (existingCount != ids.size()) {
            throw new IllegalStateException("Sebagian ID tidak ditemukan, operasi dibatalkan");
        }

        // Restore stock for all items
        for (Long id : ids) {
            DetailTransaksi existing = repository.findById(id).orElse(null);
            if (existing != null) {
                restoreStock(existing.getIdBarang(), existing.getJumlah());
            }
        }

        repository.deleteAllById(ids);
    }

    @Transactional
    public void deleteByKodeTransaksi(String kodeTransaksi) {
        List<DetailTransaksi> details = repository.findByKodeTransaksi(kodeTransaksi);

        // Restore stock for all items
        for (DetailTransaksi detail : details) {
            restoreStock(detail.getIdBarang(), detail.getJumlah());
        }

        repository.deleteByKodeTransaksi(kodeTransaksi);
    }

    // === HELPER METHODS ===

    private void validateDetailTransaksi(DetailTransaksi detail) {
        if (detail.getKodeTransaksi() == null || detail.getKodeTransaksi().isBlank()) {
            throw new IllegalArgumentException("kodeTransaksi wajib diisi");
        }
        if (detail.getIdBarang() == null || detail.getIdBarang().isBlank()) {
            throw new IllegalArgumentException("idBarang wajib diisi");
        }
        if (detail.getJumlah() == null || detail.getJumlah() <= 0) {
            throw new IllegalArgumentException("jumlah harus lebih dari 0");
        }

        // Validate FK
        if (!transaksiRepository.existsById(detail.getKodeTransaksi())) {
            throw new DataNotFoundException("Transaksi", detail.getKodeTransaksi());
        }
        if (!barangRepository.existsById(detail.getIdBarang())) {
            throw new DataNotFoundException("Barang", detail.getIdBarang());
        }
    }

    private void reduceStock(String idBarang, Short quantity) {
        Barang barang = barangRepository.findById(idBarang)
                .orElseThrow(() -> new DataNotFoundException("Barang", idBarang));

        int newStock = barang.getStok() - quantity;
        if (newStock < 0) {
            throw new IllegalStateException("Stok barang " + idBarang + " tidak mencukupi. " +
                    "Stok tersedia: " + barang.getStok() + ", diminta: " + quantity);
        }

        barang.setStok((short) newStock);
        barangRepository.save(barang);
    }

    private void restoreStock(String idBarang, Short quantity) {
        Barang barang = barangRepository.findById(idBarang)
                .orElseThrow(() -> new DataNotFoundException("Barang", idBarang));

        int newStock = barang.getStok() + quantity;
        barang.setStok((short) newStock);
        barangRepository.save(barang);
    }
}

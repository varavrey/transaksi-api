package ui.ft.ccit.faculty.transaksi.jenisbarang.view;

import ui.ft.ccit.faculty.transaksi.DataAlreadyExistsException;
import ui.ft.ccit.faculty.transaksi.DataNotFoundException;
import ui.ft.ccit.faculty.transaksi.jenisbarang.model.JenisBarang;
import ui.ft.ccit.faculty.transaksi.jenisbarang.model.JenisBarangRepository;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class JenisBarangService {

    private final JenisBarangRepository repository;

    public JenisBarangService(JenisBarangRepository repository) {
        this.repository = repository;
    }

    public List<JenisBarang> getAll() {
        return repository.findAll();
    }

    public List<JenisBarang> getAllWithPagination(int page, int size) {
        return repository.findAll(PageRequest.of(page, size)).getContent();
    }

    public JenisBarang getById(Byte id) {
        return repository.findById(id)
                .orElseThrow(() -> new DataNotFoundException("JenisBarang", id.toString()));
    }

    public List<JenisBarang> searchByNama(String keyword) {
        return repository.findByNamaJenisContainingIgnoreCase(keyword);
    }

    // CREATE
    public JenisBarang save(JenisBarang jenisBarang) {
        if (jenisBarang.getIdJenisBarang() != null && repository.existsById(jenisBarang.getIdJenisBarang())) {
            throw new DataAlreadyExistsException("JenisBarang", jenisBarang.getIdJenisBarang().toString());
        }
        return repository.save(jenisBarang);
    }

    // UPDATE
    public JenisBarang update(Byte id, JenisBarang updated) {
        JenisBarang existing = getById(id);
        existing.setNamaJenis(updated.getNamaJenis());
        return repository.save(existing);
    }

    // DELETE
    public void delete(Byte id) {
        if (!repository.existsById(id)) {
            throw new DataNotFoundException("JenisBarang", id.toString());
        }
        repository.deleteById(id);
    }

    @Transactional
    public void deleteBulk(List<Byte> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new IllegalArgumentException("List ID tidak boleh kosong");
        }
        if (ids.size() > 100) {
            throw new IllegalArgumentException("Maksimal 100 data per bulk delete");
        }
        long existingCount = repository.countByIdJenisBarangIn(ids);
        if (existingCount != ids.size()) {
            throw new IllegalStateException("Sebagian ID tidak ditemukan, operasi dibatalkan");
        }
        repository.deleteAllById(ids);
    }
}

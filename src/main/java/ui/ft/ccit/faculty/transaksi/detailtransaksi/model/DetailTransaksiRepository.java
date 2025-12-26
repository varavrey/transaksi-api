package ui.ft.ccit.faculty.transaksi.detailtransaksi.model;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DetailTransaksiRepository extends JpaRepository<DetailTransaksi, Long> {

    List<DetailTransaksi> findByKodeTransaksi(String kodeTransaksi);

    List<DetailTransaksi> findByIdBarang(String idBarang);

    Optional<DetailTransaksi> findByKodeTransaksiAndIdBarang(String kodeTransaksi, String idBarang);

    void deleteByKodeTransaksi(String kodeTransaksi);

    long countByIdIn(List<Long> ids);

    @Query("SELECT COALESCE(SUM(d.jumlah * b.harga * (1 + b.persenLaba/100) * (1 - b.diskon/100)), 0) " +
            "FROM DetailTransaksi d " +
            "JOIN ui.ft.ccit.faculty.transaksi.barang.model.Barang b ON d.idBarang = b.idBarang " +
            "WHERE d.kodeTransaksi = :kodeTransaksi")
    Double calculateTotalByKodeTransaksi(@Param("kodeTransaksi") String kodeTransaksi);
}

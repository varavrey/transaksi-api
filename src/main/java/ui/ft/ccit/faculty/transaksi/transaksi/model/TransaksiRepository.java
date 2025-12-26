package ui.ft.ccit.faculty.transaksi.transaksi.model;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface TransaksiRepository extends JpaRepository<Transaksi, String> {

    List<Transaksi> findByIdPelanggan(String idPelanggan);

    List<Transaksi> findByIdKaryawan(String idKaryawan);

    List<Transaksi> findByTglTransaksiBetween(LocalDateTime start, LocalDateTime end);

    @Query("SELECT t FROM Transaksi t WHERE " +
            "(:idPelanggan IS NULL OR t.idPelanggan = :idPelanggan) AND " +
            "(:idKaryawan IS NULL OR t.idKaryawan = :idKaryawan) AND " +
            "(:startDate IS NULL OR t.tglTransaksi >= :startDate) AND " +
            "(:endDate IS NULL OR t.tglTransaksi <= :endDate)")
    List<Transaksi> filterTransaksi(
            @Param("idPelanggan") String idPelanggan,
            @Param("idKaryawan") String idKaryawan,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    long countByKodeTransaksiIn(List<String> kodeTrx);
}

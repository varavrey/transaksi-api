package ui.ft.ccit.faculty.transaksi.transaksi.controller;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import ui.ft.ccit.faculty.transaksi.transaksi.model.Transaksi;
import ui.ft.ccit.faculty.transaksi.transaksi.view.TransaksiService;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/transaksi")
public class TransaksiController {

    private final TransaksiService service;

    public TransaksiController(TransaksiService service) {
        this.service = service;
    }

    // GET list semua transaksi
    @GetMapping
    public List<Transaksi> list(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        if (page == null && size == null) {
            return service.getAll();
        }
        int p = (page != null && page >= 0) ? page : 0;
        int s = (size != null && size > 0) ? size : 10;
        return service.getAllWithPagination(p, s);
    }

    // GET satu transaksi by kode
    @GetMapping("/{kodeTransaksi}")
    public Transaksi get(@PathVariable String kodeTransaksi) {
        return service.getById(kodeTransaksi);
    }

    // GET transaksi by pelanggan
    @GetMapping("/pelanggan/{idPelanggan}")
    public List<Transaksi> getByPelanggan(@PathVariable String idPelanggan) {
        return service.getByPelanggan(idPelanggan);
    }

    // GET transaksi by karyawan
    @GetMapping("/karyawan/{idKaryawan}")
    public List<Transaksi> getByKaryawan(@PathVariable String idKaryawan) {
        return service.getByKaryawan(idKaryawan);
    }

    // FILTER transaksi
    @GetMapping("/filter")
    public List<Transaksi> filter(
            @RequestParam(required = false) String pelanggan,
            @RequestParam(required = false) String karyawan,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        return service.filter(pelanggan, karyawan, startDate, endDate);
    }

    // POST - create transaksi baru
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Transaksi create(@RequestBody Transaksi transaksi) {
        return service.save(transaksi);
    }

    // POST - create transaksi bulk
    @PostMapping("/bulk")
    @ResponseStatus(HttpStatus.CREATED)
    public List<Transaksi> createBulk(@RequestBody List<Transaksi> transaksiList) {
        return service.saveBulk(transaksiList);
    }

    // PUT - edit/update transaksi
    @PutMapping("/{kodeTransaksi}")
    public Transaksi update(@PathVariable String kodeTransaksi, @RequestBody Transaksi transaksi) {
        return service.update(kodeTransaksi, transaksi);
    }

    // DELETE - hapus multiple transaksi
    @DeleteMapping("/bulk")
    public void deleteBulk(@RequestBody List<String> kodeTransaksiList) {
        service.deleteBulk(kodeTransaksiList);
    }

    // DELETE - hapus transaksi
    @DeleteMapping("/{kodeTransaksi}")
    public void delete(@PathVariable String kodeTransaksi) {
        service.delete(kodeTransaksi);
    }
}

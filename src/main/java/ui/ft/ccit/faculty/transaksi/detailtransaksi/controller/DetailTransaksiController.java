package ui.ft.ccit.faculty.transaksi.detailtransaksi.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import ui.ft.ccit.faculty.transaksi.detailtransaksi.model.*;
import ui.ft.ccit.faculty.transaksi.detailtransaksi.view.DetailTransaksiService;

import java.util.List;

@RestController
@RequestMapping("/api/detail-transaksi")
public class DetailTransaksiController {

    private final DetailTransaksiService service;

    public DetailTransaksiController(DetailTransaksiService service) {
        this.service = service;
    }

    // GET list semua detail transaksi
    @GetMapping
    public List<DetailTransaksi> list(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        if (page == null && size == null) {
            return service.getAll();
        }
        int p = (page != null && page >= 0) ? page : 0;
        int s = (size != null && size > 0) ? size : 10;
        return service.getAllWithPagination(p, s);
    }

    // GET satu detail transaksi by id
    @GetMapping("/{id}")
    public DetailTransaksi get(@PathVariable Long id) {
        return service.getById(id);
    }

    // GET detail transaksi by kode transaksi
    @GetMapping("/transaksi/{kodeTransaksi}")
    public List<DetailTransaksi> getByTransaksi(@PathVariable String kodeTransaksi) {
        return service.getByKodeTransaksi(kodeTransaksi);
    }

    // GET detail transaksi by barang
    @GetMapping("/barang/{idBarang}")
    public List<DetailTransaksi> getByBarang(@PathVariable String idBarang) {
        return service.getByIdBarang(idBarang);
    }

    // GET subtotal per item (with price calculation)
    @GetMapping("/{id}/subtotal")
    public SubtotalResponse getSubtotal(@PathVariable Long id) {
        return service.getSubtotal(id);
    }

    // GET total harga transaksi (all items)
    @GetMapping("/transaksi/{kodeTransaksi}/total")
    public TotalTransaksiResponse getTotal(@PathVariable String kodeTransaksi) {
        return service.getTotalByKodeTransaksi(kodeTransaksi);
    }

    // POST - create detail transaksi baru (auto reduce stock)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DetailTransaksi create(@RequestBody DetailTransaksi detail) {
        return service.save(detail);
    }

    // POST - create detail transaksi bulk (auto reduce stock)
    @PostMapping("/bulk")
    @ResponseStatus(HttpStatus.CREATED)
    public List<DetailTransaksi> createBulk(@RequestBody List<DetailTransaksi> detailList) {
        return service.saveBulk(detailList);
    }

    // PUT - edit/update detail transaksi (adjust stock)
    @PutMapping("/{id}")
    public DetailTransaksi update(@PathVariable Long id, @RequestBody DetailTransaksi detail) {
        return service.update(id, detail);
    }

    // DELETE - hapus multiple detail transaksi (restore stock)
    @DeleteMapping("/bulk")
    public void deleteBulk(@RequestBody List<Long> ids) {
        service.deleteBulk(ids);
    }

    // DELETE - hapus detail transaksi (restore stock)
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    // DELETE - hapus semua detail by transaksi (restore stock)
    @DeleteMapping("/transaksi/{kodeTransaksi}")
    public void deleteByTransaksi(@PathVariable String kodeTransaksi) {
        service.deleteByKodeTransaksi(kodeTransaksi);
    }
}

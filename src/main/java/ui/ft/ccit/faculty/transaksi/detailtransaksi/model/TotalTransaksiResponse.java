package ui.ft.ccit.faculty.transaksi.detailtransaksi.model;

import java.util.List;

/**
 * DTO untuk response total harga transaksi
 */
public class TotalTransaksiResponse {

    private String kodeTransaksi;
    private List<SubtotalResponse> items;
    private Double totalHarga;
    private Integer totalItems;
    private Integer totalQty;

    public TotalTransaksiResponse() {
    }

    public TotalTransaksiResponse(String kodeTransaksi, List<SubtotalResponse> items) {
        this.kodeTransaksi = kodeTransaksi;
        this.items = items;
        this.totalHarga = items.stream()
                .mapToDouble(SubtotalResponse::getSubtotal)
                .sum();
        this.totalItems = items.size();
        this.totalQty = items.stream()
                .mapToInt(i -> i.getJumlah().intValue())
                .sum();
    }

    // === GETTERS & SETTERS ===

    public String getKodeTransaksi() {
        return kodeTransaksi;
    }

    public void setKodeTransaksi(String kodeTransaksi) {
        this.kodeTransaksi = kodeTransaksi;
    }

    public List<SubtotalResponse> getItems() {
        return items;
    }

    public void setItems(List<SubtotalResponse> items) {
        this.items = items;
    }

    public Double getTotalHarga() {
        return totalHarga;
    }

    public void setTotalHarga(Double totalHarga) {
        this.totalHarga = totalHarga;
    }

    public Integer getTotalItems() {
        return totalItems;
    }

    public void setTotalItems(Integer totalItems) {
        this.totalItems = totalItems;
    }

    public Integer getTotalQty() {
        return totalQty;
    }

    public void setTotalQty(Integer totalQty) {
        this.totalQty = totalQty;
    }
}

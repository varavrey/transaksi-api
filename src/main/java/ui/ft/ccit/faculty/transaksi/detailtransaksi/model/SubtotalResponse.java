package ui.ft.ccit.faculty.transaksi.detailtransaksi.model;

/**
 * DTO untuk response subtotal per item detail transaksi
 */
public class SubtotalResponse {

    private Long detailId;
    private String kodeTransaksi;
    private String idBarang;
    private String namaBarang;
    private Short jumlah;
    private Double hargaSatuan;
    private Double persenLaba;
    private Double diskon;
    private Double hargaJual; // harga + laba - diskon
    private Double subtotal; // hargaJual * jumlah

    public SubtotalResponse() {
    }

    public SubtotalResponse(Long detailId, String kodeTransaksi, String idBarang,
            String namaBarang, Short jumlah, Double hargaSatuan,
            Double persenLaba, Double diskon) {
        this.detailId = detailId;
        this.kodeTransaksi = kodeTransaksi;
        this.idBarang = idBarang;
        this.namaBarang = namaBarang;
        this.jumlah = jumlah;
        this.hargaSatuan = hargaSatuan;
        this.persenLaba = persenLaba;
        this.diskon = diskon;

        // Kalkulasi harga jual: harga * (1 + laba%) * (1 - diskon%)
        this.hargaJual = hargaSatuan * (1 + persenLaba / 100) * (1 - diskon / 100);
        this.subtotal = this.hargaJual * jumlah;
    }

    // === GETTERS & SETTERS ===

    public Long getDetailId() {
        return detailId;
    }

    public void setDetailId(Long detailId) {
        this.detailId = detailId;
    }

    public String getKodeTransaksi() {
        return kodeTransaksi;
    }

    public void setKodeTransaksi(String kodeTransaksi) {
        this.kodeTransaksi = kodeTransaksi;
    }

    public String getIdBarang() {
        return idBarang;
    }

    public void setIdBarang(String idBarang) {
        this.idBarang = idBarang;
    }

    public String getNamaBarang() {
        return namaBarang;
    }

    public void setNamaBarang(String namaBarang) {
        this.namaBarang = namaBarang;
    }

    public Short getJumlah() {
        return jumlah;
    }

    public void setJumlah(Short jumlah) {
        this.jumlah = jumlah;
    }

    public Double getHargaSatuan() {
        return hargaSatuan;
    }

    public void setHargaSatuan(Double hargaSatuan) {
        this.hargaSatuan = hargaSatuan;
    }

    public Double getPersenLaba() {
        return persenLaba;
    }

    public void setPersenLaba(Double persenLaba) {
        this.persenLaba = persenLaba;
    }

    public Double getDiskon() {
        return diskon;
    }

    public void setDiskon(Double diskon) {
        this.diskon = diskon;
    }

    public Double getHargaJual() {
        return hargaJual;
    }

    public void setHargaJual(Double hargaJual) {
        this.hargaJual = hargaJual;
    }

    public Double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(Double subtotal) {
        this.subtotal = subtotal;
    }
}

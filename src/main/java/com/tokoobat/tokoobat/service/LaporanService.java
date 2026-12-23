package com.tokoobat.tokoobat.service;

import com.tokoobat.tokoobat.dto.LaporanLabaDto;
import com.tokoobat.tokoobat.dto.LaporanPembelianDto;
import com.tokoobat.tokoobat.dto.LaporanPenjualanDto;
import com.tokoobat.tokoobat.dto.LaporanStokDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class LaporanService {

    private final JdbcTemplate jdbcTemplate;

    // Constructor injection JdbcTemplate
    public LaporanService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // 1. Membaca view v_laporan_penjualan dengan filter rentang tanggal
    public List<LaporanPenjualanDto> getLaporanPenjualan(LocalDate tglMulai, LocalDate tglSelesai) {
        StringBuilder sql = new StringBuilder(
                "SELECT no_faktur, tanggal_jual, nama_pelanggan, nama_obat, harga_satuan, jumlah, subtotal " +
                "FROM v_laporan_penjualan WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (tglMulai != null) {
            sql.append("AND tanggal_jual >= ? ");
            params.add(Date.valueOf(tglMulai));
        }
        if (tglSelesai != null) {
            sql.append("AND tanggal_jual <= ? ");
            params.add(Date.valueOf(tglSelesai));
        }
        sql.append("ORDER BY tanggal_jual DESC, no_faktur DESC");

        return jdbcTemplate.query(sql.toString(), (rs, rowNum) -> {
            LaporanPenjualanDto dto = new LaporanPenjualanDto();
            dto.setNoFaktur(rs.getString("no_faktur"));
            Date d = rs.getDate("tanggal_jual");
            dto.setTanggalJual(d != null ? d.toLocalDate() : null);
            dto.setNamaPelanggan(rs.getString("nama_pelanggan"));
            dto.setNamaObat(rs.getString("nama_obat"));
            dto.setHargaSatuan(rs.getBigDecimal("harga_satuan"));
            dto.setJumlah(rs.getInt("jumlah"));
            dto.setSubtotal(rs.getBigDecimal("subtotal"));
            return dto;
        }, params.toArray());
    }

    // 2. Membaca view v_laporan_pembelian dengan filter rentang tanggal
    public List<LaporanPembelianDto> getLaporanPembelian(LocalDate tglMulai, LocalDate tglSelesai) {
        StringBuilder sql = new StringBuilder(
                "SELECT no_faktur_beli, tanggal_beli, nama_supplier, nama_obat, harga_beli, jumlah, subtotal, tgl_kadaluarsa " +
                "FROM v_laporan_pembelian WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (tglMulai != null) {
            sql.append("AND tanggal_beli >= ? ");
            params.add(Date.valueOf(tglMulai));
        }
        if (tglSelesai != null) {
            sql.append("AND tanggal_beli <= ? ");
            params.add(Date.valueOf(tglSelesai));
        }
        sql.append("ORDER BY tanggal_beli DESC, no_faktur_beli DESC");

        return jdbcTemplate.query(sql.toString(), (rs, rowNum) -> {
            LaporanPembelianDto dto = new LaporanPembelianDto();
            dto.setNoFakturBeli(rs.getString("no_faktur_beli"));
            Date d = rs.getDate("tanggal_beli");
            dto.setTanggalBeli(d != null ? d.toLocalDate() : null);
            dto.setNamaSupplier(rs.getString("nama_supplier"));
            dto.setNamaObat(rs.getString("nama_obat"));
            dto.setHargaBeli(rs.getBigDecimal("harga_beli"));
            dto.setJumlah(rs.getInt("jumlah"));
            dto.setSubtotal(rs.getBigDecimal("subtotal"));
            Date exp = rs.getDate("tgl_kadaluarsa");
            dto.setTglKadaluarsa(exp != null ? exp.toLocalDate() : null);
            return dto;
        }, params.toArray());
    }

    // 3. Membaca view v_laporan_stok_kadaluarsa (bersumber dari pasokan_supplier per batch)
    public List<LaporanStokDto> getLaporanStok(String filter) {
        StringBuilder sql = new StringBuilder(
                "SELECT id_pasokan, id_obat, nama_obat, kategori, nama_supplier, no_batch, stok_tersedia, tgl_kadaluarsa, status_kadaluarsa " +
                "FROM v_laporan_stok_kadaluarsa WHERE 1=1 ");

        if ("kadaluarsa".equalsIgnoreCase(filter)) {
            sql.append("AND tgl_kadaluarsa <= CURDATE() ");
        } else if ("90hari".equalsIgnoreCase(filter)) {
            sql.append("AND tgl_kadaluarsa > CURDATE() AND tgl_kadaluarsa <= DATE_ADD(CURDATE(), INTERVAL 90 DAY) ");
        }
        sql.append("ORDER BY tgl_kadaluarsa ASC, nama_obat ASC");

        return jdbcTemplate.query(sql.toString(), (rs, rowNum) -> {
            LaporanStokDto dto = new LaporanStokDto();
            dto.setIdPasokan(rs.getString("id_pasokan"));
            dto.setIdObat(rs.getString("id_obat"));
            dto.setNamaObat(rs.getString("nama_obat"));
            dto.setKategori(rs.getString("kategori"));
            dto.setNamaSupplier(rs.getString("nama_supplier"));
            dto.setNoBatch(rs.getString("no_batch"));
            dto.setStokTersedia(rs.getInt("stok_tersedia"));
            Date d = rs.getDate("tgl_kadaluarsa");
            dto.setTglKadaluarsa(d != null ? d.toLocalDate() : null);
            dto.setStatusKadaluarsa(rs.getString("status_kadaluarsa"));
            return dto;
        });
    }

    // 4. Membaca view v_laporan_laba dengan filter rentang tanggal
    public List<LaporanLabaDto> getLaporanLaba(LocalDate tglMulai, LocalDate tglSelesai) {
        StringBuilder sql = new StringBuilder(
                "SELECT no_faktur, tanggal, nama_obat, jumlah_terjual, total_pendapatan, total_modal_hpp, laba_bersih " +
                "FROM v_laporan_laba WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (tglMulai != null) {
            sql.append("AND tanggal >= ? ");
            params.add(Date.valueOf(tglMulai));
        }
        if (tglSelesai != null) {
            sql.append("AND tanggal <= ? ");
            params.add(Date.valueOf(tglSelesai));
        }
        sql.append("ORDER BY tanggal DESC, no_faktur DESC");

        return jdbcTemplate.query(sql.toString(), (rs, rowNum) -> {
            LaporanLabaDto dto = new LaporanLabaDto();
            dto.setNoFaktur(rs.getString("no_faktur"));
            Date d = rs.getDate("tanggal");
            dto.setTanggal(d != null ? d.toLocalDate() : null);
            dto.setNamaObat(rs.getString("nama_obat"));
            dto.setJumlahTerjual(rs.getInt("jumlah_terjual"));
            dto.setTotalPendapatan(rs.getBigDecimal("total_pendapatan"));
            dto.setTotalModalHpp(rs.getBigDecimal("total_modal_hpp"));
            dto.setLabaBersih(rs.getBigDecimal("laba_bersih"));
            return dto;
        }, params.toArray());
    }
}

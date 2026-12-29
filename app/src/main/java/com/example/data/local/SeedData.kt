package com.example.data.local

object SeedData {

    val defaultConfig: List<ConfigEntity> = listOf(
        ConfigEntity("pemkab", "PEMERINTAH KABUPATEN BOJONEGORO"),
        ConfigEntity("kecamatan", "KECAMATAN TAMBAKREJO"),
        ConfigEntity("desa", "DESA DOLOKGEDE"),
        ConfigEntity("alamat_kantor", "Jl. Raya Desa Dolokgede, Kecamatan Tambakrejo, Kabupaten Bojonegoro"),
        ConfigEntity("kode_pos", "62166"),
        ConfigEntity("tahun_anggaran", "2027"),
        ConfigEntity("kades_nama", "Nunuk Sri Rahayu"),
        ConfigEntity("sekdes_nama", "Rudik Krisdianto"),
        ConfigEntity("bendahara_nama", "Sugiyanto"),
        ConfigEntity("camat_nama", "Kasmari, S.STP"),
        ConfigEntity("camat_pangkat", "Pembina Tingkat I"),
        ConfigEntity("camat_nip", "19781120 199912 1 001"),
        ConfigEntity("tempat_ttd", "Penari"),
        ConfigEntity("prefix_nomor_surat", "020/"),
        ConfigEntity("perdes_apbdes", "Nomor 06 Tahun 2026"),
        ConfigEntity("apps_script_url", ""),
        ConfigEntity("ppn_persen", "11")
    )

    val defaultUsers: List<UserEntity> = listOf(
        UserEntity("USR-01", "sekdes", "1234", "Rudik Krisdianto", "Sekretaris Desa (Verifikator)", "Admin"),
        UserEntity("USR-02", "bendahara", "1234", "Sugiyanto", "Bendahara Desa", "Bendahara"),
        UserEntity("USR-03", "kades", "1234", "Nunuk Sri Rahayu", "Kepala Desa (PKPKD)", "Kades"),
        UserEntity("USR-04", "bambang", "1111", "BAMBANG TRIONO", "Kaur TU & Umum (PKA)", "PKA"),
        UserEntity("USR-05", "efendik", "2222", "NUR EFENDIK", "Kasi Kesejahteraan (PKA)", "PKA"),
        UserEntity("USR-06", "irna", "3333", "IRNA AYU K", "Kasi Pelayanan (PKA)", "PKA"),
        UserEntity("USR-07", "ali", "4444", "ALI ROHMAD", "Kasi Pemerintahan (PKA)", "PKA"),
        UserEntity("USR-08", "miftakul", "5555", "MIFTAKUL HUDA", "Kaur Perencanaan (PKA)", "PKA")
    )

    /**
     * All 85 exact line items from uploaded A1 PDF:
     * DAFTAR LENGKAP RAB PER KEGIATAN (SEMUA PKA)
     * Pemerintah Desa Dolokgede - Kecamatan Tambakrejo - TA 2027
     * Exact Total: Rp 1.760.912.400,00
     */
    val masterRab2027: List<MasterRabEntity> = listOf(
        // ================= BAMBANG TRIONO (Page 1) =================
        rab("RAB-001", "BAMBANG TRIONO", "1.1.01", "Penyediaan Penghasilan Tetap dan Tunjangan Kepala Desa", "5.1.1.01", "PENGHASILAN TETAP KEPALA DESA", "ADD", 12.0, "BULAN", 4_500_000, 54_000_000, "Honor"),
        rab("RAB-002", "BAMBANG TRIONO", "1.1.01", "Penyediaan Penghasilan Tetap dan Tunjangan Kepala Desa", "5.1.1.02", "TUNJANGAN KEPALA DESA", "ADD", 12.0, "BULAN", 850_000, 10_200_000, "Honor"),
        rab("RAB-003", "BAMBANG TRIONO", "1.1.02", "Penyediaan Penghasilan Tetap dan Tunjangan Perangkat Desa", "5.1.2.01", "PENGHASILAN TETAP SEKDES", "ADD", 12.0, "BULAN", 3_375_000, 40_500_000, "Honor"),
        rab("RAB-004", "BAMBANG TRIONO", "1.1.02", "Penyediaan Penghasilan Tetap dan Tunjangan Perangkat Desa", "5.1.2.01", "PENGHASILAN TETAP KASI PEMERINTAHAN", "ADD", 12.0, "BULAN", 2_700_000, 32_400_000, "Honor"),
        rab("RAB-005", "BAMBANG TRIONO", "1.1.02", "Penyediaan Penghasilan Tetap dan Tunjangan Perangkat Desa", "5.1.2.01", "PENGHASILAN TETAP KASI PELAYANAN", "ADD", 12.0, "BULAN", 2_700_000, 32_400_000, "Honor"),
        rab("RAB-006", "BAMBANG TRIONO", "1.1.02", "Penyediaan Penghasilan Tetap dan Tunjangan Perangkat Desa", "5.1.2.01", "PENGHASILAN TETAP KAUR KESEJAHTERAAN", "ADD", 12.0, "BULAN", 2_700_000, 32_400_000, "Honor"),
        rab("RAB-007", "BAMBANG TRIONO", "1.1.02", "Penyediaan Penghasilan Tetap dan Tunjangan Perangkat Desa", "5.1.2.01", "PENGHASILAN TETAP KAUR KEUANGAN", "ADD", 12.0, "BULAN", 2_700_000, 32_400_000, "Honor"),
        rab("RAB-008", "BAMBANG TRIONO", "1.1.02", "Penyediaan Penghasilan Tetap dan Tunjangan Perangkat Desa", "5.1.2.01", "PENGHASILAN TETAP KAUR TU DAN UMUM", "ADD", 12.0, "BULAN", 2_700_000, 32_400_000, "Honor"),
        rab("RAB-009", "BAMBANG TRIONO", "1.1.02", "Penyediaan Penghasilan Tetap dan Tunjangan Perangkat Desa", "5.1.2.01", "PENGHASILAN TETAP KAUR PERENCANAAN", "ADD", 12.0, "BULAN", 2_700_000, 32_400_000, "Honor"),
        rab("RAB-010", "BAMBANG TRIONO", "1.1.02", "Penyediaan Penghasilan Tetap dan Tunjangan Perangkat Desa", "5.1.2.01", "PENGHASILAN TETAP KEPALA DUSUN DOLOKGEDE", "ADD", 12.0, "BULAN", 2_700_000, 32_400_000, "Honor"),
        rab("RAB-011", "BAMBANG TRIONO", "1.1.02", "Penyediaan Penghasilan Tetap dan Tunjangan Perangkat Desa", "5.1.2.01", "PENGHASILAN TETAP KEPALA DUSUN KULUHAN", "ADD", 12.0, "BULAN", 2_700_000, 32_400_000, "Honor"),
        rab("RAB-012", "BAMBANG TRIONO", "1.1.02", "Penyediaan Penghasilan Tetap dan Tunjangan Perangkat Desa", "5.1.2.02", "TUNJANGAN SEKDES", "ADD", 12.0, "BULAN", 500_000, 6_000_000, "Honor"),
        rab("RAB-013", "BAMBANG TRIONO", "1.1.02", "Penyediaan Penghasilan Tetap dan Tunjangan Perangkat Desa", "5.1.2.02", "TUNJANGAN KASI PEMERINTAHAN", "ADD", 12.0, "BULAN", 350_000, 4_200_000, "Honor"),
        rab("RAB-014", "BAMBANG TRIONO", "1.1.02", "Penyediaan Penghasilan Tetap dan Tunjangan Perangkat Desa", "5.1.2.02", "TUNJANGAN KASI PELAYANAN", "ADD", 12.0, "BULAN", 350_000, 4_200_000, "Honor"),
        rab("RAB-015", "BAMBANG TRIONO", "1.1.02", "Penyediaan Penghasilan Tetap dan Tunjangan Perangkat Desa", "5.1.2.02", "TUNJANGAN KAUR KEUANGAN", "ADD", 12.0, "BULAN", 350_000, 4_200_000, "Honor"),
        rab("RAB-016", "BAMBANG TRIONO", "1.1.02", "Penyediaan Penghasilan Tetap dan Tunjangan Perangkat Desa", "5.1.2.02", "TUNJANGAN KAUR TU DAN UMUM", "ADD", 12.0, "BULAN", 350_000, 4_200_000, "Honor"),
        rab("RAB-017", "BAMBANG TRIONO", "1.1.02", "Penyediaan Penghasilan Tetap dan Tunjangan Perangkat Desa", "5.1.2.02", "TUNJANGAN KAUR PERENCANAAN", "ADD", 12.0, "BULAN", 350_000, 4_200_000, "Honor"),
        rab("RAB-018", "BAMBANG TRIONO", "1.1.02", "Penyediaan Penghasilan Tetap dan Tunjangan Perangkat Desa", "5.1.2.02", "TUNJANGAN KASUN DOLOKGEDE", "ADD", 12.0, "BULAN", 350_000, 4_200_000, "Honor"),
        rab("RAB-019", "BAMBANG TRIONO", "1.1.02", "Penyediaan Penghasilan Tetap dan Tunjangan Perangkat Desa", "5.1.2.02", "TUNJANGAN KASUN KULUHAN", "ADD", 12.0, "BULAN", 350_000, 4_200_000, "Honor"),
        rab("RAB-020", "BAMBANG TRIONO", "1.1.02", "Penyediaan Penghasilan Tetap dan Tunjangan Perangkat Desa", "5.1.2.02", "TUNJANGAN KASI KESEJAHTERAAN", "ADD", 12.0, "BULAN", 350_000, 4_200_000, "Honor"),
        rab("RAB-021", "BAMBANG TRIONO", "1.1.03", "Penyediaan Jaminan Sosial bagi Kepala Desa dan Perangkat Desa", "5.1.3.01", "JAMINAN KESEHATAN KEPALA DESA", "ADD", 1.0, "TAHUN", 540_000, 540_000, "Jasa"),
        rab("RAB-022", "BAMBANG TRIONO", "1.1.03", "Penyediaan Jaminan Sosial bagi Kepala Desa dan Perangkat Desa", "5.1.3.02", "JAMINAN KESEHATAN PERANGKAT DESA", "ADD", 1.0, "TAHUN", 2_997_000, 2_997_000, "Jasa"),
        // ================= BAMBANG TRIONO (Page 2) =================
        rab("RAB-023", "BAMBANG TRIONO", "1.1.04", "Penyediaan Operasional Pemerintah Desa (ATK, Honor PKPKD dan PPKD dll)", "5.2.1.01", "BELANJA ATK DAN BENDA POS", "ADD", 1.0, "TAHUN", 5_000_000, 5_000_000, "Barang"),
        rab("RAB-024", "BAMBANG TRIONO", "1.1.04", "Penyediaan Operasional Pemerintah Desa (ATK, Honor PKPKD dan PPKD dll)", "5.2.2.99", "BUNGA BANK", "DLL", 1.0, "LS", 1_200_000, 1_200_000, "Jasa"),
        rab("RAB-025", "BAMBANG TRIONO", "1.1.04", "Penyediaan Operasional Pemerintah Desa (ATK, Honor PKPKD dan PPKD dll)", "5.2.2.99", "ADMIN BANK", "DLL", 1.0, "LS", 800_000, 800_000, "Jasa"),
        rab("RAB-026", "BAMBANG TRIONO", "1.1.04", "Penyediaan Operasional Pemerintah Desa (ATK, Honor PKPKD dan PPKD dll)", "5.2.2.06", "HONOR PPKD", "PBH", 1.0, "TAHUN", 17_000_000, 17_000_000, "Honor"),
        rab("RAB-027", "BAMBANG TRIONO", "1.1.04", "Penyediaan Operasional Pemerintah Desa (ATK, Honor PKPKD dan PPKD dll)", "5.2.1.03", "MATRAI DAN PERLENGKAPAN KANTOR", "ADD", 1.0, "TAHUN", 1_650_000, 1_650_000, "Barang"),
        rab("RAB-028", "BAMBANG TRIONO", "1.1.04", "Penyediaan Operasional Pemerintah Desa (ATK, Honor PKPKD dan PPKD dll)", "5.2.1.03", "BELANJA PERLENGKAPAN RUMAH TANGGA KANTOR", "PBH", 1.0, "TAHUN", 5_000_000, 5_000_000, "Barang"),
        rab("RAB-029", "BAMBANG TRIONO", "1.1.05", "Penyediaan Tunjangan BPD", "5.1.4.01", "TUNJANGAN KEDUDUKAN BPD", "ADD", 1.0, "TAHUN", 26_100_000, 26_100_000, "Honor"),
        rab("RAB-030", "BAMBANG TRIONO", "1.1.06", "Penyediaan Operasional BPD (rapat, ATK, Makan Minum, Pakaian Seragam, Listrik dll)", "5.2.1.01", "BELANJA ATK BPD", "ADD", 1.0, "TAHUN", 3_100_000, 3_100_000, "Barang"),
        rab("RAB-031", "BAMBANG TRIONO", "1.1.07", "Penyediaan Insentif/Operasional RT/RW", "5.2.2.03", "INSENTIF RT RW", "ADD", 1.0, "TAHUN", 32_400_000, 32_400_000, "Honor"),
        rab("RAB-032", "BAMBANG TRIONO", "1.1.07", "Penyediaan Insentif/Operasional RT/RW", "5.2.2.03", "BKK RT RW", "PBK", 1.0, "TAHUN", 43_200_000, 43_200_000, "Honor"),
        rab("RAB-033", "BAMBANG TRIONO", "1.1.91", "Pemberian Penghargaan Purna Tugas Kepala Desa dan Perangkat Desa", "5.1.2.99", "PURNA TUGAS KEPALA DESA", "ADD", 3.0, "BULAN", 4_500_000, 13_500_000, "Honor"),
        rab("RAB-034", "BAMBANG TRIONO", "1.1.92", "Penyediaan Tambahan Tunjangan Kepala Desa Perangkat Desa", "5.1.1.99", "TAMBAHAN PENGHASILAN KEPALA DESA", "PAD", 1.0, "LS", 19_702_000, 19_702_000, "Honor"),
        rab("RAB-035", "BAMBANG TRIONO", "1.1.92", "Penyediaan Tambahan Tunjangan Kepala Desa Perangkat Desa", "5.1.2.99", "TAMBAHAN PENGHASILAN PERANGKAT DESA", "PAD", 1.0, "TAHUN", 54_216_000, 54_216_000, "Honor"),
        rab("RAB-036", "BAMBANG TRIONO", "1.1.92", "Penyediaan Tambahan Tunjangan Kepala Desa Perangkat Desa", "5.1.2.99", "GAJI KE 13 PERANGKAT DESA", "PBH", 1.0, "TAHUN", 27_175_000, 27_175_000, "Honor"),
        rab("RAB-037", "BAMBANG TRIONO", "1.1.92", "Penyediaan Tambahan Tunjangan Kepala Desa Perangkat Desa", "5.1.1.99", "GAJI KE 13 KEPALA DESA", "PBH", 1.0, "TAHUN", 4_500_000, 4_500_000, "Honor"),
        rab("RAB-038", "BAMBANG TRIONO", "1.1.92", "Penyediaan Tambahan Tunjangan Kepala Desa Perangkat Desa", "5.1.1.90", "THR KEPALA DESA", "ADD", 1.0, "TAHUN", 4_500_000, 4_500_000, "Honor"),
        rab("RAB-039", "BAMBANG TRIONO", "1.1.92", "Penyediaan Tambahan Tunjangan Kepala Desa Perangkat Desa", "5.1.2.90", "THR PERANGKAT DESA", "ADD", 1.0, "TAHUN", 27_175_000, 27_175_000, "Honor"),
        rab("RAB-040", "BAMBANG TRIONO", "1.1.93", "Penyediaan Penghasilan Staf Pemerintah Desa", "5.2.2.02", "HONOR OPERATOR SISKEUDES", "ADD", 12.0, "BULAN", 1_500_000, 18_000_000, "Honor"),
        rab("RAB-041", "BAMBANG TRIONO", "1.1.93", "Penyediaan Penghasilan Staf Pemerintah Desa", "5.2.2.02", "HONOR OPERATOR SIAP DESA", "ADD", 12.0, "BULAN", 1_200_000, 14_400_000, "Honor"),
        rab("RAB-042", "BAMBANG TRIONO", "1.1.93", "Penyediaan Penghasilan Staf Pemerintah Desa", "5.2.2.02", "HONOR OPERATOR SIKSNG", "ADD", 12.0, "BULAN", 300_000, 3_600_000, "Honor"),
        rab("RAB-043", "BAMBANG TRIONO", "1.1.93", "Penyediaan Penghasilan Staf Pemerintah Desa", "5.2.2.02", "HONOR OPERATOR PANAH SRIKANDI", "ADD", 12.0, "BULAN", 600_000, 7_200_000, "Honor"),
        rab("RAB-044", "BAMBANG TRIONO", "1.1.93", "Penyediaan Penghasilan Staf Pemerintah Desa", "5.2.2.03", "HONOR STAF DESA", "ADD", 12.0, "BULAN", 1_200_000, 14_400_000, "Honor"),
        rab("RAB-045", "BAMBANG TRIONO", "1.1.93", "Penyediaan Penghasilan Staf Pemerintah Desa", "5.2.2.03", "INSENTIF PETUGAS KEBERSIHAN DESA", "ADD", 12.0, "BULAN", 300_000, 3_600_000, "Honor"),
        rab("RAB-046", "BAMBANG TRIONO", "1.1.94", "Penyediaan BPJS Ketenagakerjaan bagi Kepala Desa dan Perangkat Desa", "5.1.3.04", "JAMINAN SOSIAL KETENAGAKERJAAN PERANGKAT", "PAD", 1.0, "TAHUN", 27_000_000, 27_000_000, "Jasa"),
        rab("RAB-047", "BAMBANG TRIONO", "1.1.95", "Jasa Pungut dan Distribusi SPPT PBB", "5.2.2.01", "JASA PUNGUT SPPT PBB", "PBK", 1.0, "TAHUN", 2_575_500, 2_575_500, "Jasa"),
        rab("RAB-048", "BAMBANG TRIONO", "1.1.97", "Penyediaan Tunjangan Purnatugas BPD", "5.1.4.02", "PURNA TUGAS BPD", "ADD", 1.0, "TAHUN", 6_525_000, 6_525_000, "Honor"),
        rab("RAB-049", "BAMBANG TRIONO", "1.2.01", "Penyediaan Sarana (Aset Tetap) Perkantoran/Pemerintahan", "5.3.4.02", "UPAH TENAGA KERJA (REHAB KANTOR DESA)", "PAD", 1.0, "LS", 6_000_000, 6_000_000, "Modal"),
        rab("RAB-050", "BAMBANG TRIONO", "1.2.01", "Penyediaan Sarana (Aset Tetap) Perkantoran/Pemerintahan", "5.3.4.03", "BAHAN BAKU MATERIAL (REHAB KANTOR DESA)", "PAD", 1.0, "LS", 17_000_000, 17_000_000, "Modal"),
        // ================= BAMBANG TRIONO (Page 3) =================
        rab("RAB-051", "BAMBANG TRIONO", "1.3.02", "Penyusunan, Pendataan, dan Pemutakhiran Profil Desa", "5.2.2.01", "PEMUTAKHIRAN PROFIL DESA", "DDS", 1.0, "LS", 3_000_000, 3_000_000, "Jasa"),
        rab("RAB-052", "BAMBANG TRIONO", "1.4.01", "Penyelenggaraan Musyawarah Perencanaan Desa/Pembahasan APBDes (Reguler)", "5.2.1.06", "MAMIN MUSDES", "ADD", 1.0, "LS", 7_000_000, 7_000_000, "Barang"),
        rab("RAB-053", "BAMBANG TRIONO", "1.4.02", "Penyelenggaraan Musyawarah Desa Lainnya (Musdus, rembug desa Non Reguler)", "5.2.1.06", "BELANJA MAMIN", "ADD", 1.0, "LS", 1_900_000, 1_900_000, "Barang"),
        rab("RAB-054", "BAMBANG TRIONO", "1.4.03", "Penyusunan Dokumen Perencanaan Desa (RPJMDesa/RKPDesa dll)", "5.2.1.06", "BELANJA MAMIN", "ADD", 1.0, "LS", 3_200_000, 3_200_000, "Barang"),
        rab("RAB-055", "BAMBANG TRIONO", "1.4.04", "Penyusunan Dokumen Keuangan Desa (APBDes, APBDes Perubahan, LPJ dll)", "5.2.1.01", "BELANJA KERTAS DAN KONSUMSI", "ADD", 1.0, "LS", 1_200_000, 1_200_000, "Barang"),
        rab("RAB-056", "BAMBANG TRIONO", "1.4.10", "Dukungan & Sosialisasi Pelaksanaan Pilkades, Pemilihan Ka. Kewilayahan & BPD", "5.2.2.01", "PENYELENGGARAAN PENJARINGAN BPD", "ADD", 1.0, "LS", 8_000_000, 8_000_000, "Jasa"),
        rab("RAB-057", "BAMBANG TRIONO", "1.4.10", "Dukungan & Sosialisasi Pelaksanaan Pilkades, Pemilihan Ka. Kewilayahan & BPD", "5.2.1.01", "PERLENGKAPAN PEMILIHAN KEPALA DESA", "PBK", 1.0, "LS", 101_140_000, 101_140_000, "Barang"),
        rab("RAB-058", "BAMBANG TRIONO", "1.4.10", "Dukungan & Sosialisasi Pelaksanaan Pilkades, Pemilihan Ka. Kewilayahan & BPD", "5.2.2.01", "HONOR TIMLAK (PENDAMPINGAN PILKADES)", "ADD", 1.0, "LS", 10_000_000, 10_000_000, "Honor"),
        // ================= NUR EFENDIK (Page 3) =================
        rab("RAB-059", "NUR EFENDIK", "2.1.01", "Penyelenggaraan PAUD/TK/TPA/TKA/TPQ/Madrasah Non-Formal Milik Desa", "5.2.2.03", "HONOR PAUD", "DDS", 1.0, "TAHUN", 10_800_000, 10_800_000, "Honor"),
        rab("RAB-060", "NUR EFENDIK", "2.1.01", "Penyelenggaraan PAUD/TK/TPA/TKA/TPQ/Madrasah Non-Formal Milik Desa", "5.2.2.03", "HONOR TK", "DDS", 1.0, "TAHUN", 7_200_000, 7_200_000, "Honor"),
        rab("RAB-061", "NUR EFENDIK", "2.1.01", "Penyelenggaraan PAUD/TK/TPA/TKA/TPQ/Madrasah Non-Formal Milik Desa", "5.2.2.03", "HONOR GURU NGAJI", "DDS", 1.0, "TAHUN", 14_400_000, 14_400_000, "Honor"),
        rab("RAB-062", "NUR EFENDIK", "2.3.04", "Pemeliharaan Jembatan Desa", "5.3.4.03", "MATERIAL (REHAB JEMBATAN DESA)", "PBK", 1.0, "LS", 250_000_000, 250_000_000, "Modal"),
        rab("RAB-063", "NUR EFENDIK", "2.3.04", "Pemeliharaan Jembatan Desa", "5.3.5.02", "UPAH PEKERJA (REHAB JEMBATAN DESA)", "PBK", 1.0, "LS", 50_000_000, 50_000_000, "Modal"),
        rab("RAB-064", "NUR EFENDIK", "2.3.04", "Pemeliharaan Jembatan Desa", "5.2.2.01", "HONOR TIMLAK (PENDAMPINGAN REHAB JEMBATAN)", "ADD", 1.0, "LS", 10_000_000, 10_000_000, "Honor"),
        rab("RAB-065", "NUR EFENDIK", "2.3.10", "Pembangunan/Rehabilitasi/Peningkatan/Pengerasan Jalan Desa", "5.3.5.03", "BAHAN MATERIAL (PEMBANGUNAN JALAN COR RT 11)", "DDS", 1.0, "LS", 98_538_000, 98_538_000, "Modal"),
        rab("RAB-066", "NUR EFENDIK", "2.3.10", "Pembangunan/Rehabilitasi/Peningkatan/Pengerasan Jalan Desa", "5.3.5.03", "BELANJA MATERIAL (PEMBANGUNAN JALAN COR RT 11)", "ADD", 1.0, "LS", 83_754_400, 83_754_400, "Modal"),
        rab("RAB-067", "NUR EFENDIK", "2.4.02", "Pemeliharaan Sumur Resapan Milik Desa", "5.3.4.03", "BELANJA MATERIAL (PEMBANGUNAN SUMUR RESAPAN)", "DDS", 1.0, "LS", 6_000_000, 6_000_000, "Modal"),
        rab("RAB-068", "NUR EFENDIK", "2.6.02", "Penyelenggaraan Informasi Publik Desa (Poster, Baliho Dll)", "5.2.1.08", "BELANJA PERCETAKAN (POSTER BALIHO TRANSPARANSI)", "DDS", 1.0, "LS", 3_500_000, 3_500_000, "Barang"),
        rab("RAB-069", "NUR EFENDIK", "2.6.02", "Penyelenggaraan Informasi Publik Desa (Poster, Baliho Dll)", "5.2.4.02", "PEMBAYARAN WIFI KANTOR DESA", "DDS", 1.0, "LS", 5_000_000, 5_000_000, "Jasa"),
        // ================= IRNA AYU K (Page 3) =================
        rab("RAB-070", "IRNA AYU K", "2.2.01", "Penyelenggaraan Pos Kesehatan Desa/Polindes Milik Desa", "5.2.1.10", "BELANJA OBAT UNTUK MASYARAKAT", "DDS", 1.0, "TAHUN", 16_000_000, 16_000_000, "Barang"),
        rab("RAB-071", "IRNA AYU K", "2.2.02", "Penyelenggaraan Posyandu (Mkn Tambahan, Kls Bumil, Lansia, Insentif)", "5.2.1.06", "BELANJA MAMIN (PMT LANSIA, IBU HAMIL, BALITA)", "DDS", 1.0, "TAHUN", 34_000_000, 34_000_000, "Barang"),
        rab("RAB-072", "IRNA AYU K", "2.2.02", "Penyelenggaraan Posyandu (Mkn Tambahan, Kls Bumil, Lansia, Insentif)", "5.2.2.03", "HONOR KADER POSYANDU", "DDS", 1.0, "TAHUN", 10_200_000, 10_200_000, "Honor"),
        rab("RAB-073", "IRNA AYU K", "2.2.04", "Penyelenggaraan Desa Siaga Kesehatan", "5.2.3.01", "PEMBELIAN BBM (OPERASIONAL MOBIL SIAGA)", "DDS", 1.0, "TAHUN", 9_600_000, 9_600_000, "Barang"),
        rab("RAB-074", "IRNA AYU K", "2.2.04", "Penyelenggaraan Desa Siaga Kesehatan", "5.2.2.03", "HONOR SOPIR SIAGA", "DDS", 1.0, "TAHUN", 6_000_000, 6_000_000, "Honor"),
        rab("RAB-075", "IRNA AYU K", "2.2.05", "Pembinaan Palang Merah Remaja (PMR) Tingkat Desa", "5.2.1.06", "BELANJA MAMIN (PMR)", "PAD", 1.0, "TAHUN", 3_000_000, 3_000_000, "Barang"),
        rab("RAB-076", "IRNA AYU K", "2.2.06", "Pengasuhan Bersama atau Bina Keluarga Balita (BKB)", "5.2.2.03", "HONOR KADER STUNTING", "DDS", 1.0, "TAHUN", 600_000, 600_000, "Honor"),
        // ================= ALI ROHMAD (Page 4) =================
        rab("RAB-077", "ALI ROHMAD", "3.1.01", "Pengadaan/Penyelenggaraan Pos Keamanan Desa", "5.2.2.03", "HONOR LINMAS", "DDS", 1.0, "TAHUN", 24_300_000, 24_300_000, "Honor"),
        rab("RAB-078", "ALI ROHMAD", "3.1.01", "Pengadaan/Penyelenggaraan Pos Keamanan Desa", "5.2.2.03", "BKK LINMAS", "PBK", 1.0, "LS", 76_800_000, 76_800_000, "Honor"),
        rab("RAB-079", "ALI ROHMAD", "3.1.01", "Pengadaan/Penyelenggaraan Pos Keamanan Desa", "5.2.1.06", "BELANJA MAMIN (PENINGKATAN KAPASITAS LINMAS)", "DDS", 1.0, "LS", 15_000_000, 15_000_000, "Barang"),
        rab("RAB-080", "ALI ROHMAD", "3.2.03", "Penyelenggaraan Festival Kesenian, Adat/Kebudayaan, dan Keagamaan", "5.2.1.08", "BELANJA PERLENGKAPAN (PERINGATAN HUT KEMERDEKAAN)", "DDS", 1.0, "LS", 15_000_000, 15_000_000, "Barang"),
        rab("RAB-081", "ALI ROHMAD", "3.2.03", "Penyelenggaraan Festival Kesenian, Adat/Kebudayaan, dan Keagamaan", "5.2.1.09", "BELANJA PERLENGKAPAN (SERAGAM/ATRIBUT HUT RI)", "PAD", 1.0, "LS", 5_000_000, 5_000_000, "Barang"),
        rab("RAB-082", "ALI ROHMAD", "3.3.06", "Pembinaan Karangtaruna/Klub Kepemudaan/Olahraga Tingkat Desa", "5.2.1.01", "BELANJA PERLENGKAPAN (KARANGTARUNA DESA)", "PAD", 1.0, "LS", 4_382_000, 4_382_000, "Barang"),
        rab("RAB-083", "ALI ROHMAD", "3.3.06", "Pembinaan Karangtaruna/Klub Kepemudaan/Olahraga Tingkat Desa", "5.2.1.08", "OPERASIONAL KARANGTARUNA", "PBH", 1.0, "LS", 32_042_500, 32_042_500, "Barang"),
        rab("RAB-084", "ALI ROHMAD", "3.4.03", "Pembinaan PKK", "5.2.1.01", "BELANJA ATK (OPERASIONAL PKK)", "DDS", 1.0, "TAHUN", 10_000_000, 10_000_000, "Barang"),
        // ================= MIFTAKUL HUDA (Page 4) =================
        rab("RAB-085", "MIFTAKUL HUDA", "5.3.00", "Penanganan Keadaan Mendesak", "5.4.1.01", "BLT DANA DESA", "DDS", 1.0, "TAHUN", 10_800_000, 10_800_000, "Jasa")
    )

    private fun rab(
        id: String, pka: String, kodeKeg: String, namaKegiatan: String,
        kodeRek: String, uraian: String, sumberDana: String,
        vol: Double, satuan: String, hargaSatuan: Long, jumlah: Long, jenis: String
    ) = MasterRabEntity(
        idRab = id, tahunAnggaran = 2027, pka = pka, kodeKeg = kodeKeg,
        namaKegiatan = namaKegiatan, kodeRek = kodeRek, uraianItem = uraian,
        sumberDana = sumberDana, vol = vol, satuan = satuan,
        hargaSatuan = hargaSatuan, jumlahPagu = jumlah, jenisBelanja = jenis
    )

    fun defaultTermin(rabList: List<MasterRabEntity>): List<SumberDanaTerminEntity> {
        val bySumber = rabList.groupBy { it.sumberDana }.mapValues { e -> e.value.sumOf { it.jumlahPagu } }
        val result = mutableListOf<SumberDanaTerminEntity>()
        bySumber.forEach { (sumber, pagu) ->
            when (sumber) {
                "DDS" -> {
                    val t1 = (pagu * 0.40).toLong()
                    val t2 = (pagu * 0.40).toLong()
                    val t3 = pagu - t1 - t2
                    result += SumberDanaTerminEntity("TRM-DDS-1", 2027, "DDS", "Termin 1 (40%)", 40.0, t1, "Aktif", "2027-01-15", "2027-04-30")
                    result += SumberDanaTerminEntity("TRM-DDS-2", 2027, "DDS", "Termin 2 (40%)", 40.0, t2, "Draft", "2027-05-01", "2027-08-31")
                    result += SumberDanaTerminEntity("TRM-DDS-3", 2027, "DDS", "Termin 3 (20%)", 20.0, t3, "Draft", "2027-09-01", "2027-12-15")
                }
                "ADD" -> {
                    val t1 = (pagu * 0.50).toLong()
                    val t2 = pagu - t1
                    result += SumberDanaTerminEntity("TRM-ADD-1", 2027, "ADD", "Tahap 1 (Semester I)", 50.0, t1, "Aktif", "2027-01-10", "2027-06-30")
                    result += SumberDanaTerminEntity("TRM-ADD-2", 2027, "ADD", "Tahap 2 (Semester II)", 50.0, t2, "Draft", "2027-07-01", "2027-12-20")
                }
                "PBK" -> {
                    val t1 = (pagu * 0.60).toLong()
                    val t2 = pagu - t1
                    result += SumberDanaTerminEntity("TRM-PBK-1", 2027, "PBK", "Termin 1 (60%)", 60.0, t1, "Aktif", "2027-03-01", "2027-07-31")
                    result += SumberDanaTerminEntity("TRM-PBK-2", 2027, "PBK", "Termin 2 (40%)", 40.0, t2, "Draft", "2027-08-01", "2027-12-15")
                }
                else -> {
                    result += SumberDanaTerminEntity("TRM-$sumber-1", 2027, sumber, "Termin 1 (100%)", 100.0, pagu, "Aktif", "2027-01-01", "2027-12-31")
                }
            }
        }
        return result
    }

    val defaultPencairan: List<PencairanRpdEntity> = listOf(
        PencairanRpdEntity(
            idPencairan = "PCR-2027-001",
            noRpd = "020/001/RPD-DDS/2027",
            tanggal = "2027-02-12",
            idTermin = "TRM-DDS-1",
            sumberDana = "DDS",
            pka = "NUR EFENDIK",
            kodeKeg = "2.3.10",
            namaKegiatan = "Pembangunan Jalan Cor RT 11",
            kodeRek = "5.3.5.03",
            uraian = "BAHAN MATERIAL (PEMBANGUNAN JALAN COR RT 11)",
            metodeCair = "Non-Tunai",
            bankTujuan = "Bank Jatim",
            noRekTujuan = "0232098711",
            namaPenerima = "CV Karya Mandiri Bojonegoro",
            pagu = 98_538_000,
            cairLalu = 0,
            permintaanSekarang = 59_122_000,
            jumlahSdSaatIni = 59_122_000,
            sisaDana = 39_416_000,
            statusVerifikasi = "Cair",
            catatan = "Pengadaan material cor tahap 1 selesai diverifikasi Sekdes",
            tahunAnggaran = 2027,
            synced = false
        ),
        PencairanRpdEntity(
            idPencairan = "PCR-2027-002",
            noRpd = "020/002/RPD-DDS/2027",
            tanggal = "2027-02-18",
            idTermin = "TRM-DDS-1",
            sumberDana = "DDS",
            pka = "IRNA AYU K",
            kodeKeg = "2.2.02",
            namaKegiatan = "Penyelenggaraan Posyandu",
            kodeRek = "5.2.1.06",
            uraian = "BELANJA MAMIN (PMT LANSIA, IBU HAMIL, BALITA)",
            metodeCair = "Tunai",
            pagu = 34_000_000,
            cairLalu = 0,
            permintaanSekarang = 17_000_000,
            jumlahSdSaatIni = 17_000_000,
            sisaDana = 17_000_000,
            statusVerifikasi = "Disetujui",
            catatan = "PMT Semester I siap dicairkan Bendahara",
            tahunAnggaran = 2027,
            synced = false
        ),
        PencairanRpdEntity(
            idPencairan = "PCR-2027-003",
            noRpd = "020/003/RPD-DDS/2027",
            tanggal = "2027-02-21",
            idTermin = "TRM-DDS-1",
            sumberDana = "DDS",
            pka = "ALI ROHMAD",
            kodeKeg = "3.1.01",
            namaKegiatan = "Pengadaan/Penyelenggaraan Pos Keamanan Desa",
            kodeRek = "5.2.2.03",
            uraian = "HONOR LINMAS",
            metodeCair = "Tunai",
            pagu = 24_300_000,
            cairLalu = 0,
            permintaanSekarang = 12_150_000,
            jumlahSdSaatIni = 12_150_000,
            sisaDana = 12_150_000,
            statusVerifikasi = "Diajukan",
            catatan = "Menunggu persetujuan Kepala Desa",
            tahunAnggaran = 2027,
            synced = false
        ),
        PencairanRpdEntity(
            idPencairan = "PCR-2027-004",
            noRpd = "020/004/RPD-ADD/2027",
            tanggal = "2027-01-28",
            idTermin = "TRM-ADD-1",
            sumberDana = "ADD",
            pka = "BAMBANG TRIONO",
            kodeKeg = "1.1.01",
            namaKegiatan = "Penghasilan Tetap & Tunjangan Kades",
            kodeRek = "5.1.1.01",
            uraian = "PENGHASILAN TETAP KEPALA DESA",
            metodeCair = "Non-Tunai",
            bankTujuan = "Bank Jatim",
            noRekTujuan = "0232011223",
            namaPenerima = "Nunuk Sri Rahayu",
            pagu = 54_000_000,
            cairLalu = 0,
            permintaanSekarang = 9_000_000,
            jumlahSdSaatIni = 9_000_000,
            sisaDana = 45_000_000,
            statusVerifikasi = "Cair",
            catatan = "Siltap Jan-Feb 2027 via CMS Bank Jatim",
            tahunAnggaran = 2027,
            synced = false
        )
    )

    val defaultSpjHeader: List<SpjHeaderEntity> = listOf(
        SpjHeaderEntity(
            idSpj = "SPJ-2027-001",
            idPencairan = "PCR-2027-001",
            pka = "NUR EFENDIK",
            pkaJabatan = "Kasi Kesejahteraan",
            namaKegiatan = "Pembangunan Jalan Cor RT 11",
            bidang = "Pelaksanaan Pembangunan Desa",
            lokasi = "RT.11 Dusun Dolokgede Desa Dolokgede",
            kodeRek = "5.3.5.03",
            sumberDana = "DDS",
            tahunAnggaran = 2027,
            noSuratDasar = "020/001/DD/2027",
            tglSurat = "2027-02-01",
            tglSurvei = "2027-02-03",
            tglPenawaran = "2027-02-05",
            tglEvaluasi = "2027-02-09",
            tglNegosiasi = "2027-02-10",
            tglSpk = "2027-02-11",
            tglSerahTerima = "2027-02-24",
            nilaiHps = 59_122_000,
            nilaiPenawaran = 58_690_000,
            nilaiNegosiasi = 58_690_000,
            ppnPersen = 11.0,
            penyediaTerpilih = "CV Karya Mandiri Bojonegoro",
            alamatPenyedia = "Jl. Raya Tambakrejo No. 18, Bojonegoro",
            direkturPenyedia = "H. Sutrisno",
            npwpPenyedia = "01.875.092.7.601-000",
            ketuaTpk = "Slamet Hariyanto",
            waktuPelaksanaanHari = 14,
            tglMulai = "2027-02-11",
            tglSelesai = "2027-02-24",
            noPerdesApbdes = "Nomor 06 Tahun 2026",
            statusSpj = "Lengkap",
            isOfflineDraft = true
        )
    )

    val defaultSpjItems: List<SpjItemEntity> = listOf(
        SpjItemEntity("ITM-001", "SPJ-2027-001", "Semen PC 40 kg", "SNI / Gresik", 360.0, "Zak", 50_000, 49_500, "Minggu II–IV Februari 2027"),
        SpjItemEntity("ITM-002", "SPJ-2027-001", "Pasir Pasang", "Lokal Kelas A", 45.0, "m3", 280_000, 275_000, "Minggu II–IV Februari 2027"),
        SpjItemEntity("ITM-003", "SPJ-2027-001", "Koral Split 2/3", "Batu Pecah Mesin", 58.0, "m3", 310_000, 305_000, "Minggu II–IV Februari 2027"),
        SpjItemEntity("ITM-004", "SPJ-2027-001", "Besi Wiremesh M6", "SNI", 18.0, "Lembar", 260_000, 255_000, "Minggu II–IV Februari 2027"),
        SpjItemEntity("ITM-005", "SPJ-2027-001", "Papan Bekisting & Kayu", "Lokal Kering", 1.0, "Ls", 3_500_000, 3_420_000, "Minggu II–IV Februari 2027"),
        SpjItemEntity("ITM-006", "SPJ-2027-001", "Papan Nama Kegiatan", "Frame Kayu Banner", 1.0, "Pkt", 180_000, 175_000, "Minggu II–IV Februari 2027")
    )

    val defaultSurvei: List<SpjSurveiHargaEntity> = listOf(
        SpjSurveiHargaEntity(
            idSurvei = "SRV-001",
            idSpj = "SPJ-2027-001",
            namaToko = "CV Karya Mandiri Bojonegoro",
            alamatToko = "Jl. Raya Tambakrejo No. 18, Bojonegoro",
            namaPemberiRef = "H. Sutrisno",
            npwpToko = "01.875.092.7.601-000",
            noPenawaran = "11/PH/KM/2027",
            totalHarga = 58_690_000,
            peringkat = 1,
            statusAdmin = "V",
            statusTeknis = "V",
            statusHarga = "V",
            keterangan = "Memenuhi syarat & harga terendah"
        ),
        SpjSurveiHargaEntity(
            idSurvei = "SRV-002",
            idSpj = "SPJ-2027-001",
            namaToko = "TB Sumber Rejeki Tambakrejo",
            alamatToko = "Desa Tambakrejo RT.04 RW.01",
            namaPemberiRef = "Ahmad Fauzi",
            npwpToko = "02.411.883.1.601-000",
            noPenawaran = "08/PH/SR/2027",
            totalHarga = 59_122_000,
            peringkat = 2,
            statusAdmin = "V",
            statusTeknis = "V",
            statusHarga = "V",
            keterangan = "Memenuhi syarat, harga di atas peringkat 1"
        ),
        SpjSurveiHargaEntity(
            idSurvei = "SRV-003",
            idSpj = "SPJ-2027-001",
            namaToko = "UD Berkah Jaya Material",
            alamatToko = "Desa Jawik RT.02 RW.02, Tambakrejo",
            namaPemberiRef = "Supriyanto",
            npwpToko = "03.229.104.5.601-000",
            noPenawaran = "04/PH/BJ/2027",
            totalHarga = 59_850_000,
            peringkat = 3,
            statusAdmin = "V",
            statusTeknis = "V",
            statusHarga = "X",
            keterangan = "Melebihi nilai HPS"
        )
    )

    val defaultEvaluasiTpk: List<SpjEvaluasiTpkEntity> = listOf(
        SpjEvaluasiTpkEntity("TPK-001", "SPJ-2027-001", "Slamet Hariyanto", "Ketua", "Memenuhi", "Memenuhi", "Wajar"),
        SpjEvaluasiTpkEntity("TPK-002", "SPJ-2027-001", "Dwi Santoso", "Sekretaris", "Memenuhi", "Memenuhi", "Wajar"),
        SpjEvaluasiTpkEntity("TPK-003", "SPJ-2027-001", "Suyono", "Anggota", "Memenuhi", "Memenuhi", "Wajar"),
        SpjEvaluasiTpkEntity("TPK-004", "SPJ-2027-001", "M. Ridwan", "Anggota", "Memenuhi", "Memenuhi", "Wajar"),
        SpjEvaluasiTpkEntity("TPK-005", "SPJ-2027-001", "Agus Pramono", "Anggota", "Memenuhi", "Memenuhi", "Wajar")
    )
}

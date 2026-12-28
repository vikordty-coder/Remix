package com.example.toon

/**
 * 15 kategori tema cerita dan 150 latar (10 latar per kategori)
 * untuk Studio Toon Sawah.
 */
object ToonThemePlaces {
    private data class Row(
        val id: String,
        val name: String,
        val ground: String,
        val horizon: String,
        val house: String,
        val bl: String,
        val sm: String,
        val safe: Boolean = false
    )

    val PLACES: List<PlaceSpec> = buildList {
        fun addCat(cat: String, items: List<Row>) {
            for (r in items) {
                add(
                    PlaceSpec(
                        id = r.id,
                        name = r.name,
                        category = cat,
                        ground = r.ground,
                        horizon = r.horizon,
                        defaultHouse = r.house,
                        backProps = if (r.bl.isBlank()) emptyList() else r.bl.split(" "),
                        sideProps = if (r.sm.isBlank()) emptyList() else r.sm.split(" "),
                        isSafe = r.safe
                    )
                )
            }
        }

        // 1. Petani
        addCat("Petani", listOf(
            Row("tm_petani_sawah", "Sawah", "sawah", "bukit", "gubuk", "orangsawah kelapa", "padi semak", true),
            Row("tm_petani_kebun_cabai", "Kebun Cabai", "kebun", "bukit", "gubuk", "pagar semak", "bunga pot", true),
            Row("tm_petani_ladang_jagung", "Ladang Jagung", "kebun", "desa", "gubuk", "orangsawah lumbung", "semak batu", true),
            Row("tm_petani_saung", "Saung", "sawah", "bukit", "saung", "kelapa pisang", "jerami tampah", true),
            Row("tm_petani_saluran_irigasi", "Saluran Irigasi", "sawah", "desa", "", "kelapa bambu", "batu semak", true),
            Row("tm_petani_lumbung_padi", "Lumbung Padi", "tanah", "desa", "gubuk", "lumbung jerami", "tampah peti", true),
            Row("tm_petani_kebun_semangka", "Kebun Semangka", "kebun", "bukit", "saung", "pagar pisang", "semak batu", true),
            Row("tm_petani_kandang_kambing", "Kandang Kambing", "tanah", "desa", "kandang_sapi", "kandang jerami", "palungan ember_air", true),
            Row("tm_petani_jalan_pematang", "Jalan Pematang", "sawah", "bukit", "", "kelapa orangsawah", "semak batu", true),
            Row("tm_petani_penggilingan_padi", "Penggilingan Padi", "tanah", "desa", "bata", "lumbung peti", "tampah drum", true)
        ))

        // 2. Maling
        addCat("Maling", listOf(
            Row("tm_maling_gang_sempit", "Gang Sempit", "aspal", "desa", "kontrakan", "lampu pagar", "drum jemuran", false),
            Row("tm_maling_teras_rumah", "Teras Rumah", "lantai", "desa", "teras_rumah", "pagar pot", "bangku motor", false),
            Row("tm_maling_pos_ronda", "Pos Ronda", "tanah", "desa", "pos_ronda", "lampu bambu", "bangku drum", false),
            Row("tm_maling_kebun_belakang", "Kebun Belakang", "kebun", "hutan", "bata", "pisang bambu", "semak pagar", false),
            Row("tm_maling_parkiran", "Parkiran", "aspal", "kota", "modern", "palang_parkir papan_parkir", "motor kerucut", false),
            Row("tm_maling_gudang", "Gudang", "lantai", "dinding", "bata", "peti rak drum", "drum peti", false),
            Row("tm_maling_atap_rumah", "Atap Rumah", "lantai", "desa", "atap", "antena_tv toren_air", "lampu", false),
            Row("tm_maling_kandang_ayam", "Kandang Ayam", "tanah", "desa", "kandang_ayam", "pagar jerami", "bulu_ayam ember_air", false),
            Row("tm_maling_dapur_malam", "Dapur Malam", "lantai", "dapur", "", "kompor kulkas rak_piring", "tabung_gas panci", false),
            Row("tm_maling_jemuran", "Jemuran", "tanah", "desa", "bata", "jemuran pagar", "ember_air pot", false)
        ))

        // 3. Julid
        addCat("Julid", listOf(
            Row("tm_julid_tukang_sayur", "Tukang Sayur", "aspal", "desa", "warung", "kios payung", "peti ember_air", true),
            Row("tm_julid_teras_tetangga", "Teras Tetangga", "lantai", "desa", "teras_rumah", "pot bunga", "bangku meja", true),
            Row("tm_julid_warung_kopi", "Warung Kopi", "tanah", "desa", "warkop", "meja gelas_teh", "bangku motor", true),
            Row("tm_julid_arisan", "Arisan", "lantai", "dinding", "modern", "sofa meja", "dispenser gelas_teh", true),
            Row("tm_julid_pagar_rumah", "Pagar Rumah", "aspal", "desa", "modern", "pagar pohon", "pot bunga", true),
            Row("tm_julid_posyandu", "Posyandu", "lantai", "desa", "joglo", "meja tenda", "bangku dispenser", true),
            Row("tm_julid_salon", "Salon", "lantai", "dinding", "modern", "meja rak", "pot lampu", true),
            Row("tm_julid_grup_rt_balai", "Grup RT di Balai Warga", "lantai", "desa", "joglo", "bendera meja", "bangku papan_skor", true),
            Row("tm_julid_sumur_umum", "Sumur Umum", "tanah", "desa", "", "sumur pancuran", "ember_air jemuran", true),
            Row("tm_julid_teras_masjid", "Teras Masjid", "lantai", "masjid", "masjid", "lentera_masjid bedug", "sajadah tempat_wudhu", true)
        ))

        // 4. Pelit
        addCat("Pelit", listOf(
            Row("tm_pelit_ruang_tamu", "Ruang Tamu", "lantai", "dinding", "", "sofa tv", "meja pot", true),
            Row("tm_pelit_dapur", "Dapur", "lantai", "dapur", "", "kompor magic_com rak_piring", "wajan tabung_gas", true),
            Row("tm_pelit_warung_sembako", "Warung Sembako", "lantai", "desa", "kelontong", "rak_kelontong kios", "peti drum", true),
            Row("tm_pelit_hajatan", "Hajatan", "tanah", "desa", "joglo", "tenda bendera", "meja bangku", true),
            Row("tm_pelit_kamar_celengan", "Kamar Celengan", "lantai", "dinding", "", "kasur meja", "rak lampu", true),
            Row("tm_pelit_pasar", "Pasar", "tanah", "desa", "warung", "kios payung kios", "peti ember_air", true),
            Row("tm_pelit_meja_makan", "Meja Makan", "lantai", "dapur", "", "meja dispenser", "panci gelas_teh", true),
            Row("tm_pelit_meteran_listrik", "Meteran Listrik", "lantai", "dinding", "bata", "lampu rak", "ember_air drum", true),
            Row("tm_pelit_parkiran_minimarket", "Parkiran Minimarket", "aspal", "kota", "kelontong", "papan_parkir motor", "kerucut lampu", true),
            Row("tm_pelit_kotak_amal", "Kotak Amal", "lantai", "masjid", "masjid", "kotak_amal lentera_masjid", "tikar_masjid bedug", true)
        ))

        // 5. Jualan
        addCat("Jualan", listOf(
            Row("tm_jualan_gerobak_bakso", "Gerobak Bakso", "aspal", "desa", "warung", "kios lampu", "bangku meja", true),
            Row("tm_jualan_warung_jajan", "Warung Jajan", "tanah", "desa", "warung", "kios payung", "meja peti", true),
            Row("tm_jualan_depan_sekolah", "Depan Sekolah", "aspal", "desa", "gedung", "bendera kios", "pagar bangku", true),
            Row("tm_jualan_alun_alun", "Alun-alun", "lantai", "kota", "", "tenda bendera lampu", "bangku pot", true),
            Row("tm_jualan_pasar_malam", "Pasar Malam", "tanah", "desa", "", "ayunan tenda obor", "kios lampu", true),
            Row("tm_jualan_terminal", "Terminal", "aspal", "kota", "gedung", "papan_parkir lampu", "bangku kerucut", true),
            Row("tm_jualan_stasiun", "Stasiun", "lantai", "kota", "gedung", "lampu bangku", "papan_parkir pot", true),
            Row("tm_jualan_pinggir_pantai", "Pinggir Pantai", "pasir", "laut", "nelayan", "kelapa payung", "perahu bangku", true),
            Row("tm_jualan_car_free_day", "Car Free Day", "aspal", "kota", "", "tenda payung bendera", "barikade kerucut", true),
            Row("tm_jualan_angkringan", "Angkringan", "tanah", "desa", "warkop", "obor meja", "bangku lampu", true)
        ))

        // 6. Perang Bola
        addCat("Perang Bola", listOf(
            Row("tm_bola_lapangan_kampung", "Lapangan Kampung", "rumput", "desa", "", "gawang pohon", "bangku_cadangan bendera", true),
            Row("tm_bola_stadion", "Stadion", "rumput", "stadion", "", "gawang lampu_stadion papan_skor", "bangku_cadangan bendera", true),
            Row("tm_bola_nobar_pos_ronda", "Nobar di Pos Ronda", "tanah", "desa", "pos_ronda", "tv bendera", "bangku gelas_teh", true),
            Row("tm_bola_warung_kopi", "Warung Kopi", "tanah", "desa", "warkop", "tv meja", "bangku gelas_teh", true),
            Row("tm_bola_ruang_tamu_tv", "Ruang Tamu Depan TV", "lantai", "dinding", "", "tv sofa", "meja gelas_teh", true),
            Row("tm_bola_gang_berbendera", "Gang Berbendera", "aspal", "desa", "kontrakan", "bendera bendera lampu", "bangku motor", true),
            Row("tm_bola_ruang_ganti", "Ruang Ganti", "lantai", "dinding", "", "rak bangku_cadangan", "ember_air dispenser", true),
            Row("tm_bola_tribun", "Tribun", "lantai", "stadion", "", "bendera papan_skor", "bangku_cadangan lampu_stadion", true),
            Row("tm_bola_lapangan_becek", "Lapangan Becek", "tanah", "desa", "", "gawang bambu", "drum ban_bekas", true),
            Row("tm_bola_podium_juara", "Podium Juara", "rumput", "stadion", "", "bendera lampu_stadion", "papan_skor bunga", true)
        ))

        // 7. Serem
        addCat("Serem", listOf(
            Row("tm_serem_kuburan", "Kuburan", "tanah", "kuburan", "", "nisan pohon_beringin nisan", "obor keranda", false),
            Row("tm_serem_rumah_kosong", "Rumah Kosong", "rumput", "kuburan", "mewah", "pohon_beringin pagar", "obor batu", false),
            Row("tm_serem_kebun_bambu", "Kebun Bambu", "kebun", "hutan", "", "bambu bambu", "bambu batu", false),
            Row("tm_serem_pohon_beringin", "Pohon Beringin", "rumput", "kuburan", "", "pohon_beringin obor", "nisan semak", false),
            Row("tm_serem_jembatan_tua", "Jembatan Tua", "aspal", "hutan", "", "jembatan lampu", "batu semak", false),
            Row("tm_serem_sumur_tua", "Sumur Tua", "tanah", "kuburan", "", "sumur pohon_beringin", "ember_air obor", false),
            Row("tm_serem_sekolah_malam", "Sekolah Malam", "lantai", "kelas", "gedung", "bendera lampu", "pagar bangku", false),
            Row("tm_serem_jalan_hutan", "Jalan Hutan", "tanah", "hutan", "", "pohon pohon_beringin", "obor batu", false),
            Row("tm_serem_kamar_mayat", "Kamar Mayat Lampu Redup", "lantai", "dinding", "", "kasur keranda", "lampu rak", false),
            Row("tm_serem_pos_ronda_malam", "Pos Ronda Tengah Malam", "tanah", "kuburan", "pos_ronda", "lampu pohon_beringin", "obor drum", false)
        ))

        // 8. Komedi Sekolah
        addCat("Komedi Sekolah", listOf(
            Row("tm_sekolah_kelas", "Kelas", "lantai", "kelas", "", "meja papan_skor", "bangku rak", true),
            Row("tm_sekolah_kantin", "Kantin", "lantai", "desa", "warung", "kios meja", "bangku dispenser", true),
            Row("tm_sekolah_lapangan_upacara", "Lapangan Upacara", "aspal", "desa", "gedung", "bendera pohon", "pagar pot", true),
            Row("tm_sekolah_ruang_guru", "Ruang Guru", "lantai", "kelas", "", "meja rak", "dispenser pot", true),
            Row("tm_sekolah_perpustakaan", "Perpustakaan", "lantai", "dinding", "", "rak meja rak", "bangku lampu", true),
            Row("tm_sekolah_uks", "UKS", "lantai", "dinding", "", "kasur meja", "dispenser rak", true),
            Row("tm_sekolah_gerbang_sekolah", "Gerbang Sekolah", "aspal", "desa", "gedung", "gapura pagar", "bendera pot", true),
            Row("tm_sekolah_toilet_antre", "Toilet Antre", "lantai", "dinding", "toilet_umum", "keran_air ember_air", "papan_parkir", true),
            Row("tm_sekolah_lab", "Lab", "lantai", "dinding", "", "meja rak", "tabung_gas lampu", true),
            Row("tm_sekolah_parkiran_sepeda", "Parkiran Sepeda", "aspal", "desa", "gedung", "papan_parkir pagar", "motor pohon", true)
        ))

        // 9. Keluarga
        addCat("Keluarga", listOf(
            Row("tm_keluarga_ruang_keluarga", "Ruang Keluarga", "lantai", "dinding", "", "sofa tv", "meja pot", true),
            Row("tm_keluarga_dapur", "Dapur", "lantai", "dapur", "", "kompor kulkas rak_piring", "panci magic_com", true),
            Row("tm_keluarga_kamar_tidur", "Kamar Tidur", "lantai", "dinding", "", "kasur meja", "rak lampu", true),
            Row("tm_keluarga_halaman", "Halaman", "rumput", "desa", "modern", "pohon pagar", "bunga jemuran", true),
            Row("tm_keluarga_meja_makan", "Meja Makan", "lantai", "dapur", "", "meja dispenser", "gelas_teh panci", true),
            Row("tm_keluarga_kamar_mandi", "Kamar Mandi", "lantai", "dinding", "", "keran_air ember_air", "pancuran toren_air", true),
            Row("tm_keluarga_teras", "Teras", "lantai", "desa", "teras_rumah", "pot bangku", "meja bunga", true),
            Row("tm_keluarga_mudik_mobil", "Mudik di Mobil", "aspal", "bukit", "", "kelapa pohon", "papan_spbu kerucut", true),
            Row("tm_keluarga_rumah_nenek", "Rumah Nenek", "tanah", "desa", "joglo", "pisang sumur", "pot tampah", true),
            Row("tm_keluarga_taman", "Taman", "taman", "bukit", "", "ayunan bunga", "bangku pohon", true)
        ))

        // 10. Percintaan
        addCat("Percintaan", listOf(
            Row("tm_cinta_taman_kota", "Taman Kota", "taman", "kota", "", "ayunan lampu bunga", "bangku pot", true),
            Row("tm_cinta_bangku_sawah_senja", "Bangku Sawah Saat Senja", "sawah", "bukit", "saung", "bangku kelapa", "bunga padi", true),
            Row("tm_cinta_warung_es", "Warung Es", "tanah", "desa", "warung", "payung meja", "bangku gelas_teh", true),
            Row("tm_cinta_halte_hujan", "Halte Hujan", "aspal", "kota", "", "bangku lampu", "pohon payung", true),
            Row("tm_cinta_pasar_malam", "Pasar Malam", "tanah", "desa", "", "ayunan obor lampu", "tenda kios", true),
            Row("tm_cinta_pantai", "Pantai", "pasir", "laut", "", "kelapa payung", "perahu karang", true),
            Row("tm_cinta_jembatan", "Jembatan", "aspal", "bukit", "", "jembatan lampu", "bunga pagar", true),
            Row("tm_cinta_boncengan_motor", "Boncengan Motor", "aspal", "bukit", "", "motor pohon", "lampu bunga", true),
            Row("tm_cinta_kafe", "Kafe", "lantai", "kota", "modern", "meja lampu pot", "gelas_teh bangku", true),
            Row("tm_cinta_depan_rumah_gebetan", "Depan Rumah Gebetan", "aspal", "desa", "mewah", "pagar bunga", "pot lampu", true)
        ))

        // 11. Balapan
        addCat("Balapan", listOf(
            Row("tm_balap_jalan_desa", "Jalan Desa", "aspal", "desa", "bata", "motor pohon", "pagar kerucut", true),
            Row("tm_balap_sirkuit", "Sirkuit", "aspal", "stadion", "", "barikade ban_bekas papan_skor", "kerucut bendera", true),
            Row("tm_balap_jalan_sawah", "Jalan Sawah", "aspal", "sawah" .let { "bukit" }, "saung", "kelapa motor", "padi kerucut", true),
            Row("tm_balap_bengkel", "Bengkel", "aspal", "desa", "bata", "kompresor drum motor", "ban_bekas peti", true),
            Row("tm_balap_pom_bensin", "Pom Bensin", "aspal", "kota", "spbu", "pompa_bensin papan_spbu", "kerucut lampu", true),
            Row("tm_balap_jembatan", "Jembatan", "aspal", "bukit", "", "jembatan lampu", "barikade kerucut", true),
            Row("tm_balap_jalan_gunung", "Jalan Gunung", "aspal", "bukit", "", "pinus barikade", "batu kerucut", true),
            Row("tm_balap_garis_start", "Garis Start", "aspal", "stadion", "", "bendera barikade lampu_stadion", "kerucut ban_bekas", true),
            Row("tm_balap_parkiran_malam", "Parkiran Malam", "aspal", "kota", "modern", "lampu palang_parkir", "motor kerucut", true),
            Row("tm_balap_tikungan_warung", "Tikungan Warung", "aspal", "desa", "warkop", "ban_bekas kerucut", "bangku meja", true)
        ))

        // 12. Religi dan Hikmah
        addCat("Religi dan Hikmah", listOf(
            Row("tm_religi_masjid", "Masjid", "lantai", "masjid", "masjid", "menara_masjid bedug lentera_masjid", "tempat_wudhu kotak_amal", true),
            Row("tm_religi_mushola_sawah", "Mushola Sawah", "sawah", "masjid", "mushola", "kelapa lentera_masjid", "padi bedug", true),
            Row("tm_religi_teras_ngaji", "Teras Ngaji", "lantai", "masjid", "mushola", "tikar_masjid sajadah", "lentera_masjid pot", true),
            Row("tm_religi_pasar_takjil", "Pasar Takjil", "aspal", "desa", "", "kios payung kios", "meja lentera_masjid", true),
            Row("tm_religi_lapangan_salat_id", "Lapangan Salat Id", "rumput", "masjid", "", "sajadah tikar_masjid mimbar", "bendera menara_masjid", true),
            Row("tm_religi_rumah_yatim", "Rumah Yatim", "lantai", "desa", "limasan", "pohon pot", "meja bunga", true),
            Row("tm_religi_sumur_wakaf", "Sumur Wakaf", "tanah", "masjid", "mushola", "sumur pancuran", "ember_air lentera_masjid", true),
            Row("tm_religi_jalan_subuh", "Jalan Subuh", "aspal", "masjid", "", "lampu lentera_masjid", "pohon pagar", true),
            Row("tm_religi_serambi", "Serambi", "lantai", "masjid", "masjid", "bedug mimbar", "tikar_masjid kotak_amal", true),
            Row("tm_religi_warung_jujur", "Warung Jujur", "tanah", "desa", "warung", "kotak_amal meja", "gelas_teh bangku", true)
        ))

        // 13. Petualangan
        addCat("Petualangan", listOf(
            Row("tm_petualang_hutan", "Hutan", "rumput", "hutan", "", "pohon pohon pinus", "semak batu", true),
            Row("tm_petualang_air_terjun", "Air Terjun", "batu", "tebing", "", "pancuran pohon", "batu semak", true),
            Row("tm_petualang_goa", "Goa", "batu", "gua", "", "obor batu", "batu peti", false),
            Row("tm_petualang_gunung", "Gunung", "batu", "bukit", "", "pinus tenda", "batu obor", true),
            Row("tm_petualang_sungai", "Sungai", "tanah", "bukit", "", "bambu perahu", "batu semak", true),
            Row("tm_petualang_pulau", "Pulau", "pasir", "laut", "nelayan", "kelapa karang", "perahu peti", true),
            Row("tm_petualang_rakit", "Rakit", "laut", "tebing", "", "perahu bambu", "karang jaring", true),
            Row("tm_petualang_kemah", "Kemah", "rumput", "hutan", "", "tenda obor pinus", "drum batu", true),
            Row("tm_petualang_desa_tersembunyi", "Desa Tersembunyi", "tanah", "bukit", "honai", "bambu pohon", "obor batu", true),
            Row("tm_petualang_reruntuhan", "Reruntuhan", "batu", "hutan", "", "candi gapura", "batu semak", true)
        ))

        // 14. Fantasi
        addCat("Fantasi", listOf(
            Row("tm_fantasi_desa_awan", "Desa Awan", "taman", "bukit", "kastil", "gapura kincir", "bunga lampu", true),
            Row("tm_fantasi_istana", "Istana", "batu", "bukit", "kastil", "gapura bendera", "obor bunga", true),
            Row("tm_fantasi_hutan_bercahaya", "Hutan Bercahaya", "taman", "hutan", "", "pohon lentera_masjid bunga", "bunga lampu", true),
            Row("tm_fantasi_dunia_bawah_laut", "Dunia Bawah Laut", "laut", "laut", "", "karang kapalkaram", "karang peti", true),
            Row("tm_fantasi_luar_angkasa", "Luar Angkasa", "batu", "angkasa", "", "kincir lampu", "batu drum", true),
            Row("tm_fantasi_negeri_permen", "Negeri Permen", "taman", "bukit", "kastil", "ayunan bunga", "bunga pot", true),
            Row("tm_fantasi_goa_naga", "Goa Naga", "batu", "gua", "", "obor peti", "batu karang", false),
            Row("tm_fantasi_pasar_siluman_lucu", "Pasar Siluman Lucu", "tanah", "kuburan", "warung", "kios obor lentera_masjid", "tenda drum", true),
            Row("tm_fantasi_kapal_terbang", "Kapal Terbang", "dermaga", "angkasa", "", "perahu bendera", "drum peti", true),
            Row("tm_fantasi_perpustakaan_ajaib", "Perpustakaan Ajaib", "lantai", "dinding", "kastil", "rak lentera_masjid rak", "meja kendi", true)
        ))

        // 15. Mancing
        addCat("Mancing", listOf(
            Row("tm_mancing_sungai", "Sungai", "tanah", "bukit", "", "kelapa bambu", "batu ember_air", true),
            Row("tm_mancing_empang", "Empang", "tanah", "desa", "saung", "pisang bambu", "ember_air jaring", true),
            Row("tm_mancing_waduk", "Waduk", "laut", "bukit", "gubuk", "perahu pohon", "jaring batu", true),
            Row("tm_mancing_dermaga", "Dermaga", "dermaga", "laut", "nelayan", "perahu mercusuar", "drum jaring", true),
            Row("tm_mancing_laut", "Laut", "laut", "laut", "", "perahu mercusuar", "karang jaring", true),
            Row("tm_mancing_sawah_banjir", "Sawah Banjir", "sawah", "bukit", "saung", "kelapa perahu", "padi ember_air", true),
            Row("tm_mancing_kolam_pemancingan", "Kolam Pemancingan", "tanah", "desa", "saung", "payung bangku", "ember_air gelas_teh", true),
            Row("tm_mancing_muara", "Muara", "pasir", "laut", "nelayan", "kelapa jaring", "perahu karang", true),
            Row("tm_mancing_bawah_jembatan", "Bawah Jembatan", "tanah", "desa", "", "jembatan batu", "ember_air drum", true),
            Row("tm_mancing_perahu", "Perahu", "laut", "laut", "", "perahu jaring", "ember_air peti", true)
        ))
    }
}

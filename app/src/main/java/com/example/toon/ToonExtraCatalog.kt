package com.example.toon

import android.graphics.Color

/**
 * Exact expansion packs requested by the user:
 * - 200 new background locations (20 categories x 10 locations = 200)
 * - 156 new characters (12 categories x 13 characters = 156)
 */
object ToonExtraCatalog {
    private fun c(hex: String): Int = Color.parseColor(hex)

    // -------------------------------------------------------------------------
    // 156 NEW CHARACTERS (12 categories x 13 characters = 156)
    // -------------------------------------------------------------------------
    val EXTRA_PEOPLE_BY_CAT: Map<String, List<Pair<String, PersonSpec>>> = linkedMapOf(
        "Profesi Modern" to listOf(
            "programer" to PersonSpec(c("#1f3a5f"), "p", "", "p", "kacamata"),
            "desainer" to PersonSpec(c("#e05692"), "k", "pet", "w", "kacamata"),
            "youtuber" to PersonSpec(c("#d92b2b"), "g", "topi", "a", ""),
            "photographer" to PersonSpec(c("#3a404a"), "o", "topi", "p", "tas"),
            "barista" to PersonSpec(c("#4e342e"), "c", "pet", "k", ""),
            "arsitek" to PersonSpec(c("#5c6b73"), "j", "helm", "p", "kacamata"),
            "pengacara" to PersonSpec(c("#1c2541"), "j", "", "u", "kacamata"),
            "akuntan" to PersonSpec(c("#2f5233"), "k", "", "b", "kacamata"),
            "jurnalis" to PersonSpec(c("#355c7d"), "j", "", "w", "tas"),
            "editor_video" to PersonSpec(c("#6c3483"), "g", "topi", "a", "kacamata"),
            "kurir_paket" to PersonSpec(c("#e67e22"), "o", "helm", "p", "tas"),
            "ojol" to PersonSpec(c("#1e9e4a"), "g", "helm", "p", "tas"),
            "teknisi_hp" to PersonSpec(c("#2980b9"), "c", "", "p", "kacamata")
        ),
        "Olahraga & Atlet" to listOf(
            "pemain_bola" to PersonSpec(c("#e53935"), "s", "", "a", ""),
            "kiper" to PersonSpec(c("#00acc1"), "s", "ikat", "p", ""),
            "atlet_lari" to PersonSpec(c("#fdd835"), "g", "ikat", "k", ""),
            "pebasket" to PersonSpec(c("#fb8c00"), "s", "ikat", "p", ""),
            "pebulutangkis" to PersonSpec(c("#3949ab"), "s", "", "k", ""),
            "petinju" to PersonSpec(c("#c62828"), "o", "ikat", "b", "kumis"),
            "pesilat" to PersonSpec(c("#1b1f24"), "p", "ikat", "p", ""),
            "karateka" to PersonSpec(c("#f5f5f5"), "s", "ikat", "a", ""),
            "pembalap" to PersonSpec(c("#d32f2f"), "g", "helm", "p", ""),
            "perenang" to PersonSpec(c("#0288d1"), "g", "", "a", "kacamata"),
            "pesepeda" to PersonSpec(c("#43a047"), "g", "helm", "p", "kacamata"),
            "pelatih_olahraga" to PersonSpec(c("#455a64"), "k", "topi", "u", "kumis"),
            "wasit" to PersonSpec(c("#263238"), "g", "pet", "p", "")
        ),
        "Seni & Hiburan" to listOf(
            "penyanyi_pop" to PersonSpec(c("#e91e63"), "r", "", "k", ""),
            "gitaris" to PersonSpec(c("#212121"), "p", "ikat", "a", ""),
            "drummer" to PersonSpec(c("#b71c1c"), "g", "topi", "p", ""),
            "pianis" to PersonSpec(c("#1a237e"), "j", "", "u", "kacamata"),
            "dalang" to PersonSpec(c("#6d4c41"), "h", "peci", "u", "kumis"),
            "sinden" to PersonSpec(c("#880e4f"), "r", "", "w", ""),
            "penari_tari" to PersonSpec(c("#ff6f00"), "r", "mahkota", "k", ""),
            "komedian" to PersonSpec(c("#fbc02d"), "b", "pet", "b", "kumis"),
            "aktor_film" to PersonSpec(c("#37474f"), "j", "", "p", "kacamata"),
            "aktris" to PersonSpec(c("#ad1457"), "r", "", "w", ""),
            "dj_musik" to PersonSpec(c("#7b1fa2"), "g", "topi", "a", "kacamata"),
            "mc_acara" to PersonSpec(c("#00695c"), "j", "", "p", ""),
            "seniman_patung" to PersonSpec(c("#795548"), "c", "pet", "u", "jenggot")
        ),
        "Kuliner & Kafe" to listOf(
            "chef_hotel" to PersonSpec(c("#ffffff"), "c", "koki", "p", "kumis"),
            "koki_susi" to PersonSpec(c("#263238"), "c", "ikat", "p", ""),
            "koki_pastry" to PersonSpec(c("#f48fb1"), "c", "koki", "w", ""),
            "tukang_roti" to PersonSpec(c("#d7ccc8"), "c", "koki", "b", "kumis"),
            "penjual_nasi" to PersonSpec(c("#ef6c00"), "c", "kerudung", "w", ""),
            "penjual_martabak" to PersonSpec(c("#6a1b9a"), "c", "topi", "p", "kumis"),
            "penjual_gorengan" to PersonSpec(c("#8d6e63"), "c", "peci", "p", ""),
            "penjual_soto" to PersonSpec(c("#00897b"), "c", "ikat", "u", "kumis"),
            "penjual_padang" to PersonSpec(c("#c62828"), "k", "peci", "b", ""),
            "penjual_seblak" to PersonSpec(c("#d81b60"), "c", "kerudung", "k", ""),
            "penjual_jus" to PersonSpec(c("#66bb6a"), "c", "topi", "k", ""),
            "penjual_cilok" to PersonSpec(c("#42a5f5"), "c", "pet", "a", ""),
            "kritikus_makanan" to PersonSpec(c("#5d4037"), "j", "", "b", "kacamata julid")
        ),
        "Kesehatan & Sains" to listOf(
            "dokter_bedah" to PersonSpec(c("#26a69a"), "s", "ikat", "p", ""),
            "perawat" to PersonSpec(c("#e3f2fd"), "s", "kerudung", "w", ""),
            "dokter_gigi" to PersonSpec(c("#4dd0e1"), "j", "", "w", "kacamata"),
            "apoteker" to PersonSpec(c("#f1f8e9"), "j", "", "k", "kacamata"),
            "dokter_hewan" to PersonSpec(c("#689f38"), "s", "", "p", ""),
            "psikolog" to PersonSpec(c("#5c6bc0"), "j", "", "w", "kacamata"),
            "ilmuwan_kimia" to PersonSpec(c("#eceff1"), "j", "", "u", "kacamata jenggot"),
            "ahli_biologi" to PersonSpec(c("#388e3c"), "k", "topi", "p", "kacamata"),
            "ahli_geologi" to PersonSpec(c("#795548"), "o", "helm", "p", "tas"),
            "astronom" to PersonSpec(c("#1a237e"), "h", "", "u", "kacamata"),
            "robotik" to PersonSpec(c("#455a64"), "s", "", "a", "kacamata"),
            "ahli_gizi" to PersonSpec(c("#8bc34a"), "r", "kerudung", "w", ""),
            "paramedis" to PersonSpec(c("#e53935"), "s", "helm", "p", "tas")
        ),
        "Nusantara & Adat" to listOf(
            "pendekar_jawa" to PersonSpec(c("#4e342e"), "h", "ikat", "p", "kumis"),
            "putri_jawa" to PersonSpec(c("#b71c1c"), "r", "mahkota", "w", ""),
            "bujang_minang" to PersonSpec(c("#880e4f"), "j", "peci", "p", ""),
            "gadis_minang" to PersonSpec(c("#c2185b"), "r", "mahkota", "k", ""),
            "penari_bali" to PersonSpec(c("#f9a825"), "r", "mahkota", "k", ""),
            "pemuda_bali" to PersonSpec(c("#fafafa"), "k", "ikat", "p", ""),
            "ksatria_sunda" to PersonSpec(c("#1b5e20"), "p", "ikat", "p", "kumis"),
            "prajurit_betawi" to PersonSpec(c("#00695c"), "p", "peci", "p", "kumis"),
            "raja_majapahit" to PersonSpec(c("#6a1b9a"), "h", "mahkota", "u", "jenggot"),
            "ratu_sriwijaya" to PersonSpec(c("#d84315"), "r", "mahkota", "w", ""),
            "pelaut_bugis" to PersonSpec(c("#0d47a1"), "k", "ikat", "p", "jenggot"),
            "pemuda_papua" to PersonSpec(c("#5d4037"), "o", "ikat", "p", ""),
            "pemuda_dayak" to PersonSpec(c("#263238"), "p", "ikat", "p", "")
        ),
        "Fantasi & Dongeng" to listOf(
            "penyihir_baik" to PersonSpec(c("#5e35b1"), "h", "sulap", "u", "jenggot"),
            "nenek_sihir" to PersonSpec(c("#2e1a47"), "r", "sulap", "u", "julid"),
            "peri_hutan" to PersonSpec(c("#80cbc4"), "r", "mahkota", "k", ""),
            "elf_pemanah" to PersonSpec(c("#2e7d32"), "h", "ikat", "k", "tas"),
            "kurcaci" to PersonSpec(c("#a1887f"), "o", "pet", "b", "jenggot"),
            "pangeran" to PersonSpec(c("#1565c0"), "j", "mahkota", "a", ""),
            "penjaga_kastil" to PersonSpec(c("#78909c"), "p", "helm", "p", "kumis"),
            "penunggang_naga" to PersonSpec(c("#bf360c"), "h", "helm", "p", ""),
            "dukun_hutan" to PersonSpec(c("#33691e"), "h", "ikat", "u", "jenggot"),
            "jin_lampu" to PersonSpec(c("#00acc1"), "h", "ikat", "b", "kumis"),
            "ksatria_emas" to PersonSpec(c("#fbc02d"), "j", "helm", "p", ""),
            "pengembara_mistis" to PersonSpec(c("#455a64"), "h", "detektif", "u", "topeng"),
            "raksasa_baik" to PersonSpec(c("#6d4c41"), "o", "", "b", "jenggot")
        ),
        "Sci-Fi & Masa Depan" to listOf(
            "kapten_antariksa" to PersonSpec(c("#0d47a1"), "s", "helm", "p", ""),
            "ilmuwan_ai" to PersonSpec(c("#37474f"), "j", "", "w", "kacamata"),
            "pilot_mecha" to PersonSpec(c("#e53935"), "s", "helm", "a", ""),
            "cyborg" to PersonSpec(c("#607d8b"), "p", "helm", "p", "kacamata"),
            "penjelajah_mars" to PersonSpec(c("#ef6c00"), "o", "helm", "p", "tas"),
            "dokter_galaksi" to PersonSpec(c("#b2ebf2"), "j", "", "w", "kacamata"),
            "hacker_masa_depan" to PersonSpec(c("#212121"), "g", "ikat", "a", "kacamata"),
            "petugas_laser" to PersonSpec(c("#1b5e20"), "s", "helm", "p", ""),
            "robot_koki" to PersonSpec(c("#b0bec5"), "c", "koki", "p", ""),
            "alien_ramah" to PersonSpec(c("#7cb342"), "p", "", "a", ""),
            "penjaga_portal" to PersonSpec(c("#4a148c"), "h", "topeng".let { "ikat" }, "p", "topeng"),
            "pedagang_bintang" to PersonSpec(c("#ad1457"), "h", "koboi", "u", "tas"),
            "mekanik_pesawat" to PersonSpec(c("#ffb300"), "o", "topi", "p", "")
        ),
        "Sejarah & Pejuang" to listOf(
            "pejuang_kemerdekaan" to PersonSpec(c("#795548"), "p", "ikat", "p", ""),
            "prajurit_bambu" to PersonSpec(c("#8d6e63"), "p", "peci", "p", ""),
            "jenderal_tua" to PersonSpec(c("#4e342e"), "j", "pet", "u", "kumis"),
            "saudagar_rempah" to PersonSpec(c("#e65100"), "h", "peci", "b", "jenggot"),
            "nahkoda_kuno" to PersonSpec(c("#3e2723"), "j", "bajak", "u", "jenggot"),
            "gladiator" to PersonSpec(c("#a1887f"), "o", "helm", "p", ""),
            "samurai" to PersonSpec(c("#b71c1c"), "h", "ikat", "p", ""),
            "viking" to PersonSpec(c("#546e7a"), "o", "helm", "b", "jenggot"),
            "koboi_barat" to PersonSpec(c("#6d4c41"), "k", "koboi", "p", "kumis"),
            "sheriff" to PersonSpec(c("#f9a825"), "k", "koboi", "u", "kumis"),
            "penemu_kuno" to PersonSpec(c("#5d4037"), "j", "", "u", "jenggot kacamata"),
            "penulis_kronik" to PersonSpec(c("#37474f"), "h", "peci", "u", "kacamata"),
            "pembawa_obor" to PersonSpec(c("#d84315"), "p", "ikat", "a", "")
        ),
        "Kantor & Kota" to listOf(
            "ceo_startup" to PersonSpec(c("#1a237e"), "j", "", "p", "kacamata"),
            "sekretaris" to PersonSpec(c("#c2185b"), "r", "", "w", "kacamata"),
            "manajer_hr" to PersonSpec(c("#00695c"), "j", "", "w", ""),
            "karyawan_baru" to PersonSpec(c("#90caf9"), "s", "", "a", "tas"),
            "satpam_bank" to PersonSpec(c("#1565c0"), "s", "pet", "p", "kumis"),
            "resepsionis" to PersonSpec(c("#f06292"), "r", "", "k", ""),
            "office_boy" to PersonSpec(c("#607d8b"), "p", "topi", "a", ""),
            "tukang_parkir" to PersonSpec(c("#ff6f00"), "g", "pet", "p", "kumis"),
            "sopir_bus" to PersonSpec(c("#2e7d32"), "s", "topi", "b", "kumis"),
            "sopir_taksi" to PersonSpec(c("#fbc02d"), "k", "topi", "p", ""),
            "petugas_kebersihan" to PersonSpec(c("#ef6c00"), "o", "topi", "p", ""),
            "kurir_makanan" to PersonSpec(c("#e53935"), "g", "helm", "a", "tas"),
            "pemilik_ruko" to PersonSpec(c("#455a64"), "k", "peci", "b", "pelit")
        ),
        "Anak & Remaja" to listOf(
            "siswa_sma" to PersonSpec(c("#eceff1"), "s", "", "a", "tas"),
            "siswi_sma" to PersonSpec(c("#eceff1"), "s", "kerudung", "k", "tas"),
            "anak_gamer" to PersonSpec(c("#311b92"), "g", "topi", "a", "kacamata"),
            "anak_skate" to PersonSpec(c("#ff5722"), "g", "pet", "a", ""),
            "anak_kpop" to PersonSpec(c("#f48fb1"), "r", "", "k", ""),
            "anak_pramuka_pi" to PersonSpec(c("#a1887f"), "s", "kerudung", "k", "tas"),
            "ketua_osis" to PersonSpec(c("#0d47a1"), "j", "", "a", "kacamata"),
            "bendahara_kelas" to PersonSpec(c("#00897b"), "s", "", "k", "pelit"),
            "anak_mengaji" to PersonSpec(c("#fafafa"), "h", "peci", "a", ""),
            "anak_rajin" to PersonSpec(c("#4fc3f7"), "s", "", "a", "kacamata tas"),
            "anak_ngantuk" to PersonSpec(c("#78909c"), "p", "", "a", ""),
            "remaja_musik" to PersonSpec(c("#8e24aa"), "g", "ikat", "a", ""),
            "anak_penemu" to PersonSpec(c("#fdd835"), "k", "helm", "a", "kacamata")
        ),
        "Antagonis & Unik" to listOf(
            "penipu_ulung" to PersonSpec(c("#212121"), "j", "sulap", "p", "julid kumis"),
            "tukang_hoax" to PersonSpec(c("#b71c1c"), "k", "topi", "p", "julid"),
            "lintah_darat" to PersonSpec(c("#3e2723"), "j", "peci", "b", "pelit kumis"),
            "pencuri_ayam" to PersonSpec(c("#37474f"), "g", "ikat", "p", "maling"),
            "perampok_bank" to PersonSpec(c("#1c1c24"), "g", "topi", "p", "maling topeng"),
            "mata_mata" to PersonSpec(c("#263238"), "j", "detektif", "p", "kacamata topeng"),
            "dr_jahat" to PersonSpec(c("#4a148c"), "j", "", "u", "kacamata julid"),
            "bos_mafia" to PersonSpec(c("#181818"), "j", "detektif", "b", "kumis pelit"),
            "tukang_pamer" to PersonSpec(c("#f9a825"), "j", "mahkota", "a", "julid kacamata"),
            "netizen_julid" to PersonSpec(c("#d81b60"), "b", "pet", "k", "julid"),
            "tetangga_kepo" to PersonSpec(c("#8e24aa"), "r", "kerudung", "w", "julid kacamata"),
            "tukang_tidur" to PersonSpec(c("#5c6bc0"), "b", "", "b", ""),
            "hantu_pocong_lucu" to PersonSpec(c("#f0f4f8"), "h", "ikat", "p", "topeng")
        )
    )

    // -------------------------------------------------------------------------
    // 200 NEW BACKGROUND LOCATIONS (20 categories x 10 locations = 200)
    // -------------------------------------------------------------------------
    val EXTRA_PLACES_200: List<PlaceSpec> = buildList {
        fun addPack(cat: String, items: List<PlaceRow>) {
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
        data class R(
            val id: String, val name: String, val ground: String, val horizon: String,
            val house: String, val bl: String, val sm: String, val safe: Boolean = false
        )

        addPack("Wisata Nusantara", listOf(
            PlaceRow("wn_borobudur", "Pelataran Candi Borobudur", "batu", "gunung", "", "candi candi", "bambu semak", true),
            PlaceRow("wn_prambanan", "Taman Candi Prambanan", "rumput", "bukit", "", "candi pohon", "bunga batu", true),
            PlaceRow("wn_bromo", "Kawah Gunung Bromo", "pasir", "gunung", "", "karang batu", "batu semak"),
            PlaceRow("wn_raja_ampat", "Pulau Raja Ampat", "laut", "tebing", "", "karang kelapa karang", "perahu karang"),
            PlaceRow("wn_tanah_lot", "Pura Tanah Lot", "pasir", "laut", "", "candi karang", "batu obor"),
            PlaceRow("wn_toba", "Tepi Danau Toba", "rumput", "gunung", "gadang", "kelapa perahu", "batu bunga"),
            PlaceRow("wn_ubud", "Ubud Bali", "sawah", "teras", "panggung", "kelapa candi", "pisang bunga"),
            PlaceRow("wn_malio", "Jalan Malioboro", "aspal", "kota", "warung", "lampu kios lampu", "bangku pot", true),
            PlaceRow("wn_komodo", "Pulau Komodo", "pasir", "bukit", "", "karang pohon", "semak batu"),
            PlaceRow("wn_kawah_ijen", "Puncak Kawah Ijen", "batu", "tebing", "", "karang karang", "batu")
        ))

        addPack("Kota Modern", listOf(
            PlaceRow("km_bundaran", "Bundaran Kota Besar", "aspal", "kota", "", "lampu bendera lampu", "pot bunga", true),
            PlaceRow("km_skyline", "Teras Gedung Tinggi", "lantai", "kota", "", "lampu pot", "bangku pot", true),
            PlaceRow("km_mall", "Pelataran Mall", "lantai", "kota", "modern", "lampu pohon lampu", "pot bangku", true),
            PlaceRow("km_kafe_rooftop", "Rooftop Kafe Senja", "lantai", "kota", "", "lampu pot meja", "pot meja", true),
            PlaceRow("km_trotoar", "Trotoar Estetik", "aspal", "kota", "modern", "pohon lampu", "bangku pot", true),
            PlaceRow("km_perumahan", "Komplek Perumahan", "aspal", "desa", "modern", "pagar pohon", "pot pagar", true),
            PlaceRow("km_parkiran", "Area Parkir Luas", "aspal", "kota", "modern", "lampu motor", "drum pagar", true),
            PlaceRow("km_apartemen", "Halaman Apartemen", "taman", "kota", "mewah", "pohon lampu", "bangku pot", true),
            PlaceRow("km_jembatan_kota", "Jembatan Kota", "aspal", "kota", "", "lampu lampu", "pagar"),
            PlaceRow("km_alun_modern", "Plaza Modern", "lantai", "kota", "", "bendera lampu pohon", "pot bangku", true)
        ))

        addPack("Pasar & Kuliner", listOf(
            PlaceRow("pk_angkringan", "Warung Angkringan", "tanah", "desa", "warung", "obor bangku", "lampu drum", true),
            PlaceRow("pk_pujasera", "Food Court Terbuka", "lantai", "kota", "", "kios kios meja", "payung meja", true),
            PlaceRow("pk_bakso", "Sudut Bakso", "aspal", "kota", "warung", "lampu pohon", "bangku drum", true),
            PlaceRow("pk_sate", "Lapak Sate Malam", "aspal", "desa", "", "obor kios", "meja bangku", true),
            PlaceRow("pk_kafe_desa", "Kafe Sawah", "rumput", "gunung", "joglo", "kelapa meja", "bunga pot", true),
            PlaceRow("pk_pasar_buah", "Pasar Buah Segar", "tanah", "desa", "warung", "kios payung kios", "peti keranjang", true),
            PlaceRow("pk_pasar_bunga", "Pasar Bunga", "taman", "kota", "", "bunga kios bunga", "pot bunga", true),
            PlaceRow("pk_pasar_kaget", "Pasar Kaget Minggu", "aspal", "desa", "", "payung kios payung", "drum peti", true),
            PlaceRow("pk_kedai_kopi", "Kedai Kopi Pinggir", "lantai", "kota", "modern", "meja lampu", "pot bangku", true),
            PlaceRow("pk_dapur_umum", "Dapur Hajatan", "tanah", "dapur", "gubuk", "kompor wajan panci", "galon tabung_gas", true)
        ))

        addPack("Sungai & Danau", listOf(
            PlaceRow("sd_danau_pagi", "Danau Pagi Tenang", "sungai", "gunung", "", "pinus perahu", "batu semak"),
            PlaceRow("sd_air_terjun", "Curug Air Terjun", "sungai", "tebing", "", "karang pohon", "batu bunga"),
            PlaceRow("sd_sungai_batu", "Sungai Berbatu", "sungai", "hutan", "", "bambu pohon", "batu batu"),
            PlaceRow("sd_rawa_bakau", "Hutan Bakau", "sungai", "hutan", "panggung", "pohon perahu", "semak batu"),
            PlaceRow("sd_jembatan_bambu", "Jembatan Bambu", "sungai", "bukit", "gubuk", "bambu bambu", "bambu semak"),
            PlaceRow("sd_kolam_ikan", "Kolam Pemancingan", "sungai", "desa", "gubuk", "saung kelapa", "ember bangku"),
            PlaceRow("sd_bendungan", "Waduk Bendungan", "sungai", "bukit", "", "karang lampu", "pagar batu"),
            PlaceRow("sd_tepi_kali", "Tepi Kali Kota", "sungai", "kota", "", "pohon lampu", "pagar bangku"),
            PlaceRow("sd_danau_teratai", "Danau Teratai", "sungai", "hutan", "", "bunga pohon", "batu bunga"),
            PlaceRow("sd_muara_senja", "Muara Tenang", "sungai", "laut", "nelayan", "perahu kelapa", "drum batu")
        ))

        addPack("Pantai & Pulau", listOf(
            PlaceRow("pp_pasir_putih", "Pantai Pasir Putih", "pasir", "laut", "", "kelapa payung", "batu karang"),
            PlaceRow("pp_sunset", "Pantai Senja", "pasir", "laut", "", "kelapa kelapa", "perahu batu"),
            PlaceRow("pp_gazebo_pantai", "Gazebo Tepi Laut", "pasir", "laut", "", "saung kelapa", "payung bunga"),
            PlaceRow("pp_laguna", "Laguna Biru", "laut", "tebing", "", "karang karang", "perahu"),
            PlaceRow("pp_dermaga_kayu", "Dermaga Panjang", "dermaga", "laut", "", "perahu lampu", "drum peti"),
            PlaceRow("pp_karang_ombak", "Karang Berombak", "pasir", "tebing", "", "karang karang", "batu karang"),
            PlaceRow("pp_camping_pantai", "Kemah Pinggir Pantai", "pasir", "laut", "", "tenda obor kelapa", "peti drum"),
            PlaceRow("pp_desa_nelayan", "Kampung Pesisir", "pasir", "laut", "nelayan", "jaring perahu", "drum peti"),
            PlaceRow("pp_mercusuari", "Tanjung Mercusuar", "rumput", "laut", "", "mercusuar karang", "pagar batu"),
            PlaceRow("pp_pulau_kosong", "Pulau Tak Berpenghuni", "pasir", "laut", "", "kelapa kapalkaram", "peti batu")
        ))

        addPack("Pegunungan & Lembah", listOf(
            PlaceRow("pg_puncak_awan", "Puncak Di Atas Awan", "batu", "gunung", "", "karang pinus", "batu semak"),
            PlaceRow("pg_pos_pendaki", "Pos Pendakian", "tanah", "gunung", "gubuk", "tenda pinus", "peti obor"),
            PlaceRow("pg_kebun_apel", "Kebun Apel Batu", "rumput", "bukit", "bata", "pohon pohon", "pagar peti", true),
            PlaceRow("pg_bukit_pinus", "Bukit Pinus", "rumput", "gunung", "", "pinus pinus pinus", "batu bangku"),
            PlaceRow("pg_sabana_tinggi", "Sabana Gunung", "rumput", "bukit", "", "pohon batu", "semak batu"),
            PlaceRow("pg_lembah_bunga", "Lembah Edelweis", "taman", "gunung", "", "bunga pinus bunga", "batu bunga"),
            PlaceRow("pg_kawah_aktif", "Punggung Gunung", "batu", "tebing", "", "karang karang", "batu"),
            PlaceRow("pg_villa_puncak", "Halaman Vila Puncak", "rumput", "gunung", "modern", "pinus bunga", "bangku pot", true),
            PlaceRow("pg_desa_kabut", "Desa Kabut", "tanah", "bukit", "honai", "pinus pinus", "pagar batu"),
            PlaceRow("pg_gardu_pandang", "Gardu Pandang", "lantai", "gunung", "", "saung pinus", "pagar bangku")
        ))

        addPack("Hutan & Alam Liar", listOf(
            PlaceRow("hl_hutan_tropis", "Hutan Tropis Rimbun", "hutan", "hutan", "", "pohon bambu pohon", "semak batu"),
            PlaceRow("hl_hutan_bambu", "Lorong Bambu", "tanah", "hutan", "", "bambu bambu bambu", "bambu batu"),
            PlaceRow("hl_hutan_pinus", "Hutan Pinus", "tanah", "bukit", "", "pinus pinus pinus", "batu semak"),
            PlaceRow("hl_air_hutan", "Mata Air Hutan", "sungai", "hutan", "", "pohon karang", "batu bunga"),
            PlaceRow("hl_rumah_pohon", "Rumah Pohon", "rumput", "hutan", "panggung", "pohon pohon", "semak obor"),
            PlaceRow("hl_savana_afrika", "Sabana Luas", "pasir", "bukit", "", "pohon batu", "semak batu"),
            PlaceRow("hl_rimba_tua", "Rimba Pohon Besar", "hutan", "hutan", "", "pohon karang pohon", "batu semak"),
            PlaceRow("hl_jalan_setapak", "Jalan Setapak Hutan", "tanah", "hutan", "", "pohon semak", "batu bunga"),
            PlaceRow("hl_hutan_jamur", "Hutan Ajaib", "taman", "hutan", "", "pohon bunga pohon", "bunga batu"),
            PlaceRow("hl_perbatasan_rimba", "Tepi Rimba", "rumput", "hutan", "gubuk", "pagar pohon", "semak peti")
        ))

        addPack("Pertanian & Perkebunan", listOf(
            PlaceRow("pt_sawit", "Kebun Kelapa Sawit", "kebun", "bukit", "gubuk", "kelapa kelapa", "drum peti", true),
            PlaceRow("pt_kopi", "Kebun Kopi", "kebun", "gunung", "limasan", "pohon saung", "peti semak", true),
            PlaceRow("pt_cengkeh", "Kebun Cengkeh", "kebun", "bukit", "panggung", "pohon pohon", "semak batu", true),
            PlaceRow("pt_kakao", "Kebun Kakao", "kebun", "hutan", "gubuk", "pohon pisang", "peti drum", true),
            PlaceRow("pt_mangga", "Kebun Mangga", "rumput", "desa", "joglo", "pohon pohon", "pagar peti", true),
            PlaceRow("pt_stroberi", "Kebun Stroberi", "taman", "gunung", "modern", "bunga saung", "pot pagar", true),
            PlaceRow("pt_sawah_malam", "Sawah Tengah Malam", "sawah", "gunung", "gubuk", "saung obor", "orangsawah"),
            PlaceRow("pt_tambak_ikan", "Tambak Bandeng", "sungai", "laut", "gubuk", "saung kelapa", "drum peti"),
            PlaceRow("pt_kandang_sapi", "Peternakan Sapi", "rumput", "bukit", "bata", "kandang pagar kandang", "jerami drum", true),
            PlaceRow("pt_kandang_ayam", "Peternakan Ayam", "tanah", "desa", "gubuk", "kandang pagar", "jerami peti", true)
        ))

        addPack("Sekolah & Kampus", listOf(
            PlaceRow("sk_gerbang_sma", "Gerbang SMA", "aspal", "kota", "gedung", "gapura bendera", "pagar motor", true),
            PlaceRow("sk_koridor", "Koridor Sekolah", "lantai", "dinding", "", "lemari rak", "pot bangku", true),
            PlaceRow("sk_lab_ipa", "Laboratorium IPA", "lantai", "dinding", "", "meja rak lemari", "meja peti", true),
            PlaceRow("sk_lab_komp", "Lab Komputer", "lantai", "dinding", "", "meja tv rak", "meja bangku", true),
            PlaceRow("sk_aula", "Aula Sekolah", "lantai", "dinding", "", "bendera meja", "bangku pot", true),
            PlaceRow("sk_basket", "Lapangan Basket", "aspal", "kota", "gedung", "gawang lampu", "bangku pagar", true),
            PlaceRow("sk_parkir_smp", "Parkiran Sepeda", "aspal", "desa", "gedung", "motor pagar", "pohon bangku", true),
            PlaceRow("sk_kampus", "Taman Kampus", "taman", "kota", "modern", "pohon bendera pohon", "bangku pot", true),
            PlaceRow("sk_auditorium", "Auditorium Wisuda", "lantai", "dinding", "", "bendera bunga", "pot meja", true),
            PlaceRow("sk_asrama", "Halaman Asrama", "rumput", "bukit", "kontrakan", "pohon lampu", "bangku pagar", true)
        ))

        addPack("Kantor & Bisnis", listOf(
            PlaceRow("kb_lobby", "Lobby Gedung Kantor", "lantai", "dinding", "", "sofa pot meja", "pot bangku", true),
            PlaceRow("kb_meeting", "Ruang Rapat", "lantai", "dinding", "", "meja tv rak", "pot bangku", true),
            PlaceRow("kb_kerja", "Area Kerja Modern", "lantai", "kota", "", "meja rak pot", "meja bangku", true),
            PlaceRow("kb_bank", "Dalam Bank", "lantai", "dinding", "", "meja lemari", "pot bangku", true),
            PlaceRow("kb_toko_hp", "Konter HP", "lantai", "dinding", "", "rak tv meja", "pot peti", true),
            PlaceRow("kb_bengkel_mobil", "Bengkel Besar", "aspal", "dinding", "", "motor drum rak", "peti drum", true),
            PlaceRow("kb_pabrik", "Pelataran Pabrik", "aspal", "kota", "kontrakan", "drum peti lampu", "pagar drum", true),
            PlaceRow("kb_gudang_log", "Gudang Logistik", "lantai", "dinding", "", "peti rak peti", "drum peti", true),
            PlaceRow("kb_studio_foto", "Studio Foto", "lantai", "dinding", "", "lampu sofa", "pot meja", true),
            PlaceRow("kb_pos_security", "Pos Security", "aspal", "kota", "modern", "pos_ronda lampu", "pagar pot", true)
        ))

        addPack("Rumah & Interior", listOf(
            PlaceRow("ri_ruang_keluarga", "Ruang Keluarga Hangat", "lantai", "dinding", "", "sofa tv lemari", "pot meja", true),
            PlaceRow("ri_dapur_modern", "Dapur Modern", "lantai", "dapur", "", "kompor kulkas rak_piring", "magic_com galon", true),
            PlaceRow("ri_kamar_anak", "Kamar Anak Ceria", "lantai", "dinding", "", "kasur meja rak", "pot peti", true),
            PlaceRow("ri_kamar_utama", "Kamar Utama", "lantai", "dinding", "", "kasur lemari pot", "meja pot", true),
            PlaceRow("ri_balkon", "Balkon Lantai 2", "lantai", "desa", "", "pot bunga", "bangku pot", true),
            PlaceRow("ri_garasi", "Garasi Rumah", "aspal", "dinding", "", "motor rak drum", "peti drum", true),
            PlaceRow("ri_loteng_kayu", "Loteng Kayu", "lantai", "dinding", "", "peti rak kasur", "lampu peti", true),
            PlaceRow("ri_mushola", "Mushola Rumah", "lantai", "masjid", "", "sajadah lentera_masjid mimbar", "kotak_amal pot", true),
            PlaceRow("ri_kolam_renang", "Tepi Kolam Renang", "lantai", "kota", "mewah", "payung kelapa", "bangku pot", true),
            PlaceRow("ri_taman_belakang", "Taman Belakang", "taman", "bukit", "modern", "ayunan bunga pohon", "bangku pot", true)
        ))

        addPack("Olahraga & Taman", listOf(
            PlaceRow("ot_stadion", "Stadion Sepak Bola", "rumput", "kota", "", "gawang bendera lampu", "bangku pagar", true),
            PlaceRow("ot_futsal", "Lapangan Futsal", "rumput", "kota", "", "gawang lampu", "pagar bangku", true),
            PlaceRow("ot_lintasan", "Lintasan Lari", "tanah", "bukit", "", "bendera pohon", "bangku pagar", true),
            PlaceRow("ot_badminton", "GOR Bulutangkis", "lantai", "dinding", "", "lampu bendera", "bangku peti", true),
            PlaceRow("ot_gym", "Area Gym", "lantai", "dinding", "", "rak drum tv", "bangku peti", true),
            PlaceRow("ot_taman_kelinci", "Taman Bermain Anak", "taman", "desa", "", "ayunan ayunan pohon", "bunga bangku", true),
            PlaceRow("ot_skatepark", "Taman Skateboard", "aspal", "kota", "", "lampu pohon", "pagar bangku", true),
            PlaceRow("ot_taman_kota_sore", "Taman Kota Sore", "taman", "kota", "", "pohon lampu bunga", "bangku pot", true),
            PlaceRow("ot_panahan", "Lapangan Panahan", "rumput", "gunung", "", "bendera pohon", "pagar bangku", true),
            PlaceRow("ot_taman_air", "Waterpark Ceria", "lantai", "kota", "", "payung kelapa", "bangku pot", true)
        ))

        addPack("Transportasi", listOf(
            PlaceRow("tr_stasiun_kereta", "Peron Stasiun Kereta", "lantai", "kota", "gedung", "lampu bangku", "peti lampu", true),
            PlaceRow("tr_bandara", "Ruang Tunggu Bandara", "lantai", "kota", "modern", "sofa tv pot", "bangku pot", true),
            PlaceRow("tr_pelabuhan", "Pelabuhan Kapal", "dermaga", "laut", "", "perahu peti drum", "lampu peti"),
            PlaceRow("tr_terminal_bus", "Terminal Bus", "aspal", "kota", "kontrakan", "lampu kios", "bangku drum", true),
            PlaceRow("tr_halte", "Halte Bus Kota", "aspal", "kota", "", "bangku lampu pohon", "pot pagar", true),
            PlaceRow("tr_tol", "Jalan Tol Panjang", "aspal", "bukit", "", "lampu lampu", "pagar"),
            PlaceRow("tr_spbu", "Halaman SPBU", "aspal", "desa", "modern", "lampu drum", "pot pagar", true),
            PlaceRow("tr_rel_desa", "Perlintasan Kereta", "tanah", "desa", "gubuk", "pagar lampu", "semak pohon", true),
            PlaceRow("tr_landasan", "Landasan Pesawat", "aspal", "bukit", "", "lampu bendera", "drum"),
            PlaceRow("tr_dermagamotor", "Dermaga Perahu Kecil", "dermaga", "sungai", "", "perahu bambu", "drum batu")
        ))

        addPack("Kerajaan & Sejarah", listOf(
            PlaceRow("ks_istana_depan", "Gerbang Istana", "batu", "gunung", "kastil", "bendera obor bendera", "bunga obor", true),
            PlaceRow("ks_singgasana", "Ruang Singgasana", "lantai", "dinding", "", "bendera obor meja", "pot obor", true),
            PlaceRow("ks_taman_raja", "Taman Kerajaan", "taman", "gunung", "kastil", "bunga ayunan bunga", "pot bangku", true),
            PlaceRow("ks_benteng", "Benteng Kuno", "batu", "tebing", "", "candi obor", "batu karang"),
            PlaceRow("ks_pendopo", "Pendopo Agung", "lantai", "gunung", "joglo", "bendera obor", "pot bangku", true),
            PlaceRow("ks_pasar_kuno", "Pasar Kuno", "tanah", "desa", "gubuk", "kios obor kios", "peti drum", true),
            PlaceRow("ks_arena", "Arena Turnamen", "pasir", "bukit", "", "bendera obor tenda", "pagar drum", true),
            PlaceRow("ks_desa_kuno", "Desa Era Majapahit", "tanah", "gunung", "limasan", "lumbung obor", "jerami pagar", true),
            PlaceRow("ks_pelabuhan_kuno", "Pelabuhan Rempah", "dermaga", "laut", "panggung", "perahu peti", "drum obor"),
            PlaceRow("ks_candi_surya", "Kuil Matahari", "batu", "gurun", "", "candi obor", "batu obor")
        ))

        addPack("Fantasi & Ajaib", listOf(
            PlaceRow("fa_negeri_awan", "Kerajaan Di Awan", "salju", "gunung", "kastil", "bendera bunga", "bunga lampu"),
            PlaceRow("fa_hutan_peri", "Hutan Peri", "taman", "hutan", "", "bunga pohon bunga", "bunga obor"),
            PlaceRow("fa_danau_sihir", "Danau Kristal", "sungai", "gua", "", "karang obor", "bunga batu"),
            PlaceRow("fa_menara_sihir", "Menara Penyihir", "batu", "hutan", "kastil", "obor rak", "peti obor"),
            PlaceRow("fa_desa_kurcaci", "Desa Kurcaci", "rumput", "bukit", "honai", "lumbung bunga", "pagar peti"),
            PlaceRow("fa_gua_naga", "Gua Naga Api", "batu", "gua", "", "karang obor karang", "obor batu"),
            PlaceRow("fa_pulau_melayang", "Pulau Melayang", "rumput", "angkasa", "", "pohon karang", "bunga batu"),
            PlaceRow("fa_taman_pelangi", "Taman Pelangi", "taman", "bukit", "", "bunga ayunan bunga", "bunga pot"),
            PlaceRow("fa_pintu_portal", "Gerbang Dimensi", "batu", "angkasa", "", "candi obor", "karang obor"),
            PlaceRow("fa_rumah_permen", "Desa Permen", "taman", "bukit", "modern", "bunga bunga", "pot bangku")
        ))

        addPack("Luar Angkasa & Sci-Fi", listOf(
            PlaceRow("sf_bulan", "Permukaan Bulan", "bulan", "angkasa", "", "karang batu", "batu karang"),
            PlaceRow("sf_mars", "Dataran Merah Mars", "pasir", "angkasa", "", "karang batu", "drum peti"),
            PlaceRow("sf_stasiun_angkasa", "Stasiun Luar Angkasa", "lantai", "angkasa", "", "tv rak lampu", "peti drum"),
            PlaceRow("sf_kota_cyber", "Kota Masa Depan", "aspal", "kota", "modern", "lampu tv lampu", "drum pot"),
            PlaceRow("sf_hanggar", "Hanggar Pesawat", "lantai", "dinding", "", "drum peti lampu", "rak peti"),
            PlaceRow("sf_lab_robot", "Laboratorium Robot", "lantai", "dinding", "", "tv rak meja", "drum peti"),
            PlaceRow("sf_planet_es", "Planet Es", "salju", "angkasa", "", "karang karang", "batu"),
            PlaceRow("sf_kubah_oksigen", "Kubah Pertanian Mars", "kebun", "angkasa", "modern", "pohon lampu", "pot drum"),
            PlaceRow("sf_observatorium", "Observatorium", "batu", "angkasa", "modern", "lampu karang", "batu"),
            PlaceRow("sf_arena_laser", "Arena Laser", "aspal", "angkasa", "", "lampu karang", "drum obor")
        ))

        addPack("Salju & Kutub", listOf(
            PlaceRow("sl_desa_salju", "Desa Salju", "salju", "gunung", "honai", "pinus pinus", "pagar obor"),
            PlaceRow("sl_igloo", "Kampung Igloo", "salju", "bukit", "honai", "pinus obor", "batu peti"),
            PlaceRow("sl_danau_beku", "Danau Beku", "salju", "gunung", "", "pinus karang", "batu"),
            PlaceRow("sl_hutan_salju", "Hutan Pinus Salju", "salju", "hutan", "", "pinus pinus pinus", "batu"),
            PlaceRow("sl_kutub_utara", "Kutub Utara", "salju", "laut", "", "karang karang", "batu"),
            PlaceRow("sl_resort_ski", "Arena Ski", "salju", "gunung", "modern", "pinus bendera", "bangku pagar"),
            PlaceRow("sl_pondok_salju", "Pondok Kayu Salju", "salju", "bukit", "gubuk", "pinus obor", "jerami peti"),
            PlaceRow("sl_jembatan_es", "Jembatan Es", "salju", "tebing", "", "karang pinus", "batu"),
            PlaceRow("sl_goa_es", "Gua Es Biru", "salju", "gua", "", "karang karang", "batu"),
            PlaceRow("sl_pohon_natal", "Alun-alun Musim Dingin", "salju", "kota", "", "pinus lampu pinus", "bangku pot")
        ))

        addPack("Gurun & Timur Tengah", listOf(
            PlaceRow("gr_oasis", "Oasis Gurun", "pasir", "gurun", "", "kelapa tenda", "batu peti"),
            PlaceRow("gr_piramida", "Lembah Piramida", "pasir", "gurun", "", "candi batu", "kaktus batu"),
            PlaceRow("gr_pasar_gurun", "Pasar Rempah Gurun", "pasir", "gurun", "warung", "tenda kios tenda", "peti drum"),
            PlaceRow("gr_kemah_badui", "Kemah Gurun Malam", "pasir", "gurun", "", "tenda obor tenda", "peti batu"),
            PlaceRow("gr_kanyon", "Ngarai Merah", "pasir", "tebing", "", "karang kaktus", "batu"),
            PlaceRow("gr_kaktus_valley", "Lembah Kaktus", "pasir", "gurun", "", "kaktus kaktus", "batu kaktus"),
            PlaceRow("gr_kota_pasir", "Kota Pasir Kuno", "pasir", "gurun", "bata", "sumur kelapa", "peti obor"),
            PlaceRow("gr_sumur_tua", "Sumur Di Gurun", "pasir", "gurun", "", "sumur kelapa", "batu peti"),
            PlaceRow("gr_bukit_pasir", "Bukit Pasir Senja", "pasir", "gurun", "", "kaktus batu", "batu"),
            PlaceRow("gr_istana_pasir", "Gerbang Istana Pasir", "pasir", "gurun", "kastil", "kelapa obor", "peti obor")
        ))

        addPack("Horor & Misteri", listOf(
            PlaceRow("hm_kuburan_tua", "Tepi Makam Tua", "tanah", "kuburan", "", "pohon_beringin nisan nisan", "obor nisan"),
            PlaceRow("hm_rumah_angker", "Rumah Kosong Tua", "rumput", "kuburan", "mewah", "pohon_beringin pagar", "obor nisan"),
            PlaceRow("hm_sumur_keramat", "Sumur Tua Sepi", "tanah", "kuburan", "", "sumur pohon_beringin", "obor nisan"),
            PlaceRow("hm_pohon_beringin", "Bawah Pohon Beringin", "rumput", "kuburan", "", "pohon_beringin obor", "nisan keranda"),
            PlaceRow("hm_sekolah_malam", "Sekolah Tengah Malam", "tanah", "hutan", "gedung", "bendera lampu", "pagar"),
            PlaceRow("hm_gudang_gelap", "Gudang Kosong", "lantai", "dinding", "", "peti drum peti", "rak drum"),
            PlaceRow("hm_lorong_rs", "Lorong Klinik Sepi", "lantai", "dinding", "", "kasur lampu", "bangku pot"),
            PlaceRow("hm_desa_kosong", "Desa Tak Berpenghuni", "tanah", "bukit", "gubuk", "pagar bambu", "drum batu"),
            PlaceRow("hm_dermaga_kabut", "Dermaga Berkabut", "dermaga", "laut", "", "perahu lampu", "drum peti"),
            PlaceRow("hm_jembatan_sepi", "Jembatan Sunyi", "aspal", "hutan", "", "lampu bambu", "pagar batu")
        ))

        addPack("Festival & Acara", listOf(
            PlaceRow("fe_panggung_17", "Panggung 17 Agustus", "tanah", "desa", "", "bendera bendera lampu", "bangku drum", true),
            PlaceRow("fe_karnaval", "Jalan Karnaval", "aspal", "kota", "", "bendera lampu tenda", "bangku pot", true),
            PlaceRow("fe_wedding", "Pelaminan Taman", "taman", "bukit", "", "bunga tenda bunga", "pot bangku", true),
            PlaceRow("fe_pasar_rakyat", "Arena Pasar Rakyat", "tanah", "desa", "", "ayunan kios obor", "tenda drum", true),
            PlaceRow("fe_lampion", "Festival Lampion", "taman", "kota", "", "lampu pohon lampu", "bunga bangku", true),
            PlaceRow("fe_ulang_tahun", "Pesta Ulang Tahun", "taman", "desa", "modern", "meja tenda bunga", "bangku pot", true),
            PlaceRow("fe_konser_outdoor", "Panggung Konser", "rumput", "kota", "", "lampu bendera lampu", "drum pagar", true),
            PlaceRow("fe_bazar_ramadan", "Bazar Takjil", "aspal", "desa", "", "kios payung kios", "obor meja", true),
            PlaceRow("fe_syukuran", "Halaman Syukuran", "tanah", "desa", "joglo", "tenda meja", "bangku pot", true),
            PlaceRow("fe_pesta_pantai", "Pesta Kembang Api", "pasir", "laut", "", "obor tenda kelapa", "bangku drum", true)
        ))
    }

    private data class PlaceRow(
        val id: String,
        val name: String,
        val ground: String,
        val horizon: String,
        val house: String,
        val bl: String,
        val sm: String,
        val safe: Boolean = false
    )
}

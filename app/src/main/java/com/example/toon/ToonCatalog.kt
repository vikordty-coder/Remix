package com.example.toon

import android.graphics.Color

private fun c(hex: String): Int = Color.parseColor(hex)

object ToonCatalog {

    val PEOPLE: Map<String, PersonSpec> = linkedMapOf(
        // Kehidupan Petani
        "petani" to PersonSpec(c("#f3dcae"), "o", "caping", "p", ""),
        "ibu_tani" to PersonSpec(c("#c94f7c"), "r", "caping", "w", ""),
        "juragan" to PersonSpec(c("#7b1fa8"), "p", "peci", "p", "kumis"),
        "kakek_tani" to PersonSpec(c("#8a6a3a"), "p", "caping", "u", "jenggot"),
        "anak_tani" to PersonSpec(c("#e0a020"), "o", "caping", "a", ""),
        "peternak" to PersonSpec(c("#a8432a"), "k", "koboi", "p", "kumis"),
        "pemetik_teh" to PersonSpec(c("#2f8f5a"), "r", "caping", "k", "tas"),
        "pekebun" to PersonSpec(c("#5a7a2a"), "o", "topi", "p", ""),
        "penyuluh" to PersonSpec(c("#c8b070"), "p", "topi", "p", "kacamata"),
        "pemanen" to PersonSpec(c("#4a6ab0"), "g", "ikat", "p", ""),
        "tengkulak" to PersonSpec(c("#444a55"), "j", "peci", "b", "kacamata"),
        "maling_padi" to PersonSpec(c("#22262e"), "g", "ikat", "p", "maling"),
        "petani_julid" to PersonSpec(c("#c8642a"), "k", "caping", "w", "julid"),
        "juragan_pelit" to PersonSpec(c("#2a6a4a"), "p", "peci", "b", "pelit kumis"),
        // Kehidupan Nelayan
        "nelayan" to PersonSpec(c("#1f6fd0"), "g", "topi", "p", ""),
        "nelayan_tua" to PersonSpec(c("#3a6a80"), "p", "topi", "u", "jenggot"),
        "istri_nelayan" to PersonSpec(c("#d8662a"), "r", "kerudung", "w", ""),
        "anak_pantai" to PersonSpec(c("#f0b020"), "g", "", "a", ""),
        "kapten" to PersonSpec(c("#1c2e5a"), "j", "pelaut", "u", "kumis"),
        "penyelam" to PersonSpec(c("#222c38"), "p", "ikat", "p", "kacamata"),
        "juragan_ikan" to PersonSpec(c("#8a2a40"), "p", "peci", "b", "kumis"),
        "penjual_ikan" to PersonSpec(c("#2a8a8a"), "c", "caping", "k", ""),
        "pembuat_perahu" to PersonSpec(c("#9a6a3a"), "o", "ikat", "p", ""),
        "penjaga_mercusuar" to PersonSpec(c("#d8a020"), "p", "pet", "u", "jenggot"),
        "pelaut_muda" to PersonSpec(c("#f4f4f4"), "g", "pelaut", "p", ""),
        "maling_ikan" to PersonSpec(c("#1a2a3a"), "g", "ikat", "p", "maling"),
        "nelayan_julid" to PersonSpec(c("#d84a3a"), "g", "topi", "p", "julid"),
        "tauke_pelit" to PersonSpec(c("#8a6a1a"), "j", "pet", "b", "pelit kacamata"),
        // Kehidupan Desa
        "warga" to PersonSpec(c("#8a7a24"), "p", "pet", "p", ""),
        "ibu" to PersonSpec(c("#e8392b"), "b", "", "w", ""),
        "pak_rt" to PersonSpec(c("#2a6a9a"), "k", "peci", "p", "kacamata"),
        "kepala_desa" to PersonSpec(c("#8a7040"), "j", "peci", "p", "kumis"),
        "hansip" to PersonSpec(c("#4a7a3a"), "p", "pet", "p", "kumis"),
        "ustaz" to PersonSpec(c("#f4f0e4"), "h", "peci", "p", "jenggot"),
        "bidan" to PersonSpec(c("#e8f4f8"), "s", "kerudung", "w", ""),
        "tukang_pos" to PersonSpec(c("#e8702a"), "p", "topi", "p", "tas"),
        "nenek" to PersonSpec(c("#8a5a8a"), "r", "", "u", "kacamata"),
        "pemuda" to PersonSpec(c("#333333"), "p", "ikat", "a", ""),
        "gadis_desa" to PersonSpec(c("#e86a9a"), "r", "", "k", ""),
        "dukun_pijat" to PersonSpec(c("#5a4030"), "h", "ikat", "u", ""),
        "maling" to PersonSpec(c("#202028"), "g", "ikat", "p", "maling"),
        "ibu_julid" to PersonSpec(c("#d8387a"), "b", "", "w", "julid"),
        "bapak_pelit" to PersonSpec(c("#5a5a3a"), "k", "peci", "b", "pelit kumis"),
        "ibu_cerewet" to PersonSpec(c("#d8487a"), "r", "", "k", "julid"),
        // Pedagang Kecil
        "penjual" to PersonSpec(c("#e8602b"), "c", "koki", "p", ""),
        "penjual_bakso" to PersonSpec(c("#2a7ad8"), "c", "topi", "p", "kumis"),
        "penjual_es" to PersonSpec(c("#30b8c8"), "c", "pet", "p", ""),
        "penjual_jamu" to PersonSpec(c("#7a9a2a"), "r", "caping", "k", "tas"),
        "penjual_sayur" to PersonSpec(c("#3a9a4a"), "c", "kerudung", "w", ""),
        "penjual_sate" to PersonSpec(c("#b02a2a"), "c", "peci", "p", "kumis"),
        "penjual_buah" to PersonSpec(c("#e8a020"), "c", "caping", "p", ""),
        "penjual_mainan" to PersonSpec(c("#9a4ac8"), "k", "topi", "a", "tas"),
        "penjual_balon" to PersonSpec(c("#e84a8a"), "g", "pet", "p", ""),
        "pemilik_warung" to PersonSpec(c("#6a7a8a"), "b", "", "w", "kacamata"),
        "penjual_kopi" to PersonSpec(c("#6a3a1a"), "c", "ikat", "b", "kumis"),
        "preman" to PersonSpec(c("#2a2a2a"), "p", "ikat", "a", "kumis jenggot"),
        "pembeli_julid" to PersonSpec(c("#8a3ab0"), "b", "", "k", "julid"),
        "pembeli_pelit" to PersonSpec(c("#3a7a8a"), "k", "topi", "p", "pelit"),
        // Kehidupan Sekolah
        "murid_laki" to PersonSpec(c("#f4f4f4"), "s", "topi", "a", "tas"),
        "murid_perempuan" to PersonSpec(c("#f4f4f4"), "s", "", "k", "tas"),
        "guru" to PersonSpec(c("#8a7a4a"), "j", "", "p", "kacamata"),
        "bu_guru" to PersonSpec(c("#3a7a6a"), "r", "kerudung", "w", "kacamata"),
        "kepala_sekolah" to PersonSpec(c("#3a3a4a"), "j", "peci", "u", "kacamata"),
        "pramuka" to PersonSpec(c("#a8854a"), "p", "pet", "a", ""),
        "satpam" to PersonSpec(c("#f4f4f4"), "s", "pet", "p", "kumis"),
        "penjaga_kantin" to PersonSpec(c("#d85a3a"), "c", "kerudung", "w", ""),
        "penjaga_sekolah" to PersonSpec(c("#5a6a7a"), "p", "topi", "u", ""),
        "juara_kelas" to PersonSpec(c("#2a4a9a"), "j", "", "a", "kacamata"),
        "anak_nakal" to PersonSpec(c("#d83a2a"), "g", "topi", "a", ""),
        "pustakawan" to PersonSpec(c("#7a5a8a"), "b", "", "w", "kacamata"),
        "tukang_contek" to PersonSpec(c("#f4f4f4"), "s", "topi", "a", "julid tas"),
        "murid_julid" to PersonSpec(c("#f4f4f4"), "s", "", "k", "julid"),
        "murid_pelit" to PersonSpec(c("#f4f4f4"), "s", "", "a", "pelit kacamata"),
        // Kehidupan Keluarga
        "ayah" to PersonSpec(c("#2a6ab0"), "k", "", "p", "kumis"),
        "bunda" to PersonSpec(c("#d84a6a"), "r", "", "w", ""),
        "anak_sulung" to PersonSpec(c("#2a9a7a"), "p", "", "a", ""),
        "anak_bungsu" to PersonSpec(c("#f0c020"), "g", "", "k", ""),
        "bayi" to PersonSpec(c("#8ad0f0"), "b", "", "b", ""),
        "kakek" to PersonSpec(c("#7a6a5a"), "k", "peci", "u", "kacamata"),
        "nenek_rajut" to PersonSpec(c("#a86a9a"), "r", "kerudung", "u", "kacamata"),
        "paman" to PersonSpec(c("#3a8a3a"), "g", "pet", "p", "jenggot"),
        "bibi" to PersonSpec(c("#e88a2a"), "b", "", "k", ""),
        "sepupu" to PersonSpec(c("#6a4ac8"), "p", "topi", "a", ""),
        "menantu" to PersonSpec(c("#4a5a6a"), "j", "", "p", ""),
        "tante_julid" to PersonSpec(c("#c82a8a"), "r", "", "w", "julid kacamata"),
        "om_pelit" to PersonSpec(c("#6a4a2a"), "k", "", "b", "pelit kumis"),
        "anak_manja" to PersonSpec(c("#ff8ab0"), "b", "pet", "a", ""),
        "anak_pelit" to PersonSpec(c("#e0a020"), "p", "", "a", "pelit"),
        "anak_jahil" to PersonSpec(c("#2f8fd8"), "p", "", "a", ""),
        // Pekerjaan Unik
        "pesulap" to PersonSpec(c("#2a1a3a"), "j", "sulap", "p", "kumis"),
        "badut" to PersonSpec(c("#f0d020"), "b", "sulap", "a", ""),
        "koki" to PersonSpec(c("#f8f8f8"), "c", "koki", "p", "kumis"),
        "astronot" to PersonSpec(c("#e8eef4"), "p", "helm", "p", ""),
        "pemadam" to PersonSpec(c("#c83020"), "g", "helm", "p", ""),
        "dokter" to PersonSpec(c("#f4f8fa"), "j", "", "p", "kacamata"),
        "pelukis" to PersonSpec(c("#6a8a9a"), "c", "pet", "u", "jenggot"),
        "penjinak_ular" to PersonSpec(c("#c87a20"), "h", "ikat", "b", "kumis"),
        "montir" to PersonSpec(c("#2a4a7a"), "o", "topi", "p", ""),
        "penyiar" to PersonSpec(c("#8a2a7a"), "k", "helm", "w", "kacamata"),
        "penggali_sumur" to PersonSpec(c("#7a5030"), "p", "helm", "p", ""),
        "copet" to PersonSpec(c("#3a2a3a"), "g", "pet", "p", "maling"),
        "rekan_julid" to PersonSpec(c("#2a8a7a"), "k", "", "p", "julid"),
        "bos_pelit" to PersonSpec(c("#3a3a5a"), "j", "", "b", "pelit kacamata"),
        // Hantu & Mistis (custom rendered by ToonGhosts.kt)
        "pocong" to PersonSpec(c("#f1f5f9"), "h", "ikat", "p", "topeng"),
        "kuntilanak" to PersonSpec(c("#f8fafc"), "r", "", "w", ""),
        "tuyul" to PersonSpec(c("#b8e6d5"), "p", "", "a", ""),
        "genderuwo" to PersonSpec(c("#2c2023"), "p", "", "p", ""),
        "sundel_bolong" to PersonSpec(c("#ecfdf5"), "r", "", "w", ""),
        "hantu_putih" to PersonSpec(c("#e0f2fe"), "h", "", "p", ""),
        "wewe_gombel" to PersonSpec(c("#4c1d95"), "r", "", "w", ""),
        "jalangkung" to PersonSpec(c("#7f1d1d"), "p", "", "p", ""),
        // Petualangan
        "petualang" to PersonSpec(c("#b08a4a"), "p", "koboi", "p", "tas"),
        "pendaki" to PersonSpec(c("#d84a2a"), "k", "topi", "p", "tas"),
        "bajak_laut" to PersonSpec(c("#7a1a1a"), "g", "bajak", "p", "jenggot"),
        "pemburu_harta" to PersonSpec(c("#5a6a3a"), "o", "koboi", "a", "tas"),
        "ksatria" to PersonSpec(c("#9aa4b0"), "p", "helm", "p", ""),
        "putri" to PersonSpec(c("#e86ac0"), "r", "mahkota", "w", ""),
        "raja" to PersonSpec(c("#8a1a6a"), "h", "mahkota", "u", "jenggot"),
        "pemanah" to PersonSpec(c("#2a6a3a"), "p", "ikat", "k", "tas"),
        "penjelajah" to PersonSpec(c("#c8b070"), "j", "topi", "u", "kacamata"),
        "ninja" to PersonSpec(c("#1a1a22"), "p", "ikat", "p", "topeng"),
        "pilot" to PersonSpec(c("#4a3a2a"), "j", "helm", "p", "kacamata"),
        "bandit" to PersonSpec(c("#5a2a1a"), "g", "koboi", "p", "maling"),
        "pemandu_julid" to PersonSpec(c("#7a8a3a"), "p", "topi", "p", "julid"),
        "saudagar_pelit" to PersonSpec(c("#a8641a"), "h", "peci", "b", "pelit jenggot"),
        // Cerita Misteri
        "detektif" to PersonSpec(c("#8a6a40"), "j", "detektif", "p", ""),
        "asisten_detektif" to PersonSpec(c("#4a5a7a"), "k", "pet", "a", "kacamata"),
        "sosok_bertopeng" to PersonSpec(c("#161620"), "h", "ikat", "p", "topeng"),
        "penjaga_malam" to PersonSpec(c("#3a3a2a"), "p", "peci", "u", "kumis"),
        "wanita_misterius" to PersonSpec(c("#3a1a3a"), "r", "kerudung", "w", "topeng"),
        "pria_berjubah" to PersonSpec(c("#22303a"), "h", "detektif", "p", "kumis"),
        "polisi" to PersonSpec(c("#6a5a3a"), "s", "pet", "p", "kumis"),
        "saksi" to PersonSpec(c("#7a8a8a"), "b", "", "k", ""),
        "tersangka" to PersonSpec(c("#5a2a2a"), "g", "topi", "b", "jenggot"),
        "profesor" to PersonSpec(c("#e8e4d8"), "j", "", "u", "kacamata"),
        "penyihir" to PersonSpec(c("#2a1a5a"), "h", "sulap", "w", ""),
        "maling_misterius" to PersonSpec(c("#14141c"), "h", "detektif", "p", "maling"),
        "tetangga_julid" to PersonSpec(c("#d8642a"), "r", "kerudung", "w", "julid"),
        "tuan_pelit" to PersonSpec(c("#2a1a2a"), "j", "sulap", "u", "pelit kumis"),
        // Sepak Bola
        "pemain_merah" to PersonSpec(c("#d62828"), "g", "", "a", ""),
        "pemain_biru" to PersonSpec(c("#1d4ed8"), "g", "", "p", ""),
        "pemain_garuda" to PersonSpec(c("#c81e1e"), "s", "ikat_garuda", "a", ""),
        "striker" to PersonSpec(c("#f4b400"), "g", "", "a", ""),
        "kapten_bola" to PersonSpec(c("#0f766e"), "p", "ikat", "p", ""),
        "kiper" to PersonSpec(c("#22c55e"), "p", "topi", "p", ""),
        "kiper_lawan" to PersonSpec(c("#f97316"), "p", "", "p", ""),
        "wasit" to PersonSpec(c("#1f2937"), "g", "", "p", "kumis"),
        "hakim_garis" to PersonSpec(c("#eab308"), "k", "", "p", ""),
        "pelatih_bola" to PersonSpec(c("#1e3a8a"), "j", "topi", "u", "kumis"),
        "komentator_bola" to PersonSpec(c("#374151"), "j", "", "p", "kacamata"),
        "suporter_bola" to PersonSpec(c("#ef4444"), "p", "ikat_garuda", "a", ""),
        // Perang
        "tentara" to PersonSpec(c("#4b5d36"), "k", "helm_baja", "p", ""),
        "komandan" to PersonSpec(c("#364526"), "j", "baret", "p", "kumis"),
        "prajurit_musuh" to PersonSpec(c("#4b2024"), "k", "helm_baja", "p", "topeng"),
        "penembak_jitu" to PersonSpec(c("#2f3e2e"), "k", "ikat", "p", "kacamata"),
        "medis_perang" to PersonSpec(c("#eef4f0"), "s", "helm_baja", "w", "tas"),
        "pilot_tempur" to PersonSpec(c("#3b4252"), "j", "helm_tempur", "p", ""),
        "jenderal" to PersonSpec(c("#2d3f28"), "j", "baret", "u", "kumis"),
        "pejuang" to PersonSpec(c("#8c6d46"), "p", "ikat_garuda", "p", "tas"),
        "pengintai" to PersonSpec(c("#272b33"), "p", "ikat", "p", "topeng"),
        "ahli_bom" to PersonSpec(c("#5c3a21"), "o", "helm_baja", "p", "kacamata"),
        "ksatria_besi" to PersonSpec(c("#8b95a5"), "p", "helm", "p", ""),
        "raja_perang" to PersonSpec(c("#7f1d1d"), "h", "mahkota", "u", "jenggot")
    ) + ToonExtraCatalog.EXTRA_PEOPLE_BY_CAT.values.flatten().toMap()

    val ANIMALS: Map<String, AnimalSpec> = linkedMapOf(
        "kucing" to AnimalSpec(c("#e8922a"), "runcing", 4, 0.6f),
        "anjing" to AnimalSpec(c("#b07a45"), "jatuh", 4, 0.75f),
        "ayam" to AnimalSpec(c("#f4efe0"), "jengger", 2, 0.55f),
        "bebek" to AnimalSpec(c("#f8d840"), "paruh", 2, 0.55f),
        "kambing" to AnimalSpec(c("#d8d0c4"), "tanduk", 4, 0.85f),
        "sapi" to AnimalSpec(c("#f4f4f0"), "sapi", 4, 1.15f),
        "kerbau" to AnimalSpec(c("#5a5a66"), "tanduk", 4, 1.15f),
        "kelinci" to AnimalSpec(c("#f2eef4"), "panjang", 4, 0.55f),
        "monyet" to AnimalSpec(c("#8a5a34"), "bulat", 2, 0.7f),
        "gajah" to AnimalSpec(c("#9aa0ac"), "belalai", 4, 1.35f),
        "harimau" to AnimalSpec(c("#f08a20"), "bulat", 4, 1.0f),
        "burung_hantu" to AnimalSpec(c("#8a6a4a"), "hantu", 2, 0.6f),
        // Hewan tambahan dari referensi vektor
        "kuda" to AnimalSpec(c("#8b4a26"), "kuda", 4, 1.15f),
        "keledai" to AnimalSpec(c("#7c756d"), "keledai", 4, 0.9f),
        "singa" to AnimalSpec(c("#d69a3f"), "singa", 4, 1.1f),
        "macan_tutul" to AnimalSpec(c("#d9a14a"), "tutul", 4, 0.95f),
        "serigala" to AnimalSpec(c("#7b7d7a"), "serigala", 4, 0.9f),
        "rusa" to AnimalSpec(c("#9e7246"), "rusa", 4, 1.0f),
        "beruang_kutub" to AnimalSpec(c("#f0eee8"), "beruang", 4, 1.15f),
        "panda" to AnimalSpec(c("#f4f4f2"), "panda", 4, 1.05f),
        "burung_beo" to AnimalSpec(c("#d92b2b"), "beo", 2, 0.62f),
        "kalkun" to AnimalSpec(c("#5e4638"), "kalkun", 2, 0.72f),
        "penguin" to AnimalSpec(c("#1f2630"), "penguin", 2, 0.65f),
        "buaya" to AnimalSpec(c("#3f5a4a"), "buaya", 4, 1.05f),
        "katak" to AnimalSpec(c("#6b8c42"), "katak", 4, 0.52f),
        "kura_kura" to AnimalSpec(c("#8c6d36"), "kura", 4, 0.68f),
        "hiu" to AnimalSpec(c("#5d7484"), "hiu", 0, 1.15f),
        "orca" to AnimalSpec(c("#181c22"), "orca", 0, 1.25f),
        "gurita" to AnimalSpec(c("#b8352e"), "gurita", 0, 0.8f)
    )

    val FISH: Map<String, FishSpec> = linkedMapOf(
        // Air tawar (20)
        "koi" to FishSpec("Ikan Koi", c("#f4f1ea"), c("#fffdf8"), c("#f6e6d8"), 92f, 36f, "koi", "kumis"),
        "mas_koki" to FishSpec("Mas Koki", c("#ff8a1e"), c("#ffd27a"), c("#ffb04a"), 62f, 46f, "sisik", "jumbai"),
        "lele" to FishSpec("Lele", c("#2e3338"), c("#b9b2a4"), c("#3c4248"), 108f, 24f, "", "kumis sirippanjang"),
        "ikan_mas" to FishSpec("Ikan Mas", c("#9a8420"), c("#f2d578"), c("#c8922a"), 92f, 38f, "sisik", "kumis"),
        "nila" to FishSpec("Nila", c("#5d666c"), c("#cfd4d2"), c("#77808a"), 84f, 45f, "tegak", "duri"),
        "gabus" to FishSpec("Gabus", c("#4a3c1e"), c("#d8c48a"), c("#6a5a30"), 108f, 26f, "belang", "sirippanjang"),
        "gurami" to FishSpec("Gurami", c("#4f7896"), c("#d6dfe2"), c("#6a8aa0"), 80f, 50f, "sisik", ""),
        "cupang" to FishSpec("Cupang", c("#c3142c"), c("#e8485a"), c("#2338a8"), 54f, 24f, "", "jumbai layar"),
        "medaka" to FishSpec("Medaka", c("#a8a860"), c("#eeeccc"), c("#cfd08a"), 62f, 18f, "", ""),
        "loach" to FishSpec("Loach", c("#8a6428"), c("#e2c47a"), c("#a87a34"), 108f, 17f, "bintik", "kumis"),
        "belut" to FishSpec("Belut", c("#3a2e22"), c("#a89468"), c("#4a3c2c"), 120f, 14f, "", "belut"),
        "arwana" to FishSpec("Arwana", c("#b8a878"), c("#f2ecd4"), c("#d8a070"), 115f, 30f, "sisik", "kumis sirippanjang"),
        "sapu_sapu" to FishSpec("Sapu-sapu", c("#3a2c1c"), c("#8a7048"), c("#54402a"), 96f, 28f, "bintik", "layar kumis"),
        "patin" to FishSpec("Patin", c("#4c5862"), c("#e8ecee"), c("#5c6872"), 104f, 30f, "", "kumis layar"),
        "mujair" to FishSpec("Mujair", c("#3c4438"), c("#a8ac9a"), c("#4c5444"), 84f, 43f, "tegak", "duri"),
        "sepat" to FishSpec("Sepat", c("#8a7438"), c("#ddd0a0"), c("#b09448"), 70f, 38f, "belang", "kumis"),
        "baung" to FishSpec("Baung", c("#5a5a30"), c("#d8d0a0"), c("#7a7440"), 102f, 26f, "", "kumis"),
        "tawes" to FishSpec("Tawes", c("#8c969c"), c("#f0f2f2"), c("#d86a4a"), 86f, 35f, "sisik", ""),
        "botia" to FishSpec("Botia", c("#f2a81c"), c("#ffd870"), c("#e0481c"), 80f, 28f, "botia", "kumis"),
        "guppy" to FishSpec("Guppy", c("#8aa8b0"), c("#e8eee8"), c("#f0662a"), 48f, 17f, "bintik", "jumbai"),
        // Air laut (12)
        "kod" to FishSpec("Kod", c("#7a5236"), c("#eee4d8"), c("#8a6450"), 106f, 30f, "bintik", ""),
        "kerapu_emas" to FishSpec("Kerapu Emas", c("#9a7a20"), c("#e8cc70"), c("#c8a030"), 100f, 38f, "bintik", ""),
        "barakuda" to FishSpec("Barakuda", c("#6a7c8a"), c("#eef2f4"), c("#8a9aa8"), 125f, 22f, "titik", ""),
        "teri" to FishSpec("Teri", c("#3c6e9a"), c("#eef4f8"), c("#7a8a98"), 96f, 21f, "garis", ""),
        "makerel_biru" to FishSpec("Ikan Biru", c("#3a82c4"), c("#e4f0f8"), c("#8a7a5a"), 105f, 22f, "", "sirippanjang"),
        "kakap_merah" to FishSpec("Kakap Merah", c("#e82c28"), c("#ff9a80"), c("#ff5a40"), 76f, 44f, "sisik", "duri"),
        "herring" to FishSpec("Herring", c("#587a94"), c("#f0f4f6"), c("#8a9cac"), 104f, 24f, "garis", ""),
        "kembung" to FishSpec("Kembung", c("#1f6a96"), c("#e8f2f6"), c("#6a8aa8"), 104f, 26f, "zigzag", "sirip2"),
        "tuna" to FishSpec("Tuna", c("#2c48a0"), c("#dce4f0"), c("#2c48a0"), 104f, 34f, "garis", "sirip2"),
        "haddock" to FishSpec("Haddock", c("#7a6450"), c("#e4d8c8"), c("#44505c"), 98f, 32f, "noda", "layar"),
        "sebelah" to FishSpec("Ikan Sebelah", c("#5c3418"), c("#8a5a30"), c("#7a4a20"), 82f, 56f, "bintik", "sirippanjang"),
        "marlin" to FishSpec("Marlin", c("#1450c8"), c("#e8d0b0"), c("#1450c8"), 112f, 30f, "tegak", "layar paruh"),
        // Air payau (10)
        "molly" to FishSpec("Molly", c("#ff7f11"), c("#ffd580"), c("#ffa52e"), 76f, 28f, "molly", "layar"),
        "buntal_8" to FishSpec("Buntal 8", c("#d8b630"), c("#f3f0e0"), c("#8e9078"), 78f, 36f, "buntal8", ""),
        "sumpit" to FishSpec("Ikan Sumpit", c("#b8c8cc"), c("#eef4f4"), c("#7d94a0"), 88f, 32f, "sumpit", ""),
        "kitang" to FishSpec("Kitang", c("#c2a04c"), c("#e8d898"), c("#a68438"), 82f, 46f, "kitang", "duri"),
        "mono" to FishSpec("Mono", c("#c4cfd4"), c("#f2f6f8"), c("#3a424a"), 66f, 52f, "mono", "layar"),
        "chromide" to FishSpec("Chromide", c("#688c34"), c("#d84438"), c("#88a84e"), 80f, 34f, "chromide", "duri"),
        "tembakul" to FishSpec("Tembakul", c("#2b5c6e"), c("#b8a07a"), c("#286e82"), 98f, 22f, "tembakul", "layar"),
        "kepe_empat" to FishSpec("Kepe 4 Mata", c("#d2d8cc"), c("#e6e2b4"), c("#c2a4d0"), 74f, 48f, "kepe4", ""),
        "gobi_lebah" to FishSpec("Gobi Lebah", c("#f2c428"), c("#f6de68"), c("#8ce0b0"), 68f, 22f, "gobilebah", ""),
        "kodok_laut" to FishSpec("Toadfish", c("#7a6a50"), c("#c8b89a"), c("#6e5c42"), 96f, 28f, "toadfish", "kumis")
    )

    val PEDAGANG_CORE = setOf(
        "penjual", "penjual_bakso", "penjual_es", "penjual_jamu", "penjual_sayur",
        "penjual_sate", "penjual_buah", "penjual_mainan", "penjual_balon", "pemilik_warung", "penjual_kopi"
    )

    val SERU_PEDAGANG = setOf("preman", "pembeli_julid", "pembeli_pelit")

    val CHARACTER_CATEGORIES: Map<String, List<String>> = linkedMapOf(
        "Kehidupan Petani" to listOf("petani", "ibu_tani", "juragan", "kakek_tani", "anak_tani", "peternak", "pemetik_teh", "pekebun", "penyuluh", "pemanen", "tengkulak", "maling_padi", "petani_julid", "juragan_pelit"),
        "Kehidupan Nelayan" to listOf("nelayan", "nelayan_tua", "istri_nelayan", "anak_pantai", "kapten", "penyelam", "juragan_ikan", "penjual_ikan", "pembuat_perahu", "penjaga_mercusuar", "pelaut_muda", "maling_ikan", "nelayan_julid", "tauke_pelit"),
        "Kehidupan Desa" to listOf("warga", "ibu", "pak_rt", "kepala_desa", "hansip", "ustaz", "bidan", "tukang_pos", "nenek", "pemuda", "gadis_desa", "dukun_pijat", "maling", "ibu_julid", "bapak_pelit", "ibu_cerewet"),
        "Pedagang Kecil" to listOf("penjual", "penjual_bakso", "penjual_es", "penjual_jamu", "penjual_sayur", "penjual_sate", "penjual_buah", "penjual_mainan", "penjual_balon", "pemilik_warung", "penjual_kopi", "preman", "pembeli_julid", "pembeli_pelit"),
        "Kehidupan Sekolah" to listOf("murid_laki", "murid_perempuan", "guru", "bu_guru", "kepala_sekolah", "pramuka", "satpam", "penjaga_kantin", "penjaga_sekolah", "juara_kelas", "anak_nakal", "pustakawan", "tukang_contek", "murid_julid", "murid_pelit"),
        "Dunia Hewan" to ANIMALS.keys.toList(),
        "Kehidupan Keluarga" to listOf("ayah", "bunda", "anak_sulung", "anak_bungsu", "bayi", "kakek", "nenek_rajut", "paman", "bibi", "sepupu", "menantu", "tante_julid", "om_pelit", "anak_manja", "anak_pelit", "anak_jahil"),
        "Pekerjaan Unik" to listOf("pesulap", "badut", "koki", "astronot", "pemadam", "dokter", "pelukis", "penjinak_ular", "montir", "penyiar", "penggali_sumur", "copet", "rekan_julid", "bos_pelit"),
        "Petualangan" to listOf("petualang", "pendaki", "bajak_laut", "pemburu_harta", "ksatria", "putri", "raja", "pemanah", "penjelajah", "ninja", "pilot", "bandit", "pemandu_julid", "saudagar_pelit"),
        "Cerita Misteri" to listOf("detektif", "asisten_detektif", "sosok_bertopeng", "penjaga_malam", "wanita_misterius", "pria_berjubah", "polisi", "saksi", "tersangka", "profesor", "penyihir", "maling_misterius", "tetangga_julid", "tuan_pelit"),
        "Sepak Bola" to listOf("pemain_merah", "pemain_biru", "pemain_garuda", "striker", "kapten_bola", "kiper", "kiper_lawan", "wasit", "hakim_garis", "pelatih_bola", "komentator_bola", "suporter_bola"),
        "Perang" to listOf("tentara", "komandan", "prajurit_musuh", "penembak_jitu", "medis_perang", "pilot_tempur", "jenderal", "pejuang", "pengintai", "ahli_bom", "ksatria_besi", "raja_perang"),
        "Ikan Air Tawar" to FISH.keys.take(20),
        "Ikan Laut" to FISH.keys.drop(20).take(12),
        "Ikan Air Payau" to FISH.keys.drop(32),
        "Karakter Air" to listOf("si_air"),
        "Hantu & Mistis" to listOf("pocong", "kuntilanak", "tuyul", "genderuwo", "sundel_bolong", "hantu_putih", "wewe_gombel", "jalangkung", "hantu_pocong_lucu")
    ) + ToonExtraCatalog.EXTRA_PEOPLE_BY_CAT.mapValues { (_, list) -> list.map { it.first } }

    fun isCharacterValid(id: String): Boolean =
        id == "si_air" || PEOPLE.containsKey(id) || ANIMALS.containsKey(id) || FISH.containsKey(id)

    fun isAquaticCharacter(id: String): Boolean =
        FISH.containsKey(id) || id == "si_air" || id == "bebek" || id == "hiu" || id == "orca" || id == "gurita"

    fun isAnimalOrFish(id: String): Boolean =
        ANIMALS.containsKey(id) || FISH.containsKey(id) || id == "si_air"

    fun characterLabel(id: String): String =
        FISH[id]?.name ?: if (id == "si_air") "Si Air" else id.replace("_", " ").replaceFirstChar { it.uppercase() }

    val HOUSES: Map<String, String> = linkedMapOf(
        "joglo" to "Joglo Jawa",
        "limasan" to "Limasan",
        "panggung" to "Rumah Panggung",
        "gubuk" to "Gubuk Bambu",
        "bata" to "Rumah Bata",
        "modern" to "Rumah Modern",
        "gadang" to "Rumah Gadang",
        "honai" to "Honai",
        "warung" to "Warung",
        "nelayan" to "Rumah Nelayan",
        "kontrakan" to "Kontrakan",
        "mewah" to "Rumah Mewah",
        "gedung" to "Gedung Sekolah",
        "kastil" to "Istana",
        "masjid" to "Masjid",
        "mushola" to "Mushola",
        "spbu" to "SPBU",
        "warkop" to "Warung kopi",
        "kelontong" to "Toko kelontong",
        "toilet_umum" to "Toilet umum"
    )

    val TIME_WEATHER: Map<String, TimeWeatherSpec> = linkedMapOf(
        "subuh" to TimeWeatherSpec("subuh", "Subuh", c("#1c2a5a"), c("#f0a0a0"), c("#b8b4e8"), "kabut"),
        "pagi" to TimeWeatherSpec("pagi", "Pagi", c("#4ab0f0"), c("#ffeec0"), c("#fff0d8"), "matahari"),
        "siang" to TimeWeatherSpec("siang", "Siang", c("#2f95e8"), c("#d6fbff"), null, ""),
        "terik" to TimeWeatherSpec("terik", "Siang Terik", c("#1a78e0"), c("#fff6c8"), c("#fff4c0"), "matahari"),
        "sore" to TimeWeatherSpec("sore", "Sore", c("#6a7ac8"), c("#ffd080"), c("#ffd098"), "matahari"),
        "senja" to TimeWeatherSpec("senja", "Senja", c("#5a2a8a"), c("#ff8048"), c("#ffa878"), "matahari"),
        "maghrib" to TimeWeatherSpec("maghrib", "Maghrib", c("#24185a"), c("#d8507a"), c("#c890c8"), "bintang"),
        "malam" to TimeWeatherSpec("malam", "Malam", c("#050a28"), c("#1c3a78"), c("#8a98e0"), "bulan"),
        "tengah_malam" to TimeWeatherSpec("tengah_malam", "Tengah Malam", c("#01020c"), c("#0c1438"), c("#6a76b8"), "bulan"),
        "mendung" to TimeWeatherSpec("mendung", "Mendung", c("#5a6a78"), c("#b8c4cc"), c("#c0c8d0"), "awan"),
        "hujan" to TimeWeatherSpec("hujan", "Hujan", c("#3a4858"), c("#8a9aa8"), c("#a0b0c4"), "hujan"),
        "kabut" to TimeWeatherSpec("kabut", "Berkabut", c("#8aa8b8"), c("#e8eef0"), c("#e4ecec"), "kabut"),
        "pelangi" to TimeWeatherSpec("pelangi", "Sehabis Hujan", c("#3aa0e8"), c("#e0fff4"), null, "pelangi")
    )

    val GROUND_PALETTES: Map<String, List<Int>> = mapOf(
        "sawah" to listOf(c("#6ee814")),
        "tanah" to listOf(c("#86c43a"), c("#d8a868"), c("#b8854c")),
        "rumput" to listOf(c("#6cc032"), c("#80d040"), c("#a0e858")),
        "kebun" to listOf(c("#7a9a34"), c("#a8743c"), c("#7a4e24")),
        "teh" to listOf(c("#2f8a3a"), c("#c89a60"), c("#8a6a3a")),
        "hutan" to listOf(c("#3f7a2c"), c("#5a9a34"), c("#2f6a22")),
        "taman" to listOf(c("#70c838"), c("#e0c090"), c("#ff8ab0")),
        "aspal" to listOf(c("#7cc83a"), c("#6a7078"), c("#8a9098")),
        "pasir" to listOf(c("#f0d080"), c("#f6dc98"), c("#d8b468")),
        "salju" to listOf(c("#e8f4ff"), c("#ffffff"), c("#c0d8f0")),
        "batu" to listOf(c("#6a6a68"), c("#8a8880"), c("#55534e")),
        "bulan" to listOf(c("#6a6080"), c("#8a80a0"), c("#4a4260")),
        "lantai" to listOf(c("#a86a38"), c("#d89a58"), c("#8a5228")),
        "dermaga" to listOf(c("#1678b0"), c("#b87c44"), c("#7a4a20")),
        "laut" to listOf(c("#0a6a98")),
        "sungai" to listOf(c("#6cb832")),
        "pantai" to listOf(c("#f2d488")),
        "stadion" to listOf(c("#2fa84a"), c("#238c3a"), c("#3ac058")),
        "medan_perang" to listOf(c("#6d5c45"), c("#504334"), c("#3d3328")),
        "atap" to listOf(c("#b84a2a"), c("#9a381d"), c("#c95a36")),
        "jembatan" to listOf(c("#6b7280"), c("#4b5563"), c("#9ca3af")),
        "parkir" to listOf(c("#475569"), c("#334155"), c("#64748b")),
        "teras_rumah" to listOf(c("#e5d5bc"), c("#c9b08e"), c("#f3e8d2")),
        "kandang" to listOf(c("#9a7242"), c("#7d582e"), c("#b88e56"))
    )

    val CROPS: Map<String, CropSpec> = linkedMapOf(
        "padi" to CropSpec("Padi", "padi", c("#36a838"), null, 0.7f),
        "jagung" to CropSpec("Jagung", "classic", c("#3fae30"), c("#ffd21a"), 1.0f),
        "cabai" to CropSpec("Cabai", "classic", c("#27882e"), c("#e3231b"), 0.5f),
        "tomat" to CropSpec("Tomat", "classic", c("#319a34"), c("#f0381c"), 0.6f),
        "terong" to CropSpec("Terong", "classic", c("#319a34"), c("#6a2a9a"), 0.55f),
        "singkong" to CropSpec("Singkong", "classic", c("#2f9a3a"), c("#a8743c"), 0.95f),
        "semangka" to CropSpec("Semangka", "classic", c("#1f7a2a"), c("#1f7a2a"), 0.35f),
        "kubis" to CropSpec("Kubis", "classic", c("#b8e878"), null, 0.35f),
        "bawang" to CropSpec("Bawang merah", "classic", c("#3aa83a"), c("#b8387a"), 0.5f),
        "wortel" to CropSpec("Wortel", "classic", c("#2f9a3a"), c("#ff8a1a"), 0.5f),
        "tebu" to CropSpec("Tebu", "classic", c("#8ab83a"), null, 1.3f),
        "kangkung" to CropSpec("Kangkung", "classic", c("#5a9a2a"), null, 0.35f),
        "timun" to CropSpec("Timun", "classic", c("#319a34"), c("#5ab82a"), 0.9f),
        "bunga_matahari" to CropSpec("Bunga matahari", "classic", c("#3a8a2a"), c("#ffd21a"), 0.95f),
        // BARU (21)
        "kelapa_sawit" to CropSpec("Kelapa sawit", "palem", c("#2e8b2e"), c("#c2410c"), 2.2f),
        "kelapa" to CropSpec("Kelapa", "palem", c("#38a832"), c("#7a9a20"), 2.6f),
        "karet" to CropSpec("Karet", "pohon", c("#2f7d32"), null, 2.0f),
        "kopi" to CropSpec("Kopi", "semak", c("#1f6b2c"), c("#c8202c"), 0.9f),
        "kakao" to CropSpec("Kakao", "pohon", c("#3a7a2a"), c("#d97a12"), 1.4f),
        "cengkeh" to CropSpec("Cengkeh", "pohon", c("#276b30"), c("#d8584a"), 1.8f),
        "mangga" to CropSpec("Mangga", "pohon", c("#2f8a34"), c("#f2b01e"), 1.8f),
        "jeruk" to CropSpec("Jeruk", "pohon", c("#2c7a30"), c("#ff8c1a"), 1.3f),
        "pisang" to CropSpec("Pisang", "lebar", c("#4caf2e"), c("#f8d21c"), 1.7f),
        "pepaya" to CropSpec("Pepaya", "lebar", c("#3d9a30"), c("#f59a23"), 1.6f),
        "nanas" to CropSpec("Nanas", "roset", c("#5a9a58"), c("#f0a81c"), 0.6f),
        "kacang_panjang" to CropSpec("Kacang panjang", "semak", c("#4aa832"), c("#8ac83a"), 1.1f),
        "kedelai" to CropSpec("Kedelai", "semak", c("#66a82e"), c("#c8b060"), 0.6f),
        "sorgum" to CropSpec("Sorgum", "rumpun", c("#5aa030"), c("#a8441c"), 1.4f),
        "ubi_jalar" to CropSpec("Ubi jalar", "roset", c("#3f8f3a"), c("#a8448a"), 0.35f),
        "kentang" to CropSpec("Kentang", "semak", c("#4c9a3c"), c("#e8e0f8"), 0.5f),
        "bayam" to CropSpec("Bayam", "roset", c("#3aaa38"), null, 0.45f),
        "sawi" to CropSpec("Sawi", "roset", c("#8ac840"), null, 0.45f),
        "melon" to CropSpec("Melon", "roset", c("#4a9a38"), c("#c8e070"), 0.4f),
        "stroberi" to CropSpec("Stroberi", "roset", c("#2f8a30"), c("#e8202c"), 0.35f),
        "tembakau" to CropSpec("Tembakau", "lebar", c("#6ab028"), null, 1.0f),
        // Extra 20
        "durian" to CropSpec("Durian", "pohon", c("#2f6e2c"), c("#a8b83a"), 2.2f),
        "rambutan" to CropSpec("Rambutan", "pohon", c("#2f8034"), c("#e0302a"), 1.7f),
        "alpukat" to CropSpec("Alpukat", "pohon", c("#33722e"), c("#4a6a20"), 1.8f),
        "nangka" to CropSpec("Nangka", "pohon", c("#2a7030"), c("#b8b030"), 2.0f),
        "jambu" to CropSpec("Jambu", "pohon", c("#3a8a34"), c("#f06070"), 1.4f),
        "sukun" to CropSpec("Sukun", "lebar", c("#3a8a30"), c("#9ac040"), 1.9f),
        "salak" to CropSpec("Salak", "palem", c("#3a8a3a"), c("#7a3a1a"), 0.8f),
        "sagu" to CropSpec("Sagu", "palem", c("#4a9a3a"), c("#a87a30"), 2.3f),
        "kacang_tanah" to CropSpec("Kacang tanah", "roset", c("#5aa832"), c("#d8b070"), 0.35f),
        "talas" to CropSpec("Talas", "lebar", c("#3a9a48"), c("#a8784a"), 0.7f),
        "jahe" to CropSpec("Jahe", "rumpun", c("#4a9a30"), c("#d8b060"), 0.8f),
        "kunyit" to CropSpec("Kunyit", "lebar", c("#58a830"), c("#f0a010"), 0.7f),
        "lada" to CropSpec("Lada", "semak", c("#2a6a2a"), c("#4a8a2a"), 1.3f),
        "vanili" to CropSpec("Vanili", "semak", c("#4a9a40"), c("#8aa030"), 1.2f),
        "buncis" to CropSpec("Buncis", "semak", c("#3a9a30"), c("#9ad040"), 0.9f),
        "pare" to CropSpec("Pare", "semak", c("#4aa030"), c("#b8d840"), 1.0f),
        "labu" to CropSpec("Labu", "roset", c("#3a8a30"), c("#f08a1a"), 0.4f),
        "seledri" to CropSpec("Seledri", "roset", c("#6ac040"), null, 0.4f),
        "brokoli" to CropSpec("Brokoli", "semak", c("#3a8a50"), c("#2a6a20"), 0.5f),
        "buah_naga" to CropSpec("Buah naga", "rumpun", c("#3a8a3a"), c("#e0308a"), 1.0f)
    )

    val WET_CROPS = setOf("padi", "kangkung")

    val SHOTS: Map<String, ShotPreset> = mapOf(
        "lebar" to ShotPreset(1.5f, 4.6f, 12f, 1.2f, 0f),
        "medium" to ShotPreset(0.8f, 2.4f, 7f, 1.3f, 0f),
        "close" to ShotPreset(0.3f, 1.9f, 4.3f, 1.7f, 0f),
        "atas" to ShotPreset(0.1f, 14f, 9f, 0f, 0f),
        "rendah" to ShotPreset(-1f, 0.8f, 5.4f, 1.35f, 0f),
        "detail" to ShotPreset(0.4f, 4f, 4.6f, 0.7f, 0.8f),
        "samping_kiri" to ShotPreset(-4.5f, 2.8f, 5.4f, 1.4f, 0f),
        "samping_kanan" to ShotPreset(4.5f, 2.8f, 5.4f, 1.4f, 0f),
        "jauh" to ShotPreset(2f, 9f, 21f, 0f, -2f)
    )

    // Prop seating height & display label
    val ALAS: Map<String, Pair<String, Float>> = linkedMapOf(
        "pos_ronda" to ("Pos ronda" to 48f),
        "pos_bambu" to ("Pos ronda bambu" to 48f),
        "pos_tembok" to ("Pos ronda tembok" to 48f),
        "pos_biru" to ("Pos ronda seng biru" to 48f),
        "gardu" to ("Gardu" to 48f),
        "gazebo" to ("Gazebo kayu" to 48f),
        "bangku" to ("Bangku" to 0f),
        "kursi" to ("Kursi" to 0f),
        "tikar" to ("Tikar" to -30f),
        "batu" to ("Batu" to 0f),
        "saung" to ("Saung" to 40f),
        "kasur" to ("Kasur" to 8f),
        "warung" to ("Meja warung" to 0f),
        "gerobak_siomay" to ("Gerobak siomay" to 0f),
        "warung_jajan" to ("Warung jajanan" to 0f),
        "gerobak_bakso" to ("Gerobak mie bakso" to 0f),
        "gerobak_kayu" to ("Gerobak jualan kayu" to 0f),
        "gerobak_ketoprak" to ("Gerobak ketoprak" to 0f),
        "gerobak_es" to ("Gerobak es" to 0f),
        "gerobak_gorengan" to ("Gerobak gorengan" to 0f),
        "toko_utama" to ("Toko utama souvenir" to 0f),
        "pikap" to ("Mobil pikap" to 0f),
        "mobil_putih" to ("Mobil sport putih" to 0f),
        "mobil_biru" to ("Mobil sport biru" to 0f),
        "motor_merah" to ("Motor sport merah" to 0f),
        "motor_biru" to ("Motor sport biru" to 0f),
        "motor_matic" to ("Motor matic" to 0f),
        "sajadah" to ("Sajadah" to -26f),
        "tikar_masjid" to ("Karpet/Tikar masjid" to -26f),
        "meja_makan" to ("Meja makan" to 0f)
    )

    val SIDE_PROPS = listOf(
        "gazebo", "gerobak_siomay", "warung_jajan", "gerobak_bakso", "gerobak_kayu",
        "gerobak_ketoprak", "gerobak_es", "gerobak_gorengan",
        "pikap", "mobil_putih", "mobil_biru", "motor_merah", "motor_biru", "motor_matic"
    )

    val VEHICLES: Map<String, String> = mapOf(
        "motor_merah" to "motor",
        "motor_biru" to "motor",
        "motor_matic" to "motor",
        "pikap" to "mobil",
        "mobil_putih" to "mobil",
        "mobil_biru" to "mobil",
        "gerobak_bakso" to "gerobak",
        "gerobak_siomay" to "gerobak",
        "gerobak_kayu" to "gerobak",
        "gerobak_ketoprak" to "gerobak",
        "gerobak_es" to "gerobak",
        "gerobak_gorengan" to "gerobak",
        "warung_jajan" to "gerobak"
    )

    val POSES = setOf("duduk", "jongkok", "tidur", "berdiri")

    val ITEMS: Map<String, ItemSpec> = linkedMapOf(
        "hp" to ItemSpec("hp", "Elektronik", "HP"),
        "laptop" to ItemSpec("laptop", "Elektronik", "Laptop"),
        "kamera" to ItemSpec("kamera", "Elektronik", "Kamera"),
        "radio" to ItemSpec("radio", "Elektronik", "Radio"),
        "televisi" to ItemSpec("televisi", "Rumah", "Televisi", true),
        "kipas_angin" to ItemSpec("kipas_angin", "Rumah", "Kipas angin"),
        "setrika" to ItemSpec("setrika", "Rumah", "Setrika"),
        "selimut" to ItemSpec("selimut", "Rumah", "Selimut", true),
        "pot_bunga" to ItemSpec("pot_bunga", "Rumah", "Pot bunga"),
        "tas_belanja" to ItemSpec("tas_belanja", "Tas", "Tas belanja"),
        "tas_tangan" to ItemSpec("tas_tangan", "Tas", "Tas tangan"),
        "ransel" to ItemSpec("ransel", "Tas", "Ransel"),
        "koper" to ItemSpec("koper", "Tas", "Koper"),
        "gantungan_kunci" to ItemSpec("gantungan_kunci", "Souvenir", "Gantungan kunci"),
        "mug" to ItemSpec("mug", "Souvenir", "Mug"),
        "kaos" to ItemSpec("kaos", "Souvenir", "Kaos"),
        "boneka" to ItemSpec("boneka", "Souvenir", "Boneka"),
        "payung_lipat" to ItemSpec("payung_lipat", "Souvenir", "Payung"),
        "kado" to ItemSpec("kado", "Souvenir", "Kado"),
        "bakso" to ItemSpec("bakso", "Makanan", "Semangkuk bakso"),
        "es" to ItemSpec("es", "Makanan", "Es"),
        "gorengan" to ItemSpec("gorengan", "Makanan", "Gorengan"),
        "buku" to ItemSpec("buku", "Lainnya", "Buku"),
        "uang" to ItemSpec("uang", "Lainnya", "Uang"),
        "bunga" to ItemSpec("bunga", "Lainnya", "Bunga"),
        "balon" to ItemSpec("balon", "Lainnya", "Balon"),
        "pensil" to ItemSpec("pensil", "Sekolah", "Pensil"),
        "penghapus" to ItemSpec("penghapus", "Sekolah", "Penghapus"),
        "penggaris" to ItemSpec("penggaris", "Sekolah", "Penggaris"),
        "mainan" to ItemSpec("mainan", "Mainan", "Mobil-mobilan"),
        "sepatu" to ItemSpec("sepatu", "Pakaian", "Sepatu"),
        "keranjang" to ItemSpec("keranjang", "Alat kerja", "Keranjang", true),
        "karung" to ItemSpec("karung", "Alat kerja", "Karung", true),
        "cangkul" to ItemSpec("cangkul", "Alat kerja", "Cangkul"),
        "sabit" to ItemSpec("sabit", "Alat kerja", "Sabit"),
        "parang" to ItemSpec("parang", "Alat kerja", "Parang"),
        "kayu_bakar" to ItemSpec("kayu_bakar", "Alat kerja", "Kayu bakar", true),
        "batu_bata" to ItemSpec("batu_bata", "Bangunan", "Batu bata"),
        "genteng" to ItemSpec("genteng", "Bangunan", "Genteng"),
        "ban_bekas" to ItemSpec("ban_bekas", "Bekas", "Ban bekas", true),
        "botol_plastik" to ItemSpec("botol_plastik", "Bekas", "Botol plastik"),
        "kaleng_bekas" to ItemSpec("kaleng_bekas", "Bekas", "Kaleng bekas"),
        "kardus" to ItemSpec("kardus", "Bekas", "Kardus", true),
        "tempurung_kelapa" to ItemSpec("tempurung_kelapa", "Bekas", "Tempurung kelapa"),
        // Sepak Bola
        "bola_sepak" to ItemSpec("bola_sepak", "Sepak Bola", "Bola sepak"),
        "piala" to ItemSpec("piala", "Sepak Bola", "Piala emas"),
        "peluit" to ItemSpec("peluit", "Sepak Bola", "Peluit"),
        "kartu_merah" to ItemSpec("kartu_merah", "Sepak Bola", "Kartu merah"),
        "kartu_kuning" to ItemSpec("kartu_kuning", "Sepak Bola", "Kartu kuning"),
        "bendera_sudut" to ItemSpec("bendera_sudut", "Sepak Bola", "Bendera sudut"),
        // Perang
        "perisai" to ItemSpec("perisai", "Perang", "Perisai baja", true),
        "pedang" to ItemSpec("pedang", "Perang", "Pedang"),
        "teropong" to ItemSpec("teropong", "Perang", "Teropong"),
        "bendera_perang" to ItemSpec("bendera_perang", "Perang", "Bendera perang"),
        "kotak_p3k" to ItemSpec("kotak_p3k", "Perang", "Kotak P3K"),
        "walkie_talkie" to ItemSpec("walkie_talkie", "Perang", "Walkie talkie"),
        // Bulu Ayam, Masjid & Dapur Sehari-hari
        "bulu_ayam" to ItemSpec("bulu_ayam", "Hewan & Desa", "Bulu ayam"),
        "kemoceng" to ItemSpec("kemoceng", "Rumah", "Kemoceng bulu ayam"),
        "sajadah" to ItemSpec("sajadah", "Masjid & Ibadah", "Sajadah lipat"),
        "tasbih" to ItemSpec("tasbih", "Masjid & Ibadah", "Tasbih"),
        "kitab" to ItemSpec("kitab", "Masjid & Ibadah", "Kitab / Al-Qur'an"),
        "wajan" to ItemSpec("wajan", "Dapur", "Wajan penggorengan"),
        "panci" to ItemSpec("panci", "Dapur", "Panci masak"),
        "spatula" to ItemSpec("spatula", "Dapur", "Spatula / Sutil"),
        "piring" to ItemSpec("piring", "Dapur", "Piring nasi"),
        "gelas_teh" to ItemSpec("gelas_teh", "Dapur", "Gelas teh hangat"),
        "sapu" to ItemSpec("sapu", "Rumah", "Sapu lidi"),
        "ember_air" to ItemSpec("ember_air", "Rumah", "Ember air"),
        "kendi" to ItemSpec("kendi", "Dapur", "Kendi tanah"),
        "tampah" to ItemSpec("tampah", "Dapur", "Tampah bambu"),
        "senter" to ItemSpec("senter", "Misteri", "Senter"),
        "lilin" to ItemSpec("lilin", "Misteri", "Lilin menyala"),
        // Barang sehari-hari
        "dompet" to ItemSpec("dompet", "Barang sehari-hari", "Dompet"),
        "jam_tangan" to ItemSpec("jam_tangan", "Barang sehari-hari", "Jam tangan"),
        "kunci" to ItemSpec("kunci", "Barang sehari-hari", "Kunci"),
        "kacamata" to ItemSpec("kacamata", "Barang sehari-hari", "Kacamata"),
        "pulpen" to ItemSpec("pulpen", "Barang sehari-hari", "Pulpen"),
        "botol_minum" to ItemSpec("botol_minum", "Barang sehari-hari", "Botol minum"),
        "gelas" to ItemSpec("gelas", "Barang sehari-hari", "Gelas"),
        "sendok" to ItemSpec("sendok", "Barang sehari-hari", "Sendok"),
        "garpu" to ItemSpec("garpu", "Barang sehari-hari", "Garpu"),
        "kipas_tangan" to ItemSpec("kipas_tangan", "Barang sehari-hari", "Kipas tangan"),
        "handuk" to ItemSpec("handuk", "Barang sehari-hari", "Handuk"),
        "cermin" to ItemSpec("cermin", "Barang sehari-hari", "Cermin"),
        // Peralatan rumah
        "gayung" to ItemSpec("gayung", "Peralatan rumah", "Gayung"),
        "lap" to ItemSpec("lap", "Peralatan rumah", "Lap"),
        "pel" to ItemSpec("pel", "Peralatan rumah", "Pel"),
        "gunting" to ItemSpec("gunting", "Peralatan rumah", "Gunting"),
        "obeng" to ItemSpec("obeng", "Peralatan rumah", "Obeng"),
        "palu" to ItemSpec("palu", "Peralatan rumah", "Palu"),
        "tang" to ItemSpec("tang", "Peralatan rumah", "Tang"),
        "gergaji" to ItemSpec("gergaji", "Peralatan rumah", "Gergaji"),
        // Peralatan pekerjaan
        "sekop" to ItemSpec("sekop", "Peralatan pekerjaan", "Sekop"),
        "arit" to ItemSpec("arit", "Peralatan pekerjaan", "Arit"),
        "garpu_taman" to ItemSpec("garpu_taman", "Peralatan pekerjaan", "Garpu taman"),
        "penyiram_tanaman" to ItemSpec("penyiram_tanaman", "Peralatan pekerjaan", "Penyiram tanaman"),
        "pancing" to ItemSpec("pancing", "Peralatan pekerjaan", "Pancing"),
        "jaring_ikan" to ItemSpec("jaring_ikan", "Peralatan pekerjaan", "Jaring ikan"),
        // Makanan dan minuman
        "nasi_bungkus" to ItemSpec("nasi_bungkus", "Makanan & minuman", "Nasi bungkus"),
        "roti" to ItemSpec("roti", "Makanan & minuman", "Roti"),
        "pisang" to ItemSpec("pisang", "Makanan & minuman", "Pisang"),
        "apel" to ItemSpec("apel", "Makanan & minuman", "Apel"),
        "mangga" to ItemSpec("mangga", "Makanan & minuman", "Mangga"),
        "es_teh" to ItemSpec("es_teh", "Makanan & minuman", "Es teh"),
        "kopi" to ItemSpec("kopi", "Makanan & minuman", "Kopi"),
        "susu" to ItemSpec("susu", "Makanan & minuman", "Susu"),
        "mie_instan" to ItemSpec("mie_instan", "Makanan & minuman", "Mie instan"),
        // Barang lainnya
        "bola" to ItemSpec("bola", "Barang lainnya", "Bola"),
        "mikrofon" to ItemSpec("mikrofon", "Barang lainnya", "Mikrofon"),
        "helm" to ItemSpec("helm", "Barang lainnya", "Helm"),
        "topi" to ItemSpec("topi", "Barang lainnya", "Topi"),
        "jaket" to ItemSpec("jaket", "Barang lainnya", "Jaket")
    )

    val LARGE_ITEMS: Set<String> = ITEMS.values.filter { it.isLarge }.map { it.id }.toSet()

    val EXPRESSIONS = listOf(
        "senang", "sedih", "marah", "bingung", "kaget", "takut", "ketawa", "berpikir", "datar", "tidur"
    )

    val CHARACTER_ACTIONS: List<Pair<String, String>> = listOf(
        "" to "Otomatis",
        "ganti" to "Ganti-ganti",
        "diam" to "Diam",
        "bicara" to "Bicara",
        "jalan" to "Jalan",
        "kabur" to "Lari / Kabur",
        "lompat" to "Lompat",
        "senang" to "Senang",
        "tunjuk" to "Tunjuk",
        "goreng" to "Goreng / Masak",
        "cangkul" to "Cangkul",
        "tuang" to "Tuang",
        "semprot" to "Semprot",
        "tarik" to "Tarik",
        "bisik" to "Bisik",
        "duduk" to "Duduk",
        "jongkok" to "Jongkok",
        "tidur" to "Tidur",
        "melayang" to "Melayang"
    )

    val OVERLAY_ANIMS = listOf(
        "" to "Diam",
        "jalan" to "Jalan",
        "lari" to "Lari",
        "lompat" to "Lompat",
        "makan" to "Makan",
        "terbang" to "Terbang",
        "renang" to "Renang"
    )

    val CAM_SHOT_OPTIONS = listOf(
        "" to "Ikut naskah",
        "close" to "Close-up",
        "medium" to "Medium",
        "lebar" to "Wide",
        "atas" to "Atas",
        "rendah" to "Rendah",
        "detail" to "Detail",
        "samping_kiri" to "Samping kiri",
        "samping_kanan" to "Samping kanan",
        "jauh" to "Jauh"
    )

    val CAM_MOVE_OPTIONS = listOf(
        "" to "Ikut naskah",
        "statis" to "Statis",
        "in" to "Zoom in",
        "out" to "Zoom out",
        "kiri" to "Pan kiri",
        "kanan" to "Pan kanan",
        "tilt" to "Tilt"
    )

    val PLACES_BY_CATEGORY: Map<String, List<PlaceSpec>>
    val ALL_PLACES: Map<String, PlaceSpec>

    init {
        val byCat = linkedMapOf<String, MutableList<PlaceSpec>>()
        val all = linkedMapOf<String, PlaceSpec>()

        // 15 requested story categories x 10 backgrounds = 150 themed locations (first in picker)
        for (tp in ToonThemePlaces.PLACES) {
            byCat.getOrPut(tp.category) { mutableListOf() }.add(tp)
            all[tp.id] = tp
        }

        fun p(cat: String, id: String, name: String, ground: String, horizon: String, house: String, bl: String, sm: String, safe: Boolean = false) {
            val spec = PlaceSpec(
                id = id,
                name = name,
                category = cat,
                ground = ground,
                horizon = horizon,
                defaultHouse = house,
                backProps = if (bl.isBlank()) emptyList() else bl.split(" "),
                sideProps = if (sm.isBlank()) emptyList() else sm.split(" "),
                isSafe = safe
            )
            byCat.getOrPut(cat) { mutableListOf() }.add(spec)
            all[id] = spec
        }

        // Core 110 locations
        val cp = "Kehidupan Petani"
        p(cp, "sawah", "Sawah luas", "sawah", "gunung", "limasan", "kelapa", "kelapa pisang")
        p(cp, "sawah_saung", "Sawah dengan saung", "sawah", "gunung", "", "saung kelapa pisang", "orangsawah semak")
        p(cp, "terasering", "Sawah terasering", "sawah", "teras", "gubuk", "kelapa bambu", "semak batu")
        p(cp, "lumbung_padi", "Halaman lumbung", "tanah", "gunung", "joglo", "lumbung jerami", "jerami peti")
        p(cp, "ladang", "Ladang jagung & pisang", "kebun", "bukit", "gubuk", "pisang pisang bambu", "pisang semak")
        p(cp, "kebun_teh", "Kebun teh", "teh", "gunung", "", "pinus pinus saung", "semak")
        p(cp, "kebun_bambu", "Kebun bambu", "rumput", "hutan", "gubuk", "bambu bambu", "bambu semak")
        p(cp, "peternakan", "Peternakan", "kandang", "bukit", "bata", "kandang_sapi kandang_ayam pagar", "jerami palungan drum", true)
        p(cp, "pasar_tani", "Pasar hasil panen", "tanah", "desa", "warung", "kios kios", "peti payung")
        p(cp, "tepi_irigasi", "Tepi irigasi", "sungai", "gunung", "", "kincir kelapa bambu", "batu semak")
        p(cp, "sawah_kincir", "Sawah kincir angin", "sawah", "bukit", "", "kincir saung kincir", "orangsawah")
        // Extra farm places
        p(cp, "sawah_gunung", "Sawah kaki gunung", "sawah", "gunung", "gubuk", "kelapa bambu", "orangsawah")
        p(cp, "sawah_desa", "Sawah tepi desa", "sawah", "bukit", "joglo", "kelapa pisang lumbung", "orangsawah jerami")
        p(cp, "sawah_bambu", "Sawah pinggir bambu", "sawah", "hutan", "gubuk", "bambu bambu saung", "semak")
        p(cp, "sawah_pinus", "Sawah dan pinus", "sawah", "gunung", "limasan", "pinus pinus", "batu semak")
        p(cp, "sawah_bukit", "Sawah perbukitan", "sawah", "teras", "panggung", "kelapa saung kelapa", "semak")
        p(cp, "sawah_lumbung", "Sawah dan lumbung", "sawah", "gunung", "joglo", "lumbung lumbung", "jerami peti")
        p(cp, "jalan_tani", "Jalan tani", "tanah", "teras", "gubuk", "kelapa saung pisang", "jerami semak")
        p(cp, "kebun_sayur", "Kebun sayur", "kebun", "gunung", "bata", "pisang saung", "semak pagar")

        val cn = "Kehidupan Nelayan"
        p(cn, "laut", "Laut dekat pantai", "laut", "laut", "nelayan", "kelapa perahu", "kelapa batu")
        p(cn, "dermaga", "Dermaga kayu", "dermaga", "laut", "nelayan", "perahu perahu", "drum peti")
        p(cn, "tengah_laut", "Tengah laut", "laut", "laut", "", "", "")
        p(cn, "kampung_nelayan", "Kampung nelayan", "pasir", "laut", "nelayan", "jaring kelapa jaring", "perahu drum")
        p(cn, "pasar_ikan", "Pasar ikan", "aspal", "laut", "warung", "kios payung kios", "peti drum")
        p(cn, "mercusuar", "Mercusuar", "rumput", "laut", "", "mercusuar batu", "batu karang pagar")
        p(cn, "pulau", "Pulau kecil", "pasir", "laut", "gubuk", "kelapa kelapa kelapa", "batu semak")
        p(cn, "teluk_karang", "Teluk berkarang", "laut", "tebing", "", "karang karang", "karang")
        p(cn, "bengkel_perahu", "Bengkel perahu", "pasir", "laut", "gubuk", "perahu perahu", "peti drum")
        p(cn, "muara", "Muara sungai", "sungai", "hutan", "panggung", "bambu kelapa jaring", "bambu perahu")
        p(cn, "tpi", "Tempat pelelangan ikan", "lantai", "dinding", "", "peti meja peti", "drum peti")
        p(cn, "pantai_tebing", "Pantai tebing", "pasir", "tebing", "", "kelapa karang", "batu")
        p(cn, "pesisir_desa", "Desa pesisir", "pasir", "laut", "panggung", "kelapa jaring perahu", "drum")

        val cd = "Kehidupan Desa"
        p(cd, "kampung", "Jalan kampung", "tanah", "gunung", "limasan", "kelapa pagar", "pisang pagar semak")
        p(cd, "balai_desa", "Balai desa", "rumput", "bukit", "joglo", "bendera pohon", "bangku bunga")
        p(cd, "pos_ronda", "Pos ronda", "tanah", "hutan", "", "pos_ronda bambu lampu", "lampu bangku obor")
        p(cd, "gapura_desa", "Gapura desa", "aspal", "gunung", "bata", "gapura kelapa", "pagar bunga")
        p(cd, "warung_desa", "Depan warung", "tanah", "desa", "warung", "pohon motor", "bangku drum")
        p(cd, "sumur_desa", "Sumur desa", "rumput", "bukit", "gubuk", "sumur pisang", "drum semak")
        p(cd, "lapangan", "Lapangan desa", "rumput", "gunung", "", "pohon gawang pohon", "bendera bangku")
        p(cd, "jembatan_sungai", "Tepi sungai desa", "sungai", "hutan", "panggung", "bambu pohon", "batu bambu")
        p(cd, "pasar_desa", "Pasar desa", "tanah", "desa", "warung", "kios kios kios", "payung peti")
        p(cd, "rumah_adat", "Halaman rumah adat", "rumput", "gunung", "gadang", "kelapa bendera", "pot bunga")
        p(cd, "kampung_pinus", "Desa pegunungan", "rumput", "gunung", "honai", "pinus pinus", "pinus batu")
        p(cd, "desa_gunung", "Desa kaki gunung", "tanah", "gunung", "joglo", "kelapa bambu pisang", "pagar semak")
        p(cd, "desa_bukit", "Desa perbukitan", "rumput", "bukit", "panggung", "pinus pinus", "batu pagar")
        p(cd, "desa_hutan", "Desa tepi hutan", "tanah", "hutan", "gubuk", "bambu pisang", "semak lampu")
        p(cd, "jalan_kampung", "Jalan kampung aspal", "aspal", "bukit", "limasan", "kelapa pisang", "lampu pagar")
        p(cd, "halaman_joglo", "Halaman joglo", "tanah", "gunung", "joglo", "pisang kelapa", "bangku lampu")

        val ck = "Pedagang Kecil"
        p(ck, "pinggir_jalan", "Pinggir jalan", "aspal", "kota", "kontrakan", "lampu pohon", "motor drum")
        p(ck, "pasar", "Pasar tradisional", "tanah", "desa", "warung", "kios payung kios", "peti kios")
        p(ck, "depan_sekolah", "Depan sekolah", "aspal", "desa", "gedung", "bendera pohon", "pagar motor")
        p(ck, "alun_alun", "Alun-alun", "rumput", "kota", "", "pohon lampu pohon", "bangku bunga")
        p(ck, "terminal", "Terminal", "aspal", "kota", "kontrakan", "lampu motor lampu", "bangku drum")
        p(ck, "gang", "Gang sempit", "aspal", "desa", "kontrakan", "pot drum", "pot motor")
        p(ck, "pasar_malam", "Pasar malam", "tanah", "kota", "", "kios ayunan kios", "obor lampu")
        p(ck, "taman_kota", "Taman kota", "taman", "kota", "", "pohon ayunan pohon", "bunga bangku lampu")
        p(ck, "pantai_wisata", "Pantai wisata", "pasir", "laut", "", "kelapa payung kelapa", "payung batu")
        p(ck, "kios_rumah", "Depan rumah pembeli", "tanah", "bukit", "bata", "pagar pisang", "pot pagar")
        p(ck, "stasiun", "Depan stasiun", "lantai", "kota", "gedung", "lampu bangku", "peti lampu")
        p(ck, "toko_utama", "Toko utama", "lantai", "dinding", "", "", "")

        val cs = "Kehidupan Sekolah"
        p(cs, "sekolah", "Halaman sekolah", "tanah", "bukit", "gedung", "bendera pohon", "pohon bangku")
        p(cs, "kelas", "Ruang kelas", "lantai", "kelas", "", "lemari meja rak", "meja bangku")
        p(cs, "perpustakaan", "Perpustakaan", "lantai", "dinding", "", "rak rak rak", "meja rak")
        p(cs, "lapangan_sekolah", "Lapangan olahraga", "rumput", "desa", "gedung", "gawang bendera", "bangku")
        p(cs, "kantin", "Kantin sekolah", "lantai", "dinding", "warung", "kios meja", "meja bangku")
        p(cs, "ruang_guru", "Ruang guru", "lantai", "dinding", "", "rak meja lemari", "pot meja")
        p(cs, "gerbang", "Gerbang sekolah", "aspal", "desa", "gedung", "gapura", "pagar motor")
        p(cs, "taman_sekolah", "Taman sekolah", "taman", "bukit", "gedung", "pohon bunga", "bangku bunga pot")
        p(cs, "uks", "Ruang UKS", "lantai", "dinding", "", "kasur lemari kasur", "pot meja")
        p(cs, "kemah", "Perkemahan pramuka", "rumput", "hutan", "", "tenda bendera tenda", "pinus obor")
        p(cs, "upacara", "Lapangan upacara", "aspal", "gunung", "gedung", "bendera", "pot pohon")

        val ch = "Dunia Hewan"
        p(ch, "padang", "Padang rumput", "rumput", "bukit", "", "pohon pohon", "semak bunga batu")
        p(ch, "hutan_hewan", "Hutan rindang", "hutan", "hutan", "", "pohon bambu pohon", "pohon semak batu")
        p(ch, "kandang_ternak", "Kandang ternak", "tanah", "bukit", "bata", "kandang pagar", "jerami drum")
        p(ch, "savana", "Sabana", "pasir", "bukit", "", "pohon batu", "semak batu")
        p(ch, "kolam", "Kolam bebek", "sungai", "hutan", "gubuk", "bambu pisang", "batu bunga")
        p(ch, "halaman_rumah", "Halaman rumah", "rumput", "desa", "limasan", "pagar pisang", "pot bunga kandang")
        p(ch, "gunung_batu", "Lereng berbatu", "batu", "gunung", "", "karang pinus", "batu batu")
        p(ch, "kebun_binatang", "Kebun binatang", "taman", "kota", "", "pagar pohon pagar", "bangku pot")
        p(ch, "lumbung_malam", "Lumbung padi", "tanah", "hutan", "", "lumbung lumbung", "jerami peti")
        p(ch, "kebun_pisang", "Kebun pisang", "kebun", "bukit", "", "pisang pisang pisang", "pisang semak")
        p(ch, "taman_bunga", "Taman bunga", "taman", "gunung", "", "bunga pohon bunga", "bunga bunga")

        val cf = "Kehidupan Keluarga"
        p(cf, "halaman", "Halaman rumah", "rumput", "bukit", "limasan", "pohon pagar", "pot bunga")
        p(cf, "ruang_tamu", "Ruang tamu", "lantai", "dinding", "", "lemari sofa tv", "pot meja")
        p(cf, "dapur", "Dapur", "lantai", "dapur", "", "kompor rak_piring kulkas", "tabung_gas galon", true)
        p(cf, "kamar", "Kamar tidur", "lantai", "dinding", "", "lemari kasur meja", "pot")
        p(cf, "teras", "Teras rumah", "lantai", "desa", "bata", "pot pot", "bangku pot")
        p(cf, "ruang_makan", "Ruang makan", "lantai", "dapur", "", "lemari meja_makan rak_piring", "bangku pot", true)
        p(cf, "kebun_belakang", "Kebun belakang", "kebun", "desa", "panggung", "pisang sumur", "pisang pagar")
        p(cf, "taman_bermain", "Taman bermain", "taman", "kota", "", "ayunan pohon ayunan", "bangku bunga")
        p(cf, "desa_nenek", "Rumah nenek", "tanah", "gunung", "joglo", "kelapa sumur", "pot pisang")
        p(cf, "piknik_pantai", "Piknik di pantai", "pasir", "laut", "", "kelapa payung", "batu payung")
        p(cf, "depan_rumah", "Depan rumah kota", "aspal", "kota", "mewah", "pohon lampu", "motor pagar")

        val cu = "Pekerjaan Unik"
        p(cu, "panggung_jalanan", "Panggung jalanan", "aspal", "kota", "kontrakan", "lampu bendera", "bangku peti")
        p(cu, "sirkus", "Tenda sirkus", "tanah", "desa", "", "tenda tenda", "peti drum bendera")
        p(cu, "bengkel", "Bengkel", "aspal", "dinding", "", "kompresor motor rak", "ban_bekas drum peti", true)
        p(cu, "rumah_sakit", "Klinik", "lantai", "dinding", "", "kasur lemari meja", "pot bangku")
        p(cu, "restoran", "Dapur restoran", "lantai", "dapur", "", "kompor kompor rak_piring", "wajan kulkas", true)
        p(cu, "studio_lukis", "Studio lukis", "lantai", "dinding", "", "rak meja lemari", "pot peti")
        p(cu, "studio_radio", "Studio siaran", "lantai", "dinding", "", "tv rak tv", "meja sofa")
        p(cu, "galian_sumur", "Lokasi gali sumur", "tanah", "bukit", "gubuk", "sumur batu", "drum batu")
        p(cu, "luar_angkasa", "Planet asing", "bulan", "angkasa", "", "karang karang", "batu karang")
        p(cu, "lokasi_kebakaran", "Jalan kota", "aspal", "kota", "mewah", "lampu", "drum lampu")
        p(cu, "pasar_atraksi", "Alun-alun atraksi", "tanah", "desa", "", "kios ayunan", "obor bangku")

        val ca = "Petualangan"
        p(ca, "hutan", "Hutan lebat", "hutan", "hutan", "", "pohon pinus pohon", "pohon semak batu")
        p(ca, "gurun", "Gurun pasir", "pasir", "gurun", "", "kaktus batu", "kaktus batu")
        p(ca, "puncak", "Puncak gunung", "salju", "gunung", "", "pinus karang", "batu pinus")
        p(ca, "gua", "Dalam gua", "batu", "gua", "", "karang obor karang", "karang obor")
        p(ca, "candi", "Candi kuno", "batu", "hutan", "", "candi", "batu obor semak")
        p(ca, "kapal_karam", "Pantai kapal karam", "pasir", "laut", "", "kapalkaram kelapa", "peti batu")
        p(ca, "kerajaan", "Halaman istana", "taman", "gunung", "kastil", "bendera bendera", "bunga obor")
        p(ca, "perkemahan", "Perkemahan", "rumput", "hutan", "", "tenda tenda", "pinus obor")
        p(ca, "sungai_hutan", "Sungai pedalaman", "sungai", "hutan", "panggung", "bambu pohon", "bambu batu")
        p(ca, "padang_salju", "Negeri salju", "salju", "bukit", "honai", "pinus pinus", "pinus batu")
        p(ca, "lembah", "Lembah tersembunyi", "rumput", "teras", "", "kincir pohon", "batu bunga")

        val cm = "Cerita Misteri"
        p(cm, "hutan_gelap", "Hutan sunyi", "hutan", "hutan", "gubuk", "pinus pohon pinus", "pohon batu")
        p(cm, "rumah_tua", "Rumah tua", "tanah", "hutan", "mewah", "pagar pohon", "batu pagar")
        p(cm, "gang_gelap", "Gang gelap", "aspal", "kota", "kontrakan", "lampu drum", "peti drum")
        p(cm, "kantor_detektif", "Kantor detektif", "lantai", "dinding", "", "rak meja lemari", "peti pot")
        p(cm, "gudang", "Gudang", "lantai", "dinding", "", "peti lemari peti", "drum peti")
        p(cm, "dermaga_sepi", "Dermaga sepi", "dermaga", "laut", "", "lampu perahu", "drum peti")
        p(cm, "candi_misteri", "Reruntuhan", "batu", "bukit", "", "candi", "obor karang")
        p(cm, "jalan_desa", "Jalan desa sepi", "tanah", "gunung", "limasan", "lampu bambu", "bambu lampu")
        p(cm, "kebun_bambu_m", "Rumpun bambu", "kebun", "hutan", "", "bambu bambu bambu", "bambu batu")
        p(cm, "kastil_tua", "Kastil tua", "batu", "gunung", "kastil", "obor obor", "karang batu")
        p(cm, "loteng", "Ruang bawah tanah", "batu", "gua", "", "peti rak peti", "obor drum")

        val csb = "Sepak Bola"
        p(csb, "stadion_utama", "Stadion utama", "stadion", "stadion", "", "lampu_stadion gawang papan_skor lampu_stadion", "bangku_cadangan bendera")
        p(csb, "stadion_malam", "Stadion final malam", "stadion", "stadion", "", "lampu_stadion gawang papan_skor lampu_stadion", "bangku_cadangan")
        p(csb, "lapangan_bola", "Lapangan bola desa", "stadion", "gunung", "", "gawang pohon gawang", "bendera bangku")
        p(csb, "gawang_penalti", "Area kotak penalti", "stadion", "stadion", "", "gawang lampu_stadion", "bendera papan_skor")
        p(csb, "stadion_hujan", "Stadion hujan lebat", "stadion", "stadion", "", "lampu_stadion gawang lampu_stadion", "bangku_cadangan")
        p(csb, "tribun_suporter", "Depan tribun suporter", "stadion", "stadion", "", "papan_skor lampu_stadion", "bangku_cadangan bendera")
        p(csb, "arena_futsal", "Lapangan futsal", "stadion", "dinding", "", "gawang papan_skor", "bangku")
        p(csb, "ruang_ganti", "Ruang ganti pemain", "lantai", "dinding", "", "lemari bangku lemari", "bangku peti")

        val cmj = "Masjid & Ibadah"
        p(cmj, "masjid", "Masjid kampung", "rumput", "desa", "masjid", "bedug tempat_wudhu lampu", "kotak_amal pot", true)
        p(cmj, "halaman_masjid", "Halaman masjid", "tanah", "desa", "masjid", "bedug menara_masjid pohon", "kotak_amal bangku", true)
        p(cmj, "dalam_masjid", "Dalam masjid", "lantai", "masjid", "", "mimbar tikar_masjid lentera_masjid", "sajadah kotak_amal", true)
        p(cmj, "tempat_wudhu", "Tempat wudhu", "lantai", "masjid", "mushola", "tempat_wudhu kendi pot", "sajadah lampu", true)
        p(cmj, "teras_masjid", "Serambi masjid", "lantai", "desa", "mushola", "bedug sajadah pot", "kotak_amal bangku", true)
        p(cmj, "dapur_masjid", "Dapur masjid", "lantai", "dapur", "", "kompor panci rak_piring", "galon tabung_gas", true)
        p(cmj, "dapur_kampung", "Dapur kampung", "tanah", "dapur", "", "kompor wajan magic_com", "kendi tampah", true)
        p(cmj, "dapur_pagi", "Dapur masak pagi", "lantai", "dapur", "", "kompor kulkas rak_piring", "magic_com galon", true)
        p(cmj, "kamar_mandi", "Kamar mandi desa", "lantai", "dinding", "", "tempat_wudhu kendi", "pot lampu", true)
        p(cmj, "halaman_jemuran", "Halaman jemuran", "tanah", "desa", "bata", "jemuran jemuran kelapa", "bulu_ayam pot", true)

        val ctt = "Tempat Tambahan"
        // Helper to show upgraded existing places in Tempat Tambahan without duplicating IDs in ALL_PLACES
        fun linkExisting(id: String) {
            all[id]?.let { existing -> byCat.getOrPut(ctt) { mutableListOf() }.add(existing) }
        }
        p(ctt, "desa", "Desa", "tanah", "desa", "joglo", "kelapa pisang pagar", "bunga pot semak", true)
        p(ctt, "perkotaan", "Perkotaan", "aspal", "kota", "modern", "lampu pohon lampu", "pot bangku motor", true)
        linkExisting("peternakan")
        p(ctt, "perkebunan", "Perkebunan", "kebun", "bukit", "gubuk", "pisang kelapa bambu", "peti semak", true)
        p(ctt, "jembatan", "Jembatan", "jembatan", "jembatan", "", "lampu lampu", "pagar", true)
        p(ctt, "spbu", "SPBU", "aspal", "desa", "spbu", "pompa_bensin papan_spbu pompa_bensin", "kerucut drum", true)
        p(ctt, "tempat_parkir", "Tempat parkir", "parkir", "kota", "", "papan_parkir palang_parkir lampu", "kerucut motor", true)
        linkExisting("sekolah")
        p(ctt, "pemakaman", "Pemakaman", "tanah", "kuburan", "", "pohon_beringin nisan nisan", "obor keranda", true)
        p(ctt, "atap_rumah", "Atap rumah", "atap", "atap", "", "antena_tv toren_air", "bulu_ayam", true)
        p(ctt, "teras_rumah", "Teras rumah", "teras_rumah", "teras_rumah", "", "pot bangku pot", "kendi lampu", true)
        p(ctt, "balkon", "Balkon", "lantai", "balkon", "", "pot bunga pot", "meja bangku", true)
        linkExisting("pinggir_jalan")
        linkExisting("pos_ronda")
        p(ctt, "saung", "Saung", "sawah", "gunung", "", "saung kelapa pisang", "orangsawah semak", true)
        p(ctt, "gubuk", "Gubuk", "tanah", "bukit", "gubuk", "jerami pisang", "lampu peti", true)
        p(ctt, "kandang_ayam", "Kandang ayam", "kandang", "desa", "", "kandang_ayam pagar bulu_ayam", "jerami ember_air", true)
        p(ctt, "kandang_sapi", "Kandang sapi", "kandang", "bukit", "bata", "kandang_sapi palungan pagar", "jerami drum", true)
        p(ctt, "kolam_ikan", "Kolam ikan", "sungai", "desa", "gubuk", "saung pancuran bambu", "batu bunga", true)
        p(ctt, "sumur", "Sumur", "rumput", "desa", "gubuk", "sumur pisang bambu", "kendi drum", true)
        p(ctt, "toilet_umum", "Toilet umum", "lantai", "desa", "toilet_umum", "keran_air pot", "drum lampu", true)
        p(ctt, "warung_kopi", "Warung kopi", "tanah", "desa", "warkop", "bangku meja pohon", "gelas_teh lampu", true)
        linkExisting("bengkel")
        p(ctt, "toko_kelontong", "Toko kelontong", "aspal", "desa", "kelontong", "rak_kelontong galon", "peti motor", true)

        val cpr = "Perang"
        p(cpr, "medan_perang", "Medan perang utama", "medan_perang", "medan_perang", "", "tank barikade meriam", "kawat_duri barikade")
        p(cpr, "parit_pertahanan", "Parit pertahanan", "medan_perang", "medan_perang", "", "barikade barikade meriam", "kawat_duri obor")
        p(cpr, "markas_militer", "Markas komando", "medan_perang", "bukit", "", "tenda_militer helikopter_parkir tenda_militer", "barikade drum")
        p(cpr, "kota_reruntuhan", "Kota reruntuhan", "medan_perang", "medan_perang", "", "tank barikade", "kawat_duri drum")
        p(cpr, "benteng_perang", "Depan benteng perang", "medan_perang", "medan_perang", "kastil", "meriam barikade meriam", "obor bendera")
        p(cpr, "hutan_gerilya", "Hutan gerilya", "hutan", "hutan", "", "tenda_militer pohon pinus", "barikade semak")
        p(cpr, "bukit_meriam", "Bukit meriam", "medan_perang", "gunung", "", "meriam tank meriam", "kawat_duri batu")
        p(cpr, "gurun_tempur", "Gurun tempur", "pasir", "gurun", "", "tank tenda_militer helikopter_parkir", "barikade drum")

        // 120 safe flat-ground locations (15 themes x 8 horizon vistas)
        val vistas = listOf(
            "gunung" to "kaki gunung",
            "bukit" to "perbukitan",
            "hutan" to "tepi hutan",
            "teras" to "terasering",
            "desa" to "tepi desa",
            "kota" to "tepi kota",
            "tebing" to "bawah tebing",
            "laut" to "tepi laut"
        )
        val themes = listOf(
            Triple("kampung", "Kampung" to cd, Triple("tanah", "limasan", "kelapa pagar" to "pisang semak")),
            Triple("halaman", "Halaman rumah" to cf, Triple("rumput", "joglo", "pagar kelapa" to "bunga semak")),
            Triple("taman", "Taman bunga" to cf, Triple("taman", "", "bangku lampu" to "bunga semak")),
            Triple("bermain", "Taman bermain" to cs, Triple("taman", "", "ayunan bendera" to "bunga pohon")),
            Triple("lapangan", "Lapangan" to cs, Triple("rumput", "", "gawang bendera" to "pohon semak")),
            Triple("pasar", "Pasar" to ck, Triple("tanah", "warung", "kios payung" to "peti drum")),
            Triple("jalan", "Jalan raya" to ck, Triple("aspal", "bata", "lampu pohon" to "semak pagar")),
            Triple("malam", "Alun-alun" to ck, Triple("lantai", "", "tenda lampu" to "payung peti")),
            Triple("kebun", "Kebun pisang" to cp, Triple("kebun", "gubuk", "pisang lumbung" to "pisang semak")),
            Triple("bambu", "Kebun bambu" to cm, Triple("kebun", "gubuk", "bambu bambu" to "bambu batu")),
            Triple("ternak", "Peternakan" to ch, Triple("rumput", "gubuk", "kandang jerami" to "pagar jerami")),
            Triple("kemah", "Perkemahan" to ca, Triple("rumput", "", "tenda pinus" to "pinus batu")),
            Triple("candi", "Pelataran candi" to ca, Triple("batu", "", "candi pohon" to "batu semak")),
            Triple("pesisir", "Pesisir" to cn, Triple("pasir", "nelayan", "kelapa jaring" to "drum karang")),
            Triple("bengkel", "Halaman bengkel" to cu, Triple("aspal", "bata", "motor drum" to "peti drum"))
        )
        for ((tk, nameCat, env) in themes) {
            for ((hk, hName) in vistas) {
                p(
                    cat = nameCat.second,
                    id = "aman_${tk}_$hk",
                    name = "${nameCat.first} · $hName",
                    ground = env.first,
                    horizon = hk,
                    house = env.second,
                    bl = env.third.first,
                    sm = env.third.second,
                    safe = true
                )
            }
        }

        // 200 extra themed background locations
        for (extra in ToonExtraCatalog.EXTRA_PLACES_200) {
            byCat.getOrPut(extra.category) { mutableListOf() }.add(extra)
            all[extra.id] = extra
        }

        PLACES_BY_CATEGORY = byCat
        ALL_PLACES = all
    }

    val LAYER_CATALOG: Map<String, List<LayerCatalogItem>> = linkedMapOf(
        "Hewan" to ANIMALS.keys.map { LayerCatalogItem("k:h:$it", "Hewan", "h", it, characterLabel(it)) },
        "Ikan Payau" to FISH.keys.drop(32).map { LayerCatalogItem("k:h:$it", "Ikan Payau", "h", it, characterLabel(it)) },
        "Ikan & Air" to (FISH.keys.take(32) + listOf("si_air")).map { LayerCatalogItem("k:h:$it", "Ikan & Air", "h", it, characterLabel(it)) },
        "Kendaraan" to listOf("motor_matic", "motor_merah", "motor_biru", "pikap", "mobil_putih", "mobil_biru")
            .map { LayerCatalogItem("k:a:$it", "Kendaraan", "a", it, ALAS[it]?.first ?: it) },
        "Gerobak & warung" to listOf("gerobak_bakso", "gerobak_ketoprak", "gerobak_es", "gerobak_gorengan", "gerobak_siomay", "gerobak_kayu", "warung_jajan", "toko_utama")
            .map { LayerCatalogItem("k:a:$it", "Gerobak & warung", "a", it, ALAS[it]?.first ?: it) },
        "Tanaman" to listOf("pohon", "kelapa", "pisang", "bambu", "semak", "bunga", "pinus", "kaktus")
            .map { LayerCatalogItem("k:b:$it", "Tanaman", "b", it, it.replaceFirstChar(Char::uppercase)) },
        "Objek rumah" to listOf("meja", "bangku", "rak", "lemari", "kasur", "sofa", "tv", "kompor", "pot")
            .map { LayerCatalogItem("k:b:$it", "Objek rumah", "b", it, it.replaceFirstChar(Char::uppercase)) },
        "Bangunan" to (listOf("pos_ronda", "gazebo").map { LayerCatalogItem("k:a:$it", "Bangunan", "a", it, ALAS[it]?.first ?: it) } +
            listOf("saung", "lumbung", "kandang", "sumur", "gapura", "tenda_militer").map { LayerCatalogItem("k:b:$it", "Bangunan", "b", it, it.replace("_", " ").replaceFirstChar(Char::uppercase)) }),
        "Sepak Bola" to (listOf("gawang", "papan_skor", "lampu_stadion", "bangku_cadangan")
            .map { LayerCatalogItem("k:b:$it", "Sepak Bola", "b", it, it.replace("_", " ").replaceFirstChar(Char::uppercase)) } +
            listOf("bola_sepak", "piala", "peluit", "kartu_merah", "kartu_kuning", "bendera_sudut")
                .map { LayerCatalogItem("k:t:$it", "Sepak Bola", "t", it, ITEMS[it]?.name ?: it) }),
        "Perang" to (listOf("tank", "barikade", "meriam", "kawat_duri", "tenda_militer", "helikopter_parkir")
            .map { LayerCatalogItem("k:b:$it", "Perang", "b", it, it.replace("_", " ").replaceFirstChar(Char::uppercase)) } +
            listOf("perisai", "pedang", "teropong", "bendera_perang", "kotak_p3k", "walkie_talkie")
                .map { LayerCatalogItem("k:t:$it", "Perang", "t", it, ITEMS[it]?.name ?: it) }),
        "Hantu & Mistis" to listOf("pocong", "kuntilanak", "tuyul", "genderuwo", "sundel_bolong", "hantu_putih", "wewe_gombel", "jalangkung", "hantu_pocong_lucu")
            .map { LayerCatalogItem("k:h:$it", "Hantu & Mistis", "h", it, characterLabel(it)) },
        "Masjid & Dapur" to (listOf("bedug", "menara_masjid", "tempat_wudhu", "mimbar", "kotak_amal", "lentera_masjid", "kompor", "rak_piring", "wajan", "panci", "magic_com", "galon", "tabung_gas", "kulkas", "jemuran", "kendi", "tampah", "pohon_beringin", "nisan", "keranda", "bulu_ayam", "kemoceng")
            .map { LayerCatalogItem("k:b:$it", "Masjid & Dapur", "b", it, it.replace("_", " ").replaceFirstChar(Char::uppercase)) } +
            listOf("sajadah", "tikar_masjid", "meja_makan")
                .map { LayerCatalogItem("k:a:$it", "Masjid & Dapur", "a", it, ALAS[it]?.first ?: it) }),
        "Tempat Tambahan" to listOf("pompa_bensin", "papan_spbu", "papan_parkir", "palang_parkir", "kerucut", "kandang_ayam", "kandang_sapi", "palungan", "pancuran", "antena_tv", "toren_air", "ban_bekas", "kompresor", "keran_air", "rak_kelontong")
            .map { LayerCatalogItem("k:b:$it", "Tempat Tambahan", "b", it, it.replace("_", " ").replaceFirstChar(Char::uppercase)) },
        "Barang" to ITEMS.values.map { LayerCatalogItem("k:t:${it.id}", "Barang", "t", it.id, it.name) }
    )
}

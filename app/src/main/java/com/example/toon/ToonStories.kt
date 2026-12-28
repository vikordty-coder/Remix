package com.example.toon

import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.random.Random

object ToonStories {

    val BUILT_IN: List<BuiltInStoryEntry> = listOf(
        BuiltInStoryEntry(
            id = "contoh",
            category = "Kehidupan Petani",
            title = "Ikan di Sawah",
            json = """{"judul":"Ikan di Sawah","waktu":"siang","padi":"muda","tokoh":[{"id":"udin","jenis":"petani","x":-1,"z":1},{"id":"ipul","jenis":"juragan","x":2,"z":-1}],"adegan":[{"teks":"Udin menumpahkan ribuan bibit ikan ke sawahnya sendiri,","durasi":4,"kamera":{"shot":"medium","fokus":"udin","gerak":"push_in","transisi":"potong"},"aksi":[{"siapa":"udin","lakukan":"tuang","ekspresi":"senang"}],"efek":["ikan"]},{"teks":"padahal padinya baru ditanam.","durasi":3,"kamera":{"shot":"detail","fokus":"udin","transisi":"halus"},"efek":["ikan"]},{"teks":"Juragan Ipul tertawa keras, padimu bakal habis!","durasi":4,"kamera":{"shot":"close","fokus":"ipul","transisi":"cepat"},"aksi":[{"siapa":"ipul","lakukan":"tunjuk","ekspresi":"ketawa"}]},{"teks":"Tapi Udin malah menggali parit di sekeliling sawah.","durasi":4,"kamera":{"shot":"atas","fokus":"udin","gerak":"pull_out","transisi":"halus"},"aksi":[{"siapa":"udin","lakukan":"cangkul","ekspresi":"datar"}],"parit":true},{"teks":"Lalu hama wereng datang menyerang.","durasi":3.5,"kamera":{"shot":"samping_kiri","fokus":"ipul","transisi":"potong"},"aksi":[{"siapa":"ipul","lakukan":"semprot","ekspresi":"marah"}],"efek":["hama"]},{"teks":"Menjelang panen, ikannya memakan semua hama itu.","durasi":4,"padi":"kuning","waktu":"sore","kamera":{"shot":"lebar","fokus":"udin,ipul","gerak":"orbit","transisi":"halus"},"aksi":[{"siapa":"udin","lakukan":"senang","ekspresi":"ketawa"},{"siapa":"ipul","lakukan":"diam","ekspresi":"kaget"}],"efek":["ikan","ember"]},{"teks":"Malam itu Juragan Ipul hanya bisa melongo.","durasi":4,"waktu":"malam","kamera":{"shot":"rendah","fokus":"ipul","gerak":"push_in","transisi":"halus"},"aksi":[{"siapa":"ipul","lakukan":"diam","ekspresi":"kaget"}]}]}"""
        ),
        BuiltInStoryEntry(
            id = "Kehidupan Desa",
            category = "Kehidupan Desa",
            title = "Maling di Pos Ronda",
            json = """{"judul":"Maling di Pos Ronda","hook":"Maling Masuk Kampung!","latar":"pos_ronda","waktu":"malam","tokoh":[{"id":"maling","jenis":"maling","x":-1.6,"z":0},{"id":"julid","jenis":"ibu_julid","x":1.4,"z":0.3},{"id":"pelit","jenis":"bapak_pelit","x":3.4,"z":-1.5}],"adegan":[{"teks":"Tengah malam, ada karung berjalan sendiri.","durasi":3.5,"kamera":{"shot":"medium","fokus":"maling","transisi":"potong"},"aksi":[{"siapa":"maling","lakukan":"diam","ekspresi":"kaget"}]},{"teks":"Bu Julid langsung sebar gosip.","durasi":3.5,"kamera":{"shot":"close","fokus":"julid","transisi":"halus"},"aksi":[{"siapa":"julid","lakukan":"bicara","ekspresi":"ketawa"}]},{"teks":"Katanya, itu harta Pak Pelit!","durasi":3.5,"kamera":{"shot":"medium","fokus":"julid,pelit","transisi":"halus"},"aksi":[{"siapa":"julid","lakukan":"tunjuk","ekspresi":"senang"},{"siapa":"pelit","lakukan":"diam","ekspresi":"kaget"}]},{"teks":"Pak Pelit panik memeluk uangnya.","durasi":3.5,"kamera":{"shot":"close","fokus":"pelit","transisi":"cepat"},"aksi":[{"siapa":"pelit","lakukan":"diam","ekspresi":"marah"}]},{"teks":"Malingnya kabur ketakutan.","durasi":3.5,"kamera":{"shot":"lebar","fokus":"maling,julid","transisi":"halus"},"aksi":[{"siapa":"maling","lakukan":"kabur","ekspresi":"kaget"}]},{"teks":"Ternyata karungnya cuma berisi singkong.","durasi":3.5,"kamera":{"shot":"medium","fokus":"maling","transisi":"halus"},"aksi":[{"siapa":"maling","lakukan":"bicara","ekspresi":"datar"}]}]}"""
        ),
        BuiltInStoryEntry(
            id = "c_nelayan",
            category = "Kehidupan Nelayan",
            title = "Jaring Kosong Pak Darman",
            json = """{"judul":"Jaring Kosong Pak Darman","latar":"laut","tokoh":[{"id":"darman","jenis":"nelayan","x":-1,"z":0},{"id":"tono","jenis":"juragan","x":2,"z":1}],"adegan":[{"teks":"Setiap subuh, Pak Darman melaut sendirian.","durasi":3.5,"kamera":{"shot":"lebar","fokus":"darman","transisi":"halus"},"aksi":[{"siapa":"darman","lakukan":"diam","ekspresi":"datar"}],"waktu":"sore"},{"teks":"Tiga hari berturut-turut, jaringnya kosong.","durasi":3.5,"kamera":{"shot":"medium","fokus":"darman","transisi":"halus"},"aksi":[{"siapa":"darman","lakukan":"tarik","ekspresi":"datar"}]},{"teks":"Juragan Tono tertawa, jual saja perahumu!","durasi":3.5,"kamera":{"shot":"close","fokus":"tono","transisi":"halus"},"aksi":[{"siapa":"tono","lakukan":"tunjuk","ekspresi":"ketawa"}],"waktu":"siang"},{"teks":"Pak Darman diam, lalu menjahit jaringnya lagi.","durasi":3.5,"kamera":{"shot":"medium","fokus":"darman","transisi":"halus"},"aksi":[{"siapa":"darman","lakukan":"tarik","ekspresi":"datar"}]},{"teks":"Malam itu dia kembali ke laut.","durasi":3.5,"kamera":{"shot":"jauh","fokus":"darman","transisi":"halus"},"aksi":[{"siapa":"darman","lakukan":"diam","ekspresi":"datar"}],"waktu":"malam"},{"teks":"Saat ditarik, jaringnya hampir tidak terangkat!","durasi":3.5,"kamera":{"shot":"close","fokus":"darman","transisi":"halus"},"aksi":[{"siapa":"darman","lakukan":"tarik","ekspresi":"kaget"}],"efek":["ikan"]},{"teks":"Paginya, ikan memenuhi ember demi ember.","durasi":3.5,"kamera":{"shot":"lebar","fokus":"darman,tono","transisi":"halus"},"aksi":[{"siapa":"darman","lakukan":"senang","ekspresi":"ketawa"}],"waktu":"siang","efek":["ikan","ember"]},{"teks":"Juragan Tono kini antre ingin membeli.","durasi":3.5,"kamera":{"shot":"rendah","fokus":"tono","transisi":"halus"},"aksi":[{"siapa":"tono","lakukan":"bicara","ekspresi":"kaget"}]}]}"""
        ),
        BuiltInStoryEntry(
            id = "c_gorengan",
            category = "Pedagang Kecil",
            title = "Gorengan Pak Slamet",
            json = """{"judul":"Gorengan Pak Slamet","latar":"kampung","papan":"GORENGAN","tokoh":[{"id":"sari","jenis":"penjual","x":-1,"z":0},{"id":"joko","jenis":"warga","x":2,"z":1},{"id":"ratna","jenis":"ibu","x":-4,"z":-3}],"adegan":[{"teks":"Pak Slamet berjualan gorengan di ujung kampung.","durasi":3.5,"kamera":{"shot":"lebar","fokus":"sari","transisi":"halus"},"aksi":[{"siapa":"sari","lakukan":"goreng","ekspresi":"senang"}]},{"teks":"Sudah sore, dagangannya belum laku satu pun.","durasi":3.5,"kamera":{"shot":"medium","fokus":"sari","transisi":"halus"},"aksi":[{"siapa":"sari","lakukan":"diam","ekspresi":"datar"}],"waktu":"sore"},{"teks":"Bang Joko mengejek, gorengan begitu siapa mau?","durasi":3.5,"kamera":{"shot":"close","fokus":"joko","transisi":"halus"},"aksi":[{"siapa":"joko","lakukan":"tunjuk","ekspresi":"ketawa"}]},{"teks":"Lalu datang seorang ibu yang kelaparan.","durasi":3.5,"kamera":{"shot":"medium","fokus":"sari,ratna","transisi":"halus"},"aksi":[{"siapa":"ratna","lakukan":"diam","ekspresi":"datar","ke":{"x":0.6,"z":0}}]},{"teks":"Pak Slamet memberinya sebungkus, gratis.","durasi":3.5,"kamera":{"shot":"close","fokus":"sari","transisi":"halus"},"aksi":[{"siapa":"sari","lakukan":"bicara","ekspresi":"senang"}]},{"teks":"Ternyata ibu itu pemilik katering besar.","durasi":3.5,"kamera":{"shot":"close","fokus":"ratna","transisi":"halus"},"aksi":[{"siapa":"ratna","lakukan":"bicara","ekspresi":"senang"}]},{"teks":"Besoknya, datang pesanan seribu gorengan!","durasi":3.5,"kamera":{"shot":"medium","fokus":"sari","transisi":"halus"},"aksi":[{"siapa":"sari","lakukan":"senang","ekspresi":"ketawa"}],"waktu":"siang"},{"teks":"Bang Joko sekarang ikut membantu menggoreng.","durasi":3.5,"kamera":{"shot":"lebar","fokus":"sari,joko","transisi":"halus"},"aksi":[{"siapa":"joko","lakukan":"goreng","ekspresi":"datar"}]}]}"""
        ),
        BuiltInStoryEntry(
            id = "Kehidupan Petani",
            category = "Kehidupan Petani",
            title = "Panen Terakhir Kakek",
            json = """{"judul":"Panen Terakhir Kakek","latar":"sawah","tokoh":[{"id":"kakek_tani","jenis":"kakek_tani","x":-1,"z":0},{"id":"anak_tani","jenis":"anak_tani","x":1.2,"z":0.3}],"adegan":[{"teks":"Sawah kakek sudah lama dianggap tandus.","durasi":3.5,"kamera":{"shot":"lebar","fokus":"kakek_tani,anak_tani","transisi":"potong"},"aksi":[{"siapa":"kakek_tani","lakukan":"diam","ekspresi":"datar"}]},{"teks":"Cucunya minta sawah itu dijual saja.","durasi":3.5,"kamera":{"shot":"close","fokus":"anak_tani","transisi":"halus"},"aksi":[{"siapa":"anak_tani","lakukan":"bicara","ekspresi":"datar"}]},{"teks":"Tapi kakek tetap mencangkul setiap pagi.","durasi":3.5,"kamera":{"shot":"medium","fokus":"kakek_tani","transisi":"halus"},"aksi":[{"siapa":"kakek_tani","lakukan":"cangkul","ekspresi":"datar"}]},{"teks":"Tiga bulan kemudian, padinya menguning.","padi":"kuning","durasi":3.5,"kamera":{"shot":"atas","fokus":"kakek_tani,anak_tani","transisi":"halus"},"aksi":[{"siapa":"kakek_tani","lakukan":"diam","ekspresi":"senang"}]},{"teks":"Cucunya berdiri tidak percaya.","durasi":3.5,"kamera":{"shot":"close","fokus":"anak_tani","transisi":"halus"},"aksi":[{"siapa":"anak_tani","lakukan":"diam","ekspresi":"kaget"}]},{"teks":"Kini dia yang paling rajin ke sawah.","durasi":3.5,"kamera":{"shot":"medium","fokus":"anak_tani","transisi":"halus"},"aksi":[{"siapa":"anak_tani","lakukan":"cangkul","ekspresi":"senang"}]}]}"""
        ),
        BuiltInStoryEntry(
            id = "Kehidupan Nelayan",
            category = "Kehidupan Nelayan",
            title = "Ombak dan Janji",
            json = """{"judul":"Ombak dan Janji","latar":"laut","tokoh":[{"id":"nelayan","jenis":"nelayan","x":-1,"z":0},{"id":"anak_pantai","jenis":"anak_pantai","x":1.2,"z":0.3}],"adegan":[{"teks":"Seorang ayah berjanji membawa ikan besar.","durasi":3.5,"kamera":{"shot":"medium","fokus":"nelayan","transisi":"potong"},"aksi":[{"siapa":"nelayan","lakukan":"bicara","ekspresi":"senang"}]},{"teks":"Anaknya menunggu di tepi pantai.","durasi":3.5,"kamera":{"shot":"close","fokus":"anak_pantai","transisi":"halus"},"aksi":[{"siapa":"anak_pantai","lakukan":"diam","ekspresi":"datar"}]},{"teks":"Seharian, jaringnya hanya berisi sampah.","durasi":3.5,"kamera":{"shot":"medium","fokus":"nelayan","transisi":"halus"},"aksi":[{"siapa":"nelayan","lakukan":"tarik","ekspresi":"datar"}]},{"teks":"Dia hampir menyerah dan pulang.","durasi":3.5,"kamera":{"shot":"lebar","fokus":"nelayan,anak_pantai","transisi":"halus"},"aksi":[{"siapa":"nelayan","lakukan":"diam","ekspresi":"datar"}]},{"teks":"Tarikan terakhir terasa sangat berat.","durasi":3.5,"kamera":{"shot":"close","fokus":"nelayan","transisi":"halus"},"aksi":[{"siapa":"nelayan","lakukan":"tarik","ekspresi":"kaget"}],"efek":["ikan"]},{"teks":"Anaknya melompat kegirangan.","durasi":3.5,"kamera":{"shot":"medium","fokus":"anak_pantai","transisi":"halus"},"aksi":[{"siapa":"anak_pantai","lakukan":"senang","ekspresi":"ketawa"}]}]}"""
        ),
        BuiltInStoryEntry(
            id = "Pedagang Kecil",
            category = "Pedagang Kecil",
            title = "Bakso Seribu Rupiah",
            json = """{"judul":"Bakso Seribu Rupiah","latar":"kampung","papan":"BAKSO","tokoh":[{"id":"penjual_bakso","jenis":"penjual_bakso","x":-1,"z":0},{"id":"anak_nakal","jenis":"anak_nakal","x":1.2,"z":0.3}],"adegan":[{"teks":"Abang bakso menjual semangkuk seribu rupiah.","durasi":3.5,"kamera":{"shot":"lebar","fokus":"penjual_bakso,anak_nakal","transisi":"potong"},"aksi":[{"siapa":"penjual_bakso","lakukan":"goreng","ekspresi":"senang"}],"waktu":"sore"},{"teks":"Orang bilang dia pasti cepat bangkrut.","durasi":3.5,"kamera":{"shot":"close","fokus":"anak_nakal","transisi":"halus"},"aksi":[{"siapa":"anak_nakal","lakukan":"tunjuk","ekspresi":"ketawa"}],"waktu":"sore"},{"teks":"Antrean makin panjang setiap sore.","durasi":3.5,"kamera":{"shot":"medium","fokus":"penjual_bakso","transisi":"halus"},"aksi":[{"siapa":"penjual_bakso","lakukan":"goreng","ekspresi":"senang"}],"waktu":"sore"},{"teks":"Rahasianya, dia tidak pernah membuang sisa bahan.","durasi":3.5,"kamera":{"shot":"close","fokus":"penjual_bakso","transisi":"halus"},"aksi":[{"siapa":"penjual_bakso","lakukan":"bicara","ekspresi":"datar"}],"waktu":"sore"},{"teks":"Setahun kemudian, warungnya jadi tiga.","durasi":3.5,"kamera":{"shot":"jauh","fokus":"penjual_bakso,anak_nakal","transisi":"halus"},"aksi":[{"siapa":"penjual_bakso","lakukan":"senang","ekspresi":"ketawa"}],"waktu":"sore"},{"teks":"Si pengejek kini melamar kerja.","durasi":3.5,"kamera":{"shot":"medium","fokus":"anak_nakal","transisi":"halus"},"aksi":[{"siapa":"anak_nakal","lakukan":"bicara","ekspresi":"datar"}],"waktu":"sore"}]}"""
        ),
        BuiltInStoryEntry(
            id = "Kehidupan Sekolah",
            category = "Kehidupan Sekolah",
            title = "Kursi Paling Belakang",
            json = """{"judul":"Kursi Paling Belakang","latar":"sekolah","tokoh":[{"id":"murid_laki","jenis":"murid_laki","x":-1,"z":0},{"id":"bu_guru","jenis":"bu_guru","x":1.2,"z":0.3}],"adegan":[{"teks":"Dia selalu duduk di kursi paling belakang.","durasi":3.5,"kamera":{"shot":"lebar","fokus":"murid_laki,bu_guru","transisi":"potong"},"aksi":[{"siapa":"murid_laki","lakukan":"diam","ekspresi":"datar"}]},{"teks":"Nilainya merah, temannya menertawakan.","durasi":3.5,"kamera":{"shot":"close","fokus":"murid_laki","transisi":"halus"},"aksi":[{"siapa":"murid_laki","lakukan":"diam","ekspresi":"marah"}]},{"teks":"Bu guru melihat gambar di bukunya.","durasi":3.5,"kamera":{"shot":"medium","fokus":"bu_guru","transisi":"halus"},"aksi":[{"siapa":"bu_guru","lakukan":"bicara","ekspresi":"kaget"}]},{"teks":"Gambar itu dikirim ke sebuah lomba.","durasi":3.5,"kamera":{"shot":"medium","fokus":"bu_guru","transisi":"halus"},"aksi":[{"siapa":"bu_guru","lakukan":"tunjuk","ekspresi":"senang"}]},{"teks":"Namanya dipanggil sebagai juara pertama.","durasi":3.5,"kamera":{"shot":"close","fokus":"murid_laki","transisi":"halus"},"aksi":[{"siapa":"murid_laki","lakukan":"senang","ekspresi":"kaget"}]},{"teks":"Sekarang satu sekolah mengenalnya.","durasi":3.5,"kamera":{"shot":"lebar","fokus":"murid_laki,bu_guru","transisi":"halus"},"aksi":[{"siapa":"murid_laki","lakukan":"senang","ekspresi":"ketawa"}]}]}"""
        ),
        BuiltInStoryEntry(
            id = "Dunia Hewan",
            category = "Dunia Hewan",
            title = "Kucing Penjaga Lumbung",
            json = """{"judul":"Kucing Penjaga Lumbung","latar":"kampung","tokoh":[{"id":"kucing","jenis":"kucing","x":-1,"z":0},{"id":"ayam","jenis":"ayam","x":1.2,"z":0.3}],"adegan":[{"teks":"Seekor kucing tidur sepanjang hari.","durasi":3.5,"kamera":{"shot":"medium","fokus":"kucing","transisi":"potong"},"aksi":[{"siapa":"kucing","lakukan":"diam","ekspresi":"tidur"}]},{"teks":"Ayam mengejeknya paling pemalas.","durasi":3.5,"kamera":{"shot":"close","fokus":"ayam","transisi":"halus"},"aksi":[{"siapa":"ayam","lakukan":"bicara","ekspresi":"ketawa"}]},{"teks":"Malam hari, tikus menyerbu lumbung.","durasi":3.5,"kamera":{"shot":"lebar","fokus":"kucing,ayam","transisi":"halus"},"aksi":[{"siapa":"ayam","lakukan":"diam","ekspresi":"kaget"}]},{"teks":"Kucing itu bangun pelan-pelan.","durasi":3.5,"kamera":{"shot":"close","fokus":"kucing","transisi":"halus"},"aksi":[{"siapa":"kucing","lakukan":"diam","ekspresi":"marah"}]},{"teks":"Dalam sekejap, semua tikus kabur.","durasi":3.5,"kamera":{"shot":"medium","fokus":"kucing","transisi":"halus"},"aksi":[{"siapa":"kucing","lakukan":"senang","ekspresi":"senang"}]},{"teks":"Besoknya, ayam membawakan sarapan.","durasi":3.5,"kamera":{"shot":"medium","fokus":"ayam","transisi":"halus"},"aksi":[{"siapa":"ayam","lakukan":"bicara","ekspresi":"senang"}]}]}"""
        ),
        BuiltInStoryEntry(
            id = "Kehidupan Keluarga",
            category = "Kehidupan Keluarga",
            title = "Surat untuk Bunda",
            json = """{"judul":"Surat untuk Bunda","latar":"kampung","tokoh":[{"id":"bunda","jenis":"bunda","x":-1,"z":0},{"id":"anak_bungsu","jenis":"anak_bungsu","x":1.2,"z":0.3}],"adegan":[{"teks":"Bunda pulang kerja sangat larut.","durasi":3.5,"kamera":{"shot":"medium","fokus":"bunda","transisi":"potong"},"aksi":[{"siapa":"bunda","lakukan":"diam","ekspresi":"datar"}]},{"teks":"Si bungsu minta ditemani, bunda menolak.","durasi":3.5,"kamera":{"shot":"close","fokus":"anak_bungsu","transisi":"halus"},"aksi":[{"siapa":"anak_bungsu","lakukan":"bicara","ekspresi":"datar"}]},{"teks":"Malam itu bunda menemukan sepucuk surat.","durasi":3.5,"kamera":{"shot":"close","fokus":"bunda","transisi":"halus"},"aksi":[{"siapa":"bunda","lakukan":"diam","ekspresi":"kaget"}]},{"teks":"Isinya, semoga bunda tidak capek lagi.","durasi":3.5,"kamera":{"shot":"medium","fokus":"bunda","transisi":"halus"},"aksi":[{"siapa":"bunda","lakukan":"diam","ekspresi":"datar"}]},{"teks":"Paginya bunda memilih libur.","durasi":3.5,"kamera":{"shot":"lebar","fokus":"bunda,anak_bungsu","transisi":"halus"},"aksi":[{"siapa":"bunda","lakukan":"bicara","ekspresi":"senang"}]},{"teks":"Si bungsu memeluknya erat.","durasi":3.5,"kamera":{"shot":"medium","fokus":"anak_bungsu","transisi":"halus"},"aksi":[{"siapa":"anak_bungsu","lakukan":"senang","ekspresi":"ketawa"}]}]}"""
        ),
        BuiltInStoryEntry(
            id = "Pekerjaan Unik",
            category = "Pekerjaan Unik",
            title = "Pesulap Tanpa Penonton",
            json = """{"judul":"Pesulap Tanpa Penonton","latar":"kampung","tokoh":[{"id":"pesulap","jenis":"pesulap","x":-1,"z":0},{"id":"badut","jenis":"badut","x":1.2,"z":0.3}],"adegan":[{"teks":"Seorang pesulap tampil tanpa penonton.","durasi":3.5,"kamera":{"shot":"lebar","fokus":"pesulap,badut","transisi":"potong"},"aksi":[{"siapa":"pesulap","lakukan":"bicara","ekspresi":"datar"}]},{"teks":"Badut menyuruhnya berhenti saja.","durasi":3.5,"kamera":{"shot":"close","fokus":"badut","transisi":"halus"},"aksi":[{"siapa":"badut","lakukan":"tunjuk","ekspresi":"datar"}]},{"teks":"Dia tetap berlatih setiap sore.","durasi":3.5,"kamera":{"shot":"medium","fokus":"pesulap","transisi":"halus"},"aksi":[{"siapa":"pesulap","lakukan":"tunjuk","ekspresi":"senang"}]},{"teks":"Suatu hari, seorang anak berhenti menonton.","durasi":3.5,"kamera":{"shot":"medium","fokus":"pesulap","transisi":"halus"},"aksi":[{"siapa":"pesulap","lakukan":"bicara","ekspresi":"senang"}]},{"teks":"Lalu seluruh kampung ikut berkumpul.","durasi":3.5,"kamera":{"shot":"jauh","fokus":"pesulap,badut","transisi":"halus"},"aksi":[{"siapa":"pesulap","lakukan":"senang","ekspresi":"ketawa"}]},{"teks":"Badut itu minta jadi asistennya.","durasi":3.5,"kamera":{"shot":"close","fokus":"badut","transisi":"halus"},"aksi":[{"siapa":"badut","lakukan":"bicara","ekspresi":"senang"}]}]}"""
        ),
        BuiltInStoryEntry(
            id = "Petualangan",
            category = "Petualangan",
            title = "Peta di Dalam Botol",
            json = """{"judul":"Peta di Dalam Botol","latar":"hutan","tokoh":[{"id":"petualang","jenis":"petualang","x":-1,"z":0},{"id":"pemburu_harta","jenis":"pemburu_harta","x":1.2,"z":0.3}],"adegan":[{"teks":"Sebuah peta ditemukan di dalam botol.","durasi":3.5,"kamera":{"shot":"medium","fokus":"petualang","transisi":"potong"},"aksi":[{"siapa":"petualang","lakukan":"bicara","ekspresi":"kaget"}]},{"teks":"Pemburu harta ingin merebutnya.","durasi":3.5,"kamera":{"shot":"close","fokus":"pemburu_harta","transisi":"halus"},"aksi":[{"siapa":"pemburu_harta","lakukan":"tunjuk","ekspresi":"marah"}]},{"teks":"Mereka masuk jauh ke dalam hutan.","durasi":3.5,"kamera":{"shot":"lebar","fokus":"petualang,pemburu_harta","transisi":"halus"},"aksi":[{"siapa":"petualang","lakukan":"diam","ekspresi":"datar"}]},{"teks":"Jembatan putus, keduanya harus bekerja sama.","durasi":3.5,"kamera":{"shot":"medium","fokus":"pemburu_harta","transisi":"halus"},"aksi":[{"siapa":"pemburu_harta","lakukan":"tarik","ekspresi":"kaget"}]},{"teks":"Di ujung peta hanya ada sumur tua.","durasi":3.5,"kamera":{"shot":"close","fokus":"petualang","transisi":"halus"},"aksi":[{"siapa":"petualang","lakukan":"diam","ekspresi":"kaget"}]},{"teks":"Air bersih itulah harta desa mereka.","durasi":3.5,"kamera":{"shot":"lebar","fokus":"petualang,pemburu_harta","transisi":"halus"},"aksi":[{"siapa":"petualang","lakukan":"senang","ekspresi":"senang"}]}]}"""
        ),
        BuiltInStoryEntry(
            id = "Cerita Misteri",
            category = "Cerita Misteri",
            title = "Ketukan Tengah Malam",
            json = """{"judul":"Ketukan Tengah Malam","latar":"hutan","tokoh":[{"id":"detektif","jenis":"detektif","x":-1,"z":0},{"id":"penjaga_malam","jenis":"penjaga_malam","x":1.2,"z":0.3}],"adegan":[{"teks":"Setiap malam, terdengar tiga ketukan.","durasi":3.5,"kamera":{"shot":"medium","fokus":"penjaga_malam","transisi":"potong"},"aksi":[{"siapa":"penjaga_malam","lakukan":"bicara","ekspresi":"kaget"}],"waktu":"malam"},{"teks":"Detektif datang memeriksa.","durasi":3.5,"kamera":{"shot":"medium","fokus":"detektif","transisi":"halus"},"aksi":[{"siapa":"detektif","lakukan":"diam","ekspresi":"datar"}],"waktu":"malam"},{"teks":"Tidak ada jejak kaki di tanah.","durasi":3.5,"kamera":{"shot":"detail","fokus":"detektif","transisi":"halus"},"aksi":[{"siapa":"detektif","lakukan":"tunjuk","ekspresi":"datar"}],"waktu":"malam"},{"teks":"Tepat tengah malam, ketukan terdengar lagi.","durasi":3.5,"kamera":{"shot":"close","fokus":"penjaga_malam","transisi":"halus"},"aksi":[{"siapa":"penjaga_malam","lakukan":"diam","ekspresi":"kaget"}],"waktu":"malam"},{"teks":"Detektif mengarahkan pandangan ke atas pohon.","durasi":3.5,"kamera":{"shot":"close","fokus":"detektif","transisi":"halus"},"aksi":[{"siapa":"detektif","lakukan":"tunjuk","ekspresi":"senang"}],"waktu":"malam"},{"teks":"Pelakunya ternyata ranting yang tertiup angin.","durasi":3.5,"kamera":{"shot":"lebar","fokus":"detektif,penjaga_malam","transisi":"halus"},"aksi":[{"siapa":"detektif","lakukan":"bicara","ekspresi":"ketawa"}],"waktu":"malam"}]}"""
        ),
        BuiltInStoryEntry(
            id = "sepak_bola_final",
            category = "Sepak Bola",
            title = "Gol Menit Terakhir",
            json = """{"judul":"Gol Menit Terakhir","hook":"Penalti Penentu Juara!","latar":"stadion_malam","waktu":"malam","tokoh":[{"id":"garuda","jenis":"pemain_garuda","x":-1.8,"z":0.3},{"id":"kiper","jenis":"kiper_lawan","x":2.0,"z":0.1},{"id":"wasit","jenis":"wasit","x":-0.1,"z":-1.4}],"adegan":[{"teks":"Menit ke-90, skor masih imbang di stadion!","durasi":3.5,"hadir":["garuda","kiper","wasit"],"kamera":{"shot":"lebar","fokus":"garuda,kiper","gerak":"in","transisi":"potong"},"aksi":[{"siapa":"wasit","lakukan":"tunjuk","ekspresi":"marah","pegang":"peluit"}]},{"teks":"Wasit menunjuk titik putih!","durasi":3,"hadir":["wasit","garuda"],"kamera":{"shot":"close","fokus":"wasit","transisi":"halus"},"aksi":[{"siapa":"wasit","lakukan":"bicara","ekspresi":"datar","pegang":"kartu_kuning"}]},{"teks":"Penyerang Garuda menatap tajam ke arah gawang.","durasi":3.5,"hadir":["garuda","kiper"],"kamera":{"shot":"medium","fokus":"garuda","gerak":"in","transisi":"halus"},"aksi":[{"siapa":"garuda","lakukan":"diam","ekspresi":"marah","pegang":"bola_sepak"}]},{"teks":"Tendangan keras melesat masuk ke sudut gawang!","durasi":3.5,"hadir":["garuda","kiper"],"kamera":{"shot":"lebar","fokus":"garuda,kiper","transisi":"cepat"},"aksi":[{"siapa":"garuda","lakukan":"tunjuk","ekspresi":"senang","ke":{"x":0.4,"z":0.2}},{"siapa":"kiper","lakukan":"diam","ekspresi":"kaget"}]},{"teks":"Tim Garuda juara dan mengangkat piala!","durasi":4,"hadir":["garuda","kiper","wasit"],"kamera":{"shot":"medium","fokus":"garuda","gerak":"out","transisi":"halus"},"aksi":[{"siapa":"garuda","lakukan":"senang","ekspresi":"ketawa","pegang":"piala"},{"siapa":"kiper","lakukan":"diam","ekspresi":"sedih"}]}]}"""
        ),
        BuiltInStoryEntry(
            id = "perang_benteng",
            category = "Perang",
            title = "Pertahanan Benteng Terakhir",
            json = """{"judul":"Pertahanan Benteng Terakhir","hook":"Benteng Diserang!","latar":"medan_perang","waktu":"senja","tokoh":[{"id":"komandan","jenis":"komandan","x":-2.0,"z":0.2},{"id":"tentara","jenis":"tentara","x":-0.2,"z":0.4},{"id":"musuh","jenis":"prajurit_musuh","x":2.6,"z":0.1},{"id":"medis","jenis":"medis_perang","x":-3.4,"z":-1.0}],"adegan":[{"teks":"Langit senja memerah di medan perang.","durasi":3.5,"hadir":["komandan","tentara","medis"],"kamera":{"shot":"lebar","fokus":"komandan,tentara","gerak":"in","transisi":"potong"},"aksi":[{"siapa":"komandan","lakukan":"tunjuk","ekspresi":"marah","pegang":"teropong"}]},{"teks":"Komandan melihat pasukan lawan mendekat!","durasi":3.5,"hadir":["komandan","musuh"],"kamera":{"shot":"medium","fokus":"musuh","transisi":"halus"},"aksi":[{"siapa":"musuh","lakukan":"diam","ekspresi":"marah","pegang":"pedang","ke":{"x":1.6,"z":0.2}}]},{"teks":"Pasukan bertahan rapat di belakang perisai!","durasi":3.5,"hadir":["tentara","komandan","musuh"],"kamera":{"shot":"medium","fokus":"tentara,musuh","transisi":"cepat"},"aksi":[{"siapa":"tentara","lakukan":"diam","ekspresi":"takut","pegang":"perisai"},{"siapa":"komandan","lakukan":"bicara","ekspresi":"marah","pegang":"walkie_talkie"}]},{"teks":"Tim medis sigap menolong prajurit yang terluka.","durasi":3.5,"hadir":["medis","tentara"],"kamera":{"shot":"close","fokus":"medis","transisi":"halus"},"aksi":[{"siapa":"medis","lakukan":"bicara","ekspresi":"senang","pegang":"kotak_p3k","ke":{"x":-1.3,"z":0.2}}]},{"teks":"Bendera perjuangan akhirnya tetap berkibar!","durasi":4,"hadir":["komandan","tentara","medis"],"waktu":"pagi","kamera":{"shot":"lebar","fokus":"komandan,tentara","gerak":"out","transisi":"halus"},"aksi":[{"siapa":"komandan","lakukan":"senang","ekspresi":"senang","pegang":"bendera_perang"},{"siapa":"tentara","lakukan":"senang","ekspresi":"ketawa"}]}]}"""
        ),
        BuiltInStoryEntry(
            id = "masak_dapur_masjid",
            category = "Masjid & Ibadah",
            title = "Masak di Dapur Masjid",
            json = """{"judul":"Masak di Dapur Masjid","hook":"Siapkan Nasi Kotak Warga!","latar":"dapur_masjid","waktu":"pagi","tokoh":[{"id":"ustaz","jenis":"ustaz","x":-2.2,"z":0.1},{"id":"ibu","jenis":"ibu","x":-0.2,"z":0.2},{"id":"pak_rt","jenis":"pak_rt","x":1.8,"z":0.1},{"id":"ayam","jenis":"ayam","x":3.2,"z":0.4}],"adegan":[{"teks":"Pagi cerah, ibu-ibu sibuk memasak di dapur masjid.","durasi":3.8,"latar":"dapur_masjid","kamera":{"shot":"lebar","fokus":"ibu,ustaz","gerak":"in","transisi":"potong"},"aksi":[{"siapa":"ibu","lakukan":"goreng","ekspresi":"senang","pegang":"spatula"},{"siapa":"ustaz","lakukan":"bicara","ekspresi":"senang","pegang":"sajadah"},{"siapa":"ayam","lakukan":"lompat","ekspresi":"ketawa"}],"efek":["bulu_ayam"]},{"teks":"Waduh, ayam kampung malah terbang di dekat wajan!","durasi":3.5,"latar":"dapur_masjid","kamera":{"shot":"medium","fokus":"ayam,pak_rt","transisi":"cepat"},"aksi":[{"siapa":"ayam","lakukan":"kabur","ekspresi":"kaget","ke":{"x":1.2,"z":0.5}},{"siapa":"pak_rt","lakukan":"tunjuk","ekspresi":"kaget","pegang":"kemoceng"}],"efek":["bulu_ayam"]},{"teks":"Bulu ayamnya melayang ke mana-mana.","durasi":3.2,"latar":"dapur_masjid","kamera":{"shot":"close","fokus":"pak_rt","transisi":"halus"},"aksi":[{"siapa":"pak_rt","lakukan":"tunjuk","ekspresi":"bingung","pegang":"bulu_ayam"}],"efek":["bulu_ayam"]},{"teks":"Setelah beres, semuanya berkumpul di halaman masjid.","durasi":4,"latar":"halaman_masjid","waktu":"siang","kamera":{"shot":"lebar","fokus":"ustaz,ibu","gerak":"out","transisi":"halus"},"aksi":[{"siapa":"ustaz","lakukan":"senang","ekspresi":"senang","pegang":"kitab"},{"siapa":"ibu","lakukan":"bicara","ekspresi":"senang","pegang":"piring"},{"siapa":"pak_rt","lakukan":"jalan","ekspresi":"ketawa","ke":{"x":0.9,"z":0.2}}]}]}"""
        ),
        BuiltInStoryEntry(
            id = "pocong_dapur_masjid",
            category = "Hantu & Mistis",
            title = "Pocong di Dapur Masjid",
            json = """{"judul":"Pocong di Dapur Masjid","hook":"Ada Suara Aneh di Dapur!","latar":"dapur_masjid","waktu":"malam","tokoh":[{"id":"ustaz","jenis":"ustaz","x":-2.1,"z":0.1},{"id":"pocong","jenis":"pocong","x":1.9,"z":0.1},{"id":"kuntilanak","jenis":"kuntilanak","x":3.3,"z":-0.8},{"id":"tuyul","jenis":"tuyul","x":0.3,"z":0.5},{"id":"ayam","jenis":"ayam","x":-0.9,"z":0.4}],"adegan":[{"teks":"Malam Jumat, terdengar suara panci di dapur masjid.","durasi":3.6,"latar":"dapur_masjid","waktu":"malam","kamera":{"shot":"lebar","fokus":"ustaz,pocong","gerak":"in","transisi":"potong"},"aksi":[{"siapa":"ustaz","lakukan":"jalan","ekspresi":"kaget","pegang":"senter","ke":{"x":-1.2,"z":0.2}},{"siapa":"pocong","lakukan":"lompat","ekspresi":"datar"}]},{"teks":"Tiba-tiba pocong, kuntilanak, dan tuyul muncul bareng!","durasi":3.8,"latar":"dapur_masjid","waktu":"malam","kamera":{"shot":"medium","fokus":"pocong,kuntilanak","transisi":"cepat"},"aksi":[{"siapa":"pocong","lakukan":"melayang","ekspresi":"kaget"},{"siapa":"kuntilanak","lakukan":"melayang","ekspresi":"ketawa"},{"siapa":"tuyul","lakukan":"melayang","ekspresi":"senang"}]},{"teks":"Ayam kaget berkokok dan bulu ayamnya beterbangan!","durasi":3.4,"latar":"halaman_masjid","waktu":"malam","kamera":{"shot":"medium","fokus":"ayam,ustaz","transisi":"halus"},"aksi":[{"siapa":"ayam","lakukan":"kabur","ekspresi":"takut","ke":{"x":-2.5,"z":0.5}},{"siapa":"ustaz","lakukan":"tunjuk","ekspresi":"senang","pegang":"tasbih"}],"efek":["bulu_ayam"]},{"teks":"Ternyata hantu-hantunya lari balik ke kuburan tua!","durasi":4,"latar":"hm_kuburan_tua","waktu":"malam","kamera":{"shot":"lebar","fokus":"pocong,kuntilanak","gerak":"out","transisi":"halus"},"aksi":[{"siapa":"pocong","lakukan":"kabur","ekspresi":"takut"},{"siapa":"kuntilanak","lakukan":"melayang","ekspresi":"kaget"},{"siapa":"tuyul","lakukan":"kabur","ekspresi":"kaget"}]}]}"""
        )
    )

    private val stripTagsRegex = Regex("<[^<>]*>|\\[[^\\]]*]")
    private val multiSpaceRegex = Regex("\\s+")
    private val trailingCommaRegex = Regex(",\\s*([}\\]])")

    fun cleanText(raw: String?): String =
        (raw ?: "").replace(stripTagsRegex, " ").replace(multiSpaceRegex, " ").trim()

    fun formatPartLabel(raw: String?): String {
        val v = (raw ?: "").trim()
        if (v.isEmpty() || v == "0") return ""
        return if (v.all { it.isDigit() }) "Part $v" else v.take(20)
    }

    private val placeKeywords = listOf(
        "toko" to "toko_utama",
        "pos ronda" to "pos_ronda",
        "gardu" to "pos_ronda",
        "jalan" to "pinggir_jalan",
        "sungai" to "sungai_hutan",
        "kolam" to "kolam",
        "laut" to "laut",
        "pantai" to "laut",
        "pasar" to "pasar",
        "sawah" to "sawah",
        "warung" to "warung_desa",
        "sekolah" to "sekolah",
        "dapur masjid" to "dapur_masjid",
        "tempat wudhu" to "tempat_wudhu",
        "masjid" to "halaman_masjid",
        "mushola" to "teras_masjid",
        "kuburan" to "hm_kuburan_tua",
        "makam" to "hm_kuburan_tua",
        "beringin" to "hm_pohon_beringin",
        "dapur" to "dapur",
        "perkotaan" to "perkotaan",
        "kota" to "perkotaan",
        "peternakan" to "peternakan",
        "perkebunan" to "perkebunan",
        "jembatan" to "jembatan",
        "spbu" to "spbu",
        "pom bensin" to "spbu",
        "tempat parkir" to "tempat_parkir",
        "parkiran" to "tempat_parkir",
        "pemakaman" to "pemakaman",
        "atap rumah" to "atap_rumah",
        "atap" to "atap_rumah",
        "teras rumah" to "teras_rumah",
        "balkon" to "balkon",
        "saung" to "saung",
        "gubuk" to "gubuk",
        "kandang ayam" to "kandang_ayam",
        "kandang sapi" to "kandang_sapi",
        "kolam ikan" to "kolam_ikan",
        "sumur" to "sumur",
        "toilet umum" to "toilet_umum",
        "warung kopi" to "warung_kopi",
        "warkop" to "warung_kopi",
        "bengkel" to "bengkel",
        "toko kelontong" to "toko_kelontong",
        "desa" to "desa",
        "hutan" to "hutan",
        "stadion" to "stadion_utama",
        "lapangan bola" to "lapangan_bola",
        "futsal" to "arena_futsal",
        "medan perang" to "medan_perang",
        "parit" to "parit_pertahanan",
        "markas" to "markas_militer",
        "benteng" to "benteng_perang"
    )

    private val itemKeywords = listOf(
        Regex("pot bunga") to "pot_bunga",
        Regex("mobil-mobilan|mainan mobil|mainan") to "mainan",
        Regex("selimut") to "selimut",
        Regex("jam tangan") to "jam_tangan",
        Regex("gantungan kunci|gantungan") to "gantungan_kunci",
        Regex("botol minum") to "botol_minum",
        Regex("kipas tangan") to "kipas_tangan",
        Regex("garpu taman") to "garpu_taman",
        Regex("penyiram tanaman|penyiram") to "penyiram_tanaman",
        Regex("jaring ikan|\\bjaring\\b") to "jaring_ikan",
        Regex("nasi bungkus") to "nasi_bungkus",
        Regex("mie instan|mi instan") to "mie_instan",
        Regex("es teh") to "es_teh",
        Regex("gelas teh|teh hangat") to "gelas_teh",
        Regex("bola sepak") to "bola_sepak",
        Regex("pensil") to "pensil",
        Regex("pulpen|bolpen|pena") to "pulpen",
        Regex("penghapus") to "penghapus",
        Regex("penggaris") to "penggaris",
        Regex("televisi|\\btv\\b") to "televisi",
        Regex("kipas angin|kipas") to "kipas_angin",
        Regex("setrika") to "setrika",
        Regex("sepatu") to "sepatu",
        Regex("keranjang") to "keranjang",
        Regex("karung") to "karung",
        Regex("cangkul") to "cangkul",
        Regex("sekop") to "sekop",
        Regex("\\barit\\b") to "arit",
        Regex("sabit") to "sabit",
        Regex("parang|golok") to "parang",
        Regex("batu bata") to "batu_bata",
        Regex("genteng") to "genteng",
        Regex("ban bekas") to "ban_bekas",
        Regex("botol") to "botol_plastik",
        Regex("kaleng") to "kaleng_bekas",
        Regex("kardus") to "kardus",
        Regex("kayu bakar") to "kayu_bakar",
        Regex("tempurung|batok kelapa") to "tempurung_kelapa",
        Regex("\\bhp\\b|ponsel|telepon") to "hp",
        Regex("laptop") to "laptop",
        Regex("kamera") to "kamera",
        Regex("radio") to "radio",
        Regex("mikrofon|\\bmic\\b") to "mikrofon",
        Regex("tas belanja|belanjaan") to "tas_belanja",
        Regex("ransel") to "ransel",
        Regex("koper") to "koper",
        Regex("\\btas\\b") to "tas_tangan",
        Regex("dompet") to "dompet",
        Regex("\\bkunci\\b") to "kunci",
        Regex("kacamata") to "kacamata",
        Regex("\\bmug\\b|cangkir") to "mug",
        Regex("\\bkaos\\b|\\bbaju\\b") to "kaos",
        Regex("jaket") to "jaket",
        Regex("\\bhelm\\b") to "helm",
        Regex("\\btopi\\b") to "topi",
        Regex("boneka") to "boneka",
        Regex("payung") to "payung_lipat",
        Regex("kado|hadiah|oleh-oleh") to "kado",
        Regex("\\bbuku\\b") to "buku",
        Regex("\\buang\\b") to "uang",
        Regex("\\bbunga\\b") to "bunga",
        Regex("balon") to "balon",
        Regex("\\bbola\\b") to "bola",
        Regex("piala|trofi") to "piala",
        Regex("peluit") to "peluit",
        Regex("kartu merah") to "kartu_merah",
        Regex("kartu kuning") to "kartu_kuning",
        Regex("perisai") to "perisai",
        Regex("pedang") to "pedang",
        Regex("teropong") to "teropong",
        Regex("p3k|obat") to "kotak_p3k",
        Regex("walkie|ht\\b") to "walkie_talkie",
        Regex("bendera") to "bendera_perang",
        Regex("bulu ayam") to "bulu_ayam",
        Regex("kemoceng") to "kemoceng",
        Regex("sajadah") to "sajadah",
        Regex("tasbih") to "tasbih",
        Regex("kitab|quran|al-qur'an") to "kitab",
        Regex("wajan") to "wajan",
        Regex("panci") to "panci",
        Regex("spatula|sutil") to "spatula",
        Regex("piring") to "piring",
        Regex("sendok") to "sendok",
        Regex("garpu") to "garpu",
        Regex("gelas") to "gelas",
        Regex("handuk") to "handuk",
        Regex("cermin") to "cermin",
        Regex("gayung") to "gayung",
        Regex("\\blap\\b") to "lap",
        Regex("\\bpel\\b") to "pel",
        Regex("gunting") to "gunting",
        Regex("obeng") to "obeng",
        Regex("\\bpalu\\b") to "palu",
        Regex("\\btang\\b") to "tang",
        Regex("gergaji") to "gergaji",
        Regex("pancing") to "pancing",
        Regex("roti") to "roti",
        Regex("pisang") to "pisang",
        Regex("apel") to "apel",
        Regex("mangga") to "mangga",
        Regex("kopi") to "kopi",
        Regex("susu") to "susu",
        Regex("gorengan") to "gorengan",
        Regex("sapu") to "sapu",
        Regex("ember") to "ember_air",
        Regex("kendi") to "kendi",
        Regex("tampah") to "tampah",
        Regex("senter") to "senter",
        Regex("lilin") to "lilin"
    )

    private val useKeywords = listOf(
        Triple(Regex("(naik|mengendarai|bawa) (sepeda )?(motor )?matic"), "naik", "motor_matic"),
        Triple(Regex("(jualan|berjualan|dorong\\w*)( gerobak)? ketoprak"), "jualan", "gerobak_ketoprak"),
        Triple(Regex("(jualan|berjualan)( es)\\b"), "jualan", "gerobak_es"),
        Triple(Regex("(jualan|berjualan) gorengan"), "jualan", "gerobak_gorengan"),
        Triple(Regex("(naik|mengendarai|menyetir|bawa) (sepeda )?motor biru"), "naik", "motor_biru"),
        Triple(Regex("(naik|mengendarai|bawa) (sepeda )?motor"), "naik", "motor_merah"),
        Triple(Regex("(naik|menyetir|bawa) (mobil )?pikap"), "naik", "pikap"),
        Triple(Regex("(naik|menyetir|bawa) mobil biru"), "naik", "mobil_biru"),
        Triple(Regex("(naik|menyetir|bawa) mobil(?!-)"), "naik", "mobil_putih"),
        Triple(Regex("dorong\\w* gerobak bakso"), "dorong", "gerobak_bakso"),
        Triple(Regex("dorong\\w* gerobak"), "dorong", "gerobak_kayu"),
        Triple(Regex("(jualan|berjualan) bakso"), "jualan", "gerobak_bakso"),
        Triple(Regex("(jualan|berjualan) (siomay|batagor)"), "jualan", "gerobak_siomay")
    )

    private val walkRegex = Regex("\\b(berjalan|jalan-jalan|jalan ke|pergi|menuju|pulang|datang|mendekati|menghampiri|berlari|lari|melangkah)\\b")

    private val whoKeywords: List<Pair<Regex, String>> = listOf(
        Regex("\\bsi air\\b|tetes air|karakter air") to "si_air",
        Regex("anak[^,.]*pelit|pelit") to "anak_pelit",
        Regex("julid|gosip|nyinyir") to "ibu_julid",
        Regex("cerewet") to "ibu_cerewet",
        Regex("jahil|nakal") to "anak_jahil",
        Regex("maling|pencuri") to "maling",
        Regex("hansip|ronda") to "hansip",
        Regex("pak rt") to "pak_rt",
        Regex("juragan") to "juragan",
        Regex("petani") to "petani",
        Regex("nelayan") to "nelayan",
        Regex("kakek") to "kakek",
        Regex("nenek") to "nenek",
        Regex("guru") to "guru",
        Regex("penjual|pedagang") to "penjual",
        Regex("ibu") to "ibu",
        Regex("anak|bocah") to "anak_tani",
        Regex("bapak|warga|pemuda") to "warga",
        Regex("kucing") to "kucing",
        Regex("ayam") to "ayam",
        Regex("\\bkoi\\b") to "koi",
        Regex("mas koki") to "mas_koki",
        Regex("\\blele\\b") to "lele",
        Regex("ikan mas(?! koki)") to "ikan_mas",
        Regex("\\bnila\\b") to "nila",
        Regex("\\bgabus\\b") to "gabus",
        Regex("\\bgurami\\b") to "gurami",
        Regex("\\bcupang\\b") to "cupang",
        Regex("\\bpatin\\b") to "patin",
        Regex("\\btuna\\b") to "tuna",
        Regex("\\bmarlin\\b") to "marlin",
        Regex("kiper|penjaga gawang") to "kiper",
        Regex("wasit") to "wasit",
        Regex("striker|penyerang") to "striker",
        Regex("pemain bola|pesepak bola") to "pemain_garuda",
        Regex("komandan") to "komandan",
        Regex("jenderal") to "jenderal",
        Regex("tentara|prajurit|pasukan") to "tentara",
        Regex("medis") to "medis_perang",
        Regex("pejuang") to "pejuang",
        Regex("musuh") to "prajurit_musuh",
        Regex("ustaz|ustadz|pak kyai") to "ustaz",
        Regex("pocong") to "pocong",
        Regex("kuntilanak|kunti") to "kuntilanak",
        Regex("tuyul") to "tuyul",
        Regex("genderuwo") to "genderuwo",
        Regex("sundel bolong") to "sundel_bolong",
        Regex("wewe gombel") to "wewe_gombel",
        Regex("jalangkung") to "jalangkung",
        Regex("hantu putih|hantu|setan|arwah") to "hantu_putih"
    )

    private val narPlaceKeywords = listOf(
        Regex("stadion|arena bola") to "stadion_utama",
        Regex("medan perang|pertempuran") to "medan_perang",
        Regex("markas") to "markas_militer",
        Regex("parit") to "parit_pertahanan",
        Regex("benteng") to "benteng_perang",
        Regex("futsal") to "arena_futsal",
        Regex("toko") to "toko_utama",
        Regex("gardu") to "pos_ronda",
        Regex("pos ronda") to "pos_ronda",
        Regex("\\bkolam\\b") to "kolam",
        Regex("\\bsungai\\b") to "sungai_hutan",
        Regex("warung") to "warung_desa",
        Regex("sawah") to "sawah",
        Regex("laut") to "laut",
        Regex("dermaga") to "dermaga",
        Regex("pasar") to "pasar",
        Regex("kelas") to "kelas",
        Regex("sekolah") to "sekolah",
        Regex("hutan") to "hutan",
        Regex("dapur masjid") to "dapur_masjid",
        Regex("tempat wudhu") to "tempat_wudhu",
        Regex("masjid") to "halaman_masjid",
        Regex("mushola") to "teras_masjid",
        Regex("kuburan|makam") to "hm_kuburan_tua",
        Regex("beringin") to "hm_pohon_beringin",
        Regex("dapur") to "dapur",
        Regex("perkotaan|kota") to "perkotaan",
        Regex("peternakan") to "peternakan",
        Regex("perkebunan") to "perkebunan",
        Regex("jembatan") to "jembatan",
        Regex("spbu|pom bensin") to "spbu",
        Regex("tempat parkir|parkiran") to "tempat_parkir",
        Regex("pemakaman") to "pemakaman",
        Regex("atap rumah|atap") to "atap_rumah",
        Regex("teras rumah") to "teras_rumah",
        Regex("balkon") to "balkon",
        Regex("saung") to "saung",
        Regex("gubuk") to "gubuk",
        Regex("kandang ayam") to "kandang_ayam",
        Regex("kandang sapi") to "kandang_sapi",
        Regex("kolam ikan") to "kolam_ikan",
        Regex("sumur") to "sumur",
        Regex("toilet umum|\\bwc\\b") to "toilet_umum",
        Regex("warung kopi|warkop") to "warung_kopi",
        Regex("bengkel") to "bengkel",
        Regex("toko kelontong") to "toko_kelontong",
        Regex("ruang tamu") to "ruang_tamu",
        Regex("kamar") to "kamar",
        Regex("teras") to "teras",
        Regex("kebun") to "ladang",
        Regex("balai") to "balai_desa",
        Regex("lapangan") to "lapangan",
        Regex("kampung|desa") to "kampung"
    )

    private val narPropKeywords = listOf(
        Regex("ketoprak") to "gerobak_ketoprak",
        Regex("matic") to "motor_matic",
        Regex("gardu") to "gardu",
        Regex("gazebo") to "gazebo",
        Regex("siomay|batagor") to "gerobak_siomay",
        Regex("gerobak (mie )?bakso|tukang bakso") to "gerobak_bakso",
        Regex("gerobak") to "gerobak_kayu",
        Regex("jajanan|kedai") to "warung_jajan",
        Regex("pikap|pick ?up") to "pikap",
        Regex("mobil biru") to "mobil_biru",
        Regex("mobil(?!-)") to "mobil_putih",
        Regex("motor biru") to "motor_biru",
        Regex("motor\\b") to "motor_merah",
        Regex("pos ronda") to "pos_ronda",
        Regex("bangku") to "bangku",
        Regex("kursi") to "kursi",
        Regex("tikar") to "tikar",
        Regex("batu(?! bata)") to "batu",
        Regex("saung") to "saung",
        Regex("kasur|tempat tidur") to "kasur",
        Regex("warung") to "warung",
        Regex("sajadah") to "sajadah",
        Regex("tikar masjid|karpet masjid") to "tikar_masjid",
        Regex("meja makan") to "meja_makan"
    )

    fun parseScript(
        rawText: String,
        overrides: StoryOverrides = StoryOverrides(),
        audioDurationSec: Float? = null
    ): ParsedStory {
        val a = rawText.indexOf('{')
        val b = rawText.lastIndexOf('}')
        require(a >= 0 && b > a) { "JSON tidak ditemukan" }
        val cleaned = rawText.substring(a, b + 1).replace(trailingCommaRegex, "$1")
        val j = JSONObject(cleaned)
        val rawScenes = j.optJSONArray("adegan")
        require(rawScenes != null && rawScenes.length() > 0) { "\"adegan\" kosong" }

        val rawTokoh = j.optJSONArray("tokoh")
        val chars = mutableListOf<CharacterSpec>()
        val seenCharIds = mutableSetOf<String>()
        val rawByCharId = mutableMapOf<String, JSONObject>()
        val idAlias = mutableMapOf<String, String>()
        if (rawTokoh != null && rawTokoh.length() > 0) {
            for (i in 0 until rawTokoh.length()) {
                val c = rawTokoh.optJSONObject(i) ?: continue
                val id = c.optString("id", "t$i").trim().lowercase().ifBlank { "t$i" }
                val rawType = c.optString("jenis", "warga").trim().lowercase()
                val type = if (ToonCatalog.isCharacterValid(rawType)) rawType else "warga"
                val x = c.optDouble("x", (i * 2 - 1).toDouble()).toFloat().coerceIn(-4.5f, 4.5f)
                val z = c.optDouble("z", 0.0).toFloat().coerceIn(-5f, 5f)
                if (!seenCharIds.add(id)) continue
                // Merge accidental duplicate characters of the exact same type placed on top of each other
                val overlappingSame = chars.find { it.type == type && hypot(it.x - x, it.z - z) < 0.85f }
                if (overlappingSame != null) {
                    idAlias[id] = overlappingSame.id
                    continue
                }
                val sign = c.optString("papan", "").take(14)
                chars.add(CharacterSpec(id, type, x, z, sign))
                rawByCharId[id] = c
            }
        }
        if (chars.isEmpty()) {
            chars.add(CharacterSpec("udin", "petani", -1f, 0f))
        }

        // Prevent character overlap adaptively for any number of characters
        if (chars.size > 1) {
            val minGap = minOf(1.7f, 8.2f / (chars.size - 1).coerceAtLeast(1))
            for (i in chars.indices) {
                var cx = chars[i].x
                val cz = chars[i].z
                repeat(12) {
                    val conflict = chars.take(i).find { hypot(it.x - cx, it.z - cz) < minGap } ?: return@repeat
                    cx = (conflict.x + if (conflict.x > 1f) -minGap else minGap).coerceIn(-4.5f, 4.5f)
                }
                chars[i] = chars[i].copy(x = cx)
            }
        }

        // Apply cast overrides without creating duplicate tambahan characters
        listOf(overrides.char1, overrides.char2, overrides.char3).forEachIndexed { i, v ->
            if (v.isNotBlank() && ToonCatalog.isCharacterValid(v)) {
                if (i < chars.size) {
                    chars[i] = chars[i].copy(type = v)
                } else if (chars.none { it.type == v }) {
                    chars.add(CharacterSpec("tambahan$i", v, if (i == 2) -3f else 3f, -1.5f))
                }
            }
        }

        val pos = mutableMapOf<String, Pair<Float, Float>>()
        val exprs = mutableMapOf<String, String>()
        val poses = mutableMapOf<String, PoseState>()
        val held = mutableMapOf<String, String>()
        val using = mutableMapOf<String, UseState>()

        var props = mutableListOf<PropPlacement>()
        val rawObj = j.optJSONArray("objek")
        if (rawObj != null) {
            for (i in 0 until rawObj.length()) {
                val o = rawObj.optJSONObject(i) ?: continue
                val kind = o.optString("jenis")
                if (ToonCatalog.ALAS.containsKey(kind)) {
                    props.add(
                        PropPlacement(
                            kind,
                            o.optDouble("x", 0.0).toFloat().coerceIn(-4.5f, 4.5f),
                            o.optDouble("z", -1.0).toFloat().coerceIn(-5f, 5f)
                        )
                    )
                }
            }
        }

        fun seatOn(id: String, propKind: String) {
            if (!ToonCatalog.ALAS.containsKey(propKind)) return
            val (px, pz) = pos[id] ?: return
            var o = props.find { it.type == propKind && hypot(it.x - px, it.z - pz) < 2.6f }
            if (o == null) {
                o = PropPlacement(propKind, px, pz)
                props.add(o)
            }
            val lb = if (Regex("pos|gardu|gazebo|saung").containsMatchIn(propKind)) 1.3f else 0.7f
            val dx = if (px == o.x) 0f else kotlin.math.sign(px - o.x) * lb
            pos[id] = ((o.x + dx).coerceIn(-4.5f, 4.5f)) to o.z
        }

        chars.forEach { c ->
            pos[c.id] = c.x to c.z
            val d = rawByCharId[c.id]
            if (d != null) {
                val di = d.optString("di")
                val pStr = d.optString("pose")
                if (di.isNotBlank() && ToonCatalog.ALAS.containsKey(di)) {
                    seatOn(c.id, di)
                    poses[c.id] = PoseState(if (pStr in ToonCatalog.POSES) pStr else "duduk", di, pos[c.id]?.first, pos[c.id]?.second)
                } else if (pStr in ToonCatalog.POSES) {
                    poses[c.id] = PoseState(pStr)
                }
                val peg = d.optString("pegang")
                if (ToonCatalog.ITEMS.containsKey(peg)) held[c.id] = peg
                val bnd = d.optString("benda")
                if (ToonCatalog.VEHICLES.containsKey(bnd)) {
                    val mode = d.optString("pakai").ifBlank { if (ToonCatalog.VEHICLES[bnd] == "gerobak") "jualan" else "naik" }
                    using[c.id] = UseState(mode, bnd)
                }
            }
        }

        var t = 0f
        var curTime = j.optString("waktu", "siang").ifBlank { "siang" }
        var curCropStage = j.optString("padi", "muda").ifBlank { "muda" }
        var curCropGlobal = j.optString("tanaman", "")
        var curDitch = false
        var curPlace = j.optString("latar", "sawah").ifBlank { "sawah" }
        var curHouseGlobal = j.optString("rumah", "")
        val boardText = j.optString("papan", "GORENGAN").ifBlank { "GORENGAN" }.take(14)

        var dialogPlaceFollow = ""
        var scriptPlaceTrack: String? = null
        val prevWalkPos = mutableMapOf<String, Pair<Float, Float>>()

        val scenes = mutableListOf<SceneSpec>()
        for (i in 0 until rawScenes.length()) {
            val s = rawScenes.optJSONObject(i) ?: continue
            val explicitPlace = s.optString("latar")
            if (s.has("waktu") && s.optString("waktu").isNotBlank()) curTime = s.optString("waktu")
            if (s.has("padi") && s.optString("padi").isNotBlank()) curCropStage = s.optString("padi")
            if (s.has("parit")) curDitch = s.optBoolean("parit", curDitch)
            if (explicitPlace.isNotBlank()) curPlace = explicitPlace

            val dur = s.optDouble("durasi", 3.5).toFloat().coerceIn(0.5f, 120f)
            val explicitStart = if (s.has("mulai") && !s.isNull("mulai")) s.optDouble("mulai").toFloat() else null
            val text = cleanText(s.optString("teks"))
            val tk = text.lowercase()

            val fromMap = pos.toMutableMap()
            val actions = mutableMapOf<String, ActionSpec>()
            val rawActions = s.optJSONArray("aksi")
            if (rawActions != null) {
                for (ai in 0 until rawActions.length()) {
                    val x = rawActions.optJSONObject(ai) ?: continue
                    val rawId = x.optString("siapa").trim().lowercase()
                    val id = idAlias[rawId] ?: rawId
                    if (!pos.containsKey(id)) continue
                    val act = x.optString("lakukan", "diam").ifBlank { "diam" }
                    val expr = x.optString("ekspresi").takeIf { it.isNotBlank() }
                    val di = x.optString("di").takeIf { it.isNotBlank() }
                    val ke = x.optJSONObject("ke")
                    val hasHold = x.has("pegang")
                    val holdVal = if (hasHold && !x.isNull("pegang")) x.optString("pegang") else null
                    val veh = x.optString("benda").takeIf { it.isNotBlank() }

                    actions[id] = ActionSpec(
                        who = id,
                        act = act,
                        expression = expr,
                        moveToX = ke?.optDouble("x")?.toFloat(),
                        moveToZ = ke?.optDouble("z")?.toFloat(),
                        onProp = di,
                        holdItem = holdVal,
                        hasHoldOverride = hasHold,
                        vehicle = veh
                    )
                    if (expr != null) exprs[id] = expr
                    if (di != null && ToonCatalog.ALAS.containsKey(di)) {
                        seatOn(id, di)
                        fromMap[id] = pos[id]!!
                        poses[id] = PoseState(if (act in ToonCatalog.POSES) act else "duduk", di, pos[id]?.first, pos[id]?.second)
                    } else if (act in ToonCatalog.POSES) {
                        poses[id] = PoseState(act)
                    } else if (ke != null || act == "kabur" || act == "cangkul") {
                        poses.remove(id)
                    }
                    if (ke != null) {
                        val cur = pos[id]!!
                        val nx = ke.optDouble("x", cur.first.toDouble()).toFloat().coerceIn(-4.5f, 4.5f)
                        val nz = ke.optDouble("z", cur.second.toDouble()).toFloat().coerceIn(-5f, 5f)
                        pos[id] = nx to nz
                    }
                }
            }

            // Determine place (dialog keyword overrides script unless user picked override)
            var placeId = if (overrides.placeId.isNotBlank() && ToonCatalog.ALL_PLACES.containsKey(overrides.placeId)) {
                overrides.placeId
            } else {
                val matched = when {
                    Regex("\\b(pos ronda|gardu)\\b").containsMatchIn(tk) -> "pos_ronda"
                    else -> placeKeywords.find { (k, id) ->
                        ToonCatalog.ALL_PLACES.containsKey(id) &&
                            Regex("\\b(di|ke) (tepi |pinggir |depan |dalam )?$k\\b").containsMatchIn(tk)
                    }?.second
                }
                if (matched != null) {
                    dialogPlaceFollow = matched
                } else if (explicitPlace.isNotBlank() && scriptPlaceTrack != null && explicitPlace != scriptPlaceTrack) {
                    dialogPlaceFollow = ""
                }
                if (explicitPlace.isNotBlank()) scriptPlaceTrack = explicitPlace
                val chosen = dialogPlaceFollow.ifBlank { curPlace }
                if (ToonCatalog.ALL_PLACES.containsKey(chosen)) chosen else "sawah"
            }
            if (placeId == "toko") placeId = "toko_utama"

            val placeSpec = ToonCatalog.ALL_PLACES[placeId] ?: ToonCatalog.ALL_PLACES["sawah"]!!
            val ground = placeSpec.ground

            // Held items & vehicles from text + actions
            val rawKam = s.optJSONObject("kamera")
            val kam = CameraSpec(
                shot = rawKam?.optString("shot", "medium")?.ifBlank { "medium" } ?: "medium",
                focus = rawKam?.optString("fokus", "") ?: "",
                move = rawKam?.optString("gerak", "") ?: "",
                transition = rawKam?.optString("transisi", "halus")?.ifBlank { "halus" } ?: "halus"
            )

            // Determine which characters are present in this scene
            val mentions = chars.filter { c ->
                listOf(c.id, c.type.replace("_", " ")).any { nm ->
                    val safeNm = nm.replace(Regex("[^a-z0-9 ]"), "")
                    safeNm.isNotBlank() && Regex("\\b$safeNm\\b").containsMatchIn(tk)
                }
            }.map { it.id }
            val focusList = kam.focus.lowercase().split(",")
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .map { idAlias[it] ?: it }
            val activeIds = actions.filter { (_, aSpec) -> aSpec.act != "diam" || aSpec.moveToX != null }.keys.toList()
            val rawHadir = s.optJSONArray("hadir")
            val presentIds = if (rawHadir != null && rawHadir.length() > 0) {
                val explicitSet = (0 until rawHadir.length()).map {
                    val rawId = rawHadir.optString(it).trim().lowercase()
                    idAlias[rawId] ?: rawId
                }.toSet()
                chars.map { it.id }.filter { it in explicitSet }
            } else {
                // Keep all established story characters visible in canonical order
                // so two characters (e.g. pak_rt & petani) never vanish and swap places per scene.
                chars.map { it.id }
            }.ifEmpty { listOf(chars.first().id) }

            val candidateActors = (activeIds + mentions + focusList).distinct()
            val primaryActor = candidateActors.firstOrNull { it in presentIds }
                ?: actions.values.find { it.act == "bicara" && it.who in presentIds }?.who
                ?: actions.values.firstOrNull { it.who in presentIds }?.who
                ?: presentIds.firstOrNull()
                ?: chars.first().id

            // Detect vehicles & items from text
            val matchedUse = useKeywords.find { it.first.containsMatchIn(tk) }
            if (matchedUse != null && pos.containsKey(primaryActor)) {
                using[primaryActor] = UseState(matchedUse.second, matchedUse.third)
            }
            val matchedItem = itemKeywords.find { it.first.containsMatchIn(tk) }
            if (matchedItem != null) {
                held[primaryActor] = matchedItem.second
            }
            actions.values.forEach { aSpec ->
                if (aSpec.hasHoldOverride) {
                    if (aSpec.holdItem != null && ToonCatalog.ITEMS.containsKey(aSpec.holdItem)) held[aSpec.who] = aSpec.holdItem
                    else held.remove(aSpec.who)
                }
                if (aSpec.act == "turun" || aSpec.act == "duduk" || aSpec.act == "tidur") using.remove(aSpec.who)
                else if (aSpec.act in listOf("naik", "dorong", "jualan") && aSpec.vehicle != null && ToonCatalog.VEHICLES.containsKey(aSpec.vehicle)) {
                    using[aSpec.who] = UseState(aSpec.act, aSpec.vehicle)
                }
            }
            if (overrides.heldItemId.isNotBlank() && ToonCatalog.ITEMS.containsKey(overrides.heldItemId)) {
                held[chars.first().id] = overrides.heldItemId
            }

            // Pick/take action detection
            if (Regex("ambil|pungut").containsMatchIn(tk) && actions.values.none { it.act == "ambil" } && matchedItem != null) {
                val cur = actions[primaryActor]
                actions[primaryActor] = (cur ?: ActionSpec(primaryActor)).copy(act = "ambil")
            }

            // Walking clamping & aquatic safety
            val walkerId = if (walkRegex.containsMatchIn(tk)) {
                mentions.find { it in presentIds } ?: activeIds.firstOrNull() ?: presentIds.first()
            } else ""

            val sceneFrom = fromMap.toMutableMap()
            val sceneTo = pos.toMutableMap()

            chars.forEach { c ->
                val isAir = ToonCatalog.isAquaticCharacter(c.type)
                fun clampEnv(q: Pair<Float, Float>): Pair<Float, Float> {
                    val x = q.first
                    var z = q.second
                    if (ground == "sawah") {
                        z = if (isAir) -3.2f else z.coerceIn(0f, 1.4f)
                    } else if (isAir) {
                        if (ground == "laut") z = minOf(z, 1.8f)
                        else if (ground == "sungai" || ground == "pantai") z = -3.6f
                    } else {
                        if (ground == "laut" && (actions[c.id]?.moveToX != null || c.id == walkerId)) z = maxOf(z, 4f)
                        else if (ground == "sungai" || ground == "pantai") z = maxOf(z, -1f)
                    }
                    return x to z
                }

                var dFrom = clampEnv(prevWalkPos[c.id] ?: sceneFrom[c.id] ?: (0f to 0f))
                var dTo = clampEnv(if (actions[c.id]?.moveToX != null) sceneTo[c.id] ?: dFrom else dFrom)
                if (c.id == walkerId && actions[c.id]?.moveToX == null && !poses.containsKey(c.id)) {
                    val dir = if (dFrom.first >= 0f) -1f else 1f
                    // Scale stride by scene duration so short scenes never look like sprinting/sliding
                    val walkDist = (dur * 0.85f).coerceIn(1.1f, 2.4f)
                    var targetX = (dFrom.first + dir * walkDist).coerceIn(-4.2f, 4.2f)
                    if (kotlin.math.abs(targetX - dFrom.first) < 0.75f) {
                        targetX = (dFrom.first - dir * walkDist).coerceIn(-4.2f, 4.2f)
                    }
                    dTo = clampEnv(targetX to dFrom.second)
                    val old = actions[c.id] ?: ActionSpec(c.id)
                    actions[c.id] = old.copy(moveToX = dTo.first, moveToZ = dTo.second)
                }
                sceneFrom[c.id] = dFrom
                sceneTo[c.id] = dTo
                prevWalkPos[c.id] = dTo
            }

            // Props for this scene
            val usedVehs = using.values.map { it.item }.toSet()
            var sceneProps = props.filter { it.type !in usedVehs }.toMutableList()
            val scenePoses = poses.toMutableMap()

            if (placeId == "pos_ronda") {
                var pr: PropPlacement? = null
                presentIds.forEach { id ->
                    val seated = scenePoses[id] ?: if (Regex("\\bduduk\\b").containsMatchIn(tk)) PoseState("duduk") else null
                    if (seated != null && seated.pose != "berdiri") {
                        val (tx, tz) = sceneTo[id] ?: (0f to 0f)
                        if (pr == null) pr = PropPlacement("pos_ronda", tx, tz)
                        scenePoses[id] = PoseState(seated.pose, "pos_ronda", tx, tz)
                    }
                }
                if (pr != null) sceneProps = mutableListOf(pr!!)
            }

            if (overrides.propId.isNotBlank() && ToonCatalog.ALAS.containsKey(overrides.propId)) {
                var placed: PropPlacement? = null
                presentIds.forEach { id ->
                    val p = scenePoses[id]
                    if (p != null && p.pose != "berdiri") {
                        val (tx, tz) = sceneTo[id] ?: (0f to 0f)
                        if (placed == null) placed = PropPlacement(overrides.propId, tx, tz)
                        scenePoses[id] = PoseState(p.pose, overrides.propId, tx, tz)
                    }
                }
                sceneProps = mutableListOf(placed ?: PropPlacement(overrides.propId, 0f, -2.4f))
            }

            val sideChosen = listOf(overrides.leftPropId, overrides.rightPropId).filter { it.isNotBlank() && ToonCatalog.ALAS.containsKey(it) }
            if (sideChosen.isNotEmpty()) {
                sceneProps = sceneProps.filter { it.type !in sideChosen }.toMutableList()
                sideChosen.forEachIndexed { idx, kind ->
                    sceneProps.add(PropPlacement(kind, if (idx > 0) 2.1f else -2.1f, if (ground == "sawah") -0.35f else if (idx > 0) -3.4f else -2.2f))
                }
            }

            if (placeId == "toko_utama" && sceneProps.none { it.type == "toko_utama" }) {
                sceneProps.add(0, PropPlacement("toko_utama", 0f, -4.2f))
            }

            if (ground == "sawah") {
                sceneProps = sceneProps.map { it.copy(z = it.z.coerceIn(0f, 1.4f)) }.toMutableList()
                scenePoses.keys.toList().forEach { id ->
                    val p = scenePoses[id]!!
                    if (p.x != null && p.z != null) {
                        val tgt = sceneTo[id]
                        if (tgt != null) scenePoses[id] = p.copy(x = tgt.first, z = tgt.second)
                    }
                }
            }

            val rawEffects = s.optJSONArray("efek")
            val effects = if (rawEffects != null) (0 until rawEffects.length()).map { rawEffects.optString(it) } else emptyList()

            val timeId = overrides.timeWeatherId.ifBlank { if (ToonCatalog.TIME_WEATHER.containsKey(curTime)) curTime else "siang" }
            val cropId = overrides.cropId.ifBlank {
                val sCrop = s.optString("tanaman").ifBlank { curCropGlobal }
                if (ToonCatalog.CROPS.containsKey(sCrop)) sCrop else ""
            }
            val cropStage = overrides.cropStage.ifBlank { curCropStage }
            val houseId = overrides.houseId.ifBlank { s.optString("rumah").ifBlank { curHouseGlobal } }

            scenes.add(
                SceneSpec(
                    index = i,
                    startTime = t,
                    duration = dur,
                    explicitStart = explicitStart,
                    text = text,
                    camera = kam,
                    actions = actions,
                    fromPos = sceneFrom,
                    toPos = sceneTo,
                    expressions = exprs.toMap(),
                    poses = scenePoses,
                    props = sceneProps,
                    effects = effects,
                    timeWeather = timeId,
                    cropStage = cropStage,
                    cropType = cropId,
                    hasDitch = curDitch,
                    placeId = placeId,
                    houseId = houseId,
                    signText = boardText,
                    presentIds = presentIds,
                    heldItems = held.toMap(),
                    usingItems = using.toMap()
                )
            )
            t += dur
        }

        // Link prevScene
        val linked = scenes.mapIndexed { idx, s -> if (idx > 0) s.copy(prevScene = scenes[idx - 1]) else s }

        // Fit durations to audio if available
        val finalScenes = if (audioDurationSec != null && audioDurationSec > 0.2f) {
            if (linked.all { it.explicitStart != null }) {
                linked.mapIndexed { i, sc ->
                    val st = if (i == 0) 0f else sc.explicitStart!!
                    val nextStart = if (i + 1 < linked.size) linked[i + 1].explicitStart!! else max(audioDurationSec, st + 1f)
                    sc.copy(startTime = st, duration = max(0.3f, nextStart - st))
                }
            } else {
                val scale = audioDurationSec / max(0.1f, t)
                var acc = 0f
                linked.map { sc ->
                    val d = sc.duration * scale
                    val updated = sc.copy(startTime = acc, duration = d)
                    acc += d
                    updated
                }
            }
        } else if (linked.all { it.explicitStart != null }) {
            linked.mapIndexed { i, sc ->
                val st = if (i == 0) 0f else sc.explicitStart!!
                val nextStart = if (i + 1 < linked.size) linked[i + 1].explicitStart!! else st + sc.duration
                sc.copy(startTime = st, duration = max(0.3f, nextStart - st))
            }
        } else {
            linked
        }

        val totalDur = finalScenes.lastOrNull()?.let { it.startTime + it.duration } ?: t
        val title = j.optString("judul", "")
        val hook = overrides.hookText.ifBlank { j.optString("hook").ifBlank { title } }
        val part = formatPartLabel(overrides.partText.ifBlank { j.optString("part") })
        val category = ToonCatalog.ALL_PLACES[finalScenes.first().placeId]?.category ?: ""

        return ParsedStory(
            title = title,
            hook = hook,
            part = part,
            category = category,
            characters = chars,
            scenes = finalScenes,
            totalDuration = totalDur
        )
    }

    fun fromNarrationToJson(title: String, narration: String): String {
        val rawLines = narration.split(Regex("\\n+|(?<=[.!?…])\\s+"))
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        require(rawLines.isNotEmpty()) { "Narasi masih kosong" }

        val chars = mutableListOf<JSONObject>()
        val xSlots = floatArrayOf(-1.1f, 1.1f, -3f, 3f, 0f)
        fun ensureChar(type: String): String {
            val found = chars.find { it.optString("jenis") == type }
            if (found != null) return found.optString("id")
            if (chars.size < 5) {
                val idx = chars.size
                chars.add(JSONObject().apply {
                    put("id", type)
                    put("jenis", type)
                    put("x", xSlots[idx].toDouble())
                    put("z", if (idx < 2) 0.0 else -1.8)
                })
                return type
            }
            return chars.first().optString("id")
        }

        val fullLower = "$title $narration".lowercase()
        var curPlace = narPlaceKeywords.find { it.first.containsMatchIn(fullLower) }?.second ?: "kampung"
        var lastChar: String? = null

        val scenesArr = JSONArray()
        rawLines.forEachIndexed { idx, line ->
            val t = line.lowercase()
            var hits = whoKeywords.mapNotNull { (rx, id) ->
                val m = rx.find(t)
                if (m != null) m.range.first to id else null
            }.sortedBy { it.first }.map { it.second }.toMutableList()
            if (Regex("anak[^,.]*pelit").containsMatchIn(t)) hits.removeAll { it == "anak_tani" }
            if (Regex("pos ronda").containsMatchIn(t) && !Regex("hansip").containsMatchIn(t)) hits.removeAll { it == "hansip" }
            hits.forEach { ensureChar(it) }
            val actorId = if (hits.isNotEmpty()) ensureChar(hits.first()) else (lastChar ?: ensureChar("warga"))
            lastChar = actorId

            curPlace = narPlaceKeywords.find { it.first.containsMatchIn(t) }?.second ?: curPlace
            val expr = when {
                Regex("<cry>|<sigh>|sedih|menangis|nangis|kecewa").containsMatchIn(t) -> "sedih"
                Regex("<laugh|<giggle|<chuckle|tertawa|ketawa|wkwk").containsMatchIn(t) -> "ketawa"
                Regex("<gasp>|kaget|astaga|ternyata").containsMatchIn(t) -> "kaget"
                Regex("<groan>|marah|kesal|geram").containsMatchIn(t) -> "marah"
                Regex("senang|bahagia|akhirnya").containsMatchIn(t) -> "senang"
                else -> "datar"
            }

            val prop = narPropKeywords.find { it.first.containsMatchIn(t) }?.second
            val action = JSONObject().apply {
                put("siapa", actorId)
                put("ekspresi", expr)
                when {
                    Regex("duduk|nongkrong|bersantai").containsMatchIn(t) -> {
                        put("lakukan", "duduk")
                        put("di", prop ?: "bangku")
                    }
                    Regex("tidur|rebahan").containsMatchIn(t) -> {
                        put("lakukan", "tidur")
                        put("ekspresi", "tidur")
                        put("di", prop ?: "tikar")
                    }
                    Regex("jongkok").containsMatchIn(t) -> put("lakukan", "jongkok")
                    Regex("lari|kabur").containsMatchIn(t) -> {
                        put("lakukan", "kabur")
                        val cx = chars.find { it.optString("id") == actorId }?.optDouble("x", 0.0) ?: 0.0
                        put("ke", JSONObject().apply { put("x", if (cx < 0) -4.5 else 4.5); put("z", 0.0) })
                    }
                    Regex("cangkul").containsMatchIn(t) -> put("lakukan", "cangkul")
                    Regex("menunjuk|tunjuk|lihat").containsMatchIn(t) -> put("lakukan", "tunjuk")
                    Regex("bisik|gosip").containsMatchIn(t) -> put("lakukan", "bisik")
                    Regex("goreng|masak").containsMatchIn(t) -> put("lakukan", "goreng")
                    else -> put("lakukan", "bicara")
                }
            }

            val cleanLine = cleanText(line)
            val wordCount = cleanLine.split(Regex("\\s+")).filter { it.isNotBlank() }.size
            val timeVal = when {
                t.contains("malam") -> "malam"
                t.contains("pagi") -> "pagi"
                t.contains("sore") -> "sore"
                t.contains("hujan") -> "hujan"
                else -> null
            }

            scenesArr.put(JSONObject().apply {
                put("teks", cleanLine)
                put("durasi", max(2.5, wordCount / 2.5))
                put("latar", curPlace)
                if (timeVal != null) put("waktu", timeVal)
                put("kamera", JSONObject().apply {
                    put("shot", listOf("medium", "close", "medium", "lebar")[idx % 4])
                    put("fokus", actorId)
                    put("gerak", listOf("push_in", "", "pull_out", "")[idx % 4])
                    put("transisi", "halus")
                })
                put("aksi", JSONArray().put(action))
            })
        }

        val root = JSONObject().apply {
            put("judul", title.ifBlank { cleanText(rawLines.first()).take(40) })
            put("tokoh", JSONArray().apply { chars.forEach { put(it) } })
            put("adegan", scenesArr)
        }
        return root.toString(2)
    }

    private var randomCounter = 0

    fun randomStory(): Pair<String, String> {
        val victims = listOf("Pak RT", "Pak Tani", "Juragan", "Kakek", "Pak Hansip")
        val places = listOf("pos ronda", "warung", "teras", "sawah")
        val objects = listOf("mangga", "pisang goreng", "sandal", "ayam", "singkong", "kerupuk", "jambu", "uang receh", "payung", "radio")
        val antagonists = listOf("ibu julid" to "Julid", "anak pelit" to "Pelit", "anak jahil" to "Jahil", "ibu cerewet" to "Cerewet", "maling" to "Apes")

        val victim = victims.random()
        val place = places.random()
        val obj = objects.random()
        val (si, trait) = antagonists.random()

        val rawTitle = listOf(
            "$obj Hilang di $place",
            "Gara-Gara $obj",
            "$trait Kena Batunya",
            "Rahasia $obj $victim",
            "Geger $place",
            "$victim vs Si $trait"
        ).random().split(" ").joinToString(" ") { it.replaceFirstChar(Char::uppercase) }

        val line1 = listOf(
            "$victim duduk di $place sambil menjaga $obj.",
            "Malam itu $victim duduk santai di $place.",
            "Pagi-pagi $victim sudah nongkrong di $place."
        ).random()
        val line2 = listOf(
            "Tiba-tiba $si datang dan menunjuk $obj itu.",
            "Lalu muncul $si yang lihat $obj milik $victim."
        ).random()
        val line3 = when (trait) {
            "Julid", "Cerewet" -> "Si $si mulai gosip: pasti $obj itu hasil utang!"
            "Pelit" -> "Si anak pelit bilang, $obj miliknya tidak boleh diminta!"
            else -> "Si $si diam-diam membawa $obj lalu kabur."
        }
        val line4 = listOf("$victim kaget sampai hampir jatuh.", "$victim marah besar mendengar itu.").random()
        val line5 = listOf(
            "Satu kampung datang karena mengira ada kebakaran.",
            "Pak Hansip bunyikan kentongan keras-keras.",
            "Ayam tetangga ikut ribut sampai genteng bergetar."
        ).random()
        val line6 = listOf(
            "Ternyata $obj itu cuma tertukar.",
            "Ternyata $obj itu pemberian nenek.",
            "Ternyata $obj itu sudah basi."
        ).random()
        val line7 = listOf(
            "Akhirnya $si malu dan minta maaf.",
            "Akhirnya semua tertawa dan berbagi.",
            "Sejak itu $si tidak berani macam-macam lagi."
        ).random()

        return "$rawTitle #${++randomCounter}" to listOf(line1, line2, line3, line4, line5, line6, line7).joinToString("\n")
    }

    fun generateRandomIndex() = abs(Random.nextInt())
}

# Point Diskusi

## 27 Desember 2026
1. Permintaan: skill Gemini dari video referensi animasi (toon sawah 9:16), hasil semirip mungkin, pergantian kamera tidak kaku dan 100% jalan, ekspor video lewat HTML.
2. Hasil analisis referensi: 75 detik, dunia sawah 3D, karakter toon 2D garis tebal, subtitle per frasa, kamera meluncur + sesekali cut, suasana siang/sore/malam.
3. Cara kerja: Gemini hanya menulis naskah JSON, HTML yang menganimasikan dan mengekspor.
4. File dibuat: studio_toon_sawah.html (mesin animasi tanpa library luar) dan skill_gemini_toon_sawah.md (instruksi Gem).
5. Fitur: transisi halus/cepat/potong, 9 jenis shot, unggah suara (durasi adegan menyesuaikan), ekspor MP4/WebM.
6. Sudah diuji di Chromium desktop: render, muat naskah, ekspor. Belum diuji di HP.
7. Batasan: tokoh, latar, dan efek terbatas pada daftar di file skill; kemiripan mendekati, tidak persis sama.

## 28 Desember 2026
1. Video referensi hanya acuan, dan wajib ada setiap membuat animasi.
2. Audio disediakan sendiri oleh pengguna; ekspor video lewat HTML.
3. Skill diubah: Gemini meminta video referensi dan audio sebelum menulis JSON. HTML menolak ekspor tanpa audio.
4. Batasan: kalau referensi berlatar selain sawah, HTML perlu ditambah dulu.

5. Ditambahkan mode cerita harian: ketik "cerita hari ini", Gemini menulis narasi baru untuk direkam (tidak terkirim otomatis).

6. Alur final skill: 1) pilihan judul, 2) narasi, 3) unggah audio lalu JSON animasi, 4) ekspor lewat HTML.

7. Masukan: animasi kurang dewasa, tokoh seperti gambar anak, bayangan jelek, perpindahan kamera kurang bagus.
8. Perbaikan: tokoh berproporsi dewasa dengan arsiran, bayangan mengikuti siluet, transisi kamera menyambung. HTML lama diganti.
9. Judul acak diberikan di chat.

10. Permintaan: dibuat mirip video referensi dan 10 judul random untuk skill.
11. Tokoh digambar ulang mengikuti referensi (kepala besar, garis tebal, badan kecil), bayangan halus; transisi kamera baru dipertahankan. Skill kini memberi 10 judul random.

12. Permintaan cerita random (nelayan, penjual gorengan, dll). Ditambah latar laut dan kampung, tokoh nelayan dan penjual, serta contoh cerita "Jaring Kosong Pak Darman" dan "Gorengan Pak Slamet".

13. Permintaan: tangan dan kaki stik (badan tetap), bayangan kaki diperbaiki, 10+ karakter di 10 kategori.
14. Dikerjakan: 113 karakter, bayangan baru, galeri karakter di HTML, latar sekolah dan hutan.

15. Masukan: masih banyak bug; minta spinner kategori.
16. Diperbaiki: rambut menutupi mata, efek melompat, padi/tokoh muncul-hilang, latar berganti saat kamera meluncur, gambar tokoh terpotong, tokoh bertumpuk. Ditambah spinner 10 kategori, masing-masing satu cerita.
17. Masukan: masih banyak bug di latar dan rumah; ingin memilih sendiri tokoh, rumah, latar/tempat, dan waktu (10+ pilihan per kategori); subtitle terlalu datar, ingin bergaya poster.
18. Ditemukan penyebab utama bug latar: garis cakrawala terbalik (rumah/pohon melayang, pita biru). Sudah diperbaiki; rumah dan benda digambar ulang.
19. Ditambah: menu pilih tempat (11 per kategori, total 110, dengan gambar kecil), 14 rumah, 13 waktu/cuaca, 3 tokoh, 5 gaya subtitle, judul poster di awal video, tombol "Unduh poster" (PNG). Skill Gemini diperbarui.
20. Diuji di Chromium desktop: semua tempat, semua cerita, ekspor MP4. Belum diuji di HP.
21. Permintaan: hook awal pakai font Bebas Neue, subtitle pakai Open Sans; label "Part 2" opsional; tempat tiap kategori berbeda (mis. pos ronda) dengan karakter maling, julid, pelit; petani bisa pilih jenis tanaman.
22. Selesai: hook Bebas Neue, subtitle Open Sans (font tertanam di HTML), isian Hook dan Part, 30 karakter seru (maling/julid/pelit dll), pilihan 14 tanaman + umur tanaman, pos ronda berpapan nama, contoh cerita "Maling di Pos Ronda". Skill Gemini diperbarui. Diuji di Chromium desktop, belum di HP.
23. Masukan: ekspor video tidak berjalan.
24. Diperbaiki: pesan dan tombol simpan dipindah ke bawah tombol Ekspor (sebelumnya tersembunyi), gambar mengikuti jam suara, ada bilah progres, pratinjau video, tombol bagikan, dan pesan kalau gagal. Ekspor MP4 lolos uji di Chromium desktop; belum diuji di HP. Menunggu info perangkat/browser pengguna.
25. Permintaan: skill dan HTML bisa membuat judul dan narasi tanpa batas; objek spesifik (mis. "duduk di pos ronda" tokoh benar duduk di sana); sifat menentukan tokoh (julid = ibu-ibu, pelit = anak kecil).
26. Selesai: di HTML ada panel "Buat cerita sendiri" (judul bebas, narasi sepanjang apa pun) dan tombol judul & narasi acak; pose duduk/jongkok/tidur; objek pos ronda, bangku, kursi, tikar, batu, saung, kasur, meja warung; tokoh baru anak pelit, anak jahil, ibu cerewet. Skill diperbarui.
27. Batasan: pembuat di HTML mengenali kata kunci (bukan AI), maksimal 5 tokoh per cerita; acak berasal dari gabungan pola kalimat; Gemini tetap punya kuota sendiri. Diuji di Chromium desktop (gambar dan 40 cerita acak); ekspor tidak diuji ulang, HP belum diuji.
28. Permintaan: karakter ikan seperti gambar acuan (12 ikan laut, lalu 20 ikan air tawar). Balasan pertama keliru menyatakan sudah dibuat padahal belum.
29. Selesai: 32 karakter ikan (20 air tawar, 12 laut) di HTML, ada di galeri dan menu tokoh, bisa dipanggil lewat narasi; daftar id ditambahkan ke skill.
30. Masukan: ikan masih jelek. Digambar ulang lebih mendekati acuan (gradasi, kilap, sisik, jari sirip, bentuk badan per jenis, garis tipis). Menunggu penilaian pengguna.
31. Permintaan: setelah JSON, skill memberi rekomendasi judul, caption, hashtag; judul dan naskah tanpa batas berstruktur hook dll.; cerita ringan; kamera halus; tokoh tidak kaku.
32. Selesai: skill diperbarui (paket unggah, struktur naskah, gaya cerita, aturan kamera). HTML: transisi lebih panjang dan lembut, pudar halus saat ganti tempat/waktu, tokoh bernapas, lengan berpindah mulus, kepala mengangguk saat bicara.
33. Permintaan: logo, nama, username, deskripsi. Usulan: nama "Cerita Sawah Kita", username @ceritasawahkita (ketersediaan belum dicek), file logo_cerita_sawah_kita.png.
   Bio: "Cerita ringan dari desa 🌾 Lucu, hangat, bikin adem. Ikuti cerita barunya!"
34. Cerita harus acak, tidak hanya sawah. Nama diganti "Cerita Ada Aja" (@ceritaadaaja, belum dicek), logo logo_cerita_ada_aja.png, bio: "Cerita random yang ringan: lucu, hangat, kadang bikin kaget. Ada aja!" Skill diperbarui: tema acak.
35. Banner dibuat: banner_youtube.png (2560x1440) dan banner_tiktok.png (1500x500). Ukuran latar profil TikTok belum pasti, cek potongannya saat unggah.
36. Skill: naskah diberi arahan suara per baris (hook, senang, sedih, marah, dll.). HTML: ekspresi sedih (alis, mulut turun, air mata) untuk orang, hewan, ikan; semua tokoh diberi ekspresi reaksi.
37. Ekspresi suara untuk Google AI Studio: Gemini 3.8 TTS memakai tag <...> (mis. <gasp>, <sigh>, <laugh>), emosi panjang di kolom Style. Skill diubah; HTML membuang tag dari subtitle.

38. (28 Des) Permintaan: ekspor suara 1 menit jadi video 6 detik; tambah semua tanaman; vektor gardu, pos ronda, latar; perbaiki karakter air, ikan, dan bug lain.
39. Dikerjakan: cap waktu video/suara saat ekspor dihitung sendiri, ada cek bingkai hilang, pesan akhir menampilkan durasi suara dan video. Tambah 20 tanaman (total 55), gunung berlapis di latar luar, hiasan pos ronda dan gardu, riak air pada si_air, genangan kolam untuk ikan di darat. Skill diperbarui.
40. Belum pasti: bug 6 detik tidak muncul di Chromium desktop (60 dtk -> 60 dtk). Menunggu hasil uji di perangkat pengguna: merek HP, browser, dan isi pesan setelah ekspor.

41. (28 Des) Masukan: tanaman, ikan, air tidak terlihat atau buruk; animasi tokoh kaku.
42. Dikerjakan: tanaman pilihan tampil di semua tempat luar bertanah dan tidak menutupi tokoh, ikan dan si_air diperbesar, ikan di darat diberi kolam, semua tokoh bergoyang, memantul, melompat saat senang/kaget, condong saat berjalan. Menunggu penilaian pengguna.

43. (28 Des) Tiga tangkapan layar: ikan kecil cuma segitiga dan oval, curahan air berupa deretan oval, pohon berupa lingkaran tembus pandang.
44. Digambar ulang: ikan kecil (badan, ekor, sirip, insang, mata), curahan air biru dengan percikan dan riak, tajuk pohon dari helaian daun dan tidak tembus pandang. Diuji lewat gambar di Chromium desktop. Menunggu penilaian pengguna.

45. (28 Des) Masukan: skill dan animasi kurang mengikuti dialog; jangan semua tokoh satu frame; yang berjalan jangan di air.
46. Dikerjakan: latar mengikuti kata tempat di narasi, maksimal 3 tokoh yang terlibat per adegan, kata berjalan/pergi/datang/lari membuat tokoh berjalan, pejalan ditahan di darat (laut, sungai, pantai), ikan dan si_air ditaruh di air. Skill diperbarui (hadir, ke, latar per adegan). Sawah berair belum dihitung sebagai air. Deteksi kata kunci, bukan AI. Menunggu penilaian pengguna.

47. (28 Des) Tangkapan layar HP: teks "Pak Hansip duduk di pos ronda" tetapi tokoh duduk di bangku di tengah sawah berair.
48. Diperbaiki: tempat yang disebut di dialog mengalahkan latar di naskah (kecuali pengguna memilih tempat di menu), tokoh duduk di pos ronda, tempat bertahan sampai naskah pindah. Diuji di Chromium desktop dengan adegan tiruan.

49. (28 Des) Permintaan: objek seperti pos ronda bisa dipilih; perbaiki bug ekspor.
50. Dikerjakan: menu "Objek / tempat duduk" (termasuk pos ronda bambu, tembok, seng biru, gardu). Ekspor: mencoba lebih banyak setelan encoder, mengulang dengan encoder perangkat lunak bila gagal, cara cadangan dijeda saat layar ditinggal, pesan akhir menyebut durasi dan cara yang dipakai.
51. Belum pasti: bug ekspor di HP pengguna belum bisa ditiru (desktop 60 dtk -> 60 dtk). Menunggu tangkapan layar pesan setelah ekspor dari Chrome.

52. (28 Des) Tiga tangkapan layar: tokoh berdiri/duduk di genangan sawah, seharusnya di jalan depan sawah; tanaman diminta tidak kotak-kotak.
53. Diperbaiki: latar sawah punya jalan tanah, tokoh selalu di jalan (hewan air tetap di air); padi, cabai, tomat, terong digambar ulang dan posisi tanam dibuat tidak sejajar. Diuji di Chromium desktop.

54. (28 Des) Dua tangkapan layar: ikan berenang di atas jalan (harus di air); gambar kedua sudah benar; minta latar belakang diperbanyak.
55. Diperbaiki: ikan hanya berenang di air. Ditambah 15 latar (sawah, jalan tani, desa, pesisir); daftar masuk skill.

56. (28 Des) Permintaan: lanjutkan, tambah pilihan rasio dan watermark sosial media (Ada Aja Cerita).
57. Selesai: menu rasio 9:16, 4:5, 1:1, 16:9 (ekspor video dan poster mengikuti); watermark berisi nama akun, username opsional, logo opsional, 4 posisi, bisa dimatikan, pengaturan diingat browser. Skill diperbarui. Diuji di Chromium desktop (gambar 4 rasio, ekspor MP4 16:9). Belum diuji di HP.

58. (28 Des) Kirim 9 foto referensi: gazebo, gerobak, warung jajanan, gerobak bakso, gerobak kayu, pikap, mobil sport putih dan biru, motor merah dan biru; minta ditambahkan.
59. Selesai: 10 objek digambar ulang (tanpa logo/merek), bisa dipilih di menu "Benda kiri/kanan" dan "Objek / tempat duduk", atau dipanggil lewat narasi/JSON. Skill diperbarui. Diuji di Chromium desktop, belum di HP; ekspor tidak diuji ulang.

60. (28 Des) Permintaan: kendaraan/gerobak dipakai dalam animasi (bukan pajangan); souvenir (tas, HP, dll.); toko utama; JSON bisa mengubah semua termasuk barang yang dipegang; animasi seperti cerita di-dubbing dengan hitungan detik; logo YouTube, Instagram, TikTok di watermark; username @adaaja.cerita.
61. Selesai: naik motor/mobil, dorong dan jualan gerobak; 21 barang dipegang; latar toko utama; mulut mengikuti suara; penunjuk waktu detik; "mulai" per adegan di JSON; JSON bisa mengatur rasio, subtitle, watermark; watermark @adaaja.cerita dengan label YouTube/Instagram/TikTok. Logo resmi platform tidak digambar, bisa diunggah sebagai ikon. Skill diperbarui. Diuji di Chromium desktop (ekspor MP4 8 dtk sebelum penyesuaian ukuran kendaraan). Belum diuji di HP.

62. (28 Des) Foto saung kayu dikirim sebagai referensi pos ronda.
63. Selesai: gambar pos ronda diganti mengikuti foto (atap genteng limas, tiang dan sandaran kayu, lantai papan), ditambah papan nama, kentongan, lampu. Varian bambu/tembok/seng biru/gardu tetap. Diuji di Chromium desktop, belum di HP.

64. (28 Des) Permintaan: souvenir/barang yang dibawa dan bisa diambil: selimut, buku, pensil, penghapus, penggaris, mainan, boneka, radio, televisi, kipas angin, setrika, sepatu, keranjang, karung, cangkul, sabit, parang, batu bata, genteng, pot bunga, ban bekas, botol plastik, kaleng bekas, kardus, kayu bakar, tempurung kelapa.
65. Selesai: semua barang ditambahkan (buku, boneka, radio sudah ada), gerakan mengambil dari tanah, menu "Barang dipegang (tokoh 1)", dikenali dari narasi dan JSON. Skill diperbarui. Diuji di Chromium desktop, belum di HP.

66. (28 Des) Permintaan: 100+ latar belakang agar minim bug.
67. Selesai: 120 latar "aman" baru (15 tema x 8 pemandangan jauh), total 246. Tanah datar, benda hanya di belakang/pinggir. Ke-246 latar digambar otomatis di Chromium desktop tanpa error; 120 yang baru diperiksa lewat gambar. Variasi dalam satu tema hanya di pemandangan jauh. Skill diperbarui. Belum diuji di HP.

68. (28 Des) Permintaan: logo TikTok/Instagram/YouTube dipasang otomatis; upgrade: latar per adegan, hewan realistis, editor visual, timeline, keyframe, undo/redo, project tersimpan.
69. Selesai: logo dari gambar kiriman ditanam; editor per adegan (latar foto/video maks 8 dtk, zoom, geser, blur, terang, salin, hapus; stiker PNG: geser, ukuran, putar, balik, depan/belakang, gandakan, hapus, waktu muncul, 6 gerakan); undo/redo; editan tersimpan di browser.
70. Belum: galeri foto hewan/objek realistis, keyframe, timeline visual, latar favorit, edit karakter lewat seret.

71. (28 Des) Permintaan: editor subtitle, gerak natural, ekspresi, kamera, interaksi, gerak hewan, suara suasana, gaya gerak, konsistensi, tampilan baru.
72. Dikerjakan: panel subtitle, gaya/kecepatan/intensitas gerak, ekspresi per tokoh per adegan, kamera per adegan, condong dan angguk ke pembicara, suasana sintetis, tampilan baru.
73. Belum: gerak hewan khusus, langkah jalan baru, menunjuk/menyerahkan barang baru, galeri foto realistis, galeri latar, favorit, keyframe, timeline visual, seret karakter.

74. (28 Des) Foto gerobak, warung, mobil, motor (termasuk matic) untuk dipakai; skill tidak perlu video referensi; minta pilihan dropdown per kategori untuk menambah objek.
75. Selesai: motor matic, gerobak ketoprak/es/gorengan; menu "Tambah objek ke adegan" per kategori; syarat video referensi dihapus dari skill.

## Untuk melanjutkan di akun lain
Unggah point.md, studio_toon_sawah.html, dan skill_gemini_toon_sawah.md ke chat baru.

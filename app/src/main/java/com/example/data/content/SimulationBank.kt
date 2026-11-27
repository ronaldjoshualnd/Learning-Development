package com.example.data.content

import com.example.data.model.BranchingOption
import com.example.data.model.CareerLevel
import com.example.data.model.KitchenCaseScenario

object SimulationBank {

    val scenarios: List<KitchenCaseScenario> = listOf(
        // ================= LEVEL 1: COOK HELPER =================
        KitchenCaseScenario(
            id = "sim_l1_talenan",
            level = CareerLevel.COOK_HELPER,
            title = "Talenan & Persiapan Salad Mendadak",
            station = "Cold Prep Station",
            visualSceneTag = "Meja Prep • Talenan Kuning Bekas Ayam + Pesanan Salad Segar",
            situation = "Saat shift makan siang ramai, kamu baru saja selesai memotong fillet ayam mentah di atas talenan kuning. Tiba-tiba Cook meminta tolong untuk segera memotong timun dan tomat segar untuk salad karena pesanan tamu sudah menunggu 10 menit.",
            problemToIdentify = "Potensi kontaminasi silang biologis (Salmonella / Campylobacter) dari permukaan talenan kuning dan pisau bekas ayam mentah ke sayuran salad yang disajikan mentah tanpa dimasak.",
            options = listOf(
                BranchingOption(
                    id = "opt_a",
                    actionLabel = "Bilas cepat talenan kuning dengan air keran lalu potong timun di atasnya",
                    actionCategory = "Berisiko Tinggi",
                    isBestChoice = false,
                    scoreImpact = 15,
                    consequence = "Bakteri Salmonella dari cairan ayam mentah tetap menempel di goresan talenan kuning dan berpindah ke timun salad.",
                    feedbackTitle = "Berbahaya! Air biasa tidak membunuh patogen.",
                    whyRightOrWrong = "Membilas dengan air keran tanpa sabun, sanitizer, dan penggantian alat tetap meninggalkan bakteri pada makanan siap saji yang tidak akan dimasak lagi.",
                    bestPractice = "Ganti talenan ke warna HIJAU khusus sayur, gunakan pisau bersih tersanitasi, dan cuci tangan 6 langkah serta ganti sarung tangan setelah memegang ayam mentah."
                ),
                BranchingOption(
                    id = "opt_b",
                    actionLabel = "Cuci tangan, ganti sarung tangan, lalu ambil talenan HIJAU & pisau bersih khusus sayur",
                    actionCategory = "Tindakan Tepat",
                    isBestChoice = true,
                    scoreImpact = 100,
                    consequence = "Salad tersaji aman bebas patogen ayam mentah, tidak ada kontaminasi silang, dan kualitas layanan tetap terjaga.",
                    feedbackTitle = "Keputusan Tepat! Zero Cross-Contamination.",
                    whyRightOrWrong = "Memisahkan kode warna talenan (kuning untuk unggas, hijau untuk sayur), mencuci tangan, dan mengganti sarung tangan memutus rantai perpindahan mikroba secara total.",
                    bestPractice = "Selalu sediakan cadangan talenan hijau dan pisau bersih sebelum jam sibuk, serta bawa talenan kuning kotor langsung ke area dishwashing."
                ),
                BranchingOption(
                    id = "opt_c",
                    actionLabel = "Balik talenan kuning ke sisi belakang yang terlihat kering dan potong tomat di sana",
                    actionCategory = "Salah Prosedur",
                    isBestChoice = false,
                    scoreImpact = 25,
                    consequence = "Cairan ayam mentah sudah membasahi meja kerja sehingga sisi bawah talenan juga ikut terkontaminasi.",
                    feedbackTitle = "Keliru! Sisi belakang talenan tetap berisiko.",
                    whyRightOrWrong = "Meja tempat talenan diletakkan sudah tersentuh cairan ayam dan sisi talenan tidak pernah benar-benar terisolasi saat dicuci atau digeser.",
                    bestPractice = "Jangan pernah membalik talenan bekas daging mentah untuk bahan siap saji. Gunakan talenan kode warna sesuai peruntukannya."
                )
            ),
            foodSafetyPrinciple = "Pencegahan Kontaminasi Silang (Cross-Contamination) & Kode Warna Peralatan BPOM",
            competencyMapping = "SKKNI Cook Helper: Menjaga Higiene Peralatan & Memisahkan Bahan Mentah dan Siap Saji"
        ),
        KitchenCaseScenario(
            id = "sim_l1_receiving",
            level = CareerLevel.COOK_HELPER,
            title = "Penerimaan Ayam Segar Mencurigakan",
            station = "Receiving Area",
            visualSceneTag = "Area Receiving • Box Ayam Datang Suhu 11°C & Kemasan Bocor",
            situation = "Supplier mengantar 20 kg ayam fillet pukul 08.00 pagi. Saat kamu cek dengan termometer probe bersih, suhu inti ayam menunjukkan 11°C, kantong plastik bagian bawah bocor berlendir, dan tercium bau agak asam.",
            problemToIdentify = "Bahan baku sudah berada di Danger Zone (>4°C) dan menunjukkan tanda pembusukan fisik/sensori serta kemasan rusak.",
            options = listOf(
                BranchingOption(
                    id = "opt_a",
                    actionLabel = "Terima saja lalu langsung masukkan ke freezer supaya cepat beku dan bau hilang",
                    actionCategory = "Berisiko Tinggi",
                    isBestChoice = false,
                    scoreImpact = 10,
                    consequence = "Freezer tidak membunuh bakteri yang sudah berkembang biak atau menghilangkan racun/pembusukan yang terlanjur terjadi.",
                    feedbackTitle = "Salah Besar! Freezer bukan alat sterilisasi.",
                    whyRightOrWrong = "Membekukan bahan yang sudah rusak hanya membekukan bakteri di dalamnya; saat dicairkan kembali, makanan tetap berisiko menyebabkan keracunan dan berbau busuk.",
                    bestPractice = "Tolak bahan baku saat receiving jika suhu >4°C untuk daging segar atau menunjukkan tanda pembusukan."
                ),
                BranchingOption(
                    id = "opt_b",
                    actionLabel = "Tolak pengiriman, dokumentasikan foto/suhu di Log Receiving, dan laporkan ke Leader Cook",
                    actionCategory = "Tindakan Tepat",
                    isBestChoice = true,
                    scoreImpact = 100,
                    consequence = "Bahan berisiko tidak pernah masuk ke dapur; supplier wajib mengganti dengan pengiriman bersuhu ≤4°C.",
                    feedbackTitle = "Sempurna! Gatekeeper Dapur Berfungsi.",
                    whyRightOrWrong = "Cook Helper di area receiving adalah garda depan keamanan pangan. Menolak bahan tidak layak dan mencatat bukti melindungi seluruh produksi hari itu.",
                    bestPractice = "Periksa suhu (≤4°C dingin / ≤-18°C beku), kondisi kemasan, bau, dan tanggal kedaluwarsa sebelum menandatangani surat jalan."
                ),
                BranchingOption(
                    id = "opt_c",
                    actionLabel = "Cuci ayam dengan air dingin berulang lalu simpan di chiller paling atas biar cepat dingin",
                    actionCategory = "Berisiko Tinggi",
                    isBestChoice = false,
                    scoreImpact = 15,
                    consequence = "Mencuci ayam mentah menyebarkan percikan bakteri ke wastafel, dan menaruh di rak atas chiller meneteskan kontaminasi ke makanan lain.",
                    feedbackTitle = "Dua Kesalahan Sekaligus!",
                    whyRightOrWrong = "Ayam tidak layak harus ditolak, bukan dicuci. Selain itu, ayam mentah tidak boleh ditempatkan di rak atas chiller karena risiko tetesan.",
                    bestPractice = "Jangan menerima bahan rusak dan selalu tempatkan unggas mentah di rak paling bawah chiller."
                )
            ),
            foodSafetyPrinciple = "Pengendalian Keamanan Bahan Baku (Receiving Control) & Pencegahan Danger Zone",
            competencyMapping = "SKKNI Cook Helper: Melaksanakan Penerimaan Bahan Makanan Sesuai Standar Mutu & Keamanan"
        ),
        KitchenCaseScenario(
            id = "sim_l1_storage_label",
            level = CareerLevel.COOK_HELPER,
            title = "Wadah Saus Tanpa Label & Posisi Chiller",
            station = "Walk-in Chiller",
            visualSceneTag = "Chiller 3°C • Saus Mayo Tanpa Label & Daging Mentah di Atas Kue",
            situation = "Saat merapikan walk-in chiller di pagi hari, kamu melihat 2 kotak mayones racikan tanpa label tanggal, dan satu nampan daging sapi mentah tanpa tutup berada di rak tepat di atas loyang puding siap saji.",
            problemToIdentify = "Pelanggaran prinsip FIFO/FEFO & traceability (wadah tanpa label) serta potensi kontaminasi silang tetesan daging mentah ke makanan siap saji.",
            options = listOf(
                BranchingOption(
                    id = "opt_a",
                    actionLabel = "Tutup daging dengan plastik wrap lalu biarkan di rak atas karena posisinya sudah muat",
                    actionCategory = "Kurang Tepat",
                    isBestChoice = false,
                    scoreImpact = 30,
                    consequence = "Jika sewaktu-waktu plastik bocor atau staf mengambil nampan, cairan mentah tetap berisiko jatuh ke puding di bawahnya.",
                    feedbackTitle = "Belum Aman! Posisi vertikal salah.",
                    whyRightOrWrong = "Aturan zonasi chiller menempatkan makanan siap saji (RTE) di rak atas dan bahan mentah di rak bawah berdasarkan urutan suhu masak minimalnya.",
                    bestPractice = "Pindahkan puding/RTE ke rak atas, taruh daging mentah tertutup di rak bawah (di atas unggas mentah), dan cek kelayakan saus tanpa label."
                ),
                BranchingOption(
                    id = "opt_b",
                    actionLabel = "Pindahkan daging mentah tertutup ke rak bawah, periksa apakah ada tetesan ke puding, dan lapor/pisahkan saus tanpa label untuk verifikasi Leader",
                    actionCategory = "Tindakan Tepat",
                    isBestChoice = true,
                    scoreImpact = 100,
                    consequence = "Risiko kontaminasi tetesan dihentikan, produk tanpa kejelasan umur simpan ditahan untuk evaluasi aman (Hold/Discard), dan chiller tertata rapi.",
                    feedbackTitle = "Tepat Sekali! Proaktif & Sesuai SOP.",
                    whyRightOrWrong = "Bahan tanpa label tidak bisa dipastikan masa pakainya (melanggar FIFO/FEFO). Puding yang berisiko tertetes harus diperiksa atau dibuang jika terbukti terkontaminasi.",
                    bestPractice = "Terapkan 'If in doubt, throw it out' pada produk siap saji tanpa label yang tak terlacak usianya, dan pastikan setiap wadah berlabel lengkap."
                ),
                BranchingOption(
                    id = "opt_c",
                    actionLabel = "Langsung tempeli saus tanpa label dengan tanggal hari ini agar terlihat rapi saat dicek atasan",
                    actionCategory = "Pelanggaran Integritas",
                    isBestChoice = false,
                    scoreImpact = 10,
                    consequence = "Saus basi bisa tetap terpakai karena tanggalnya dipalsukan menjadi hari ini.",
                    feedbackTitle = "Bahaya! Jangan pernah memalsukan label tanggal.",
                    whyRightOrWrong = "Memberi tanggal hari ini pada bahan sisa lama menyesatkan seluruh kru dapur dan berisiko menyajikan saus rusak ke tamu.",
                    bestPractice = "Jujur laporkan temuan ke Leader Cook; bahan yang tidak diketahui kapan dibuatnya tidak boleh disajikan."
                )
            ),
            foodSafetyPrinciple = "Zonasi Penyimpanan Dingin, Pelabelan Traceability & Prinsip FIFO/FEFO BPOM",
            competencyMapping = "SKKNI Cook Helper: Menata dan Memelihara Bahan Makanan di Area Penyimpanan Dingin"
        ),

        // ================= LEVEL 2: COOK =================
        KitchenCaseScenario(
            id = "sim_l2_cooking_ccp",
            level = CareerLevel.COOK,
            title = "Peak Hour: Ayam Bakar Terlihat Matang tapi Suhu 62°C",
            station = "Hot Line / Grill",
            visualSceneTag = "Grill Station • Antrean 8 Bon Pesanan • Termometer Probe 62°C",
            situation = "Jam makan malam sangat padat, server terus menanyakan pesanan paha ayam bakar yang sudah 18 menit menunggu. Bagian luar ayam sudah cokelat keemasan dengan garis panggangan cantik, tetapi saat kamu tusuk bagian terdalam dengan termometer probe digital, suhunya baru 62°C.",
            problemToIdentify = "Batas Kritis CCP Pemasakan Unggas (≥74°C) belum tercapai; bagian dalam masih berada di rentang berbahaya untuk patogen Salmonella.",
            options = listOf(
                BranchingOption(
                    id = "opt_a",
                    actionLabel = "Sajikan segera karena bagian luar sudah matang dan tamu sudah menunggu lama",
                    actionCategory = "Pelanggaran CCP Kritis",
                    isBestChoice = false,
                    scoreImpact = 0,
                    consequence = "Tamu berisiko menyantap ayam setengah matang di dekat tulang yang mengandung Salmonella aktif.",
                    feedbackTitle = "Bahaya Fatal! Melanggar Batas Kritis CCP.",
                    whyRightOrWrong = "Warna kecokelatan luar tidak pernah menjamin keamanan bagian dalam. Batas kritis HACCP bersifat mutlak dan tidak boleh dikompromikan demi kecepatan.",
                    bestPractice = "Lanjutkan pemasakan (atau pindahkan ke oven suhu terkontrol agar luar tidak gosong) sampai suhu inti mencapai ≥74°C selama ≥15 detik."
                ),
                BranchingOption(
                    id = "opt_b",
                    actionLabel = "Lanjutkan pemasakan di oven finishing hingga suhu inti ≥74°C dan infokan estimasi 4 menit ke expediter/server",
                    actionCategory = "Corrective Action Tepat",
                    isBestChoice = true,
                    scoreImpact = 100,
                    consequence = "Ayam matang merata tanpa gosong di luar, patogen mati sempurna, dan server dapat berkomunikasi baik dengan tamu.",
                    feedbackTitle = "Keputusan Cook Profesional!",
                    whyRightOrWrong = "Mengambil corrective action dengan melanjutkan proses masak ke oven finishing memenuhi batas kritis CCP ≥74°C sekaligus menjaga kualitas tampilan daging.",
                    bestPractice = "Selalu sanitasi probe sebelum menusuk ulang, catat suhu akhir yang memenuhi syarat, dan pertimbangkan ukuran potongan seragam saat prep agar waktu masak konsisten."
                ),
                BranchingOption(
                    id = "opt_c",
                    actionLabel = "Potong kecil ayam lalu siram kuah panas mendidih di atas piring saja",
                    actionCategory = "Tindakan Tidak Efektif",
                    isBestChoice = false,
                    scoreImpact = 25,
                    consequence = "Kuah panas di permukaan tidak menaikkan suhu inti daging secara merata hingga ≥74°C selama 15 detik.",
                    feedbackTitle = "Tidak Memenuhi Batas Kritis CCP.",
                    whyRightOrWrong = "Panas sesaat dari saus tidak cukup menghancurkan patogen di dalam serat daging ayam.",
                    bestPractice = "Proses termal harus berlanjut pada sumber panas (grill/oven/pan) sampai pembacaan probe inti ≥74°C."
                )
            ),
            foodSafetyPrinciple = "Prinsip HACCP 3, 4 & 5: Batas Kritis, Monitoring, dan Corrective Action pada CCP Cooking",
            competencyMapping = "SKKNI Cook: Mengendalikan Proses Pemasakan dan Memastikan Keamanan Produk Jadi"
        ),
        KitchenCaseScenario(
            id = "sim_l2_cooling_thawing",
            level = CareerLevel.COOK,
            title = "Kesalahan Cooling Kaldu & Thawing di Suhu Ruang",
            station = "Sauce & Stock Section",
            visualSceneTag = "Panci Kaldu 15L Panas 70°C & Blok Daging Beku di Meja Prep",
            situation = "Menjelang akhir shift sore, rekanmu meninggalkan sepanci besar kaldu ayam (15 liter) masih bersuhu 70°C di atas meja agar dingin sendiri semalaman sebelum masuk kulkas besok pagi. Di meja sebelahnya ada daging beku yang dibiarkan mencair di suhu ruang sejak 3 jam lalu.",
            problemToIdentify = "Dua kegagalan pengendalian waktu & suhu FAT TOM: kaldu volume besar terlalu lama melewati Danger Zone (5°C–60°C) dan thawing di suhu ruang menumbuhkan bakteri di lapisan luar daging.",
            options = listOf(
                BranchingOption(
                    id = "opt_a",
                    actionLabel = "Tutup panci kaldu rapat lalu langsung dorong panci 15L panas itu ke dalam chiller utama",
                    actionCategory = "Salah Prosedur",
                    isBestChoice = false,
                    scoreImpact = 20,
                    consequence = "Panci besar panas menaikkan suhu seluruh chiller sehingga bahan lain ikut hangat, sementara inti kaldu tetap di Danger Zone berjam-jam.",
                    feedbackTitle = "Keliru! Merusak suhu seluruh isi chiller.",
                    whyRightOrWrong = "Volume besar menahan panas sangat lama di bagian tengah dan uap panas yang terperangkap justru memicu pertumbuhan bakteri pembentuk spora.",
                    bestPractice = "Bagi kaldu ke wadah stainless dangkal (kedalaman ≤5–7 cm), dinginkan cepat dengan ice bath (bak air es) sambil diaduk hingga turun ≤21°C dalam ≤2 jam, lalu ≤4°C dalam ≤4 jam."
                ),
                BranchingOption(
                    id = "opt_b",
                    actionLabel = "Bagi kaldu ke wadah dangkal + ice bath untuk 2-stage cooling; evaluasi lama paparan daging thawed (buang jika >2-4 jam di zona bahaya)",
                    actionCategory = "Tindakan Tepat",
                    isBestChoice = true,
                    scoreImpact = 100,
                    consequence = "Kaldu dingin cepat melewati Danger Zone tanpa membebani chiller, dan daging yang berisiko terpapar terlalu lama tidak lolos ke produksi esok hari.",
                    feedbackTitle = "Sangat Baik! Menguasai Two-Stage Cooling & Thawing.",
                    whyRightOrWrong = "Memperluas permukaan dengan wadah dangkal dan ice bath mempercepat pelepasan panas sesuai aturan cooling 2 tahap (60°C→21°C maks 2 jam, 21°C→4°C maks 4 jam).",
                    bestPractice = "Untuk esok hari, selalu rencanakan thawing di chiller 0–4°C dalam wadah penampung tetesan di rak bawah."
                ),
                BranchingOption(
                    id = "opt_c",
                    actionLabel = "Biarkan kaldu di meja dengan kipas angin dan siram daging beku dengan air panas agar cepat cair",
                    actionCategory = "Berisiko Tinggi",
                    isBestChoice = false,
                    scoreImpact = 15,
                    consequence = "Kipas angin meniupkan debu/bakteri ke kaldu terbuka dan air panas membuat permukaan luar daging matang sebagian sementara dalamnya masih beku.",
                    feedbackTitle = "Berbahaya! Mengundang kontaminasi & pertumbuhan mikroba.",
                    whyRightOrWrong = "Air panas pada daging beku menahan bagian luar di suhu Danger Zone sangat cepat. Thawing air mengalir hanya boleh menggunakan air dingin (≤21°C).",
                    bestPractice = "Gunakan metode cooling dan thawing resmi yang terukur suhu dan waktunya."
                )
            ),
            foodSafetyPrinciple = "Aplikasi FAT TOM (Time & Temperature) — Two-Stage Cooling & Safe Thawing",
            competencyMapping = "SKKNI Cook: Mengelola Pendinginan, Pencairan, dan Penyimpanan Produk Setengah Jadi"
        ),
        KitchenCaseScenario(
            id = "sim_l2_allergen_peak",
            level = CareerLevel.COOK,
            title = "Order Bebas Alergen Kacang & Udang Saat Peak Hour",
            station = "Wok / Saute Station",
            visualSceneTag = "Wok Station • Pesanan Khusus 'SEVERE PEANUT & SHRIMP ALLERGY'",
            situation = "Kamu baru saja menumis pad thai dengan kacang tanah dan udang di wajan wok. Order berikutnya bertuliskan catatan merah: 'TAMU ALERGI BERAT KACANG & SEAFOOD — PESAN KWETIAU AYAM'. Meja wok sedang penuh.",
            problemToIdentify = "Risiko kontak silang alergen (protein kacang dan udang yang tidak hilang hanya dengan diseka atau dibilas sekilas) yang dapat memicu anafilaksis fatal pada tamu.",
            options = listOf(
                BranchingOption(
                    id = "opt_a",
                    actionLabel = "Bilas wajan dengan air panas dan lap pakai handuk kerja agar cepat lanjut memasak",
                    actionCategory = "Berisiko Fatal",
                    isBestChoice = false,
                    scoreImpact = 0,
                    consequence = "Sisa protein kacang dan udang tertinggal di pori wajan dan lap kain, memicu reaksi alergi berat pada pelanggan.",
                    feedbackTitle = "Sangat Berbahaya! Alergen tidak mati oleh panas.",
                    whyRightOrWrong = "Berbeda dengan bakteri, protein alergen TIDAK hancur oleh suhu memasak tinggi. Pembersihan tidak sempurna tetap menyebabkan paparan silang.",
                    bestPractice = "Gunakan wajan, spatula, talenan, minyak baru, dan sarung tangan yang benar-benar bersih/dicuci-sanitasi penuh atau set alat khusus bebas alergen."
                ),
                BranchingOption(
                    id = "opt_b",
                    actionLabel = "Cuci tangan, ganti sarung tangan, ambil wajan & spatula bersih yang telah disanitasi (atau alat khusus alergen), serta pastikan bahan dari wadah bersih terpisah",
                    actionCategory = "Tindakan Tepat",
                    isBestChoice = true,
                    scoreImpact = 100,
                    consequence = "Hidangan bebas dari jejak protein kacang maupun udang, tamu terlindungi dari reaksi alergi, dan restoran memenuhi kepatuhan alergen BPOM.",
                    feedbackTitle = "Tepat! Keselamatan Tamu Nomor Satu.",
                    whyRightOrWrong = "Menghilangkan sisa protein alergen memerlukan pencucian penuh dengan detergen + bilas + sanitasi atau peralatan khusus serta pengambilan bahan dari wadah yang belum tersentuh sendok tercemar.",
                    bestPractice = "Beri tanda visual khusus (misalnya bendera/tusuk pengenal atau piring terpisah) saat menyajikan ke meja pass dan konfirmasi ulang ke server."
                ),
                BranchingOption(
                    id = "opt_c",
                    actionLabel = "Masak dengan wajan sama tapi buang kacang yang terlihat dengan sendok setelah matang",
                    actionCategory = "Berisiko Fatal",
                    isBestChoice = false,
                    scoreImpact = 0,
                    consequence = "Minyak dan kuah sudah menyerap alergen kacang sehingga reaksi anafilaksis tetap terjadi.",
                    feedbackTitle = "Tidak Pernah Boleh 'Dipilah'!",
                    whyRightOrWrong = "Membuang potongan kacang tidak menghilangkan jejak minyak dan protein alergen yang sudah larut dalam makanan.",
                    bestPractice = "Pesanan alergi harus selalu disiapkan dari awal dengan alat, permukaan, dan bahan yang terisolasi bersih."
                )
            ),
            foodSafetyPrinciple = "Manajemen Alergen Pangan & Pencegahan Kontak Silang Alergen BPOM",
            competencyMapping = "SKKNI Cook: Mengolah Hidangan Khusus dengan Pengendalian Alergen dan Mutu"
        ),

        // ================= LEVEL 3: LEADER COOK =================
        KitchenCaseScenario(
            id = "sim_l3_ccp_log_gap",
            level = CareerLevel.LEADER_COOK,
            title = "Log Suhu Kosong & Chiller Naik ke 9°C",
            station = "Hot & Cold Kitchen Supervision",
            visualSceneTag = "Inspeksi Shift • Display Chiller 9°C • Log Kosong Sejak Jam 07.00",
            situation = "Pukul 13.00 saat kamu melakukan pemeriksaan tengah shift, kamu menemukan kolom log suhu pukul 10.00 dan 12.00 kosong. Ketika kamu cek sendiri chiller salad & saus susu, termometer digital menunjukkan 9°C dan segel karet pintu chiller ternyata mengganjal wadah.",
            problemToIdentify = "Kegagalan monitoring CCP/OPRP oleh staf, ketidaklengkapan dokumentasi HACCP, dan paparan makanan berisiko tinggi (dairy/salad) di Danger Zone (>4°C) tanpa kepastian sejak jam berapa suhu naik.",
            options = listOf(
                BranchingOption(
                    id = "opt_a",
                    actionLabel = "Isi kolom log jam 10.00 dan 12.00 dengan angka 3°C agar laporan rapi untuk audit, lalu rapatkan pintu chiller",
                    actionCategory = "Pelanggaran Berat Integritas",
                    isBestChoice = false,
                    scoreImpact = 0,
                    consequence = "Makanan yang mungkin sudah rusak >4 jam tetap disajikan ke tamu dan tim belajar bahwa memalsukan data itu boleh.",
                    feedbackTitle = "Dilarang Keras! Pemalsuan Dokumen HACCP.",
                    whyRightOrWrong = "Memalsukan catatan suhu menghancurkan seluruh fungsi sistem keamanan pangan dan melanggar etika audit BPOM maupun standar manajemen mutu.",
                    bestPractice = "Catat temuan suhu aktual (9°C), lakukan Hold pada produk berisiko tinggi di dalamnya, nilai risiko/waktu paparan, dan perbaiki akar masalah pintu chiller."
                ),
                BranchingOption(
                    id = "opt_b",
                    actionLabel = "Tahan (Hold) produk berisiko tinggi di chiller, cek suhu inti produk & histori, buang jika >4°C melampaui batas waktu aman, catat Corrective Action jujur, perbaiki pintu, dan coaching tim",
                    actionCategory = "Kepemimpinan Tepat",
                    isBestChoice = true,
                    scoreImpact = 100,
                    consequence = "Produk tidak aman berhasil dicegah keluar ke pelanggan, suhu chiller kembali ke ≤4°C, dokumen akurat, dan tim memahami pentingnya monitoring rutin.",
                    feedbackTitle = "Kepemimpinan Food Safety yang Tangguh!",
                    whyRightOrWrong = "Leader Cook mengendalikan bahaya langsung (Hold & penilaian risiko), memulihkan peralatan, mendokumentasikan deviasi dengan jujur, dan membina staf agar monitoring disiplin.",
                    bestPractice = "Tetapkan alarm pengingat jam pengecekan suhu (misal tiap 2–4 jam) dan review posisi penataan wadah agar tidak mengganjal pintu."
                ),
                BranchingOption(
                    id = "opt_c",
                    actionLabel = "Marahi Cook di depan seluruh staf lalu langsung buang semua isi chiller tanpa memeriksa produk yang masih ≤4°C",
                    actionCategory = "Kurang Terukur",
                    isBestChoice = false,
                    scoreImpact = 45,
                    consequence = "Menurunkan moral tim serta menimbulkan pemborosan biaya (food waste) pada bahan kering/aman yang suhunya masih terjaga atau bahan non-PHF.",
                    feedbackTitle = "Perlu Pendekatan Lebih Terukur.",
                    whyRightOrWrong = "Keputusan korektif harus berbasis data suhu inti masing-masing item dan lama paparan, sementara coaching staf dilakukan secara profesional.",
                    bestPractice = "Cek suhu inti tiap kategori produk (jika ada produk masih ≤4°C dapat dipindahkan ke chiller sehat; produk PHF >5°C tanpa kepastian durasi aman wajib dibuang)."
                )
            ),
            foodSafetyPrinciple = "Prinsip HACCP 5, 6 & 7: Corrective Action Leadership, Verifikasi, dan Integritas Dokumentasi",
            competencyMapping = "SKKNI Leader Cook: Mengawasi Pelaksanaan Keamanan Pangan dan Menindaklanjuti Penyimpangan CCP"
        ),
        KitchenCaseScenario(
            id = "sim_l3_customer_illness",
            level = CareerLevel.LEADER_COOK,
            title = "Laporan Keluhan Pelanggan Dugaan Keracunan Pangan",
            station = "Pass & Management Office",
            visualSceneTag = "Laporan Tamu • Mual Setelah Menu Ayam Saus Krim Kemarin Malam",
            situation = "Manajer restoran menyampaikan bahwa ada seorang tamu yang menelepon melaporkan mengalami mual dan muntah 6 jam setelah menyantap menu Ayam Saus Krim kemarin malam. Kamu diminta memimpin investigasi awal di dapur.",
            problemToIdentify = "Potensi insiden keamanan pangan (foodborne illness) yang membutuhkan pelacakan batch (traceability), pengamanan sampel/stok terkait, analisis akar masalah, dan respon profesional.",
            options = listOf(
                BranchingOption(
                    id = "opt_a",
                    actionLabel = "Langsung buang semua sisa saus krim dan hapus catatan batch kemarin agar tidak jadi temuan",
                    actionCategory = "Pelanggaran Serius",
                    isBestChoice = false,
                    scoreImpact = 0,
                    consequence = "Menghilangkan jejak investigasi dan jika masalah berasal dari batch supplier ayam/krim tertentu, tamu lain bisa terus menjadi korban.",
                    feedbackTitle = "Salah Fatal! Menghilangkan Bukti & Traceability.",
                    whyRightOrWrong = "Dalam manajemen insiden pangan, sisa batch tidak boleh langsung dimusnahkan tanpa ditahan (Hold) dan diperiksa log/kode batch-nya.",
                    bestPractice = "Tahan (Hold & beri label 'JANGAN DIGUNAKAN') sisa bahan/batch terkait, periksa log suhu & supplier kemarin, lalu koordinasi dengan manajer."
                ),
                BranchingOption(
                    id = "opt_b",
                    actionLabel = "Isolasi/Hold sisa batch ayam & saus krim dengan label karantina, audit log suhu cooking-cooling-holding kemarin, lacak kode supplier (traceability), dan buat laporan Root Cause",
                    actionCategory = "Protokol Insiden Tepat",
                    isBestChoice = true,
                    scoreImpact = 100,
                    consequence = "Sumber potensi risiko terkunci agar tidak mengenai tamu lain, akar masalah (misal suhu cooling lambat) teridentifikasi, dan manajemen memiliki data faktual.",
                    feedbackTitle = "Penanganan Insiden Profesional!",
                    whyRightOrWrong = "Mengisolasi batch terkait, mengecek riwayat suhu CCP, memeriksa kesehatan penjamah pangan kemarin, dan menelusuri supplier adalah standar investigasi BPOM & HACCP.",
                    bestPractice = "Terapkan prinsip 5-Why untuk menemukan akar penyebab dan lakukan verifikasi ulang proses cooking & cooling seluruh tim sebelum batch baru dijual."
                ),
                BranchingOption(
                    id = "opt_c",
                    actionLabel = "Abaikan laporan karena tamu lain yang makan menu sama tidak melapor sakit",
                    actionCategory = "Lalai Terhadap Risiko",
                    isBestChoice = false,
                    scoreImpact = 10,
                    consequence = "Dosis paparan atau daya tahan tubuh tiap orang berbeda; masalah proses (misal hanya satu panci saus yang gagal cooling) tetap berisiko terulang.",
                    feedbackTitle = "Keliru! Setiap laporan keluhan harus diinvestigasi.",
                    whyRightOrWrong = "Tidak semua tamu yang sakit langsung melapor, dan kontaminasi sering hanya mengenai sebagian porsi tertentu.",
                    bestPractice = "Anggap setiap keluhan keamanan pangan serius dan lakukan pengecekan log serta karantina batch segera."
                )
            ),
            foodSafetyPrinciple = "Manajemen Insiden, Traceability/Recall & Root Cause Analysis (BPOM & HACCP)",
            competencyMapping = "SKKNI Leader Cook: Mengelola Keluhan Pelanggan, Penelusuran Produk, dan Tindakan Perbaikan"
        ),
        KitchenCaseScenario(
            id = "sim_l3_audit_coaching",
            level = CareerLevel.LEADER_COOK,
            title = "Temuan Audit Internal & Kekurangan Staf Saat Peak Hour",
            station = "Seluruh Area Dapur",
            visualSceneTag = "Peak Hour • 1 Cook Sakit • Temuan Staf Melewatkan Cuci Tangan",
            situation = "Satu orang Cook absen mendadak di malam akhir pekan. Dalam situasi terburu-buru, kamu melihat seorang Cook Helper baru membuang sampah lalu langsung menata piring saji tanpa mencuci tangan, serta area sink pencucian menumpuk wadah kotor.",
            problemToIdentify = "Penurunan kepatuhan higiene personal akibat tekanan kerja & kekurangan staf, serta hambatan alur kerja (workflow bottleneck) yang memicu risiko kontaminasi.",
            options = listOf(
                BranchingOption(
                    id = "opt_a",
                    actionLabel = "Hentikan segera piring yang tersentuh untuk dicuci ulang, arahkan Cook Helper cuci tangan 6 langkah dengan tenang, lalu atur ulang pembagian tugas agar tidak lintas area kotor-bersih",
                    actionCategory = "Kepemimpinan & Workflow Tepat",
                    isBestChoice = true,
                    scoreImpact = 100,
                    consequence = "Kontaminasi tangan dari sampah ke piring berhasil dicegah, staf baru belajar prosedur dengan jelas tanpa panik, dan alur tugas kembali terkendali.",
                    feedbackTitle = "Tepat! Menjaga Standar Meski Staf Terbatas.",
                    whyRightOrWrong = "Leader Cook menghentikan produk berisiko, melakukan coaching instan yang mendidik alasan risikonya, dan memperbaiki desain pembagian tugas (zona bersih vs zona kotor).",
                    bestPractice = "Sederhanakan menu promo jika perlu atau bantu langsung di titik bottleneck tanpa mengorbankan aturan cuci tangan 6 langkah, lalu buat Action Plan pasca-shift."
                ),
                BranchingOption(
                    id = "opt_b",
                    actionLabel = "Biarkan saja kali ini karena piring hanya disentuh pinggirnya dan dapur sedang sangat kekurangan orang",
                    actionCategory = "Mengabaikan SOP",
                    isBestChoice = false,
                    scoreImpact = 5,
                    consequence = "Bakteri dari tempat sampah berpindah ke piring dan ke tangan tamu/makanan, serta memberi sinyal bahwa SOP boleh dilanggar saat sibuk.",
                    feedbackTitle = "Berbahaya! Budaya Keamanan Pangan Runtuh.",
                    whyRightOrWrong = "Standar higiene adalah hal paling kritis justru saat dapur sibuk. Membiarkan pelanggaran sekali menjadikannya kebiasaan buruk di tim.",
                    bestPractice = "Atur ulang workflow agar staf di zona sampah/dishwashing tidak merangkap plating makanan siap saji tanpa protokol cuci tangan ketat."
                ),
                BranchingOption(
                    id = "opt_c",
                    actionLabel = "Pindahkan Cook Helper baru itu ke rumah segera tanpa pengganti agar tidak membuat kesalahan lagi",
                    actionCategory = "Tidak Solutif",
                    isBestChoice = false,
                    scoreImpact = 25,
                    consequence = "Dapur semakin kekurangan tenaga dan staf baru tidak mendapatkan pembinaan kompetensi yang semestinya.",
                    feedbackTitle = "Bukan Solusi Pembinaan.",
                    whyRightOrWrong = "Kesalahan staf baru biasanya terjadi karena kurang briefing dan pengaturan alur kerja, bukan semata niat buruk.",
                    bestPractice = "Berikan coaching langsung, tetapkan tugas spesifik di satu zona bersih atau zona prep terkontrol, dan evaluasi dalam checklist kompetensi."
                )
            ),
            foodSafetyPrinciple = "Food Safety Culture, Workflow Management, Shift Coaching & Action Plan Audit",
            competencyMapping = "SKKNI Leader Cook: Mengelola Kinerja Tim Dapur, Workflow, dan Peningkatan Berkelanjutan"
        )
    )

    fun scenariosForLevel(level: CareerLevel): List<KitchenCaseScenario> =
        scenarios.filter { it.level == level }
}

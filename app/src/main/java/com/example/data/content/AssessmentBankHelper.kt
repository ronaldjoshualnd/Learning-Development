package com.example.data.content

import com.example.data.model.AssessmentQuestion
import com.example.data.model.CareerLevel
import com.example.data.model.CompetencyDomain
import com.example.data.model.QuestionFormat
import com.example.data.model.TestType

object AssessmentBankHelper {

    val preTest: List<AssessmentQuestion> = listOf(
        AssessmentQuestion(
            id = "h_pre_1", level = CareerLevel.COOK_HELPER, testType = TestType.PRE_TEST,
            format = QuestionFormat.MULTIPLE_CHOICE, domain = CompetencyDomain.FOOD_SAFETY,
            topicTag = "Handwashing 6 Langkah", visualCue = "Wastafel Cuci Tangan",
            prompt = "Berapa durasi minimal menggosok tangan dengan sabun pada prosedur cuci tangan 6 langkah yang efektif?",
            options = listOf("5 detik", "10 detik", "20 detik", "60 detik"),
            correctIndex = 2,
            explanation = "Menggosok tangan dengan sabun minimal 20 detik di seluruh 6 area (telapak, punggung, sela jari, kunci jari, ibu jari, ujung kuku) efektif mengangkat mikroba dan minyak.",
            foodSafetyPrinciple = "Personal Hygiene & Handwashing 6 Langkah"
        ),
        AssessmentQuestion(
            id = "h_pre_2", level = CareerLevel.COOK_HELPER, testType = TestType.PRE_TEST,
            format = QuestionFormat.IMAGE_VISUAL, domain = CompetencyDomain.HAZARD_ID,
            topicTag = "Kode Warna Talenan", visualCue = "BOARD_YELLOW",
            prompt = "Talenan berwarna KUNING di dapur standar restoran khusus digunakan untuk memotong bahan apa?",
            options = listOf("Sayuran dan buah segar", "Daging unggas / ayam mentah", "Roti dan makanan siap saji", "Ikan dan seafood mentah"),
            correctIndex = 1,
            explanation = "Kode warna standar kitchen: Kuning untuk unggas/ayam mentah, Merah untuk daging merah mentah, Biru untuk seafood, Hijau untuk sayur/buah, Putih untuk roti/dairy/RTE, Cokelat untuk daging matang.",
            foodSafetyPrinciple = "Cross-Contamination Prevention"
        ),
        AssessmentQuestion(
            id = "h_pre_3", level = CareerLevel.COOK_HELPER, testType = TestType.PRE_TEST,
            format = QuestionFormat.TRUE_FALSE, domain = CompetencyDomain.FOOD_SAFETY,
            topicTag = "APD & Sarung Tangan", visualCue = "Sarung Tangan Nitril",
            prompt = "BENAR atau SALAH: Jika sudah memakai sarung tangan food-grade, Cook Helper tidak perlu lagi mencuci tangan sebelumnya.",
            options = listOf("BENAR", "SALAH"),
            correctIndex = 1,
            explanation = "SALAH. Tangan yang kotor dapat mengotori bagian luar sarung tangan saat memakainya. Cuci tangan 6 langkah wajib dilakukan sebelum memakai dan setelah melepas sarung tangan.",
            foodSafetyPrinciple = "Penggunaan APD & Higiene Penjamah Pangan BPOM"
        ),
        AssessmentQuestion(
            id = "h_pre_4", level = CareerLevel.COOK_HELPER, testType = TestType.PRE_TEST,
            format = QuestionFormat.MULTIPLE_CHOICE, domain = CompetencyDomain.FOOD_SAFETY,
            topicTag = "Cleaning vs Sanitizing", visualCue = "Botol Detergen & Sanitizer",
            prompt = "Manakah urutan yang benar saat membersihkan meja persiapan stainless steel setelah dipakai?",
            options = listOf(
                "Semprot sanitizer → Bilas → Cuci sabun",
                "Bersihkan sisa makanan → Cuci sabun & bilas → Sanitasi → Keringkan alami",
                "Lap pakai kain basah → Langsung semprot sanitizer",
                "Siram air panas saja lalu dilap handuk"
            ),
            correctIndex = 1,
            explanation = "Sanitizer tidak efektif jika masih ada lemak atau sisa makanan. Tahapan wajib adalah Cleaning (angkat kotoran & cuci detergen + bilas) terlebih dahulu, baru Sanitizing dan pengeringan alami.",
            foodSafetyPrinciple = "Cleaning vs Sanitizing 5-Step"
        ),
        AssessmentQuestion(
            id = "h_pre_5", level = CareerLevel.COOK_HELPER, testType = TestType.PRE_TEST,
            format = QuestionFormat.IDENTIFY_HAZARD, domain = CompetencyDomain.HAZARD_ID,
            topicTag = "Zonasi Chiller", visualCue = "FRIDGE_ZONE",
            prompt = "Kamu melihat nampan ayam mentah diletakkan di rak paling atas chiller di atas wadah selada cuci. Bahaya apa yang paling mengancam?",
            options = listOf(
                "Bahaya fisik dari plastik pembungkus",
                "Kontaminasi silang biologis dari tetesan cairan ayam ke selada siap saji",
                "Selada menjadi terlalu dingin dan layu",
                "Bahaya kimia dari uap air kulkas"
            ),
            correctIndex = 1,
            explanation = "Cairan (drip) ayam mentah dapat menetes ke selada siap saji di bawahnya dan menularkan bakteri Salmonella yang tidak akan mati karena selada dimakan mentah.",
            foodSafetyPrinciple = "Basic Storage & Chiller Vertical Zoning"
        ),
        AssessmentQuestion(
            id = "h_pre_6", level = CareerLevel.COOK_HELPER, testType = TestType.PRE_TEST,
            format = QuestionFormat.SEQUENCE_ORDER, domain = CompetencyDomain.DECISION_MAKING,
            topicTag = "FIFO & FEFO", visualCue = "Rak Penyimpanan Stok",
            prompt = "Susun urutan prioritas penempatan 3 karton susu UHT di rak depan-ke-belakang berdasarkan prinsip FEFO (First Expired First Out):",
            options = listOf(
                "Exp 10 Des (depan) → Exp 20 Des (tengah) → Exp 05 Jan (belakang)",
                "Exp 05 Jan (depan) → Exp 20 Des (tengah) → Exp 10 Des (belakang)"
            ),
            correctIndex = 0,
            sequenceTarget = listOf("Exp 10 Des (Paling Depan)", "Exp 20 Des (Tengah)", "Exp 05 Jan (Belakang)"),
            explanation = "FEFO mendahulukan produk dengan tanggal kedaluwarsa terdekat (10 Des) di barisan paling depan agar dipakai terlebih dahulu sebelum melewati masa simpan.",
            foodSafetyPrinciple = "Pengendalian Stok FIFO & FEFO"
        ),
        AssessmentQuestion(
            id = "h_pre_7", level = CareerLevel.COOK_HELPER, testType = TestType.PRE_TEST,
            format = QuestionFormat.MULTIPLE_CHOICE, domain = CompetencyDomain.FAT_TOM,
            topicTag = "Basic Temperature", visualCue = "THERMOMETER_DANGER",
            prompt = "Rentang suhu 'Danger Zone' tempat bakteri patogen berkembang biak paling cepat pada makanan adalah:",
            options = listOf("-18°C hingga 0°C", "5°C hingga 60°C", "65°C hingga 100°C", "0°C hingga 4°C"),
            correctIndex = 1,
            explanation = "Pada suhu 5°C–60°C (Danger Zone), mayoritas bakteri patogen pangan dapat menggandakan diri setiap 20 menit bila didukung nutrisi dan kelembapan.",
            foodSafetyPrinciple = "FAT TOM — Temperature Awareness"
        ),
        AssessmentQuestion(
            id = "h_pre_8", level = CareerLevel.COOK_HELPER, testType = TestType.PRE_TEST,
            format = QuestionFormat.SCENARIO_DECISION, domain = CompetencyDomain.DECISION_MAKING,
            topicTag = "Food Receiving", visualCue = "Truk Pengiriman Bahan Segar",
            prompt = "Saat menerima kiriman ikan segar, kamu mendapati matanya keruh cekung, insang berwarna kecokelatan, berlendir, dan suhu inti 10°C. Apa keputusanmu?",
            options = listOf(
                "Terima dan langsung beri banyak es batu agar dingin lagi",
                "Tolak pengiriman, catat di Log Receiving, dan laporkan ke atasan",
                "Terima separuh yang terlihat paling bagus saja",
                "Cuci dengan air jeruk nipis lalu simpan di freezer"
            ),
            correctIndex = 1,
            explanation = "Ikan segar layak harus bersuhu ≤4°C, mata jernih cembung, insang merah segar, dan daging elastis. Bahan rusak wajib ditolak saat receiving.",
            foodSafetyPrinciple = "Food Receiving & Keamanan Bahan Baku BPOM"
        ),
        AssessmentQuestion(
            id = "h_pre_9", level = CareerLevel.COOK_HELPER, testType = TestType.PRE_TEST,
            format = QuestionFormat.MULTIPLE_CHOICE, domain = CompetencyDomain.FOOD_SAFETY,
            topicTag = "Food Labeling", visualCue = "Stiker Label Makanan",
            prompt = "Informasi minimal apa yang WAJIB tertulis pada label wadah makanan prep di chiller?",
            options = listOf(
                "Hanya nama menu",
                "Nama bahan/produk, tanggal prep/terima, tanggal batas pakai (use-by), dan inisial staf",
                "Harga beli bahan dari supplier",
                "Nama tamu pemesan"
            ),
            correctIndex = 1,
            explanation = "Label lengkap memastikan prinsip FIFO/FEFO berjalan dan memudahkan penelusuran (traceability) jika terjadi penyimpangan mutu.",
            foodSafetyPrinciple = "Pelabelan & Traceability Dapur"
        ),
        AssessmentQuestion(
            id = "h_pre_10", level = CareerLevel.COOK_HELPER, testType = TestType.PRE_TEST,
            format = QuestionFormat.IDENTIFY_HAZARD, domain = CompetencyDomain.HAZARD_ID,
            topicTag = "Food Contamination", visualCue = "Botol Sanitizer di Meja Prep",
            prompt = "Botol semprot cairan pembersih kaca tanpa label diletakkan di sebelah botol minyak goreng di meja kompor. Ini termasuk potensi bahaya apa?",
            options = listOf("Bahaya Biologis", "Bahaya Kimia", "Bahaya Fisik", "Bukan bahaya karena botolnya tertutup"),
            correctIndex = 1,
            explanation = "Bahan kimia pembersih tanpa label yang diletakkan di area makanan berisiko tertukar atau mencemari makanan sehingga menimbulkan bahaya keracunan kimia.",
            foodSafetyPrinciple = "3 Jenis Bahaya Pangan & Penyimpanan Kimia"
        ),
        AssessmentQuestion(
            id = "h_pre_11", level = CareerLevel.COOK_HELPER, testType = TestType.PRE_TEST,
            format = QuestionFormat.TRUE_FALSE, domain = CompetencyDomain.FAT_TOM,
            topicTag = "FAT TOM Intro", visualCue = "Diagram FAT TOM",
            prompt = "BENAR atau SALAH: Huruf 'M' pada konsep FAT TOM berarti Moisture (kelembapan/kadar air) yang dibutuhkan bakteri untuk tumbuh.",
            options = listOf("BENAR", "SALAH"),
            correctIndex = 0,
            explanation = "BENAR. FAT TOM adalah Food, Acidity, Time, Temperature, Oxygen, dan Moisture. Makanan berkuah/lembap (Aw > 0,85) mendukung pertumbuhan mikroba.",
            foodSafetyPrinciple = "FAT TOM Introduction"
        ),
        AssessmentQuestion(
            id = "h_pre_12", level = CareerLevel.COOK_HELPER, testType = TestType.PRE_TEST,
            format = QuestionFormat.MULTIPLE_CHOICE, domain = CompetencyDomain.FOOD_SAFETY,
            topicTag = "Basic Knife Safety", visualCue = "Pisau Chef & Talenan",
            prompt = "Bagaimana teknik posisi jari tangan penahan bahan saat memotong sayuran agar aman dan mencegah cedera?",
            options = listOf(
                "Jari lurus rata ke depan",
                "Teknik cakar (claw grip): ujung jari menekuk ke dalam, buku jari memandu bilah pisau",
                "Menahan bahan dengan telapak tangan terbuka",
                "Memotong tanpa melihat ke arah talenan"
            ),
            correctIndex = 1,
            explanation = "Claw grip melindungi ujung jari dari mata pisau sambil mengontrol lebar irisan dengan buku jari secara stabil.",
            foodSafetyPrinciple = "Basic Knife Safety"
        ),
        AssessmentQuestion(
            id = "h_pre_13", level = CareerLevel.COOK_HELPER, testType = TestType.PRE_TEST,
            format = QuestionFormat.SCENARIO_DECISION, domain = CompetencyDomain.DECISION_MAKING,
            topicTag = "Waste & Pest", visualCue = "Tempat Sampah Penuh",
            prompt = "Tempat sampah di area prep sudah penuh hingga tutupnya tidak bisa menutup rapat dan lalat mulai berdatangan. Tindakan yang benar adalah:",
            options = listOf(
                "Tekan sampah pakai tangan agar muat lebih banyak",
                "Ikat kantong sampah rapat, buang ke TPS tertutup, pasang kantong baru, lalu cuci tangan 6 langkah",
                "Biarkan sampai shift selesai agar hemat kantong plastik",
                "Semprot pembasmi serangga langsung ke arah tempat sampah di sebelah bahan sayur"
            ),
            correctIndex = 1,
            explanation = "Sampah harus dikosongkan maksimal saat 3/4 penuh agar selalu tertutup rapat sehingga tidak mengundang hama, dan tangan wajib dicuci setelah menangani sampah.",
            foodSafetyPrinciple = "Waste Management & Pest Awareness"
        ),
        AssessmentQuestion(
            id = "h_pre_14", level = CareerLevel.COOK_HELPER, testType = TestType.PRE_TEST,
            format = QuestionFormat.MULTIPLE_CHOICE, domain = CompetencyDomain.HACCP,
            topicTag = "HACCP Awareness", visualCue = "Alur HACCP",
            prompt = "Apa tujuan utama penerapan sistem HACCP di dapur restoran?",
            options = listOf(
                "Mempercepat waktu cuci piring saja",
                "Mencegah bahaya keamanan pangan secara sistematis sebelum makanan disajikan ke tamu",
                "Mengganti semua resep tradisional menjadi makanan instan",
                "Menghilangkan kewajiban membersihkan dapur"
            ),
            correctIndex = 1,
            explanation = "HACCP (Hazard Analysis and Critical Control Points) adalah sistem pencegahan proaktif terhadap bahaya biologis, kimia, dan fisik dari penerimaan hingga penyajian.",
            foodSafetyPrinciple = "HACCP Awareness"
        ),
        AssessmentQuestion(
            id = "h_pre_15", level = CareerLevel.COOK_HELPER, testType = TestType.PRE_TEST,
            format = QuestionFormat.IDENTIFY_HAZARD, domain = CompetencyDomain.HAZARD_ID,
            topicTag = "Equipment & Personal Hygiene", visualCue = "Karyawan Pakai Cincin & Plester",
            prompt = "Saat memeriksa kesiapan kru Cook Helper, hal mana yang merupakan potensi BAHAYA FISIK pada makanan?",
            options = listOf(
                "Memakai hairnet menutup seluruh rambut",
                "Memakai cincin permata, jam tangan, dan kuku panjang berkutek saat mengaduk adonan",
                "Memakai sepatu dapur anti-selip tertutup",
                "Memakai apron bersih berwarna terang"
            ),
            correctIndex = 1,
            explanation = "Permata cincin, serpihan kutek, atau kotoran di bawah kuku panjang dapat lepas jatuh ke makanan (bahaya fisik sekaligus pembawa bakteri).",
            foodSafetyPrinciple = "Personal Hygiene & APD Kitchen"
        )
    )

    val postTest: List<AssessmentQuestion> = listOf(
        AssessmentQuestion(
            id = "h_post_1", level = CareerLevel.COOK_HELPER, testType = TestType.POST_TEST,
            format = QuestionFormat.SCENARIO_DECISION, domain = CompetencyDomain.DECISION_MAKING,
            topicTag = "Handwashing 6 Langkah", visualCue = "Kembali dari Toilet",
            prompt = "Setelah menggunakan toilet restoran, di mana Cook Helper wajib mencuci tangan sebelum kembali memotong bahan?",
            options = listOf(
                "Cukup di wastafel toilet saja",
                "Cuci tangan di wastafel toilet, lalu cuci tangan ulang di handwashing sink khusus dapur",
                "Langsung pakai hand sanitizer tanpa sabun saat masuk dapur",
                "Cukup pakai sarung tangan baru di meja prep"
            ),
            correctIndex = 1,
            explanation = "Pegangan pintu setelah keluar toilet berpotensi terkontaminasi; mencuci tangan lagi di handwashing sink dapur dengan sabun & air mengalir memastikan tangan benar-benar higienis.",
            foodSafetyPrinciple = "Personal Hygiene & Handwashing Protocol"
        ),
        AssessmentQuestion(
            id = "h_post_2", level = CareerLevel.COOK_HELPER, testType = TestType.POST_TEST,
            format = QuestionFormat.IMAGE_VISUAL, domain = CompetencyDomain.HAZARD_ID,
            topicTag = "Kode Warna Talenan", visualCue = "BOARD_BLUE",
            prompt = "Jika kamu diminta membersihkan udang dan fillet ikan kakap mentah, talenan dan pisau berkode warna apa yang harus dipilih?",
            options = listOf("Hijau", "Merah", "Biru", "Putih"),
            correctIndex = 2,
            explanation = "Kode warna BIRU dikhususkan untuk ikan dan seafood mentah guna mencegah penyebaran alergen seafood dan mikroba laut ke bahan lain.",
            foodSafetyPrinciple = "Color-Coded Equipment & Cross-Contamination"
        ),
        AssessmentQuestion(
            id = "h_post_3", level = CareerLevel.COOK_HELPER, testType = TestType.POST_TEST,
            format = QuestionFormat.TRUE_FALSE, domain = CompetencyDomain.FOOD_SAFETY,
            topicTag = "Basic Storage", visualCue = "Rak Gudang Kering",
            prompt = "BENAR atau SALAH: Karung tepung dan dus minyak boleh diletakkan langsung di atas lantai keramik gudang kering selama lantainya sudah dipel.",
            options = listOf("BENAR", "SALAH"),
            correctIndex = 1,
            explanation = "SALAH. Semua bahan pangan harus disimpan di atas rak minimal 15 cm dari lantai dan 5 cm dari dinding agar terhindar dari kelembapan pel, debu, dan jalur hama.",
            foodSafetyPrinciple = "Basic Storage & Pest Prevention"
        ),
        AssessmentQuestion(
            id = "h_post_4", level = CareerLevel.COOK_HELPER, testType = TestType.POST_TEST,
            format = QuestionFormat.MULTIPLE_CHOICE, domain = CompetencyDomain.FOOD_SAFETY,
            topicTag = "Cleaning vs Sanitizing", visualCue = "Suhu Air & Sanitizer",
            prompt = "Mengapa mengelap meja prep menggunakan lap kain basah yang dipakai berulang seharian berbahaya bagi keamanan pangan?",
            options = listOf(
                "Membuat meja stainless cepat berkarat",
                "Lap kain lembap mengumpulkan sisa makanan dan memindahkan jutaan bakteri dari satu meja ke meja lain",
                "Hanya membuang waktu kerja kru",
                "Menghilangkan bau wangi masakan"
            ),
            correctIndex = 1,
            explanation = "Lap kain basah tanpa perendaman larutan sanitizer yang diganti berkala menjadi inkubator bakteri. Gunakan tisu sekali pakai atau kain khusus yang direndam larutan sanitizer terukur.",
            foodSafetyPrinciple = "Kitchen Sanitation & Sanitizing"
        ),
        AssessmentQuestion(
            id = "h_post_5", level = CareerLevel.COOK_HELPER, testType = TestType.POST_TEST,
            format = QuestionFormat.SEQUENCE_ORDER, domain = CompetencyDomain.DECISION_MAKING,
            topicTag = "Zonasi Chiller", visualCue = "FRIDGE_ZONE",
            prompt = "Pilih urutan penyimpanan rak chiller dari PALING ATAS ke PALING BAWAH yang paling aman:",
            options = listOf(
                "Buah potong siap saji → Sayur mentah → Daging sapi mentah → Ayam mentah",
                "Ayam mentah → Daging sapi mentah → Sayur mentah → Buah potong siap saji"
            ),
            correctIndex = 0,
            sequenceTarget = listOf("Rak 1 (Atas): Buah potong RTE", "Rak 2: Sayur mentah", "Rak 3: Daging sapi mentah", "Rak 4 (Bawah): Ayam mentah"),
            explanation = "Makanan siap saji (suhu masak akhir tidak ada/paling rendah) diletakkan paling atas, sedangkan unggas mentah (suhu masak tertinggi ≥74°C) selalu diletakkan di rak paling bawah.",
            foodSafetyPrinciple = "Chiller Vertical Zoning"
        ),
        AssessmentQuestion(
            id = "h_post_6", level = CareerLevel.COOK_HELPER, testType = TestType.POST_TEST,
            format = QuestionFormat.MULTIPLE_CHOICE, domain = CompetencyDomain.FOOD_SAFETY,
            topicTag = "FIFO & FEFO", visualCue = "Stok Saus Kemasan",
            prompt = "Ada 2 botol saus tomat kemasan utuh di rak: Botol A datang Senin (Exp Okt 2027), Botol B datang Rabu (Exp Des 2026). Mana yang ditaruh di depan?",
            options = listOf(
                "Botol A karena datang lebih dulu (FIFO)",
                "Botol B karena tanggal kedaluwarsanya lebih dekat (FEFO)",
                "Sama saja karena keduanya belum dibuka",
                "Letakkan di tempat terpisah di luar rak"
            ),
            correctIndex = 1,
            explanation = "Ketika tanggal kedaluwarsa lebih pendek pada pengiriman baru, prinsip FEFO (First Expired First Out) lebih utama agar tidak terjadi stok kedaluwarsa di gudang.",
            foodSafetyPrinciple = "FIFO vs FEFO Integration"
        ),
        AssessmentQuestion(
            id = "h_post_7", level = CareerLevel.COOK_HELPER, testType = TestType.POST_TEST,
            format = QuestionFormat.MULTIPLE_CHOICE, domain = CompetencyDomain.FAT_TOM,
            topicTag = "Basic Temperature", visualCue = "Termometer Chiller",
            prompt = "Berapakah rentang suhu ideal untuk chiller penyimpanan bahan segar dan freezer penyimpanan bahan beku?",
            options = listOf(
                "Chiller 8°C–10°C dan Freezer -5°C",
                "Chiller 0°C–4°C dan Freezer ≤ -18°C",
                "Chiller 5°C–12°C dan Freezer 0°C",
                "Chiller 15°C dan Freezer -2°C"
            ),
            correctIndex = 1,
            explanation = "Chiller dijaga pada 0°C–4°C agar tidak masuk Danger Zone (≥5°C), sedangkan freezer dijaga ≤ -18°C untuk menghentikan aktivitas mikroba.",
            foodSafetyPrinciple = "Temperature Control BPOM"
        ),
        AssessmentQuestion(
            id = "h_post_8", level = CareerLevel.COOK_HELPER, testType = TestType.POST_TEST,
            format = QuestionFormat.IDENTIFY_HAZARD, domain = CompetencyDomain.HAZARD_ID,
            topicTag = "Receiving Bahan Tidak Layak", visualCue = "Kaleng Pangan Penyok",
            prompt = "Saat mengecek kiriman bahan kaleng (kornet & jagung manis), satu kaleng terlihat menggembung di tutupnya dan berkarat di sambungan. Apa risikonya?",
            options = listOf(
                "Hanya masalah tampilan kaleng tidak rapi",
                "Risiko pertumbuhan bakteri anaerob berbahaya (Clostridium botulinum) penghasil toksin mematikan",
                "Isinya hanya sedikit berkurang beratnya",
                "Kaleng masih aman jika dicuci air panas sebelum dibuka"
            ),
            correctIndex = 1,
            explanation = "Kaleng menggembung menandakan pembentukan gas mikroba di dalam kemasan kedap udara, berisiko racun botulisme. Wajib ditolak/dibuang!",
            foodSafetyPrinciple = "Food Receiving & Identifikasi Bahan Tidak Layak"
        ),
        AssessmentQuestion(
            id = "h_post_9", level = CareerLevel.COOK_HELPER, testType = TestType.POST_TEST,
            format = QuestionFormat.SCENARIO_DECISION, domain = CompetencyDomain.DECISION_MAKING,
            topicTag = "Food Labeling", visualCue = "Wadah Tertutup Bertukar Tutup",
            prompt = "Di mana posisi terbaik menempelkan stiker label makanan pada wadah penyimpanan?",
            options = listOf(
                "Di bagian tutup wadah saja",
                "Di dinding samping (badan) wadah agar tidak hilang atau tertukar bila tutup tertukar",
                "Di rak besinya saja",
                "Ditulis di kertas terpisah di laci"
            ),
            correctIndex = 1,
            explanation = "Tutup wadah mudah tertukar saat pencucian atau pemakaian cepat; menempel label pada badan wadah menjamin identitas bahan tetap akurat.",
            foodSafetyPrinciple = "Food Labeling & Traceability"
        ),
        AssessmentQuestion(
            id = "h_post_10", level = CareerLevel.COOK_HELPER, testType = TestType.POST_TEST,
            format = QuestionFormat.MULTIPLE_CHOICE, domain = CompetencyDomain.FOOD_SAFETY,
            topicTag = "Equipment Safety", visualCue = "Mesin Slicer / Blender",
            prompt = "Sebelum membersihkan bilah mesin meat slicer atau food processor listrik, tindakan keselamatan paling wajib adalah:",
            options = listOf(
                "Matikan tombol power saja tanpa mencabut steker",
                "Matikan mesin, cabut kabel listrik dari stopkontak, dan gunakan sarung tangan pelindung saat melepas bilah",
                "Siram seluruh badan mesin dengan selang air bertekanan",
                "Bersihkan sambil bilah berputar pelan"
            ),
            correctIndex = 1,
            explanation = "Mencabut steker mencegah mesin menyala tidak sengaja saat tangan menyentuh bilah tajam dan mencegah sengatan listrik.",
            foodSafetyPrinciple = "Kitchen Equipment Safety"
        ),
        AssessmentQuestion(
            id = "h_post_11", level = CareerLevel.COOK_HELPER, testType = TestType.POST_TEST,
            format = QuestionFormat.TRUE_FALSE, domain = CompetencyDomain.FAT_TOM,
            topicTag = "FAT TOM Intro", visualCue = "Nasi Putih Hangat",
            prompt = "BENAR atau SALAH: Nasi matang yang dibiarkan hangat pada suhu 35°C selama 6 jam tetap aman karena awalnya sudah dimasak mendidih.",
            options = listOf("BENAR", "SALAH"),
            correctIndex = 1,
            explanation = "SALAH. Spora Bacillus cereus pada beras bisa bertahan saat dimasak, lalu berkecambah dan menghasilkan toksin cepat ketika nasi dibiarkan terlalu lama (Time) di suhu Danger Zone (Temperature).",
            foodSafetyPrinciple = "FAT TOM — Time & Temperature"
        ),
        AssessmentQuestion(
            id = "h_post_12", level = CareerLevel.COOK_HELPER, testType = TestType.POST_TEST,
            format = QuestionFormat.IDENTIFY_HAZARD, domain = CompetencyDomain.HAZARD_ID,
            topicTag = "Physical Contamination", visualCue = "Es Batu & Gelas Kaca",
            prompt = "Seorang staf menyendok es batu di mesin es menggunakan gelas kaca minum agar cepat. Bahaya apa yang bisa langsung terjadi?",
            options = listOf(
                "Es batu menjadi cepat mencair",
                "Bahaya fisik serpihan kaca tak terlihat jatuh ke dalam bak es jika gelas retak/pecah",
                "Bahaya kimia dari kaca bening",
                "Tidak berbahaya selama gelasnya bersih"
            ),
            correctIndex = 1,
            explanation = "Serpihan kaca bening di dalam es sangat sulit terlihat dan sangat melukai saluran cerna tamu. Wajib gunakan sekop es khusus bertangkai (ice scoop) dan simpan di wadah luar bak es.",
            foodSafetyPrinciple = "Safe Food Handling & Physical Hazard Prevention"
        ),
        AssessmentQuestion(
            id = "h_post_13", level = CareerLevel.COOK_HELPER, testType = TestType.POST_TEST,
            format = QuestionFormat.SCENARIO_DECISION, domain = CompetencyDomain.DECISION_MAKING,
            topicTag = "Personal Hygiene / Luka", visualCue = "Jari Teriris Kecil",
            prompt = "Jari telunjukmu teriris ringan saat memotong wortel. Setelah luka dibersihkan dan ditutup plester, apa langkah wajib sebelum kembali bekerja?",
            options = listOf(
                "Langsung potong wortel lagi karena plester sudah menempel",
                "Pasang plester berwarna mencolok (biru) tahan air dan lapisi sarung tangan sekali pakai di atasnya",
                "Balut tisu tebal saja lalu lanjutkan kerja",
                "Gunakan tangan yang satunya tanpa sarung tangan"
            ),
            correctIndex = 1,
            explanation = "Plester biru mudah terlihat jika terlepas, sementara sarung tangan mencegah cairan luka maupun plester jatuh ke makanan.",
            foodSafetyPrinciple = "Personal Hygiene & Food Handler Wound Protocol"
        ),
        AssessmentQuestion(
            id = "h_post_14", level = CareerLevel.COOK_HELPER, testType = TestType.POST_TEST,
            format = QuestionFormat.MULTIPLE_CHOICE, domain = CompetencyDomain.HACCP,
            topicTag = "HACCP Awareness", visualCue = "Batas Kritis Suhu",
            prompt = "Dalam prinsip dasar HACCP, mengapa mengukur suhu makanan dengan termometer lebih dipercaya daripada sekadar meraba atau melihat warna?",
            options = listOf(
                "Karena termometer membuat makanan terasa lebih gurih",
                "Karena warna dan rabaan bersifat subjektif, sedangkan suhu adalah angka objektif batas kritis yang membunuh bakteri",
                "Karena tamu selalu meminta struk suhu",
                "Karena warna makanan tidak pernah berubah saat dimasak"
            ),
            correctIndex = 1,
            explanation = "Pengendalian HACCP mengandalkan parameter terukur (suhu, waktu, pH) untuk memastikan bahaya biologis benar-benar terkendali.",
            foodSafetyPrinciple = "HACCP Awareness — Objective Critical Limits"
        ),
        AssessmentQuestion(
            id = "h_post_15", level = CareerLevel.COOK_HELPER, testType = TestType.POST_TEST,
            format = QuestionFormat.MULTIPLE_CHOICE, domain = CompetencyDomain.FOOD_SAFETY,
            topicTag = "Pest Awareness", visualCue = "Celah Pintu & Kemasan Kardus",
            prompt = "Mengapa kardus pengiriman (carton box) dari luar sebaiknya segera dibuka dan dipindahkan isinya, tidak dibawa masuk ke area prep/chiller?",
            options = listOf(
                "Agar ruangan terlihat lebih luas",
                "Kardus luar sering membawa debu jalanan, telur kecoa, dan kotoran tikus ke dalam dapur",
                "Karena kardus menyerap aroma masakan",
                "Agar bisa langsung dijual kembali"
            ),
            correctIndex = 1,
            explanation = "Pembongkaran kardus di zona receiving mencegah masuknya hama dan kontaminan luar ke area penyimpanan bersih maupun meja persiapan.",
            foodSafetyPrinciple = "Pest Awareness & Receiving Hygiene"
        )
    )
}

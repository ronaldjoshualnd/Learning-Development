package com.example.data.content

import com.example.data.model.AssessmentQuestion
import com.example.data.model.CareerLevel
import com.example.data.model.CompetencyDomain
import com.example.data.model.QuestionFormat
import com.example.data.model.TestType

object AssessmentBankCook {

    val preTest: List<AssessmentQuestion> = listOf(
        AssessmentQuestion(
            id = "c_pre_1", level = CareerLevel.COOK, testType = TestType.PRE_TEST,
            format = QuestionFormat.MULTIPLE_CHOICE, domain = CompetencyDomain.HACCP,
            topicTag = "7 Prinsip HACCP", visualCue = "Diagram Alir HACCP",
            prompt = "Apa langkah PERTAMA dari 7 prinsip HACCP sebelum menentukan titik kendali kritis (CCP)?",
            options = listOf(
                "Menentukan tindakan korektif",
                "Melakukan analisis bahaya (Conduct Hazard Analysis)",
                "Mengisi formulir dokumentasi",
                "Menetapkan batas kritis suhu"
            ),
            correctIndex = 1,
            explanation = "Prinsip 1 HACCP adalah menganalisis potensi bahaya Biologis, Kimia, dan Fisik pada setiap tahap alur proses sebelum menetapkan CCP.",
            foodSafetyPrinciple = "Prinsip HACCP 1"
        ),
        AssessmentQuestion(
            id = "c_pre_2", level = CareerLevel.COOK, testType = TestType.PRE_TEST,
            format = QuestionFormat.IMAGE_VISUAL, domain = CompetencyDomain.HACCP,
            topicTag = "Cooking Temperature CCP", visualCue = "THERMOMETER_POULTRY",
            prompt = "Termometer probe ditusukkan ke bagian terdalam dada ayam panggang. Berapa suhu inti minimal aman (Critical Limit) untuk unggas?",
            options = listOf("55°C selama 10 detik", "63°C selama 15 detik", "74°C selama minimal 15 detik", "90°C selama 5 menit"),
            correctIndex = 2,
            explanation = "Unggas dan daging giling unggas wajib mencapai suhu inti minimal 74°C (atau 75°C sesuai standar internal) selama ≥15 detik untuk membasmi Salmonella dan Campylobacter.",
            foodSafetyPrinciple = "Cooking Temperature & CCP"
        ),
        AssessmentQuestion(
            id = "c_pre_3", level = CareerLevel.COOK, testType = TestType.PRE_TEST,
            format = QuestionFormat.SCENARIO_DECISION, domain = CompetencyDomain.DECISION_MAKING,
            topicTag = "Thawing Process", visualCue = "Daging Sapi Beku 3 kg",
            prompt = "Kamu butuh 3 kg daging sapi beku untuk menu besok. Metode pencairan (thawing) manakah yang paling aman dan sesuai standar?",
            options = listOf(
                "Rendam dalam baskom air hangat di pojok dapur",
                "Letakkan di meja stainless semalaman",
                "Pindahkan ke dalam wadah penampung di rak bawah chiller (0°C–4°C)",
                "Jemur di dekat uap kompor"
            ),
            correctIndex = 2,
            explanation = "Thawing di chiller menjaga suhu permukaan daging tetap ≤4°C sehingga bakteri tidak berkembang biak saat bagian dalam mencair.",
            foodSafetyPrinciple = "Safe Thawing & FAT TOM"
        ),
        AssessmentQuestion(
            id = "c_pre_4", level = CareerLevel.COOK, testType = TestType.PRE_TEST,
            format = QuestionFormat.MULTIPLE_CHOICE, domain = CompetencyDomain.FAT_TOM,
            topicTag = "Two-Stage Cooling", visualCue = "Ice Bath & Wadah Dangkal",
            prompt = "Pada prosedur Two-Stage Cooling yang benar, suhu makanan matang harus turun dari 60°C ke 21°C dalam maksimal berapa jam?",
            options = listOf("1 jam", "2 jam", "6 jam", "12 jam"),
            correctIndex = 1,
            explanation = "Tahap 1 Cooling: 60°C → 21°C dalam maksimal 2 jam; Tahap 2 Cooling: 21°C → ≤4°C dalam maksimal 4 jam berikutnya (total maks 6 jam).",
            foodSafetyPrinciple = "Cooling Process — Two-Stage Method"
        ),
        AssessmentQuestion(
            id = "c_pre_5", level = CareerLevel.COOK, testType = TestType.PRE_TEST,
            format = QuestionFormat.TRUE_FALSE, domain = CompetencyDomain.HACCP,
            topicTag = "Reheating Process", visualCue = "Saus Pasta Dingin",
            prompt = "BENAR atau SALAH: Memanaskan ulang (reheating) saus di penghangat bain-marie yang hanya bersuhu 62°C boleh dilakukan perlahan selama 4 jam.",
            options = listOf("BENAR", "SALAH"),
            correctIndex = 1,
            explanation = "SALAH. Reheating harus cepat (≤2 jam) langsung di atas kompor/oven/steamer hingga suhu inti mencapai ≥74°C. Bain-marie hanya untuk menahan panas (holding), bukan memanaskan ulang.",
            foodSafetyPrinciple = "Reheating vs Hot Holding"
        ),
        AssessmentQuestion(
            id = "c_pre_6", level = CareerLevel.COOK, testType = TestType.PRE_TEST,
            format = QuestionFormat.IDENTIFY_HAZARD, domain = CompetencyDomain.HAZARD_ID,
            topicTag = "Allergen Awareness", visualCue = "Order Alergi Kacang",
            prompt = "Menu ayam panggang dimasak dengan olesan bumbu yang mengandung saus kacang, lalu penjepit (tongs) yang sama dipakai mengambil steak tamu yang alergi kacang. Jenis risiko apa ini?",
            options = listOf(
                "Bahaya fisik ringan",
                "Kontak silang alergen (Allergen Cross-Contact) yang berpotensi memicu anafilaksis",
                "Kesalahan porsi kecil",
                "Masalah warna penyajian saja"
            ),
            correctIndex = 1,
            explanation = "Protein alergen berpindah lewat penjepit kotor meski tidak terlihat mata, dan pemanasan grill tidak menghilangkan sifat alergeniknya.",
            foodSafetyPrinciple = "Allergen Management & BPOM"
        ),
        AssessmentQuestion(
            id = "c_pre_7", level = CareerLevel.COOK, testType = TestType.PRE_TEST,
            format = QuestionFormat.MULTIPLE_CHOICE, domain = CompetencyDomain.FAT_TOM,
            topicTag = "Hot & Cold Holding", visualCue = "Meja Pass & Chafing Dish",
            prompt = "Berapakah batas suhu aman untuk Hot Holding dan Cold Holding pada menu siap saji?",
            options = listOf(
                "Hot holding ≥ 50°C dan Cold holding ≤ 8°C",
                "Hot holding ≥ 60°C dan Cold holding ≤ 4°C",
                "Hot holding ≥ 45°C dan Cold holding ≤ 10°C",
                "Hot holding ≥ 75°C dan Cold holding ≤ 0°C"
            ),
            correctIndex = 1,
            explanation = "Menjaga makanan panas ≥60°C dan makanan dingin ≤4°C memastikan produk tetap berada di luar zona suhu bahaya (5°C–60°C).",
            foodSafetyPrinciple = "Hot Holding & Cold Holding"
        ),
        AssessmentQuestion(
            id = "c_pre_8", level = CareerLevel.COOK, testType = TestType.PRE_TEST,
            format = QuestionFormat.SCENARIO_DECISION, domain = CompetencyDomain.DECISION_MAKING,
            topicTag = "Corrective Action Holding", visualCue = "Sup Krim di Bain-Marie 48°C",
            prompt = "Kamu mengecek sup krim ayam di bain-marie dan suhunya ternyata 48°C. Rekanmu bilang sup itu sudah berada di sana sejak 5 jam lalu. Keputusan apa yang wajib diambil?",
            options = listOf(
                "Panaskan ulang sampai mendidih 80°C lalu sajikan",
                "Tambahkan air mendidih agar suhunya naik di atas 60°C",
                "BUANG PRODUK (Discard) dan catat tindakan korektif karena sudah >4 jam di Danger Zone",
                "Masukkan ke chiller agar dingin dulu"
            ),
            correctIndex = 2,
            explanation = "Setelah berada di Danger Zone lebih dari 4 jam, bakteri dapat menghasilkan toksin tahan panas yang tidak musnah meski direbus ulang. Wajib dibuang (Discard).",
            foodSafetyPrinciple = "Corrective Action & Time-Temperature Abuse"
        ),
        AssessmentQuestion(
            id = "c_pre_9", level = CareerLevel.COOK, testType = TestType.PRE_TEST,
            format = QuestionFormat.IDENTIFY_HAZARD, domain = CompetencyDomain.HAZARD_ID,
            topicTag = "Chemical Hazard", visualCue = "Panci Aluminium & Saus Tomat",
            prompt = "Mengapa saus tomat asam atau acar cuka tidak boleh disimpan semalaman di panci aluminium atau tembaga biasa?",
            options = listOf(
                "Karena panci akan berubah menjadi plastik",
                "Asam tinggi melarutkan logam dari panci ke makanan (Bahaya Kimia)",
                "Saus akan membeku sendiri",
                "Mengurangi kadar air saus secara drastis"
            ),
            correctIndex = 1,
            explanation = "Makanan asam (Acidity tinggi) bereaksi dengan logam reaktif seperti aluminium/tembaga dan memicu keracunan kimia logam. Gunakan wadah stainless steel food-grade atau plastik food-grade.",
            foodSafetyPrinciple = "Chemical Hazard Prevention"
        ),
        AssessmentQuestion(
            id = "c_pre_10", level = CareerLevel.COOK, testType = TestType.PRE_TEST,
            format = QuestionFormat.MULTIPLE_CHOICE, domain = CompetencyDomain.FOOD_SAFETY,
            topicTag = "Mise en Place & Consistency", visualCue = "Timbangan Digital & Sendok Takar",
            prompt = "Selain kerapian kerja, apa manfaat utama penerapan standar gramasi dan portion control saat mise en place?",
            options = listOf(
                "Menghabiskan stok lebih cepat",
                "Menjamin konsistensi rasa, mengendalikan food cost, dan mencegah penumpukan food waste",
                "Menghilangkan kebutuhan pengecekan suhu",
                "Membuat porsi setiap tamu berbeda-beda"
            ),
            correctIndex = 1,
            explanation = "Portion control memastikan kualitas hidangan konsisten sesuai standar merek sekaligus menekan sisa makanan terbuang.",
            foodSafetyPrinciple = "Recipe Execution, Portion Control & Waste Control"
        ),
        AssessmentQuestion(
            id = "c_pre_11", level = CareerLevel.COOK, testType = TestType.PRE_TEST,
            format = QuestionFormat.SEQUENCE_ORDER, domain = CompetencyDomain.HACCP,
            topicTag = "Alur Proses HACCP", visualCue = "Flowchart Dapur",
            prompt = "Urutkan tahapan alur proses makanan standar sebelum analisis HACCP:",
            options = listOf(
                "Receiving → Storage → Preparation → Cooking → Holding → Serving",
                "Storage → Receiving → Cooking → Preparation → Serving → Holding"
            ),
            correctIndex = 0,
            sequenceTarget = listOf("Receiving", "Storage", "Preparation", "Cooking", "Holding", "Serving"),
            explanation = "Alur proses pangan dimulai dari penerimaan, penyimpanan, persiapan, pemasakan (kill step), penyimpanan sementara (holding), hingga penyajian ke tamu.",
            foodSafetyPrinciple = "Food Process Flow HACCP"
        ),
        AssessmentQuestion(
            id = "c_pre_12", level = CareerLevel.COOK, testType = TestType.PRE_TEST,
            format = QuestionFormat.TRUE_FALSE, domain = CompetencyDomain.FAT_TOM,
            topicTag = "FAT TOM Oxygen", visualCue = "Kemasan Vakum / Kaleng",
            prompt = "BENAR atau SALAH: Menghilangkan oksigen dengan kemasan vakum (vacuum-sealed) otomatis membuat ikan atau daging aman disimpan di suhu ruang.",
            options = listOf("BENAR", "SALAH"),
            correctIndex = 1,
            explanation = "SALAH. Bakteri anaerob berbahaya seperti Clostridium botulinum justru tumbuh baik tanpa oksigen! Kemasan vakum tetap wajib disimpan dingin (≤3°C–4°C) atau beku.",
            foodSafetyPrinciple = "FAT TOM — Oxygen & Multi-Factor Control"
        ),
        AssessmentQuestion(
            id = "c_pre_13", level = CareerLevel.COOK, testType = TestType.PRE_TEST,
            format = QuestionFormat.MULTIPLE_CHOICE, domain = CompetencyDomain.HACCP,
            topicTag = "CCP Identification", visualCue = "Menu Ayam Goreng Tepung",
            prompt = "Dalam alur pembuatan Ayam Goreng Tepung, tahap manakah yang paling tepat ditetapkan sebagai CCP utama untuk membunuh patogen biologis?",
            options = listOf(
                "Penimbangan tepung bumbu",
                "Pemasakan / Deep-Frying hingga suhu inti ≥74°C",
                "Penataan piring di rak saji",
                "Pencucian lap kerja"
            ),
            correctIndex = 1,
            explanation = "Tahap pemasakan (Cooking) adalah titik kendali kritis yang secara langsung mengeliminasi bakteri patogen vegetatif hingga batas aman.",
            foodSafetyPrinciple = "Determine Critical Control Points (CCP)"
        ),
        AssessmentQuestion(
            id = "c_pre_14", level = CareerLevel.COOK, testType = TestType.PRE_TEST,
            format = QuestionFormat.SCENARIO_DECISION, domain = CompetencyDomain.DECISION_MAKING,
            topicTag = "Bahan Lewat Batas Simpan", visualCue = "Container Saus Teriyaki",
            prompt = "Saat prep pagi, kamu menemukan wadah saus teriyaki buatan dapur berlabel batas pakai kemarin (sudah lewat 1 hari), tetapi baunya masih normal. Apa tindakanmu?",
            options = listOf(
                "Cicipi sedikit, kalau enak langsung pakai",
                "Rebus kembali saus tersebut dan tempel label baru",
                "JANGAN digunakan, pisahkan/buang (Discard) dan lapor untuk buat batch baru",
                "Campur dengan saus baru agar hemat"
            ),
            correctIndex = 2,
            explanation = "Penilaian bau atau rasa tidak dapat mendeteksi patogen pangan. Bahan yang melewati masa batas pakai (use-by) wajib dibuang dan dicatat sebagai waste.",
            foodSafetyPrinciple = "Traceability, Shelf-Life Control & Food Safety"
        ),
        AssessmentQuestion(
            id = "c_pre_15", level = CareerLevel.COOK, testType = TestType.PRE_TEST,
            format = QuestionFormat.MULTIPLE_CHOICE, domain = CompetencyDomain.FOOD_SAFETY,
            topicTag = "Traceability", visualCue = "Kode Batch Produksi",
            prompt = "Mengapa mencatat kode batch atau tanggal produksi bahan baku penting bagi tim Cook di dapur?",
            options = listOf(
                "Hanya untuk hiasan buku catatan",
                "Memudahkan penelusuran (traceability) sumber bahan bila ditemukan cacat mutu atau keluhan pangan",
                "Agar pemasok tidak tahu kapan barang dikirim",
                "Menggantikan kewajiban mencuci bahan"
            ),
            correctIndex = 1,
            explanation = "Traceability memungkinkan dapur melacak persis bahan dari supplier atau tanggal prep mana yang bermasalah untuk diisolasi cepat.",
            foodSafetyPrinciple = "Traceability & Record Keeping"
        )
    )

    val postTest: List<AssessmentQuestion> = listOf(
        AssessmentQuestion(
            id = "c_post_1", level = CareerLevel.COOK, testType = TestType.POST_TEST,
            format = QuestionFormat.MULTIPLE_CHOICE, domain = CompetencyDomain.HACCP,
            topicTag = "CCP vs OPRP", visualCue = "Analisis Bahaya Proses",
            prompt = "Mengapa tahap 'Cooking' pada ayam panggang ditetapkan sebagai CCP, sedangkan 'Mencuci Meja Prep' diklasifikasikan sebagai Program Prasyarat (PRP/OPRP)?",
            options = listOf(
                "Karena mencuci meja tidak penting",
                "Karena Cooking memiliki batas kritis terukur (suhu ≥74°C) sebagai langkah khusus membunuh patogen tanpa tahap masak lanjutan",
                "Karena Cooking paling lama waktunya",
                "Karena semua tahap yang memakai kompor otomatis CCP"
            ),
            correctIndex = 1,
            explanation = "Penentuan CCP harus berdasarkan analisis bahaya: apakah tahap ini esensial menghilangkan bahaya dan punya batas kritis yang bisa dipantau langsung.",
            foodSafetyPrinciple = "Prinsip HACCP 2 — Analisis CCP"
        ),
        AssessmentQuestion(
            id = "c_post_2", level = CareerLevel.COOK, testType = TestType.POST_TEST,
            format = QuestionFormat.IMAGE_VISUAL, domain = CompetencyDomain.DECISION_MAKING,
            topicTag = "Reheating Temperature", visualCue = "THERMOMETER_REHEAT",
            prompt = "Termometer menunjukkan suhu inti rendang yang dipanaskan ulang dari chiller baru mencapai 60°C setelah 30 menit. Apa keputusan Cook?",
            options = listOf(
                "Sudah cukup karena ≥60°C adalah suhu hot holding",
                "Lanjutkan pemanasan cepat hingga suhu inti mencapai ≥74°C selama ≥15 detik sebelum dipindahkan ke hot holding",
                "Sajikan langsung ke tamu",
                "Tambahkan santan dingin lalu matikan api"
            ),
            correctIndex = 1,
            explanation = "Proses reheating wajib mencapai ≥74°C (dalam ≤2 jam) untuk membunuh bakteri yang mungkin tumbuh selama penyimpanan/cooling, baru ditahan di ≥60°C.",
            foodSafetyPrinciple = "Critical Limit Reheating"
        ),
        AssessmentQuestion(
            id = "c_post_3", level = CareerLevel.COOK, testType = TestType.POST_TEST,
            format = QuestionFormat.SCENARIO_DECISION, domain = CompetencyDomain.DECISION_MAKING,
            topicTag = "Cross Contamination Saat Peak Hour", visualCue = "Tongs & Minyak Panas",
            prompt = "Saat jam sibuk, kamu tidak sengaja memakai penjepit yang baru menyentuh burger patty mentah untuk membalik roti bun yang sudah dipanggang. Apa tindakanmu?",
            options = listOf(
                "Panggang ulang roti bun sebentar agar bakterinya mati",
                "Buang roti bun yang terkontaminasi, ganti penjepit bersih, cuci/ganti sarung tangan, dan panggang bun baru",
                "Lap roti bun dengan tisu bersih",
                "Tetap sajikan karena hanya tersentuh sedikit"
            ),
            correctIndex = 1,
            explanation = "Roti bun siap saji yang tersentuh alat daging mentah harus dibuang (Discard) karena memanggang permukaan roti tidak menjamin eliminasi kontaminasi secara aman.",
            foodSafetyPrinciple = "Cross-Contamination Corrective Action"
        ),
        AssessmentQuestion(
            id = "c_post_4", level = CareerLevel.COOK, testType = TestType.POST_TEST,
            format = QuestionFormat.MULTIPLE_CHOICE, domain = CompetencyDomain.FAT_TOM,
            topicTag = "Cooling Technique", visualCue = "Panci Sup 10 Liter",
            prompt = "Alat/teknik manakah yang paling efektif membantu proses pendinginan cepat (Two-Stage Cooling) untuk sup panas sebelum masuk chiller?",
            options = listOf(
                "Menutup panci 10L rapat-rapat dengan plastik wrap di suhu ruang",
                "Membagi ke panci stainless dangkal, merendam di ice-water bath sambil diaduk dengan ice paddle",
                "Menaruh panci panas langsung di dalam freezer penuh es krim",
                "Menunggu 5 jam di dekat jendela dapur"
            ),
            correctIndex = 1,
            explanation = "Wadah dangkal + ice bath + pengadukan melepas panas sangat cepat agar sup tidak terjebak di Danger Zone.",
            foodSafetyPrinciple = "Cooling Process & FAT TOM"
        ),
        AssessmentQuestion(
            id = "c_post_5", level = CareerLevel.COOK, testType = TestType.POST_TEST,
            format = QuestionFormat.TRUE_FALSE, domain = CompetencyDomain.FOOD_SAFETY,
            topicTag = "Kalibrasi Termometer", visualCue = "Gelas Air Es 0°C",
            prompt = "BENAR atau SALAH: Termometer probe digital yang terjatuh ke lantai perlu dicek kalibrasinya kembali (misal metode es batu 0°C) sebelum dipakai mengukur CCP masak.",
            options = listOf("BENAR", "SALAH"),
            correctIndex = 0,
            explanation = "BENAR. Termometer yang jatuh bisa mengalami pergeseran sensor. Verifikasi di campuran es + air dingin harus membaca 0°C (±1°C).",
            foodSafetyPrinciple = "Prinsip HACCP 6 — Verifikasi Alat Ukur"
        ),
        AssessmentQuestion(
            id = "c_post_6", level = CareerLevel.COOK, testType = TestType.POST_TEST,
            format = QuestionFormat.IDENTIFY_HAZARD, domain = CompetencyDomain.HAZARD_ID,
            topicTag = "Allergen Identification", visualCue = "Daftar Bahan Resep",
            prompt = "Seorang tamu memesan 'Nasi Goreng Kampung' tanpa udang karena alergi krustasea, padahal bumbu dasarnya memakai terasi udang. Kesalahan apa yang bisa terjadi jika Cook tidak paham bahan tersembunyi?",
            options = listOf(
                "Warna nasi goreng kurang merah",
                "Hidden allergen: tamu tetap terpapar protein udang dari terasi meskipun tanpa udang utuh",
                "Rasa nasi goreng terlalu gurih",
                "Waktu masak menjadi lebih lama"
            ),
            correctIndex = 1,
            explanation = "Alergen tersembunyi (terasi udang, saus tiram, kecap ikan, mentega susu, tepung terigu pengental) wajib dipahami Cook dan diinformasikan jujur ke server/tamu.",
            foodSafetyPrinciple = "Allergen Awareness & BPOM"
        ),
        AssessmentQuestion(
            id = "c_post_7", level = CareerLevel.COOK, testType = TestType.POST_TEST,
            format = QuestionFormat.MULTIPLE_CHOICE, domain = CompetencyDomain.FOOD_SAFETY,
            topicTag = "Cooking Oil & Chemical", visualCue = "Penggorengan Deep Fryer",
            prompt = "Minyak goreng di deep fryer sudah berwarna sangat gelap, berbusa tebal, berbau tengik, dan berasap pada suhu normal. Apa dampaknya jika tetap dipakai?",
            options = listOf(
                "Membuat kentang goreng lebih renyah sehat",
                "Minyak terdegradasi menghasilkan senyawa kimia berbahaya (akrolein/radikal bebas) serta merusak mutu rasa",
                "Menghemat waktu pembersihan",
                "Membunuh lebih banyak bakteri"
            ),
            correctIndex = 1,
            explanation = "Minyak rusak merupakan bahaya kimia dan menurunkan kualitas produk. Wajib disaring rutin dan diganti sesuai ambang kualitas.",
            foodSafetyPrinciple = "Food Quality Control & Chemical Safety"
        ),
        AssessmentQuestion(
            id = "c_post_8", level = CareerLevel.COOK, testType = TestType.POST_TEST,
            format = QuestionFormat.SCENARIO_DECISION, domain = CompetencyDomain.DECISION_MAKING,
            topicTag = "Cold Holding Deviation", visualCue = "Salad Bar 11°C",
            prompt = "Bain-marie dingin (cold holding) untuk salad mayo rusak dan suhunya naik menjadi 11°C selama 1,5 jam terakhir (sebelumnya 3°C). Apa tindakan tepat?",
            options = listOf(
                "Pindahkan salad segera ke chiller sehat ≤4°C / beri lapisan es bersih (jika <2 jam di luar suhu aman, evaluasi & stabilkan) atau buang bila sudah ≥4 jam/ragu",
                "Biarkan sampai acara selesai 3 jam lagi",
                "Campur es batu langsung ke dalam mangkuk mayo salad",
                "Panaskan salad agar hangat"
            ),
            correctIndex = 0,
            explanation = "Jika baru menyimpang <2 jam dengan catatan waktu jelas, segera turunkan kembali ke ≤4°C atau habiskan dalam batas waktu ketat; jika >4 jam atau tidak jelas, wajib dibuang.",
            foodSafetyPrinciple = "Cold Holding Monitoring & Corrective Action"
        ),
        AssessmentQuestion(
            id = "c_post_9", level = CareerLevel.COOK, testType = TestType.POST_TEST,
            format = QuestionFormat.MULTIPLE_CHOICE, domain = CompetencyDomain.FAT_TOM,
            topicTag = "FAT TOM Acidity & Moisture", visualCue = "Saus Sambal vs Saus Krim",
            prompt = "Mengapa saus krim susu (pH ~6,5, lembap) jauh lebih cepat rusak oleh bakteri dibandingkan acar cuka murni (pH ~3,2)?",
            options = listOf(
                "Karena saus krim berwarna putih",
                "Saus krim memiliki pH netral (4,6–7,5), protein tinggi, dan kadar air tinggi yang ideal bagi pertumbuhan bakteri (FAT TOM)",
                "Karena cuka tidak memiliki bau",
                "Karena saus krim tidak bisa dipanaskan"
            ),
            correctIndex = 1,
            explanation = "Berdasarkan FAT TOM, makanan berprotein dengan pH netral/rendah asam (4,6–7,5) dan Aw >0,85 tergolong Time/Temperature Control for Safety (TCS) Foods.",
            foodSafetyPrinciple = "FAT TOM Application (Food, Acidity, Moisture)"
        ),
        AssessmentQuestion(
            id = "c_post_10", level = CareerLevel.COOK, testType = TestType.POST_TEST,
            format = QuestionFormat.IDENTIFY_HAZARD, domain = CompetencyDomain.HAZARD_ID,
            topicTag = "Thawing Air Mengalir", visualCue = "Wastafel Prep Ikan",
            prompt = "Seorang Cook mencairkan blok ikan beku di bawah kucuran air keran yang disetel hangat (38°C) selama 2 jam. Apa masalahnya?",
            options = listOf(
                "Air terlalu boros saja",
                "Suhu air >21°C membuat bagian luar ikan cepat masuk Danger Zone dan memicu bakteri serta pembentukan histamin",
                "Ikan menjadi terlalu asin",
                "Tidak ada masalah karena airnya mengalir"
            ),
            correctIndex = 1,
            explanation = "Thawing di air mengalir hanya diizinkan memakai air dingin mengalir bersuhu ≤21°C, tenggelam penuh, dan langsung dimasak setelah cair.",
            foodSafetyPrinciple = "Safe Thawing Procedure"
        ),
        AssessmentQuestion(
            id = "c_post_11", level = CareerLevel.COOK, testType = TestType.POST_TEST,
            format = QuestionFormat.MULTIPLE_CHOICE, domain = CompetencyDomain.FOOD_SAFETY,
            topicTag = "Recipe & Quality Control", visualCue = "Standard Recipe Card",
            prompt = "Apa yang harus dilakukan Cook ketika melihat stok bahan utama di stasiunnya hampir habis saat peak hour sebelum order menumpuk?",
            options = listOf(
                "Mengganti bahan dengan bahan lain tanpa izin resep",
                "Mengurangi takaran porsi per piring menjadi separuh",
                "Komunikasi cepat ke Cook Helper/Leader Cook untuk isi ulang mise en place dari chiller atau infokan status stok ke kasir/server",
                "Mengambil bahan mentah yang masih beku dan langsung digoreng sebentar"
            ),
            correctIndex = 2,
            explanation = "Komunikasi tim menjaga konsistensi resep, porsi, dan keamanan pangan (tidak memaksakan masak bahan yang belum siap/thawing).",
            foodSafetyPrinciple = "Peak Hour Production & Quality Control"
        ),
        AssessmentQuestion(
            id = "c_post_12", level = CareerLevel.COOK, testType = TestType.POST_TEST,
            format = QuestionFormat.TRUE_FALSE, domain = CompetencyDomain.HACCP,
            topicTag = "Documentation & Record Keeping", visualCue = "Log Suhu Masak",
            prompt = "BENAR atau SALAH: Jika sebuah batch masakan sempat menyimpang suhunya namun berhasil dimasak ulang hingga ≥74°C, Cook tidak perlu mencatat penyimpangan tersebut di log.",
            options = listOf("BENAR", "SALAH"),
            correctIndex = 1,
            explanation = "SALAH. Prinsip HACCP 7 mewajibkan pencatatan seluruh penyimpangan dan tindakan korektif yang diambil agar Leader Cook bisa mengevaluasi dan mencegah terulangnya masalah.",
            foodSafetyPrinciple = "Prinsip HACCP 7 — Record Keeping"
        ),
        AssessmentQuestion(
            id = "c_post_13", level = CareerLevel.COOK, testType = TestType.POST_TEST,
            format = QuestionFormat.SEQUENCE_ORDER, domain = CompetencyDomain.DECISION_MAKING,
            topicTag = "Two-Stage Cooling", visualCue = "Grafik Pendinginan",
            prompt = "Pilih alur target waktu & suhu Two-Stage Cooling yang benar:",
            options = listOf(
                "60°C → 21°C (maks 2 jam), lalu 21°C → ≤4°C (maks 4 jam berikutnya)",
                "60°C → 30°C (maks 4 jam), lalu 30°C → ≤4°C (maks 8 jam berikutnya)"
            ),
            correctIndex = 0,
            sequenceTarget = listOf("Mulai 60°C", "Turun ≤21°C (Maks 2 Jam)", "Turun ≤4°C (Maks 4 Jam)"),
            explanation = "Rentang 52°C–21°C adalah zona pertumbuhan bakteri paling cepat sehingga harus dilewati secepat mungkin (≤2 jam).",
            foodSafetyPrinciple = "Two-Stage Cooling Critical Limits"
        ),
        AssessmentQuestion(
            id = "c_post_14", level = CareerLevel.COOK, testType = TestType.POST_TEST,
            format = QuestionFormat.MULTIPLE_CHOICE, domain = CompetencyDomain.FOOD_SAFETY,
            topicTag = "Food Waste Control", visualCue = "Trimming Sayur & Daging",
            prompt = "Bagaimana cara Cook mengurangi food waste di dapur TANPA mengorbankan keamanan pangan?",
            options = listOf(
                "Menyajikan sisa makanan meja tamu",
                "Menggunakan bahan yang sudah kedaluwarsa sehari",
                "Melakukan batch cooking sesuai proyeksi penjualan, akurasi FIFO/FEFO, dan memanfaatkan trim sayuran segar bersih untuk kaldu di hari yang sama",
                "Mematikan chiller di malam hari untuk hemat listrik"
            ),
            correctIndex = 2,
            explanation = "Batch cooking terukur dan pemanfaatan potongan segar higienis menekan waste sambil tetap 100% aman bagi pelanggan.",
            foodSafetyPrinciple = "Food Waste Control & Operational Efficiency"
        ),
        AssessmentQuestion(
            id = "c_post_15", level = CareerLevel.COOK, testType = TestType.POST_TEST,
            format = QuestionFormat.SCENARIO_DECISION, domain = CompetencyDomain.DECISION_MAKING,
            topicTag = "Sampling / Mencicipi Makanan", visualCue = "Sendok Tasting",
            prompt = "Bagaimana cara yang higienis dan benar saat Cook harus mencicipi rasa saus di dalam panci?",
            options = listOf(
                "Cicipi langsung dari sendok pengaduk lalu masukkan lagi ke panci",
                "Gunakan sendok bersih untuk mengambil sedikit saus ke mangkuk/sendok cicip sekali pakai, lalu cuci sendok sebelum dipakai lagi",
                "Celupkan jari bersih ke tepi panci",
                "Tidak perlu dicicipi sama sekali"
            ),
            correctIndex = 1,
            explanation = "Metode dua-sendok atau sendok sekali pakai mencegah air liur (pembawa bakteri mulut/tenggorokan) masuk ke dalam panci masakan.",
            foodSafetyPrinciple = "Food Safety Operational Practices"
        )
    )
}

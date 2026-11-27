package com.example.data.content

import com.example.data.model.AssessmentQuestion
import com.example.data.model.CareerLevel
import com.example.data.model.CompetencyDomain
import com.example.data.model.QuestionFormat
import com.example.data.model.TestType

object AssessmentBankLeader {

    val preTest: List<AssessmentQuestion> = listOf(
        AssessmentQuestion(
            id = "l_pre_1", level = CareerLevel.LEADER_COOK, testType = TestType.PRE_TEST,
            format = QuestionFormat.MULTIPLE_CHOICE, domain = CompetencyDomain.HACCP,
            topicTag = "Verification vs Monitoring", visualCue = "Clipboard Audit HACCP",
            prompt = "Apa perbedaan utama antara Monitoring CCP dan Verification dalam sistem HACCP?",
            options = listOf(
                "Monitoring dilakukan sebulan sekali, Verification tiap menit",
                "Monitoring adalah pengukuran rutin di lapangan (misal ukur suhu tiap batch), sedangkan Verification memastikan sistem & alat ukur berjalan efektif (misal kalibrasi & review log)",
                "Keduanya adalah hal yang sama persis",
                "Verification hanya dilakukan oleh tamu"
            ),
            correctIndex = 1,
            explanation = "Prinsip 4 (Monitoring) mengawasi proses saat berjalan; Prinsip 6 (Verification) memverifikasi keabsahan catatan, kalibrasi termometer, dan kepatuhan sistem.",
            foodSafetyPrinciple = "HACCP Supervisory Control (Prinsip 4 & 6)"
        ),
        AssessmentQuestion(
            id = "l_pre_2", level = CareerLevel.LEADER_COOK, testType = TestType.PRE_TEST,
            format = QuestionFormat.SCENARIO_DECISION, domain = CompetencyDomain.DECISION_MAKING,
            topicTag = "Shift Briefing", visualCue = "Briefing 5 Menit Pra-Shift",
            prompt = "Dalam memimpin Shift Briefing 5 menit sebelum operasional pagi, topik manakah yang paling penting dikomunikasikan Leader Cook?",
            options = listOf(
                "Gosip pribadi antarstaf",
                "Menu fokus hari ini, daftar alergen kritis, kesiapan APD/kesehatan staf, target CCP suhu, dan pembagian zona stasiun",
                "Hanya menegur staf yang terlambat kemarin",
                "Membaca seluruh manual perusahaan 50 halaman"
            ),
            correctIndex = 1,
            explanation = "Shift briefing yang padat dan fokus menyelaraskan kesiapan food safety, alergen, dan workflow sebelum dapur mulai ramai.",
            foodSafetyPrinciple = "Food Safety Leadership & Shift Briefing"
        ),
        AssessmentQuestion(
            id = "l_pre_3", level = CareerLevel.LEADER_COOK, testType = TestType.PRE_TEST,
            format = QuestionFormat.IDENTIFY_HAZARD, domain = CompetencyDomain.HAZARD_ID,
            topicTag = "Audit Internal", visualCue = "Log Suhu Seragam Identik",
            prompt = "Saat memeriksa Log Suhu Chiller selama 14 hari terakhir, kamu melihat semua angkanya tertulis rapi persis '3,0°C' dengan warna tinta yang sama persis. Risiko apa yang patut dicurigai?",
            options = listOf(
                "Chiller terlalu canggih",
                "Indikasi 'pencil-whipping' (pengisian log sekaligus/palsu tanpa pengukuran nyata)",
                "Termometer terlalu akurat",
                "Staf sangat rajin menulis"
            ),
            correctIndex = 1,
            explanation = "Suhu chiller nyata selalu berfluktuasi alami (misal 2,4°C, 3,2°C, 3,8°C akibat buka-tutup pintu). Angka identik terus-menerus menandakan kepatuhan semu yang wajib diverifikasi langsung.",
            foodSafetyPrinciple = "Audit Preparation & Data Integrity"
        ),
        AssessmentQuestion(
            id = "l_pre_4", level = CareerLevel.LEADER_COOK, testType = TestType.PRE_TEST,
            format = QuestionFormat.TRUE_FALSE, domain = CompetencyDomain.FOOD_SAFETY,
            topicTag = "Klaim Sertifikasi BNSP", visualCue = "Dokumen Asesmen Internal",
            prompt = "BENAR atau SALAH: Leader Cook dapat menerbitkan sertifikat kompetensi resmi BNSP secara sepihak setelah staf lulus kuis internal di restoran.",
            options = listOf("BENAR", "SALAH"),
            correctIndex = 1,
            explanation = "SALAH. Sertifikasi kompetensi resmi BNSP hanya diterbitkan oleh Lembaga Sertifikasi Profesi (LSP) terlisensi BNSP melalui proses asesmen resmi. Evaluasi internal berfungsi sebagai pelatihan dan pra-asesmen.",
            foodSafetyPrinciple = "Tata Kelola Kompetensi & Regulasi BNSP"
        ),
        AssessmentQuestion(
            id = "l_pre_5", level = CareerLevel.LEADER_COOK, testType = TestType.PRE_TEST,
            format = QuestionFormat.MULTIPLE_CHOICE, domain = CompetencyDomain.DECISION_MAKING,
            topicTag = "Root Cause Analysis", visualCue = "Diagram 5-Why",
            prompt = "Jika ditemukan 3 kali berturut-turut suhu ayam goreng kurang dari 74°C di shift malam, apa tujuan melakukan Root Cause Analysis (5-Why)?",
            options = listOf(
                "Mencari siapa yang paling layak disalahkan",
                "Menemukan akar penyebab sistemik (misal minyak terlalu panas membuat luar gosong sebelum dalam matang, atau ukuran potongan tidak seragam) untuk dicegah permanen",
                "Menghapus menu ayam dari daftar",
                "Mengubah batas kritis menjadi 60°C"
            ),
            correctIndex = 1,
            explanation = "Root cause analysis menyasar perbaikan proses, alat, atau pelatihan sehingga kesalahan tidak berulang di shift lain.",
            foodSafetyPrinciple = "Root Cause Analysis & Continuous Improvement"
        ),
        AssessmentQuestion(
            id = "l_pre_6", level = CareerLevel.LEADER_COOK, testType = TestType.PRE_TEST,
            format = QuestionFormat.SCENARIO_DECISION, domain = CompetencyDomain.DECISION_MAKING,
            topicTag = "Incident & Recall", visualCue = "Pemberitahuan Recall Supplier",
            prompt = "Supplier mengirim surat penarikan produk (recall) untuk batch keju tertentu karena dugaan kontaminasi Listeria. Sebagai Leader Cook, langkah pertama yang kamu lakukan adalah:",
            options = listOf(
                "Habiskan stok yang tersisa hari ini agar tidak rugi",
                "Cek kode batch di chiller/prep, karantina (Hold) seluruh produk & masakan terkait dengan label 'JANGAN PAKAI', dan lapor manajemen",
                "Cuci keju dengan air hangat sebelum diparut",
                "Tunggu sampai ada tamu yang mengeluh dulu"
            ),
            correctIndex = 1,
            explanation = "Traceability dan karantina segera memutus penyebaran produk terdampak recall ke meja pelanggan.",
            foodSafetyPrinciple = "Traceability, Recall & Incident Management"
        ),
        AssessmentQuestion(
            id = "l_pre_7", level = CareerLevel.LEADER_COOK, testType = TestType.PRE_TEST,
            format = QuestionFormat.MULTIPLE_CHOICE, domain = CompetencyDomain.FOOD_SAFETY,
            topicTag = "BPOM Compliance", visualCue = "Pedoman BPOM",
            prompt = "Dalam pengawasan keamanan pangan sesuai prinsip BPOM, manakah komponen yang wajib dipantau secara menyeluruh di dapur restoran?",
            options = listOf(
                "Hanya tampilan seragam pramusaji",
                "Higiene penjamah, sanitasi sarana, keamanan bahan baku, pengendalian suhu, informasi alergen, pelabelan, dan pencegahan cemaran",
                "Hanya harga jual menu",
                "Warna cat ruang makan"
            ),
            correctIndex = 1,
            explanation = "Keamanan pangan BPOM bersifat menyeluruh dari hulu penerimaan bahan baku hingga informasi alergen dan penyajian aman.",
            foodSafetyPrinciple = "BPOM Regulatory Compliance Awareness"
        ),
        AssessmentQuestion(
            id = "l_pre_8", level = CareerLevel.LEADER_COOK, testType = TestType.PRE_TEST,
            format = QuestionFormat.IMAGE_VISUAL, domain = CompetencyDomain.FAT_TOM,
            topicTag = "Temperature Monitoring System", visualCue = "THERMOMETER_HOLDING",
            prompt = "Audit suhu menunjukkan hot holding saus daging berada di 53°C sejak 1 jam lalu (sebelumnya 78°C). Langkah corrective action kepemimpinan yang benar adalah:",
            options = listOf(
                "Buang seluruh saus seketika tanpa cek waktu",
                "Verifikasi waktu deviasi (<2 jam), panaskan ulang cepat (reheat) ke ≥74°C, periksa pengatur suhu bain-marie, dan catat di Log Corrective Action",
                "Biarkan saja karena 53°C masih terasa hangat",
                "Pindahkan ke mangkuk plastik terbuka"
            ),
            correctIndex = 1,
            explanation = "Jika produk masuk <60°C namun waktunya terverifikasi <2 jam, rapid reheating satu kali ke ≥74°C diperbolehkan sebelum dikembalikan ke hot holding yang sudah diperbaiki.",
            foodSafetyPrinciple = "Critical Limit Management & Corrective Action"
        ),
        AssessmentQuestion(
            id = "l_pre_9", level = CareerLevel.LEADER_COOK, testType = TestType.PRE_TEST,
            format = QuestionFormat.MULTIPLE_CHOICE, domain = CompetencyDomain.FOOD_SAFETY,
            topicTag = "Competency Assessment", visualCue = "Lembar Evaluasi Staf",
            prompt = "Mengapa keputusan promosi Cook Helper menjadi Cook TIDAK boleh hanya didasarkan pada nilai kuis teori?",
            options = listOf(
                "Karena kuis terlalu mudah dihafal",
                "Karena kompetensi kerja sejati menuntut perpaduan Knowledge, Skill praktik, Attitude, konsistensi kepatuhan SOP di bawah tekanan, dan observasi assessor",
                "Karena Cook tidak perlu tahu teori",
                "Karena promosi hanya bergantung pada lama kerja"
            ),
            correctIndex = 1,
            explanation = "Staf yang hafal teori belum tentu konsisten menerapkan cuci tangan atau pengendalian suhu saat peak hour; asesmen berbasis bukti observasi sangat diperlukan.",
            foodSafetyPrinciple = "Competency-Based Assessment (SKKNI)"
        ),
        AssessmentQuestion(
            id = "l_pre_10", level = CareerLevel.LEADER_COOK, testType = TestType.PRE_TEST,
            format = QuestionFormat.IDENTIFY_HAZARD, domain = CompetencyDomain.HAZARD_ID,
            topicTag = "Sanitation Management", visualCue = "Saluran Air & Grease Trap",
            prompt = "Saluran pembuangan lantai (floor drain) di belakang meja prep tersumbat lemak sehingga air kotor menggenang di dekat kaki rak bahan. Risiko apa yang timbul?",
            options = listOf(
                "Risiko terpeleset, bau busuk, tempat berkembang biak lalat saluran/kecoa, dan kontaminasi percikan air kotor ke bahan",
                "Makanan menjadi lebih lembap segar",
                "Tidak berisiko karena bahan ada di rak",
                "Hanya masalah estetika"
            ),
            correctIndex = 0,
            explanation = "Genangan air kotor adalah bahaya K3 (terpeleset), sarang hama, dan sumber kontaminasi silang biologis.",
            foodSafetyPrinciple = "Kitchen Sanitation Management"
        ),
        AssessmentQuestion(
            id = "l_pre_11", level = CareerLevel.LEADER_COOK, testType = TestType.PRE_TEST,
            format = QuestionFormat.SCENARIO_DECISION, domain = CompetencyDomain.DECISION_MAKING,
            topicTag = "Team Coaching", visualCue = "Staf Baru Lupa Label FIFO",
            prompt = "Kamu melihat Cook Helper baru menaruh wadah saus di chiller tanpa label tanggal. Bagaimana pendekatan coaching terbaik?",
            options = listOf(
                "Berteriak di depan seluruh dapur agar semua takut",
                "Tunjukkan langsung dengan ramah: jelaskan MENGAPA label penting (mencegah bahan basi terpakai), bimbing membuat label yang benar, dan cek lagi 1 jam kemudian",
                "Pasangkan labelnya diam-diam tanpa memberi tahu staf tersebut",
                "Langsung berikan surat peringatan tertulis pertama"
            ),
            correctIndex = 1,
            explanation = "Coaching efektif menjelaskan alasan ('why') dan melatih perilaku ('how') secara konstruktif sehingga staf membangun kesadaran food safety jangka panjang.",
            foodSafetyPrinciple = "Team Coaching & Food Safety Culture"
        ),
        AssessmentQuestion(
            id = "l_pre_12", level = CareerLevel.LEADER_COOK, testType = TestType.PRE_TEST,
            format = QuestionFormat.TRUE_FALSE, domain = CompetencyDomain.HACCP,
            topicTag = "Validation vs Verification", visualCue = "Resep & Waktu Masak Baru",
            prompt = "BENAR atau SALAH: Saat restoran meluncurkan menu baru berbahan daging tebal, Leader Cook perlu memvalidasi (memastikan) bahwa waktu & suhu di resep benar-benar mencapai ≥74°C di bagian inti sebelum dijual.",
            options = listOf("BENAR", "SALAH"),
            correctIndex = 0,
            explanation = "BENAR. Validation membuktikan secara ilmiah/uji coba bahwa rencana HACCP dan parameter resep memang mampu mengendalikan bahaya secara konsisten.",
            foodSafetyPrinciple = "Verification & Validation Awareness"
        ),
        AssessmentQuestion(
            id = "l_pre_13", level = CareerLevel.LEADER_COOK, testType = TestType.PRE_TEST,
            format = QuestionFormat.MULTIPLE_CHOICE, domain = CompetencyDomain.FOOD_SAFETY,
            topicTag = "Allergen Governance", visualCue = "Matriks Alergen Menu",
            prompt = "Apa fungsi 'Matriks Alergen Menu' yang ditempel di dapur dan kasir?",
            options = listOf(
                "Menghitung kalori lemak menu",
                "Memastikan seluruh tim dapur dan server tahu persis kandungan alergen utama tiap hidangan serta protokol pencegahannya",
                "Menggantikan resep standar",
                "Menentukan harga diskon"
            ),
            correctIndex = 1,
            explanation = "Matriks alergen menyinkronkan informasi antara dapur dan layanan depan agar tidak terjadi kesalahan komunikasi pada tamu alergi.",
            foodSafetyPrinciple = "Allergen Management & BPOM"
        ),
        AssessmentQuestion(
            id = "l_pre_14", level = CareerLevel.LEADER_COOK, testType = TestType.PRE_TEST,
            format = QuestionFormat.SEQUENCE_ORDER, domain = CompetencyDomain.DECISION_MAKING,
            topicTag = "Penanganan Temuan Audit", visualCue = "Laporan Audit Internal",
            prompt = "Urutkan langkah Action Plan yang benar setelah menerima temuan audit ketidaksesuaian suhu chiller:",
            options = listOf(
                "Koreksi langsung (pindahkan produk aman) → Cari akar masalah (Root Cause) → Perbaiki/jadwalkan teknisi & latih tim → Verifikasi ulang efektivitas",
                "Tutup hasil audit → Tunggu bulan depan → Minta maaf ke auditor"
            ),
            correctIndex = 0,
            sequenceTarget = listOf("1. Koreksi Langsung", "2. Root Cause Analysis", "3. Perbaikan Sistem/Coaching", "4. Verifikasi Ulang"),
            explanation = "Action plan efektif menyelesaikan bahaya seketika sekaligus menutup akar penyebab agar tidak berulang pada audit berikutnya.",
            foodSafetyPrinciple = "Audit Action Plan & Continuous Improvement"
        ),
        AssessmentQuestion(
            id = "l_pre_15", level = CareerLevel.LEADER_COOK, testType = TestType.PRE_TEST,
            format = QuestionFormat.MULTIPLE_CHOICE, domain = CompetencyDomain.FOOD_SAFETY,
            topicTag = "Food Cost & Quality", visualCue = "Laporan Waste & Retur",
            prompt = "Bagaimana hubungan antara disiplin Food Safety (FIFO/FEFO & suhu) dengan Food Cost restoran?",
            options = listOf(
                "Food safety hanya membuang-buang biaya",
                "Disiplin suhu & FIFO/FEFO menurunkan pembusukan bahan, retur makanan, dan risiko kerugian akibat keluhan/penutupan",
                "Tidak ada hubungannya sama sekali",
                "Food safety menaikkan jumlah bahan terbuang"
            ),
            correctIndex = 1,
            explanation = "Stok yang terjaga suhunya dan berputar rapi sesuai FEFO meminimalkan pembusukan dan menjaga margin biaya bahan makanan.",
            foodSafetyPrinciple = "Food Cost & Waste Control"
        )
    )

    val postTest: List<AssessmentQuestion> = listOf(
        AssessmentQuestion(
            id = "l_post_1", level = CareerLevel.LEADER_COOK, testType = TestType.POST_TEST,
            format = QuestionFormat.SCENARIO_DECISION, domain = CompetencyDomain.DECISION_MAKING,
            topicTag = "CCP Corrective Action", visualCue = "Ayam Panggang 64°C Sudah di Meja Pass",
            prompt = "Saat inspeksi di meja pass, kamu mendapati ayam panggang pesanan tamu baru diukur 64°C oleh Cook karena buru-buru. Apa tindakan kepemimpinanmu?",
            options = listOf(
                "Loloskan saja agar tidak mengecewakan server",
                "Tahan (Hold) piring, kembalikan ke oven finishing hingga suhu inti ≥74°C, minta server info ke tamu, lalu coaching Cook setelah jam sibuk reda",
                "Buang ayam dan tutup stasiun grill hari itu",
                "Semprotkan kuah panas di atas ayam"
            ),
            correctIndex = 1,
            explanation = "Produk yang belum mencapai suhu aman tidak boleh keluar dari pass. Memasak lanjutan hingga ≥74°C memenuhi batas kritis CCP, diikuti coaching yang membangun.",
            foodSafetyPrinciple = "Corrective Action Leadership"
        ),
        AssessmentQuestion(
            id = "l_post_2", level = CareerLevel.LEADER_COOK, testType = TestType.POST_TEST,
            format = QuestionFormat.MULTIPLE_CHOICE, domain = CompetencyDomain.HACCP,
            topicTag = "Food Safety Risk Assessment", visualCue = "Matriks Risiko Dapur",
            prompt = "Dalam penilaian risiko keamanan pangan (Risk Assessment), dua faktor utama yang menentukan tingkat prioritas risiko adalah:",
            options = listOf(
                "Harga bahan dan warna kemasan",
                "Tingkat keparahan dampak (Severity) dan peluang terjadinya (Likelihood)",
                "Ukuran panci dan jumlah kompor",
                "Lama shift dan jumlah server"
            ),
            correctIndex = 1,
            explanation = "Risiko dengan Severity tinggi (misal alergi anafilaksis atau kontaminasi Salmonella pada makanan RTE) dan Likelihood tinggi wajib menjadi prioritas pengawasan ketat.",
            foodSafetyPrinciple = "Food Safety Risk Assessment"
        ),
        AssessmentQuestion(
            id = "l_post_3", level = CareerLevel.LEADER_COOK, testType = TestType.POST_TEST,
            format = QuestionFormat.IDENTIFY_HAZARD, domain = CompetencyDomain.HAZARD_ID,
            topicTag = "Internal Inspection", visualCue = "Area Dishwashing & Rak Bersih",
            prompt = "Saat audit internal di area dishwashing, suhu bilas mesin cuci piring hanya 45°C dan wadah test strip sanitizer sudah kosong sejak minggu lalu. Apa artinya?",
            options = listOf(
                "Mesin bekerja optimal karena hemat listrik",
                "Sanitasi tidak terverifikasi: baik sanitasi panas maupun kimia berisiko gagal membunuh mikroba di peralatan makan",
                "Cukup dilihat piringnya berkilau",
                "Boleh diganti pewangi ruangan"
            ),
            correctIndex = 1,
            explanation = "Sanitasi membutuhkan verifikasi suhu panas yang sesuai atau konsentrasi kimia (ppm) lewat test strip. Tanpa pengukuran, efektivitas sanitasi tidak diketahui.",
            foodSafetyPrinciple = "Kitchen Sanitation Management & Verification"
        ),
        AssessmentQuestion(
            id = "l_post_4", level = CareerLevel.LEADER_COOK, testType = TestType.POST_TEST,
            format = QuestionFormat.TRUE_FALSE, domain = CompetencyDomain.FOOD_SAFETY,
            topicTag = "Food Handler Illness", visualCue = "Staf Diare & Demam",
            prompt = "BENAR atau SALAH: Jika seorang Cook melaporkan sedang mengalami diare dan muntah pagi ini, Leader Cook boleh mengizinkannya tetap memasak asalkan memakai dua lapis sarung tangan.",
            options = listOf("BENAR", "SALAH"),
            correctIndex = 1,
            explanation = "SALAH. Staf dengan gejala gastroenteritis (diare/muntah) membawa patogen menular seperti Norovirus atau Salmonella yang dapat mencemari dapur; wajib dibebastugaskan dari penanganan makanan hingga pulih sesuai kebijakan medis.",
            foodSafetyPrinciple = "BPOM Higiene Penjamah Pangan & Food Safety Leadership"
        ),
        AssessmentQuestion(
            id = "l_post_5", level = CareerLevel.LEADER_COOK, testType = TestType.POST_TEST,
            format = QuestionFormat.MULTIPLE_CHOICE, domain = CompetencyDomain.DECISION_MAKING,
            topicTag = "Customer Complaint Handling", visualCue = "Temuan Benda Asing di Makanan",
            prompt = "Seorang tamu melaporkan menemukan potongan plastik biru di dalam supnya. Bagaimana respons menyeluruh Leader Cook?",
            options = listOf(
                "Katakan itu bumbu dapur",
                "Minta maaf tulus melalui pimpinan/FOH, siapkan pengganti baru dari batch aman, periksa seluruh sisa panci sup & sumber plastik (misal sarung tangan/kemasan) untuk Hold/Discard",
                "Buang hanya mangkuk tamu tanpa mengecek panci utama",
                "Salahkan tamu yang membawa plastik"
            ),
            correctIndex = 1,
            explanation = "Jika ada benda asing di satu porsi, seluruh batch induknya berisiko mengandung pecahan lain; harus segera diperiksa/karantina dan dicari sumbernya.",
            foodSafetyPrinciple = "Incident Management & Physical Hazard Control"
        ),
        AssessmentQuestion(
            id = "l_post_6", level = CareerLevel.LEADER_COOK, testType = TestType.POST_TEST,
            format = QuestionFormat.IMAGE_VISUAL, domain = CompetencyDomain.FAT_TOM,
            topicTag = "Temperature Monitoring System", visualCue = "FRIDGE_ZONE",
            prompt = "Pada grafik monitoring chiller harian, suhu melonjak ke 8°C setiap pukul 12.00–13.30 lalu turun lagi ke 3°C pukul 15.00. Apa analisis akar masalah terbaik?",
            options = listOf(
                "Chiller rusak total harus dibuang",
                "Kemungkinan pintu chiller terlalu sering dibuka/dibiarkan terbuka saat peak hour lunch atau beban muatan hangat masuk sekaligus",
                "Termometer hanya error saat siang",
                "Listrik restoran mati setiap hari"
            ),
            correctIndex = 1,
            explanation = "Pola lonjakan suhu berulang pada jam sibuk menunjukkan masalah perilaku operasional (buka-tutup pintu terlalu lama atau memasukan bahan hangat), bukan sekadar kerusakan kompresor.",
            foodSafetyPrinciple = "Temperature Monitoring Analysis & Workflow"
        ),
        AssessmentQuestion(
            id = "l_post_7", level = CareerLevel.LEADER_COOK, testType = TestType.POST_TEST,
            format = QuestionFormat.MULTIPLE_CHOICE, domain = CompetencyDomain.FOOD_SAFETY,
            topicTag = "Competency Evaluation", visualCue = "Observasi 8 Dimensi",
            prompt = "Saat mengisi checklist observasi kompetensi staf dapur, aspek mana yang paling mencerminkan 'Attitude & Food Safety Behavior'?",
            options = listOf(
                "Kecepatan mengupas kentang saat ditonton manajer",
                "Konsistensi mencuci tangan, jujur membuang bahan lewat batas pakai, dan tidak memotong jalan SOP meski sedang tidak diawasi",
                "Nilai ujian pilihan ganda 100",
                "Kemampuan menghafal nama supplier"
            ),
            correctIndex = 1,
            explanation = "Food safety culture terlihat dari perilaku jujur dan konsisten terhadap standar keamanan bahkan ketika tidak ada supervisor di sampingnya.",
            foodSafetyPrinciple = "Competency Assessment & Food Safety Culture"
        ),
        AssessmentQuestion(
            id = "l_post_8", level = CareerLevel.LEADER_COOK, testType = TestType.POST_TEST,
            format = QuestionFormat.SCENARIO_DECISION, domain = CompetencyDomain.DECISION_MAKING,
            topicTag = "Re-process vs Discard", visualCue = "Saus Cooling Gagal",
            prompt = "Kapan produk yang gagal memenuhi batas kritis suhu BOLEH diproses ulang (re-process) versus WAJIB dibuang (discard)?",
            options = listOf(
                "Selalu boleh diproses ulang asal ditambah garam",
                "Boleh diproses ulang hanya jika waktu paparan di Danger Zone terukur masih singkat (<2 jam) dan prosedur HACCP mengizinkan; wajib Discard jika waktu tak jelas, >4 jam, atau berisiko toksin/alergen",
                "Selalu dibuang tanpa perlu dianalisis",
                "Ditentukan berdasarkan harga menu"
            ),
            correctIndex = 1,
            explanation = "Leader Cook menentukan disposisi produk berbasis bukti waktu, suhu, dan jenis bahaya (toksin tahan panas & alergen tidak bisa diproses ulang).",
            foodSafetyPrinciple = "HACCP Disposition: Hold, Re-process, or Discard"
        ),
        AssessmentQuestion(
            id = "l_post_9", level = CareerLevel.LEADER_COOK, testType = TestType.POST_TEST,
            format = QuestionFormat.MULTIPLE_CHOICE, domain = CompetencyDomain.HACCP,
            topicTag = "Documentation & Audit Prep", visualCue = "Arsip Log 3 Bulan",
            prompt = "Mengapa arsip catatan log suhu, receiving, dan tindakan korektif harus disimpan rapi secara kronologis?",
            options = listOf(
                "Untuk menambah tumpukan kertas di kantor",
                "Sebagai bukti kepatuhan (due diligence) saat audit internal/BPOM dan dasar analisis tren masalah dapur",
                "Agar bisa dibaca tamu di meja makan",
                "Untuk menggantikan fungsi termometer"
            ),
            correctIndex = 1,
            explanation = "Dalam audit, 'jika tidak tercatat, dianggap tidak dilakukan'. Dokumentasi membuktikan konsistensi pengendalian CCP dari waktu ke waktu.",
            foodSafetyPrinciple = "Food Safety Documentation & Audit Preparation"
        ),
        AssessmentQuestion(
            id = "l_post_10", level = CareerLevel.LEADER_COOK, testType = TestType.POST_TEST,
            format = QuestionFormat.IDENTIFY_HAZARD, domain = CompetencyDomain.HAZARD_ID,
            topicTag = "Allergen & Workflow", visualCue = "Meja Plating Sempit",
            prompt = "Stasiun dessert bersebelahan persis dengan stasiun gorengan kacang tanpa penyekat atau prosedur ganti alat. Risiko jangka panjang apa yang perlu diatasi Leader Cook?",
            options = listOf(
                "Dessert menjadi terasa hangat",
                "Risiko kontaminasi silang alergen kacang ke hidangan penutup yang sering dipesan anak-anak/tamu alergi",
                "Piring dessert lebih cepat habis",
                "Minyak goreng cepat berkurang"
            ),
            correctIndex = 1,
            explanation = "Desain workflow yang berdekatan tanpa pembatas fisik atau SOP ketat meningkatkan risiko kontak silang alergen secara terus-menerus.",
            foodSafetyPrinciple = "Kitchen Workflow & Allergen Risk Assessment"
        ),
        AssessmentQuestion(
            id = "l_post_11", level = CareerLevel.LEADER_COOK, testType = TestType.POST_TEST,
            format = QuestionFormat.TRUE_FALSE, domain = CompetencyDomain.FOOD_SAFETY,
            topicTag = "Remedial Training", visualCue = "Rencana Pembinaan Staf",
            prompt = "BENAR atau SALAH: Memberikan tugas remedial terarah pada topik yang lemah (misal simulasi chiller & FIFO) lebih efektif daripada hanya memberi hukuman denda tanpa pelatihan ulang.",
            options = listOf("BENAR", "SALAH"),
            correctIndex = 0,
            explanation = "BENAR. Remedial berbasis gap kompetensi mengatasi ketidaktahuan teknis staf sehingga kualitas kerja benar-benar meningkat.",
            foodSafetyPrinciple = "Competency Gap & Remedial Coaching"
        ),
        AssessmentQuestion(
            id = "l_post_12", level = CareerLevel.LEADER_COOK, testType = TestType.POST_TEST,
            format = QuestionFormat.MULTIPLE_CHOICE, domain = CompetencyDomain.DECISION_MAKING,
            topicTag = "Peak Hour Limited Staff", visualCue = "Dapur Sibuk Staf Terbatas",
            prompt = "Saat jam sibuk dengan staf berkurang 2 orang, langkah manajemen workflow manakah yang paling menjaga keamanan pangan sekaligus kecepatan layanan?",
            options = listOf(
                "Meminta semua orang tidak perlu memakai sarung tangan atau termometer",
                "Menata ulang tugas prioritas, fokus menjaga CCP masak & pemisahan mentah-matang, menyiapkan batch mise en place terkontrol, dan komunikasi jujur estimasi waktu ke FOH",
                "Membiarkan bahan mentah menumpuk di suhu ruang 4 jam agar cepat diambil",
                "Menggabungkan talenan ayam dan salad"
            ),
            correctIndex = 1,
            explanation = "Keterbatasan staf dikelola melalui penyederhanaan prioritas kerja dan koordinasi FOH, bukan dengan mengorbankan CCP maupun higiene dasar.",
            foodSafetyPrinciple = "Kitchen Workflow Management Under Pressure"
        ),
        AssessmentQuestion(
            id = "l_post_13", level = CareerLevel.LEADER_COOK, testType = TestType.POST_TEST,
            format = QuestionFormat.SEQUENCE_ORDER, domain = CompetencyDomain.HACCP,
            topicTag = "5-Why Root Cause", visualCue = "Analisis Masalah Cooling",
            prompt = "Urutkan alur penelusuran masalah 'Saus Basi di Chiller' dari gejala menuju akar masalah:",
            options = listOf(
                "Saus basi → Suhu chiller tetap 3°C → Wadah saus terlalu dalam (20 cm) → Tidak ada wadah dangkal & ice bath → Tambah wadah dangkal + latih 2-stage cooling",
                "Saus basi → Marahi Cook Helper → Ganti merek saus → Selesai"
            ),
            correctIndex = 0,
            sequenceTarget = listOf("Gejala: Saus Basi", "Cek Log: Chiller 3°C", "Temuan: Wadah 20cm", "Akar: Kurang wadah dangkal", "Solusi: Alat + Training"),
            explanation = "Penelusuran berlapis mengungkap bahwa masalahnya adalah ketiadaan wadah dangkal untuk pendinginan cepat, bukan sekadar kelalaian individu.",
            foodSafetyPrinciple = "Root Cause Analysis (5-Why)"
        ),
        AssessmentQuestion(
            id = "l_post_14", level = CareerLevel.LEADER_COOK, testType = TestType.POST_TEST,
            format = QuestionFormat.MULTIPLE_CHOICE, domain = CompetencyDomain.FOOD_SAFETY,
            topicTag = "Quality Assurance", visualCue = "Standar Penyajian Meja Pass",
            prompt = "Sebagai pengendali mutu (Quality Assurance) di meja pass, apa 4 hal yang wajib diperiksa Leader Cook dalam 5 detik sebelum piring keluar?",
            options = listOf(
                "Harga menu, warna baju tamu, cuaca luar, nama kurir",
                "Suhu & kematangan aman, kebersihan tepi piring, kesesuaian porsi/garnish resep, dan verifikasi bebas kontaminasi/alergen",
                "Berat piring kosong, merek piring, nomor meja saja",
                "Foto piring untuk media sosial"
            ),
            correctIndex = 1,
            explanation = "Pemeriksaan akhir di meja pass menggabungkan aspek keamanan pangan (suhu & alergen) dengan standar mutu visual dan porsi.",
            foodSafetyPrinciple = "Quality Assurance & Serving Control"
        ),
        AssessmentQuestion(
            id = "l_post_15", level = CareerLevel.LEADER_COOK, testType = TestType.POST_TEST,
            format = QuestionFormat.SCENARIO_DECISION, domain = CompetencyDomain.DECISION_MAKING,
            topicTag = "Continuous Improvement", visualCue = "Evaluasi Mingguan Tim",
            prompt = "Setelah 1 bulan menerapkan simulasi dapur dan briefing 5 menit, angka temuan kesalahan pelabelan turun dari 12 kasus menjadi 1 kasus. Langkah Continuous Improvement selanjutnya adalah:",
            options = listOf(
                "Hentikan briefing pagi karena tim sudah sempurna",
                "Apresiasi tim, pertahankan briefing singkat, dan fokuskan target perbaikan berikutnya ke area yang masih lemah (misal akurasi log cooling)",
                "Naikkan semua staf menjadi Leader Cook minggu depan",
                "Hapus semua checklist audit"
            ),
            correctIndex = 1,
            explanation = "Perbaikan berkelanjutan (Kaizen/Continuous Improvement) merayakan pencapaian tim sambil menjaga standar yang sudah baik dan meningkatkan area berikutnya.",
            foodSafetyPrinciple = "Continuous Improvement & Leadership"
        )
    )
}

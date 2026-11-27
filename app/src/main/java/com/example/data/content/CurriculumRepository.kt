package com.example.data.content

import com.example.data.model.BnspCompetencyMap
import com.example.data.model.BpomGuideline
import com.example.data.model.CareerLevel
import com.example.data.model.HaccpFlowStage
import com.example.data.model.KitchenObjectItem
import com.example.data.model.LearningTopic

object CurriculumRepository {

    val kitchenObjects: List<KitchenObjectItem> = listOf(
        KitchenObjectItem(
            id = "obj_cutting_board",
            name = "Talenan Kode Warna (Cutting Board)",
            category = "Peralatan Prep",
            visualType = "CUTTING_BOARD",
            colorBadge = "6 Warna Standar",
            functionDesc = "Memisahkan area pemotongan bahan mentah dan siap saji: Merah (daging merah mentah), Kuning (unggas mentah), Biru (seafood mentah), Hijau (sayur & buah), Putih (roti/dairy/RTE), Cokelat (daging matang).",
            whyMatters = "Bakteri patogen seperti Salmonella pada ayam mentah berpindah ke selada jika memotong keduanya di talenan yang sama tanpa dicuci dan disanitasi.",
            customerRisk = "Kontaminasi silang memicu keracunan pangan akut (diare, demam, muntah) karena makanan siap saji tidak dimasak lagi.",
            correctPractice = "Gunakan talenan sesuai warna, cuci dengan sabun + bilas + sanitizer setelah tiap pergantian bahan atau maksimal tiap 4 jam.",
            minLevel = CareerLevel.COOK_HELPER
        ),
        KitchenObjectItem(
            id = "obj_knife",
            name = "Pisau Dapur (Chef & Prep Knife)",
            category = "Peralatan Prep",
            visualType = "KNIFE",
            colorBadge = "Baja Tahan Karat",
            functionDesc = "Memotong bahan baku sesuai fungsi (pisau sayur, pisau daging mentah, pisau roti/RTE) dengan gagang anti-selip.",
            whyMatters = "Pisau yang tumpul memerlukan tekanan ekstra sehingga mudah terpeleset melukai jari, sementara pisau kotor menjadi vektor kontaminasi silang.",
            customerRisk = "Risiko kontaminasi fisik (plester/darah jika staf terluka) dan kontaminasi biologis antar bahan.",
            correctPractice = "Cuci & sanitasi pisau tiap pindah bahan, simpan di rak magnetik/sarung bersih (bukan direndam di bak air keruh), pegang gagang mantap dengan teknik cakar (claw grip).",
            minLevel = CareerLevel.COOK_HELPER
        ),
        KitchenObjectItem(
            id = "obj_gloves",
            name = "Sarung Tangan Food-Grade (Gloves)",
            category = "APD Kitchen",
            visualType = "GLOVES",
            colorBadge = "Biru Nitril",
            functionDesc = "Penghalang kontak tangan langsung dengan makanan siap saji (ready-to-eat) atau saat menangani bahan alergen/mentah.",
            whyMatters = "Sarung tangan berwarna biru mudah terlihat jika robek dan jatuh ke makanan (deteksi bahaya fisik). Namun sarung tangan tidak menggantikan cuci tangan!",
            customerRisk = "Memakai sarung tangan sama untuk ayam mentah lalu menyentuh garnish salad menyebabkan kontaminasi silang langsung.",
            correctPractice = "Cuci tangan 6 langkah sebelum memakai sarung tangan, ganti setiap pindah tugas/bahan, robek, atau menyentuh benda kotor.",
            minLevel = CareerLevel.COOK_HELPER
        ),
        KitchenObjectItem(
            id = "obj_apron",
            name = "Apron & Penutup Kepala (APD)",
            category = "APD Kitchen",
            visualType = "APRON",
            colorBadge = "Higiene Personal",
            functionDesc = "Melindungi pakaian dan makanan dari percikan bahan mentah, minyak panas, rambut rontok, atau debu pakaian luar.",
            whyMatters = "Baju luar membawa bakteri dari luar restoran; rambut dan keringat dapat jatuh ke dalam masakan jika tidak ditutup hairnet/topi koki.",
            customerRisk = "Bahaya fisik (rambut di piring tamu) dan kontaminasi mikroba yang merusak reputasi serta keamanan pangan.",
            correctPractice = "Lepas apron sebelum masuk toilet atau area sampah; kenakan apron bersih di area produksi dan pastikan seluruh rambut tertutup rapi.",
            minLevel = CareerLevel.COOK_HELPER
        ),
        KitchenObjectItem(
            id = "obj_thermometer",
            name = "Termometer Probe Digital",
            category = "Alat Ukur CCP",
            visualType = "THERMOMETER",
            colorBadge = "Kalibrasi 0°C",
            functionDesc = "Mengukur suhu inti (core temperature) bahan datang, pemasakan, pendinginan, dan holding secara objektif.",
            whyMatters = "Warna luar makanan bisa terlihat matang kecokelatan padahal bagian tengah ayam belum mencapai suhu aman (≥74°C/75°C).",
            customerRisk = "Bakteri di bagian dalam daging tetap hidup dan berkembang biak hingga dikonsumsi pelanggan.",
            correctPractice = "Bersihkan dan sanitasi probe dengan alcohol swab/sanitizer sebelum dan sesudah menusuk bagian paling tebal; kalibrasi berkala dengan metode es batu (0°C).",
            minLevel = CareerLevel.COOK_HELPER
        ),
        KitchenObjectItem(
            id = "obj_refrigerator",
            name = "Chiller / Refrigerator (0°C – 4°C)",
            category = "Penyimpanan Dingin",
            visualType = "REFRIGERATOR",
            colorBadge = "0°C – 4°C",
            functionDesc = "Menyimpan bahan segar dan makanan siap saji pada suhu dingin untuk memperlambat laju pertumbuhan bakteri.",
            whyMatters = "Penataan rak vertikal mencegah tetesan cairan (drip) dari daging/unggas mentah jatuh ke makanan siap saji.",
            customerRisk = "Jika ayam mentah ditaruh di rak atas, cairannya menetes ke salad atau kue di bawah dan memicu keracunan fatal.",
            correctPractice = "Urutan rak atas ke bawah: (1) Makanan Siap Saji/Matang, (2) Sayur & Buah, (3) Ikan/Seafood mentah, (4) Daging merah mentah, (5) Unggas mentah di paling bawah.",
            minLevel = CareerLevel.COOK_HELPER
        ),
        KitchenObjectItem(
            id = "obj_freezer",
            name = "Freezer (≤ -18°C)",
            category = "Penyimpanan Beku",
            visualType = "FREEZER",
            colorBadge = "≤ -18°C",
            functionDesc = "Membekukan bahan baku jangka panjang untuk menghentikan aktivitas mikroorganisme (bakteri masuk fase dorman).",
            whyMatters = "Membekukan makanan tidak membunuh semua bakteri! Saat di-thawing, bakteri aktif kembali jika suhu masuk Danger Zone.",
            customerRisk = "Freezer yang terlalu penuh menghambat sirkulasi udara dingin sehingga bahan di tengah melunak sebagian dan mengalami freezer burn.",
            correctPractice = "Jaga suhu ≤ -18°C, bungkus kedap udara, beri label tanggal masuk, dan lakukan thawing di chiller (0–4°C), bukan di suhu ruang.",
            minLevel = CareerLevel.COOK_HELPER
        ),
        KitchenObjectItem(
            id = "obj_container",
            name = "Wadah Pangan Tertutup (Food Container)",
            category = "Penyimpanan",
            visualType = "CONTAINER",
            colorBadge = "Food-Grade",
            functionDesc = "Menyimpan bahan kering, mise en place, atau produk setengah jadi dengan penutup rapat bertanda food-grade.",
            whyMatters = "Wadah terbuka atau bekas bahan kimia (seperti ember detergen) dapat melepaskan residu beracun atau mengundang hama.",
            customerRisk = "Kontaminasi kimia dari plastik non-food-grade serta kontaminasi fisik/serangga.",
            correctPractice = "Gunakan hanya wadah food-grade utuh (tidak retak), tutup rapat, dan jangan meletakkan wadah langsung di lantai (minimal 15 cm di atas lantai).",
            minLevel = CareerLevel.COOK_HELPER
        ),
        KitchenObjectItem(
            id = "obj_sanitizer",
            name = "Cairan Sanitizer & Detergen Dapur",
            category = "Sanitasi & Kimia",
            visualType = "SANITIZER",
            colorBadge = "Kontrol Kimia",
            functionDesc = "Detergen mengangkat kotoran & lemak (Cleaning), sedangkan Sanitizer menurunkan mikroba ke tingkat aman (Sanitizing).",
            whyMatters = "Sanitizer tidak bekerja efektif pada permukaan berminyak karena kotoran melindungi bakteri. Harus Cleaning dulu baru Sanitizing!",
            customerRisk = "Jika disimpan di dekat makanan atau tanpa label, sanitizer dapat tertuang ke saus/minuman (bahaya kimia serius).",
            correctPractice = "Simpan bahan kimia di lemari khusus terpisah jauh dari area makanan, beri label jelas, dan ukur konsentrasi sanitizer sesuai petunjuk.",
            minLevel = CareerLevel.COOK_HELPER
        ),
        KitchenObjectItem(
            id = "obj_raw_chicken",
            name = "Ayam Mentah (Raw Chicken)",
            category = "Bahan Berisiko Tinggi",
            visualType = "RAW_CHICKEN",
            colorBadge = "Talenan Kuning • 74°C+",
            functionDesc = "Protein unggas mentah yang sering membawa bakteri Salmonella dan Campylobacter secara alami.",
            whyMatters = "Unggas memerlukan suhu masak inti minimal 74°C–75°C dan pemisahan ketat dari seluruh bahan siap saji.",
            customerRisk = "Ayam setengah matang atau tetesannya pada lalapan merupakan penyebab utama gastroenteritis di restoran.",
            correctPractice = "Terima pada suhu ≤ 4°C (segar) atau beku keras, simpan di rak terbawah chiller dalam wadah tertutup, masak hingga suhu inti ≥ 74°C.",
            minLevel = CareerLevel.COOK_HELPER
        ),
        KitchenObjectItem(
            id = "obj_raw_meat",
            name = "Daging Merah Mentah (Raw Beef)",
            category = "Bahan Berisiko Tinggi",
            visualType = "RAW_MEAT",
            colorBadge = "Talenan Merah",
            functionDesc = "Daging sapi/kambing mentah yang berpotensi mengandung E. coli atau patogen permukaan selama pemotongan.",
            whyMatters = "Daging giling memiliki risiko lebih tinggi daripada potongan utuh karena bakteri permukaan tercampur ke bagian dalam saat digiling.",
            customerRisk = "Konsumsi daging giling kurang matang dapat menyebabkan infeksi E. coli serius.",
            correctPractice = "Gunakan talenan merah, simpan terpisah di bawah sayur dan di atas ayam, cek kesegaran warna/bau saat receiving.",
            minLevel = CareerLevel.COOK_HELPER
        ),
        KitchenObjectItem(
            id = "obj_seafood",
            name = "Seafood & Ikan Segar",
            category = "Bahan Alergen & Sensitif",
            visualType = "SEAFOOD",
            colorBadge = "Talenan Biru • Alergen",
            functionDesc = "Ikan, udang, dan kerang yang sangat cepat mengalami pembusukan serta termasuk kelompok alergen utama.",
            whyMatters = "Pada ikan tertentu (seperti tuna/tongkol), suhu penyimpanan yang naik memicu pembentukan racun histamin yang tidak hilang meski dimasak!",
            customerRisk = "Keracunan histamin (scombroid) dan reaksi anafilaksis berat pada tamu dengan alergi udang/kerang.",
            correctPractice = "Simpan di atas es serut dengan drainase atau chiller 0–2°C, pisahkan alat masak dari menu bebas alergen seafood.",
            minLevel = CareerLevel.COOK
        ),
        KitchenObjectItem(
            id = "obj_vegetables",
            name = "Sayuran & Buah Segar",
            category = "Produk Segar",
            visualType = "VEGETABLES",
            colorBadge = "Talenan Hijau",
            functionDesc = "Sayuran hijau, tomat, dan bahan salad yang sering disajikan mentah atau dimasak singkat.",
            whyMatters = "Sayuran tumbuh di tanah sehingga dapat membawa bakteri tanah, residu pestisida, atau serangga kecil.",
            customerRisk = "Kontaminasi E. coli atau residu kimia jika sayuran salad dicuci asal-asalan atau ditaruh di bawah daging mentah.",
            correctPractice = "Cuci di air mengalir bersih khusus sink sayur (atau food-grade produce wash), gunakan talenan hijau, simpan di rak chiller atas daging mentah.",
            minLevel = CareerLevel.COOK_HELPER
        ),
        KitchenObjectItem(
            id = "obj_cooked_food",
            name = "Makanan Matang / Siap Saji",
            category = "Produk Jadi",
            visualType = "COOKED_FOOD",
            colorBadge = "Hot ≥60°C / Cold ≤4°C",
            functionDesc = "Hidangan yang sudah melalui proses pemasakan sempurna atau siap dihidangkan tanpa pemanasan ulang.",
            whyMatters = "Setelah matang, tidak ada lagi tahap 'kill step' sebelum dimakan tamu, sehingga kebersihan alat saji dan suhu holding sangat krusial.",
            customerRisk = "Jika dibiarkan pada suhu ruang (5°C–60°C) lebih dari 2–4 jam, spora bakteri tumbuh cepat menghasilkan toksin.",
            correctPractice = "Pertahankan hot holding ≥ 60°C atau cold holding ≤ 4°C; lakukan pendinginan cepat (2-stage cooling) jika akan disimpan kembali.",
            minLevel = CareerLevel.COOK
        ),
        KitchenObjectItem(
            id = "obj_storage_rack",
            name = "Rak Penyimpanan (FIFO / FEFO)",
            category = "Gudang Kering",
            visualType = "STORAGE_RACK",
            colorBadge = "Min 15 cm dari Lantai",
            functionDesc = "Rak stainless/plastik food-grade untuk menata stok kering dengan jarak minimal 15 cm dari lantai dan 5 cm dari dinding.",
            whyMatters = "Memudahkan pembersihan kolong, mencegah kelembapan lantai merusak kemasan, dan mencegah jalur tikus/kecoa.",
            customerRisk = "Stok lama tertimbun di belakang hingga kedaluwarsa (expired) dan berjamur tanpa disadari kru.",
            correctPractice = "Terapkan FIFO (First In First Out) dan FEFO (First Expired First Out): produk terdekat kedaluwarsa ditaruh di baris depan.",
            minLevel = CareerLevel.COOK_HELPER
        ),
        KitchenObjectItem(
            id = "obj_food_label",
            name = "Label Identifikasi & Tanggal (Food Label)",
            category = "Traceability",
            visualType = "FOOD_LABEL",
            colorBadge = "Nama • Tgl • Exp • PIC",
            functionDesc = "Stiker informasi berisi nama bahan, tanggal prep/terima, batas pakai (use-by), alergen, dan inisial staf.",
            whyMatters = "Tanpa label, staf shift berikutnya tidak tahu kapan saus dibuat atau apakah bahan sudah melewati batas aman.",
            customerRisk = "Penggunaan bahan basi atau kebingungan alergen saat penyajian.",
            correctPractice = "Tempel label jelas di badan wadah (bukan hanya di tutup yang bisa tertukar), buang bahan yang melewati batas pakai atau tidak berlabel.",
            minLevel = CareerLevel.COOK_HELPER
        ),
        KitchenObjectItem(
            id = "obj_trash_bin",
            name = "Tempat Sampah Pedal Tertutup",
            category = "Sanitasi & Hama",
            visualType = "TRASH_BIN",
            colorBadge = "Injak Pedal • Tertutup",
            functionDesc = "Wadah limbah dapur berlapis plastik dengan tutup rapat yang dibuka memakai injakan kaki.",
            whyMatters = "Membuka tutup sampah dengan tangan akan langsung mengotori tangan staf; sampah terbuka menarik lalat, kecoa, dan tikus.",
            customerRisk = "Lalat membawa patogen dari sampah ke makanan siap saji di meja pass.",
            correctPractice = "Kosongkan sebelum penuh (maks 3/4 penuh), ikat rapat, buang ke TPS tertutup, dan cuci tangan setelah mengganti kantong sampah.",
            minLevel = CareerLevel.COOK_HELPER
        )
    )

    val learningTopics: List<LearningTopic> = listOf(
        // LEVEL 1 - COOK HELPER
        LearningTopic(
            id = "l1_hygiene_handwash",
            level = CareerLevel.COOK_HELPER,
            moduleCode = "MODUL A • FOOD SAFETY",
            title = "Personal Hygiene, Cuci Tangan 6 Langkah & APD",
            summary = "Tangan staf dan pakaian kerja adalah jalur perpindahan bakteri paling sering di dapur. Kebersihan pribadi adalah benteng pertahanan pertama.",
            whyItMatters = "Bakteri seperti Staphylococcus aureus hidup alami di kulit, hidung, dan rambut manusia. Jika masuk ke makanan yang didiamkan hangat, bakteri ini membentuk racun tahan panas.",
            howToDoIt = listOf(
                "1. Basahi tangan dengan air bersih mengalir & ambil sabun cair.",
                "2. Gosok telapak tangan secara merata.",
                "3. Gosok punggung tangan dan sela jari kiri & kanan.",
                "4. Gosok kedua telapak dan sela jari bagian dalam.",
                "5. Kunci jari-jari sisi dalam kedua tangan dan putar ibu jari bergantian.",
                "6. Usapkan ujung kuku pada telapak tangan, bilas bersih, keringkan dengan tisu sekali pakai (min. 20 detik total gosok)."
            ),
            riskIfWrong = "Staf yang langsung memegang garnish setelah menyentuh wajah atau ayam mentah bisa memicu keracunan massal tamu.",
            bpomOrSkkniRef = "Pedoman Higiene Sanitasi Pangan BPOM/Kemenkes & SKKNI Mengikuti Prosedur Kebersihan di Tempat Kerja"
        ),
        LearningTopic(
            id = "l1_cleaning_sanitizing",
            level = CareerLevel.COOK_HELPER,
            moduleCode = "MODUL A • FOOD SAFETY",
            title = "Sanitasi Dapur: Cleaning vs Sanitizing & Waste/Pest",
            summary = "Membersihkan (Cleaning) dan mensanitasi (Sanitizing) adalah dua tahap berurutan yang tidak boleh dibalik atau digabung asal-asalan.",
            whyItMatters = "Lemak dan sisa makanan menonaktifkan zat aktif sanitizer. Tanpa cleaning lebih dulu, bakteri bersembunyi di bawah lapisan kotoran.",
            howToDoIt = listOf(
                "Tahap 1 (Scrape & Pre-rinse): Buang sisa makanan ke tempat sampah pedal.",
                "Tahap 2 (Wash / Cleaning): Cuci dengan air hangat dan detergen food-grade untuk melarutkan minyak.",
                "Tahap 3 (Rinse): Bilas sisa sabun sampai kesat.",
                "Tahap 4 (Sanitize): Rendam/semprot sanitizer sesuai takaran & waktu kontak.",
                "Tahap 5 (Air Dry): Keringkan alami di rak bersih; hindari lap kain kotor."
            ),
            riskIfWrong = "Meja prep tampak mengilap tetapi masih dipenuhi biofilm bakteri, sementara sampah terbuka mengundang lalat dan kecoa.",
            bpomOrSkkniRef = "CPPOB BPOM — Higiene Sanitasi Peralatan & Pengendalian Hama"
        ),
        LearningTopic(
            id = "l1_storage_fifo_receiving",
            level = CareerLevel.COOK_HELPER,
            moduleCode = "MODUL A • FOOD SAFETY",
            title = "Food Receiving, Labeling, Basic Storage, FIFO & FEFO",
            summary = "Keamanan pangan dimulai sejak gerbang penerimaan (receiving) hingga penataan di chiller, freezer, dan gudang kering.",
            whyItMatters = "Bahan baku yang sudah rusak atau salah suhu saat datang tidak bisa 'disembuhkan' oleh kulkas. Tanpa FIFO/FEFO, bahan lama membusuk di belakang rak.",
            howToDoIt = listOf(
                "Receiving: Cek suhu bahan dingin (≤4°C) dan beku (≤-18°C), cek kemasan utuh, bau segar, dan masa kedaluwarsa.",
                "Labeling: Tempel stiker nama barang, tanggal terima/prep, tanggal batas pakai, dan inisial.",
                "FIFO (First In First Out): Barang yang datang lebih dulu diletakkan di depan untuk dipakai lebih awal.",
                "FEFO (First Expired First Out): Barang dengan tanggal kedaluwarsa paling dekat wajib dipakai pertama.",
                "Zonasi Chiller: Makanan siap saji di rak atas; unggas mentah di rak paling bawah dalam wadah tertutup."
            ),
            riskIfWrong = "Tetesan darah ayam menetes ke sayuran salad atau bahan expired terpakai saat shift sibuk.",
            bpomOrSkkniRef = "BPOM Pedoman Keamanan Bahan Baku, Pelabelan & Penyimpanan Pangan"
        ),
        LearningTopic(
            id = "l1_cross_contam_safety",
            level = CareerLevel.COOK_HELPER,
            moduleCode = "MODUL A • FOOD SAFETY",
            title = "Kontaminasi Silang, Dasar Suhu, Pisau & Alat Dapur",
            summary = "Memahami 3 jenis bahaya pangan (Biologis, Kimia, Fisik), Danger Zone (5°C–60°C), dan keselamatan kerja dasar di dapur.",
            whyItMatters = "Kontaminasi silang adalah perpindahan mikroba/alergen dari bahan mentah atau alat kotor ke makanan matang. Keselamatan pisau mencegah luka dan kontaminasi darah.",
            howToDoIt = listOf(
                "Pisahkan total peralatan bahan mentah dan bahan matang/siap saji (kode warna talenan).",
                "Kenali Zona Bahaya Suhu (5°C – 60°C): bakteri berkembang biak sangat cepat di rentang ini.",
                "Teknik Pisau Aman: Gunakan talenan tidak licin (beri alas lembap), posisi jari mencakar (claw grip), dan bawa pisau menghadap ke bawah di samping badan.",
                "Pastikan kabel alat dapur kering dan pelindung mesin terpasang sebelum menyalakan mixer/slicer."
            ),
            riskIfWrong = "Kecelakaan kerja (luka iris) serta makanan terkontaminasi bakteri patogen atau serpihan benda asing.",
            bpomOrSkkniRef = "SKKNI Keselamatan Kerja Dapur & Prinsip Dasar FAT TOM / HACCP Awareness"
        ),

        // LEVEL 2 - COOK
        LearningTopic(
            id = "l2_haccp_ccp",
            level = CareerLevel.COOK,
            moduleCode = "MODUL B • HACCP",
            title = "7 Prinsip HACCP, Identifikasi Bahaya & Pengendalian CCP",
            summary = "HACCP adalah sistem pencegahan proaktif untuk mengendalikan bahaya biologis, kimia, dan fisik pada titik kendali kritis (CCP).",
            whyItMatters = "Cook tidak cukup hanya memasak enak; Cook bertanggung jawab memastikan setiap porsi melewati titik kritis keamanan pangan (misal suhu inti ≥74°C).",
            howToDoIt = listOf(
                "1. Analisis Bahaya (Biologis: Salmonella; Kimia: sanitizer/histamin; Fisik: pecahan kaca/logam).",
                "2. Tentukan CCP (tahap di mana kontrol mutlak mencegah/menghilangkan bahaya).",
                "3. Tetapkan Batas Kritis terukur (contoh: ayam ≥74°C selama ≥15 detik).",
                "4. Lakukan Monitoring nyata dengan termometer probe terkalibrasi.",
                "5. Jalankan Corrective Action segera jika menyimpang (lanjut masak, hold, atau discard)."
            ),
            riskIfWrong = "Daging tampak matang di luar padahal bagian tengah masih 58°C sehingga patogen bertahan hidup.",
            bpomOrSkkniRef = "Codex Alimentarius HACCP (CXC 1-1969) & CPPOB BPOM"
        ),
        LearningTopic(
            id = "l2_thermal_control",
            level = CareerLevel.COOK,
            moduleCode = "MODUL C • FAT TOM & SUHU",
            title = "Cooking, Two-Stage Cooling, Reheating, Thawing & Holding",
            summary = "Mengelola waktu dan suhu (dua huruf 'T' terpenting dalam FAT TOM) di seluruh siklus produksi panas dan dingin.",
            whyItMatters = "Kesalahan paling sering di dapur komersial adalah mencairkan daging di meja dapur dan mendinginkan sup panas dalam panci besar bertutup rapat.",
            howToDoIt = listOf(
                "Thawing Aman: Di chiller (0–4°C), di bawah air dingin mengalir (≤21°C maks 2 jam), atau langsung dimasak sebagai bagian proses.",
                "Two-Stage Cooling: Turunkan suhu dari 60°C ke 21°C dalam maks 2 jam, lalu dari 21°C ke ≤4°C dalam maks 4 jam (gunakan ice bath / wadah dangkal).",
                "Reheating: Panaskan ulang cepat hingga suhu inti ≥74°C dalam waktu ≤2 jam; hanya boleh dilakukan 1 kali.",
                "Holding: Hot holding wajib ≥60°C; Cold holding wajib ≤4°C."
            ),
            riskIfWrong = "Panci sup besar yang dibiarkan hangat semalaman menumbuhkan spora Clostridium perfringens yang tahan panas.",
            bpomOrSkkniRef = "Pedoman Keamanan Pangan Siap Saji BPOM & Aplikasi FAT TOM"
        ),
        LearningTopic(
            id = "l2_mise_recipe_allergen",
            level = CareerLevel.COOK,
            moduleCode = "MODUL A+ • PRODUKSI",
            title = "Mise en Place, Konsistensi Resep, Portion Control & Alergen",
            summary = "Standar produksi mencakup akurasi gramasi, konsistensi mutu, kontrol food waste, traceability batch, dan pencegahan kontak silang alergen.",
            whyItMatters = "Satu tetes saus tiram atau minyak kacang pada wajan yang tidak dicuci bersih dapat memicu reaksi anafilaksis pada pelanggan alergi.",
            howToDoIt = listOf(
                "Siapkan mise en place dalam jumlah terukur dan wadah dingin tertutup agar tidak terlalu lama di suhu ruang.",
                "Gunakan sendok takar/timbangan sesuai resep standar demi konsistensi rasa dan kontrol porsi.",
                "Catat batch bahan dan label alergen (susu, telur, ikan, krustasea/udang, kacang tanah, tree nuts, gandum/gluten, kedelai).",
                "Untuk pesanan bebas alergen: cuci-sanitasi alat bersih atau gunakan set alat khusus yang terpisah."
            ),
            riskIfWrong = "Porsi tidak seragam, pemborosan biaya bahan (food waste), atau reaksi alergi berat pada pelanggan.",
            bpomOrSkkniRef = "Ketentuan Informasi Alergen BPOM & SKKNI Menyiapkan/Memasak Hidangan"
        ),

        // LEVEL 3 - LEADER COOK
        LearningTopic(
            id = "l3_supervisory_haccp",
            level = CareerLevel.LEADER_COOK,
            moduleCode = "MODUL B+ • KEPEMIMPINAN",
            title = "Supervisi HACCP, Manajemen Batas Kritis & Corrective Action",
            summary = "Leader Cook memastikan sistem HACCP benar-benar berjalan di lapangan saat peak hour, bukan sekadar catatan di atas kertas.",
            whyItMatters = "Banyak kegagalan food safety terjadi saat jam sibuk ketika staf tergoda memotong prosedur demi kecepatan saji.",
            howToDoIt = listOf(
                "Lakukan verifikasi berkala terhadap log suhu chiller, cooking, dan holding.",
                "Saat CCP gagal: segera hentikan distribusi (Hold), nilai risiko produk, putuskan re-process jika aman atau Discard jika melewati batas waktu/toksin.",
                "Validasi efektivitas prosedur dan kalibrasi alat ukur secara terjadwal.",
                "Terapkan dokumentasi jujur (data integrity) tanpa manipulasi angka log."
            ),
            riskIfWrong = "Penyimpangan berulang tidak terdeteksi hingga menimbulkan keluhan massal dan sanksi penutupan operasional.",
            bpomOrSkkniRef = "Pengawasan Keamanan Pangan & Prinsip Verifikasi/Dokumentasi HACCP"
        ),
        LearningTopic(
            id = "l3_audit_bpom_recall",
            level = CareerLevel.LEADER_COOK,
            moduleCode = "MODUL A+ • REGULASI",
            title = "Inspeksi Internal, Kepatuhan BPOM, Traceability & Incident",
            summary = "Menyiapkan dapur siap inspeksi setiap hari, mengelola penelusuran batch, menangani keluhan pangan, hingga melakukan Root Cause Analysis.",
            whyItMatters = "Jika ada laporan dugaan foodborne illness, Leader Cook harus mampu melacak batch bahan baku, mengisolasi sisa produk, dan menemukan akar masalahnya.",
            howToDoIt = listOf(
                "Laksanakan audit internal harian: cek higiene staf, sanitasi area, suhu, label FIFO/FEFO, dan pest control.",
                "Incident Management: Catat kronologi keluhan tamu, simpan sampel produk (retain sample) bila ada, dan eskalasi ke manajemen.",
                "Traceability & Recall: Identifikasi kode batch/supplier jika terjadi penarikan produk dari pemasok.",
                "Root Cause Analysis (5 Why): Cari akar kegagalan (apakah pelatihan, alat rusak, atau alur kerja sempit), lalu buat Action Plan perbaikan."
            ),
            riskIfWrong = "Temuan audit berulang, risiko hukum/regulasi BPOM & Dinas Kesehatan, serta hilangnya kepercayaan publik.",
            bpomOrSkkniRef = "BPOM Pengawasan Keamanan Pangan, Penelusuran (Traceability) & Kesiapsiagaan Insiden"
        ),
        LearningTopic(
            id = "l3_coaching_workflow",
            level = CareerLevel.LEADER_COOK,
            moduleCode = "MODUL KEPEMIMPINAN TIM",
            title = "Shift Briefing, Coaching Staf, Asesmen Kompetensi & QA",
            summary = "Membangun budaya keamanan pangan (Food Safety Culture) melalui briefing singkat, observasi praktik, dan pembinaan konstruktif.",
            whyItMatters = "SOP terbaik pun gagal jika Cook Helper tidak mengerti 'mengapa' aturan dibuat. Leader Cook melatih tim dengan empati namun tegas pada standar.",
            howToDoIt = listOf(
                "Pimpin Shift Briefing 5 menit: bahas menu fokus, alergen hari ini, kesiapan APD, dan target suhu.",
                "Lakukan coaching di tempat (on-the-spot): koreksi teknik tanpa mempermalukan staf, jelaskan alasan risikonya.",
                "Nilai kompetensi berbasis observasi menyeluruh: Knowledge, Skill, Attitude, Compliance, Accuracy, Consistency.",
                "Atur alur kerja (workflow) dan pembagian stasiun agar tidak terjadi penumpukan saat peak hour."
            ),
            riskIfWrong = "Tingkat kesalahan staf tinggi, konflik antartim saat jam sibuk, dan food cost membengkak akibat salah prep.",
            bpomOrSkkniRef = "SKKNI Pengawasan Mutu & Pembinaan SDM Operasional Dapur"
        )
    )

    val haccpPrinciples: List<Pair<String, String>> = listOf(
        "1. Analisis Bahaya (Hazard Analysis)" to "Mengidentifikasi potensi bahaya Biologis, Kimia, dan Fisik di setiap tahap proses serta menentukan tindakan pencegahannya.",
        "2. Penentuan CCP (Critical Control Points)" to "Menentukan titik atau langkah di mana pengendalian mutlak diperlukan untuk mencegah atau menghilangkan bahaya ke tingkat aman.",
        "3. Penetapan Batas Kritis (Critical Limits)" to "Menetapkan nilai terukur yang membedakan kondisi aman dan tidak aman (misalnya suhu inti ≥74°C, suhu chiller ≤4°C, waktu cooling maks 2 jam).",
        "4. Prosedur Pemantauan (Monitoring)" to "Menetapkan cara, alat, frekuensi, dan penanggung jawab pengawasan CCP agar penyimpangan cepat terdeteksi.",
        "5. Tindakan Korektif (Corrective Actions)" to "Menentukan langkah langsung bila batas kritis terlampaui: tahan produk, perbaiki proses, masak ulang bila diizinkan, atau buang produk.",
        "6. Prosedur Verifikasi (Verification)" to "Memastikan sistem HACCP berjalan efektif melalui kalibrasi termometer, audit internal, dan review catatan log.",
        "7. Dokumentasi & Pencatatan (Record Keeping)" to "Menyimpan bukti catatan penerimaan, suhu, kalibrasi, dan tindakan korektif untuk penelusuran (traceability) dan audit."
    )

    val haccpFlowStages: List<HaccpFlowStage> = listOf(
        HaccpFlowStage(
            stepOrder = 1,
            id = "stage_receiving",
            stageName = "1. Receiving (Penerimaan)",
            biologicalHazard = "Pertumbuhan bakteri patogen pada daging/unggas/ikan jika suhu truk pengirim terlalu hangat (>5°C).",
            chemicalHazard = "Residu pestisida pada sayur atau terbentuknya toksin histamin pada ikan scombroid akibat suhu naik.",
            physicalHazard = "Karton basah/robek, staples, pecahan kaca, atau serpihan kayu palet yang menempel di kemasan.",
            crossContamRisk = "Bahan mentah dan produk siap saji diletakkan dalam satu keranjang pengantar tanpa pemisah.",
            controlMeasure = "Inspeksi visual, cek suhu inti bahan segar/beku, tolak kemasan rusak/kedaluwarsa, periksa sertifikat/reputasi pemasok.",
            isCcp = false,
            ccpReason = "Umumnya menjadi Titik Kendali Prasyarat (PRP/OPRP) karena bahaya patogen daging mentah masih akan dikendalikan di tahap Cooking; KECUALI untuk bahan siap konsumsi tanpa masak (seperti tiram mentah atau ikan berisiko histamin yang tidak hilang saat dimasak).",
            criticalLimit = "Bahan dingin ≤ 4°C; bahan beku ≤ -18°C (keras tanpa tanda cair ulang); kemasan utuh & bersih.",
            monitoringProcedure = "Cek suhu menggunakan termometer terkalibrasi setiap kedatangan dan catat di Log Receiving.",
            correctiveAction = "Tolak pengiriman yang suhunya melewati batas, berbau busuk, atau kemasannya rusak/bocor; lapor ke purchasing."
        ),
        HaccpFlowStage(
            stepOrder = 2,
            id = "stage_storage",
            stageName = "2. Storage (Penyimpanan)",
            biologicalHazard = "Perkembangbiakan bakteri (Listeria, Salmonella) jika suhu chiller >4°C atau terlalu lama disimpan.",
            chemicalHazard = "Kontaminasi uap atau tumpahan cairan pembersih jika bahan kimia ditaruh berdekatan dengan bahan pangan.",
            physicalHazard = "Debu, serpihan langit-langit, atau hama (kecoa/tikus) bila wadah tidak tertutup atau menempel di lantai.",
            crossContamRisk = "Tetesan darah unggas/daging mentah di rak atas mengenai bahan siap saji di rak bawah.",
            controlMeasure = "Zonasi chiller vertikal (RTE di atas, unggas mentah paling bawah), wadah tertutup rapat berlabel FIFO/FEFO, rak min. 15 cm dari lantai.",
            isCcp = false,
            ccpReason = "Merupakan Program Prasyarat Operasional (OPRP) penting untuk menahan pertumbuhan mikroba; bukan satu-satunya tahap eliminasi patogen (kecuali untuk penyimpanan produk siap saji berisiko tinggi).",
            criticalLimit = "Chiller 0°C – 4°C; Freezer ≤ -18°C; Gudang kering 10°C – 21°C dan kering.",
            monitoringProcedure = "Catat suhu chiller/freezer minimal 2–3 kali per shift; audit label tanggal & FIFO tiap pagi.",
            correctiveAction = "Pindahkan bahan ke chiller cadangan jika suhu >4°C; evaluasi lama paparan; buang bahan yang melewati masa pakai atau terkontaminasi tetesan mentah."
        ),
        HaccpFlowStage(
            stepOrder = 3,
            id = "stage_preparation",
            stageName = "3. Preparation (Persiapan)",
            biologicalHazard = "Bakteri berkembang biak selama thawing di suhu ruang atau saat mise en place terlalu lama di luar chiller.",
            chemicalHazard = "Residu sanitizer berlebih di meja/talenan yang tidak kering atau salah pengenceran, serta kontak silang alergen.",
            physicalHazard = "Rambut, potongan kuku, plester, serpihan plastik pembungkus, atau serpihan logam dari slicer.",
            crossContamRisk = "Pemakaian talenan dan pisau yang sama untuk ayam mentah dan sayuran garnish tanpa cuci-sanitasi.",
            controlMeasure = "Thawing di chiller 0–4°C, pisahkan talenan/pisau kode warna, cuci tangan 6 langkah, batch prep kecil agar waktu di suhu ruang <2 jam.",
            isCcp = false,
            ccpReason = "Dikendalikan lewat SOP Higiene & Sanitasi (OPRP). Bahaya biologis pada bahan yang akan dimasak masih melewati tahap kill step Cooking, namun untuk salad mentah tahap ini sangat krusial.",
            criticalLimit = "Suhu bahan selama prep di suhu ruang maks ≤ 2 jam; alat bersih tersanitasi; tidak ada kontak silang alergen.",
            monitoringProcedure = "Observasi penggunaan kode warna talenan, waktu mulai-selesai prep pada label, dan kondisi APD kru.",
            correctiveAction = "Ganti alat & sanitasi ulang bila terjadi kontak silang; buang bahan siap saji yang terkena cairan mentah; kembalikan bahan prep ke chiller."
        ),
        HaccpFlowStage(
            stepOrder = 4,
            id = "stage_cooking",
            stageName = "4. Cooking (Pemasakan)",
            biologicalHazard = "Bertahan hidupnya patogen vegetatif seperti Salmonella, E. coli, dan Campylobacter jika bagian tengah masakan kurang panas.",
            chemicalHazard = "Minyak goreng teroksidasi berlebih (rusak/berasap) atau residu pembersih panggangan yang belum dibilas.",
            physicalHazard = "Benda asing jatuh dari atas kompor (serpihan baut kap exhaust, perhiasan staf).",
            crossContamRisk = "Menggunakan penjepit (tongs) yang dipakai menaruh ayam mentah untuk mengangkat ayam matang.",
            controlMeasure = "Masak hingga suhu inti aman tercapai selama waktu tahan yang sesuai; pisahkan alat untuk bahan mentah dan matang.",
            isCcp = true,
            ccpReason = "YA — CCP UTAMA! Berdasarkan analisis bahaya, Cooking adalah titik kendali kritis terakhir yang dirancang khusus untuk membunuh mikroorganisme patogen vegetatif hingga tingkat aman.",
            criticalLimit = "Unggas & daging giling/reheating: suhu inti ≥ 74°C selama ≥ 15 detik; potongan daging utuh/ikan: ≥ 63°C selama ≥ 15 detik.",
            monitoringProcedure = "Tusuk bagian paling tebal produk menggunakan termometer probe digital yang telah disanitasi pada setiap batch.",
            correctiveAction = "Jangan sajikan! Lanjutkan proses pemasakan hingga mencapai suhu batas kritis; jika tongs mentah menyentuh produk matang, masak ulang jika aman atau buang bila tidak memungkinkan."
        ),
        HaccpFlowStage(
            stepOrder = 5,
            id = "stage_holding",
            stageName = "5. Holding (Penyimpanan Sementara)",
            biologicalHazard = "Pertumbuhan cepat bakteri pembentuk spora (Bacillus cereus, Clostridium perfringens) jika suhu masuk Danger Zone (5°C–60°C).",
            chemicalHazard = "Reaksi asam makanan (misal saus tomat) jika disimpan dalam wadah logam non-food-grade/aluminium tipis terlalu lama.",
            physicalHazard = "Serangga atau debu masuk ke bain-marie/chafing dish yang tidak bertutup.",
            crossContamRisk = "Menambah/mencampur batch masakan baru ke dalam wadah batch lama yang sudah dipanaskan berjam-jam.",
            controlMeasure = "Pertahankan Hot Holding ≥ 60°C atau Cold Holding ≤ 4°C; gunakan wadah dangkal tertutup dan jangan mencampur batch lama dengan baru.",
            isCcp = true,
            ccpReason = "YA — CCP! Setelah tahap masak, spora bakteri tertentu yang tahan panas dapat berkecambah dan menghasilkan toksin bila makanan dibiarkan di suhu 5°C–60°C.",
            criticalLimit = "Hot holding ≥ 60°C; Cold holding ≤ 4°C; batas waktu maksimum bila tanpa kontrol suhu ketat sesuai prosedur terverifikasi (umumnya ≤ 2–4 jam lalu buang).",
            monitoringProcedure = "Ukur dan catat suhu makanan di meja holding setiap 2 jam menggunakan termometer probe bersih.",
            correctiveAction = "Jika < 60°C dan baru berlangsung < 2 jam: lakukan rapid reheating ≥ 74°C (1x saja). Jika sudah > 2–4 jam atau tidak diketahui waktunya: BUANG produk (Discard)!"
        ),
        HaccpFlowStage(
            stepOrder = 6,
            id = "stage_serving",
            stageName = "6. Serving (Penyajian)",
            biologicalHazard = "Kontaminasi tangan kosong (bare-hand contact) staf pada garnish/makanan siap santap atau peralatan saji yang kotor.",
            chemicalHazard = "Salah menyajikan menu yang mengandung alergen akibat miskomunikasi order atau label garnish.",
            physicalHazard = "Pecahan piring/gelas retak, tusuk gigi tersembunyi, atau rambut di tepi piring.",
            crossContamRisk = "Menyentuh permukaan dalam piring/bibir gelas dengan ibu jari saat mengantar hidangan.",
            controlMeasure = "Gunakan penjepit/sendok saji/sarung tangan bersih (no bare-hand contact), cek kebersihan & keutuhan piring, verifikasi catatan alergi order.",
            isCcp = false,
            ccpReason = "Dikendalikan melalui SOP Pelayanan & Verifikasi Order (OPRP). Namun pada hidangan khusus tamu dengan alergi berat, pengecekan akhir menjadi kendali kritis komunikasi.",
            criticalLimit = "Tidak ada kontak tangan langsung ke makanan siap saji; piring utuh bersih; label/tanda khusus alergen terverifikasi.",
            monitoringProcedure = "Inspeksi visual oleh Leader Cook / expediter di meja pass sebelum hidangan dibawa ke tamu.",
            correctiveAction = "Tahan piring jika terdapat cacat visual, dugaan kontaminasi alergen, atau sentuhan tangan kosong; buat ulang pesanan baru (remake)."
        )
    )

    val bnspCompetencyMaps: List<BnspCompetencyMap> = listOf(
        BnspCompetencyMap(
            level = CareerLevel.COOK_HELPER,
            unitTitle = "Kerangka SKKNI: Higiene Sanitasi, Keselamatan Kerja & Persiapan Dasar Bahan Makanan",
            skkniContext = "Mengacu pada prinsip kompetensi kerja Sektor Penyediaan Makanan & Minuman (Jasa Boga / Bidang Tata Boga). Aplikasi ini adalah sarana belajar & pra-asesmen internal, bukan sertifikasi resmi BNSP.",
            elements = listOf(
                "Menerapkan prosedur higiene personal dan penggunaan APD dapur",
                "Melaksanakan pembersihan dan sanitasi area kerja serta peralatan",
                "Menerima, melabeli, dan menyimpan bahan pangan sesuai FIFO/FEFO serta mencegah kontaminasi silang"
            ),
            performanceCriteria = listOf(
                "Mencuci tangan 6 langkah sesuai urutan sebelum menangani bahan pangan dan setelah menyentuh sumber kontaminasi",
                "Memisahkan bahan mentah dan siap saji menggunakan kode warna talenan dan zonasi chiller yang tepat",
                "Melaksanakan pengecekan suhu, kelayakan fisik, dan penataan FIFO/FEFO saat penerimaan dan penyimpanan"
            ),
            requiredKnowledge = listOf(
                "Prinsip dasar Food Safety, 3 jenis bahaya pangan (Biologis, Kimia, Fisik), dan pengenalan FAT TOM",
                "Perbedaan Cleaning vs Sanitizing serta rentang suhu Danger Zone (5°C–60°C)",
                "Aturan dasar FIFO, FEFO, dan keselamatan pisau/alat listrik dapur"
            ),
            requiredSkills = listOf(
                "Praktik cuci tangan 6 langkah, pemakaian APD tepat, dan pengisian label bahan makanan",
                "Sortasi bahan layak vs rusak serta penataan rak chiller & gudang kering"
            ),
            workAttitude = listOf(
                "Disiplin, jujur melaporkan bahan yang rusak, teliti, dan peduli kebersihan tanpa menunggu diawasi"
            ),
            evidenceTypes = listOf(
                "Observasi Praktik Langsung",
                "Simulasi Interaktif (Cuci Tangan, Chiller, FIFO)",
                "Pertanyaan Lisan / Tertulis (Pre-Test & Post-Test)",
                "Penilaian Hasil Kerja (Kerapian Stasiun & Label)"
            )
        ),
        BnspCompetencyMap(
            level = CareerLevel.COOK,
            unitTitle = "Kerangka SKKNI: Pengolahan Makanan Aman, Pengendalian Proses & Penerapan HACCP",
            skkniContext = "Mengacu pada kompetensi pelaksanaan produksi makanan standar restoran dan implementasi HACCP operasional. Bukan pengganti asesmen resmi LSP/BNSP.",
            elements = listOf(
                "Menyiapkan mise en place dan mengendalikan bahan alergen sesuai standar resep",
                "Melaksanakan pengolahan pangan dengan pengendalian titik kritis (CCP) suhu dan waktu",
                "Menerapkan pendinginan, pemanasan ulang, dan holding sesuai batas kritis HACCP"
            ),
            performanceCriteria = listOf(
                "Melakukan thawing dengan metode aman tanpa memaparkan bahan di suhu ruang >2 jam",
                "Mengukur suhu inti masakan menggunakan termometer probe terkalibrasi hingga mencapai batas kritis (misal ≥74°C untuk unggas)",
                "Mengambil keputusan korektif (lanjut masak, hold, atau buang) bila terjadi penyimpangan suhu atau kontaminasi silang"
            ),
            requiredKnowledge = listOf(
                "7 Prinsip HACCP dan penentuan CCP vs tahap prasyarat (PRP/OPRP)",
                "Aplikasi FAT TOM dalam proses cooling 2 tahap, reheating, hot/cold holding",
                "Manajemen alergen utama, traceability batch, porsi standar, dan food waste control"
            ),
            requiredSkills = listOf(
                "Eksekusi resep konsisten saat jam sibuk (peak hour) tanpa melanggar prosedur keamanan pangan",
                "Penggunaan alat ukur suhu dan pencatatan log monitoring produksi secara akurat"
            ),
            workAttitude = listOf(
                "Cermat, taat SOP meskipun di bawah tekanan waktu, dan bertanggung jawab atas keamanan hidangan"
            ),
            evidenceTypes = listOf(
                "Observasi Praktik Memasak & Pengukuran Suhu",
                "Simulasi Pengambilan Keputusan Saat Peak Hour",
                "Tes Tertulis Analisis Bahaya & CCP",
                "Penilaian Konsistensi Produk & Log Produksi"
            )
        ),
        BnspCompetencyMap(
            level = CareerLevel.LEADER_COOK,
            unitTitle = "Kerangka SKKNI: Supervisi Keamanan Pangan, Audit Internal & Pembinaan Tim Dapur",
            skkniContext = "Mengacu pada kompetensi penyeliaan operasional dapur, pengendalian mutu, kepatuhan regulasi BPOM, dan pembinaan kompetensi tim.",
            elements = listOf(
                "Melakukan supervisi sistem HACCP, verifikasi log, dan kepemimpinan tindakan korektif",
                "Melaksanakan inspeksi dapur internal, kesiapan kepatuhan BPOM, dan penanganan insiden/keluhan",
                "Memimpin shift briefing, coaching staf, dan evaluasi kompetensi berbasis bukti"
            ),
            performanceCriteria = listOf(
                "Mendeteksi ketidaksesuaian log suhu atau pelanggaran SOP tim dan segera menetapkan tindakan korektif serta root cause analysis",
                "Menangani laporan dugaan keracunan pangan atau paparan alergen sesuai protokol penelusuran (traceability) dan penahanan produk",
                "Melaksanakan coaching dan penilaian kompetensi Cook Helper/Cook berdasarkan knowledge, skill, attitude, dan observasi"
            ),
            requiredKnowledge = listOf(
                "Verifikasi & validasi HACCP, manajemen batas kritis, dan analisis akar masalah (5 Why / Fishbone)",
                "Prinsip pengawasan keamanan pangan BPOM, penarikan produk (recall), dan dokumentasi audit",
                "Prinsip kepemimpinan dapur, manajemen alur kerja, food cost control, dan teknik coaching"
            ),
            requiredSkills = listOf(
                "Melakukan audit internal menyeluruh, menyusun corrective action plan, dan memandu shift briefing efektif",
                "Mengambil keputusan taktis saat peak hour dengan keterbatasan staf tanpa mengorbankan food safety"
            ),
            workAttitude = listOf(
                "Tegas namun suportif, objektif, berintegritas terhadap data catatan, dan menjadi teladan budaya keamanan pangan"
            ),
            evidenceTypes = listOf(
                "Observasi Kepemimpinan Briefing & Inspeksi Dapur",
                "Simulasi Penanganan Krisis & Audit Temuan",
                "Studi Kasus Root Cause Analysis & Coaching",
                "Portofolio Log Verifikasi & Rencana Perbaikan"
            )
        )
    )

    val bpomGuidelines: List<BpomGuideline> = listOf(
        BpomGuideline(
            id = "bpom_hygiene",
            title = "Higiene Personal & Sanitasi Sarana Produksi",
            pillar = "Higiene & Sanitasi Pangan",
            keyRequirement = "Penjamah pangan harus sehat, memakai APD bersih, mencuci tangan di fasilitas khusus dengan air mengalir dan sabun, serta menjaga peralatan tetap bersih dan tersanitasi.",
            practicalExample = "Staf yang batuk/flu berat atau memiliki luka terbuka tidak ditugaskan menangani makanan siap saji secara langsung tanpa penutup luka kedap air dan sarung tangan.",
            sourceReference = "Pedoman Cara Produksi Pangan Olahan yang Baik / Pangan Siap Saji (BPOM & Kemenkes RI)",
            statusNote = "Selalu rujuk peraturan BPOM dan Permenkes terbaru terkait Higiene Sanitasi Pangan Siap Saji di instansi Anda."
        ),
        BpomGuideline(
            id = "bpom_contam",
            title = "Pencegahan Kontaminasi & Keamanan Bahan Baku",
            pillar = "Pencegahan Kontaminasi",
            keyRequirement = "Bahan baku wajib berasal dari sumber terpercaya, bebas cemaran biologis, kimia, dan fisik, serta dipisahkan antara bahan mentah dan produk matang.",
            practicalExample = "Penerimaan bahan segar disertai pemeriksaan suhu, warna, bau, kemasan utuh, dan penyimpanan terpisah dari bahan kimia pembersih.",
            sourceReference = "Prinsip Keamanan Pangan & Pencegahan Cemaran Pangan BPOM RI",
            statusNote = "Materi ini merupakan ringkasan edukatif dan tidak menggantikan inspeksi resmi pengawas pangan."
        ),
        BpomGuideline(
            id = "bpom_handling_storage",
            title = "Penanganan, Penyimpanan & Pengendalian Suhu",
            pillar = "Penanganan & Penyimpanan",
            keyRequirement = "Pangan mudah rusak disimpan di suhu dingin (≤4°C) atau beku (≤-18°C), ditata dengan prinsip FIFO/FEFO, dan dihindarkan dari zona suhu bahaya (5°C–60°C).",
            practicalExample = "Setiap wadah prep memiliki label nama, tanggal pembuatan, dan batas waktu penggunaan yang jelas.",
            sourceReference = "Pedoman Rantai Dingin & Pengendalian Risiko Pangan BPOM",
            statusNote = "Diverifikasi melalui monitoring suhu harian."
        ),
        BpomGuideline(
            id = "bpom_allergen_label",
            title = "Informasi Alergen, Pelabelan & Penelusuran (Traceability)",
            pillar = "Alergen & Pelabelan",
            keyRequirement = "Pelaku usaha pangan wajib mengidentifikasi bahan alergen (seperti kacang, susu, telur, ikan, krustasea, gluten, kedelai) dan memastikan informasi serta pencegahan kontak silang disampaikan akurat.",
            practicalExample = "Menu mengandung saus kacang atau udang diberi penandaan jelas pada resep stasiun dan sistem pesanan agar tidak terjadi paparan silang.",
            sourceReference = "Ketentuan Pencantuman Informasi Alergen & Label Pangan Olahan BPOM RI",
            statusNote = "Pastikan daftar alergen outlet selalu diperbarui setiap perubahan resep/supplier."
        )
    )
}

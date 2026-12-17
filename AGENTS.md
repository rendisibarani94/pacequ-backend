# Pacequ API — Project Guide

## Visi

Pacequ API menjadi backend service untuk membantu pelari melihat data aktivitas lari yang penting dalam dashboard web, dengan mengolah data dari akun Garmin yang dihubungkan oleh masing-masing user.

## Misi

- Menyediakan API yang aman untuk akun Pacequ dan akses ke data aktivitas milik user yang sedang login.
- Mengubah data aktivitas yang tersedia menjadi informasi penting dan mudah dipakai dashboard.
- Mengembangkan backend secara bertahap dengan Java dan Spring Boot, sambil menjaga kode mudah dipahami dan dipelihara.

## Target capability

Bangun kapabilitas secara bertahap sesuai kebutuhan yang sedang dikerjakan:

1. **Akun Pacequ** — registrasi dan login menggunakan email/password dengan autentikasi session cookie.
2. **API terlindungi** — endpoint privat hanya dapat mengakses data untuk user pada session yang aktif.
3. **Koneksi Garmin per user** — user nantinya menghubungkan akun Garmin masing-masing. Detail integrasi menunggu akses dan kontrak API yang tersedia.
4. **Data aktivitas lari** — mengambil, menyimpan atau menyinkronkan, dan menyajikan aktivitas serta metrik penting untuk dashboard.
5. **Dashboard API** — menyediakan respons yang stabil dan ringkas untuk kebutuhan presentasi data di client.

Jangan menganggap integrasi Garmin sudah tersedia atau menambahkan asumsi tentang format, autentikasi, dan batas pemakaian Garmin sebelum kebutuhan tersebut dikonfirmasi dan sumber API dapat diperiksa.

## Stack dan dependency saat ini

- Java 17, Maven Wrapper, Spring Boot 4.2.0.
- Spring MVC untuk HTTP/REST API.
- Spring Security untuk autentikasi dan otorisasi; pendekatan aplikasi saat ini adalah session cookie dengan CSRF aktif.
- Spring Data JPA dan Hibernate untuk akses database.
- PostgreSQL 17 Alpine melalui Docker Compose. Port host saat ini `5433`, diteruskan ke port container `5432`.
- Flyway untuk migrasi skema database. Hibernate memakai `ddl-auto=validate`.
- Jakarta Bean Validation untuk validasi request.
- PostgreSQL JDBC driver.
- Spring Boot Actuator.
- Dependency test Spring Boot untuk JPA, Flyway, Security, Validation, dan Web MVC.

Sebelum menambah dependency, periksa apakah stack yang sudah ada dapat memenuhi kebutuhan. Jelaskan alasan dependency baru dan dampaknya sebelum mengubah `pom.xml`.

## Struktur dan pola kode

- Kode aplikasi berada di `src/main/java/com/example/pacequ/api`.
- `auth/` memuat alur autentikasi dan DTO auth; `user/` memuat entity dan repository user; `config/` memuat konfigurasi framework; `common/` memuat penanganan lintas fitur.
- Ikuti pengelompokan berdasarkan fitur/domain yang sudah ada. Tambahkan paket fitur baru untuk capability baru, dan hindari memindahkan struktur besar tanpa kebutuhan konkret.
- Pisahkan tanggung jawab: controller menangani HTTP, service menjalankan alur aplikasi, repository menangani akses data, dan DTO menjadi kontrak request/response.
- Jangan mengembalikan entity JPA langsung dari endpoint. Gunakan DTO dan jangan pernah mengirim password atau hash password dalam respons/log.
- Gunakan constructor injection, nama Java camelCase, dan validasi input pada boundary API.
- Normalisasi email secara konsisten sebelum menyimpan atau mencocokkan akun.

## Keamanan dan konfigurasi

- Pertahankan session cookie dan CSRF protection untuk alur web. Request yang mengubah data (termasuk login/register) harus mengikuti alur CSRF aplikasi.
- Password harus disimpan sebagai hash memakai `PasswordEncoder`; jangan menyimpan atau mencatat password mentah.
- Error login harus memberikan pesan generik yang tidak membocorkan apakah email terdaftar.
- Setiap query data privat harus dibatasi ke user terautentikasi. Jangan mempercayai `userId` dari client sebagai bukti kepemilikan.
- Simpan konfigurasi rahasia di `.env` lokal atau environment runtime. Jangan memasukkan `.env`, password database, cookie session, atau kredensial Garmin ke Git.
- Sebelum menyimpan credential Garmin, tentukan perlindungan penyimpanan dan siklus hidup credential. Jangan menyimpan API key secara plaintext tanpa desain keamanan yang disepakati.
- Jangan membuka endpoint Actuator ke publik secara luas. Expose hanya endpoint yang diperlukan dan lindungi sesuai lingkungan deployment.

## Database dan migrasi

- File migrasi berada di `src/main/resources/db/migration` dan memakai pola Flyway `V<nomor>__<deskripsi>.sql`.
- Setelah migrasi diterapkan pada environment bersama, perlakukan file itu sebagai immutable. Buat migrasi baru dengan nomor berikutnya untuk perubahan skema.
- Jangan mengubah atau menghapus data/schema secara destruktif tanpa kebutuhan jelas dan rencana migrasi yang aman.
- Pertahankan `spring.jpa.hibernate.ddl-auto=validate`; perubahan skema dilakukan lewat Flyway, bukan pembuatan skema otomatis Hibernate.
- Perubahan entity dan migrasi SQL harus konsisten, termasuk nama kolom, nullability, panjang, dan constraint.

## Perubahan, pembelajaran, dan verifikasi

- Jaga perubahan tetap sesuai capability yang sedang diminta; jangan membangun integrasi Garmin atau fitur dashboard sebelum kebutuhan tahap itu diberikan.
- Saat menjelaskan implementasi, uraikan tujuan file/alur utama dengan bahasa sederhana agar project tetap mendukung proses belajar Spring Boot.
- Untuk perubahan kode, jalankan verifikasi yang relevan jika diminta atau jika proses kerja mengharuskannya. Laporkan perintah dan hasilnya; jangan mengklaim tes berhasil jika belum dijalankan.
- Jika menambah atau mengubah logika, utamakan tes yang memeriksa perilaku API dan service, termasuk kondisi gagal yang penting.
- Jangan melakukan perubahan skema, menambah dependency, atau mengubah mekanisme autentikasi tanpa menjelaskan dampaknya pada project.

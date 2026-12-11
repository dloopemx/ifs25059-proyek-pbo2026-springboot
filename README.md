# COMPETIA — AI Competition Recommendation System

Platform rekomendasi kompetisi untuk mahasiswa dan pencarian anggota tim. Domain asli COMPETIA dipertahankan: AI Matcher Studio, katalog track, akun/profil, Team Finder, pengajuan bergabung, serta AI Assistant.

## Penyesuaian terhadap Deskripsi PBO 2026

- **Stack:** Java 25, Spring Boot 4.1.2, Vaadin 25.3.4, JDBC PostgreSQL, H2 mode PostgreSQL untuk test, JaCoCo 0.8.14, Karibu Testing 2.7.3.
- **Antarmuka:** Vaadin menjadi entry point di `/` dan memuat antarmuka React COMPETIA melalui iframe `/app/index.html`. Source React berada di folder **`client/`** (bukan `frontend/`) agar Vaadin tidak memakai `index.html` milik React sebagai halaman bootstrap-nya sendiri. Frontend Vaadin memakai folder bawaan `src/main/frontend` (dibuat otomatis saat build). Vaadin Flow memakai `vaadin.react.enable=false`.
- **Clean Architecture:** paket `domain`, `usecase`, `adapter`, dan `framework`; kontrak repository generik `IRepository<T, ID>`; konfigurasi dependency di `config/AppConfig`.
- **Keamanan:** BCrypt salted, sesi server, role `ADMIN`/`USER`, logout flag `LOGGED_OUT_KEY`, dan seed admin dari `ROOT_*`.
- **Persistensi:** PostgreSQL melalui `JdbcTemplate`/PreparedStatement dan `SchemaInitializer`; tidak menggunakan JPA/Hibernate/ORM.
- **AI:** endpoint OpenAI-compatible dengan `OPENAI_ENDPOINT`, `OPENAI_KEY`, dan `OPENAI_MODEL` (nama lama `COMPETIA_AI_*` masih diterima). `OPENAI_ENDPOINT` boleh berupa URL lengkap `.../chat/completions` atau base URL `.../v1`. Prompt JSON-only, item tidak valid dibuang, error dibungkus `DomainException`. Proses rekomendasi asynchronous (ProgressBar) → preview → simpan; riwayat yang tersimpan dapat dibuka kembali. Tanpa API key, fallback rekomendasi dan panduan dasar tetap tersedia.
- **Upload:** foto profil dapat diunggah dari dialog profil dan diperbesar melalui modal pratinjau (zoom 1.0x ↔ 1.8x). Penyimpanan menggunakan `FileStorage` dan resource `/uploads/**` (maksimal 5 MB, JPG/PNG/WEBP/GIF).
- **Team Finder:** kartu ringkasan (total tim, slot tersedia, tim penuh, tim/pengajuan saya); pemilik dapat membuat, mengubah, dan menghapus posting tim (dengan dialog konfirmasi hapus); mahasiswa lain dapat meminta bergabung; pemilik dapat menerima/menolak permintaan. Daftar mendukung pencarian, filter kategori, dan pengurutan (default terbaru).
- **CI/CD:** `Jenkinsfile` delapan stage dan `sonar-project.properties`.

> Catatan coverage: JaCoCo menerapkan gate **100%** (INSTRUCTION, BRANCH, LINE, METHOD, CLASS) untuk seluruh aplikasi — domain, use case, adapter (AI, JDBC, storage, security), controller, dan config. Yang dikecualikan sama dengan `sonar.coverage.exclusions`: `framework/view/**`, `framework/auth/**`, dan kelas `main()`.

## Persyaratan komputer

1. **JDK 25** (pastikan `java -version` menampilkan versi 25).
2. **PostgreSQL** aktif.
3. **Node.js 24** dan **npm 11.3 atau lebih baru** (kompatibilitas Vaadin 25.3); Maven Wrapper memerlukan koneksi internet saat pertama kali mengunduh Maven, dependensi, Node, dan npm.
4. Browser modern.

## Menyiapkan PostgreSQL

Buat database sekali saja. Contoh menggunakan `psql`:

```sql
CREATE DATABASE proyek_pbo2026_competia;
```

Salin `.env.example` menjadi `.env`, lalu sesuaikan paling tidak. Aplikasi sudah dikonfigurasi untuk membaca `.env` secara otomatis saat dijalankan dari folder proyek (Spring Boot memuat file tersebut sebagai properti). Pastikan tidak ada spasi sebelum/sesudah tanda `=` dan gunakan kredensial PostgreSQL yang benar:

```dotenv
DB_URL=jdbc:postgresql://localhost:5432/proyek_pbo2026_competia
DB_USERNAME=postgres
DB_PASSWORD=password_postgresql_anda
APP_PORT=8081
```

Isi `ROOT_EMAIL`, `ROOT_PASSWORD`, dan `ROOT_NAME` untuk membuat akun ADMIN otomatis ketika aplikasi pertama kali dijalankan. Gunakan password yang kuat. Isi `OPENAI_KEY` untuk mengaktifkan AI provider; kosongkan bila ingin menggunakan fallback lokal.

**Jangan** commit `.env`, password database, token deploy, atau API key.

## Menjalankan di Windows

Buka Command Prompt/PowerShell di folder proyek (folder yang berisi `pom.xml`). Jalankan:

```bat
copy .env.example .env
```

Edit `.env` sesuai database. Jika masih ada folder `frontend\` dari versi lama proyek, hapus folder tersebut (source React sekarang ada di `client\`).

Lanjutkan build:

```bat
.\mvnw.cmd clean verify -Pproduction
java -jar target\ifs25059-proyek-pbo2026-springboot-competia-1.0.0-SNAPSHOT.jar
```

Buka **http://localhost:8081**. Tekan `Ctrl+C` pada terminal untuk menghentikan server.

Berkas `mvnw.cmd` memakai Maven yang telah terpasang bila tersedia. Jika belum ada, wrapper mengunduh Apache Maven 3.9.11 (membutuhkan internet dan PowerShell).

## Menjalankan di Linux/macOS

```bash
cp .env.example .env
# Edit .env terlebih dahulu
chmod +x mvnw
./mvnw clean verify -Pproduction
java -jar target/ifs25059-proyek-pbo2026-springboot-competia-1.0.0-SNAPSHOT.jar
```

Buka **http://localhost:8081**.

## Mode pengembangan frontend

Jalankan backend pada terminal pertama:

```bash
./mvnw spring-boot:run
```

Di terminal kedua:

```bash
cd client
npm ci
npm run dev
```

Buka **http://localhost:5173** untuk memuat React langsung selama pengembangan. Proxy Vite meneruskan `/api` ke Spring Boot pada port 8081. Pada build production, React dikemas ke `/app/` dan dibuka melalui halaman Vaadin `/`.

## Akun dan role

- Pengunjung dapat registrasi melalui aplikasi. Password minimal 8 karakter.
- Dari dialog profil, pengguna dapat memperbarui profil, mengganti password (opsional, minimal 8 karakter), dan mengunggah foto profil.
- AI Matcher menampilkan indikator proses, preview hasil rekomendasi, dan tombol untuk menyimpan hasil ke akun. Rekomendasi tersimpan pada PostgreSQL.
- Registrasi selalu membuat role `USER`.
- Akun `ADMIN` dibuat dari `ROOT_EMAIL` + `ROOT_PASSWORD` pada `.env`.
- Endpoint admin (read-only) tersedia pada `/api/admin/users`, `/api/admin/teams`, dan `/api/admin/applications`; halaman Vaadin admin ada di `/admin-overview` (tombol **Admin** muncul di bar atas untuk akun ADMIN). USER yang membuka halaman tersebut dialihkan ke `/`.

## Database dan data lama

Skema `student_accounts`, `team_posts`, dan `team_applications` dibuat otomatis dan idempoten. Data baru tersimpan permanen di PostgreSQL, termasuk setelah aplikasi restart.

File database H2 dari proyek lama (bila tersedia) disimpan sebagai **backup** pada `legacy-data/competia-db.mv.db`. File tersebut tidak digunakan oleh runtime JDBC PostgreSQL dan tidak dimigrasikan otomatis. Ekspor dan impor data lama harus dilakukan sebelum mengganti environment produksi.

## Testing dan laporan

Windows:

```bat
.\mvnw.cmd clean verify
```

Linux/macOS:

```bash
./mvnw clean verify
```

Laporan JaCoCo dibuat di `target/site/jacoco/index.html`. Strategi test:

| Layer | Strategi |
|---|---|
| Entity / use case | unit test + mock / repository `InMemory*` (`src/test/.../support`) |
| Repository JDBC + `SchemaInitializer` | H2 `MODE=PostgreSQL` |
| Adapter AI | mock HTTP server lokal (valid & gagal) + stub client — tidak pernah memanggil API nyata |
| Controller / config | unit test dengan fake session/request |
| Security + alur API | `ApplicationIntegrationTest` (`@SpringBootTest`, profil `test`, `application-test.yaml`) |
| View | Karibu Testing |

Build Java, integrasi PostgreSQL, JaCoCo, dan pipeline eksternal tetap harus diverifikasi di komputer/agent dengan JDK 25, Maven, PostgreSQL, serta akses jaringan. TypeScript frontend dapat diperiksa dengan `npm run build` setelah dependency frontend terpasang melalui `npm ci`.

## Jenkins, SonarQube, Trivy, dan Delcom

1. Inisialisasi repository pada branch `main` (`git init -b main`), commit source tanpa `.env`, lalu push dan buat Jenkins Pipeline dari `Jenkinsfile`.
2. Sediakan JDK 25, Maven/Java agent Jenkins, Trivy, Sonar Scanner, dan konfigurasi SonarQube server bernama `sonarqube`.
3. Isi environment Jenkins dari Detail Website Delcom: `URL_REDEPLOY`, `URL_PROGRESS`, `DEPLOY_TOKEN`, `WEBSITE_ID`, `MAVEN_LOCAL_REPO`. Pipeline menyiapkan `ARTIFACT_URL` setelah artifact dipublikasikan.
4. Isi `.env` website Delcom dengan `DB_*`, `ROOT_*`, `OPENAI_*`, dan `APP_PORT` yang sesuai.
5. Pasang GitHub webhook ke `https://jenkins.delcom.org/github-webhook/` dan aktifkan trigger push untuk branch `main`.

Stage deploy menggunakan HTTP POST dengan `websiteId` dan `artifactUrl`, lalu polling status dari `URL_PROGRESS`. Bentuk payload dan header autentikasi harus dicocokkan dengan detail endpoint Delcom yang diberikan untuk website Anda sebelum mengaktifkan deploy otomatis. Pipeline belum dapat dianggap terhubung ke Delcom sebelum nilai endpoint dan token aktual disiapkan.

## Catatan

- Jalankan perintah Maven hanya dari folder utama proyek (tempat `pom.xml`).
- Jangan menghapus folder `data/` atau backup database lama tanpa memastikan isinya tidak diperlukan.
- Jika `connection refused`, pastikan PostgreSQL aktif dan nilai `DB_*` benar.
- Jika AI memakai fallback, cek `OPENAI_KEY`, `OPENAI_ENDPOINT`, model, dan akses jaringan server.
- Upload lokal berada pada folder `uploads/`; storage ini bersifat lokal dan perlu volume persisten saat deploy.

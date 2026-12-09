# Backup database COMPETIA lama

File `competia-db.mv.db` adalah salinan database H2 dari versi proyek sebelumnya.

Versi proyek yang sudah disesuaikan menggunakan PostgreSQL sebagai database runtime. File backup ini disimpan agar data lama tidak hilang, tetapi tidak otomatis dimigrasikan ke PostgreSQL. Jika data lama dibutuhkan, ekspor tabel dari H2 lalu impor ke PostgreSQL setelah menyesuaikan struktur kolom.

# MeloloAdsBlock

Aplikasi Android sederhana untuk memfilter DNS iklan khusus aplikasi Melolo (`com.worldance.drama`).

## Fitur
- UI hitam minimalis dengan tombol ON/OFF.
- VPNService lokal tanpa root.
- Hanya aplikasi Melolo yang diarahkan melalui VPN.
- DNS yang cocok dengan daftar domain dibalas sebagai alamat kosong.
- Tidak ada log domain, monitor, riwayat, atau floating button.

## Build APK
Repo ini sudah menyertakan GitHub Actions. Upload seluruh isi ZIP ke repo baru, lalu buka **Actions → Build MeloloAdsBlock APK → Run workflow**. Setelah selesai, unduh artifact `MeloloAdsBlock-debug`.

## Catatan
Pemfilteran DNS tidak dapat menghapus iklan yang sudah tertanam langsung di konten, memakai IP hard-coded, atau disajikan dari domain yang sama dengan konten. Daftar blokir agresif juga dapat menyebabkan sebagian fitur Melolo tidak bekerja. VPN Android hanya dapat aktif untuk satu aplikasi VPN pada satu waktu.

# Panduan pengguna MeshLive (Bahasa Indonesia)

Panduan singkat untuk memasang MeshLive dan mulai menggunakannya. Untuk rincian lengkap, lihat [panduan pengguna berbahasa Inggris](user-guide.md) dan [catatan privasi](privacy.md).

## Persyaratan

- Android 10 atau lebih baru.
- Orang yang ingin dihubungi juga harus memasang MeshLive.
- MeshLive masih beta. Jangan mengandalkannya untuk keadaan darurat atau situasi yang keselamatannya bergantung pada koneksi.

## Memasang aplikasi

1. Unduh MeshLive dari [Google Play](https://play.google.com/store/apps/details?id=io.github.meshlive.app) atau [rilis resmi GitHub](https://github.com/MeshLive/meshlive-android/releases/latest).
2. Jika mengunduh APK dari GitHub, buka file tersebut. Bila Android meminta izin, izinkan browser memasang aplikasi yang tidak dikenal, lalu pilih **Pasang**.
3. Buka MeshLive dan berikan izin yang diminta:
   - **Perangkat di sekitar**; pada Android 10 dan 11, izin ini dapat ditampilkan sebagai **Lokasi**.
   - **Mikrofon** untuk panggilan suara.
   - **Notifikasi** pada Android 13 atau lebih baru.
   - **Kamera** saat pertama kali memakai fitur video.

Unduh APK hanya dari sumber resmi. Jangan memasang APK yang tanda tangannya berbeda dari penerbit proyek.

## Memperbarui aplikasi

Pembaruan dapat dipasang melalui Google Play atau dari halaman [GitHub Releases](https://github.com/MeshLive/meshlive-android/releases/latest). MeshLive juga mendukung pemeriksaan pembaruan dari dalam aplikasi setelah pengguna menyetujuinya. Untuk metode lain, termasuk Obtainium dan berbagi APK tanpa internet, baca bagian pembaruan di [panduan lengkap](user-guide.md#other-ways-to-install-and-update).

## Mulai menggunakan

- **Panggilan:** buka menu Calls untuk melihat perangkat MeshLive di sekitar, lalu pilih orang yang ingin dihubungi.
- **Kontak:** tambahkan kontak dengan memindai kode satu sama lain. Periksa kode keselamatan secara langsung sebelum mempercayai identitas kontak.
- **Siaran langsung:** pilih Go live untuk membagikan video atau audio kepada perangkat di sekitar.
- **Menonton:** buka Live nearby untuk menemukan siaran yang tersedia.

MeshLive memakai Bluetooth dan meneruskan data melalui ponsel lain yang menjalankan aplikasi. Jangkauan bertambah jika ada perangkat perantara, tetapi kualitas dan jarak bergantung pada kondisi perangkat serta lingkungan.

## Privasi dan keamanan

- Panggilan menggunakan enkripsi end-to-end. Verifikasi kontak dengan membandingkan kode QR atau kode keselamatan secara langsung.
- Siaran langsung berbeda dari panggilan: perangkat radio di sekitar dapat merekam ID jangka panjang ponsel saat kamu mengirim, menonton, atau meneruskan siaran. Jika kamu tidak boleh dikaitkan dengan suatu siaran, jangan menonton atau meneruskannya.
- MeshLive masih beta dan belum menjalani audit keamanan independen. Jangan gunakan sebagai satu-satunya sarana komunikasi untuk keadaan yang berisiko.

Baca [dokumen privasi lengkap](privacy.md) untuk mengetahui informasi yang terlihat oleh perangkat di sekitar.

## Bantuan

Untuk panduan penggunaan, pemecahan masalah, dan verifikasi unduhan, buka [panduan lengkap](user-guide.md). Untuk melaporkan masalah, gunakan menu **Settings > Help and feedback** di aplikasi atau [halaman Issues GitHub](https://github.com/MeshLive/meshlive-android/issues).

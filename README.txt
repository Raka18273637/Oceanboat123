OCEAN BOAT - Forge 1.12.2 (client-side)
Kapal + penumpang terombang-ambing mengikuti ombak shader OceanWaves_OptiFine_1.12.2.

CARA BUILD (pilih salah satu)
A) GitHub Actions (bisa dari HP):
   1. Buat repo baru di github.com, upload SEMUA isi folder ini (termasuk folder .github).
   2. Buka tab Actions -> tunggu "Build mod" selesai.
   3. Download artifact "OceanBoat-jar", ambil file .jar di dalamnya.
B) PC: pasang JDK 8 + Gradle 4.10.3, lalu jalankan:  gradle build
   Hasil: build/libs/OceanBoat-1.0.jar

PEMASANGAN
- Taruh .jar di folder mods (Forge 1.12.2 + OptiFine 1.12.2).
- Pakai shader OceanWaves_OptiFine_1.12.2 dengan WAVE_HEIGHT dan WAVE_SPEED
  yang SAMA dengan config/oceanboat.cfg (default 1.5 dan 1.0).

CATATAN
- Hanya visual (client-side): hitbox & fisika kapal tidak berubah, aman dipakai di server.
- Kamera first-person tidak ikut bergoyang.

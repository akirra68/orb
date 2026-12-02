# Orb Workspace Instructions for AI Agents

Sebelum mengedit kode apa pun di repositori **Orb**, baca dan ikuti prosedur di [SKILL.md](.agents/skills/orb-teammate/SKILL.md).

Ringkasan wajib:
1. Tanyakan dulu kepada pengguna: dia **Anggota berapa** (1, 2, 3, atau 4) dan sedang ingin mengerjakan bagian apa.
2. Setelah dijawab, baca bagian tugasnya di [TUGAS.md](TUGAS.md) dan scan `// todo` di folder modulnya.
3. Patuhi batas folder kerja masing-masing: Anggota 2 (`features/screenshot`), Anggota 3 (`features/clipboard`), Anggota 4 (`features/dropper`) tidak boleh mengubah `Main.java`, `core/`, `ui/`, `pom.xml`, atau modul anggota lain.
4. Pastikan setiap perubahan lolos `mvn compile` dan `TestRunner` modul terkait, lalu beri penjelasan singkat konsep OOP yang diterapkan untuk bekal sidang UAS.

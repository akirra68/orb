# Orb Design System (`DESIGN.md`)

Dokumen pegangan token visual, dimensi, dan aturan komponen untuk aplikasi desktop **Orb** (Java 17 + Swing + FlatLaf), sinkron 1:1 dengan halaman `Orb UI System` di Figma.

## 1. Filosofi Visual
- **Solid Monochrome (Light & Dark)** untuk seluruh modal, Pill Dock, Toast, card, input, dan dropdown agar teks dan ikon tampil tajam di Java Swing tanpa artefak backdrop blur.
- **Floating Orb tetap radial mist** (`LightMist` dan `DarkMist`) sehingga terasa ringan saat melayang di desktop.
- **Aksen warna terbatas pada sinyal (`5%`)**: hijau (sukses), kuning/amber (peringatan), merah (error / hover hapus), emas (bintang favorit), dan biru tipis (fokus input).
- **Skala grid kelipatan `4px`**: jarak (`4`, `8`, `12`, `16`, `24`), radius (`8`, `12`, `16`), dan ukuran ikon (`14`, `16`, `18`, `20`, `24`).
- **Bahasa UI**: 100% bahasa Inggris, tombol aksi ringkas 1 kata (`Add`, `Browse`, `Cancel`, `Capture`, `Clear`, `Copy`, `Open`, `Reset`, `Save`).

## 2. Token Warna (`com.orb.ui.theme.OrbTheme`)

| Token | Light | Dark | Fungsi |
| :--- | :--- | :--- | :--- |
| `surface/modal` | `#F4F5F7` | `#181A1F` | Permukaan modal, Pill Dock, Toast, popover |
| `surface/card` | `#FFFFFF` | `#21242C` | Kartu isi, tile file, tombol sekunder |
| `surface/input` | `#FFFFFF` | `#13151A` | Kotak input teks dan textarea |
| `border/modal` | `#D5DAE3` | `#2E3340` | Border solid `1px` luar modal & dock |
| `border/divider` | `#E4E7EE` | `#2A2E39` | Garis pemisah header, sidebar, footer, card |
| `text/primary` | `#14171F` | `#F2F4F8` | Teks utama dan ikon aktif |
| `text/muted` | `#5A6270` | `#9BA3B0` | Label sekunder, tombol `X` idle, placeholder |
| `state/hover` | `#EAEDF3` | `#2A2E3A` | Latar hover item / tombol |
| `state/active` | `#E0E5EE` | `#343A48` | Latar item/tab terpilih |
| `state/focus` | `#0071E3` | `#3B9EFF` | Border fokus input & textarea |
| `button/primary-bg` | `#16181D` | `#F2F4F8` | Latar tombol aksi utama |
| `button/primary-fg` | `#FFFFFF` | `#14161B` | Teks tombol aksi utama |
| `signal/success` | `#16A34A` | `#30D158` | Ikon toast sukses |
| `signal/warning` | `#D97706` | `#FFD60A` | Ikon toast peringatan |
| `signal/danger` | `#DC2626` | `#FF453A` | Ikon error, border validasi, hover hapus |
| `signal/favorite` | `#CA8A04` | `#FACC15` | Ikon bintang favorit aktif |

## 3. Aturan Dimensi & Komponen
- **Floating Orb**: default `56 x 56 px`, dapat di-drag bebas (`snapToEdge = false`), morph ke Pill Dock `336 x 64 px`.
- **DockItem**: `68 x 48 px`, tanpa kotak latar saat hover/aktif (angkat warna teks/ikon + skala ikon `20 -> 22 px` + titik `4 px` saat aktif).
- **ModalHeader**: tinggi `40 px`, padding kiri `16 px` / kanan `10 px`, kiri hanya ikon + judul, kanan tombol `X` muted (`text/muted` saat idle, `text/primary` saat hover).
- **Padding body modal**: `16 px` rata di semua modal standar (`Capture`, `Dropper`, `Settings`, `Quick Preview`, `Edit Text`); `12 px` rata di area konten `Clipboard` dengan rail kiri `48 px`.
- **Custom Scrollbar (`CustomScrollPane`)**: thumb pill lebar `4 px` rapat di tepi kanan, tanpa track/panah bawaan OS, opacity `30%` (idle) dan `50%` (hover/drag).
- **Toast (`ToastManager`)**: `304 x 56 px`, ikon sinyal kiri dan tombol `X` kanan rata atas (top-aligned).
- **Tile Grid bersama (`TileCard`)**: dipakai di Clipboard (item non-teks) dan Dropper, maksimal 3 kolom per baris, menu titik tiga (`ItemActionMenu`) khusus ikon.

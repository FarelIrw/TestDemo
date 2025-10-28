# LaundryApp – CLI Laundry Kiloan (Java)

Aplikasi konsol sederhana untuk mencatat order laundry kiloan, menampilkan total biaya, dan memisahkan aturan harga melalui *strategy* `PricingPolicy`.

## Fitur
- Tambah order: nama, berat (kg), ekspres, member
- Tampilkan daftar order + total rupiah
- Arsitektur rapi: UI terpisah dari logika harga (OOP + refactoring)

## Struktur Kode
- `LaundryApp` – UI & loop menu
- `Order` – model immutable untuk satu order (Parameter Object)
- `PricingPolicy` – kontrak strategi harga
- `StandardLaundryPricing` – aturan harga standar (konstanta harga & diskon)

## Menjalankan
Kompilasi & jalankan dari root proyek (sesuaikan path sumber jika berbeda):

```bash
# opsi A: struktur sederhana (satu file)
javac Modul2/Tugas3/LaundryApp.java
java Modul2.Tugas3.LaundryApp

# opsi B: jika memakai folder src/
# javac -d out $(find src -name "*.java")
# java -cp out Modul2.Tugas3.LaundryApp

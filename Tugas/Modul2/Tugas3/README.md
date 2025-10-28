# LaundryApp – CLI Laundry Kiloan (Java)

Aplikasi konsol untuk mencatat order laundry kiloan. Versi **1.1** menambah:
- ID otomatis, tanggal buat, dan **status** (PENDING/COMPLETED)
- **Cari**, **hapus**, **tandai selesai**
- **Sortir** (nama/berat/total)
- **Ringkasan** metrik (jumlah order, selesai, total pendapatan)
- **Ekspor/Impor CSV**
- Validasi input yang lebih aman

## Struktur Kode
- `LaundryApp` – UI & loop menu
- `Order` – model immutable + status & timestamp (Parameter Object)
- `OrderStatus` – enum status order
- `PricingPolicy` – kontrak strategi harga
- `StandardLaundryPricing` – aturan harga standar
- `CsvIO` – utilitas ekspor/impor CSV

## Menjalankan
```bash
javac Modul2/Tugas3/LaundryApp.java
java Modul2.Tugas3.LaundryApp

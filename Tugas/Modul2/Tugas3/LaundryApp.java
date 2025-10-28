package Modul2.Tugas3;

import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class LaundryApp {
    /** Penyimpanan seluruh order. */
    private final List<Order> orders = new ArrayList<>();
    /** Scanner input konsol. */
    private final Scanner in = new Scanner(System.in);
    /** Kebijakan harga yang digunakan aplikasi. */
    private final PricingPolicy pricing = new StandardLaundryPricing();
    /** IO CSV untuk simpan/muat data. */
    private final CsvIO csv = new CsvIO();

    /**
     * Titik masuk program.
     *
     * @param args argumen baris perintah (tidak digunakan)
     */
    public static void main(String[] args) {
        new LaundryApp().run();
    }

    /**
     * Loop utama aplikasi: menampilkan menu dan mengeksekusi pilihan pengguna.
     * Program berakhir saat pengguna memilih opsi keluar.
     */
    public void run() {
        while (true) {
            printMenu();
            String choice = readLineTrim();
            switch (choice) {
                case "1": addOrder(); break;
                case "2": listOrders(); break;
                case "3": searchOrders(); break;
                case "4": markCompleted(); break;
                case "5": deleteOrder(); break;
                case "6": sortOrders(); break;
                case "7": showSummary(); break;
                case "8": exportCsv(); break;
                case "9": importCsv(); break;
                case "0": System.out.println("Selesai."); return;
                default: System.out.println("Menu tidak dikenal.");
            }
        }
    }

    /**
     * Menampilkan menu utama aplikasi beserta ringkasan aturan harga yang aktif.
     */
    private void printMenu() {
        System.out.println("\n== Laundry Kiloan ==");
        System.out.println("Aturan: " + pricing.ruleName());
        System.out.println("1. Tambah order");
        System.out.println("2. Tampilkan daftar");
        System.out.println("3. Cari order (nama)");
        System.out.println("4. Tandai selesai (by ID)");
        System.out.println("5. Hapus order (by ID)");
        System.out.println("6. Sortir daftar");
        System.out.println("7. Ringkasan");
        System.out.println("8. Ekspor CSV");
        System.out.println("9. Impor CSV");
        System.out.println("0. Keluar");
        System.out.print("Pilih: ");
    }

    /**
     * Mengumpulkan data order dari pengguna dan menyimpannya ke daftar.
     * <p>
     * Validasi: nama wajib isi; berat harus &gt; 0; input non-angka ditolak.
     */
    private void addOrder() {
        System.out.print("Nama: ");
        String name = readLineTrim();
        if (name.isEmpty()) {
            System.out.println("Nama tidak boleh kosong.");
            return;
        }

        Double weightKg = readDouble("Berat (kg): ");
        if (weightKg == null || weightKg <= 0) {
            System.out.println("Berat harus angka dan > 0.");
            return;
        }

        boolean express = readYesNo("Ekspres? (y/n): ");
        boolean member  = readYesNo("Member? (y/n): ");

        Order o = Order.create(name, weightKg, express, member);
        orders.add(o);
        System.out.println("Order tersimpan. ID: " + o.id());
    }

    /**
     * Menampilkan seluruh order pada daftar beserta total biaya sesuai
     * {@link PricingPolicy} yang aktif.
     * <p>
     * Jika daftar kosong, menampilkan pesan "Belum ada data.".
     */
    private void listOrders() {
        if (orders.isEmpty()) {
            System.out.println("Belum ada data.");
            return;
        }
        printTable(orders);
    }

    /**
     * Mencari order berdasarkan nama (contains, case-insensitive).
     * Jika tidak ada hasil, tampilkan pesan yang sesuai.
     */
    private void searchOrders() {
        System.out.print("Kata kunci nama: ");
        String key = readLineTrim().toLowerCase(Locale.ROOT);
        if (key.isEmpty()) {
            System.out.println("Kata kunci kosong.");
            return;
        }
        List<Order> result = new ArrayList<Order>();
        for (Order o : orders) {
            if (o.customerName().toLowerCase(Locale.ROOT).contains(key)) {
                result.add(o);
            }
        }
        if (result.isEmpty()) {
            System.out.println("Tidak ditemukan.");
            return;
        }
        printTable(result);
    }

    /**
     * Menandai sebuah order sebagai COMPLETED berdasarkan ID.
     */
    private void markCompleted() {
        Integer id = readInt("ID order: ");
        if (id == null) return;
        Order o = findById(id.intValue());
        if (o == null) {
            System.out.println("ID tidak ditemukan.");
            return;
        }
        if (o.status() == OrderStatus.COMPLETED) {
            System.out.println("Order sudah selesai.");
            return;
        }
        o.markCompleted();
        System.out.println("Order " + id + " ditandai selesai.");
    }

    /**
     * Menghapus order berdasarkan ID.
     */
    private void deleteOrder() {
        Integer id = readInt("ID order: ");
        if (id == null) return;
        Iterator<Order> it = orders.iterator();
        while (it.hasNext()) {
            if (it.next().id() == id.intValue()) {
                it.remove();
                System.out.println("Order " + id + " dihapus.");
                return;
            }
        }
        System.out.println("ID tidak ditemukan.");
    }

    /**
     * Menyajikan sub-menu penyortiran daftar.
     */
    private void sortOrders() {
        System.out.println("Urutkan berdasarkan:");
        System.out.println("1. Nama (A-Z)");
        System.out.println("2. Berat (kecil -> besar)");
        System.out.println("3. Total (kecil -> besar)");
        System.out.print("Pilih: ");
        String pick = readLineTrim();
        if ("1".equals(pick)) {
            Collections.sort(orders, new Comparator<Order>() {
                @Override public int compare(Order a, Order b) {
                    return a.customerName().compareToIgnoreCase(b.customerName());
                }
            });
        } else if ("2".equals(pick)) {
            Collections.sort(orders, new Comparator<Order>() {
                @Override public int compare(Order a, Order b) {
                    return Double.compare(a.weightKg(), b.weightKg());
                }
            });
        } else if ("3".equals(pick)) {
            Collections.sort(orders, new Comparator<Order>() {
                @Override public int compare(Order a, Order b) {
                    return Double.compare(pricing.total(a), pricing.total(b));
                }
            });
        } else {
            System.out.println("Pilihan tidak dikenali.");
            return;
        }
        System.out.println("Daftar telah diurutkan.");
        listOrders();
    }

    /**
     * Menampilkan ringkasan metrik (jumlah order, selesai, total pendapatan).
     */
    private void showSummary() {
        long totalOrders = orders.size();
        long done = 0;
        for (Order o : orders) if (o.status() == OrderStatus.COMPLETED) done++;
        double revenue = 0.0;
        for (Order o : orders) {
            if (o.status() == OrderStatus.COMPLETED) revenue += pricing.total(o);
        }

        System.out.println("\n== Ringkasan ==");
        System.out.println("Jumlah order  : " + totalOrders);
        System.out.println("Selesai       : " + done);
        System.out.printf(Locale.ROOT, "Pendapatan Rp : %.0f%n", revenue);
    }

    /**
     * Mengekspor daftar order ke berkas CSV.
     * Format kolom lihat {@link CsvIO#HEADER}.
     */
    private void exportCsv() {
        System.out.print("Nama file (mis. data.csv): ");
        String name = readLineTrim();
        if (name.isEmpty()) {
            System.out.println("Nama file kosong.");
            return;
        }
        try {
            csv.write(name, orders, pricing);
            System.out.println("Diekspor ke: " + name);
        } catch (IOException e) {
            System.out.println("Gagal ekspor: " + e.getMessage());
        }
    }

    /**
     * Mengimpor daftar order dari berkas CSV. Data akan di-append ke daftar saat ini.
     * Kolom total pada CSV akan diabaikan dan dihitung ulang.
     */
    private void importCsv() {
        System.out.print("Nama file (mis. data.csv): ");
        String name = readLineTrim();
        if (name.isEmpty()) {
            System.out.println("Nama file kosong.");
            return;
        }
        try {
            List<Order> loaded = csv.read(name);
            if (loaded.isEmpty()) {
                System.out.println("Tidak ada data terbaca.");
                return;
            }
            int maxId = 0;
            for (Order o : orders) if (o.id() > maxId) maxId = o.id();
            for (Order o : loaded) {
                o.reassignId(++maxId);
                orders.add(o);
            }
            System.out.println("Berhasil impor " + loaded.size() + " baris.");
        } catch (IOException e) {
            System.out.println("Gagal impor: " + e.getMessage());
        }
    }

    // ===================== Helper I/O & Util =====================

    /**
     * Mencari order berdasarkan ID (atau mengembalikan null).
     * @param id ID order
     * @return order atau null
     */
    private Order findById(int id) {
        for (Order o : orders) if (o.id() == id) return o;
        return null;
    }

    /** Membaca satu baris dan trim. */
    private String readLineTrim() {
        return in.nextLine().trim();
    }

    /**
     * Membaca angka double dengan prompt; null bila gagal parse.
     * @param prompt teks prompt
     * @return Double atau null
     */
    private Double readDouble(String prompt) {
        System.out.print(prompt);
        String s = readLineTrim();
        try { return Double.valueOf(Double.parseDouble(s)); }
        catch (NumberFormatException e) { System.out.println("Input bukan angka: " + s); return null; }
    }

    /**
     * Membaca angka int dengan prompt; null bila gagal parse.
     * @param prompt teks prompt
     * @return Integer atau null
     */
    private Integer readInt(String prompt) {
        System.out.print(prompt);
        String s = readLineTrim();
        try { return Integer.valueOf(Integer.parseInt(s)); }
        catch (NumberFormatException e) { System.out.println("Input bukan bilangan bulat: " + s); return null; }
    }

    /**
     * Membaca jawaban ya/tidak (y/n) -> boolean.
     * @param prompt teks prompt
     * @return true untuk 'y' atau 'Y', selain itu false
     */
    private boolean readYesNo(String prompt) {
        System.out.print(prompt);
        return readLineTrim().equalsIgnoreCase("y");
    }

    /**
     * Mencetak tabel daftar order yang rapi dengan total biaya.
     * @param list daftar order
     */
    private void printTable(List<Order> list) {
        System.out.println("ID | Tanggal            | Nama           | Kg  | Ekspres | Member | Status    | Total (Rp)");
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        for (Order o : list) {
            double total = pricing.total(o);
            System.out.printf(Locale.ROOT, "%2d | %s | %-14s | %3.1f | %-7s | %-6s | %-9s | %.0f%n",
                    o.id(),
                    o.createdAt().format(fmt),
                    truncate(o.customerName(), 14),
                    o.weightKg(),
                    o.express() ? "Ya" : "Tidak",
                    o.member()  ? "Ya" : "Tidak",
                    o.status(),
                    total);
        }
    }

    /** Memotong string ke panjang tertentu (untuk tampilan kolom). */
    private static String truncate(String s, int max) {
        return s.length() <= max ? s : s.substring(0, Math.max(0, max - 1)) + "…";
    }
}

/**
 * Representasi status sebuah order.
 */
enum OrderStatus {
    /** Order dibuat namun belum diselesaikan. */
    PENDING,
    /** Order telah diselesaikan; pendapatan diakui. */
    COMPLETED
}

/**
 * Representasi immutable dari sebuah order laundry.
 * <p>
 * Objek ini bertindak sebagai <em>Parameter Object</em> untuk proses perhitungan di
 * {@link PricingPolicy}.
 *
 * @see PricingPolicy
 */
final class Order {
    private static int SEQ = 0;

    private int id;
    private final String customerName;
    private final double weightKg;
    private final boolean express;
    private final boolean member;
    private final LocalDateTime createdAt;
    private OrderStatus status;

    /**
     * Membuat objek order baru (ID otomatis, waktu saat ini, status PENDING).
     *
     * @param customerName nama pelanggan; tidak boleh {@code null} / kosong
     * @param weightKg     berat cucian dalam kilogram
     * @param express      true jika layanan ekspres
     * @param member       true jika pelanggan adalah member
     * @throws NullPointerException jika {@code customerName} bernilai {@code null}
     */
    public static Order create(String customerName, double weightKg, boolean express, boolean member) {
        return new Order(++SEQ, Objects.requireNonNull(customerName), weightKg, express, member,
                LocalDateTime.now(), OrderStatus.PENDING);
    }

    /**
     * Ctor lengkap untuk kebutuhan impor CSV.
     */
    public Order(int id, String customerName, double weightKg, boolean express, boolean member,
                 LocalDateTime createdAt, OrderStatus status) {
        this.id = id;
        this.customerName = Objects.requireNonNull(customerName);
        this.weightKg = weightKg;
        this.express = express;
        this.member = member;
        this.createdAt = createdAt;
        this.status = (status == null) ? OrderStatus.PENDING : status;
        if (id > SEQ) SEQ = id;
    }

    /** @return ID order */
    public int id() { return id; }
    /** @return nama pelanggan */
    public String customerName() { return customerName; }
    /** @return berat cucian (kg) */
    public double weightKg() { return weightKg; }
    /** @return {@code true} jika layanan ekspres */
    public boolean express() { return express; }
    /** @return {@code true} jika pelanggan adalah member */
    public boolean member() { return member; }
    /** @return waktu pembuatan order */
    public LocalDateTime createdAt() { return createdAt; }
    /** @return status order */
    public OrderStatus status() { return status; }

    /** Menandai order sebagai selesai. */
    public void markCompleted() { this.status = OrderStatus.COMPLETED; }

    /**
     * Mengganti ID (digunakan saat impor agar tidak bentrok).
     * @param newId id baru
     */
    public void reassignId(int newId) { this.id = newId; if (newId > SEQ) SEQ = newId; }
}

/**
 * Kontrak kebijakan harga laundry.
 * <p>
 * Antarmuka ini memungkinkan berbagai strategi perhitungan (mis. standar, promo,
 * musiman) untuk diterapkan tanpa mengubah UI.
 */
interface PricingPolicy {
    /**
     * Menghitung total biaya untuk sebuah order.
     *
     * @param order objek {@link Order} yang akan dihitung biayanya
     * @return total biaya dalam rupiah
     */
    double total(Order order);

    /**
     * @return deskripsi singkat aturan harga (untuk ditampilkan di UI)
     */
    String ruleName();
}

/**
 * Implementasi standar kebijakan harga laundry.
 * <p>
 * Rumus:
 * <pre>
 * subtotal = (beratKg * PRICE_PER_KG) + (express ? EXPRESS_FEE : 0)
 * total    = member ? subtotal * (1 - MEMBER_DISCOUNT) : subtotal
 * </pre>
 */
final class StandardLaundryPricing implements PricingPolicy {
    /** Harga per kilogram dalam rupiah. */
    public static final int PRICE_PER_KG = 7000;
    /** Biaya tambahan layanan ekspres dalam rupiah. */
    public static final int EXPRESS_FEE  = 5000;
    /** Diskon untuk member (mis. 0.10 = 10%). */
    public static final double MEMBER_DISCOUNT = 0.10;

    /** {@inheritDoc} */
    @Override
    public double total(Order o) {
        double subtotal = o.weightKg() * PRICE_PER_KG + (o.express() ? EXPRESS_FEE : 0);
        return o.member() ? (subtotal - subtotal * MEMBER_DISCOUNT) : subtotal;
    }

    /** {@inheritDoc} */
    @Override
    public String ruleName() {
        return "7k/kg, ekspres +5k, member -10%";
    }
}

/**
 * Utilitas sederhana untuk ekspor & impor CSV daftar order.
 * <p>
 * CSV disimpan UTF-8 tanpa BOM.
 */
final class CsvIO {
    /** Header CSV. */
    public static final String HEADER = "id,createdAt,customerName,weightKg,express,member,status,total";

    /**
     * Menulis CSV ke berkas.
     *
     * @param filename nama berkas
     * @param orders   daftar order
     * @param pricing  kebijakan harga (untuk kolom total)
     * @throws IOException bila gagal menulis
     */
    public void write(String filename, List<Order> orders, PricingPolicy pricing) throws IOException {
        Path p = Paths.get(filename);
        try (BufferedWriter w = Files.newBufferedWriter(p, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            w.write(HEADER);
            w.newLine();
            DateTimeFormatter fmt = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
            for (Order o : orders) {
                String line = String.format(Locale.ROOT, "%d,%s,%s,%.3f,%b,%b,%s,%.0f",
                        o.id(),
                        o.createdAt().format(fmt),
                        escapeCsv(o.customerName()),
                        o.weightKg(),
                        o.express(),
                        o.member(),
                        o.status(),
                        pricing.total(o));
                w.write(line);
                w.newLine();
            }
        }
    }

    /**
     * Membaca CSV dari berkas dan mengembalikan daftar order.
     * Kolom total diabaikan (dihitung ulang saat dipakai).
     *
     * @param filename nama berkas CSV
     * @return daftar order terimpor
     * @throws IOException bila gagal membaca atau format tidak valid
     */
    public List<Order> read(String filename) throws IOException {
        Path p = Paths.get(filename);
        if (!Files.exists(p)) throw new FileNotFoundException("File tidak ditemukan: " + filename);

        List<String> lines = Files.readAllLines(p, StandardCharsets.UTF_8);
        if (lines.isEmpty()) return Collections.emptyList();
        if (!lines.get(0).toLowerCase(Locale.ROOT).startsWith("id,createdat,customername")) {
            throw new IOException("Header CSV tidak sesuai.");
        }

        List<Order> list = new ArrayList<Order>();
        DateTimeFormatter fmt = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

        for (int i = 1; i < lines.size(); i++) {
            String raw = lines.get(i).trim();
            if (raw.isEmpty()) continue;
            String[] cols = parseCsvLine(raw);
            if (cols.length < 8) throw new IOException("Baris " + (i + 1) + " tidak valid.");

            int id = Integer.parseInt(cols[0]);
            LocalDateTime ts = LocalDateTime.parse(cols[1], fmt);
            String name = unescapeCsv(cols[2]);
            double weight = Double.parseDouble(cols[3]);
            boolean express = Boolean.parseBoolean(cols[4]);
            boolean member = Boolean.parseBoolean(cols[5]);
            OrderStatus status = OrderStatus.valueOf(cols[6]); // kolom[7] total diabaikan
            list.add(new Order(id, name, weight, express, member, ts, status));
        }
        return list;
    }

    // ---------- CSV helpers (sederhana; mendukung koma & tanda kutip) ----------

    private static String escapeCsv(String s) {
        boolean needQuote = s.indexOf(',') >= 0 || s.indexOf('"') >= 0 || s.indexOf('\n') >= 0;
        String v = s.replace("\"", "\"\"");
        return needQuote ? ("\"" + v + "\"") : v;
    }

    private static String unescapeCsv(String s) {
        s = s.trim();
        if (s.startsWith("\"") && s.endsWith("\"") && s.length() >= 2) {
            String inner = s.substring(1, s.length() - 1);
            return inner.replace("\"\"", "\"");
        }
        return s;
    }

    private static String[] parseCsvLine(String line) {
        List<String> out = new ArrayList<String>();
        StringBuilder cur = new StringBuilder();
        boolean inQuote = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuote) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        cur.append('"'); i++; // escaped quote
                    } else {
                        inQuote = false;
                    }
                } else {
                    cur.append(c);
                }
            } else {
                if (c == ',') {
                    out.add(cur.toString());
                    cur.setLength(0);
                } else if (c == '"') {
                    inQuote = true;
                } else {
                    cur.append(c);
                }
            }
        }
        out.add(cur.toString());
        return out.toArray(new String[0]);
    }
}

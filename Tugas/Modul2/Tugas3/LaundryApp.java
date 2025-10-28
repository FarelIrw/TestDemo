package Modul2.Tugas3;

import java.util.*;

public class LaundryApp {
    /** Penyimpanan seluruh order. */
    private final List<Order> orders = new ArrayList<>();
    /** Scanner input konsol. */
    private final Scanner in = new Scanner(System.in);
    /** Kebijakan harga yang digunakan aplikasi. */
    private final PricingPolicy pricing = new StandardLaundryPricing();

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
            switch (in.nextLine().trim()) {
                case "1" -> addOrder();
                case "2" -> listOrders();
                case "3" -> { System.out.println("Selesai."); return; }
                default -> System.out.println("Menu tidak dikenal.");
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
        System.out.println("3. Keluar");
        System.out.print("Pilih: ");
    }

    /**
     * Mengumpulkan data order dari pengguna dan menyimpannya ke daftar.
     * <p>
     * Validasi sederhana: berat harus &gt; 0; input non-angka pada berat ditangkap sebagai
     * {@link NumberFormatException} dan akan menampilkan pesan kesalahan yang ramah.
     */
    private void addOrder() {
        try {
            System.out.print("Nama: ");
            String name = in.nextLine().trim();

            System.out.print("Berat (kg): ");
            double weightKg = Double.parseDouble(in.nextLine().trim());

            System.out.print("Ekspres? (y/n): ");
            boolean express = in.nextLine().trim().equalsIgnoreCase("y");

            System.out.print("Member? (y/n): ");
            boolean member = in.nextLine().trim().equalsIgnoreCase("y");

            if (weightKg <= 0) {
                System.out.println("Berat harus > 0.");
                return;
            }

            orders.add(new Order(name, weightKg, express, member));
            System.out.println("Order tersimpan.");
        } catch (NumberFormatException e) {
            System.out.println("Input angka tidak valid.");
        }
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
        System.out.println("Nama | Kg | Ekspres | Member | Total (Rp)");
        for (Order o : orders) {
            double total = pricing.total(o);
            System.out.printf("%s | %.1f | %s | %s | %.0f%n",
                    o.customerName(), o.weightKg(),
                    o.express() ? "Ya" : "Tidak",
                    o.member()  ? "Ya" : "Tidak",
                    total);
        }
    }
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
    private final String customerName;
    private final double weightKg;
    private final boolean express;
    private final boolean member;

    /**
     * Membuat objek order baru.
     *
     * @param customerName nama pelanggan; tidak boleh {@code null}
     * @param weightKg     berat cucian dalam kilogram
     * @param express      true jika layanan ekspres
     * @param member       true jika pelanggan adalah member
     * @throws NullPointerException jika {@code customerName} bernilai {@code null}
     */
    Order(String customerName, double weightKg, boolean express, boolean member) {
        this.customerName = Objects.requireNonNull(customerName);
        this.weightKg = weightKg;
        this.express = express;
        this.member = member;
    }

    /**
     * @return nama pelanggan
     */
    public String customerName() { return customerName; }

    /**
     * @return berat cucian (kg)
     */
    public double weightKg()     { return weightKg; }

    /**
     * @return {@code true} jika layanan ekspres, selain itu {@code false}
     */
    public boolean express()     { return express; }

    /**
     * @return {@code true} jika pelanggan adalah member, selain itu {@code false}
     */
    public boolean member()      { return member; }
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

    /**
     * {@inheritDoc}
     */
    @Override
    public double total(Order o) {
        double subtotal = o.weightKg() * PRICE_PER_KG + (o.express() ? EXPRESS_FEE : 0);
        return o.member() ? subtotal - subtotal * MEMBER_DISCOUNT : subtotal;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String ruleName() {
        return "7k/kg, ekspres +5k, member -10%";
    }
}



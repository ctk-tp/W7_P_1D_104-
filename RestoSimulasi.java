class Resto {
    private int chickenStock = 100;

    // SOLUSI: Menambahkan keyword 'synchronized' agar metode ini 
    // menjadi Thread-Safe. Hanya 1 thread yang boleh masuk pada satu waktu.
    public synchronized void serveCustomer(String cashierName) {
        if (chickenStock > 0) {
            try { 
                Thread.sleep(10); 
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            
            chickenStock--; 
            System.out.println(cashierName + " berhasil menjual 1 ayam. Sisa stok: " + chickenStock);
        } else {
            // Jika stok sudah 0, kasir yang mengantre akan langsung dilempar ke blok ini
            System.out.println(cashierName + " gagal: Stok Habis!");
        }
    }

    public int getRemainingStock() {
        return chickenStock;
    }
}

public class RestoSimulasi {
    public static void main(String[] args) throws InterruptedException {
        Resto ayamJuicyLuicyGallagher = new Resto();

        // Total pesanan: 3 Kasir x 40 pesanan = 120 pesanan
        // Karena stok hanya 100, maka 20 pesanan terakhir harusnya GAGAL.
        Runnable task = () -> {
            for (int i = 0; i < 40; i++) {
                ayamJuicyLuicyGallagher.serveCustomer(Thread.currentThread().getName());
            }
        };

        Thread kasir1 = new Thread(task, "Kasir-A");
        Thread kasir2 = new Thread(task, "Kasir-B");
        Thread kasir3 = new Thread(task, "Kasir-C");

        kasir1.start();
        kasir2.start();
        kasir3.start();

        kasir1.join();
        kasir2.join();
        kasir3.join();

        // Hasil akhir sekarang dijamin pasti 0, tidak akan negatif atau berantakan.
        System.out.println("--- HASIL AKHIR STOK: " + ayamJuicyLuicyGallagher.getRemainingStock() + " ---");
    }
}

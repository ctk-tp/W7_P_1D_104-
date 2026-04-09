import java.util.Scanner;

// Kelas untuk menampung hasil akhir dengan aman (Thread-Safe)
class TotalKeseluruhan {
    private long total = 0; // Menggunakan 'long' untuk mencegah overflow jika angkanya besar

    // Sinkronisasi diterapkan di sini untuk mencegah Race Condition
    public synchronized void tambahkan(long hasilParsial) {
        total += hasilParsial;
    }

    public long get() {
        return total;
    }
}

// Kelas representasi dari masing-masing Thread
class PekerjaPenjumlah extends Thread {
    private int batasBawah;
    private int batasAtas;
    private TotalKeseluruhan penampungTotal;
    private long hasilParsial = 0;

    public PekerjaPenjumlah(String nama, int batasBawah, int batasAtas, TotalKeseluruhan penampung) {
        super(nama); // Memberikan nama untuk Thread
        this.batasBawah = batasBawah;
        this.batasAtas = batasAtas;
        this.penampungTotal = penampung;
    }

    @Override
    public void run() {
        // 1. Menampilkan tugas dari masing-masing thread
        System.out.println(getName() + " bertugas menjumlahkan rentang: " + batasBawah + " - " + batasAtas);
        
        // Melakukan penjumlahan parsial
        for (int i = batasBawah; i <= batasAtas; i++) {
            hasilParsial += i;
        }
        
        // 2. Menampilkan hasil parsial setelah selesai berhitung
        System.out.println(getName() + " mendapatkan hasil parsial: " + hasilParsial);
        
        // Menambahkan hasil parsial ke penampung utama secara aman
        penampungTotal.tambahkan(hasilParsial);
    }
}

public class ProgramPenjumlahanParalel {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Menerima Input
        System.out.print("Masukkan Jumlah Thread: ");
        int jumlahThread = scanner.nextInt();
        System.out.print("Masukkan Angka Akhir: ");
        int angkaAkhir = scanner.nextInt();

        // Validasi input dasar
        if (jumlahThread <= 0 || angkaAkhir <= 0) {
            System.out.println("Angka harus lebih besar dari 0!");
            scanner.close(); // Tutup scanner sebelum keluar
            return;
        }
        
        if (jumlahThread > angkaAkhir) {
            jumlahThread = angkaAkhir; // Menghindari thread yang menganggur
        }

        System.out.println("\n--- MEMULAI PROSES PENJUMLAHAN PARALEL ---");

        TotalKeseluruhan penampungTotal = new TotalKeseluruhan();
        Thread[] arrayPekerja = new Thread[jumlahThread];

        // Mekanisme Pembagian Tugas (Divide and Conquer)
        int rentangPerThread = angkaAkhir / jumlahThread;
        int sisaBagi = angkaAkhir % jumlahThread;
        int batasBawah = 1;

        for (int i = 0; i < jumlahThread; i++) {
            int batasAtas = batasBawah + rentangPerThread - 1;
            
            // Mendistribusikan sisa bagi (remainder) ke thread-thread awal
            if (sisaBagi > 0) {
                batasAtas++;
                sisaBagi--;
            }

            // Membuat dan menjalankan thread
            arrayPekerja[i] = new PekerjaPenjumlah("Thread-" + (i + 1), batasBawah, batasAtas, penampungTotal);
            arrayPekerja[i].start();

            // Mempersiapkan batas bawah untuk thread selanjutnya
            batasBawah = batasAtas + 1;
        }

        // Memastikan semua thread selesai bekerja (Synchronization)
        for (int i = 0; i < jumlahThread; i++) {
            try {
                arrayPekerja[i].join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        // 3. Menampilkan hasil akhir
        System.out.println("------------------------------------------");
        System.out.println("HASIL AKHIR KESELURUHAN: " + penampungTotal.get());
        
        scanner.close();
    }
}

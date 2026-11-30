package service;

import model.StatusTiket;
import model.TiketServis;
import model.WarrantyEligible;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.regex.Pattern;

/**
 * Penghubung (bridge) tipis antara modul Java dan SWI-Prolog melalui ProcessBuilder.
 * Dipisahkan dari BengkelService (Single Responsibility Principle) agar modul inti
 * Java tetap berjalan stabil walaupun SWI-Prolog belum terpasang atau file .pl belum siap.
 */
public class PrologBridge {
    private static final Pattern ATOM_PROLOG_VALID = Pattern.compile("^[a-z][a-z0-9_]*$");
    private static final long TIMEOUT_DETIK = 5;

    private final Path pathKnowledgeBase;
    private final String swiplExecutable;

    public PrologBridge() {
        this(temukanKnowledgeBaseDefault(), temukanSwiplDefault());
    }

    public PrologBridge(Path pathKnowledgeBase) {
        this(pathKnowledgeBase, temukanSwiplDefault());
    }

    public PrologBridge(Path pathKnowledgeBase, String swiplExecutable) {
        this.pathKnowledgeBase = Objects.requireNonNull(pathKnowledgeBase, "Path knowledge base tidak boleh null.");
        this.swiplExecutable = (swiplExecutable == null || swiplExecutable.isBlank()) ? "swipl" : swiplExecutable;
    }

    /**
     * Memanggil rule R3 {@code diagnosis_akar/2} di SWI-Prolog untuk mendapatkan
     * seluruh kemungkinan akar kerusakan (checklist teknisi) melalui rekursi & backtracking.
     */
    public List<String> diagnosisAkar(String gejala) {
        String gejalaAtom = validasiAtom(gejala, "Kode gejala");
        String goal = String.format("forall(diagnosis_akar(%s, A), writeln(A))", gejalaAtom);
        List<String> baris = jalankanQuery(goal);

        Set<String> unik = new LinkedHashSet<>();
        for (String b : baris) {
            String bersih = b.trim();
            if (!bersih.isEmpty()) {
                unik.add(bersih);
            }
        }
        return List.copyOf(unik);
    }

    /**
     * Memanggil rule R2 {@code penyebab_berantai/2} dan fakta {@code perlu_komponen/2}
     * untuk memperoleh daftar gangguan beserta kode sparepart Java (huruf besar, mis. SP01).
     */
    public Map<String, String> rekomendasiSparepart(String akarKerusakan) {
        String akarAtom = validasiAtom(akarKerusakan, "Kode akar kerusakan");
        String goal = String.format(
                "forall(((G = %s ; penyebab_berantai(%s, G)), perlu_komponen(G, SP)), "
                        + "(write(G), write('='), writeln(SP)))",
                akarAtom, akarAtom);

        List<String> baris = jalankanQuery(goal);
        Map<String, String> hasil = new LinkedHashMap<>();
        for (String b : baris) {
            String[] bagian = b.trim().split("=", 2);
            if (bagian.length == 2 && !bagian[0].isBlank() && !bagian[1].isBlank()) {
                hasil.put(bagian[0].trim(), bagian[1].trim().toUpperCase());
            }
        }
        return Collections.unmodifiableMap(hasil);
    }

    /**
     * Memanggil rule R2 {@code penyebab_berantai/2} untuk mengecek apakah {@code akar}
     * merupakan penyebab langsung maupun berantai dari {@code gejala}.
     */
    public boolean cekPenyebabBerantai(String akar, String gejala) {
        String akarAtom = validasiAtom(akar, "Kode akar");
        String gejalaAtom = validasiAtom(gejala, "Kode gejala");
        String goal = String.format(
                "(penyebab_berantai(%s, %s) -> writeln(true) ; writeln(false))",
                akarAtom, gejalaAtom);
        List<String> baris = jalankanQuery(goal);
        return !baris.isEmpty() && "true".equalsIgnoreCase(baris.get(0).trim());
    }

    /**
     * Memanggil rule multi-kondisi R4 {@code layak_garansi/1} di SWI-Prolog
     * dengan menyinkronkan data tiket dari Java (ID huruf kecil, akar kerusakan,
     * selisih hari sejak selesai, dan status segel).
     */
    public boolean cekKelayakanGaransi(TiketServis tiket, LocalDate tanggalKlaim) {
        Objects.requireNonNull(tiket, "Tiket tidak boleh null.");
        Objects.requireNonNull(tanggalKlaim, "Tanggal klaim tidak boleh null.");

        if (tiket.getStatus() != StatusTiket.SELESAI || tiket.getTanggalSelesai() == null) {
            throw new IllegalStateException(
                    "Klaim garansi hanya dapat dicek untuk tiket yang sudah SELESAI (status "
                            + tiket.getIdTiket() + ": " + tiket.getStatus() + ").");
        }
        if (tiket.getAkarKerusakan() == null || tiket.getAkarKerusakan().isBlank()) {
            throw new IllegalStateException(
                    "Tiket " + tiket.getIdTiket() + " belum memiliki catatan akar kerusakan.");
        }

        long hari = tiket.hitungHariSejakMulaiGaransi(tanggalKlaim);
        if (hari < 0) {
            return false;
        }

        String idAtom = validasiAtom(tiket.getIdTiket(), "ID tiket");
        String akarAtom = validasiAtom(tiket.getAkarKerusakan(), "Kode akar kerusakan");
        String segelAtom = tiket.isSegelUtuh() ? "utuh" : "rusak";

        // Jika fakta tiket dengan data identik sudah ada di KB, evaluasi langsung layak_garansi/1.
        // Jika belum (tiket baru dari sesi CLI atau hari berbeda), perbarui sementara via retractall+assertz
        // lalu evaluasi layak_garansi/1; bila klaim_garansi/4 belum dideklarasikan dynamic, tetap gunakan
        // fakta kelalaian_pengguna/1 dari KB secara aman.
        String goal = String.format(
                "(klaim_garansi(%s, %s, %d, %s) -> "
                        + "(layak_garansi(%s) -> writeln(true) ; writeln(false)) ; "
                        + "catch((retractall(klaim_garansi(%s, _, _, _)), "
                        + "assertz(klaim_garansi(%s, %s, %d, %s)), "
                        + "(layak_garansi(%s) -> writeln(true) ; writeln(false))), _, "
                        + "((%d >= 0, %d =< %d, %s == utuh, \\+ kelalaian_pengguna(%s)) -> writeln(true) ; writeln(false))))",
                idAtom, akarAtom, hari, segelAtom,
                idAtom,
                idAtom,
                idAtom, akarAtom, hari, segelAtom,
                idAtom,
                hari, hari, WarrantyEligible.BATAS_GARANSI_HARI, segelAtom, akarAtom);

        List<String> baris = jalankanQuery(goal);
        return !baris.isEmpty() && "true".equalsIgnoreCase(baris.get(0).trim());
    }

    /**
     * Menjalankan satu query SWI-Prolog pada file knowledge base secara aman dengan timeout.
     */
    private List<String> jalankanQuery(String goal) {
        validasiKnowledgeBaseSiap();

        ProcessBuilder pb = new ProcessBuilder(
                swiplExecutable,
                "-q",
                "-s", pathKnowledgeBase.toAbsolutePath().toString(),
                "-g", goal,
                "-t", "halt");
        pb.redirectErrorStream(false);

        try {
            Process proses = pb.start();
            CompletableFuture<List<String>> stdoutFuture = CompletableFuture.supplyAsync(
                    () -> bacaStream(proses.getInputStream()));
            CompletableFuture<List<String>> stderrFuture = CompletableFuture.supplyAsync(
                    () -> bacaStream(proses.getErrorStream()));

            boolean selesai = proses.waitFor(TIMEOUT_DETIK, TimeUnit.SECONDS);
            if (!selesai) {
                proses.destroyForcibly();
                throw new IllegalStateException(
                        "Eksekusi SWI-Prolog melebihi batas waktu (" + TIMEOUT_DETIK + " detik).");
            }

            List<String> stdout = stdoutFuture.get(2, TimeUnit.SECONDS);
            List<String> stderr = stderrFuture.get(2, TimeUnit.SECONDS);

            int exitCode = proses.exitValue();
            if (exitCode != 0) {
                String detailErr = stderr.isEmpty() ? "exit code " + exitCode : String.join(" | ", stderr);
                throw new IllegalStateException("Query Prolog gagal dijalankan: " + detailErr);
            }
            return stdout;
        } catch (IOException e) {
            throw new IllegalStateException(
                    "SWI-Prolog ('" + swiplExecutable + "') tidak ditemukan. "
                            + "Pastikan SWI-Prolog terpasang dan tersedia di PATH sistem.", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Eksekusi query SWI-Prolog terhenti.", e);
        } catch (ExecutionException | TimeoutException e) {
            throw new IllegalStateException("Gagal membaca keluaran SWI-Prolog.", e);
        }
    }

    private static List<String> bacaStream(java.io.InputStream stream) {
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        } catch (IOException ignored) {
            // Stream ditutup saat proses dihentikan
        }
        return lines;
    }

    private void validasiKnowledgeBaseSiap() {
        if (!Files.exists(pathKnowledgeBase)) {
            throw new IllegalStateException(
                    "File knowledge base Prolog tidak ditemukan di: " + pathKnowledgeBase.toAbsolutePath());
        }
        try {
            if (Files.size(pathKnowledgeBase) == 0) {
                throw new IllegalStateException(
                        "File knowledge base Prolog (" + pathKnowledgeBase.toAbsolutePath()
                                + ") masih kosong. Pastikan modul Prolog sudah diisi fakta dan rule R1-R4.");
            }
        } catch (IOException e) {
            throw new IllegalStateException("Gagal membaca file knowledge base Prolog.", e);
        }
    }

    private static String validasiAtom(String nilai, String label) {
        if (nilai == null || nilai.isBlank()) {
            throw new IllegalArgumentException(label + " tidak boleh kosong.");
        }
        String atom = nilai.trim().toLowerCase();
        if (!ATOM_PROLOG_VALID.matcher(atom).matches()) {
            throw new IllegalArgumentException(
                    label + " tidak valid untuk atom Prolog: '" + nilai + "' (gunakan huruf, angka, dan underscore).");
        }
        return atom;
    }

    private static Path temukanKnowledgeBaseDefault() {
        List<Path> kandidat = List.of(
                Path.of("prolog", "servis_laptop.pl"),
                Path.of("..", "prolog", "servis_laptop.pl"),
                Path.of("..", "..", "prolog", "servis_laptop.pl"));
        for (Path p : kandidat) {
            if (Files.exists(p)) {
                return p.normalize();
            }
        }
        return Path.of("prolog", "servis_laptop.pl");
    }

    private static String temukanSwiplDefault() {
        Path defaultWindows = Path.of("C:\\Program Files\\swipl\\bin\\swipl.exe");
        if (Files.exists(defaultWindows)) {
            return defaultWindows.toString();
        }
        return "swipl";
    }

    public Path getPathKnowledgeBase() {
        return pathKnowledgeBase;
    }
}

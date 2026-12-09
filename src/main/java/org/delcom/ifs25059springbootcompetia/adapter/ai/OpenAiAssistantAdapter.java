package org.delcom.ifs25059springbootcompetia.adapter.ai;

import org.delcom.ifs25059springbootcompetia.domain.port.AssistantPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** AI assistant adapter: OpenAI-compatible when OPENAI_KEY is set, keyword guidance otherwise. */
@Component
public class OpenAiAssistantAdapter implements AssistantPort {
    static final String MODE_AI = "OPENAI_COMPATIBLE";
    static final String MODE_FALLBACK = "GUIDANCE_FALLBACK";
    static final String SYSTEM_PROMPT = "Kamu adalah COMPETIA Assistant, asisten berbahasa Indonesia untuk mahasiswa yang mencari "
            + "dan mempersiapkan kompetisi. Berikan saran praktis, terstruktur, dan jujur. Jangan mengarang deadline atau link "
            + "kompetisi terkini; jika informasi belum tersedia, minta pengguna memverifikasi pada penyelenggara. Jawab ringkas dan ramah.";
    static final String DEFAULT_REPLY = "Saya bisa membantu menyusun strategi mencari kompetisi, memahami persyaratan, membentuk tim, "
            + "menyiapkan proposal, dan merencanakan persiapan. Ceritakan jurusan, minat, keterampilan, atau jenis kompetisi yang "
            + "sedang kamu incar agar saran saya lebih terarah.\n\nCatatan: mode panduan dasar sedang aktif. Isi OPENAI_KEY di "
            + "environment server untuk mengaktifkan jawaban AI.";

    private static final Logger LOG = LoggerFactory.getLogger(OpenAiAssistantAdapter.class);
    private static final List<Rule> RULES = List.of(
            new Rule(List.of("tim", "anggota", "team"),
                    "Untuk membentuk tim yang seimbang, tentukan dulu target kompetisi dan kebutuhan perannya. Kombinasikan kemampuan "
                    + "teknis, desain/riset, dan presentasi. Gunakan Team Finder COMPETIA untuk membuat tim atau mengirim permintaan "
                    + "bergabung. Pastikan setiap anggota memahami komitmen waktu dan tanggung jawabnya."),
            new Rule(List.of("cv", "portofolio", "portfolio"),
                    "Portofolio kompetisi yang kuat memuat masalah yang diselesaikan, peran pribadi, proses, teknologi atau metode, "
                    + "hasil yang terukur, serta tautan demo atau dokumentasi. Jangan mengklaim peran yang tidak kamu lakukan."),
            new Rule(List.of("persiapan", "roadmap", "belajar"),
                    "Mulailah dengan membaca panduan resmi dan rubrik penilaian. Pecah persiapan menjadi: (1) memahami masalah dan "
                    + "kriteria, (2) riset serta pembagian tugas, (3) membuat solusi/prototipe, (4) uji dan revisi, lalu (5) latihan "
                    + "presentasi dan pemeriksaan berkas. Sisakan waktu sebelum deadline untuk finalisasi."),
            new Rule(List.of("rekomendasi", "cocok", "kompetisi"),
                    "Gunakan AI Matcher Studio untuk mendapatkan rekomendasi berdasarkan jurusan, minat, keterampilan, preferensi "
                    + "individu/tim, dan cakupan kompetisi. Periksa kembali persyaratan peserta, biaya, jadwal, serta informasi resmi "
                    + "penyelenggara sebelum mendaftar."),
            new Rule(List.of("deadline", "jadwal", "tanggal"),
                    "Catat deadline pendaftaran, batas pengumpulan karya, dan tanggal presentasi secara terpisah. Mode panduan ini "
                    + "tidak memiliki verifikasi jadwal real-time, jadi periksa tanggal terbaru di kanal resmi penyelenggara."));

    private final OpenAiChatClient chat;

    public OpenAiAssistantAdapter(OpenAiChatClient chat) { this.chat = chat; }

    @Override
    public Map<String, String> reply(String message) {
        if (chat.isConfigured()) {
            try {
                return Map.of("reply", chat.complete(SYSTEM_PROMPT, message, 0.55, Duration.ofSeconds(30)), "mode", MODE_AI);
            } catch (RuntimeException exception) {
                LOG.warn("AI assistant memakai fallback: {}", exception.getMessage());
            }
        }
        return Map.of("reply", fallback(message), "mode", MODE_FALLBACK);
    }

    static String fallback(String input) {
        String text = input.toLowerCase(Locale.ROOT);
        for (Rule rule : RULES) {
            if (rule.matches(text)) return rule.reply();
        }
        return DEFAULT_REPLY;
    }

    record Rule(List<String> keywords, String reply) {
        boolean matches(String text) { return keywords().stream().anyMatch(text::contains); }
    }
}

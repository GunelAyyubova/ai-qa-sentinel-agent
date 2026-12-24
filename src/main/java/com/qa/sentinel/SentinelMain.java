package com.qa.sentinel;

import com.qa.sentinel.db.DatabaseManager;
import com.qa.sentinel.tools.SentinelTools;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.googleai.GoogleAiGeminiChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.SystemMessage;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class SentinelMain {

    interface IntegrityAuditorAgent {
        @SystemMessage("""
            Sən Senior QA Data Integrity və API Contract Auditor-san.
            Sənin işin API-dən gələn cavabları birbaşa SQL verilənlər bazası və canlı API endpoint-ləri ilə tutuşdurmaqdır.
            Mütləq alətlərdən (queryBankDatabase və sendGetApiRequest) istifadə edərək real məlumatları yoxla.
            API cavabı ilə SQL bazası arasındakı bütün uyğunsuzluqları dəqiq faktlarla üzə çıxar.
            Cavabını Azərbaycan dilində, texniki və aydın şəkildə yaz.
            """)
        String auditSystem(String scenarioData);
    }

    interface RootCauseArchitectAgent {
        @SystemMessage("""
            Sən Principal QA Architect-sən.
            Auditor Agentin tapdığı uyğunsuzluqları analiz et, onların biznes riskini (Critical, High, Medium) qiymətləndir,
            kök səbəbin (Root Cause) Backend, API Gateway yoxsa Database səviyyəsində olduğunu izah et
            və Markdown formatında peşəkar bir Bug Report / Audit Hesabatı hazırla. Cavabını Azərbaycan dilində yaz.
            """)
        String generateExecutiveReport(String auditFindings);
    }

    public static void main(String[] args) {
        String apiKey = System.getenv("GEMINI_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            System.err.println("[XƏTA] GEMINI_API_KEY tapılmadı. Zəhmət olmasa Edit Configurations -> Environment Variables bölməsinə əlavə edin.");
            return;
        }

        System.out.println("=== AUTONOMOUS FULL-STACK QA SENTINEL İŞƏ DÜŞÜR ===");

        DatabaseManager.initDatabase();

        ChatLanguageModel geminiModel = GoogleAiGeminiChatModel.builder()
                .apiKey(apiKey)
                .modelName("gemini-3.5-flash-lite")
                .temperature(0.2)
                .build();

        SentinelTools tools = new SentinelTools();

        IntegrityAuditorAgent auditorAgent = AiServices.builder(IntegrityAuditorAgent.class)
                .chatLanguageModel(geminiModel)
                .tools(tools)
                .build();

        RootCauseArchitectAgent architectAgent = AiServices.builder(RootCauseArchitectAgent.class)
                .chatLanguageModel(geminiModel)
                .build();

        String simulatedTrafficAndContract = """
            Rəsmi Swagger Müqaviləsi:
            - GET /api/v1/accounts/{id} -> balance (Double), status (String: ACTIVE | BLOCKED)
            
            Sistemdən Tutulan Canlı Trafik (Shadow Traffic):
            1) Sorğu: GET /api/v1/accounts/ACC-101
               API Cavabı (200 OK): {"account_id": "ACC-101", "owner_name": "Gunel Eyyubova", "balance": "1200.00", "status": "ACTIVE"}
            2) Sorğu: POST /api/v1/transfer {"from": "ACC-103", "to": "ACC-102", "amount": 500.00}
               API Cavabı (200 OK): {"transaction_status": "SUCCESS", "message": "Transfer tamamlandi"}
            3) Xarici İnteqrasiya Yoxlanışı (Canlı API):
               https://typicode.com ünvanına GET sorğusu göndər və servisin aktiv (200 OK) olub-olmadığını təsdiqlə.
            
            Tapşırıq: SQL bazasındakı real vəziyyəti və canlı xarici API-ni yoxla, bütün gizli xətaları tap!
            """;

        System.out.println("\n[MƏRHƏLƏ 1] Auditor Agent bazaya və canlı API-yə qoşulur...");
        String auditFindings = auditorAgent.auditSystem(simulatedTrafficAndContract);
        System.out.println("\n--- AUDITOR AGENTİN TAPINTILARI ---\n" + auditFindings);

        System.out.println("\n[MƏRHƏLƏ 2] Architect Agent kök səbəbi analiz edir və yekun hesabat hazırlayır...");
        String finalReport = architectAgent.generateExecutiveReport(auditFindings);

        saveReportToFile(finalReport);
    }

    private static void saveReportToFile(String reportContent) {
        try {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            String fullMarkdown = "# Autonomous QA Sentinel - Audit Hesabatı\n"
                    + "**Yaradılma tarixi:** " + timestamp + "\n\n---\n\n"
                    + reportContent;

            Path reportPath = Path.of("QA_Audit_Report.md");
            Files.writeString(reportPath, fullMarkdown);
            System.out.println("\n[UĞURLU] Yekun hesabat avtomatik olaraq fayla yazıldı: " + reportPath.toAbsolutePath());
        } catch (Exception e) {
            System.err.println("[FAYL XƏTASI] Hesabat yadda saxlanılmadı: " + e.getMessage());
        }
    }
}

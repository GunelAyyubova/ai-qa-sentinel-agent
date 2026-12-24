package com.qa.sentinel.tools;

import com.qa.sentinel.db.DatabaseManager;
import dev.langchain4j.agent.tool.Tool;
import io.restassured.RestAssured;
import io.restassured.response.Response;

public class SentinelTools {

    @Tool("Bank verilənlər bazasında (accounts cədvəlində) məlumatları yoxlamaq üçün yalnız SELECT SQL sorğusu icra edir. Cədvəl sütunları: account_id, owner_name, balance, status.")
    public String queryBankDatabase(String sqlQuery) {
        System.out.println("\n[AGENT ALƏTİ -> SQL] İcra edilən sorğu: " + sqlQuery);
        String dbResult = DatabaseManager.executeReadOnlyQuery(sqlQuery);
        System.out.println("[SQL NƏTİCƏSİ] " + dbResult.trim());
        return dbResult;
    }

    @Tool("Verilən URL ünvanına GET sorğusu göndərir və HTTP status kodu ilə JSON cavabı qaytarır.")
    public String sendGetApiRequest(String url) {
        System.out.println("\n[AGENT ALƏTİ -> API GET] Sorğu göndərilir: " + url);
        try {
            Response response = RestAssured.given()
                    .relaxedHTTPSValidation()
                    .get(url);
            String output = "Status Code: " + response.getStatusCode() + "\nBody: " + response.getBody().asString();
            System.out.println("[API CAVABI] Status: " + response.getStatusCode());
            return output;
        } catch (Exception e) {
            return "API Sorğu Xətası: " + e.getMessage();
        }
    }
}

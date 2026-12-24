# Autonomous Full-Stack QA Sentinel (Multi-Agent System)

**Java + LangChain4j + Gemini AI + Rest Assured + SQLite** üzərində qurulmuş avtonom, Multi-Agent QA Audit və Data Integrity nəzarət sistemi.

## Layihənin Məqsədi
Müasir mikroservis və bank sistemlərində ən böyük risklər sadə UI xətalarından deyil, **API-nin 200 OK qaytardığı halda verilənlər bazasına səhv məlumat yazmasından (Silent Data Corruption)** və **Swagger müqaviləsi ilə real trafik arasındakı gizli uyğunsuzluqlardan (Contract Drift)** yaranır.

Bu layihə sistemin canlı trafikini analiz edən, birbaşa SQL verilənlər bazasına qoşulan və canlı API sorğuları atan **2 ixtisaslaşmış AI Agentdən** ibarətdir.

## Multi-Agent Arxitekturası

1. **Integrity Auditor Agent (Senior QA Data & Contract Auditor)**
   * Swagger spesifikasiyası ilə real API cavablarını müqayisə edir.
   * **Tool Calling (`@Tool`)** vasitəsilə özü dinamik `SELECT` SQL sorğuları yazır və təhlükəsiz **Read-Only** rejimdə bazadakı real məlumatları API cavabı ilə tutuşdurur.
   * `Rest Assured` aləti vasitəsilə xarici servislərin canlı statusunu yoxlayır.

2. **Root-Cause Architect Agent (Principal QA Architect)**
   * Auditor Agentin tapıntılarını analiz edir və biznes riskini (**Critical, High, Medium**) təyin edir.
   * Problemin kök səbəbini (Backend, API Gateway və ya Database) müəyyən edir.
   * Avtomatik olaraq **`QA_Audit_Report.md`** formatında icraçı hesabat yaradır.

## Texnologiyalar
* **Dil:** Java 17
* **AI Orchestration:** LangChain4j & Google Gemini API
* **API Testing:** Rest Assured
* **Database:** SQLite (JDBC Read-Only Sandbox)
* **Build Tool:** Maven

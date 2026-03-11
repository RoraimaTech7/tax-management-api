-- ==========================================================
-- ESTRUCTURA DE BASE DE DATOS: SISTEMA DE GESTIÓN FISCAL
-- ==========================================================

-- 1. MAESTRO DE CONTRIBUYENTES
CREATE TABLE "TAXPAYERS" (
                             "ID" RAW(16) DEFAULT SYS_GUID() PRIMARY KEY,
                             "TAX_ID" VARCHAR2(20) NOT NULL UNIQUE,
                             "FULL_NAME" VARCHAR2(150) NOT NULL,
                             "EMAIL" VARCHAR2(100) NOT NULL UNIQUE,
                             "ADDRESS" VARCHAR2(255),
                             "CREATED_AT" TIMESTAMP (6) DEFAULT CURRENT_TIMESTAMP
);

-- 2. USUARIOS DEL SISTEMA (SEGURIDAD)
CREATE TABLE "APP_USERS" (
                             "ID" RAW(16) DEFAULT SYS_GUID() PRIMARY KEY,
                             "TAXPAYER_ID" RAW(16) NOT NULL,
                             "EMAIL" VARCHAR2(100) NOT NULL UNIQUE,
                             "PASSWORD_HASH" VARCHAR2(255) NOT NULL,
                             "ROLE" VARCHAR2(50) DEFAULT 'ROLE_USER',
                             "IS_ACTIVE" NUMBER(1,0) DEFAULT 1,
                             "FULL_NAME" VARCHAR2(150),
                             "CREATED_AT" TIMESTAMP (6) DEFAULT CURRENT_TIMESTAMP,
                             CONSTRAINT "FK_APPUSER_TAXPAYER" FOREIGN KEY ("TAXPAYER_ID") REFERENCES "TAXPAYERS" ("ID")
);

-- 3. LIQUIDACIONES (ESTADOS DE CUENTA)
CREATE TABLE "SETTLEMENTS" (
                               "ID" RAW(16) DEFAULT SYS_GUID() PRIMARY KEY,
                               "TAXPAYER_ID" RAW(16) NOT NULL,
                               "FISCAL_YEAR" NUMBER(4,0) NOT NULL,
                               "BASE_AMOUNT" NUMBER(19,2) NOT NULL,
                               "INTEREST_AMOUNT" NUMBER(19,2) DEFAULT 0,
                               "TOTAL_AMOUNT" NUMBER(19,2) NOT NULL,
                               "STATUS" VARCHAR2(20) DEFAULT 'PENDING',
                               "CREATED_AT" TIMESTAMP (6) DEFAULT CURRENT_TIMESTAMP,
                               CONSTRAINT "FK_TAXPAYER" FOREIGN KEY ("TAXPAYER_ID") REFERENCES "TAXPAYERS" ("ID")
);

-- 4. TRAZABILIDAD Y LOGS (AUDITORÍA)
CREATE TABLE "SETTLEMENT_HISTORY" (
                                      "ID" RAW(16) DEFAULT SYS_GUID() PRIMARY KEY,
                                      "SETTLEMENT_ID" RAW(16) NOT NULL,
                                      "PREVIOUS_STATUS" VARCHAR2(20),
                                      "NEW_STATUS" VARCHAR2(20),
                                      "ACTION_TYPE" VARCHAR2(50) DEFAULT 'STATUS_CHANGE',
                                      "CREATED_BY" VARCHAR2(50) DEFAULT 'SYSTEM',
                                      "CREATED_AT" TIMESTAMP (6) DEFAULT CURRENT_TIMESTAMP,
                                      CONSTRAINT "FK_HISTORY_SETTLEMENT" FOREIGN KEY ("SETTLEMENT_ID") REFERENCES "SETTLEMENTS" ("ID")
);

-- 5. PAGOS RECIBIDOS
CREATE TABLE "PAYMENTS" (
                            "ID" RAW(16) DEFAULT SYS_GUID() PRIMARY KEY,
                            "SETTLEMENT_ID" RAW(16) NOT NULL,
                            "AMOUNT_PAID" NUMBER(19,2) NOT NULL,
                            "PAYMENT_METHOD" VARCHAR2(50) NOT NULL,
                            "REFERENCE_CODE" VARCHAR2(100) NOT NULL UNIQUE,
                            "PAYMENT_DATE" TIMESTAMP (6) DEFAULT CURRENT_TIMESTAMP,
                            "CREATED_AT" TIMESTAMP (6) DEFAULT CURRENT_TIMESTAMP,
                            CONSTRAINT "FK_PAYMENT_SETTLEMENT" FOREIGN KEY ("SETTLEMENT_ID") REFERENCES "SETTLEMENTS" ("ID")
);

-- 6. ÍNDICES DE RENDIMIENTO (OPTIMIZACIÓN DE BÚSQUEDA)
CREATE INDEX "IDX_SETTLEMENT_PERF" ON "SETTLEMENTS" ("TAXPAYER_ID", "FISCAL_YEAR", "STATUS");
CREATE INDEX "IDX_PAYMENT_SETTLEMENT" ON "PAYMENTS" ("SETTLEMENT_ID");
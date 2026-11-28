# Libya Construction ERP (`libya-construction-erp`)

نظام تخطيط موارد المؤسسات لقطاع المقاولات والإنشاءات في ليبيا — بنية Monorepo تجمع بين النواة الهندسية والمحاسبية (`Spring Boot 3 / Java 21`) ومحرك الذكاء الاصطناعي (`FastAPI / Python 3.11`) ولوحة التحكم (`React + TypeScript`) وتطبيق المواقع (`Flutter Offline-First`).

## توزيع المهام والملكية

| المسار | المسؤول | الوصف |
| :--- | :--- | :--- |
| `contracts/` | مشترك | عقود الربط (`ai_engine.proto` لـ gRPC و `schema.graphqls` لـ GraphQL) |
| `deploy/` | أنت | البنية التحتية (`podman-compose.yml` و `nginx.conf`) |
| `core-backend-spring/` | أنت (+ `domain/projects` لأيوب) | النواة الهندسية والمحاسبية (CQRS, RBAC, Strategy/Factory/Decorator/Adapter) |
| `ai-engine-fastapi/` | أيوب | محرك الذكاء الاصطناعي (Cost Prediction, OR-Tools, OCR, YOLO, Anomaly Detection) |
| `web-dashboard-react/` | مشترك | لوحة التحكم الويب (`accounting`, `executive` لك و `technical` لأيوب) |
| `mobile-field-flutter/` | أيوب | تطبيق المواقع الميداني (`SQLite/Drift` + GraphQL Sync) |

## آلية العمل في Git

- `main`: النسخة المستقرة الجاهزة للتسليم.
- `develop`: فرع التطوير التجميعي اليومي.
- `feature/core-accounting`: فرعك (`deploy/`, `core-backend-spring/`, `web-dashboard-react/src/modules/accounting`).
- `feature/ai-field-boq`: فرع أيوب (`ai-engine-fastapi/`, `mobile-field-flutter/`, `domain/projects`).

## التشغيل السريع (Podman)

```bash
cd deploy
podman-compose up -d --build
```

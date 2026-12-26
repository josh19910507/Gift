# 送禮媒合平台

前端 Vue 3 + Vite，後端 Spring Boot 3（Java 21），資料庫 H2（檔案模式，免安裝）。
使用者填心願清單，其他人瀏覽後認領送禮，可選擇匿名，收禮者不會知道送禮者身分。

## 功能

- 註冊 / 登入（JWT，密碼 BCrypt 雜湊）
- 心願清單：新增、編輯、刪除自己的心願（標題、說明、價格範圍、參考連結、場合）
- 瀏覽大家開放中的心願，認領送禮（可匿名、附祝福訊息）
- 我的禮物：我送出的、我收到的；收禮者可確認收到
- 示範資料：首次啟動自動建立 mei@example.com / kai@example.com（密碼 demo1234）與三個示範心願

## 本機執行

需求：JDK 21、Maven 3.9+、Node 20+

後端（http://localhost:8080）：

```bash
cd backend
mvn spring-boot:run
```

前端（http://localhost:5173，/api 自動 proxy 到後端）：

```bash
cd frontend
npm install
npm run dev
```

## API 一覽

| 方法 | 路徑 | 說明 | 需登入 |
| --- | --- | --- | --- |
| POST | /api/auth/register | 註冊 | 否 |
| POST | /api/auth/login | 登入 | 否 |
| GET | /api/auth/me | 目前使用者 | 是 |
| GET | /api/items/browse | 瀏覽開放中的心願 | 否 |
| GET | /api/items/mine | 我的心願 | 是 |
| POST | /api/items | 新增心願 | 是 |
| PUT | /api/items/{id} | 編輯心願 | 是 |
| DELETE | /api/items/{id} | 刪除心願 | 是 |
| POST | /api/gifts/send/{itemId} | 認領送禮（anonymous、message） | 是 |
| GET | /api/gifts/sent | 我送出的 | 是 |
| GET | /api/gifts/received | 我收到的 | 是 |
| POST | /api/gifts/{giftId}/received | 確認收到 | 是 |
| POST | /api/events | 建立新家邀請（產生分享代碼） | 是 |
| GET | /api/events/mine | 我的邀請（含回覆統計） | 是 |
| GET | /api/events/{id}/rsvps | 某活動的回覆名單 | 是 |
| DELETE | /api/events/{id} | 刪除邀請 | 是 |
| GET | /api/events/public/{code} | 公開邀請頁（含主辦人心願） | 否 |
| POST | /api/events/public/{code}/rsvp | 客人回覆參加（免登入） | 否 |

## 上線前注意

- 設定環境變數 `JWT_SECRET`（至少 32 字元隨機字串），不要用預設值
- `CORS_ORIGINS` 改成正式前端網域
- H2 適合開發與小規模使用；正式上線建議換 PostgreSQL（改 pom 依賴與 application.yml datasource）
- 目前不收集收件地址；若要實際寄送，需另外設計地址的收集與隱私保護（例如只給已認領的送禮者看）

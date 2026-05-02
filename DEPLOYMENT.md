# Backend deployment

## Runtime

- Java 8
- MySQL database `interview_questions`
- Redis
- HTTPS reverse proxy on the VPS, forwarding to the Spring Boot app

## Required environment variables

```text
DB_URL=jdbc:mysql://host:3306/interview_questions?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai
DB_USERNAME=...
DB_PASSWORD=...
REDIS_HOST=...
REDIS_PORT=6379
REDIS_PASSWORD=...
JWT_SECRET=replace-with-a-new-long-random-secret
JWT_EXPIRATION=3600000
CORS_ALLOWED_ORIGINS=https://your-cloudflare-pages-domain.pages.dev,https://your-custom-domain.example.com
ALIPAY_APP_ID=...
ALIPAY_MERCHANT_PRIVATE_KEY=...
ALIPAY_PUBLIC_KEY=...
ALIPAY_NOTIFY_URL=https://your-api-domain.example.com/api/alipay/notify
ALIPAY_RETURN_URL=https://your-frontend-domain.example.com/alipay/callback
WECHAT_MINIAPP_APP_ID=...
WECHAT_MINIAPP_APP_SECRET=...
```

Rotate any credentials that were previously committed into configuration files before going live.

## Database migration

Run `deploy-migration.sql` against the production database before starting the updated backend.

## Build

```bash
./mvnw clean package
java -jar target/offers_backend-0.0.1-SNAPSHOT.jar
```

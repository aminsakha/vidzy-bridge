## راهنمای دیپ‌لینک پرنده (Parandeh)

برای بنرهای جدید و کمپین‌ها از قالب HTTPS استفاده کنید. در بنر داخل اپ، لینک مستقیماً صفحهٔ مربوط را باز می‌کند. برای پیامک، ایمیل و شبکه‌های اجتماعی، مسیر جایگزین وب (pwaRedirectUrl) را پیش از انتشار تأیید کنید.

### قالب لینک

```text
https://kidzy.land/deeplink?schema=parandeh&redirectUrl={path}&pwaRedirectUrl={pwaPath}&forceOpenApp=true
```

در لینک پخش قصه، `productId` را به‌عنوان پارامتر جداگانهٔ لینک کمپین وارد کنید.

```text
https://kidzy.land/deeplink?schema=parandeh&redirectUrl=/stories&productId=12345&pwaRedirectUrl=/player/12345&forceOpenApp=true
```

### مسیرهای اندروید

| صفحه | مسیر داخل اپ | مسیر جایگزین وب در لینک‌های موجود |
| --- | --- | --- |
| خانه | `/home` | `/categoryList` |
| پلیر و جزئیات قصه | `/stories?productId={productId}` | `/player/{productId}` |
| همهٔ دسته‌بندی‌ها | `/categories` | نیاز به تأیید |
| قصه‌های یک دسته‌بندی | `/category/{categoryId}` | `/categoryList/{categoryId}` |
| قصه‌های یک شخصیت | `/characters/{characterId}` | نیاز به تأیید |
| پروفایل | `/profile` | `/account/profile` |
| علاقه‌مندی‌ها | `/faves` | `/account/favorites` |
| دانلودها | `/downloads` | نیاز به تأیید |
| جستجو | `/search` | نیاز به تأیید |
| فهرست چالش‌ها | `/challenges` | `/challenge` |
| جزئیات چالش | `/challenges/{challengeId}` | نیاز به تأیید |
| فهرست داستان‌های تعاملی | `/interactive-stories` | نیاز به تأیید |

شناسه‌ها را با عدد مثبت جایگزین کنید. برای دسته‌بندی فقط categoryId کافی است. لینک‌ها برای کاربران مهمان هم باز می‌شوند.

### سازگاری با لینک‌های داخل اپ

لینک‌های قبلی با پیشوند parandeh://web.parandehapp.ir همچنان برای استفاده داخل اپ و انتقال از صفحهٔ کمپین پشتیبانی می‌شوند.

```text
parandeh://web.parandehapp.ir/challenges
parandeh://web.parandehapp.ir/stories?productId=12345
```

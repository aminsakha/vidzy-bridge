## 🔗 راهنمای Deep Link پرنده (Parandeh)

## 🌐 لینک‌های مارکتینگ / وب

**(برای کمپین، SMS، ایمیل، بنر و وب)**

### 📌 Base URL (محیط اصلی - Production)

```text
https://kidzy.land/deeplink?schema=parandeh&forceOpenApp=true&market=https%3A%2F%2Fkidzy.land%2Fparandeh&redirectUrl=
```

### ▶️ پخش قصه

```text
https://kidzy.land/deeplink?schema=parandeh&forceOpenApp=true&market=https%3A%2F%2Fkidzy.land%2Fparandeh&redirectUrl=/stories?productId={productId}
```

#### خروج اختیاری از پلیر

با افزودن `exitRedirectUrl`، کاربر هنگام خروج از پلیر به آدرس مقصد هدایت می‌شود. این پارامتر اختیاری است.

```text
https://kidzy.land/deeplink?schema=parandeh&forceOpenApp=true&market=https%3A%2F%2Fkidzy.land%2Fparandeh&redirectUrl=/stories?productId={productId}&exitRedirectUrl=google.com
```

### 🏠 صفحه اصلی

```text
https://kidzy.land/deeplink?schema=parandeh&redirectUrl=/home
```

### 📖 صفحه جزئیات قصه

```text
for Java
https://kidzy.land/deeplink?schema=parandeh&forceOpenApp=true&market=https%3A%2F%2Fkidzy.land%2Fparandeh&redirectUrl=/details?productId={productId}

for .NET
https://kidzy.land/deeplink?schema=parandeh&forceOpenApp=true&market=https%3A%2F%2Fkidzy.land%2Fparandeh&redirectUrl=/details/{productId}
```

### 🗂 باز کردن دسته‌بندی

```text
https://kidzy.land/deeplink?schema=parandeh&forceOpenApp=true&market=https%3A%2F%2Fkidzy.land%2Fparandeh&redirectUrl=/category/{categoryId}

نکته : در نسخه جاوایی ما از آیدی استفاده میکنیم چیزی شبیه به 102350
ولی در نسخه دات نتی باید کد تگ تری رو بهش بدیم چیزی شبیه به 6946de36d7f66
```

### 👤 پروفایل کاربر

```text
https://kidzy.land/deeplink?schema=parandeh&forceOpenApp=true&market=https%3A%2F%2Fkidzy.land%2Fparandeh&redirectUrl=/profile
```

### ❤️ علاقه‌مندی‌ها

```text
https://kidzy.land/deeplink?schema=parandeh&forceOpenApp=true&market=https%3A%2F%2Fkidzy.land%2Fparandeh&redirectUrl=/faves
```

### 🏐 باز کردن چالش

```text
https://kidzy.land/deeplink?schema=parandeh&forceOpenApp=true&market=https%3A%2F%2Fkidzy.land%2Fparandeh&redirectUrl=/challenges
```

---

## ⚙️ دیپ‌لینک داخلی اپ

**(فقط برای استفاده داخل اپ)**  
⚠️ برای SMS و مارکتینگ استفاده نشود.

### 📌 Base URL (محیط اصلی - Production)

```text
parandeh://web.parandehapp.ir
```

### ▶️ پخش قصه

```text
parandeh://web.parandehapp.ir/stories?productId={productId}
```

با افزودن `exitRedirectUrl`، کاربر هنگام خروج از پلیر به آدرس مقصد هدایت می‌شود. این پارامتر اختیاری است.

```text
parandeh://web.parandehapp.ir/stories?productId={productId}&exitRedirectUrl=google.com
```

### 🏠 صفحه اصلی

```text
parandeh://web.parandehapp.ir/home
```

### 📖 صفحه جزئیات قصه

```text
for Java
parandeh://web.parandehapp.ir/details?productId={productId}

for .NET
parandeh://web.parandehapp.ir/details/{productId}
```

### 🗂 باز کردن دسته‌بندی

```text
parandeh://web.parandehapp.ir/category/{categoryId}

نکته : در نسخه جاوایی ما از آیدی استفاده میکنیم چیزی شبیه به 102350
ولی در نسخه دات نتی باید کد تگ تری رو بهش بدیم چیزی شبیه به 6946de36d7f66
```

### 👤 پروفایل کاربر

```text
parandeh://web.parandehapp.ir/profile
```

### ❤️ علاقه‌مندی‌ها

```text
parandeh://web.parandehapp.ir/faves
```

### 🏐 باز کردن چالش

```text
parandeh://web.parandehapp.ir/challenges
```

---

## ℹ️ نکات مهم

- `{productId}` شناسه قصه است (از تیم محتوا بگیرید)
- `{categoryId}` شناسه دسته‌بندی است
- لینک‌های بخش «دیپ‌لینک داخلی اپ» فقط مخصوص استفاده داخل اپ هستند
- مسیرهای پشتیبانی‌شده داخل اپ: `home`، `stories`، `details`، `category`، `profile`، `faves`، `challenges`
- لینک‌های ناشناخته در مرورگر باز می‌شوند.
- شناسه‌های نامعتبر در مسیرهای داخلی، بدون کرش نادیده گرفته می‌شوند.

```

```

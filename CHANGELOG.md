# Changelog

## 1.1.0
- مدت رانندگی حالا در هر روشن شدن ماشین از صفر شروع می‌شه، حتی اگه خاموش بودنش فقط چند ثانیه طول کشیده باشه؛ قانون ۱۰ دقیقه‌ای که سفر قبلی را نگه می‌داشت حذف شد (Every ignition starts a new trip; the 10-minute grace period that kept the previous trip is gone)
- دو نقطه‌ی ساعت هر ثانیه چشمک می‌زنه و نقش ثانیه‌شمار را دارد (The colon blinks once a second as a second hand)
- اگه موقع بیدار شدن موزیک پخش بشه، ساعت تا حدود دو دقیقه صبر می‌کنه و اگه موزیک قطع شد بالا میاد (If music is playing at wake-up, the clock waits and retries for about two minutes instead of giving up)
- سفر طولانی‌تر از ۲۴ ساعت دیگر بی‌صدا از صفر شروع نمی‌شود (A trip longer than 24 hours no longer restarts silently)
- شروع و پایان شب با دکمه‌های + و − دیگر نمی‌توانند یکی شوند (Night start and end can no longer be set equal)
- فایل LICENSE فقط متن MIT است تا گیت‌هاب آن را تشخیص بدهد؛ فونت Regular که استفاده نمی‌شد حذف شد (LICENSE is pure MIT again so GitHub detects it; the unused Regular font is gone)
- تست واحد برای تاریخ شمسی، متن و حالت‌های نور، و Gradle Wrapper اضافه شد (Unit tests for the Jalali date, text and brightness modes, and the Gradle Wrapper)

## 1.0.0
- اولین نسخه: ساعت کم‌نور برای مانیتور ماشین، به‌جای خاموش کردن صفحه (First release: a dim clock for the head unit instead of turning the screen off)
- ساعت بزرگ، تاریخ شمسی و مدت رانندگی؛ چهار حالت نور: عادی، کم، خیلی کم و خودکار (Big clock, Jalali date and drive time; four brightness modes: normal, low, very low and automatic)
- تمام‌صفحه با نوار بالای مخفی، و بالا اومدن خودکار بعد از خاموش و روشن شدن ماشین (Full-screen with the top bar hidden, and coming back by itself after the ignition cycle)

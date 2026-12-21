# Simple Orbital Laser (Fabric)

مود بسيط يضيف أمر `/leser` لإطلاق ليزر ممتد من السماء للأرض لمدة 5 ثوانٍ مع صوت رعد وضرر للكيانات داخل الشعاع.

## طريقة البناء على GitHub Actions
1. ارفع محتويات هذا المجلد إلى مستودع (Repository) على GitHub.
2. ادخل على تبويب **Actions**.
3. شغّل Workflow باسم **Build Fabric Mod** (أو سيشتغل تلقائياً عند الرفع على فرع `main`).
4. بعد انتهاء البناء، حمّل ملف `simplelaser-mod-jar` من قسم **Artifacts**.
5. فك الضغط وضع ملف `.jar` (اللي بدون `-sources`) داخل مجلد `mods`.

## تعديل الإصدار
إذا كنت تستعمل إصدار ماين كرافت مختلف، عدّل القيم في ملف `gradle.properties`:
- `minecraft_version`
- `yarn_mappings`
- `loader_version`
- `fabric_version`

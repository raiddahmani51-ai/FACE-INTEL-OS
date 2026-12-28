# دفعة أساس الهاتف الثانية

أضيفت مكونات:
- StorageManager: عمليات ملفات ضمن مجلد محدد مع منع الخروج من المسار.
- AppManager: سجل حالات التطبيقات.
- SecurityManager: قواعد سماح ومنع افتراضية بالمنع.
- UpdateManager: تتبع حالة تحديث.
- NetworkManager: نموذج حالة اتصال.
- BatteryManager: نموذج حالة بطارية مع التحقق من القيم.
- EventManager: نشر أحداث داخلية للمستمعين.

## حدود التنفيذ
هذه مكونات برمجية أساسية داخل المشروع وليست خدمات نظام Android فعلية.
AppManager لا يثبت تطبيقات Android، وNetworkManager وBatteryManager لا يقرآن العتاد،
وUpdateManager لا ينزّل أو يثبت تحديثات النظام.
StorageManager ينفذ عمليات ملفات فعلية داخل المجلد الذي يُمرر إليه.
SecurityManager لا يحل محل أمان Android أو SELinux.

## التحقق
توجد اختبارات JUnit ضمن PhoneManagersTest.kt.
يجب انتظار نتيجة GitHub Actions قبل اعتبار الدفعة ناجحة.

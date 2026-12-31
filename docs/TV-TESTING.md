# בדיקת NakashTV על סטרימר

מכשיר הבדיקה: Android TV API 34, ARM64, 1920×1080. האמולטור הקודם היה Android רגיל במצב אופקי ואינו סביבת הבדיקה הנוכחית.

## מסלול המשתמש

1. התחברות עם כתובת שרת, שם משתמש וסיסמה. הפרטים נשמרים מוצפנים במכשיר.
2. ניווט בחצים, OK וחזרה; כל פעולה צריכה לעבוד בלי מסך מגע.
3. ערוצים חיים: בחירת קטגוריה, מועדפים, לחיצה ארוכה להסתרה ולבחירת מקור, פתיחת הנגן, זפזופ וחזרה.
4. לוח שידורים: בחירת ערוץ ותאריך; תוכנית נוכחית לשידור חי ותוכנית זמינה בארכיון לצפייה מהתחלה.
5. סרטים: חיפוש וסינון, פרטי סרט, צפייה, דילוג, אודיו וכתוביות, חזרה והמשך צפייה.
6. סדרות: בחירת עונה, פתיחת פרק, סימון נצפה והמשך צפייה.
7. הוספה לרשימה ובדיקת הופעת התוכן ב״הרשימה שלי״.
8. הגדרות: רענון תכנים ושחזור ערוצים שהוסתרו.

## בדיקה אוטומטית

`TvSmokeRunner` הוא runner לבדיקת ממשק עם נתונים סינתטיים. הוא מסרב לפעול אם קיים חשבון שאינו חשבון הבדיקה שלו. יש להריץ אותו רק על אמולטור מבודד. הוא בודק מסכי כניסה, סרט, סדרה, מועדפים, לוח והגדרות; הוא אינו מאמת ניגון מול ספק.

בנייה: `./gradlew assembleDebug assembleDebugAndroidTest testDebugUnitTest`

לאחר התקנת שני קובצי ה־APK באמולטור הבדיקה:
`adb shell am instrument -w tv.nakash.test/tv.nakash.TvSmokeRunner`

Account-flow regression (on an isolated emulator only):
`adb shell am instrument -w -e suite account tv.nakash.test/tv.nakash.TvSmokeRunner`
Checks both server presets (ilvip.net is preselected), manual URL retention, all three inputs above the keyboard,
logout cancellation, local cleanup, and a second account without stale login/profile state.
Use `-e suite keyboard` for just the server/keyboard checks on a compact display.

צילומי הבדיקה נשמרים בתיקיית הקבצים החיצוניים של אפליקציית הבדיקה. חשבון הבדיקה נמחק בסיום ריצה מוצלחת.

## לפני אישור להפצה

יש להשלים בדיקת חשבון אמיתי ונתוני ספק, בדיקת ניגון ממושך, מקורות גיבוי, ארכיון ופורמטי וידאו שונים על סטרימר פיזי. אמולטור אינו תחליף לבדיקת פענוח חומרה או ביצועי מכשיר חלש.

# Abhi ki haalat (8 December 2026)

## Ho gaya

- Naya design: 5 screens, teen bhashayein.
- Poora Android code likha gaya.
- Design wala font aur size app mein lagaye gaye.
- Code `hariom180/Block-scroll-pg` repo ki `ruko` branch mein hai.
- GitHub Actions par pehli Android build safal: test pass, debug APK bani (7 December 2026).

## Chal rahi dikkat (8 December 2026)

- **Lakshan:** "Allow restricted settings" dene ke baad Accessibility switch ON karte hi kuch second me wapas OFF ho jata hai. User ka andaza: service crash ho rahi hai.
- **Kaaran abhi pata nahi.** Code padhkar koi pakka crash nahi mila. `disableSelf` kahin nahi hai.
- **Kiya gaya (compile nahi hua, sirf GitHub Actions build se jaanchna hai):**
  - `RukoApp.kt` (naya): kisi bhi crash ko `data/CrashLog.kt` ke zariye phone par `last_error.txt` me likhta hai.
  - `BlockerService.kt`: `onServiceConnected`, har event, ticker aur scan ka natija ab try/catch me. Error likha jata hai, service crash nahi hoti.
  - Setup screen par "Service ka log" card dikhta hai (Ruko app ke andar, Settings page me nahi). Usme "app process started", "service connected", "onUnbind", "onDestroy" aur koi ERROR time ke saath likha hota hai. Copy kar sakte hain, hata sakte hain. Text `Strings.kt` me teeno bhasha me.
  - Pehli APK me sirf crash likhta tha. User ko card nahi dikha, isliye ab har step ka log hai. Dikkat theek hone par log card hata dena.
  - Log padhne ka tareeka: "connected" ke baad "onUnbind/onDestroy" bina ERROR = system ne khud band kiya (phone ka battery manager). ERROR dikhe = us error ka fix. "connected" hi nahi = service bind hi nahi hui (manifest ya service config).
- **Teesra Setup step "Phone इसे बंद न करे" jodna** (purane app me tha): battery optimization se chhoot (`REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`), Xiaomi Auto-start aur Battery saver ke buttons (na mile to App info khulta hai). Purane app me bhi service ki yahi dikkat aati thi, to wajah code se zyada HyperOS ka battery manager ho sakti hai. Abhi jaancha nahi.
- **Purane app ka ek aur tareeka (Ruko me NAHI jodha):** ek ongoing chhota notification "background me chal raha hai" (POST_NOTIFICATIONS chahiye). Zaroorat pade to jodna.
- **Agla kadam:** nayi APK install karo (pehle purana uninstall), switch ON karo, app kholo. Setup screen par error dikhe to uska text yahan bhejo. Uske hisaab se asli fix.
- **Phone ke kaaran bhi ho sakta hai** (agar error card khali rahe): battery "No restrictions", Auto-start ON, Recents me app lock.

## Jaancha NAHI gaya

- Kisi phone ya emulator par app nahi chala.
- Shorts, Reels, Spotlight ki pehchaan asli apps par test nahi hui.

## Agla kaam (is kram mein)

1. Phone par install karke har screen aur teeno bhasha dekhna.
2. Teeno apps mein rok test karna. Na lage to view ID dekhne wala chhota tool jodna.
3. Raat ki rok, sakht mode, swipe seema, chhoot khatam hona test karna.
4. Release signing key aur store listing (jab publish karna ho). Store ke Accessibility
   service niyam publish se pehle padhein.

Alag `ruko` repository abhi nahi bani hai. User banaye to code wahan le jaana hai.

## Design ka link

https://claude.ai/artifact/UTtwo17bQxBLpyMfx3MGyw (sirf owner ke account se khulega, jab tak share na ho)

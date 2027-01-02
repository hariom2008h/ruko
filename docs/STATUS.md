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
- **Log ka nateeja (9 Dec, Redmi Note 13 Pro, HyperOS, Android 15):** Accessibility ON karte hi OFF. Log me sirf "app process started". "service connected", "onUnbind", "onDestroy", ERROR kuch nahi. Matlab service ka code chala hi nahi; process start hote hi phone ne use maar diya hoga (sabse sambhav: naya package `com.ruko.app` hai, to HyperOS ne Autostart/Battery ki purani settings nahi maani). Ab app start par pichhle process ke band hone ki wajah bhi log me likhti hai ("earlier process ended ..."). Agla kadam: Ruko ke liye Autostart ON + Battery "No restrictions" + Recents me lock, phir dobara test.
- **Boot receiver (10 Dec):** purane Shorts Blocker me `RECEIVE_BOOT_COMPLETED` + `BootReceiver` tha, Ruko me nahi. Xiaomi ki Auto-start list aise hi apps se banti hai, to shak hai ki bina iske HyperOS Ruko ko background me start nahi hone deta. Ab `service/BootReceiver.kt` hai (restart ke baad service OFF ho to reminder). Purane app se baaki background cheezein (ongoing notification, `onUnbind` par alarm, `stopWithTask`, Autostart/Battery buttons, bhaari accessibility flags nahi) Ruko me pehle se mirror hain. Poora purana `ShortsBlockerService` (1473 line) NAHI liya: usme password UI, friction rules, Telegram/update (INTERNET) hai, jo Ruko ke faisle ke khilaaf hai. Agar boot receiver se bhi dikkat na jaaye to agla kadam: khaali minimal service ka test APK, phir purana service verbatim.
- **Naye screens ka design:** Claude Design canvas "Ruko permission screens": https://claude.ai/artifact/JfET9EDxAGAgdWi2zeuKqy (sirf owner ke account se khulega jab tak share na ho). 4 screens: Setup (teen anumati), Xiaomi/HyperOS madad, Service band hone par (aur dono notification), Detection tools. Source repo me `design/permissions/`. Code me abhi Setup ka teesra card aur Detection screen hain; "Xiaomi madad" screen aur "Service band" Home banner ABHI CODE ME NAHI HAIN. Design par user ki haan milne ke baad banana.
- **ASLI WAJAH MILI (11 Dec, user ne bataya):** "Accessibility turant band ho jaati hai" wali saari testing Redmi Note 13 Pro par bani **Guest user** ke andar ho rahi thi. Wahi Ruko ka build phone ke **original (owner) user** me bilkul sahi chala, Accessibility ON raha. Matlab Ruko ke service code/config me koi bug nahi tha; guest/doosre user me service band ho rahi thi (shayad HyperOS/Android guest ke niyam; exact karan pakka nahi). Ruko ka service code is wajah se mat badlo. Aage ka test hamesha original user me karo. Baaki: `old-code-test` branch ab zaroori nahi. User ne 12 Dec ko hatane ko kaha. Mere tools se delete NAHI ho paya (GitHub API ka write raasta proxy ne roka, `git push --delete` beech me toot gaya), isliye user haath se hataye: github.com/hariom2008h/ruko/branches me `old-code-test` ke saamne bin icon. Jab hat jaye to ye line aur `Purane code ka TEST build` wali baat purani maan lo. Branch Ruko ke `main` ko chhoti bhi nahi, aur uska workflow sirf us branch par push hone par chalta tha.
- **Purane code ka TEST build (11 Dec):** user ne do baar kaha ki purane Shorts Blocker ka background code copy karo. Poora copy Ruko me nahi kiya (password UI, Telegram/update network code, INTERNET permission Ruko ke faisle ke khilaaf). Uski jagah alag branch `old-code-test` (is repo me, Ruko se alag, kabhi merge nahi hogi) me purana code jyon ka tyon rakha, sirf `applicationId = com.ruko.oldtest` aur naam "OLD code TEST". Keystore/token/Telegram secret shamil nahi. Purane repo ka `gradle-wrapper.jar` Gradle ki official list me nahi mila, isliye hata diya; CI system Gradle 9.3.1 se build karta hai. Build success, artifact `old-code-test-apk`. Matlab: agar ye APK bhi Accessibility ON nahi rakh paata to dikkat code me nahi, phone/HyperOS ke naye-app niyam me hai. Agar ye theek chalta hai to farak Ruko ke code/config me hai aur ab diff karke dhundhenge. Natija user se aane par yahan likho.
- **Log 2 (9 Dec, 16:29):** Autostart/Battery ke baad bhi sirf "app process started". "earlier process ended" line nahi aayi, to process maara nahi gaya; service ko system ne bind hi nahi kiya. Isliye: (1) `accessibility_service.xml` ko purane chalte app jaisa kiya (`flagDefault`, `summary`), (2) `service/Diagnostics.kt`: log me "restricted settings: allowed/NOT allowed", "system lists Ruko's service: flags=...", "switch changed, Ruko on: true/false" (switch ON/OFF ka time), aur "service onCreate". Test ka tareeka: nayi APK, pehle Ruko kholo (observer chalu), phir Settings me Accessibility ON, OFF hone do, Ruko kholo, log bhejo. "Allow restricted settings" har reinstall par dobara karna padta hai.
- **Gemini ki HyperOS report (`docs/HYPEROS_REPORT.md`) ka Ruko se milan (9 December):**
  - `startForeground()` crash: Ruko me kabhi tha hi nahi (sirf `notify`). Theek.
  - `rootInActiveWindow` background thread par, sirf target apps me, 400 ms gap, ek saath ek scan: Ruko me pehle se hai.
  - Flags `flagRetrieveInteractiveWindows` / `flagIncludeNotImportantViews`: Ruko me nahi hain, sirf `flagReportViewIds`. Theek.
  - **Asli kami mili aur theek ki:** `handleEvent` har app ke har event par `isKeyboard()` (system ko call) main thread par chalata tha. Ab pehle target jaanchta hai, aur `isKeyboard` sirf non-target ki WINDOW_STATE_CHANGED par.
  - Ongoing notification: jodi (neeche).
  - Autostart page: Xiaomi ke liye hai. Dusre brands (Oppo, Vivo, Samsung...) ke intents Gemini ki report me hain, jab zaroorat ho tab jodna.
  - `stopWithTask="false"`: jodi, par Gemini ka dava ki isse Recents se swipe par service bachti hai, shaayad sahi nahi (accessibility service system bind karta hai). Asar nahi pata.
- **Hamesha dikhta notification (naya, compulsory):** purane Shorts Blocker me service isi se band nahi hoti thi (user ne batakar compulsory rakha tha). Ruko me ab service ON hote hi "रुको चालू है" quiet notification (`Reminder.showRunning`, IMPORTANCE_MIN, ongoing) dikhta hai. Notification ki anumati ke bina Setup ka Start nahi chalta aur Setup screen wapas aati hai. Jaancha nahi: kya isse HyperOS par service band hona ruk jata hai.
- **Reminder notification (naya):** service Android ne disconnect ki (`onUnbind`) to 30 second baad "Accessibility बंद है" notification aata hai, dabane par Accessibility settings khulti hain. Har 30 second par dohrata hai, kul 10 baar (`service/Reminder.kt`). Service wapas ON hote hi band. Agar phone poora app force-stop kare to alarm bhi chala jata hai, tab reminder nahi aata. Notification ki anumati Setup ke teesre card me ("Notification की अनुमति", Android 13+ me zaroori).
- **Detection tools (naya):** Rules screen ke neeche "पहचान जाँचने के tools". Report chalu karo, Shorts/Reels dekho, wapas aakar Copy karo. Report me sirf class, view ID aur size hota hai, screen ka text ya description nahi. "Apne view ID jodo": har app ke liye ID ka hissa (kam se kam 4 akshar), built-in rules ke saath match hota hai, par SAFE screen par rok nahi lagti. Code: `core/Detection.kt` (`parseExtra`), `service/ScreenScanner.kt`, `data/DetectionReport.kt`, `ui/DetectionScreen.kt`. Report chalu rehne par thodi battery lagti hai, kaam hone par band karo.
- **Jaancha NAHI gaya:** reminder aur detection report asli phone par nahi chale, sirf build aur unit test pass hue.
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

## Detection: report kaise bani aur platform ki view ID badal jaye to (11 Dec, user ka sawaal)

**Report kaise banti hai:** Rules -> Detection tools me "Detection report" ON karo. Tab har baar jab Ruko YouTube/Instagram/Snapchat ki screen scan karta hai (kam se kam 1.5 second ke gap par), `ScreenScanner.playerOnScreen` screen ke dikhne wale views ko chalta hai (max 2000). Har view ke liye `Detection.classify` PLAYER / SAFE / OTHER batata hai. Report me sirf wo lines aati hain jo bade (screen ke chauthai hisse se zyada) ya pehchane hue hain: `class | id | chaudai x lambai | kind`. Upar ek line: time, app, screen size. Neeche: "PLAYER found", "no player" ya "safe screen, no pause". Screen ka text/description kabhi nahi likha jata. File `detection_report.txt`, app ke private folder me, aakhri 6000 akshar.

**Kamzori (sach):** YouTube ki pehchaan sirf view ID se hai (`reel_recycler`, `shorts_*player`). Instagram/Snapchat me ID ke saath description ("reels", "clips", "spotlight") bhi dekhta hai, par wo app ki bhasha par nirbhar hai (Hindi me nahi milega). ID kisi bhi app update par badal sakti hai.

**Abhi maujood bachaav:** (1) Detection tools me "extra IDs" box: nayi ID user khud daal sakta hai, naya APK nahi chahiye. (2) Report se pata chalta hai kaunsi ID daalni hai. (3) Poora screen bhar player hona (75%) alag se check hota hai.

**Aage ke idea (user ne abhi chuna nahi, kuch bhi bana nahi):**
- E. Report ki header me target app ka version likhna, taaki pata chale kis update se tuta. Chhota kaam.
- A. ID-se-azaad dusra signal: scroll hone wali list jisme ek hi child lagbhag poori screen ka ho (Shorts/Reels/Spotlight pager ki pehchaan). Pehle sirf "shadow mode" me: report me likho ki "pager jaisa dikha par classify ne nahi pakda", pause na karo. Asli phone par jaanch ke baad hi chalu karo (CLAUDE.md niyam). False positive ka khatra: story viewer, full-screen cheezein.
- B. Internet se ID list laana: INTERNET permission chahiye, Ruko ke "kuch bahar nahi jaata" waade ke khilaaf. Sirf user ke kehne par.
- C. Tez update tareeka: rules ek hi file `Detection.kt` me, test ke saath. Toot-ne par user report bheje, ID badli jaye, GitHub Actions kuch minute me APK bana de.

## Bada vision: ID apne aap seekhna, bina naye APK ke (11 Dec, user ka sawaal; SIRF IDEA, kuch bana nahi, faisla baaki)

User chahta hai: users badhein to view ID apne aap detect hon, database me chali jayein, har baar naya APK na nikalna pade, Shorts/Reels/Spotlight kabhi blocking band na ho, aur Stories/Camera par galti se block na ho.

**Sach:** "kabhi fail na ho" mumkin nahi (app update, A/B test me alag users ko alag ID, ID ka naam badalna). Mumkin hai: jaldi pakadna, jaldi theek karna, aur galti ka nuksaan chhota rakhna. Dono galtiyan ek saath zero nahi hoti: galat block (Stories/Camera) aur chhoota block (Shorts nikal gaya). Faisla chahiye ki kaunsi zyada buri hai. Suggestion: galat block ko zyada buri maano, "Ruko ne galat roka" ka button rakho.

**Kaise ban sakta hai (charan):**
1. Rules server par (ek table: app, app version, PLAYER ID, SAFE ID). App din me ek baar signed JSON laaye. Chhote staged rollout se (pehle thode users), rollback ke saath.
2. Device par ID-se-azaad signal (scroll hone wala pager, ek page poori screen) + app ka version, report me.
3. Users se anonymous report (sirf app, version, ID, class, size; koi text/user pehchaan nahi), pehle opt-in. Jab kai alag devices wahi ID dikhayein tab "candidate" bane. Shuru me insaan (user) review kare, bharosa hone par hi poori tarah automatic.
4. Surakha: SAFE list hamesha PLAYER par bhaari rahe, server sirf PLAYER ID jod sake (SAFE hata na sake), kam se kam kitne alag devices chahiye (zehar daalne se bachne ke liye), rules par signature, kill switch. Ruko sirf 3 target apps scan karta hai, to galti ka daayra chhota hai.
5. Tootne ka pata: "pager jaisa dikha par PLAYER nahi mila" ka ginti, jo badh jaye to alert.

**Keemat/shart:** INTERNET permission chahiye (abhi Ruko me nahi hai, "kuch bahar nahi jaata" ka waada badalna padega, user hi faisla kare). Data jama karna DPDP ke daayre me aa sakta hai: pehle notice/consent, koi user pehchaan nahi. Backend ke liye user ka Supabase (Kamhai wala) ek option hai; ya GitHub par signed `rules.json` (bina database ke sabse sasta shuruaat).

**Sujhaya raasta:** Charan 0 (abhi, bina internet): app version report me, shadow pager signal, "galat roka" button. Charan 1: user ke kehne par INTERNET + signed rules.json (haath se update, app bas laaye). Charan 2: anonymous opt-in reports + server par candidate ginti, insaan review ke saath. Charan 3: jab kaafi users aur bharosa ho, tab auto-promotion.

## Signed rules + INTERNET (11 Dec, user ki "haan": internet permission theek, DPDP ke andar chalega)

**User ka faisla:** INTERNET permission do, aur DPDP Act ke daayre me aaye to bhi theek. `CLAUDE.md` ka rule isi ke mutabik badla gaya.

**Kya ban gaya (CI me test + build pass, commit 680a03c; PHONE PAR JAANCHA NAHI):**
- Manifest me `INTERNET`. `service_description` sach rakha: screen ka kuch save/bheja nahi jata, Ruko sirf signed view-ID list download karta hai.
- `rules/rules.txt` (shuru me khaali, `version 1`) + `rules/README.md` (phone se edit karne ka tareeka). Format: `version 3`, `youtube player new_pager`, `instagram safe story_card`. Ye file sirf JODTI hai; app ke andar ke pakke SAFE rules hata nahi sakti, aur SAFE hamesha PLAYER par bhaari rehta hai.
- `core/RuleSet.kt`, `core/RulesVerifier.kt`, `data/RemoteRules.kt` (upar ARCHITECTURE me). Din me ek baar fetch (fail ho to 1 ghante baad dobara), purane version par wapas nahi jata, sab kuch "Service ka log" card me likhta hai (`rules: ...` lines). Request me koi ID/cookie nahi, user agent sirf "Ruko" (default se phone ka model leak hota). Server (GitHub) ko network address dikhta hai, jo har request me hota hai.
- `Detection.classify` me `extraSafeIds`. `BlockerService` me rules mile-jule (user ke extra IDs + rules ke).
- Detection report ki pehli line me ab target app ka version aur rules ka version aata hai (`app v19.x, rules v0`). Report me `pager-like:` line (ID-se-azaad signal) aur "pager-like view hai par PLAYER nahi mila: shayad ID badli" ka sandesh. Ye SIRF report me hai, kuch pause nahi karta.
- `.github/workflows/sign-rules.yml`: `rules/rules.txt` badalne par `rules.txt.sig` banata hai. Secret `RULES_SIGNING_KEY` na ho to kuch nahi karta (chalaya, "No signing key yet" aaya). `build.yml` ab `rules/**` badalne par APK dobara nahi banata.
- Tests: `RulesTest.kt` (parse, galat file, safe > player, signature sahi/galat/bina key, pager signal).

**ROKA HUA (user ke kehne par):** signing key banana aur uska private hissa GitHub secret `RULES_SIGNING_KEY` (repo `hariom2008h/ruko`) me rakhna. Ek safety check ne block kiya, isliye maine dusre tareeke se koshish NAHI ki. Jab tak ye nahi hota: `RemoteRules.PUBLIC_KEY` khaali, app kuch download nahi karta, `rules.txt.sig` nahi hai. Key banane ke baad: (1) public key (base64) `PUBLIC_KEY` me, (2) `rules.txt.sig` banwana (workflow "Sign rules" ko `Run workflow` dabao), (3) ek test rules file chala kar "Service ka log" me `rules: updated to version N` dekhna, (4) rules wala kaam phone par pakka karna. Private key kabhi repo ya chat me nahi aani chahiye.

**Abhi baaki (user ki "haan" aur design ke baad):**
- "Ruko ne galat roka" button (overlay ka UI badalna: pehle design, WORKFLOW.md).
- Charan 2: users se anonymous opt-in reports (backend, DPDP notice + consent screen, design pehle). Charan 3: server par candidate ginti, phir auto-promotion.
- Pager signal ko report se aage pause tak tabhi badhana jab asli phone par jaanch ho jaye.

## Faltu buttons hatana: har phone par sirf kaam ke button (11 Dec, user ka sawaal; SIRF PLAN, kuch bana nahi)

**Samasya (sach):** abhi Setup ke teesre card me "Auto-start" aur "Battery saver" ke do button HAR phone par dikhte hain. Xiaomi ke bahar wo `openOrAppInfo` se sirf App info khol dete hain. User ko ye unprofessional lagta hai (HyperOS par battery optimize wala option bhi nahi dikhta).

**Android kya padh sakta hai:**
- Battery optimization: padh sakte hain (`PowerManager.isIgnoringBatteryOptimizations`, code me pehle se). Ho chuka to tick dikhao.
- Auto-start: ON/OFF padhne ka koi public Android tareeka NAHI. Sirf yeh pata chal sakta hai ki phone par company ki wo screen khul sakti hai ya nahi (`resolveActivity`; Android 11+ me uske liye `<queries>` me company ka package likhna padega, warna galat "nahi hai" aayega). Hidden tareeke (jaise Xiaomi AppOps) supported nahi, upar se bharosa nahi; unpar nirbhar nahi hona.
- "Accessibility ON karte hi OS khud battery/auto-start de deta hai": kuch phones par ho sakta hai, jaanchaa nahi hai. Battery wali me tick se apne aap pakda jayega; auto-start wali me nahi, use natije se dekhna padega.

**Plan:**
1. `core/Oem.kt` (Android se alag, tests ke saath): `Build.MANUFACTURER` se tay kare ki kaunsi screens is company ke liye hain (Xiaomi/Redmi/Poco, Oppo/Realme/OnePlus, Vivo, Huawei/Honor, Samsung...). Components purane app ke `openAutoStartSettings` aur `docs/HYPEROS_REPORT.md` se; JAANCHE NAHI GAYE.
2. Button tabhi dikhe jab (a) phone us company ka ho, (b) screen khul sake, (c) abhi zaroorat ho. Warna button dikhe hi nahi.
3. Setup do hisse: "Zaroori" (Accessibility, Overlay, Notification: sab phone par) aur "Ruko band ho jaye to" (battery, auto-start), jo chhupa rehta hai aur tab khulta hai jab phone aggressive company ka ho ya Ruko ne khud dekha ki service bina wajah band hui (`ApplicationExitInfo` aur Reminder pehle se hain). Saaf phone (Pixel, Motorola) par kuch extra nahi.
4. Har OS par jaanchna mumkin nahi (sirf user ka Redmi Note 13 Pro hai). Isliye galti hone par button bas chhupe, kuch toote nahi. Log me "Phone info" line jodna (company, model, Android version, kaunsi screens khul sakti hain) taaki kisi aur phone par APK chala kar wo line bheji ja sake.
5. Design pehle (WORKFLOW.md): Setup ka naya design dikhao, user ki "haan" ke baad code. Aage chalkar anonymous reports me bhi ye "phone info" aa sakti hai.

## Alag-alag phone/Android version par jaanchna, free (11 Dec, user ka sawaal; web search se, shartein badalti rehti hain)

Koi ek free service nahi jo har company ki ROM (HyperOS, ColorOS, Funtouch/OriginOS, One UI, Realme UI) har Android version par muft chalaye.
- **Samsung Remote Test Lab:** free, asli Samsung phone browser se, roz limited free credits. Sirf Samsung (One UI).
- **Firebase Test Lab (Spark, free):** roz kul 15 test run (10 virtual + 5 asli device). Automatic test; "Android Device Streaming" me interactive 30 minute/mahina free. Device list dekhni padegi ki kaunsi company ke phone hain (jaanchi nahi).
- **AWS Device Farm:** ek baar ka free trial (1000 device minute, limited-time offer; normal 250), baad me $0.17/minute. Asli devices par interactive access bhi hai.
- **BrowserStack App Live:** free trial bahut chhota (ek purane review me 30 minute). Xiaomi me purane Redmi model dikhe; HyperOS wale hain ya nahi, jaanch nahi.
- **Emulator (Android Studio, ya GitHub Actions me, repo public hai):** har Android version (26 se 36) free, par SIRF stock Android: "company ki screen na ho to button chhupe" wali jaanch ho sakti hai, company ki screen khulti hai ya nahi ye nahi. GitHub Actions me emulator chalana abhi set nahi kiya.
- **Asli log (sabse sahi):** dost/parivaar ke alag-alag phone par APK chala kar "Phone info" line bhejna (plan upar). 
- **dontkillmyapp.com:** company-wise data aur JSON API (har company ka alag JSON), unka tareeka: credit dena aur unhe email karna. Is data se table shuru karna, par Ruko ka apna "screen khulti hai to hi button" check zaroori rahega. Kuch open-source libraries bhi har company ke kai known screens ek-ek karke try karti hain aur na mile to fallback karti hain; wo screens OS version ke saath badalti hain.
Purane Shorts Blocker se sirf screens ke NAAM ki shuruaati list li jayegi, uska "sab ko sab button dikhana" wala tareeka nahi.

## User ka faisla: jo screen khul nahi sakti uska button nahi (11 Dec, 17:00)

User ne pakka kiya: agar phone me wo setting screen hai hi nahi aur app use khol nahi sakti, to button dikhana hi nahi. Isi rule par Setup banega. Dhyan rakhne ki baatein (jab code likho):
- `<queries>` me har company ka package/intent likhna zaroori, warna Android 11+ par screen hone par bhi "nahi hai" aayega aur sahi button chhup jayega.
- Screen "khul sakti hai" (resolve) hone ka matlab "khulegi hi" nahi: khulte waqt error aaye to try/catch, App info par bhejna, aur wo button agli baar na dikhana.
- Screen hone par bhi button tabhi jab zaroorat ho (jaise battery pehle se theek ho to tick, button nahi).
- Ulta khatra: phone me setting hai par hamari list me nahi (nayi company ya badla hua raasta) to button nahi dikhega. Isliye ek chhota "Ruko band ho jata hai?" madad wala link rakho jo App info/battery settings khole.

## Idea: padhai ka dekh rahe ho to na roko, warna roko (12 Dec, user sirf DISCUSSION kar raha hai; kuch bana nahi, faisla nahi)

User ka idea: bachche (padhne wale) YouTube par zyada padhai ki cheezein dekhte hain. Padhai ka ho to Ruko na roke, padhai ka na ho to roke.

**Pehle ki baat:** Ruko normal YouTube videos (lambe lecture) ko rokta hi nahi, sirf Shorts/Reels/Spotlight. Sawaal sirf padhai wale Shorts ka hai.

**Rukawat:** "padhai ka hai ya nahi" jaanne ke liye video ka title ya channel ka naam padhna padega, yaani screen ka text. Abhi ka waada (CLAUDE.md): screen se sirf view ID, description, size; text save nahi, kuch bahar nahi. Text padhna user ka faisla hai (aur sirf device ke andar, na save, na bheja). Shorts ki screen par channel naam accessibility me dikhta hai ya nahi, ye ASLI PHONE par jaanchna baaki hai (abhi pata nahi).

**Teen tareeke:**
- A. "Padhai pass" (jaise 30 minute na roko): koi text nahi padhta, par khud-ghoshna hai, aasani se galat use ho sakta hai.
- B. Channel ki safed-soochi: user channel ke naam jodta hai (jaise padhai ke channel); Ruko naam ko sirf memory me milata hai, save/bheja nahi. Sabse bharosemand, default "roko". Chhoti list sambhalni padti hai.
- C. Title ke shabd ya AI se andaza: kamzor (Hinglish, "#study" wale meme), baad me.

**Privacy/DPDP (jaanch ke baad, wakeel nahi):** DPDP me 18 se kam ko bachcha maana gaya hai; unka data processing mata-pita ki sahmati se, aur bachchon par tracking, behavioural monitoring aur targeted ad par roke (dhara 9). Ye zimmedari "Data Fiduciary" par hai; sirf device ke andar, bina save/bheje text padhne par Ruko ka developer is dayre me aata hai ya nahi, wakeel se poochho. Ruko ko bachche istemal karte hain to ye zaroori sawaal hai.

**Sujhaya raasta:** pehle A (privacy me badlav nahi), B tab jab user kahe aur asli phone par pakka ho ki channel naam padha ja sakta hai. Default hamesha "roko".

## Padhai wala idea, aage ki baat: device ke andar model (12 Dec, 17:15; abhi bhi SIRF DISCUSSION, kuch bana nahi)

User ka plan: sab processing phone ke andar (DPDP ke liye); sirf taqatwar phone par; apna custom model; 2-3 tareeke ek saath: (1) server par channel ki list se milan, (2) title padh kar andaza, (3) khud sikhte rehna taaki galti na dohraye.

**Mera jawab / sach:**
- "Sirf taqatwar phone" zaroori nahi: channel-list milan har phone par (jaise ab). Chhota text-classifier (kuch MB, ya bina library ke hashed-shabd + logistic regression) bhi lagbhag har phone par ms me chalta hai. Bade language model (Gemini Nano jaise) sirf chuninda high-end phone par, bhaari, batt/garmi, scroll ke dauraan lagatar chalana vyavharik nahi: SUJHAV NAHI. Phone ke hisaab se list banane ke bajay runtime par RAM/speed check karke tay karo ki kaunsa star chale.
- Channel list server par = pehle wale signed `rules` jaisi, sirf DOWNLOAD (kuch upload nahi). Naam badal sakte hain/nakal ho sakti hai: @handle behtar, agar screen par dikhe.
- Dikkat dohrati hai: title/channel ka text padhne ke liye bhi sahi view dhoondhna padta hai; app update par ye bhi badal sakta hai (ID wali kamzori text par bhi).
- Model ki sahi hona poori tarah labeled data par tika hai (Hinglish padhai Shorts titles). Abhi hamare paas koi data nahi. Data ikattha karna = bachchon ka data, DPDP.
- "Khud train": asli neural training phone par bhaari aur bharosemand nahi. Sambhav aur sahi: sirf user ke sudhar (ye padhai tha / nahi tha) ko phone me local soochi me jodna. Khatra: bachcha sab "padhai tha" bol de; isliye mata-pita ka PIN ya server ki curated list. Local data bhi kam rakho, mitaane ka option do (behavioural monitoring jaisa na lage).
- YouTube API se category nikalna video ID bahar bhejta hai: Ruko ke "on-device" waade ke khilaaf, nahi karna.

**Sujhaye charan (user ki "haan" par):**
0. Chhota prayog: asli phone par dekhna ki Shorts screen par channel/title ka text accessibility me milta hai ya nahi (sirf screen par dikhao, SAVE nahi). Isme `CLAUDE.md` ka "screen ka text mat padho" niyam badalna padega (user ka faisla). Iske bina baaki sab andaza hai.
1. Channel list (signed, download) + "padhai pass".
2. Chhota classifier sirf doosre vote ke taur par; default "roko"; pakka tabhi chhodo jab list me ho YA classifier bahut pakka ho.
3. Local sudhar-soochi + PIN.

## YouTube API se padhai pehchaanna + disclaimer (12 Dec, 17:19; user: "zaroor karo, phone ke andar disclaimer de denge ki thoda data bahar jayega"; abhi kuch bana nahi)

**User ka faisla (shabdon me):** agar YouTube API se ho sakta hai to karo; app me disclaimer ho ki is mode me thoda data phone ke bahar jayega.

**Jaanch ke natije (web search, 12 Dec):**
- API: default quota 10,000 unit/din POORE project ke liye (saare users mila kar). Padhna (videos/channels list) ~1 unit; search 100 unit. Zyada quota ke liye compliance audit chahiye. Video category (Education=27, Science&Tech=28...) uploader ka chuna hua hota hai, bharosemand nahi.
- Per-video lookup 10,000/din me jaldi khatam; channel-level server cache (channel->category) bahut kam lookup maangta hai.
- API ke Terms: privacy policy zaroori, user data jyada samay rakhna/jodna mana jaisi shartein, child-directed clients ke liye alag shart. Server par cache jama karna in shartom ke hisaab se theek hai ya nahi, padhna/audit zaroori (jaanchaa nahi).
- ASLI atka hua sawaal: Shorts screen se Ruko ko video ID nahi milti (shayad); sirf jo text dikhta hai (@handle, title) padh sakta hai. Iske liye PEHLE asli phone par "text milta hai ya nahi" ka prayog (Charan 0) chahiye. Uske bina API bekaar.
- DPDP: bachchon par tracking/behavioural monitoring ki roke consent se bhi nahi khulti (dhara 9(3)), aur 18 se kam ke liye mata-pita ki verifiable sahmati chahiye. Sirf "disclaimer" kaafi NAHI. Bachche ka dekha hua channel/video server ko bhejna isi dayre me aa sakta hai: wakeel se poochhe bina mat banao.

**Sujhaya:** abhi outbound (API/server) mat banao. Pehle Charan 0 (screen par text milta hai?), phir Charan 1 (hamari banayi channel-list, signed, sirf download; kuch bahar nahi jaata). Outbound tabhi jab wakeel haan kahe. Agar kabhi banana pade: sirf channel handle (public), koi user/device ID nahi, server par koi log nahi, sirf cache, aur umar-sima/mata-pita sahmati ka tareeka.

## User ka faisla: baaki sab BAAD MEIN, pehle prototype ko promote karke donation (12 Dec, 22:08)

**User ke shabd (saar):** signed-rules key, YouTube API, device model, server wali baatein "baad mein setup karenge". Abhi prototype ko promote karna hai taaki donation ikattha ho sake. Saath mein poocha: app me kaun-kaun se features hain aur kaise rokta hai (detail me). Jawab chat me diya gaya (neeche ka saar).

**Isliye abhi kuch naya nahi banana** (outbound/API/model/key sab ruke hain). Dormant: `RemoteRules.PUBLIC_KEY = ""`.

**Ruko kaise rokta hai (code se, 12 Dec):**
1. `BlockerService` (AccessibilityService) sirf 3 packages ke events dekhta hai (YouTube, Instagram, Snapchat). Doosre app ka naya window khulne par pause band.
2. Har event/1.5 sec ticker par `ScreenScanner` (alag thread, max 2000 view) view-tree ghoomta hai: sirf class, view ID, description, size. Text save nahi hota.
3. `Detection.classify`: har view PLAYER / SAFE / OTHER. PLAYER tabhi maana jaata hai jab wo kam se kam 75% screen bhare. Kisi bhi SAFE view (camera, DM, story banana...) ke hote hi koi pause nahi.
4. `Rules.decide`: night (23-06) ya sakht mode = seedha Back; chalu chhoot (aur 5 swipe nahi hue) = ALLOW; warna PAUSE.
5. PAUSE: overlay (TYPE_APPLICATION_OVERLAY) + video ki awaaz band (MediaSilencer: media pause key + music stream mute, baad me wapas). Countdown 15/30/60/120. "वापस चलो" -> `GLOBAL_ACTION_BACK`, 2.5 sec tak dobara nahi rokta. "फिर भी देखना है" -> kaaran (3+ shabd) + 1/2/5 min.
6. Chhoot ke dauraan `TYPE_VIEW_SCROLLED` se swipe gine jaate hain (debounce 700 ms); 5 par chhoot khatam.
7. Chhoot ki ginti poore din ke liye ek hai (teeno apps mila kar); chalne ka samay har app ka alag.
8. Service band hone par: notification + alarm reminder (30 sec, max 10). Phone restart par `BootReceiver`.

**Abhi bhi SACH:** asli phone par Shorts/Reels/Spotlight ka pakadna **jaancha nahi gaya**. Built-in IDs purane app aur andaaze par hain. User ne latest APK owner user me test karna tha; natija nahi aaya.

## Idea: jo app phone me nahi hai, uska section Home par na dikhe (12 Dec, 22:21; user: "abhi SIRF DISCUSSION, implement kuch nahi karna"; kuch bana nahi)

**User ki baat:** Snapchat install na ho to Home par uska logo ki jagah letter ka dabba ("S") dikhta hai, UI bigda hua lagta hai. Jo apps install hain sirf wahi section dikhe. Baaki apps ke liye neeche kahin ek line: "ye app bhi supported hai, download karoge to control apne aap aa jayenge".

**Abhi code me kya hai (jaanch li):**
- `HomeScreen` har baar `TargetApp.entries` (teeno) dikhata hai. `AppBadge` installed app ka icon lata hai; na mile to pehla letter dikhata hai (ye isliye ki dusri company ka logo code me nahi banana, CLAUDE.md).
- `AndroidManifest <queries>` me teeno package pehle se hain, isliye "install hai ya nahi" jaanchne ke liye koi nayi permission nahi chahiye.
- Rok ka kaam (`BlockerService`) sirf install apps ke events par chalta hai, isliye isme badlav nahi chahiye. Sirf UI ka badlav.
- Practice screen (`MainActivity`, `Page.DEMO`) hamesha `TargetApp.INSTAGRAM` dikhati hai, install ho ya na ho.
- `DetectionScreen` me teeno apps ke "extra ID" khaane hain, install ho ya na ho.

**Sujhaya (user ki "haan" ke baad hi banega):**
1. Home par sirf installed apps ki rows (icon + switch). Install/uninstall ka pata Home dobara khulne (resume) par.
2. Jo app nahi hai uski switch-setting store me rehne do (dobara install par wahi). Default "rok chalu".
3. Neeche chhoti line, sirf naam (logo nahi): "Ye bhi supported: Snapchat Spotlight. Install karoge to yahan switch aa jayega." Teeno bhashaon me `Strings.kt`. List `TargetApp` se banegi, naya app jodne par apne aap badhegi.
4. Koi bhi install nahi ho to Home par saaf sandesh, khaali screen nahi.
5. Practice screen me pehla installed app dikhao (koi nahi ho to saada "Short video" jaisa naam, letter wala dabba nahi).
6. Detection tools me bhi sirf installed apps ke khaane.
7. Naya app (jaise koi aur short-video app) jodna = APK update (naya package `<queries>` me).

**Savdhani:** "supported" tabhi likhna jab uski pehchaan asli phone par parkhi ho (CLAUDE.md). Snapchat Spotlight ki pehchaan abhi kisi asli phone par jaanchi nahi gayi (user ke phone par shayad Snapchat hai hi nahi).

## BANA: sirf install apps Home par + reason screen ka keyboard (12-13 Dec; user: "test baad me kar dunga, pehle ye kaam kar lo")

**CI:** commit `210a4c3`, Build APK run 49029236201 = success (tests + build). **Asli phone par abhi koi jaanch nahi hui.**

**1. Sirf install apps (upar ka "Idea" wala section ab bana diya):**
- `core/Installed.kt` (shown / missing / practiceApp, android import nahi) + `data/InstalledApps.kt` (PackageManager se jaanch, `<queries>` me teeno package pehle se hain, nayi permission nahi) + `InstalledTest.kt` (naye tests).
- Home: sirf install apps ki rows. Baaki apps ke naam neeche ek line me (sirf text, logo nahi). Koi bhi install nahi: saaf sandesh. `MainActivity` me `installed` har resume par dobara padha jaata hai.
- Practice screen: pehla install app; koi nahi to "Short video" (letter wala dabba nahi). `PauseFlow(app: TargetApp?)`.
- Detection tools: extra-ID khaane sirf install apps ke.
- Jo app uninstall ho gaya uski switch-setting Store me rehti hai (dobara install par wahi).
- Naye text (`noAppsInstalled`, `alsoSupported`, `shortVideo`, `hideKeyboard`) teeno bhashaon me `Strings.kt`.

**2. Keyboard (reason screen, jab "फिर भी देखना है" dabate hain):**
- Shikayat: note likhne ke baad keyboard hat nahi raha, neeche ke button keyboard ke peeche chhup jaate the; floating keyboard karke upar khiskana padta tha.
- Asli wajah pakki nahi (overlay window me ADJUST_RESIZE + fitInsetsTypes pehle se laga hai, phir bhi HyperOS par window chhoti nahi hui, aisa lagta hai). Isliye window ke resize par bharosa nahi kiya.
- Ab keyboard 3 tareeke se hatta hai: (a) screen par kahin aur tap, (b) keyboard ka "Done" (`ImeAction.Done`), (c) text ke theek neeche "Keyboard हटाएँ" button, jo sirf likhte waqt dikhta hai (field ke paas, isliye keyboard ke peeche nahi jaata). `Screen()` ko optional `modifier` mila.
- `PauseOverlay.kt` badla nahi.

**Jaanchna baaki (user phone par):** (1) reason screen par type karke dekho: tap-bahar, Done, button teeno se keyboard hatta hai? Phir "देखने दो" aur minute buttons dikhte hain? (2) Home par agar Snapchat nahi hai to uski row gayab aur neeche line dikhti hai? (3) Spotlight ki pehchaan kisi Snapchat wale phone par abhi tak jaanchi nahi gayi, isliye "supported" shabd abhi bharose se nahi.

## Detection report mili: YouTube Shorts BANANE wala hissa (13 Dec, 03:29; user ne phone se copy ki)

**Report ka sach:** sirf YouTube (header "YouTube Shorts app v21.47.483, rules v0", screen 720x1650, upar-neeche 1507/1601/1650 tak badalti). Isme Shorts FEED ka ek bhi scan nahi. Gallery, editor aur camera ke scan hain. **Snapchat ka ek bhi scan nahi.**

**Nateeje (report se):**
- Gallery (`media_grid_*`, `design_bottom_sheet`): "no player", theek.
- Editor: `shorts_edit_container` > `edit_video_container` > `shorts_edit_player_view` (720x1280, screen ka ~78%) PLAYER maana gaya, par `shorts_editor_sticker_picker_button` SAFE mila, isliye "safe screen, no pause", theek.
- Camera: `reel_camera_layout`, `camera_preview_surface` OTHER; `shorts_record_button_view_container` SAFE ("record_button"), theek.
- Kisi scan me PLAYER mila aur SAFE na mila, aisa is report me nahi dikha, yaani is hisse me galat pause nahi aaya (report sirf aakhri 6000 akshar rakhti hai, pehle ka dikhna zaroori nahi).
- **Kamzori:** editor sirf ek sticker-button (SAFE) ki wajah se bachta hai. Wo button na dikhe to `shorts_edit_player_view` PLAYER hai aur editor par pause aa sakta hai. Sujhav: `shorts_edit` ko SAFE list me daalna (user ki "haan" ke baad; kuch badla nahi). Dhyan: SAFE me bahut chhota/aam shabd na daalo, warna asli feed ki rok band ho sakti hai.

**Baaki (user ne kaha):** (1) YouTube me ek aur dikkat hai, screenshot "bhej raha hoon" par sirf txt aayi, screenshot nahi aaya; dobara maangna hai. (2) Snapchat Spotlight bilkul detect nahi ho raha. Abhi `Detection` Snapchat ke liye sirf id me "spotlight" ya description me "spotlight" dekhta hai; Snapchat ke asli view naam pata nahi. Snapchat Spotlight ke andar ki Detection report chahiye (steps user ko bataye).

## Detection tool jaancha aur sudhara (13 Dec, 03:32; user: "pehle ye batao detection tool sahi kaam karta bhi hai ya nahi; teeno apps par try kiya, report me sirf aakhri app ki hai")

**Jawab:** tool kaam karta hai (YouTube ki report me header, ID, class, size, kind aur faisla sab sahi aaya), par uski YAADDAASHT kharab thi: ek hi file, sirf aakhri 6000 akshar, aur wahi screen baar-baar (har 1.5 sec) likhi jaati thi. Isliye aakhri app (YouTube ka editor/camera) ne pehle ke Instagram/Snapchat scan dhakel diye. Saboot: user ki report beech ke scan se shuru hoti thi (upar ki 4 lines bina header).

**Sudhar (commit `ccead59`, CI run 49032077767 = success, tests + build):**
- `core/ReportLog.kt`: har app ke aakhri **5 alag screen** rakhta hai; wahi screen dobara aaye to sirf samay badalta hai (`split` / `add` / `counts`). Android import nahi. `ReportLogTest.kt` me naye tests.
- `data/DetectionReport.kt`: har app ki apni file `detection_report_<app>.txt` (purani `detection_report.txt` "Report हटाएँ" par mit jaati hai). `append(context, app, text)`.
- `BlockerService`: scan thread me root ka package dekh kar sahi app ki file me likhta hai.
- **Naya:** agar Android kisi target app ke liye koi screen-content hi na de (root null), to report me ek line aati hai "Android gave no screen content". Snapchat jaise app ke liye ye jaanna zaroori hai (app apne views chhupa sakta hai).
- `DetectionScreen`: report ke upar "har app ke scan: YouTube Shorts N, Instagram Reels N, Snapchat Spotlight N" (teeno bhashaon me), taaki copy karne se pehle dikh jaaye kaunse app ki report hai.

**Asli phone par abhi jaanch nahi hui.** Agla kadam: user teeno apps (khaaskar Snapchat Spotlight aur YouTube/Instagram feed) par naya APK ke saath report le, copy kare.

## Do sudhar (13 Dec, 03:37; user ne 2 screenshot bheje) — commit `0d93f0b`, CI run 49032423045 = success (tests + build); asli phone par jaanch BAAKI

**1. "Hide keyboard" button hata diya.** User ko UI kharab lagi. Keyboard ab sirf (a) kahin aur tap, (b) keyboard ka Done (✓) se hatta hai. Screenshot me dikha: keyboard ke upar "For how long?" aur 1/2/5 min ke buttons aadhe keyboard ke peeche hain, aur "देखने दो / रहने दो" buttons neeche chhupe hain, yaani window abhi bhi keyboard se chhoti nahi hoti (HyperOS). Done/tap-bahar ke baad keyboard hatta hai to sab dikhta hai. Agar user ko ye bhi na jame to agla vikalp: field ko screen ke upar rakhna aur buttons ko scroll me laana.

**2. YouTube Shorts EDITOR par galat rok (screenshot: editor me "Discard / Save as draft" sheet, upar toast "Ruko sent you back").**
- Wajah: raat (23-06) ka SEND_BACK. `shorts_edit_player_view` PLAYER maana gaya; editor tab bachta tha jab `shorts_editor_sticker_picker_button` (SAFE) dikhe. Wo button na dikha to Ruko ne Back dabaya, aur Back ne khud "Discard / Save as draft" sheet khol di. (Ye wahi kamzori thi jo pichhli report me likhi thi.)
- Sudhar: `Detection.youtubeSafe` me `shorts_editor` ki jagah `shorts_edit` (to `shorts_edit_container`, `shorts_edit_player_view`, `shorts_editor_*` sab SAFE). Test `youtubeShortsEditorIsSafeEvenWithoutItsButtons`: editor ids SAFE, `reel_recycler` aur `shorts_player_page` abhi bhi PLAYER.
- Khatra: agar asli Shorts feed me kisi dikhne wale view ki id me "shorts_edit" aaya, to feed ki rok band ho jaayegi. Report me abhi aisa dikha nahi. Feed ki report ke baad dobara dekhna.
- Dhyan: galat PLAYER par SEND_BACK sirf raat/sakht mode me hota hai, par Back khud app me asar daalta hai (yahan sheet khuli). Isliye SAFE ki list laapravaahi se chhoti na rakho.

## Swipe ginti sudhari (13 Dec, 03:48; user: "Ruko swipe sahi nahi gin raha; comments ke swipe na gine, sirf Shorts/Reels/Spotlight badalna gine") — commit `c544370`, CI run 49056758662 = success (tests + build); asli phone par jaanch BAAKI

**Pehle kya tha (galat):** app ka koi bhi `TYPE_VIEW_SCROLLED` (comments, description, carousel) + 700 ms ka sthir debounce. Lambi fling = 2 ginti, tez do swipe = 1 ginti, comments scroll = swipe.

**Ab:**
- `core/SwipeCounter.kt` (Android import nahi; `SwipeCounterTest.kt` me 9 tests):
  - Agar scroll event me page number (`fromIndex`/`toIndex`, RecyclerView/ViewPager deta hai) ho: tabhi ginti jab page *tik kar naye page par* ruke. Aadha swipe jo wapas gir jaye = 0. Peeche swipe = 1. Ek baar me bahut pages kood jaye to max 3.
  - Page number na ho: scroll events ka ek jhund (400 ms se kam gap) = 1 swipe.
  - Naya pass shuru hone par `reset()`: ginti 0, page bhoola.
- `ScreenScanner.isPager`: scroll karne wala view tabhi pager maana jaata hai jab wo screen ka 75%+ bhare AUR (id se PLAYER ho YA ek samay me ek poora page dikhaye). Comments list isme nahi aati.
- `BlockerService.onScroll`: pass chal raha ho, pause band ho, player dikha ho; "kisne scroll kiya" ek jhund me ek hi baar poochha jaata hai (jaldi-jaldi binder call se bachne ke liye). Source na mile to ginti nahi hoti.
- **Detection report me ab "scroll" lines** (jab report ON): class, id, from/to/items, aur "PAGER, counted" ya "not the pager, not counted" ya "no source". Isse pata chalega kis app ne page number diye aur pager pehchana gaya ya nahi. Report me ab har app ke 8 scan/line tak (pehle 5).

**Khulle sawaal (phone par jaanchna):**
1. YouTube/Instagram/Snapchat ke scroll event me `from/to` aate hain ya -1? (report batayegi)
2. Pager sahi pehchana jaata hai ya "not the pager" likha aata hai? Agar asli pager "not counted" aaye to swipe-limit kabhi nahi lagegi us app me.
3. Snapchat Spotlight pager ki pehchaan (abhi Spotlight pakad hi nahi raha, upar dekho).

## "Service का log" card hata diya (13 Dec, 08:18; user: "MVP me iski kya zaroorat") — commit `b73504a`, CI run 49058310696 = success

- Setup (permission) screen se poora log card hata: log ka text, "Log हटाएँ" button, uska `errorLog` wiring (`SetupScreen`, `MainActivity`), aur 3 strings (`errorTitle/errorHint/errorClear`) teeno bhashaon se.
- **`CrashLog` (data/CrashLog.kt) ab bhi chupke likhta rehta hai** (crash, service on/off, boot, rules ki lines) phone ke private folder me, kahin bheja nahi jaata, par ab ye screen par dikhta nahi. Agar service "apne aap band ho jaati hai" wali dikkat dobara aaye to log wapas dikhana padega (jaise Detection tools ke andar chhupa kar). Tab tak koi aur tareeka nahi.
- Docs `ARCHITECTURE.md` me CrashLog ki line sahi hai (file ab bhi hai).

## Idea: "daily relief" (rozana free chhoot) (13 Dec, 08:53; user: "thodi chhoot milni chahiye, uske baad pass; tumhare hisaab se kya sahi; SIRF DISCUSSION, kuch bana nahi, faisla baaki")

**Abhi kya hai:** pehli baar Shorts khulte hi pause screen (15 sec) + kaaran (3 shabd) + minute chunna; har pass isi tarah. Purane app ka "rozana relief minute" jaan-boojh kar nahi liya gaya tha (PRODUCT.md), ab user wapas maang raha hai.

**Mera jawab / sujhav (user ke faisle ke liye):**
- Relief rakhna sahi hai: shuru se hi poori sakhti = app band/uninstall/Accessibility band hone ka khatra. Par relief "ruka" wale pal (Ruko ka mool vichaar) ko kamzor kar sakti hai.
- **Vikalp 1 (meri pasand): free MINUTES ka roz ka bank**, jaise 10 min/din (Rules me 0-30, 0 = band). Jab tak bank bacha hai: pause screen nahi, kaaran nahi; bas ek chhoti toast "free 7 min baaki". Bank khatam: ab jaisa hai waisa (pause -> pass). Pass ki ginti alag. Naam alag rakho ("free minutes"), kyunki "छूट" pehle se pass ke liye hai.
- **Vikalp 2:** din ka pehla pass "free": kaaran nahi, 5 sec wait, ek tap. "ruka" pal bachta hai, par kam asardar.
- Niyam: raat ki rok aur sakht mode me relief NAHI chalegi. Samay sirf tab ginna jab player screen par ho aur screen on ho. Teeno apps ka ek hi bank. Aadhi raat reset. Swipe seema relief me nahi.
- Dikkat: samay ki ginti player ki pehchaan par tiki hai, jo abhi asli phone par pakki nahi; pehchaan jhilmilaye to minute galat ginenge. Isliye pehle detection pakka, phir relief.
- Banane me: naya `core` niyam + test, Home par "free minutes baaki", Rules me stepper, `Rules.decide` me ek naya raasta (ALLOW), service me samay ginne ka ticker.
- User se pooochhna baaki: Vikalp 1 ya 2? default kitne minute (5 ya 10)?

## Chalti hui list shuru (13 Dec, 08:55; user: "complete list banate raho, jo update karna hai, main batata jaunga")
`docs/TODO.md` banayi (A: karna hai, B: khule faisle, C: phone par jaanchna, D: baad me, E: ho chuka). Naya kaam bole to wahi judta hai. `CLAUDE.md` me iska zikr jod diya.

## BANA: faltu buttons hatana (#2) + free minutes (#5) (13 Dec, 13:00; user: "sabse pehle 2 number, aur 5 wala implement kar do") — commit `e2e6d19`, CI run 49082656138 = success (tests + build); asli phone par jaanch BAAKI

User ke ek hi message me ye faisle bhi aaye:
- **#6 "Ruko ne galat roka" button: nahi banana.** (RADD, TODO me likha.)
- **Padhai wala idea (#7/#19)** baad me; `docs/FUTURE.md` me jod diya; **prototype me nahi**.
- Phone par asli jaanch user baad me karega; use **list** chahiye → `docs/TEST_CHECKLIST.md` (chat me bhi di).
- #3 (Setup/permission design) dobara dekhna chahta hai (artifact link chat me); code "haan" ke baad.
- #4 (promote + donation): "isme kya kar sakte hain" (plan neeche).

**#2 faltu buttons (kya bana):**
- `core/Oem.kt` (pure, tests `OemTest`): `brandOf(manufacturer, brand)` → XIAOMI (xiaomi/redmi/poco) ya OTHER; `autostart(brand)` / `batterySaver(brand)` → `Screen(package, class)` ya null. Sirf Xiaomi ke do screen (purane app/HYPEROS_REPORT se; ASLI HyperOS par sirf Auto-start jaancha gaya tha, battery saver wala `HiddenAppsConfigActivity` jaancha nahi).
- `data/OemScreens.kt`: `resolveActivity` se dekhta hai ki screen phone me hai. Android 11+ ke liye manifest `<queries>` me `com.miui.securitycenter` aur `com.miui.powerkeeper` jode. Agar listed screen khulne me fail ho (exception) to `Store.markScreenFailed` se wo button hamesha ke liye chhup jata hai aur App info khulta hai.
- `SetupScreen`: `showAutostart` / `showBatterySaver` flags; dono false hon to battery card me sirf Battery + Notification buttons. Button ka naam se "(Xiaomi)" hata diya (ab sirf Xiaomi par dikhta hai).
- `data/PhoneInfo.kt`: Detection report copy karne par sabse upar `phone: <company> <model>, Android <version> (SDK n), maker screens that open: autostart=yes/no, battery saver=yes/no`. Isme koi naam/number/ID nahi, aur kuch bheja nahi jata.
- Dusre makers (Oppo/Realme/Vivo/Samsung/OnePlus) ke screen naam **jaanche nahi gaye**, isliye un phones par ye buttons abhi nahi dikhte. User ka niyam ("jo screen nahi khul sakti uska button nahi") isi se poora hota hai. "Ruko band ho jata hai?" help link/screen design (#3) ki "haan" ke baad.

**#5 free minutes (kya bana, Vikalp 1):**
- `core/Relief.kt`: `RuleSettings.reliefMinutes` (default 10, 0-30, 5 ke kadam, 0 = band), `Relief.leftMs/leftMinutes/applies/homeMinutes`, `ReliefClock` (ginti: do tick ke beech ka samay, 5 sec se bada gap nahi ginta). `Rules.decide(..., reliefLeftMs = 0L)`: raat/sakht pehle SEND_BACK; `reliefLeftMs > 0` to ALLOW (swipe seema nahi); warna purana pass-logic.
- `Store`: `relief_minutes` (setting), `reliefUsedMs()` / `addReliefUsedMs()` (apni din-key `relief_day`, aadhi raat zero).
- `BlockerService.tickRelief` (1.5 sec ticker, main thread): ginti tabhi jab `watching != null` (roke hue app ke short video), screen on, overlay nahi, `ignoreUntil` guzar gaya, koi chhoot nahi chal rahi, app ki rok chalu, `Relief.applies` aur bank me kuch bacha. Store me har 10 sec ya ginti ruke par likhta hai, service band hone par bhi.
- Toast "रुको: free N मिनट बाकी": jab user feed me aata hai aur free minute chal rahe hain, minute me ek baar se zyada nahi.
- UI: Rules me "रोज़ के free minutes" stepper; Home par "आज के free minutes: N मिनट बाकी / ख़त्म" (0, raat, sakht mode me chhupi). Teeno bhashaon me (Hindi me "मुफ़्त मिनट").
- Tests `ReliefTest` (bank, clamp, applies, rules, clock, 10 min = bank khali).
- SACH: ginti player ki pehchaan par tiki hai, jo asli phone par abhi pakki nahi. Pehchaan jhilmilaye to minute galat ginenge. Maine 10 min default **khud chuna** (user ne sirf "implement karo" kaha); badalna ho to bole.

**#4 promote + donation (plan, kuch bana/public nahi):** (1) pehle `TEST_CHECKLIST.md` poori, kyunki detection abhi unverified hai; (2) README ko saaf aur imaandaar front page banana (kya karta hai, prototype hai, kya pakka nahi, kaise install); (3) GitHub Release me properly signed APK (release signing zaroori, key kabhi commit nahi); (4) privacy policy (DPDP + Accessibility ki wajah se Play me zaroori); (5) donation link app ke bahar (UPI/Buy Me a Coffee/Ko-fi), user ki apni ID/link; (6) chhota landing page (private artifact, user share karega); (7) kahan batana hai: Reddit/Telegram/Instagram par "Short-video aadat" wale logon me. Wakeel/tax: hum salah nahi dete.

## BANA: naya Setup UI (#3) + heading ka sawaal (13 Dec, 13:13; user: "naya UI update/implement kar do; phone ke andar jo permissions hain wahi dikhana, wo bhi kiya?; upar 'do/teen permission' wali line galat hogi jab alag phones me zyada permissions hon, uska solution?") — commit `2021e08`, CI run 49083616038 = success (tests + build); asli phone par jaanch BAAKI

**Mool bug jo mila:** app me heading "दो अनुमति, फिर काम शुरू" thi, jabki "शुरू करें" ke liye teen cheezein chahiye thi (Accessibility, overlay, **notification**; notification battery card ke andar chhupi thi). Design artifact me "तीन अनुमति" tha. Yaani heading pehle se galat thi.

**Solution (maine chuna, user ko bataya):**
1. Heading me ginti hi nahi: "ज़रूरी अनुमति, फिर काम शुरू". Kabhi galat nahi hogi.
2. **Zaroori** (har phone par ek jaise, `core/SetupPlan.kt`): 1 Accessibility, 2 overlay, 3 Notification. Card ka number screen khud `SetupPlan.number` se lagati hai (strings me digit nahi). Aage kisi phone par koi aur zaroori step jude to wo list me jodna hai, numbering aur Start-rule apne aap theek.
3. **Extras** (phone ke hisaab se badalte hain): alag bina number wala card "Phone इसे बंद न करे" ("ज़रूरी नहीं, पर इनसे Ruko कम बार बंद होगा"): Battery, aur Auto-start / Battery saver sirf jab screen phone par ho. Ye kabhi ginti me nahi aate.
4. Notification ab apna 3rd card hai (design me wo extras card me tha; ye design se alag hai, wajah upar).

**Jo design se liya:** Setup cards, outlined "App info" button (pehle safed-par-safed tha, ab outline), "शुरू करें" band hone par dhundhla grey (design jaisa), Xiaomi madad screen (4 step: Auto-start, Battery saver "No restrictions", Recents lock, Restricted settings; step ke button tabhi jab wo screen phone par ho), Home par "Accessibility बंद है" banner (kala card + narangi button).
**Jo maine badla:** madad ki intro me "...बंद कर सकता है / बंद हो सकती है" (design me "कर देता है / हो जाती है"), kyunki Accessibility ke apne aap band hone ki asli wajah Guest user nikli thi; Xiaomi ki battery wali baat pakki nahi, sirf sambhavna hai.
**Naya vyavahar:** Setup ho chuka ho aur sirf Accessibility band ho jaye to Setup nahi, **Home + banner**. Overlay ya Notification hat jaye to Setup wapas (`SetupPlan.needsSetup`). Banner ke neeche: Xiaomi par "Xiaomi की मदद" link; baaki phones par "Restricted" hint + App info.
**Xiaomi madad ka link** sirf Xiaomi/Redmi/POCO par dikhta hai (Setup ke extras card me, aur Home banner ke neeche).

**User ke sawaal "phone me jo permissions hain wahi dikhana, wo bhi kiya?":** haan, #2 me (`e2e6d19`) Auto-start/Battery saver ke liye. Sach: sirf Xiaomi ke do screen jaane gaye hain. Dusre makers (Oppo/Realme/Vivo: auto-launch, Samsung: sleeping apps, MIUI: "background me pop-up" jaisi extra anumatiyan) ke screen naam jaanche nahi, isliye un phones par wo buttons nahi dikhte, bhale unhe wahi cheezein chahiye hon. Agla kadam (user ki "haan" par): un makers ke naam pakke karke `core/Oem.kt` me jodna, ya tab tak ek aam "App info" raasta.

**Tests:** `SetupPlanTest` (numbering, Start-rule, needsSetup, heading/cards me digit nahi, naye strings teeno bhashaon me bhare). Compose screens ki jaanch phone par baaki (TEST_CHECKLIST section 8). Design artifact abhi sync nahi kiya.

## BANA: Notification toggle (14 Dec, 07:09; user ne exact behaviour likha) — commit `ec4af14`, CI run 49193518535 = success (tests + build); asli phone par jaanch BAAKI

**Pehle poochha:** user ne "my Android app" likha, app ka naam nahi. Ruko me koi Notification toggle tha hi nahi, sirf Setup ka **zaroori** "Notification" step (Start uske bina band). Maine poochha kaunsa app / kya karna hai; user ne jawab diya "3" = **"Ruko, Setup ka step hi toggle bana do" (Notification zaroori nahi rahegi, Start bina uske dabega)**. Ye 11 Dec ke purane faisle ("notification compulsory") ko **palatta hai**; user ne jaan-boojh kar chuna.
Sach: Xiaomi par purane app me chup notification isliye compulsory ki thi ki bina uske phone app ko jaldi band kar deta tha. Ab toggle OFF rakhne par ye khatra wapas aa sakta hai (jaanch nahi hui, sirf purana anubhav).

**Kya bana:**
- Manifest me `POST_NOTIFICATIONS` pehle se tha (`AndroidManifest.xml` line 16), kuch jodna nahi pada.
- `core/NotificationRule.kt` (pure, tests `NotificationRuleTest`): `onTurnedOn(sdk, systemEnabled, permissionGranted)` → KEEP_ON / ASK_PERMISSION / DENY (SDK<33: `areNotificationsEnabled` se; SDK>=33: permission mili ho to KEEP_ON warna popup); `onPermissionResult(granted)`; `deniedSectionAfterResume(shown, systemEnabled)`.
- `ui/NotificationToggle.kt`: app ka apna `Toggle` row (checkbox jaisa, baaki switches jaisa), `rememberLauncherForActivityResult(RequestPermission)`, neeche "Permission Denied" section (chhota sandesh + "Settings खोलें" = seedha `ACTION_APP_NOTIFICATION_SETTINGS` + `EXTRA_APP_PACKAGE`; fail ho to App info). Section shuru me composed hi nahi. Popup khulne ke dauraan toggle ON dikhta hai; mana hone par wapas OFF. `areNotificationsEnabled()` ke liye `NotificationManagerCompat` (androidx.core, naya library nahi jodi). onResume ke liye MainActivity ka maujooda `resumes` counter use hota hai (`LaunchedEffect(resumes)`).
- `Store.notificationsOn` (saved). Default: fresh install = OFF; jinhone pehle Setup kar liya tha unke liye ON (kyunki tab notification compulsory thi), taaki update ke baad unki chup notification band na ho.
- `Reminder.showRunning` / `showOff` ab `Store.notificationsOn` bhi dekhte hain. Toggle OFF karne par `hideRunning` + `clear` (alarm aur "band hai" notice hat jaate hain); ON karne par (Accessibility chalu ho to) `showRunning`.
- `SetupPlan`: zaroori steps ab sirf Accessibility aur overlay; `needsSetup(setupDone, overlayAllowed)`; Start bina notification ke dabta hai.
- Toggle **do jagah**: Setup (bina number ka card) aur Rules screen. Rules me maine jodi (user ne nahi kaha), kyunki Setup ke baad dobara badalne ka koi raasta nahi tha.
- Strings 3 bhashaon me: `notifText` badla (ab "ज़रूरी नहीं..."), `notifDenied` naya, `notifButton` hata diya.

**Dhyan:** design artifact ab aur purana (usme notification card/button alag tarah ka hai). Toggle ka asli vyavahar (popup, Android 15) phone par jaanchna baaki: TEST_CHECKLIST section 9. Android 12- ka raasta unit-test me hai par asli phone nahi.


## DESIGN (code nahi): login + wajah ke statistics (user ne 18 Dec 21:17 me kaha, design 19 Dec ko bana)

User: "login system ki screens design karwani hain; jo jawab likhwate hain uska aisa statistic jo user ke kaam aaye, sirf aakhri likha jawab nahi."
Kuch compile/test/commit nahi hua. WORKFLOW: design dekho, "haan" bolo, tab code.

Design: claude.ai artifact "Ruko login aur aadat screens", https://claude.ai/artifact/GkB6CrMBdzDGMj9nzTjmk3 . Same Ruko look (Anek Devanagari, Ink/Paper/Orange/Green). Sab numbers SAMPLE hain.

Login (optional, default = bina login):
1. Shuruaat: "chaho to login karo"; sirf "Google account se jaari rakho" aur "abhi nahi, bina login chalo". (User, 22 Dec: "Login with Google hi rakhna hai, mobile number nahi"; phone number aur OTP screens hata diye.)
2. "Kya jaayega, kya nahi": jaayega = Google account ka email aur naam (login pehchaan ke liye), aur backup chalu ho to ginti + settings; kabhi nahi = screen ka text / kaun si video / kisi ka account; likhi wajahen tabhi jab alag se haan. 18+ aur privacy notice ke do checkbox.
3. Mera khata: email aur naam Google se, "Backup" (on), "Wajahen bhi backup" (off by default), data download, logout, khata+data hatao.

Statistics:
4. Wajah likhna: text (kam se kam 3 shabd) + optional chip (bore ho raha / break / kaam ka video / dost ne bheja / bas aadat) + 1/2/5 min.
5. Home card: "aakhri wajah" ki jagah "is hafte" ka hal (rukey, khud chhoda, minute dekhe, 7 din ka chhota chart, ek line ki seekh) + "aadat dekho" / "wajahen dekho".
6. "आपकी आदत" (aaj / 7 / 30 din): rukey vs khud chhoda vs pass, roz ka chart, kis samay sabse zyada phisalte ho, kis app me, "jitna manga utna dekha?".
7. "आपकी वजहें": kaun si wajah kitni baar, kis wajah par kitni der dekha, haal ki wajahen (filter), "itihas mitao".

Dhyan dene wali baatein (code se pehle tay karni hain):
- **Login aur waada:** CLAUDE.md ka waada hai "user ki koi pehchaan bahar nahi jaati" aur INTERNET sirf `RemoteRules` ke liye hai. Login = naya server, naya network kaam => user ki haan + DPDP notice/consent + privacy policy; 18 se kam umar walon ke liye parent ki ijazat (wakeel se poochna). Login KYUN chahiye (naye phone me backup / parent-bachcha / kuch aur) abhi user se tay nahi hua; screens "backup" maan kar bane hain.
- **Google button:** design me abhi text-only button hai, Google ka logo nahi (CLAUDE.md: doosri companies ke logo nahi). Asli Google sign-in ke official button par Google ka logo zaroori hota hai => user tay kare; text-only button Google ke rules me chalega ya nahi, jaanchna baaki.
- **Sirf Google login:** INTERNET aur Google Play services chahiye (kuch phones/ROM me nahi). Login akela kuch nahi karta; backup ke liye apna server bhi chahiye.
- **Statistics ke liye naya on-device history chahiye.** Abhi `Store` me sirf aaj ki ginti (`DayStats`) aur `lastReason` hai. Chahiye: har event ka time, app, nateeja (dekha/wapas gaye/pass), pass ke minute, asli dekhe gaye minute, chip, aur likhi wajah. Sab sirf phone me; koi network nahi; purana history ek limit ke baad hatana + "itihas mitao".
- Wajah sirf pass lete waqt likhi jaati hai, isliye "wajah" ke aankde pass ki ginti jitne hi honge (kam).
- "Asli dekhe gaye minute" ke liye pass ke dauran dekhne ka samay naapna padega (abhi sirf free-minute ka ticker hai). Phone par jaanche bina pakka nahi.
- Ginti/hisaab `core/Insights.kt` me, bina Android import, har rule ka test (CLAUDE.md).
- Naya library tabhi jab zaroori: history ke liye Room ki jagah chhoti file / seedha SQLite bhi chalega. Tay nahi hua.
- Har naya dikhne wala shabd `core/Strings.kt` me teen bhashaon me.

## BANA: wajah ke statistics (TODO #30), 24 Dec 2026

User ne 23 Dec ko kaha: "haan, wajah ke statistics bana do, login me ye bhi mat banana". Login aur premium **nahi** bane.
CI (commit `c4300d9`): compile + sab unit tests pass. **Phone par kuch jaancha nahi** (nayi checklist: `TEST_CHECKLIST.md` section 10).

Kya bana:
- `core/History.kt`: `HistoryEvent` (PASS / WENT_BACK / SENT_BACK / WATCH), ek line = ek event (tab se alag), toota line chhod diya jaata hai, 90 din se purani hat jaati hain. `ReasonChip` = BORED, BREAK, WORK, FRIEND, HABIT.
- `core/Insights.kt`: sab hisaab (bina Android). "Rukna" = khud chhoda + Ruko ne bheja (raat/strict/overlay anumati nahi) + pass liya. Hisse: subah 6-12, dopahar 12-5, shaam 5-9, raat 9-6. "Jitna manga utna dekha" sirf **poori ho chuki** pass se, aur dekha hua samay manga se zyada nahi ginte. Wajah ka average tabhi jab us wajah ki kam se kam 2 poori pass hon. Pichhli avadhi se tulna tabhi jab history itni purani ho, aur sirf 2+ ka fark Home par likhte hain. Din ki seema phone ke time zone se.
- `data/HistoryStore.kt`: `filesDir/history.log` (allowBackup band hai, to cloud me nahi jaati), sab thread se surakshit, likhna fail ho to chhod deta hai. Roz ek baar (rules tick par, scan thread par) purani lines hatati hai.
- `BlockerService`: pass dene par PASS, wapas jaane par WENT_BACK, bina pooche bhejne par SENT_BACK. Asli dekha gaya samay `ReliefClock` jaisi ghadi se naapa (sirf jab us app ka short feed screen par ho, overlay na ho, screen on, pass/free minute chal raha ho); har 30 sec ya rukne par WATCH line likhti hai. `DayStats` aur `lastReason` jaise the waise (Store me `lastReason` ab Home par nahi dikhta).
- UI: wajah screen par 5 optional chip + hint "आपकी वजह सिर्फ़ इस phone में रहती है।"; Home par `WeekCard` (3 ginti, 7 din ka chart, ek line, do button); `HabitScreen` (aaj / 7 / 30 din) aur `ReasonsScreen` (7 / 30 / सब) `ui/InsightsScreens.kt` me; Back: Aadat/Wajah se Home, Wajah se wahi jahan se aaye the. "इतिहास मिटाएँ" do kadam me.
- `core/Strings.kt`: sab naye shabd Hinglish, हिंदी, English me.

Design se jo alag hai (maine tay kiya):
- Design me wajah chip chart "rukna" ke hisaab se tha; code me chart ke 3 rang: hara = khud chhoda, bhura = Ruko ne bheja, narangi = pass liya.
- Wajah chip **optional** hai aur likhna (3 shabd) abhi bhi zaroori; chip na chuno to wo "wajah chuni nahi" me ginti hai.
- Tip "1 minute wali chhoot lo" tabhi dikhta hai jab us wajah par average 2 minute se zyada ho. Raat ki tip sirf jab sabse zyada rukna raat (9-6) me ho aur 5+ rukna hon.
- Demo ("रोक वाली screen आज़माएँ") history me kuch nahi likhta.

Jo pakka NAHI (phone par jaanchna hai):
- Asli dekhe gaye minute: ye is par tika hai ki scan thread `watching` sahi rakhe. Agar detection galat hui to ye minute bhi galat honge.
- Service ka `watching` jab feed chhodne ke baad bhi kuch der rehta ho, to thoda zyada samay gin sakta hai.
- Ek pass ke dauran app band hui to pending (<30 sec) watch likha nahi jaata ho sakta hai (onDestroy me likhne ki koshish hai).
- Hindi me weekday ke naam: सोम, मंगल, बुध, गुरु, शुक्र, शनि, रवि.

## BADLA: chips hate, ek "आँकड़े" page, pill ka text (TODO #30), 25 Dec 2026

User ne kaha: wajah ke optional chips poore hatao, aankdon ka page alag aur ek hi scroll me ho, aur jahan gol shape ke andar text do line me aata hai wahan shape bigadta hai.
Code commit `f4af963`. CI: compile + sab unit tests pass. Upar wale "BANA: wajah ke statistics" section me jo chip / `WeekCard` / `HabitScreen` / `ReasonsScreen` ki baat hai wo ab **purani** hai.

Kya badla:
- Wajah screen par chips aur "आपकी वजह सिर्फ़ इस phone में रहती है।" hint hata (`ui/PauseScreens.kt` wapas chip se pehle wali). `onWatch(minutes, reason)` phir se.
- `core/History.kt`: `ReasonChip` aur `chip` field hata. History line ka 5th column ab **reserved**: likhte waqt khali, padhte waqt ignore. Chip wali build me likhi purani lines ab bhi sahi padhi jaati hain (test: `linesFromTheBuildWithChipsStillRead`).
- `core/Insights.kt`: chip ke hisaab (`reasonStats`, `insight`, wajah ka average) hata. `reasonEntries` ab sirf likhi hui wajahen newest-first deta hai.
- `ui/InsightsScreens.kt` -> `ui/AnalyticsScreen.kt`: ek hi scroll page. Upar avadhi (aaj / 7 / 30 / sab), phir rukna ka bada card + pichhli avadhi se tulna, 3 ginti, roz ka chart, din ka hissa (+ raat ki tip), app wise, "जितना माँगा उतना देखा?", likhi hui wajahen (pehli 5, baaki "सब दिखाएँ"), "इतिहास मिटाएँ" (do kadam), neeche "sirf phone me" line.
- `Page` me HABIT/REASONS ki jagah ek `ANALYTICS`. Home se "इस हफ़्ते" card hata, uski jagah ek full-width outline button "आँकड़े देखें". Back: aankde -> Home.
- `ui/Theme.kt` `PillButton`: kona ab `height / 2` (pehle `50%`), isliye label do line me aaye to bhi shape gol-gubbara nahi banta, text ke upar nahi aata. **Ye sab PillButton par laagu hai (app me kai jagah)**; ek line wale button pehle jaise hi dikhte hain. `LanguagePicker` ka kona 24dp aur Pause screen ka "...खुला है" wala pill 30dp fixed, uska text ab jagah ke andar wrap hota hai.
- Aankdon ke page me avadhi ke 4 button ek line me (text ek line, ... se kate), taaki wrap hi na ho.

Jo ab NAHI hai (user ke kehne par): "kaun si wajah kitni baar" aur "kis wajah par kitna dekha". Wajah ab sirf likhi hui list me dikhti hai.

Jo pakka NAHI: pehle jaisa. Asli dekhe gaye minute aur detection phone par jaanchne baaki. Pill ka text overlap sirf code se theek kiya hai, **phone par dekha nahi** (khaas kar chhote phone aur bade font size par). `TEST_CHECKLIST.md` section 10 naye hisaab se likha hai.

## `free-elite` repo (26 Dec 2026): Ruko ki copy daali thi, galti nikli, wapas kar di

User ne 26 Dec ko `free-elite` me Ruko ka code push karne ko kaha, phir thodi der baad bataya ki ye galti se hua tha.
- `free-elite` ek **alag app** ki repo hai (`org.freeelite.app`, video editor). Ruko ka code wahan ee0eddd se gaya tha aur 8a1f516 (revert) se hata kar repo bilkul pehle jaisi (tree `3fcae57`) kar di gayi. Force push nahi hua.
- **Ruko ka code sirf `hariom2008h/ruko` me hai.** `free-elite` me Ruko ka kuch nahi. Dobara bina pooche Ruko ko `free-elite` ya kisi aur repo me mat daalo.

## Settings page alag, Rules me sirf niyam (TODO #34), 27 Dec 2026

User ne screenshot bheja (Rules page): Language aur Notification "नियम" me kyon hain, ye Settings me hone chahiye; aur "रोज़ की छूट" / "रोज़ के free minutes" ka design theek nahi.
Kya badla:
- `Page` me naya `SETTINGS`. `ui/SettingsScreen.kt`: Back, "सेटिंग्स", Language card, Notification toggle. Entry: Home ke upar "रुको" ke saamne "नियम" ke saath "सेटिंग्स" button. Back: Settings -> Home.
- `RulesScreen` se `language`, `onLanguage`, `notificationsOn`, `onNotificationsChange`, `resumes` hat gaye (ab sirf `SettingsScreen` ko diye jaate hain). Rules me abhi: roz ki chhoot, free minutes, 4 toggle (har baar intezaar badhe, raat, swipe, sakht mode), "पहचान जाँचने के tools".
- Naya shabd `Strings.settings` ("सेटिंग्स" / "Settings"); test `SettingsStringsTest`.
- Rules ke do number card ek hi `NumberStepper`: title, poori chaudai me line, beech me 52dp gol −/+ aur 96dp chaudai ka number. Pehle line aur stepper ek hi row me the (line 4 line me dab jaati thi aur free-minutes card ka stepper alag jagah par tha, kyunki number ki chaudai 44 aur 52 dp thi).
- Home ke upar wali row: "रुको" naam `weight(1f)` leta hai, to "नियम" aur "सेटिंग्स" button do line me nahi tootte.
Jo pakka NAHI: sab phone par dekhna baaki (khaas kar chhote phone / bada font par upar wali row).

## Setup: battery ke buttons kam, Notification ka seedha popup (TODO #35), 27 Dec 2026

User ne Setup ka screenshot bheja: battery ke liye itne button kyon, aur Notification ka checkbox jaisa button kyon; seedha Android ka notification permission popup hona chahiye, aur jis Android me permission ki zaroorat nahi wahan "mil gayi" dikhe.
Kya badla:
- `ui/NotificationToggle.kt` me `asButton` (Setup me true). Button mode: title + line + `PermissionButton` ("अनुमति दें" -> manzoor hone par "✓ हो गया"). Button seedha `NotificationRule` ka wahi raasta chalata hai (Android 13+ par `POST_NOTIFICATIONS` popup; mana kiya to "Permission Denied" section + "Settings खोलें"). `NotificationRule` aur uske tests nahi badle.
- Android 12 ya purana: permission hoti hi nahi, isliye Setup khulte hi (system me notification band na ho to) `notificationsOn` apne aap ON ho jaata hai aur card "✓ हो गया" dikhata hai. Dhyan: agar user ne Settings me notification OFF kiya ho aur Setup baad me wapas aaye (overlay hatne par), to Android 12- par wo phir se ON ho jaayegi.
- Settings page me (aur kahin bhi toggle me) on/off toggle jaisa tha waisa hi: `asButton = false`.
- `ui/SetupScreen.kt`: Notification card ab button wala. "Phone इसे बंद न करे" card me `Auto-start` aur `Battery saver` ke button tab hi jab `showXiaomiHelp` false ho (Xiaomi par wo madad screen me hain, wahan pehle se step 1 aur 2).
- `PermissionButton` ab `internal` (dusri file se use hota hai).
Jo pakka NAHI: sab phone par dekhna baaki. Android 12- wala raasta (auto ON) is phone (Android 15) par nahi chal sakta, usko jaanchne ke liye purana phone chahiye (checklist item 46).

## Home ki "ye bhi supported hain" line hatayi (TODO #42), 27 Dec 2026

User ne screenshot bheja: Home ke neeche "Also supported: Snapchat Spotlight. Install them and their switches will appear here." line kisi kaam ki nahi, poori hatani hai (jo app chalayega uski row apne aap dikhegi).
Kya badla: `ui/HomeScreen.kt` se wo `Text(...)` aur `missing` ka hisaab hata; `Strings.alsoSupported` (data class + Hinglish + Hindi + English) hata; `InstalledTest.newTextsExistInEveryLanguage` se uski ek assert hata. `Installed.missing` (core) abhi bhi hai par UI me use nahi hota. `noAppsInstalled` (koi bhi supported app install na ho tab ka text) **rakha**, kyunki uske bina card khali dikhta. Pichhla likha hua section "Home par installed apps" (13 Dec) me alsoSupported ki baat ab purani hai.


## BANA: Settings ka poora naya dhancha + About / Privacy policy (TODO #38, #39, #40 aadha, #43 aadha, #44), 31 Dec 2026

User ne 28 Dec ko kaha: "About me privacy policy ka button jod do aur poori UI implement karna shuru kar do" (design canvas dekh kar). Ye **compile / test sirf GitHub Actions se hoga**; asli phone par kuch nahi dekha. Aage ke commit hash aur CI ka natija neeche "Natija" me.

Kya bana:
- `core/Nav.kt`: `Page` enum (ab `core` me) aur `Nav.parent`: Back kahan jaye. Test `NavTest`.
- Settings list (`ui/SettingsScreen.kt`) -> Appearance (Language yahin), Permissions, Detection tools, About (-> Licenses -> license text, Privacy policy), How Ruko works, Debug info. Nayi files: `ui/Rows.kt` (`PageHeader`, `NavRow`, `InfoLine`), `AppearanceScreen.kt`, `PermissionsScreen.kt`, `AboutScreens.kt` (About, How, Debug, Licenses, License text, Privacy).
- `SetupScreen.kt` se teen card (`AccessibilityCard`, `OverlayCard`, `BatteryCard`) nikale gaye taaki Setup aur Permissions page ek hi code se bane. `NotificationToggle` me `autoOnOldAndroid` jodi.
- `core/DebugInfo.kt` (+ `DebugInfoTest`): copy hone wala text. `data/AppInfo.kt`: version.
- `core/Licenses.kt` + `assets/licenses/Apache-2.0.txt` (Apache ka asli text, teen alag python packages me ek jaisa mila) + purani `AnekDevanagari-OFL.txt`.
- `Strings.kt`: 18 naye field (privacy aur "kaise kaam karta hai" list ke roop me), teeno bhashaon me. Test `SettingsPagesTest`: sab shabd bhare hon, 7 privacy hisse, privacy me 90 / 200 wahi jo code me, license files maujood, aur **PUBLIC_KEY khali hone ka guard** (policy sach rahe).
- Syntax jaanch ek tree-sitter parser se hui (69 Kotlin file, 0 error); asli compile CI par.

Nahi bana (jaanbujhkar): Dark theme / Color scheme, Logo chunna aur launcher icon badalna, Feedback page, Accessibility ke liye prominent-disclosure screen, Privacy policy me contact email (pata nahi). Doosre pending sawal user se: kaun sa logo (A-E), Feedback ka email aur developer ka naam, Notification do jagah rakhna.

## BANA: Settings ke pages design jaise exact + Dark mode + 5 logo (2 Jan 2027; user ne 31 Dec 17:14 ko kaha) — CI ke baad phone par jaanch BAAKI

- **Kya hua:** pehle (31 Dec, `94d38a1`) Settings pages bane the par design jaise nahi the. Ab dobara bane: gol Back button, icons wali rows, alag cards, Notification switch card, Permissions me chalu/band pill, About me logo tile, Debug ka code box, Licenses ki list. Saare naap `ui/SettingsKit.kt` me (canvas se liye).
- **Appearance:** Color scheme (System / Light / Dark), Language, Logo (A-E, har card me light + dark preview). Teeno chunav turant save hote hain.
- **Dark mode poori app me:** `ui/Theme.kt` me `RukoColors` (light aur dark, palette canvas wali). Purane rang-naam (`Ink`, `Paper`, `Muted`...) ab dark ke hisaab se badalte hain, isliye sirf composable ke andar chalte hain. Rukne wali orange screen dono modes me orange rehti hai.
- **Launcher icon:** 10 `activity-alias` (5 logo x light/dark); `data/LauncherIcon.kt`. Sirf app khuli ho tab ya user ke chunne par badalta hai.
- **Hinglish label design se:** "Detection tools", "About Ruko", "रुको कैसे काम करता है", Permissions/Notification ke text.
- **BAAKI:** Feedback (email chahiye) aur Accessibility ka prominent disclosure + consent (user: baad me). Asli phone par: dark mode har screen, launcher icon badalna, Xiaomi par behaviour.
- **Verify:** sirf CI (tests + build); koi screen phone par dekhi nahi.


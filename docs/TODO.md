# Ruko: chalti hui list (user bolta jaata hai, yahan judta jaata hai)

Nayi chat me pehle `docs/STATUS.md` aur ye file padho. Har item ka number badalna nahi, taaki user "#7 karo" bol sake.
Aakhri update: 27 Dec 2026 (#37 [UI list] bhasha ki gadbad, sirf likha; #36 [UI list] khali aankde page, sirf likha; #35 Setup: battery ka ek button, Notification ka seedha popup; #34 Settings page alag, Rules me sirf niyam; #33 Accessibility list ki lambi line chhoti ki; 25 Dec: #30 wajah ke statistics BANE, 25 Dec ko badla: chips hate, ek alag "आँकड़े" page; #29 login sirf Google se, #32 premium idea, #4 Play ka faisla).
Saath ki files: `docs/TEST_CHECKLIST.md` (phone par kya jaanchna hai), `docs/FUTURE.md` (baad ka plan, prototype me nahi).

## A. User ne kaha, karna hai (abhi baaki)

| # | Kaam | Haalat |
| --- | --- | --- |
| 1 | **Snapchat Spotlight bilkul detect nahi ho raha** | Snapchat ki Detection report chahiye (naya APK, Spotlight par 3-4 video swipe, Report copy). Report me "Android gave no screen content" aaye to Snapchat views chhupa raha hai |
| 2 | **Faltu permission buttons phone ke hisaab se hatana** (jo screen phone me nahi, uska button nahi) | **BANA** (13 Dec, commit `e2e6d19`, CI pass; phone par jaanch baaki, C #26). Auto-start / Battery saver sirf Xiaomi-Redmi-Poco par aur sirf jab screen asli me khule; baaki phones par nahi. Dusre makers ke screen naam jaanche nahi gaye, isliye nahi jode (FUTURE.md). "Ruko band ho jata hai?" help screen design (#3) ke saath |
| 3 | **Permission/Setup screens ka naya design** | **BANA** (13 Dec, commit `2021e08`, CI pass; phone par jaanch baaki, C #27). User ne "haan, implement karo" kaha. Setup (3 zaroori numbered cards + bina number ka extras card), Xiaomi madad screen (sirf Xiaomi/Redmi/POCO par), Home par "Accessibility बंद है" banner. Heading se ginti hata di. Design artifact (slug `8f01e8e7-...`) purana hai: usme notification extras card me hai aur heading "तीन अनुमति"; code ab sach hai |
| 4 | **Prototype ko promote karna + donation** | 13 Dec: user ne poocha "isme kya kar sakte hain". Plan chat me diya (neeche STATUS.md me bhi). Kuch bana nahi, kuch public nahi kiya. Pehle phone-jaanch (C) kar lo, tab promote. User se chahiye: kaunsa kadam pehle, aur apni donation ID (UPI/link) khud dena; hum koi ID nahi banate. **23 Dec faisla:** Ruko Play Store par jayega, par Play Console account abhi nahi hai; donation usi ke liye (US$25 ek baar ki fees, legal naam ka ID + card chahiye). Tab tak APK + GitHub. Play ke baad: personal account ho (13 Nov 2023 ke baad bana) to 12 tester x 14 din closed test, phir production ki arzi; Accessibility declaration ka approval (Ruko apne aap back dabata hai, policy ke "autonomous action" wale hisse se takra sakta hai, pakka nahi). Donor ko premium ka wada abhi NAHI (premium bana nahi, Play par Play Billing); "Supporter" perks soch sakte hain |

## B. Khule faisle (user ka jawab chahiye)

| # | Sawaal | Meri raay |
| --- | --- | --- |
| 5 | **Daily relief (roz ke free minute)** | **BANA** (13 Dec, commit `e2e6d19`, CI pass; phone par jaanch baaki, C #25). User ne "implement karo" kaha; maine Vikalp 1 (free minutes ka bank) chuna, default 10 min, Rules me 0-30 (5 ke kadam), 0 = band. Raat/sakht mode me nahi. Baat badalni ho to user bole |
| 6 | **"Ruko ne galat roka" button** | **RADD** (13 Dec): user ne kaha ye button nahi hona chahiye. Mat banao |
| 7 | **Charan 0: Shorts screen par channel/title ka text** (padhai wala idea) | **FUTURE.md me gaya** (13 Dec): prototype me nahi banega |

## C. Phone par jaanchna baaki (code bana hua hai, asli phone par kuch pakka nahi)

| # | Kya dekhna hai |
| --- | --- |
| 8 | Shorts feed par Ruko rokta hai? Instagram Reels par? (built-in IDs andaze par hain) |
| 9 | YouTube Shorts **editor** me galat pause nahi aata (`shorts_edit` ab SAFE). Saath me khatra: asli feed ki ID me "shorts_edit" na aaye. Feed ki report chahiye |
| 10 | Camera / Stories / DM par galat pause nahi (Instagram, YouTube, Snapchat) |
| 11 | **Swipe ginti**: 5 video badalne par pass khatam? Comments scroll na ginte? Report ki "scroll" lines me `from/to` aate hain ya -1, aur asli pager "PAGER, counted" likha aata hai? Warna us app me swipe limit kabhi nahi lagegi |
| 12 | Reason screen: keyboard bahar tap ya Done (✓) se hatta hai? Phir "देखने दो" aur 1/2/5 min buttons dikhte hain? |
| 13 | Home: jo app install nahi uski row gayab, neeche "ye bhi supported" line. Practice screen theek |
| 14 | Detection report: teeno apps ke scan ek saath aate hain (upar wali ginti-line me teeno ke number) |
| 15 | Owner user me service apne aap band to nahi hoti (Guest user me hoti hai, wo code dikkat nahi) |
| 16 | Raat (23-06) ka SEND_BACK sahi jagah hi chalta hai, aur Back se koi sheet/dialog nahi khulta |
| 17 | "Supported" shabd: Snapchat Spotlight ki pehchaan jaanchi nahi, isliye abhi bharose se nahi (item 1) |

| 25 | **Free minutes** (naya): pause nahi aata, toast aati hai, minute sirf asli dekhne par ghatte hain, khatam par pause wapas, raat/sakht me nahi, 0 par band | `docs/TEST_CHECKLIST.md` item 15-22 |
| 26 | **Permission buttons phone ke hisaab se** (naya): Xiaomi par Auto-start/Battery saver dikhte aur khulte hain; dusre brand par nahi; report ke upar `phone:` line | `docs/TEST_CHECKLIST.md` item 23-26 |

| 28 | **Notification toggle** (naya, 14 Dec): popup flow, Permission Denied section, onResume me chhupna, Android 12 aur 13+ | `docs/TEST_CHECKLIST.md` section 9 |
| 27 | **Naya Setup UI** (naya): 3 numbered cards + extras card; Start tabhi dabta hai jab 3 ho; Xiaomi par madad link/screen, dusre brand par nahi; Accessibility band hone par Home banner | `docs/TEST_CHECKLIST.md` section 8 |

## D. Baad me (user ne khud taala ya abhi nahi karna)

| # | Kaam | Note |
| --- | --- | --- |
| 18 | Signed rules ka key banana (`RULES_SIGNING_KEY` GitHub secret) | Sirf tab jab user in shabdon me khud kahe. Pehle ek safety-check ne roka tha, dusre tareeke se mat karo. Tab tak `RemoteRules.PUBLIC_KEY = ""`, kuch download nahi hota |
| 19 | Padhai wala idea (padhai dekh rahe ho to na roko): channel list, "padhai pass", device-model, YouTube API | **FUTURE.md me**, prototype me nahi (13 Dec). YouTube API/server tabhi jab wakeel DPDP (bachchon ka data) par haan kahe |
| 20 | Anonymous opt-in reports / koi bhi naya network kaam | CLAUDE.md: user ke kehne aur DPDP notice/consent ke baad hi |
| 21 | Release signing (play store ke liye) | Key kabhi commit nahi. Debug vs release samjha diya hai. Dhyan: GitHub APK aur Play ka signing key alag hua to GitHub walon ko Play version par update nahi milega (uninstall-reinstall). Release key pehle banao, aur Play me wahi key ka option dekhna |
| 22 | Alag phone/Android par jaanch (free): Samsung Remote Test Lab, Firebase Test Lab, emulator | User bolta hai test wo baad me khud karega |
| 23 | Branch `old-code-test` hatana | Proxy ne mana kiya; user github.com/hariom2008h/ruko/branches se haath se hataye. Ho sakta hai pehle hi hata diya ho |
| 24 | User ke purane public repo me keystore hain: asli ho to badalna | User ko bata diya hai |

## E. Ho chuka (CI pass), phone par jaanch ke liye C dekho

- Sirf install apps Home par + "ye bhi supported" line + practice/Detection fix (12 Dec)
- Reason screen keyboard: bahar tap / Done; "Hide keyboard" button hata diya (13 Dec)
- Detection report: har app ke aakhri 8 alag scan, "no screen content" line, ginti-line (13 Dec)
- YouTube Shorts editor SAFE (13 Dec)
- Swipe ginti ab sirf pager ke page badalne par (13 Dec)
- "Service का log" card Setup screen se hata (13 Dec)
- Faltu permission buttons: Xiaomi ke alawa phones par Auto-start/Battery saver gayab; `phone:` line report me (13 Dec, `e2e6d19`)
- Free minutes (daily relief, Vikalp 1, default 10, 0-30): Rules stepper, Home line, toast, service ginti (13 Dec, `e2e6d19`)
- Docs: `docs/FUTURE.md`, `docs/TEST_CHECKLIST.md` (13 Dec)
- Naya Setup UI, Xiaomi madad screen, Home banner, heading se ginti hatana (13 Dec, `2021e08`)
- Notification ab zaroori step nahi, apna toggle (Setup + Rules) popup-flow ke saath (14 Dec, `ec4af14`)

## F. Naye idea: sirf DESIGN bana, code "haan" ke baad (user: 18 Dec 21:17)

Design: claude.ai artifact "Ruko login aur aadat screens" (7 screens) https://claude.ai/artifact/GkB6CrMBdzDGMj9nzTjmk3 . Sab numbers sample hain.

| # | Kaam | Haalat |
| --- | --- | --- |
| 29 | **Login system, sirf Google se** (optional; mobile number / OTP NAHI, user 22 Dec; karan: premium features, user 23 Dec) | Design bana (3 screens: shuruaat, "kya jaayega", mera khata; phone aur OTP screens hata diye). Code NAHI. Google ke official button par unka logo zaroori hota hai, CLAUDE.md me doosri companies ke logo nahi: user tay kare (design me abhi text-only button). Pehle user batayega login KYUN chahiye (naye phone me backup / parent-bachcha / kuch aur). Phir: backend kya, DPDP notice + consent, 18 se kam umar ka consent (wakeel), aur CLAUDE.md ka waada "pehchaan bahar nahi jaati" badalna. INTERNET abhi sirf `RemoteRules` ke liye hai |
| 30 | **Aankde (statistics)**: ek alag scroll wala "आपके आँकड़े" page, Home par sirf "आँकड़े देखें" button | **BANA, phir 25 Dec ko user ke kehne par badla (commit `f4af963`, CI: compile + sab tests pass).** Pehle (24 Dec, `c4300d9`) wajah chips, "आदत" aur "वजहें" do screen aur Home ka "इस हफ़्ते" card tha. User ne 25 Dec ko kaha: chips poore hatao, aankdon ka page alag aur ek hi scroll me, aur gol (pill) shape me text neeche-neeche aane se bigadta hai. Ab: wajah screen par koi chip nahi; ek `ui/AnalyticsScreen.kt` (upar se neeche: avadhi aaj/7/30/sab, rukna + tulna, 3 ginti, roz ka chart, din ka hissa, app, maanga vs dekha, likhi hui wajahen, itihas mitao). **Gayi hui cheez:** "kaun si wajah kitni baar / kis wajah par kitna dekha" ab nahi (wajah sirf likhi hui list me). Naya on-device history (`history.log`, 90 din), tests: HistoryTest, InsightsTest, InsightStringsTest. **Phone par jaancha nahi**: `TEST_CHECKLIST.md` section 10. Login/premium isme NAHI (user ne mana kiya). Sab phone me, koi network nahi |
| 31 | Purana design artifact "Ruko permission screens" code se alag ho gaya | Abhi bhi "teen anumati" heading, Notification extras card me, Xiaomi buttons har phone par. Sync tabhi jab user bole |
| 32 | **Premium features + donors ko free premium** (user 23 Dec; SIRF DISCUSSION, kuch bana nahi, faisla baaki) | Raay di: rokna (core) free rahe. Play Store par ho to features ke badle paisa Play Billing se (donation ke badle premium bhi isi me aa sakta hai; Play Console/CA se confirm). Login premium ke liye zaroori nahi (Play Billing Google account se judta hai), tab chahiye jab donors ko alag se premium do ya backup/sync. Premium list ke idea: schedules/profiles, custom pass-wait, 30 din+ aankde + export, zyada apps, padhai mode, PIN lock, backup. **Tay (23 Dec):** Play par jayega, abhi console nahi; tab tak APK + GitHub. Isliye donors ko premium ka wada abhi nahi, Play ke baad Play Billing / promo code ka raasta dekhna |
| 33 | **System Accessibility list me Ruko ki line lambi aur ajeeb dikhti thi** (user ne 27 Dec ko screenshot bheja, Redmi/HyperOS) | **Code se theek kiya (27 Dec), phone par dekha nahi.** Wajah: `android:summary` me wahi lambi `service_description` thi, to list ke item me 8-9 line ka text dab kar dikhta tha. Ab chhota `service_summary` ("Shorts, Reels aur Spotlight par ek pal rokta hai") summary me; lambi description (privacy wada) sirf Ruko ke apne Accessibility page par. Description me "Ruko YouTube Shorts..." ko "...Spotlight ko pehchaan kar..." kiya (vyakaran). Dekho: `TEST_CHECKLIST.md` item 61 |
| 34 | **Language + Notification "Settings" me, "नियम" page saaf; rozana chhoot / free minutes ka layout** (user ne 27 Dec ko screenshot bheja) | **Code se kiya (27 Dec), phone par dekha nahi.** Naya `ui/SettingsScreen.kt` (Language + Notification), Home ke upar "नियम" ke paas naya "सेटिंग्स" button (naam ab bachi jagah leta hai, button do line me nahi tootte). "नियम" se Language aur Notification hata. Do number-card (roz ki chhoot, free minutes) ka layout: title, poori chaudai me line, beech me gol −/+ (52dp) aur fixed chaudai ka number. Pehle text aur stepper ek hi row me the, text sankri patti me 4 line ho jaata tha aur stepper ek card me thoda alag jagah par tha. Dekho: `TEST_CHECKLIST.md` item 62, 63 |
| 35 | **Setup: battery ke itne button nahi; Notification ka seedha system popup** (user ne 27 Dec ko screenshot bheja) | **Code se kiya (27 Dec), phone par dekha nahi.** (1) "Phone इसे बंद न करे" card: ab ek hi bada button "Battery की छूट दें" + (Xiaomi par) "Xiaomi / HyperOS पर पूरी मदद देखें" link. Auto-start / Battery saver ke button Xiaomi par sirf us madad screen me (pehle se wahin the). Dusre brand par unki apni screen ka button pehle jaisa. (2) Notification card ab checkbox nahi: "अनुमति दें" button jo seedha Android ka notification popup kholta hai (Android 13+); manzoor hone par "✓ हो गया". Android 12 ya purane par permission hoti hi nahi, to card apne aap "✓ हो गया" aur notification ON. Settings page me wahi on/off toggle rehta hai. Dekho: `TEST_CHECKLIST.md` item 23-25, 32, 39-47 |
| 36 | **[UI list] Aankde page par koi data na ho to page ajeeb aur bura dikhta hai** (user ne 27 Dec ko screenshot bheja, English, bilkul nayi install) | **SIRF LIKHA, ABHI KARNA NAHI.** User apni "UI changes" ki list bana raha hai; wo list baad me ek saath implement hogi, tab tak is page ko mat badlo. Screenshot me dikha: upar Back + "Your stats" + 4 avadhi button (Today / 7 days / 30 days / All), unke neeche sirf ek line "Nothing recorded for this time." aur ek chhoti privacy line ("Reasons and counts stay on this phone..."), baaki poori screen khali. User ko ye bahut kharab laga. Code abhi: `ui/AnalyticsScreen.kt` (khali haalat me `strings.habitEmpty` + `historyStaysHere`, line ~91 aur ~137). **Naye UI complaints ke liye is tag `[UI list]` se judo**, taaki baad me ek saath mil sakein |
| 37 | **[UI list] Bhasha (language) ki gadbad: English me aadhi Hindi, Hindi me English shabd Hindi me likhe, "Notification" ko "सूचना" likhna galat** (user ne 27 Dec ko 6 screenshot bheje: Rules English, Settings Hindi, Home Hindi x2, Pause screen Hindi x2; "0 बार" aur "रुको।" par laal ghera) | **SIRF LIKHA, ABHI KARNA NAHI** (user ki UI list me jaayega). User ne kaha (voice se likha, "सोचना" = "सूचना"): (1) language badalne par **English** section me aadhi Hindi aadhi English dikhti hai, wahan poori English honi chahiye; (2) **Hindi** section me jo shabd English ke hain (Notification, Battery, Accessibility, Settings...) wo English me hi aane chahiye, taaki user confuse na ho; "Notification" ka matlab sab samajhte hain, "सूचना" theek nahi. **Audit 27 Dec (code padhkar, kuch badla nahi):** `core/Strings.kt` ka English block (151 field) me ek bhi Devanagari shabd **nahi** hai, aur `Strings.kt` ke bahar bhi koi Devanagari text nahi. To "English me aadhi Hindi" ka asli screen abhi pata nahi: user se exact screen / screenshot (English chuni hui) chahiye. Dhyan: `res/values/strings.xml` ke `service_summary` / `service_description` (system ki Accessibility list me dikhte hain) Roman Hinglish + English me hain aur app ki chuni bhasha ke saath nahi badalte (system padhta hai). Hindi block (`hindi = hinglish.copy(...)`, 65 override) me tech shabd jaan-boojh kar shuddh Hindi me hain: "सूचना", "सुलभता सेवा", "सेटिंग", "बैटरी सेवर", "ऑटो-स्टार्ट", "ऐप", "फ़ोन", "इंस्टॉल", "स्विच". Ek jagah (Home ki "ये भी supported हैं..." line, `alsoSupported`) screenshot me Hinglish wali line dikhi jabki Hindi override alag likha hai: shayad screenshot Hinglish chuni hue ka tha, pakka nahi. **Baad me tay karna padega:** agar Hindi me tech shabd English me aa jayen to "हिंदी" aur "Hinglish" me fark kya rahega (Hinglish = Devanagari + English shabd pehle se). Iske liye user ki list aane par poochho. Code: `core/Strings.kt` (`hindi`, `english` block) |

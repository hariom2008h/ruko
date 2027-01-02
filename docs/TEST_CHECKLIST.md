# Phone par kya kya jaanchna hai (user ke liye)

Code bana hua hai aur CI me compile + tests pass hain, par **asli phone par kuch pakka nahi** (`CLAUDE.md`).
User ye khud karega aur natija batayega. Natija milte hi `docs/TODO.md` aur `docs/STATUS.md` me likho.

**Pehle:** GitHub → Actions → sabse naya "Build APK" run → `app-debug` artifact → install. Accessibility **owner user**
me chalu karo (Guest user me wo apne aap band ho jati hai; wo code ki dikkat nahi). Settings → "पहचान जाँचने के tools" (31 Dec se Rules me nahi, Settings me hai) →
Detection report **ON**.

Har item ke saamne likho: ✅ theek / ❌ galat / ❓ pata nahi, aur jo dikha wo.

## 1. Pakadna (sabse zaroori)

1. YouTube **Shorts feed** kholo → Ruko ka pause screen aata hai? (TODO #8)
2. Instagram **Reels** kholo → pause aata hai? (#8)
3. Snapchat **Spotlight** kholo, 3-4 video swipe karo → pause aata hai? Na aaye to Detection report copy karke bhejo (#1, #17)
4. Report me "Android gave no screen content" likha aaye to bhi bhejo (Snapchat chhupa raha hoga)

## 2. Galat pause nahi aana chahiye

5. YouTube Shorts **banana/editor** (camera, "Discard / Save as draft") → koi pause nahi (#9)
6. Instagram: Camera, Stories banana, DM (messages) → koi pause nahi (#10)
7. Snapchat: Camera, Chat → koi pause nahi (#10)
8. Ulta khatra: YouTube ka **asli Shorts feed** ab bhi rukta hai (yani feed ki ID me "shorts_edit" nahi aayi)? (#9, aur 1 dekho)

## 3. Swipe ginti (#11)

9. Pass lekar 5 Shorts/Reels swipe karo → 5 ke baad pause wapas aata hai?
10. Comments kholo aur unhe scroll karo → ye swipe me nahi ginne chahiye (pass jaldi khatam nahi hona chahiye)
11. Report me "scroll" lines dekho: `from=` / `to=` ke number aate hain (ya -1)? Asli video badalne par "PAGER, counted"
    likha hai? Comments par "not the pager, not counted"? Warna us app me swipe limit kabhi nahi lagegi

## 4. Reason screen (#12)

12. "फिर भी देखना है" → likhne ki jagah par tap karo → keyboard khulta hai
13. Keyboard ke bahar kahin tap karo, ya keyboard ka ✓ (Done) dabao → keyboard hat jata hai?
14. Keyboard hatne ke baad "देखने दो" aur 1 / 2 / 5 minute wale buttons poore dikhte hain?

## 5. Free minutes (naya, 13 Dec)

15. Rules → "रोज़ के free minutes" me 10 (default) dikhta hai; − / + se 0 se 30 tak 5-5 ke kadam me badalta hai
16. Free minutes (jaise 5) rakho, kisi app ke Shorts kholo → **pause nahi aata**, ek chhoti toast "free N मिनट बाकी" aati hai
17. Shorts dekhte raho: minute ginte hain? Home par "आज के free minutes" me kam hote jaate hain? (Home par wapas aao)
18. Free minutes khatam hone par normal pause screen wapas aata hai? Home par "ख़त्म" dikhta hai?
19. Free minutes chalte waqt Shorts chhodkar doosra app ya Home kholo, ya screen band karo → minute nahi ghatne chahiye (Home par dekho)
20. Free minutes **0** karo → Home par wo line gayab, aur pehli baar se pause aata hai
21. Raat (23:00-06:00) ya Sakht mode me free minutes nahi milte (seedha Back), Home par line gayab
22. Aadhi raat ke baad bank wapas poora hota hai

## 6. Permission buttons phone ke hisaab se (naya, 13 Dec, #2)

23. Redmi/Xiaomi par: Setup ke "Phone इसे बंद न करे" card me ab sirf **ek** bada button "Battery की छूट दें" aur neeche "Xiaomi / HyperOS पर पूरी मदद देखें" link (Auto-start / Battery saver ke alag button Setup me nahi). Link ke andar step 1 aur 2 me "Auto-start खोलें" / "Battery saver खोलें" hain aur dabane par sahi screen khulti hai? (#35)
24. Agar wo screen na khule: app info khulta hai, aur wo button ab dikhna band ho jata hai? (Madad wali screen me bhi wo step bina button ke dikhe)
25. **Dusre brand ke phone** (Samsung, Realme, Oppo, Vivo, OnePlus, Pixel...) par Xiaomi wala link **nahi** dikhna chahiye. Jis brand ki Auto-start / Battery saver screen phone me ho, uska button Setup me pehle jaisa dikhe
    Battery / Notification / Accessibility / Overlay wale buttons har phone par rahte hain
26. Detection report copy karke dekho: sabse upar ek `phone:` line hai (company, model, Android version, kaunsi
    maker screen khulti hai)? Isse pata chalega ki doosre phone par kya hua

## 7. Home aur baaki (#13-#16)

27. Jo app phone me install nahi, Home par uski row gayab; neeche **koi** "ye bhi supported hain..." line nahi (27 Dec ko hata di, #42). Koi bhi supported app install na ho to card me "YouTube, Instagram ya Snapchat phone me nahi mila..." wala text abhi bhi dikhe (#13)
28. "रोक वाली screen आज़माएँ" practice theek chalti hai, aankde nahi badhte (#13)
29. Detection report me teeno apps ke scan ek saath, upar ginti-line me teeno ke number (#14)
30. Owner user me Accessibility apne aap band nahi hoti, notification "रुको चालू है" dikhti hai (#15)
31. Raat (23-06) ka seedha Back sahi jagah chalta hai, aur Back se koi sheet/dialog nahi khulta (#16)

## 8. Naya Setup UI (naya, 13 Dec, #3)

32. Setup ke upar heading "ज़रूरी अनुमति, फिर काम शुरू" (koi ginti nahi). Cards: 1 Accessibility, 2 दूसरे apps के ऊपर, phir bina number ka Notification card (isme "अनुमति दें" button, checkbox nahi), phir bina number ka "Phone इसे बंद न करे" card
33. "शुरू करें" tab tak dhundhla/band rehta hai jab tak 1 aur 2 dono hari (✓ हो गया) na ho jayein; dono ke baad narangi hota hai. Notification ON hone ki zaroorat nahi
34. "App info खोलें" button par dark kinara (outline) dikhta hai, safed par safed nahi
35. Xiaomi/Redmi/POCO par: extras card me "Xiaomi / HyperOS पर पूरी मदद देखें" link dikhta hai, dabane par 4 step wali screen khulti hai, aur Back/"ठीक है, हो गया" se wapas aata hai. Dusre brand par ye link **nahi** dikhna chahiye
36. Setup ho jane ke baad Accessibility band karo → app kholne par Home ke upar bada kala banner "Accessibility बंद है"; "Accessibility चालू करें" dabane par settings khulti hain; wapas aane par banner gayab
37. Banner ke neeche: Xiaomi par "बार-बार बंद हो तो: Xiaomi की मदद", dusre phones par "Restricted" hint + "App info खोलें"
38. Setup ke baad Accessibility band karo → Setup **nahi** aata, Home aata hai. Overlay ki anumati hatao → Setup wapas aata hai. Notification band karne par Setup **nahi** aana chahiye

## 9. Notification toggle (naya, 14 Dec)

39. Fresh install par Setup ke Notification card me "अनुमति दें" button hai (checkbox / toggle nahi) aur uske neeche koi "Permission Denied" section nahi dikhta
40. **Android 13+ phone** (Redmi Note 13 Pro, Android 15): "अनुमति दें" dabao → Android ka system popup seedha aata hai. "Allow" → button hara "✓ हो गया" ho jata hai, koi denied section nahi
41. Wahi, "Don't allow" → button wapas "अनुमति दें" rehta hai, uske neeche "Notification की अनुमति ज़रूरी है..." + "Settings खोलें" button
42. "Settings खोलें" → Ruko ki **Notification settings** seedhe khulti hain (App info nahi). Wahan notification chalu karke wapas aao → denied section apne aap chhup jata hai (button abhi "अनुमति दें" hi rahega, tum phir dabao → ab bina popup ke seedha "✓ हो गया")
43. Do baar "Don't allow" ke baad "अनुमति दें" dabao (Android popup dabata hai) → bina popup ke denied section dikhta hai
44. Toggle ON hone par chup notification "रुको चालू है" dikhti hai (Accessibility chalu ho to); OFF karne par chali jati hai
45. Toggle ab **Settings** page me hai (Rules me nahi) aur wahi kaam karta hai; app band karke kholo to saved halat (ON/OFF) wahi rehti hai
46. (Agar Android 12 ya purana phone mile) Setup me Notification card **apne aap "✓ हो गया"** dikhe (koi popup nahi), aur Settings page ka Notification toggle ON dikhe. Agar system me is app ki notification band ho to card "अनुमति दें" dikhaye, dabane par denied section aaye
47. Purani APK se update karne par (jinhone pehle Setup kar liya tha): Settings page me Notification toggle ON dikhta hai aur notification pehle jaisi chalti hai

## 10. Aankde (statistics) (naya, 24 Dec, #30; 25 Dec ko badla: chips nahi, ek page)

48. Pause screen par "फिर भी देखना है" → wajah screen par sirf text box aur minute chunna. **Koi chip nahi.** 3 shabd likhne par "देखने दो" chalta hai
49. Wajah screen par "आपकी वजह सिर्फ़ इस phone में रहती है।" jaisi koi extra line nahi
50. Home: "पिछली बार आपने लिखा था" aur "इस हफ़्ते" card **nahi** hone chahiye. Uski jagah ek poori chaudai ka outline button "आँकड़े देखें" (nayi install par bhi dikhe)
51. Button dabao: ek alag page "आपके आँकड़े", sab kuch ek hi scroll me upar se neeche (alag "आदत" / "वजहें" screen nahi). Bilkul nayi install par (kuch record nahi): "अभी हिसाब नहीं..." jaisa saaf text, koi khali chart / 0 ka dhaancha nahi
52. 3-4 baar "वापस चलो" dabao, 1-2 baar pass lo (wajah likhkar), ek video dekho jab tak pass chale. Aankde page: aaj ka count sahi ho (ख़ुद छोड़ा = "वापस चलो" ki ginti, छूट ली = pass ki ginti). Avadhi (aaj / 7 din / 30 din / सब) badalne par ginti badle
53. **Sabse zaroori:** pass ke dauran jitne minute asli me video dekha, "मिनट देखे" aur "जितना माँगा, उतना देखा?" me lagbhag utna hi dikhe (±1 min). Pass poora hone ke baad hi "माँगे/देखे" wali line aati hai. Free minute me dekhne par "मुफ़्त मिनट में ... देखे" line aani chahiye
54. Raat (23-06) ya strict mode me bina pooche wapas bheja jaye: "रुको ने भेजा" ginti badhe, "ख़ुद छोड़ा" nahi
55. Page ke neeche likhi hui wajahen: sabse nayi upar, har ek ke saath din/samay, app, kitna माँगा / kitna देखा. 5 se zyada ho to "सब दिखाएँ" / "कम दिखाएँ". Koi chip ya wajah-wise % **nahi**. Pass ke liye wajah likhna zaroori hai, isliye is list me har pass dikhna chahiye
56. "इतिहास मिटाएँ" → pehle poochta hai (inline, page me hi); "रहने दें" se kuch nahi hota; "हाँ, मिटाएँ" se sab saaf, page wapas "अभी हिसाब नहीं"
57. Back: aankde page se Back → Home. Home se Back app band
58. App band karke dobara kholo, phone restart karo: history bani rehni chahiye. Ruko ko "Force stop" karo, phir 1-2 rukne ke baad bhi purani ginti bachi ho
59. "रोक वाली screen आज़माएँ" (demo) se history me kuch **nahi** judna chahiye
60. Teeno bhashaon me (Hinglish, हिंदी, English) aankde page ke shabd poore dikhein. **Gol (pill) shape ki jaanch:** avadhi ke 4 button ek-ek line me, Home/Setup/Rules ke gol button, Language picker, aur pause screen ka "...खुला है" wala pill. Kisi me text ke neeche-neeche aakar shape ke upar na chadhe, aur kuch katta ya bahar nikalta na ho. **Chhote phone par aur Settings me bada font** lagakar bhi dekho
61. (#33) Phone Settings → Accessibility → Downloaded apps: Ruko ke saamne sirf ek chhoti line ("Shorts, Reels aur Spotlight par ek pal rokta hai") dikhe, 8-9 line ka lamba text nahi, aur kuch kat kar ya ulta-seedha na dikhe. Ruko par dabane se uske apne page par poori description (privacy wala wada) dikhe
62. (#34) Home ke upar "रुको" ke saamne do button: "नियम" aur "सेटिंग्स", dono ek-ek line me (do line me na tootein). "सेटिंग्स" kholo: (31 Dec se ye badla, item 64-80 dekho; pehle yahan sirf Language aur Notification toggle tha); Back se Home. "नियम" page par ab Language aur Notification **nahi** hone chahiye
63. (#34) "नियम" page: "रोज़ की छूट" aur "रोज़ के free minutes" dono card ek jaise: upar title, neeche poori chaudai me line (dabi hui nahi), uske neeche beech me gol − aur + button aur bich me bada number. Dono card me − / + bilkul ek ke neeche ek. Number badalne par (3 → 4, 10 → 15) button hilen nahi

## 11. Settings ke naye pages (31 Dec 2026, TODO #38, #39, #43, #44); CI ke baad phone par dekhna baaki

64. Home → "सेटिंग्स": ek saaf list. Upar ek card: Appearance, Permissions, पहचान जाँचने के tools (har row ke daayein `›`). Beech me Notification toggle. Neeche ek card: Ruko के बारे में (daayein version, jaise 1.0), Ruko कैसे काम करता है, Debug info. Language yahan **nahi** honi chahiye. Back se Home
65. Settings → Appearance: abhi sirf Language ka card (Hinglish / हिंदी / English). Badalte hi poora app usi bhasha me ho jaye; Back se Settings
66. Settings → Permissions: Accessibility, दूसरे apps के ऊपर दिखना, Notification, Battery ke card. Jo chalu hai uska button hara "✓ हो गया"; jo band hai uska button usi kaam ka (Settings खोलें / अनुमति दें). Har button asli sahi screen kholta hai. Android 12 ya purane phone par bhi Notification toggle ko Settings me **OFF** karke Permissions kholo: wo apne aap ON **nahi** hona chahiye
67. Permissions page par Xiaomi/Redmi/POCO par "Xiaomi / HyperOS पर पूरी मदद" link dikhe aur madad screen khule; Back dabane par Permissions page par wapas aaye (Home par nahi). Dusre phones par Auto-start / Battery saver ke button sirf tab dikhein jab phone me wo screen asli me ho
68. Permissions ke neeche note: Internet aur "phone चालू होने पर शुरू होना" ke liye button nahi; likha ho ki Internet sirf ek optional rules file ke liye hai
69. Setup screen (nayi install) pehle jaisi hi dikhe aur chale: 3 numbered cards, Accessibility / overlay / battery ke button pehle jaise (ye cards ab Permissions page ke saath ek hi code se bante hain, isliye zaroor dekhna)
70. Settings → पहचान जाँचने के tools: pehle jaisa kaam kare. Back dabane par **Settings** par aaye (pehle Rules par aata tha). Rules page ke neeche ab koi Detection button **nahi**
71. Settings → Ruko के बारे में: naam "रुको", Version (jaise 1.0 (1)) aur Package `com.ruko.app` sahi dikhein. Neeche do row: Open source licenses aur Privacy policy
72. About → Open source licenses: 4 row (Anek Devanagari font, Jetpack Compose, AndroidX, Kotlin) har ek ke neeche license ka naam. Row dabao → poora license text khule (Apache wala lamba, font wala SIL OFL). Scroll theek chale, text kata na ho. Back → licenses list, phir Back → About
73. About → Privacy policy: 7 hisse (Ruko kya karta hai, Screen se kya padhta hai, Phone me kya save hota hai, Bahar kya jata hai, Anumatiyan, Aapke haath me, Badlav) aur upar "आख़िरी बदलाव: 31 दिसंबर 2026". Teeno bhashaon me poora text dikhe. **Padhkar batao koi line galat ya apne app ke kaam se alag lage to** (khaas kar "Phone me kya save hota hai": 90 din, 200 akshar, wajah save hoti hai)
74. Settings → Ruko कैसे काम करता है: 4 numbered cards. Teeno bhashaon me
75. Settings → Debug info: upar samjhane wala text, neeche ek box jisme "Ruko 1.0 (1)", package, phone ki line, language, Accessibility / overlay / battery / notification ki halat (yes/no) aur "recent notes" (service ke chhote notes). "Copy करें" dabao → button "✓ Copy हो गया" ho, aur kisi jagah paste karke dekho wahi text aaye. Isme **naam, number, history ya screen ka text nahi** hona chahiye
76. Back ka poora raasta: Home → Settings → About → Licenses → ek license → Back, Back, Back, Back = wapas Home. Android ka system back gesture bhi isi tarah chale. Rotate karne par (ya app ko recents se wapas lane par) usi page par rahe
77. Teeno bhashaon me har naye page ka heading sahi dikhe aur kahin text kata/ulta-seedha na ho; lambe heading (Open source licenses, Ruko कैसे काम करता है) do line me aa jayein to theek dikhein
78. Notification do jagah hai (Settings ka toggle aur Permissions ka card). Ek jagah badlo, dusri jagah bhi sahi halat dikhe

## 12. Design-exact Settings + Dark mode + Logo (2 Jan 2027, TODO #40, #41, #45); CI ke baad phone par dekhna baaki

79. Settings → Appearance: Color scheme "Dark" dabao → poori app turant dark ho (Home, Rules, Stats, Settings, Permissions, About). "Light" → light. "System" → phone ke dark mode ke saath chale (phone ka dark mode badal kar dekho). Status bar ke icon dark me safed, light me kaale dikhein
80. Dark mode me: kisi bhi screen par kaala text kaale background par ya safed text safed card par na ho; Home ka "aapne itni baar roka" panel, Stats ka bada panel, "Accessibility chalu karein" wala banner, gol buttons, Switch/Checkbox sab padhne layak hon
81. Rukne wali (orange) screen dono modes me orange + gehra text ho. "Fir bhi dekhna hai" wali wajah likhne ki screen dark me sahi dikhe (text box ka text saaf padhe)
82. Appearance page design jaisa: upar Color scheme ka 3 hisse wala chunav, Language ka 3 hisse wala chunav, neeche Logo ke 5 card (2 kolum). Chuna hua card par orange outline + tick. Har card me do preview (orange tile wala light, gehra tile wala dark)
83. Language badlo (Hinglish / हिंदी / English): poori app usi bhasha me; Settings ke naam design jaise (Hinglish me "Detection tools", "About Ruko")
84. Settings page design jaisa: 3 alag card (Appearance, Permissions, Detection tools) icon ke saath, Notification switch card (orange switch), neeche group (About Ruko 1.0, रुको कैसे काम करता है, Debug info). Permissions ke saamne "सब चालू" tabhi jab chaaron permission chalu hon
85. Permissions page: har card par chalu/band pill, button (chalu = outlined "Settings खोलो", band = orange). Xiaomi par "आपके phone के लिए" group. Notification card ka button sahi kaam kare (band ho to "अनुमति दें")
86. Logo chunne par **phone ka launcher icon** badle (light me orange tile, dark me gehra tile). **Jaanch:** har logo A-E ek baar chun kar home screen / app drawer dekho; icon der se badle to kitni der; home screen ka shortcut gayab hua ya nahi; Xiaomi/HyperOS par app ek baar band hui ya nahi
87. Color scheme badalne par bhi launcher icon (light/dark variant) badle. Phone ka dark mode app band rehte badlo: icon agli baar app kholne par badalta hai (pehle nahi)
88. About: chuna hua logo bada tile me, "रुको", "Version 1.0 (1)", Package, Open source licenses, Privacy policy. Debug info: box me text, niche orange "Debug info कॉपी करो" button

## Natija kaise bhejna hai

Phone se sirf itna: item number + ✅/❌ + ek line. Gadbad ho to us app ki **Detection report** (Report copy) bhejo; usme
sirf view ID, class aur size hota hai, screen ka text nahi.

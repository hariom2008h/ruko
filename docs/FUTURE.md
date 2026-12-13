# Future plan (baad me, PROTOTYPE me nahi)

User ka faisla (13 Dec 2026): ye sab **prototype me nahi banana**. Pehle prototype ko asli phone par pakka karna
(`docs/TEST_CHECKLIST.md`), phir use promote karna taaki donation ikattha ho (TODO #4). Ye file sirf yaad rakhne ke
liye hai ki kya soch liya gaya hai. Koi item yahan se tab tak shuru na karo jab tak user khud "isko karo" na bole.
Pura soch-vichar `docs/STATUS.md` me hai (padhai wale sections, 12 Dec).

## 1. Padhai wala idea (TODO #7 / #19)

**Idea:** bachche YouTube par padhai ki cheezein bhi dekhte hain. Padhai ka Short dekh rahe ho to na roko, warna roko.

- Rukawat: "padhai ka hai ya nahi" jaanne ke liye channel/title ka text padhna padega. Abhi ka waada (`CLAUDE.md`):
  screen ka text kabhi nahi padhte/save karte. Ye niyam badalna user ka faisla hoga.
- Teen tareeke: (A) "padhai pass" (khud-ghoshna), (B) channel ki safed-soochi (sabse bharosemand, default "roko"),
  (C) title ke shabd / chhota classifier (kamzor, sirf doosra vote).
- Sujhaye charan: **Charan 0** asli phone par dekhna ki Shorts screen par channel/title ka text accessibility me milta
  hai ya nahi (sirf screen par, SAVE nahi) → Charan 1 signed channel-list (sirf download) + "padhai pass" →
  Charan 2 chhota classifier doosre vote ke taur par → Charan 3 local sudhar-soochi + mata-pita PIN.
- DPDP: 18 se kam ke liye mata-pita ki sahmati, bachchon par tracking/behavioural monitoring par roke (dhara 9).
  Wakeel se poochhe bina text padhna ya kuch bahar bhejna shuru nahi.

## 2. Device ke andar model (khud seekhna)

- Poori processing phone ke andar. Chhota classifier (kuch MB) lagbhag har phone par chal jata hai; bade model
  (Gemini Nano jaise) sirf chuninda phones par aur scroll ke dauraan lagatar chalana vyavharik nahi.
- "Khud train" ka sahi roop: user ke sudhar (padhai tha / nahi tha) ko local soochi me jodna, mitaane ka option do.
  Asli training phone par nahi.
- Pehle labeled data chahiye (Hinglish padhai Shorts titles); wo abhi nahi hai aur use ikattha karna bachchon ka data hai.

## 3. YouTube API

- User ne kaha tha: ho sake to karo, disclaimer de denge. Sach: video ID Shorts screen se shayad na mile; quota
  10,000 unit/din poore project ka; sirf disclaimer DPDP ke liye kaafi nahi (bachchon par tracking consent se bhi
  nahi khulti). Pehle Charan 0, wakeel ki haan, phir sochna.
- Agar kabhi bane: sirf public channel handle, koi user/device ID nahi, server par koi log nahi.

## 4. Signed rules ka key + khud-seekhne wala ID system

- `RemoteRules.PUBLIC_KEY = ""` hai, yaani abhi kuch download nahi hota. Key banana (`RULES_SIGNING_KEY` secret)
  sirf tab jab user in shabdon me khud kahe; pehle ek safety-check ne roka tha, dusre tareeke se mat karo.
- Bada vision: users ke phone se (opt-in) anonymous reports → naye view ID apne aap → signed rules. Ye naya network
  kaam hai: user ke kehne + DPDP notice/consent (+ wakeel) ke baad hi. Screen ka text kabhi nahi jaayega.

## 5. Release aur test

- Release signing (Play Store / GitHub Release): key kabhi commit nahi. Debug aur release ka antar samjha diya hai.
- Alag phone/Android version par free jaanch (Samsung Remote Test Lab, Firebase Test Lab, emulator): user baad me.
- Maker screens (Oppo/Realme/Vivo/Samsung/OnePlus...): `core/Oem.kt` me abhi sirf Xiaomi hai. Dusre makers ke screen
  naam tab jodna jab asli phone par jaanch ho jaye; tab tak un phones par wo buttons nahi dikhte.

## Jo ab nahi banega

- **"Ruko ne galat roka" button** (TODO #6): user ne mana kiya (13 Dec). Mat banao.

# App kya karta hai

## Mool vichaar

Short video aadat se khulta hai. Ruko beech mein ek chhota ruka daalta hai, taaki dekhna
soch-samajh kar liya faisla ho. **"वापस चलो" hamesha sabse bada button hai.**

## Flow

1. **Setup** (13 Dec, naya design): bhasha chuno. **Zaroori** cards, jo har phone par ek jaise hain: 1 Accessibility,
   2 Display over other apps. "Shuru karein" tabhi dabta hai jab dono ho chuke hon. **Notification ab zaroori nahi
   (14 Dec)**: bina number ka toggle (Setup me aur Rules screen me), neeche dekho. Heading me
   koi ginti nahi likhi ("ज़रूरी अनुमति, फिर काम शुरू"), kyunki phone ke hisaab se extra cheezein badalti hain.
   Neeche ek **bina number wala extra card** ("Phone इसे बंद न करे", zaroori nahi): Battery ki chhoot, aur
   Auto-start / Battery saver sirf jab phone par wo screen ho. Xiaomi/Redmi/POCO par "Xiaomi par poori madad"
   link bhi (4 step ki alag screen).
2. **Home**: aaj kitni baar ruke, kitni baar aage badhe, bachi chhoot, teeno apps ki rok, aakhri kaaran.
3. **Rok screen**: short video khulte hi. Countdown chalta hai.
4. **Kaaran screen**: kam se kam 3 shabd likho, 1 / 2 / 5 minute chuno.
5. **Niyam**: bhasha aur neeche wale rules.

## Rules aur numbers

| Rule | Value | Default |
| --- | --- | --- |
| Rozana free minute | 0 se 30 (5 ke kadam), 0 = band | 10 |
| Rozana chhoot | 1 se 10 | 3 |
| Intezaar | 15, 30, 60, 120 second (aaj jitni chhoot li, utna lamba) | badhta hua: chalu |
| Intezaar, badhna band | hamesha 15 second | |
| Chhoot ka samay | 1, 2, 5 minute | 2 chuna hua |
| Kaaran | kam se kam 3 shabd, zyada se zyada 200 akshar | |
| Swipe seema | chhoot ke dauraan video 5 baar badle (sirf Shorts/Reels/Spotlight ka pager; comments ka scroll nahi), phir dobara rok | chalu |
| Raat ki rok | 23:00 se 06:00, sawaal nahi, seedha Back | chalu |
| Sakht mode | hamesha seedha Back | band |
| Apps ki rok | YouTube, Instagram, Snapchat alag-alag | teeno chalu |

## Barik baatein

- **Notification toggle (14 Dec, user ka faisla):** shuru me band, koi extra section nahi dikhta. ON karne par:
  Android 12 ya purana: `areNotificationsEnabled()` true to ON rehta hai, false to wapas OFF + "Permission Denied"
  section. Android 13+: `POST_NOTIFICATIONS` mili hui ho to ON, nahi to system popup. Popup me mana ho (ya
  Android ne popup dabaya) to toggle wapas OFF (save), aur toggle ke neeche "Permission Denied" section: chhota
  sandesh + "Settings खोलें" (seedha `ACTION_APP_NOTIFICATION_SETTINGS`). Settings se wapas aane par
  (onResume) agar notification ab chalu hain to section apne aap chhup jata hai. Toggle ON hone par hi Ruko ki
  chup "chal raha hai" notification aur "band ho gaya" yaad-dilaane wali notification dikhti hain.
- **Free minute (13 Dec):** roz ke kuch minute bina sawaal, bina chhoot ke. Teeno apps ke liye ek hi bank,
  aadhi raat ko wapas bharta hai. Sirf tab ginte jaate hain jab user asli me kisi roke hue app ke short video
  dekh raha ho (screen chalu, rok screen na dikh rahi ho, koi chhoot na chal rahi ho). Raat ki rok aur sakht
  mode me free minute nahi milte (wahan seedha Back). Bank khatam hone par normal rok screen + chhoot.
  Free minute ke dauraan swipe seema nahi lagti. Shuru me "free N minute baaki" toast, minute me ek baar se
  zyada nahi. Home par "aaj ke free minutes" line (0 ho, raat ho ya sakht mode ho to chhupi).
- **Accessibility baad me band ho jaye (Setup ho chuka):** Setup par nahi bhejte; Home ke upar bada banner
  "Accessibility बंद है" + "Accessibility चालू करें". Xiaomi par neeche "Xiaomi की मदद" link, dusre phones par
  "Restricted" wali hint aur App info. Overlay hat jaye to Setup wapas aata hai.
- Maker wale buttons (Auto-start, Battery saver) sirf tab dikhte hain jab phone Xiaomi/Redmi/Poco ho aur wo
  screen asli me khul sakti ho. Baaki phones par ye buttons nahi dikhte (13 Dec).

- Chhoot sirf usi app ke liye hai jisme li gayi.
- Chhoot khatam hone par bachi chhoot na ho to rok screen par sirf "वापस चलो" dikhta hai.
- "फिर भी देखना है" countdown poora hone par hi dabta hai.
- Aaj ke aankde aadhi raat ko zero ho jaate hain.
- Chalu chhoot service ke restart hone par khatam ho jaati hai.
- "रोक वाली screen आज़माएँ" abhyaas hai, usme kuch gina nahi jaata.
- Rok screen aane par video ki awaaz band hoti hai, aur band hone par wapas aati hai.
- Home par sirf wahi apps dikhte hain jo phone me install hain. Jo nahi hain unke naam neeche ek
  line me aate hain ("ye bhi supported hain"), bina logo aur bina switch ke. Teeno na hon to saaf
  sandesh. Install/uninstall ka pata app dobara khulne par lagta hai. Jo app nahi hai uski switch-setting yaad rehti hai.
- Practice screen pehle install app ka naam dikhati hai; koi na ho to "Short video".
- Kaaran screen par keyboard do tareeke se hat sakta hai: kahin aur tap, ya keyboard ka Done (✓).
  Alag "Keyboard hatao" button nahi hai (user ko UI kharab lagi, 13 Dec).

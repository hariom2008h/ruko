# rules/

`rules.txt` is the list of extra view IDs that Ruko downloads once a day. `rules.txt.sig` is its signature.
Ruko uses the list only if the signature matches the key built into the app.

## Edit karna (phone se bhi)

1. GitHub me `rules/rules.txt` kholo, pencil (Edit) dabao.
2. Naya rule ek line me likho, jaise `youtube player new_pager` ya `instagram safe story_card`.
3. `version` ka number 1 badhao.
4. Commit karo. Workflow "Sign rules" apne aap `rules.txt.sig` bana dega (agar signing key lagi hai).

`player` = Shorts/Reels/Spotlight ka player. `safe` = jaha kabhi nahi rokna (camera, stories, chat).
Ye file sirf jodti hai: app ke andar ke pakke rules isse hata nahi sakte.

## Abhi ki sthiti

Signing key abhi nahi bani, isliye app me `RemoteRules.PUBLIC_KEY` khaali hai aur app kuch download nahi karta.
Key banane ka kaam user ke "haan" par hoga (docs/STATUS.md dekho).

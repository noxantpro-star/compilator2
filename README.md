# Catastrophes V2 (Fabric 1.21.1) — rendu custom côté client

**Le mod doit être installé sur le CLIENT et le serveur** (en solo, une seule fois). Fabric API requis.

Commande (OP niveau 2) : `/catastrophe <type> [niveau 1-5] [x y z]`
Types : meteorite, tsunami, ouragan, bombe, seisme, centrale
Sans coordonnées : le bloc que tu regardes. `/catastrophe stop` arrête tout.
`/catastrophe destruction false` : visuels + dégâts aux entités, aucun bloc détruit.
`/catastrophe particules true` : réactive les particules vanilla (coupées par défaut).

Rendu V2 : textures générées par code (aucun PNG), faisceaux/sprites additifs, flashs plein écran,
secousse de caméra, vague en maillage lisse, champignon volumétrique, entonnoir d'ouragan, fissures lumineuses.
Fichiers : `client/Tex` (textures), `client/Gfx` (moteur), `client/Effects` (les 6 effets), tout est réglable.

Build : GitHub Actions (JDK 25 dans le workflow) -> jar. Garde le jar sans `-sources`.

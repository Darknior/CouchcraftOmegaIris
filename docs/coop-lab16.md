# Coop locale · Minecraft 26.4.1

TV Batocera · Radeon RX 9070 XT · Vulkan · 1920 × 1080 · synchronisation verticale désactivée.

Chaque case indique les FPS moyens et le 95e percentile du temps par image en millisecondes. Une passe de sept secondes par scène après stabilisation. Les petits écarts restent à confirmer.

## Deux joueurs · Ultra réaliste

Patrix 64× et Derivative Pro, 32 chunks, simulation 12. V1 utilise les bannières adaptatives et les cadres simplifiés au-delà de six blocs. V2 ajoute EntityCulling. V3 fixe la physique des bannières à 12 blocs. V4 conserve tous les détails des cadres. V5 active la fumée volumétrique. V6 cumule V3, V4 et V5. Les six premières lignes utilisent lab.15. Les deux dernières utilisent lab.16 avec les nouveaux budgets de fumée.

| Profil | 21 feux | Détail | Cadres | Bannières |
|---|---:|---:|---:|---:|
| V1 | 23,4 / 51,3 | 26,9 / 43,8 | 30,6 / 38,9 | 24,5 / 49,4 |
| V2 | 28,5 / 40,8 | 36,2 / 33,4 | 34,2 / 34,7 | 33,2 / 36,4 |
| V3 | 26,6 / 44,4 | 27,7 / 41,5 | 32,3 / 35,4 | 7,6 / 158,7 |
| V4 | 23,6 / 50,6 | 28,2 / 40,6 | 12,7 / 86,1 | 27,7 / 42,9 |
| V5 | 18,0 / 64,2 | 18,5 / 62,9 | 33,1 / 34,4 | 26,7 / 43,5 |
| V6 | 17,9 / 65,9 | 17,7 / 64,5 | 13,6 / 83,8 | 8,4 / 147,0 |
| V2 ajusté | 29,0 / 40,2 | 38,1 / 30,7 | 33,1 / 35,4 | 31,2 / 37,9 |
| V5 ajusté | 19,0 / 59,6 | 19,8 / 57,9 | 33,0 / 35,7 | 26,6 / 43,3 |

## Quatre joueurs · Sans shaders

Même sonde et mêmes positions, quatre joueurs locaux, textures standard, Fabric API, 12 chunks, simulation 8. Les joueurs du premier mod ont rejoint par manettes virtuelles, ceux de Couchcraft par connexion automatique. Les FPS mesurent l’écran complet. La dernière compilation ajoute des traductions, réutilise les listes de manettes et de joueurs et attend la fin de l’écran de chargement entre deux admissions.

| Profil | 21 feux | Détail | Cadres | Bannières |
|---|---:|---:|---:|---:|
| Splitscreen Co-op 4.0.0 | 116,1 / 17,3 | 116,7 / 17,2 | 88,5 / 15,2 | 56,2 / 21,2 |
| Couchcraft lab.16 | 113,5 / 17,6 | 119,1 / 17,2 | 112,9 / 12,3 | 64,2 / 18,8 |

## Reproduction

Copies de la carte Patrix. Positions XYZ, lacet et inclinaison en degrés. Feux (850.5, 97, 748.5, 0, 9), détail (851.3, 96, 752.7, 12, 10), cadres (639.5, 66, 541.5, 180, 13), bannières (729, 71, 1071, 0, 20). Décalage de 4° entre les joueurs, heure 8000, ciel dégagé. Les feux de camp occupent les coordonnées (847, 96, 752) à (853, 96, 754).

## Commandes

Choisir Coop puis A sur chaque manette invitée. Gauche et droite changent de profil, B retire la manette invitée. Le premier joueur choisit Mondes. START reste disponible en partie. Maintenir BACK pour le plan des commandes. Maintenir la croix gauche et orienter le stick droit pour choisir une case. Relâcher la croix pour valider. Recentrer avant de relâcher ou appuyer sur B pour annuler.

## Vérification des quatre vues

Avec EntityCulling 1.12.3, quatre plateformes espacées de 48 blocs portent chacune un coffre, une vache et un villageois. Une téléportation pendant le chargement a produit une vue sombre pour J4. Les deux essais avec admission séquentielle et téléportation après fermeture des quatre écrans de chargement ont donné une lumière du ciel de 15 sur 15 partout. La téléportation forcée en plein chargement reste un cas non garanti. Le stick de J2 a sélectionné la troisième case et les autres joueurs ont conservé la première.

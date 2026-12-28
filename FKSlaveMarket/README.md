# FKSlaveMarket

Mode de jeu Slave Market pour [FKUHC](../../FKUHC) : les équipes se forment aux enchères avant la partie.
Il apparaît tout seul dans « Modes de Jeux » quand les deux plugins sont sur le serveur.

## Compiler

1. Dans FKUHC : `mvn install`
2. Ici : `mvn package`
3. Mettre les deux jars dans `plugins/`

## Commandes

- `/bid <montant>` : propose un prix (les acheteurs ont aussi des diamants +1, +5 et +10 dans leur barre)
- `/market remplace <acheteur> <joueur>` : remplace un acheteur pendant les enchères (host ou op)
- `/market set <vente|public|acheteur N>` : utilise votre position comme emplacement (op)
- `/market info` : emplacements déjà réglés (op)
- `/market reset` : oublie les emplacements et revient à la salle automatique (op)

## Utiliser sa propre map

Construisez-la dans le monde du lobby, puis réglez `vente`, `public` et un `acheteur` par équipe.
S'il en manque un, le plugin construit sa propre salle, à 500 blocs du lobby, et la retire ensuite.

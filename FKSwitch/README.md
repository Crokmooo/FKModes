# FKSwitch

Mode de jeu Switch UHC pour [FKUHC](../../FKUHC) : à intervalles réguliers, des joueurs tirés au sort changent d'équipe.
Il apparaît tout seul dans « Modes de Jeux » quand les deux plugins sont sur le serveur.
Clic gauche pour le choisir, clic droit pour le configurer.

## Compiler

1. Dans FKUHC : `mvn install`
2. Ici : `mvn package`
3. Mettre les deux jars dans `plugins/`

## Règles

- Se joue en To2 ou plus.
- Chaque joueur tiré prend la place d'un joueur d'une autre équipe : les équipes gardent leur taille.
- Il garde sa vie et son inventaire (réglable), et apparaît à l'endroit du joueur qu'il remplace (réglable).
- Après une téléportation, il est invincible 10 secondes, ou jusqu'à ce qu'il attaque.
- Les joueurs morts ou déconnectés ne sont jamais tirés.
- La dernière équipe en vie gagne, avec ses membres du moment.

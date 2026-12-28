# FKModes

Modes de jeu pour [FKUHC](../FKUHC). Chaque mode est un plugin à part : n'installez que ceux que vous voulez.

- [FKTaupeGun](FKTaupeGun) : des taupes trahissent leur équipe en cours de partie
- [FKSlaveMarket](FKSlaveMarket) : les équipes se forment aux enchères
- [FKSwitch](FKSwitch) : des joueurs changent d'équipe à intervalles réguliers

## Compiler

1. Dans FKUHC : `mvn install`
2. Ici : `mvn package` compile tous les modes. Chaque jar est dans le dossier `target/` de son mode.

## Ajouter un mode

Créer son dossier ici, puis l'ajouter aux `<modules>` du `pom.xml`.

# EKO — règles du projet

## Projet

EKO est une application Android native de récupération de téléphone. La V1 fonctionne entièrement hors ligne : aucun compte, serveur ou synchronisation distante.

Le parcours prévu permet au propriétaire d’activer le suivi de position. En cas de perte, une personne peut envoyer une commande SMS au téléphone EKO. Si le secret est valide et le suivi actif, EKO tente d’obtenir une position récente et répond par SMS au numéro expéditeur. Le format exact de la commande et certains comportements restent à définir.

## Façon de travailler

- Le propriétaire apprend Kotlin et Jetpack Compose en saisissant lui-même le code. Lorsqu’il le demande, fournir le code dans la conversation, par étapes, avec des explications courtes.
- Ne pas modifier directement les fichiers du projet sans demande explicite.
- Ne pas créer ou déléguer à des agents sans demande explicite.
- Avant une modification, examiner les fichiers concernés et conserver leur structure et leurs noms existants.
- Ne pas inventer de comportement pour les décisions marquées « à définir » ou « à vérifier ». Les signaler clairement.
- Ne pas ajouter de dépendance ou de couche architecturale sans nécessité et sans expliquer pourquoi.

## Stack et architecture

- Android natif, Kotlin et Jetpack Compose.
- Un seul module Android pour la V1.
- Architecture MVVM simple : l’interface Compose affiche l’état fourni par un ViewModel ; les dépôts accèdent aux données.
- Room conserve l’historique des positions.
- Preferences DataStore conserve les réglages et l’état du suivi.
- Android Keystore protège le secret de récupération.
- Les services Android traitent les SMS, la localisation, les notifications et les échéances.
- Ne pas ajouter de couche métier distincte tant que la complexité ne le justifie pas.

## Données et confidentialité

- Les positions et réglages restent dans l’espace privé de l’application.
- Ne jamais envoyer les positions ou le secret vers un serveur, un compte ou une synchronisation distante en V1.
- Ne jamais conserver le secret en clair dans DataStore.
- Exclure la base de données des sauvegardes Android afin que l’historique GPS ne quitte pas l’appareil.
- Lors de toute modification de Room, vérifier les entités, les requêtes SQL, les index utiles et les exclusions de sauvegarde. Les lectures chronologiques de positions doivent pouvoir utiliser un index sur `timestamp`.
- Une commande invalide ou reçue lorsque le suivi est désactivé ne doit divulguer aucune position.
- Ne pas promettre une position exacte ou une fréquence de relevé garantie. Afficher l’heure et la précision estimée du relevé.

## Suivi, désactivation et rappels

Le terme utilisé dans l’interface est **« suivi de position »**. L’état peut être actif, désactivé temporairement ou désactivé jusqu’à réactivation manuelle.

- L’utilisateur peut réactiver le suivi à tout moment.
- Une désactivation temporaire conserve une échéance ; à son expiration, EKO réactive le suivi et envoie une notification.
- Une réactivation manuelle annule l’échéance programmée.
- Pour une désactivation manuelle sans échéance, le premier rappel est prévu après 12 heures, puis au maximum un rappel par jour. L’utilisateur peut réactiver ou reporter le rappel.
- Si les notifications sont refusées, l’état et l’échéance restent visibles dans l’application.
- La planification Android doit tenir compte des redémarrages et restrictions d’arrière-plan. Le mécanisme exact reste à choisir.

## Interface

La structure UI existante comprend notamment :

- `ui/home/HomeScreen.kt`
- `ui/home/HomeViewModel`
- `ui/history/HistoryScreen`
- `ui/history/HistoryViewModel`
- `ui/theme/Color.kt`
- `ui/theme/Theme.kt`
- `ui/theme/Type.kt`

Respecter les packages, fichiers et signatures existants. Éviter les doublons.

L’interface suit les maquettes fournies par le propriétaire : thème sombre, style sobre et légèrement geek, contraste élevé, cartes compactes, texte en français. Le bouton principal d’activation/désactivation du suivi doit être évident et changer de couleur selon l’état.

Quand la demande porte uniquement sur l’interface, ne pas modifier la logique, les ViewModels, les modèles de données, Room, DataStore, la navigation, les callbacks ou les dépendances. Si une maquette exige un comportement absent du code, le signaler au lieu de l’inventer.

## Localisation et SMS

- Une commande SMS n’est traitée que si le suivi est actif et le secret valide.
- À la réception d’une commande valide, tenter d’obtenir une position actuelle pendant une durée limitée.
- Si aucune position actuelle n’est disponible, répondre avec le relevé local le plus récent et son heure. S’il n’existe aucun relevé, l’indiquer.
- Distinguer une mesure actuelle d’un relevé antérieur.
- La réponse peut inclure l’heure, la précision estimée, le niveau de batterie disponible et un lien cartographique.
- Les autorisations essentielles doivent être expliquées. Ne pas présenter EKO comme prêt si une autorisation nécessaire manque.

## Décisions encore ouvertes

Ne pas présenter les éléments suivants comme implémentés ou définitivement décidés :

- format exact de la commande SMS ;
- vérification précise du secret ;
- envoi automatique des SMS sur l’appareil ciblé ;
- fréquence des relevés et durée de conservation de l’historique ;
- mécanisme Android pour planifier réactivation et rappels ;
- comportement exact selon les versions Android et autorisations disponibles.

## Compte rendu des changements

Après toute proposition de code, résumer les fichiers concernés, le comportement ajouté et les vérifications effectuées ou restant à faire. Ne pas affirmer que des tests passent s’ils n’ont pas été exécutés.
# Compilateur While

Projet de compilation réalisé dans le cadre du cours de théorie des langages et compilation. Il traduit des programmes écrits dans le langage While en code Java exécutable.

## Fonctionnement

La chaîne de compilation suit ces étapes :

1. ANTLR analyse le fichier While et construit un AST.
2. `TableSymboles` effectue les vérifications sémantiques.
3. `CodeGenerator3A` traduit l'AST en instructions à trois adresses.
4. `JavaGenerator` produit le fichier `ProgrammeGenere.java`.
5. Le programme généré s'appuie sur le runtime Java situé dans `Backend/Runtime`.

## Organisation des dossiers

- `Frontend/` : grammaire, analyseur, compilateur et générateurs.
- `Backend/Runtime/` : runtime et affichage des valeurs While.
- `tests/test_syntaxique/` : programmes de test syntaxiques, valides et invalides.
- `tests/test_semantique/` : programmes de test sémantiques, valides et invalides.
- `tests/test_3_adresses/` : tests unitaires des instructions à trois adresses.
- `tests/test_backend/` : programmes While prévus pour tester le backend.

## Prérequis

- Un JDK 
- Le runtime ANTLR 3.5.3 fourni dans `Frontend/antlr-3.5.3-complete.jar`.

## Compiler le projet

Windows :
```powershell
$sources = @(Get-ChildItem .\Frontend -File -Filter *.java | ForEach-Object { $_.FullName }) +
           @(Get-ChildItem .\Backend\Runtime -File -Filter *.java | ForEach-Object { $_.FullName }) +
           @(Get-ChildItem .\tests -Recurse -File -Filter *.java | ForEach-Object { $_.FullName })

New-Item -ItemType Directory -Force .\bin | Out-Null
javac -cp ".\Frontend\antlr-3.5.3-complete.jar" -d .\bin $sources
```


## Lancer le compilateur

Depuis la racine du dépôt, passez à `Main` le chemin d'un fichier `.while` :

```powershell
java -cp ".\bin;.\Frontend\antlr-3.5.3-complete.jar" Main ".\tests\test_backend\valides\01_nop.while"
```

`Main` analyse le programme et génère `ProgrammeGenere.java` dans le répertoire courant. Pour compiler puis lancer ce programme généré :

```powershell
javac -cp ".\bin" -d .\bin .\ProgrammeGenere.java
java -cp ".\bin" ProgrammeGenere
```

Le programme généré accepte les paramètres de sa fonction `main` comme arguments de la commande Java.

## Lancer les tests

Après compilation, lancez toutes les suites intégrées avec :

```powershell
java -cp ".\bin;.\Frontend\antlr-3.5.3-complete.jar" TestRunner
```

`TestRunner` lance les suites syntaxiques, sémantiques et 3 adresses. Dans les dossiers `invalides`, une erreur détectée est un **succès** attendu ; son diagnostic reste affiché. Un test invalide accepté est signalé comme un échec.

## Liste de tâches

- [ ] Faire le compte rendu
- [ ] Faire le tests e2e
- [ ] Faire les tests backend
**Guide de mise à jour vers Java 21**

But: fournir des étapes claires pour migrer les modules Maven du projet vers la version LTS Java 21.

**Prérequis**
- **JDK 21**: Installez JDK 21 et notez son chemin. Sur Windows, exemple:

```powershell
setx JAVA_HOME "C:\Program Files\Java\jdk-21"
setx PATH "%JAVA_HOME%\bin;%PATH%"
```

- **Maven (ou mvnw)**: Le projet contient des wrappers `mvnw` — utilisez-les pour garantir la reproductibilité.
- **Sauvegarde / branche Git**: créez une branche avant de lancer l'upgrade.

**Modules détectés**
- `book`, `emprunter`, `eurika`, `gateway`, `notification`, `user`

**Étapes générales**

1. **Générer le plan**: pour chaque module Maven, générez un plan d'upgrade ciblant Java 21. Si vous utilisez cet assistant automatisé, appelez l'outil `generate_upgrade_plan` en passant le chemin du module (`projectPath`) et `targetJavaVersion: "21"`.

2. **Revue et confirmation**: ouvrez le `plan.md` généré pour le module, vérifiez les changements proposés (dépendances, plugin maven, code) puis confirmez avec `confirm_upgrade_plan`.

3. **Préparer l'environnement**: exécutez `setup_upgrade_environment` (ou manuellement installez JDKs requis) pour permettre les builds avant/après. Assurez-vous que `JAVA_HOME` pointe vers le JDK approprié lors des builds pré-upgrade et post-upgrade.

4. **Appliquer les changements**: l'outil doit modifier `pom.xml` (compiler level, plugins) et code source si nécessaire. Revoyez chaque commit automatique avant de les fusionner.

5. **Build & tests**: pour chaque module, lancez :

```powershell
.\mvnw -f "module\pom.xml" -DskipTests clean package
.\mvnw -f "module\pom.xml" test
```

Remplacez `module` par `book`, `gateway`, etc.

6. **Corriger manuellement**: si des erreurs de compilation liées à l'API Java/Jakarta apparaissent, appliquez les correctifs suggérés par le plan (imports Jakarta, suppression d'API dépréciées, etc.).

7. **Valider en local / CI**: exécutez l'ensemble des tests d'intégration et validez le déploiement (containers, Docker Compose) en environnement de staging.

**Conseils pratiques**
- Mettez à jour le plugin Maven Compiler dans chaque `pom.xml` :

```xml
<properties>
  <maven.compiler.source>21</maven.compiler.source>
  <maven.compiler.target>21</maven.compiler.target>
</properties>
```

- Si vous utilisez Spring Boot, vérifiez la compatibilité de la version Spring Boot avec Java 21 (mettre à jour Spring Boot si nécessaire).
- Testez les exécutables Docker : reconstruisez les images après upgrade.

**Exemple de séquence (module `gateway`)**

1. Créez une branche Git: `git checkout -b upgrade/java-21/gateway`
2. Générer le plan pour `gateway`.
3. Confirmer et appliquer le plan.
4. `.\mvnw -f gateway\pom.xml -DskipTests clean package`
5. Corriger les erreurs, committer, push, ouvrir PR.

**Fichiers produits par l'outil**
- `plan.md` : plan d'upgrade détaillé pour le module
- `plan.log` ou commits automatiques : changements appliqués

**Si l'outil échoue**
- Exécutez l'analyse manuelle du `pom.xml` et mettez à jour la configuration du compilateur et des plugins.
- Construisez avec JDK 21 localement en réglant `JAVA_HOME` comme indiqué plus haut.

---
Pour que je lance l'upgrade automatisée, dites `lance module1,module2` ou `lance all` et j'exécuterai `generate_upgrade_plan` pour chaque module sélectionné puis j'afficherai le `plan.md` pour revue.

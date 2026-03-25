# 🧪 Tests et Pipeline CI/CD - Product Service

## 📋 Tests Créés

### Tests Produits (ProductControllerTest) - 8 tests
1. ✅ **testEndpoint_ShouldReturnOk** - Vérifie que l'endpoint de test fonctionne
2. ✅ **createProduct_ShouldReturnCreatedProduct** - Teste la création d'un produit
3. ✅ **getAllProducts_ShouldReturnProductList** - Teste la récupération de tous les produits
4. ✅ **getProductById_ShouldReturnProduct_WhenProductExists** - Teste la récupération par ID (succès)
5. ✅ **getProductById_ShouldReturn404_WhenProductNotFound** - Teste la gestion d'erreur 404
6. ✅ **deleteProduct_ShouldReturnNoContent_WhenProductExists** - Teste la suppression (succès)
7. ✅ **deleteProduct_ShouldReturn404_WhenProductNotFound** - Teste la suppression (erreur 404)
8. ✅ **updateProduct_ShouldReturnUpdatedProduct** - Teste la mise à jour d'un produit

### Tests Catégories (CategoriesControllerTest) - 8 tests
1. ✅ **createCategory_ShouldReturnCreatedCategory** - Teste la création d'une catégorie
2. ✅ **getAllCategories_ShouldReturnCategoryList** - Teste la récupération de toutes les catégories
3. ✅ **getCategoryById_ShouldReturnCategory_WhenCategoryExists** - Teste la récupération par ID (succès)
4. ✅ **getCategoryById_ShouldReturn404_WhenCategoryNotFound** - Teste la gestion d'erreur 404
5. ✅ **deleteCategory_ShouldReturnNoContent_WhenCategoryExists** - Teste la suppression (succès)
6. ✅ **deleteCategory_ShouldReturn404_WhenCategoryNotFound** - Teste la suppression (erreur 404)
7. ✅ **createCategory_WithEmptyName_ShouldReturnBadRequest** - Teste la validation des données
8. ✅ **getAllCategories_ShouldReturnEmptyList_WhenNoCategories** - Teste le cas liste vide

**Total : 16 tests**

## 🚀 Pipeline GitLab CI/CD

### Stages de la pipeline

```
┌─────────┐      ┌──────┐      ┌──────────┐
│  BUILD  │  →   │ TEST │  →   │ PACKAGE  │
└─────────┘      └──────┘      └──────────┘
```

### 1️⃣ Stage BUILD
- **Job** : `build_product_service`
- **Image** : `maven:3.9.9-eclipse-temurin-21`
- **Actions** :
  - Compilation du code source
  - Vérification de la syntaxe
  - Préparation du projet
- **Artifacts** : Classe compilées (`target/`)
- **Durée** : ~30-60 secondes

### 2️⃣ Stage TEST 
- **Job** : `test_product_service`
- **Image** : `maven:3.9.9-eclipse-temurin-21`
- **Actions** :
  - Exécution de tous les tests unitaires (16 tests)
  - Génération des rapports JUnit
  - Calcul de la couverture de code
- **Rapports** : Tests JUnit visibles dans GitLab
- **Artifacts** : Rapports de tests (`target/surefire-reports/`)
- **Durée** : ~1-2 minutes
- ⚠️ **BLOQUANT** : Si un test échoue, la pipeline s'arrête ici !

### 3️⃣ Stage PACKAGE
- **Job 1** : `package_product_service`
  - Création du fichier JAR exécutable
  - Disponible uniquement sur branches `main` et `develop`
  - Artifacts : JAR (`target/*.jar`)
  
- **Job 2** : `build_docker_image` (manuel)
  - Construction de l'image Docker
  - Tag avec le commit SHA et "latest"
  - Déclenchement manuel uniquement

## 📊 Visualisation dans GitLab

### Rapports de tests
Après chaque exécution, GitLab affiche :
- ✅ Nombre de tests réussis
- ❌ Nombre de tests échoués
- ⏱️ Durée d'exécution
- 📈 Évolution de la couverture

### Badges
Vous pouvez ajouter des badges dans votre README :
```markdown
![Pipeline](https://gitlab.com/your-project/badges/main/pipeline.svg)
![Coverage](https://gitlab.com/your-project/badges/main/coverage.svg)
```

## 🔧 Exécuter les tests localement

### Avec Maven installé
```bash
mvn test
```

### Avec Maven Wrapper (recommandé)
```bash
# Windows
.\mvnw.cmd test

# Linux/Mac
./mvnw test
```

### Avec Docker
```bash
docker run --rm -v "%cd%":/app -w /app maven:3.9.9-eclipse-temurin-21 mvn test
```

## 🐛 Debug des tests

### Voir les détails d'un test
```bash
mvn test -Dtest=ProductControllerTest#createProduct_ShouldReturnCreatedProduct
```

### Mode verbose
```bash
mvn test -X
```

### Ignorer un test temporairement
```java
@Test
@Disabled("Test temporairement désactivé")
void myTest() {
    // ...
}
```

## 📝 Structure des tests

```
src/test/java/com/pme/ms_product/
├── controllers/
│   ├── ProductControllerTest.java      (8 tests)
│   └── CategoriesControllerTest.java   (8 tests)
└── MsProductApplicationTests.java      (test de base)
```

## ✨ Prochaines étapes

Pour améliorer encore la pipeline :

1. **Tests d'intégration** : Tester avec une vraie base de données
2. **Tests de performance** : JMeter ou Gatling
3. **Analyse de code** : SonarQube pour la qualité du code
4. **Déploiement automatique** : Sur un serveur de staging après les tests
5. **Tests E2E** : Tester l'application complète

## 🎯 Critères de succès

La pipeline est considérée comme réussie si :
- ✅ Le code compile sans erreurs
- ✅ Tous les 16 tests passent (0 échec)
- ✅ Le JAR est créé avec succès
- ✅ Aucune exception levée

**Si un seul test échoue, toute la pipeline échoue ! 🔴**

## 📞 Support

En cas de problème avec la pipeline :
1. Vérifier les logs dans GitLab CI/CD
2. Tester localement avec Maven
3. Vérifier les dépendances dans `pom.xml`
4. S'assurer que tous les services mockés sont correctement configurés

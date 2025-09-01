# KP36 Scanner - Application Android pour PDA Industriel

## 📱 Description

Cette application Android est spécialement conçue pour les **PDA industriels KP36** afin de tester et démonter les capacités de scan de codes-barres avec affichage des caractères de contrôle. L'application a été simplifiée pour se concentrer sur l'essentiel : **capturer et afficher les données scannées avec tous les caractères de contrôle visibles**.

Version actuelle : **v1.1**

---

## ✨ Fonctionnalités

### Interface Principale
- Affiche **"Test Scan pour Rolland"** et la version de l'application
- Interface simple avec un seul écran de scan
- Affichage en temps réel des données scannées

### Scan de Codes-barres
- **Support multi-format** : DataMatrix, QR Code, codes 1D/2D
- **Compatibilité étendue** : Honeywell standard + KP36 propriétaire
- **Caractères de contrôle visibles** : `<GS>`, `<CR>`, `<LF>`, `<TAB>`, etc.
- **GS1 DataMatrix** : Support complet avec formatage des séparateurs

### Affichage des Résultats
- **Source du scan** : Identifie le service de scanning utilisé
- **Type de code** : Affiche le type détecté (DataMatrix, QR, etc.)
- **Données brutes** : Code scanné tel que reçu
- **Caractères de contrôle** : Formatage visible des caractères invisibles

---

## 🏗️ Architecture Technique

```
KP36Scanner/
├── app/
│   ├── build.gradle          # Configuration Android (version 1.1)
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/kp36scanner/
│       │   ├── MainActivity.kt           # Interface principale simplifiée
│       │   └── ScanPageActivity.kt       # Interface complexe (non utilisée)
│       └── res/
│           └── layout/
│               ├── activity_main.xml     # Layout principal
│               └── activity_scan_page.xml
├── build.gradle              # Configuration projet
├── gradlew*                  # Scripts Gradle
└── .gitignore               # Exclusions Git
```

---

## 🔧 Intégration Scanner KP36

### BroadcastReceiver Multi-Source
L'application écoute plusieurs sources de scanning :

```kotlin
// Standard Honeywell
filter.addAction("com.honeywell.barcodescanner.SCAN")

// KP36 Propriétaire
filter.addAction("orgaiot.intent.action.scan")
filter.addAction("com.kte.scan.result")
```

### Extraction de Données Flexible
```kotlin
val scannedData = intent.getStringExtra("data")           // KP36 principal
              ?: intent.getStringExtra("code")            // KP36 alternatif
              ?: intent.getStringExtra("barcode_data")    // Autres formats
              ?: intent.getStringExtra("com.honeywell.decode.data") // Honeywell
```

### Formatage des Caractères de Contrôle
```kotlin
private fun formatControlCharacters(rawData: String): String {
    return rawData
        .replace("]C1", "<FNC1>")           // GS1 FNC1
        .replace("\u001D", "<GS>")          // Group Separator (ASCII 29)
        .replace("\u001E", "<RS>")          // Record Separator (ASCII 30)  
        .replace("\r", "<CR>")              // Carriage Return
        .replace("\n", "<LF>")              // Line Feed
        .replace("\t", "<TAB>")             // Tab
        .replace(" ", "<SPACE>")            // Espace visible
}
```

---

## 📚 Apprentissages de Développement

### 🚀 Configuration Initiale

**Problème** : Projet initial sans structure Android complète
**Solution** : Création de la structure Gradle complète avec :
- `build.gradle` (projet et app)
- `AndroidManifest.xml` avec permissions
- Gradle Wrapper pour la compilation
- Configuration SDK Android 34, minSdk 30

### 🔍 Débogage ADB

**Commandes essentielles** :
```bash
# Détecter les appareils
adb devices

# Installation sur KP36 spécifique
adb -s 214C64B150263 install -r app-debug.apk

# Logs en temps réel
adb -s 214C64B150263 logcat | grep -i "kp36scanner"
```

### 📱 Problème de Scanner Non-Fonctionnel

**Problème** : L'application ne recevait pas les données scannées
**Découverte** : Le KP36 utilise un service propriétaire (`com.dawn.java`) 
**Solution** : Support multi-broadcast avec extraction flexible des données

**Logs révélateurs** :
```
I/ActivityManager: Broadcasting: Intent { act=orgaiot.intent.action.scan }
I/ActivityManager: Broadcasting: Intent { act=com.kte.scan.result }
```

### 🎯 Simplification Interface

**Evolution** : De 4 boutons complexes → Interface unique simple
**Raison** : Focus sur la fonctionnalité essentielle de test
**Résultat** : Application plus robuste et facile à utiliser

### 🔧 Compilation et Déploiement

**Problèmes rencontrés** :
- Erreurs de compilation Kotlin
- Icône manquante → `@android:drawable/ic_menu_camera`
- Fichiers Gradle trop volumineux pour GitHub

**Solutions** :
```bash
# Compilation propre
./gradlew clean assembleDebug

# Installation directe
adb -s 214C64B150263 install -r app/build/outputs/apk/debug/app-debug.apk
```

### 📊 Gestion Git et GitHub

**Problème** : Fichiers Gradle (118 MB) rejetés par GitHub
**Solution** : `.gitignore` optimisé + reset du repository

```gitignore
.gradle/
build/
gradle-home/
*.apk
gradle-8.0-bin.zip
kotlin-compiler-embeddable-*.jar
```

### 📋 Caractères de Contrôle GS1

**Recherche** : Identification des caractères de contrôle courants
**Implémentation** : Formatage visible pour le debug

| Caractère | ASCII | Affichage | Usage |
|-----------|-------|-----------|-------|
| GS | 29 | `<GS>` | Séparateur GS1 |
| RS | 30 | `<RS>` | Séparateur d'enregistrement |
| CR | 13 | `<CR>` | Retour chariot |
| LF | 10 | `<LF>` | Nouvelle ligne |

---

## 🎯 Cas d'Usage Réussi

**Test final** : GS1 Data Matrix scannée avec succès
```
Source: KP36 (com.kte.scan.result)
Type: 1d2
Données brutes: 0103760423190005112505023100012000210000004190739102393DHA94UP95ENVELOPPE_NUE_4UF
Caractères de contrôle: [formatés avec séparateurs visibles]
```

---

## 🚀 Utilisation

1. **Installation** : Déployer l'APK via ADB sur le KP36
2. **Lancement** : Ouvrir "KP36 Scanner" sur le PDA
3. **Scan** : Viser un code-barres/DataMatrix avec le scanner intégré
4. **Résultat** : Voir immédiatement les données avec caractères de contrôle

---

## 🔧 Développement Futur

### Extensions Possibles
- **Export de données** : CSV, JSON, API REST
- **Base de données locale** : SQLite pour historique
- **Configuration scanner** : Paramétrage des formats acceptés
- **Interface multi-langue** : Support I18N

### Architecture pour Production
- **Service background** : Gestion continue du scanning
- **Synchronisation serveur** : Upload automatique des données
- **Gestion d'erreurs** : Retry, fallback, validation
- **Sécurité** : Chiffrement, authentification

---

## 📋 Bonnes Pratiques Apprises

### Développement Android pour PDA
1. **Toujours tester** les broadcasts spécifiques au matériel
2. **Prévoir plusieurs sources** de données (fallback)
3. **Logger extensivement** pour le débogage terrain
4. **Simplifier l'interface** pour usage industriel

### Intégration Scanner
1. **Ecouter multiple actions** de broadcast
2. **Vérifier tous les champs** possibles de données
3. **Formater les caractères de contrôle** pour la visibilité
4. **Tester avec vrais codes GS1** DataMatrix

### Déploiement Git
1. **Utiliser .gitignore** dès le début
2. **Exclure les builds** et caches
3. **Commits atomiques** avec messages descriptifs
4. **Force push** uniquement si nécessaire

---

## 👨‍💻 Auteur

**Rolland Melet** - 360SmartConnect / RoRworld

*Application développée comme base de test et développement pour futures applications PDA industrielles.*

---

## 📄 Licence

Projet de test et démonstration - Usage interne et éducatif.
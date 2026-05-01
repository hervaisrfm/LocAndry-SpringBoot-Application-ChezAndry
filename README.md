<!-- ===================================================== -->
<!-- LOCANDRY ANDRAINJATO                        -->
<!-- ===================================================== -->

<div align="center">
  
  <h1>🏠 LocAndry</h1>
  <h3>Application de Gestion Locative - Cité Andry</h3>
  
  <p>
    <img src="https://img.shields.io/badge/Java-21-007396?style=for-the-badge&logo=java&logoColor=white" alt="Java 21">
    <img src="https://img.shields.io/badge/Spring%20Boot-3.2.0-6DB33F?style=for-the-badge&logo=springboot&logoColor=white" alt="Spring Boot">
    <img src="https://img.shields.io/badge/React-18.2.0-61DAFB?style=for-the-badge&logo=react&logoColor=black" alt="React">
    <img src="https://img.shields.io/badge/PostgreSQL-18.1-4169E1?style=for-the-badge&logo=postgresql&logoColor=white" alt="PostgreSQL">
    <img src="https://img.shields.io/badge/Vite-5.0.0-646CFF?style=for-the-badge&logo=vite&logoColor=white" alt="Vite">
    <img src="https://img.shields.io/badge/Tailwind-3.3.6-06B6D4?style=for-the-badge&logo=tailwindcss&logoColor=white" alt="Tailwind">
  </p>
  
  <p>
    <img src="https://img.shields.io/badge/status-en%20développement-yellow?style=flat-square" alt="Status">
    <img src="https://img.shields.io/badge/license-MIT-blue?style=flat-square" alt="License">
    <img src="https://img.shields.io/badge/version-1.0.0-red?style=flat-square" alt="Version">
    <img src="https://img.shields.io/badge/database-PostgreSQL%2018.1-336791?style=flat-square" alt="Database">
  </p>

</div>

---

## 📋 À propos

**LocAndry** est une application web complète de gestion locative développée spécifiquement pour la **Cité Andry**. Elle permet de gérer de manière centralisée les locataires, les logements, les contrats de location, les paiements de loyer et les charges (eau/électricité).

### 🎯 Problématique

| Problème | Solution |
|----------|----------|
| ❌ Paiements non tracés (WhatsApp uniquement) | ✅ Enregistrement centralisé |
| ❌ Suivi des impayés complexe | ✅ Dashboard temps réel |
| ❌ Calcul manuel des charges (1/3 eau - 2/3 électricité) | ✅ Calcul automatique |
| ❌ Absence d'historique | ✅ Traçabilité complète |

### ✨ Fonctionnalités

<details>
<summary><b>📱 Voir toutes les fonctionnalités</b></summary>

| Module | Fonctionnalités |
|--------|----------------|
| **Authentification** | Inscription, connexion JWT, gestion profil |
| **Locataires** | CRUD, recherche, filtres, import/export Excel |
| **Logements** | Types (Simple/Intermédiaire/VIP), statut, capacité |
| **Contrats** | Création, nombre occupants, état des lieux |
| **Paiements** | Mobile money/Espèce, échéances, statuts, reçu PDF, email |
| **Charges** | Saisie facture JIRAMA, répartition 1/3 - 2/3 |
| **Dashboard** | Indicateurs, graphiques, alertes impayés |
| **Rapports** | Export PDF, état loyers, historique |

</details>

---

## 🏗️ Architecture

    mermaid
graph LR
    A[React Frontend<br/>Port 3000] -->|HTTP/REST| B[Spring Boot Backend<br/>Port 8080]
    B --> C[PostgreSQL 18.1<br/>Port 5432]
    B --> D[JWT Security]
    B --> E[PDF Generator]
    B --> F[Email Service]


## 🚀 Installation rapide

```bash
# 1. Cloner
git clone https://github.com/hervaisrfm/LocAndry-SpringBoot-Application-ChezAndry.git
cd LocAndry

# 2. Base de données
sudo -u postgres psql -c "CREATE DATABASE locandry;"
psql -U locandry_user -d locandry -f BD/locandry.sql

# 3. Backend
cd locandry-backend
./mvnw spring-boot:run   # http://localhost:8080

# 4. Frontend (nouveau terminal)
cd locandry-frontend
npm install && npm run dev   # http://localhost:3000
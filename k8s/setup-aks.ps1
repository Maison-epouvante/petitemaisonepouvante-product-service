# =============================================================
# Script de création du cluster AKS pour Petite Maison Epouvante
# Prérequis : Azure CLI installé + connecté (az login)
# =============================================================

# --- VARIABLES À ADAPTER ---
$RESOURCE_GROUP = "rg-maison-epouvante"
$LOCATION       = "francecentral"      # ou "westeurope" si tu préfères
$CLUSTER_NAME   = "aks-maison-epouvante"
$NODE_VM_SIZE   = "Standard_B2s"       # 2 vCPU, 4 Go RAM - suffisant pour une démo

# -----------------------------------------------------------
Write-Host "=== Connexion à Azure ===" -ForegroundColor Cyan
az login

# Lister les abonnements et sélectionner le compte étudiant
az account list --output table
# Si plusieurs comptes, décommenter la ligne suivante avec ton subscription ID :
# az account set --subscription "TON_SUBSCRIPTION_ID"

# -----------------------------------------------------------
Write-Host "=== Création du Resource Group ===" -ForegroundColor Cyan
az group create --name $RESOURCE_GROUP --location $LOCATION

# -----------------------------------------------------------
Write-Host "=== Création du cluster AKS (1 noeud) ===" -ForegroundColor Cyan
# 1 noeud B2s = ~35$/mois. Pense à scaler à 0 quand tu ne travailles pas !
az aks create `
    --resource-group $RESOURCE_GROUP `
    --name $CLUSTER_NAME `
    --node-count 1 `
    --node-vm-size $NODE_VM_SIZE `
    --generate-ssh-keys `
    --enable-managed-identity `
    --network-plugin kubenet `
    --tier free

# -----------------------------------------------------------
Write-Host "=== Récupération des credentials kubectl ===" -ForegroundColor Cyan
az aks get-credentials --resource-group $RESOURCE_GROUP --name $CLUSTER_NAME --overwrite-existing

# Vérifier la connexion
kubectl get nodes

# -----------------------------------------------------------
Write-Host "=== Génération du KUBE_CONFIG pour GitLab CI ===" -ForegroundColor Cyan
# Ce bloc base64 est à coller dans GitLab > Settings > CI/CD > Variables > KUBE_CONFIG
$kubeconfig = Get-Content "$HOME\.kube\config" -Raw
$bytes = [System.Text.Encoding]::UTF8.GetBytes($kubeconfig)
$base64 = [Convert]::ToBase64String($bytes)

Write-Host ""
Write-Host "=== COPIE CE BLOC DANS GITLAB CI > KUBE_CONFIG ===" -ForegroundColor Yellow
Write-Host $base64
Write-Host ""
Write-Host "=== NAMESPACE GitLab CI > KUBE_NAMESPACE ===" -ForegroundColor Yellow
Write-Host "maison-epouvante"

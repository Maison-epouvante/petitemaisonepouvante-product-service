# =============================================================
# Déploiement initial du product-service sur AKS
# À exécuter depuis le dossier petitemaisonepouvante-product-service/
# Prérequis : kubectl configuré, cluster AKS accessible
# =============================================================

# ÉTAPE 0 : Remplace cette valeur par ton image GitLab avant de lancer
# Exemple : registry.gitlab.com/maison-epouvante/petitemaisonepouvante-product-service/product-service:latest
$GITLAB_IMAGE = "registry.gitlab.com/TON_GROUPE/petitemaisonepouvante-product-service/product-service:latest"
$GITLAB_USER  = "TON_USER_OU_DEPLOY_TOKEN"    # ton username GitLab ou un deploy token
$GITLAB_TOKEN = "TON_PERSONAL_ACCESS_TOKEN"    # GitLab > User Settings > Access Tokens > read_registry

# -----------------------------------------------------------
Write-Host "=== 1. Namespace ===" -ForegroundColor Cyan
kubectl apply -f k8s/namespace.yaml

# -----------------------------------------------------------
Write-Host "=== 2. Secret GitLab Registry (pour pull l'image) ===" -ForegroundColor Cyan
kubectl create secret docker-registry gitlab-registry-secret `
    --docker-server=registry.gitlab.com `
    --docker-username=$GITLAB_USER `
    --docker-password=$GITLAB_TOKEN `
    --namespace=maison-epouvante `
    --dry-run=client -o yaml | kubectl apply -f -

# -----------------------------------------------------------
Write-Host "=== 3. Config (Secret Postgres + ConfigMap) ===" -ForegroundColor Cyan
kubectl apply -f k8s/config.yaml

# -----------------------------------------------------------
Write-Host "=== 4. PostgreSQL (PVC + Deployment + Service) ===" -ForegroundColor Cyan
kubectl apply -f k8s/postgres.yaml

Write-Host "Attente que PostgreSQL soit prêt..." -ForegroundColor Gray
kubectl rollout status deployment/postgres --namespace=maison-epouvante --timeout=120s

# -----------------------------------------------------------
Write-Host "=== 5. Product Service ===" -ForegroundColor Cyan

# Remplacer le placeholder de l'image dans le manifest
(Get-Content k8s/product-service.yaml) -replace "registry.gitlab.com/TON_GROUPE/petitemaisonepouvante-product-service/product-service:latest", $GITLAB_IMAGE `
    | kubectl apply -f -

Write-Host "Attente que le product-service soit prêt..." -ForegroundColor Gray
kubectl rollout status deployment/product-service --namespace=maison-epouvante --timeout=180s

# -----------------------------------------------------------
Write-Host "=== 6. URL publique ===" -ForegroundColor Cyan
Write-Host "Attente de l'IP publique Azure (peut prendre 1-2 min)..." -ForegroundColor Gray
Start-Sleep -Seconds 30
kubectl get service product-service --namespace=maison-epouvante

Write-Host ""
Write-Host "L'EXTERNAL-IP dans le tableau ci-dessus est ton URL." -ForegroundColor Green
Write-Host "Accès API : http://EXTERNAL-IP/api/categories" -ForegroundColor Green
Write-Host "Accès Swagger : http://EXTERNAL-IP/swagger-ui/index.html" -ForegroundColor Green

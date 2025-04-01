#!/bin/bash
# deploy.sh

kubectl apply -f k8s-manifests/00-namespace.yaml
kubectl apply -f k8s-manifests/01-configmaps/
kubectl apply -f k8s-manifests/02-secrets/
kubectl apply -f k8s-manifests/03-storage/
kubectl apply -f k8s-manifests/04-database/
kubectl apply -f k8s-manifests/05-microservices/
kubectl apply -f k8s-manifests/06-gateway/
kubectl apply -f k8s-manifests/08-messaging/
kubectl apply -f k8s-manifests/09-rbac/
echo "Deployment complete!"
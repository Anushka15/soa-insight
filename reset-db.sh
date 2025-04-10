kubectl delete deployment postgres -n soa-insight
kubectl delete pvc postgres-data -n soa-insight
# then re apply
kubectl apply -f k8s-manifests/01-configmaps/postgres-init.yaml
kubectl apply -f k8s-manifests/03-storage/postgres-pvc.yaml
kubectl apply -f k8s-manifests/04-database/
# soa-insight


# Manual k8s workflow :

IN THE SAME TERMINAL :

From the root directory (where the README is)
```bash
# First compile all the jars (package command in maven), then
eval $(minikube -p minikube docker-env) # to have the images available in k8s' repo
docker build -t soa-web-app ./web-app
docker build -t soa-service-a ./service-a
docker build -t soa-service-b ./service-b
docker build -t soa-service-courses ./service-courses
docker build -t soa-service-lessons ./service-lessons
docker build -t soa-service-modules ./service-modules
docker build -t soa-service-environments ./service-environments
docker build -t soa-service-user-management ./service-user-management
```

## If it's the first time :

```bash
kubectl apply -f k8s-manifests/00-namespace.yaml
kubectl apply -f k8s-manifests/01-configmaps/
kubectl apply -f k8s-manifests/02-secrets/
kubectl apply -f k8s-manifests/03-storage/
kubectl apply -f k8s-manifests/04-database/
kubectl apply -f k8s-manifests/05-microservices/
kubectl apply -f k8s-manifests/06-gateway/
kubectl apply -f k8s-manifests/08-messaging/
```


### To get the app's ip

```bash
minikube service nginx --url -n soa-insight
```

Will return the gateway's ip. You can then access the app at `http://[ip]:[port]/web-app/`

## If not

Just apply the apply the required manifests


## To update the app when doing changes to the code

You have to run the `package` maven command, rebuild the docker image, then 

## To update the app when doing changes to the k8s cluster's yml files

If you change a yaml file, just `apply` it again, then run :
```bash
kubectl rollout restart deployment [name of the service] -n soa-insight # name is like : nginx, service-a ...  
```

# Useful k8s command

Get the running pods and their names
```bash
kubectl get pods -n soa-insight 
```

To get the logs of a pod
```bash
kubectl logs [pod_name] -n soa-insight # where [pod_name] is like nginx-765d7945d6-x4xjs
```

To connect to the db to debug it
```bash
kubectl exec -it postgres-[id that you find using 'get pods'] -n soa-insight -- psql -U postgres
```

To really reset the DB when doing changes to its schema/data :
```bash
kubectl delete deployment postgres -n soa-insight
kubectl delete pvc postgres-data -n soa-insight
# then re apply
kubectl apply -f k8s-manifests/01-configmaps/postgres-init.yaml
kubectl apply -f k8s-manifests/03-storage/postgres-pvc.yaml
kubectl apply -f k8s-manifests/04-database/
```

Want to destroy everything to oblivion ?
```bash
kubectl delete -f k8s-manifests
```
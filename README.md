# InSight

This project is a self-hosted learning platform. Each course is made of lessons, and each lesson is made of modules.
Modules can have "environments" : those are containarized environments that the user can access to do some exercises.

# For the teachers reviewing the project

Hello and thank you for reviewing our project !

To start the project, be sure to have minikube, kubectl, and have minikube started (`minikube start`). Then doing `./init_run.sh` should be enough to get the project running.

YOU WILL PROBABLY GET THIS ERROR : SVC_UNREACHABLE, do not worry about it, it is just that the script queries for the nginx instance even though it may not be up yet, it should still output the url to connect to.
To access the web-app, go to http://ip:port/web-app/

If there are docker errors during the build process, it is likely that it's just that the .jar files were not pushed to git, so you have to run the maven "package" command on each service.

As of now we only have dummy implementations of the services, but we have synchronous and asynchronous communication.

## Final deliverable

Each service has its own folder, with source code and tests. You may also find the OpenAPI specification in the file `openapi.yaml`.

# Manual k8s workflow :

IN THE SAME TERMINAL :

From the root directory (where the README is)
```bash
# First compile all the jars (package command in maven), then
eval $(minikube -p minikube docker-env) # to have the images available in k8s' repo
docker build -t soa-web-app ./web-app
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
kubectl apply -f k8s-manifests/09-rbac/
```


### To get the app's ip/port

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
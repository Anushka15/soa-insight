eval $(minikube -p minikube docker-env) # to have the images available in k8s' repo
docker build -t soa-web-app ./web-app
docker build -t soa-service-a ./service-a
docker build -t soa-service-b ./service-b
docker build -t soa-service-courses ./service-courses
docker build -t soa-service-lessons ./service-lessons
docker build -t soa-service-modules ./service-modules
docker build -t soa-service-environments ./service-environments
docker build -t soa-service-user-management ./service-user-management

echo "Docker builds OK!"

./deploy.sh

minikube service nginx --url -n soa-insight

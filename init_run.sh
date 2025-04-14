# docker run -d -p 5000:5000 --name registry registry:2
# minikube start --insecure-registry="localhost:5000"

eval $(minikube -p minikube docker-env) # to have the images available in k8s' repo
docker build -t soa-web-app ./web-app
docker build -t soa-service-a ./service-a
docker build -t soa-service-b ./service-b
docker build -t soa-service-courses ./service-courses
docker build -t soa-service-lessons ./service-lessons
docker build -t soa-service-modules ./service-modules
docker build -t soa-service-environments ./service-environments
docker build -t soa-service-user-management ./service-user-management

# docker build -t localhost:5000/soa-demo-get-playground ./docker-environments/get_playground
# docker push localhost:5000/soa-demo-get-playground

echo "Docker builds OK!"

./deploy.sh

minikube service nginx --url -n soa-insight

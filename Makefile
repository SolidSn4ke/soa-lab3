deploy-discovery:
	scp -P 2222 ./discovery-server/build/libs/discovery-server-0.0.1-SNAPSHOT.jar s408941@helios.se.ifmo.ru:~/soa-lab3/discovery-server/build/libs/discovery-server-0.0.1-SNAPSHOT.jar

deploy-config:
	scp -P 2222 ./config-server/build/libs/config-server-0.0.1-SNAPSHOT.jar s408941@helios.se.ifmo.ru:~/soa-lab3/config-server/build/libs/config-server-0.0.1-SNAPSHOT.jar

deploy-gateway:
	scp -P 2222 ./gateway-service/build/libs/gateway-service-0.0.1-SNAPSHOT.jar s408941@helios.se.ifmo.ru:~/soa-lab3/gateway-service/build/libs/gateway-service-0.0.1-SNAPSHOT.jar

deploy-labwork:
	scp -P 2222 ./labwork-service/build/libs/labwork-service-0.0.1-SNAPSHOT.jar s408941@helios.se.ifmo.ru:~/soa-lab3/labwork-service/build/libs/labwork-service-0.0.1-SNAPSHOT.jar

deploy-all: deploy-discovery deploy-config deploy-gateway deploy-labwork
	